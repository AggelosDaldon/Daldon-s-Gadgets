package com.daldon.gadgets.client;

import com.daldon.gadgets.*;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid=Gadgets.ID,value=Dist.CLIENT,bus=Mod.EventBusSubscriber.Bus.FORGE)
public final class SnowmobileClient {
    private static int previous=-1, lastVehicle=-1, ticks;
    private static ClientLevel lastLevel;
    private static final Map<Integer,EngineSound> SOUNDS=new HashMap<>();
    @Mod.EventBusSubscriber(modid=Gadgets.ID,value=Dist.CLIENT,bus=Mod.EventBusSubscriber.Bus.MOD)
    public static final class Registration{
        @SubscribeEvent public static void register(EntityRenderersEvent.RegisterRenderers e){
            e.registerEntityRenderer(Gadgets.SNOWMOBILE_ENTITY.get(),SnowmobileRenderer::new);
        }
    }
    @SubscribeEvent public static void tick(TickEvent.ClientTickEvent event){
        if(event.phase!=TickEvent.Phase.END)return;
        Minecraft mc=Minecraft.getInstance();
        if(mc.level!=lastLevel){
            for(var s:SOUNDS.values())mc.getSoundManager().stop(s);
            SOUNDS.clear();lastLevel=mc.level;previous=-1;lastVehicle=-1;
        }
        if(mc.player==null||mc.level==null)return;
        if(mc.player.getVehicle() instanceof SnowmobileEntity e){
            int keys=0;
            if(mc.screen==null){
                if(mc.options.keyUp.isDown())keys|=1;
                if(mc.options.keyDown.isDown())keys|=2;
                if(mc.options.keyLeft.isDown())keys|=4;
                if(mc.options.keyRight.isDown())keys|=8;
                if(mc.options.keyJump.isDown())keys|=16;
            }
            if(keys!=previous||lastVehicle!=e.getId()||++ticks%5==0){
                SnowmobileNetwork.CHANNEL.sendToServer(new SnowmobileNetwork.Input(keys));
                previous=keys;lastVehicle=e.getId();
            }
        }else{previous=-1;lastVehicle=-1;}
        SOUNDS.entrySet().removeIf(x->x.getValue().isStopped());
        for(Entity entity:mc.level.entitiesForRendering()){
            if(entity instanceof SnowmobileEntity e && e.engine() && !SOUNDS.containsKey(e.getId())){
                EngineSound sound=new EngineSound(e);SOUNDS.put(e.getId(),sound);mc.getSoundManager().play(sound);
            }
        }
    }
    private static final class EngineSound extends AbstractTickableSoundInstance{
        private final SnowmobileEntity vehicle;
        EngineSound(SnowmobileEntity e){
            super(Gadgets.SNOWMOBILE_ENGINE.get(),SoundSource.NEUTRAL,RandomSource.create());
            vehicle=e;looping=true;delay=0;volume=0.4F;pitch=0.75F;
            x=e.getX();y=e.getY();z=e.getZ();
        }
        @Override public void tick(){
            if(vehicle.isRemoved()||!vehicle.engine()){stop();return;}
            x=vehicle.getX();y=vehicle.getY();z=vehicle.getZ();
            float speed=Math.abs(vehicle.speed());
            pitch=0.75F+speed*0.9F; volume=0.38F+speed*0.45F;
        }
    }
}
