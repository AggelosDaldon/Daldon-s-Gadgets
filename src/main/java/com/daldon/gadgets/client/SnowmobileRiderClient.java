package com.daldon.gadgets.client;
import com.daldon.gadgets.Gadgets;
import com.daldon.gadgets.SnowmobileEntity;
import net.minecraft.util.Mth;
import com.mojang.math.Axis;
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
    @SubscribeEvent(priority=net.minecraftforge.eventbus.api.EventPriority.LOWEST) public static void pre(RenderPlayerEvent.Pre event){
        Player p=event.getEntity();
        if(!(p.getVehicle() instanceof SnowmobileEntity sled))return;
        SAVED.put(p,new float[]{p.yBodyRot,p.yBodyRotO,p.yHeadRot,p.yHeadRotO});
        p.yBodyRot=sled.getYRot();p.yBodyRotO=sled.yRotO;
        // Apply in the sled's local frame without rotating the player's camera.
        float yaw=Mth.rotLerp(event.getPartialTick(),sled.yRotO,sled.getYRot());
        event.getPoseStack().pushPose();
        event.getPoseStack().mulPose(Axis.YP.rotationDegrees(180F-yaw));
        event.getPoseStack().mulPose(Axis.XP.rotationDegrees(sled.terrainPitch(event.getPartialTick())));
        event.getPoseStack().mulPose(Axis.ZP.rotationDegrees(sled.terrainRoll(event.getPartialTick())));
        event.getPoseStack().mulPose(Axis.YP.rotationDegrees(yaw-180F));
        p.yHeadRot=p.yBodyRot+Mth.clamp(Mth.wrapDegrees(p.getYRot()-p.yBodyRot),-100,100);
        p.yHeadRotO=p.yBodyRotO+Mth.clamp(Mth.wrapDegrees(p.yRotO-p.yBodyRotO),-100,100);
    }
    @SubscribeEvent public static void post(RenderPlayerEvent.Post event){
        Player p=event.getEntity();float[] a=SAVED.remove(p);
        if(a!=null){event.getPoseStack().popPose();p.yBodyRot=a[0];p.yBodyRotO=a[1];p.yHeadRot=a[2];p.yHeadRotO=a[3];}
    }
}

