package com.daldon.gadgets;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.*;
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
    private static final TagKey<Block> SNOW_SURFACES = TagKey.create(Registries.BLOCK, new ResourceLocation(Gadgets.ID,"snowmobile_snow"));
    public static final int MAX_FUEL = 12000, FUEL_PER_COAL = 1200;
    private static final EntityDataAccessor<Integer> FUEL = SynchedEntityData.defineId(SnowmobileEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> SPEED = SynchedEntityData.defineId(SnowmobileEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> STEER = SynchedEntityData.defineId(SnowmobileEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> DRIFT = SynchedEntityData.defineId(SnowmobileEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> ENGINE = SynchedEntityData.defineId(SnowmobileEntity.class, EntityDataSerializers.BOOLEAN);
    private float damage;
    private float trackDistance, previousTrackDistance;
    private final SnowmobilePhysics physics=new SnowmobilePhysics();
    private double verticalSpeed, recentRise;
    private Player previousDriver;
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
        entityData.define(STEER,0F); entityData.define(ENGINE,false); entityData.define(DRIFT,false);
    }
    public int fuel(){ return entityData.get(FUEL); }
    public void setFuel(int value){ entityData.set(FUEL,Mth.clamp(value,0,MAX_FUEL)); }
    public float speed(){ return entityData.get(SPEED); }
    public float steer(){ return entityData.get(STEER); }
    public boolean drifting(){return entityData.get(DRIFT);}
    public float trackDistance(float partial){return Mth.lerp(partial,previousTrackDistance,trackDistance);}
    public boolean engine(){ return entityData.get(ENGINE); }
    public Player driver(){ return getFirstPassenger() instanceof Player p ? p : null; }
    public void input(Player sender,int mask) {
        if(driver()==sender){ controls=mask & 31; lastInput=tickCount; }
    }
    private Block surface(){
        Block feet=level().getBlockState(blockPosition()).getBlock();
        return snow(feet) ? feet
                : level().getBlockState(BlockPos.containing(getX(),getY()-0.12,getZ())).getBlock();
    }
    private boolean snow(Block b){return b instanceof SnowLayerBlock||b.defaultBlockState().is(SNOW_SURFACES);}
    public boolean snowAt(double x,double y,double z){
        for(double depth:new double[]{0.02,-0.16,-0.45}){
            if(snow(level().getBlockState(BlockPos.containing(x,y+depth,z)).getBlock()))return true;
        }
        return false;
    }
    private boolean ice(Block b){return b==Blocks.ICE||b==Blocks.PACKED_ICE||b==Blocks.BLUE_ICE||b==Blocks.FROSTED_ICE;}
    @Override public void tick(){
        super.tick();
        if(level().isClientSide){
            previousTrackDistance=trackDistance;trackDistance+=speed();
            if(lerpSteps>0){
                setPos(Mth.lerp(1.0/lerpSteps,getX(),lx),Mth.lerp(1.0/lerpSteps,getY(),ly),Mth.lerp(1.0/lerpSteps,getZ(),lz));
                float yawChange=Mth.wrapDegrees(lyaw-getYRot())/lerpSteps;
                setYRot(getYRot()+yawChange);
                Player rider=driver();
                if(rider!=null){rider.setYRot(Mth.wrapDegrees(rider.getYRot()+yawChange));rider.setYBodyRot(rider.getYRot());}
                setXRot(Mth.lerp(1F/lerpSteps,getXRot(),lpitch)); lerpSteps--;
            }
            return;
        }
        Player driver=driver();
        if(driver!=previousDriver){
            if(driver!=null){controls=0;lastInput=-100;}
            previousDriver=driver;
        }
        if(driver==null||tickCount-lastInput>12)controls=0;
        boolean water=isInWater();
        if(water && driver!=null && isUnderWater()){ejectPassengers();driver=null;controls=0;}
        boolean powered=driver!=null && fuel()>0 && !water;
        entityData.set(ENGINE,powered);
        boolean groundBefore=onGround()||level().getBlockCollisions(this,getBoundingBox().move(0,-0.045,0)).iterator().hasNext();
        Block ground=surface();
        SnowmobilePhysics.Surface terrain=ice(ground)?SnowmobilePhysics.ICE:snow(ground)?SnowmobilePhysics.SNOW:SnowmobilePhysics.LAND;
        if(terrain==SnowmobilePhysics.LAND){
            float slipperiness=Mth.clamp((ground.getFriction()-0.6F)/0.4F,0F,1F);
            float grip=1F-slipperiness*(1F-0.64F);
            terrain=new SnowmobilePhysics.Surface(0.23F,grip*grip,0.025F);
        }
        SnowmobilePhysics.Motion motion=physics.tick(terrain,getYRot(),groundBefore,powered,water,controls);
        if(powered && (controls&3)!=0)setFuel(fuel()-1);
        else if(powered&&tickCount%5==0)setFuel(fuel()-1);
        setYRot(Mth.wrapDegrees(getYRot()+motion.yawChange()));
        if(driver!=null){driver.setYRot(Mth.wrapDegrees(driver.getYRot()+motion.yawChange()));driver.setYBodyRot(driver.getYRot());}
        entityData.set(STEER,motion.steering());entityData.set(DRIFT,motion.drifting());
        if(groundBefore)verticalSpeed=-0.16;
        else verticalSpeed=Math.max(-1.2,verticalSpeed-0.08);
        if(water)verticalSpeed=Math.max(-0.12,verticalSpeed);
        if(isNoGravity())verticalSpeed=0;
        Vec3 before=position();
        setDeltaMovement(motion.x(),verticalSpeed,motion.z());
        move(MoverType.SELF,getDeltaMovement());
        Vec3 travelled=position().subtract(before);
        physics.afterMove(travelled.x,travelled.z,horizontalCollision);
        boolean groundAfter=onGround()||level().getBlockCollisions(this,getBoundingBox().move(0,-0.045,0)).iterator().hasNext();
        if(groundBefore&&!groundAfter)verticalSpeed=Math.min(Math.max(0,recentRise),Math.abs(physics.engineSpeed())*0.45F);
        else if(groundAfter)verticalSpeed=0;
        else if(verticalCollision)verticalSpeed=Math.min(0,verticalSpeed);
        recentRise=Math.max(0,travelled.y);
        float v=physics.actualSpeed();
        entityData.set(SPEED,v);
        setDeltaMovement(travelled.x,verticalSpeed,travelled.z);
        if(driver!=null && tickCount%10==0)
            driver.displayClientMessage(Component.translatable("snowmobile.daldonsgadgets.hud",Math.round(Math.abs(v)*72),Math.round(fuel()*100F/MAX_FUEL)),true);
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
