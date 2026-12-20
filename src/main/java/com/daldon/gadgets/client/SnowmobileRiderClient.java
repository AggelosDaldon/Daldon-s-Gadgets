package com.daldon.gadgets.client;
import com.daldon.gadgets.Gadgets;
import com.daldon.gadgets.SnowmobileEntity;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import java.util.IdentityHashMap;
import java.util.Map;
@Mod.EventBusSubscriber(modid=Gadgets.ID,value=Dist.CLIENT,bus=Mod.EventBusSubscriber.Bus.FORGE)
public final class SnowmobileRiderClient {
    private static final Map<Player,float[]> SAVED=new IdentityHashMap<>();
    @SubscribeEvent public static void pre(RenderPlayerEvent.Pre event){
        Player p=event.getEntity();
        if(!(p.getVehicle() instanceof SnowmobileEntity sled))return;
        SAVED.put(p,new float[]{p.yBodyRot,p.yBodyRotO,p.yHeadRot,p.yHeadRotO});
        p.yBodyRot=sled.getYRot();p.yBodyRotO=sled.yRotO;
        p.yHeadRot=p.yBodyRot+Mth.clamp(Mth.wrapDegrees(p.getYRot()-p.yBodyRot),-100,100);
        p.yHeadRotO=p.yBodyRotO+Mth.clamp(Mth.wrapDegrees(p.yRotO-p.yBodyRotO),-100,100);
    }
    @SubscribeEvent public static void post(RenderPlayerEvent.Post event){
        Player p=event.getEntity();float[] a=SAVED.remove(p);
        if(a!=null){p.yBodyRot=a[0];p.yBodyRotO=a[1];p.yHeadRot=a[2];p.yHeadRotO=a[3];}
    }
}
