package com.daldon.gadgets;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public final class CableLinkItem extends Item {
    public CableLinkItem(){super(new Properties().stacksTo(1));}
    static void msg(Player p,String s){p.displayClientMessage(Component.literal(s),true);}
    @Override public InteractionResult useOn(UseOnContext c){
        if(!(c.getLevel().getBlockState(c.getClickedPos()).getBlock() instanceof CableAnchorBlock b))return InteractionResult.PASS;
        if(!(c.getLevel() instanceof ServerLevel l)||c.getPlayer()==null)return InteractionResult.SUCCESS;
        Player p=c.getPlayer();ItemStack item=c.getItemInHand();CompoundTag t=item.getOrCreateTag();BlockPos pos=c.getClickedPos();
        if(!(l.getBlockEntity(pos) instanceof CableAnchorEntity a))return InteractionResult.FAIL;
        if(a.route!=null){
            if(p.isShiftKeyDown()&&p.hasPermissions(2)){CableService.remove(l,a.route);msg(p,"Route removed.");}
            else msg(p,"Already linked. Break an anchor or ask an admin to unlink.");
            return InteractionResult.SUCCESS;
        }
        String dim=l.dimension().location().toString();
        List<CableRoute.Node> nodes=new ArrayList<>(dim.equals(t.getString("Dimension"))?CableRoute.decode(t.getList("Nodes",10)):List.of());
        if(nodes.isEmpty()&&!b.station){msg(p,"Start at a Cable Car Station.");return InteractionResult.SUCCESS;}
        if(nodes.size()>=CableRoute.MAX_NODES||nodes.stream().anyMatch(n->n.pos().equals(pos))){msg(p,"Too many or duplicate anchors.");return InteractionResult.SUCCESS;}
        if(!nodes.isEmpty()){BlockPos prev=nodes.get(nodes.size()-1).pos();double dist=Vec3.atCenterOf(prev).distanceTo(Vec3.atCenterOf(pos));if(dist<5||dist>CableRoute.MAX_SPAN){msg(p,"Anchor spacing must be 5–64 blocks.");return InteractionResult.SUCCESS;}}
        if(p.isShiftKeyDown()&&!b.station){msg(p,"Finish at a station, not a support.");return InteractionResult.SUCCESS;}
        nodes.add(new CableRoute.Node(pos,b.station));
        if(p.isShiftKeyDown()&&nodes.size()>=2){
            String error=CableService.create(l,nodes);
            if(error==null){item.removeTagKey("Nodes");item.removeTagKey("Dimension");msg(p,"Cable route built! Cabin ready at first station.");}
            else msg(p,error);
        }else{t.put("Nodes",CableRoute.encode(nodes));t.putString("Dimension",dim);msg(p,"Anchor "+nodes.size()+" added. Shift-right-click final station to finish.");}
        return InteractionResult.SUCCESS;
    }
    @Override public InteractionResultHolder<ItemStack> use(Level l,Player p,InteractionHand hand){
        ItemStack s=p.getItemInHand(hand);
        if(p.isShiftKeyDown()){if(!l.isClientSide){s.removeTagKey("Nodes");s.removeTagKey("Dimension");msg(p,"Selection cleared.");}return InteractionResultHolder.sidedSuccess(s,l.isClientSide);}
        return InteractionResultHolder.pass(s);
    }
    @Override public void appendHoverText(ItemStack s,Level l,List<Component> lines,TooltipFlag f){
        lines.add(Component.literal("Right-click stations/supports in order."));
        lines.add(Component.literal("Shift-right-click final station to build."));
        lines.add(Component.literal("Shift-right-click air to reset."));
    }
}
