package com.daldon.gadgets;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.*;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;

public final class SnowmobileEntity extends Entity {
    public static final int MAX_FUEL = 12000, FUEL_PER_COAL = 1200;
    private static final EntityDataAccessor<Integer> FUEL = SynchedEntityData.defineId(SnowmobileEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> SPEED = SynchedEntityData.defineId(SnowmobileEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Byte> STEER = SynchedEntityData.defineId(SnowmobileEntity.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Boolean> ENGINE = SynchedEntityData.defineId(SnowmobileEntity.class, EntityDataSerializers.BOOLEAN);
    private float damage;
    private int controls, lastInput = -100, lerpSteps;
    private double lx,ly,lz;
    private float lyaw, lpitch;

    public SnowmobileEntity(EntityType<? extends SnowmobileEntity> type, Level level) {
        super(type, level);
        setMaxUpStep(1.0F);
        blocksBuilding = true;
    }
    @Override protected void defineSynchedData() {
        entityData.define(FUEL,0); entityData.define(SPEED,0F);
        entityData.define(STEER,(byte)0); entityData.define(ENGINE,false);
    }
    public int fuel(){ return entityData.get(FUEL); }
    public void setFuel(int value){ entityData.set(FUEL,Mth.clamp(value,0,MAX_FUEL)); }
    public float speed(){ return entityData.get(SPEED); }
    public int steer(){ return entityData.get(STEER); }
    public boolean engine(){ return entityData.get(ENGINE); }
    public Player driver(){ return getFirstPassenger() instanceof Player p ? p : null; }
    public void input(Player sender,int mask) {
        if(driver()==sender){ controls=mask & 31; lastInput=tickCount; }
    }
    private Block surface(){
        Block feet=level().getBlockState(blockPosition()).getBlock();
        return feet==Blocks.SNOW || feet==Blocks.POWDER_SNOW ? feet
                : level().getBlockState(BlockPos.containing(getX(),getY()-0.12,getZ())).getBlock();
    }
    private boolean snow(Block b){return b==Blocks.SNOW||b==Blocks.SNOW_BLOCK||b==Blocks.POWDER_SNOW;}
    private boolean ice(Block b){return b==Blocks.ICE||b==Blocks.PACKED_ICE||b==Blocks.BLUE_ICE||b==Blocks.FROSTED_ICE;}
    @Override public void tick(){
        super.tick();
        if(level().isClientSide){
            if(lerpSteps>0){
                setPos(Mth.lerp(1.0/lerpSteps,getX(),lx),Mth.lerp(1.0/lerpSteps,getY(),ly),Mth.lerp(1.0/lerpSteps,getZ(),lz));
                setYRot(getYRot()+Mth.wrapDegrees(lyaw-getYRot())/lerpSteps);
                setXRot(Mth.lerp(1F/lerpSteps,getXRot(),lpitch)); lerpSteps--;
            }
            return;
        }
        Player driver=driver();
        if(driver==null||tickCount-lastInput>12)controls=0;
        boolean water=isInWater();
        if(water && driver!=null && isUnderWater()){ejectPassengers();driver=null;}
        boolean powered=driver!=null && fuel()>0 && !water;
        entityData.set(ENGINE,powered);
        boolean forward=(controls&1)!=0, reverse=(controls&2)!=0, brake=(controls&16)!=0;
        int turn=((controls&8)!=0?1:0)-((controls&4)!=0?1:0);
        if(!powered)turn=0;
        entityData.set(STEER,(byte)turn);
        Block ground=surface();
        float max=ice(ground)?0.69F:snow(ground)?0.55F:0.23F;
        float v=speed();
        if(powered && !brake && (forward!=reverse)){
            float target=forward?max:-max*0.40F;
            float accel=onGround()?0.035F:0.009F;
            v=Mth.approach(v,target,accel);
            setFuel(fuel()-1);
        }else{
            v=Mth.approach(v,0F,brake?0.10F:ice(ground)?0.008F:0.018F);
            if(powered && tickCount%5==0)setFuel(fuel()-1);
        }
        if(water)v*=0.45F;
        if(powered&&turn!=0&&Math.abs(v)>0.015F){
            float turnRate=(ice(ground)?3.0F:4.7F)*(0.35F+0.65F*Math.min(1F,Math.abs(v)/0.25F));
            setYRot(Mth.wrapDegrees(getYRot()+turn*turnRate*(v<0?-1:1)));
        }
        double radians=Math.toRadians(getYRot());
        double vy=getDeltaMovement().y;
        vy=onGround()?-0.08:Math.max(-0.75,vy-0.08);
        if(water)vy=Math.max(-0.12,vy);
        if(isNoGravity())vy=0;
        setDeltaMovement(-Math.sin(radians)*v,vy,Math.cos(radians)*v);
        move(MoverType.SELF,getDeltaMovement());
        if(horizontalCollision)v*=0.15F;
        if(onGround())setDeltaMovement(getDeltaMovement().x,0,getDeltaMovement().z);
        entityData.set(SPEED,v);
        if(driver!=null && tickCount%10==0)
            driver.displayClientMessage(Component.translatable("snowmobile.daldonsgadgets.hud",Math.round(Math.abs(v)*72),Math.round(fuel()*100F/MAX_FUEL)),true);
        if(snow(ground)&&Math.abs(v)>0.12F&&onGround()&&level() instanceof ServerLevel server){
            server.sendParticles(ParticleTypes.SNOWFLAKE,getX()+Math.sin(radians)*0.63,getY()+0.12,getZ()-Math.cos(radians)*0.63,3,0.22,0.08,0.22,0.02);
        }
    }
    @Override public void lerpTo(double x,double y,double z,float yaw,float pitch,int steps,boolean teleport){
        if(teleport){setPos(x,y,z);setYRot(yaw);setXRot(pitch);lerpSteps=0;return;}
        lx=x;ly=y;lz=z;lyaw=yaw;lpitch=pitch;lerpSteps=Math.max(1,steps);
    }
    @Override public boolean isPickable(){return !isRemoved();}
    @Override public boolean canBeCollidedWith(){return !isRemoved();}
    @Override public boolean isPushable(){return false;}
    @Override protected boolean canAddPassenger(Entity entity){return getPassengers().isEmpty()&&entity instanceof Player;}
    @Override protected void positionRider(Entity passenger, MoveFunction move){
        if(!hasPassenger(passenger))return;
        double rad=Math.toRadians(getYRot());
        move.accept(passenger,getX()+Math.sin(rad)*0.20,getY()+0.72+passenger.getMyRidingOffset(),getZ()-Math.cos(rad)*0.20);
    }
    private ItemStack asItem(){
        ItemStack stack=new ItemStack(Gadgets.SNOWMOBILE.get());stack.getOrCreateTag().putInt("Fuel",fuel());return stack;
    }
    @Override public ItemStack getPickResult(){return asItem();}
    @Override public InteractionResult interact(Player player,InteractionHand hand){
        ItemStack held=player.getItemInHand(hand);
        if(held.is(Items.COAL)||held.is(Items.CHARCOAL)){
            if(!level().isClientSide){
                if(fuel()<=MAX_FUEL-FUEL_PER_COAL){
                    setFuel(fuel()+FUEL_PER_COAL);if(!player.getAbilities().instabuild)held.shrink(1);
                    player.displayClientMessage(Component.translatable("snowmobile.daldonsgadgets.fueled",Math.round(fuel()*100F/MAX_FUEL)),true);
                    level().playSound(null,blockPosition(),net.minecraft.sounds.SoundEvents.IRON_TRAPDOOR_CLOSE,net.minecraft.sounds.SoundSource.PLAYERS,0.6F,1.3F);
                }else player.displayClientMessage(Component.translatable("snowmobile.daldonsgadgets.full"),true);
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        if(player.isShiftKeyDown()&&held.isEmpty()&&!isVehicle()&&Math.abs(speed())<0.03F){
            if(!level().isClientSide && player.mayBuild()){
                ItemStack stack=asItem(); if(!player.addItem(stack))player.drop(stack,false);discard();
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        if(!player.isShiftKeyDown()&&!isVehicle()){
            if(!level().isClientSide){player.startRiding(this);player.displayClientMessage(Component.translatable("snowmobile.daldonsgadgets.controls"),false);}
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        return InteractionResult.PASS;
    }
    @Override public boolean hurt(DamageSource source,float amount){
        if(isInvulnerableTo(source))return false;
        if(level().isClientSide)return true;
        if(isRemoved())return true;
        if(source.getEntity() instanceof Player p && !p.mayBuild())return false;
        damage+=amount;
        if(damage>=20||source.getEntity() instanceof Player p&&p.getAbilities().instabuild){
            ejectPassengers();
            if(level().getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_DOENTITYDROPS)
                    && !(source.getEntity() instanceof Player p && p.getAbilities().instabuild))spawnAtLocation(asItem());
            discard();
        }
        return true;
    }
    @Override protected void readAdditionalSaveData(CompoundTag tag){setFuel(tag.getInt("Fuel"));damage=tag.getFloat("Damage");}
    @Override protected void addAdditionalSaveData(CompoundTag tag){tag.putInt("Fuel",fuel());tag.putFloat("Damage",damage);}
    @Override public Packet<ClientGamePacketListener> getAddEntityPacket(){return NetworkHooks.getEntitySpawningPacket(this);}
}
