package com.daldon.gadgets;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.phys.*;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityMountEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid=Gadgets.ID)
public final class CableService {
    static final TicketType<UUID> TICKET=TicketType.create("daldon_cable",Comparator.<UUID>naturalOrder(),40);
    static void ticket(ServerLevel l,BlockPos p,UUID id){l.getChunkSource().addRegionTicket(TICKET,new ChunkPos(p),2,id);}
    static AABB box(Vec3 p){return new AABB(p.x-1.24,p.y+.02,p.z-1.24,p.x+1.24,p.y+2.49,p.z+1.24);}
    static String create(ServerLevel l,List<CableRoute.Node> nodes){
        if(!nodes.get(0).station()||!nodes.get(nodes.size()-1).station())return "Both ends must be stations.";
        for(var n:nodes){
            if(!(l.getBlockEntity(n.pos()) instanceof CableAnchorEntity a)||a.route!=null||!(l.getBlockState(n.pos()).getBlock() instanceof CableAnchorBlock b)||b.station!=n.station())return "An anchor is missing or already linked.";
        }
        // Validate the full cabin envelope including between anchor points.
        for(int i=1;i<nodes.size();i++){
            Vec3 a=nodes.get(i-1).floor(),b=nodes.get(i).floor();
            int steps=(int)Math.ceil(a.distanceTo(b)*2);
            for(int j=0;j<=steps;j++){Vec3 v=a.lerp(b,(double)j/steps);
                if(!l.noCollision(null,box(v)))return "Obstructed cabin corridor near "+BlockPos.containing(v).toShortString()+".";
            }
        }
        CableRoute d=CableRoute.get(l);UUID id=UUID.randomUUID();CableRoute.Line line=new CableRoute.Line(id,nodes);
        CableCabin cabin=Gadgets.CABLE_CABIN.get().create(l);if(cabin==null)return "Couldn't create cabin.";
        cabin.configure(line);if(!l.addFreshEntity(cabin))return "Couldn't spawn cabin.";
        line.cabin=cabin.getUUID();line.last=cabin.blockPosition();d.add(line);
        for(int i=0;i<nodes.size();i++){CableAnchorEntity a=(CableAnchorEntity)l.getBlockEntity(nodes.get(i).pos());a.link(id,i,i+1<nodes.size()?nodes.get(i+1).pos():null);}
        return null;
    }
    static void call(ServerLevel l,CableAnchorEntity anchor,Player p){
        CableRoute data=CableRoute.get(l);CableRoute.Line line=data.find(anchor.route);
        if(line==null){anchor.link(null,-1,null);CableLinkItem.msg(p,"Route missing; relink.");return;}
        if(line.request>=0){CableLinkItem.msg(p,"Cabin already requested.");return;}
        if(l.getEntity(line.cabin) instanceof CableCabin cabin){
            if(cabin.atStation(anchor.index)){CableLinkItem.msg(p,"Cabin is here. Right-click cabin to board; departs automatically.");return;}
            if(!cabin.getPassengers().isEmpty()){CableLinkItem.msg(p,"Cabin in passenger service. Wait for arrival.");return;}
        }
        line.request=anchor.index;line.requestTicks=0;ticket(l,line.last,line.id);CableLinkItem.msg(p,"Cabin requested.");
    }
    static void remove(ServerLevel l,UUID id){
        CableRoute d=CableRoute.get(l);CableRoute.Line line=d.find(id);if(line==null)return;
        if(l.getEntity(line.cabin) instanceof CableCabin c)c.evacuate();
        for(var n:line.nodes)if(l.getBlockEntity(n.pos()) instanceof CableAnchorEntity a&&id.equals(a.route))a.link(null,-1,null);
        d.remove(id);
    }
    @SubscribeEvent public static void tick(TickEvent.LevelTickEvent e){
        if(e.phase!=TickEvent.Phase.END||!(e.level instanceof ServerLevel l))return;
        for(var line:CableRoute.get(l).lines.values())if(line.request>=0){
            ticket(l,line.last,line.id);
            if(l.getEntity(line.cabin) instanceof CableCabin c){
                if(c.atStation(line.request)){line.request=-1;}
                else if(c.getPassengers().isEmpty()){c.call(line.request);line.request=-1;}
                else line.request=-1;
            }else if(++line.requestTicks>200){line.request=-1;}
        }
    }
    @SubscribeEvent public static void dismount(EntityMountEvent e){
        if(e.isDismounting()&&e.getEntityBeingMounted() instanceof CableCabin c&&e.getEntityMounting() instanceof Player p&&p.isAlive()&&!c.canExit())e.setCanceled(true);
    }
}
