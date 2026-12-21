package com.daldon.gadgets.client;

import com.daldon.gadgets.*;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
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
    private static final Map<Integer,EngineSound> SOUNDS=new HashMap<>(), REVS=new HashMap<>();
    private static final Map<Integer,Vec3> TRAIL_POS=new HashMap<>();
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
            for(var s:REVS.values())mc.getSoundManager().stop(s);
            SOUNDS.clear();REVS.clear();TRAIL_POS.clear();lastLevel=mc.level;previous=-1;lastVehicle=-1;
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
        REVS.entrySet().removeIf(x->x.getValue().isStopped());
        Set<Integer> seen=new HashSet<>();
        for(Entity entity:mc.level.entitiesForRendering()){
            if(entity instanceof SnowmobileEntity e){
                seen.add(e.getId());
                if(e.engine()&&!SOUNDS.containsKey(e.getId())){
                    EngineSound sound=new EngineSound(e,false);SOUNDS.put(e.getId(),sound);mc.getSoundManager().play(sound);
                }
                if(e.engine()&&!REVS.containsKey(e.getId())){
                    EngineSound sound=new EngineSound(e,true);REVS.put(e.getId(),sound);mc.getSoundManager().play(sound);
                }
                Vec3 now=e.position(),old=TRAIL_POS.put(e.getId(),now);
                if(mc.player.distanceToSqr(e)<48*48) snowTrail(mc.level,e,old==null?now:old,now);
            }
        }
        TRAIL_POS.keySet().retainAll(seen);
    }
    private static void snowTrail(ClientLevel level,SnowmobileEntity e,Vec3 previous,Vec3 now){
        float speed=Math.abs(e.speed());
        if(speed<0.035F||e.isInWater())return;
        if(previous.distanceToSqr(now)>4)previous=now;
        double yaw=Math.toRadians(e.getYRot());
        double rearX=Math.sin(yaw),rearZ=-Math.cos(yaw);
        double sideX=Math.cos(yaw),sideZ=Math.sin(yaw);
        int count=Math.min(14,3+(int)(speed*11)+(e.drifting()?4:0));
        var random=level.random;
        for(int i=0;i<count;i++){
            Vec3 pos=previous.lerp(now,(i+random.nextDouble())/count);
            double spread=(random.nextDouble()-0.5)*1.17;
            double rear=1.18+random.nextDouble()*0.28;
            double x=pos.x+rearX*rear+sideX*spread;
            double z=pos.z+rearZ*rear+sideZ*spread;
            if(!e.snowAt(x,pos.y,z)&&!e.snowAt(pos.x,pos.y,pos.z))continue;
            double scatter=(random.nextDouble()-0.5)*(e.drifting()?0.30:0.15);
            double push=0.035+speed*0.22+random.nextDouble()*0.045;
            double vx=rearX*push+sideX*scatter;
            double vz=rearZ*push+sideZ*scatter;
            double vy=0.035+random.nextDouble()*(0.07+speed*0.17);
            level.addParticle(ParticleTypes.SNOWFLAKE,x,pos.y+0.12,z,vx,vy,vz);
            if(i%3==0)level.addParticle(new BlockParticleOption(ParticleTypes.BLOCK,Blocks.SNOW_BLOCK.defaultBlockState()),x,pos.y+0.06,z,vx*0.55,vy*0.65,vz*0.55);
            if(i%4==0&&e.drifting()&&e.driftCharge()>=35){
                org.joml.Vector3f color=e.driftCharge()>=115?new org.joml.Vector3f(0.82F,0.30F,0.97F):
                    e.driftCharge()>=70?new org.joml.Vector3f(1F,0.60F,0.17F):new org.joml.Vector3f(0.35F,0.82F,1F);
                level.addParticle(new net.minecraft.core.particles.DustParticleOptions(color,0.65F),x,pos.y+0.18,z,0,0,0);
            }
            if(i%4==0&&e.boosting())level.addParticle(ParticleTypes.CLOUD,x,pos.y+0.15,z,vx*0.8,vy*0.4,vz*0.8);
        }
    }
    private static final class EngineSound extends AbstractTickableSoundInstance{
        private final SnowmobileEntity vehicle;
        private final boolean rev;
        private float rpm, previousSpeed;
        EngineSound(SnowmobileEntity e,boolean rev){
            super((rev?Gadgets.SNOWMOBILE_ENGINE_REV:Gadgets.SNOWMOBILE_ENGINE).get(),SoundSource.NEUTRAL,RandomSource.create());
            vehicle=e;this.rev=rev;looping=true;delay=0;volume=rev?0.015F:0.38F;pitch=rev?0.75F:0.92F;
            x=e.getX();y=e.getY();z=e.getZ();
        }
        @Override public void tick(){
            if(vehicle.isRemoved()||!vehicle.engine()){stop();return;}
            x=vehicle.getX();y=vehicle.getY();z=vehicle.getZ();
            float speed=Math.abs(vehicle.speed());
            float load=Math.max(0,Math.min(1,(speed-previousSpeed)*8F));previousSpeed=speed;
            float target=Math.min(1,speed/1.45F+load*0.28F+(vehicle.boosting()?0.12F:0));
            rpm+=(target-rpm)*0.23F;
            float mix=Math.max(0,Math.min(1,(rpm-0.12F)/0.70F));
            pitch=rev?0.76F+rpm*0.42F:0.90F+rpm*0.80F;
            volume=rev?0.015F+mix*0.68F:0.43F*(1F-mix)+0.04F;
        }
    }
}

