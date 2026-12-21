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
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.network.NetworkHooks;

public final class SnowmobileEntity extends Entity {
    private static final TagKey<Block> SNOW_SURFACES = TagKey.create(Registries.BLOCK, new ResourceLocation(Gadgets.ID,"snowmobile_snow"));
    public static final float MODEL_SCALE = 1.27F;
    public static final double SEAT_Y = 0.62, SEAT_Z = 0.43;
    private static final EntityDataAccessor<Integer> COLOR = SynchedEntityData.defineId(SnowmobileEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DRIFT_CHARGE = SynchedEntityData.defineId(SnowmobileEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> BOOSTING = SynchedEntityData.defineId(SnowmobileEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Float> SPEED = SynchedEntityData.defineId(SnowmobileEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> STEER = SynchedEntityData.defineId(SnowmobileEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> DRIFT = SynchedEntityData.defineId(SnowmobileEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> ENGINE = SynchedEntityData.defineId(SnowmobileEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Float> TERRAIN_PITCH=SynchedEntityData.defineId(SnowmobileEntity.class,EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> TERRAIN_ROLL=SynchedEntityData.defineId(SnowmobileEntity.class,EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> TERRAIN_HEIGHT=SynchedEntityData.defineId(SnowmobileEntity.class,EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> HEADLIGHT=SynchedEntityData.defineId(SnowmobileEntity.class,EntityDataSerializers.BOOLEAN);
    private float pitchVisual,rollVisual,heightVisual,prevPitchVisual,prevRollVisual,prevHeightVisual;
    private float displacementPitch,displacementRoll,displacementHeight,bounce;
    private boolean allContacts=true;
    private float damage;
    private float trackDistance, previousTrackDistance;
    private final SnowmobilePhysics physics=new SnowmobilePhysics();
    private double verticalSpeed;
    private Block lastSurface=Blocks.SNOW_BLOCK;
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
        entityData.define(COLOR,-1);entityData.define(DRIFT_CHARGE,0);entityData.define(BOOSTING,false);
        entityData.define(SPEED,0F);
        entityData.define(STEER,0F); entityData.define(ENGINE,false); entityData.define(DRIFT,false);
        entityData.define(TERRAIN_PITCH,0F);entityData.define(TERRAIN_ROLL,0F);entityData.define(TERRAIN_HEIGHT,0F);entityData.define(HEADLIGHT,false);
    }
    public int color(){return entityData.get(COLOR);}
    public void setColor(int color){entityData.set(COLOR,color>=0&&color<16?color:-1);}
    public int driftCharge(){return entityData.get(DRIFT_CHARGE);}
    public boolean boosting(){return entityData.get(BOOSTING);}
    public float speed(){ return entityData.get(SPEED); }
    public float steer(){ return entityData.get(STEER); }
    public boolean drifting(){return entityData.get(DRIFT);}
    public float trackDistance(float partial){return Mth.lerp(partial,previousTrackDistance,trackDistance);}
    public boolean headlightActive(){return entityData.get(HEADLIGHT);}
    public java.util.Set<BlockPos> headlightPositions(){
        java.util.Set<BlockPos> positions=new java.util.HashSet<>();
        double angle=Math.toRadians(getYRot());
        double dx=-Math.sin(angle),dz=Math.cos(angle);
        // Keep a light close to the nose and another farther down the beam.
        for(double distance:new double[]{1.65,3.8,5.5}){
            BlockPos base=BlockPos.containing(getX()+dx*distance,getY()+0.65+terrainHeight(1),getZ()+dz*distance);
            for(int up=0;up<=2;up++){
                BlockPos pos=base.above(up);
                if(!level().hasChunkAt(pos))break;
                BlockState state=level().getBlockState(pos);
                if(state.isAir()||state.is(Gadgets.SNOWMOBILE_LIGHT.get())){
                    positions.add(pos);break;
                }
            }
        }
        return positions;
    }
    public float terrainPitch(float partial){return level().isClientSide?Mth.lerp(partial,prevPitchVisual,pitchVisual):entityData.get(TERRAIN_PITCH);}
    public float terrainRoll(float partial){return level().isClientSide?Mth.lerp(partial,prevRollVisual,rollVisual):entityData.get(TERRAIN_ROLL);}
    public float terrainHeight(float partial){return level().isClientSide?Mth.lerp(partial,prevHeightVisual,heightVisual):entityData.get(TERRAIN_HEIGHT);}
    public boolean isSnowSurface(BlockState state){return state.getBlock() instanceof SnowLayerBlock||state.is(SNOW_SURFACES);}
    public boolean engine(){ return entityData.get(ENGINE); }
    public Player driver(){ return getFirstPassenger() instanceof Player p ? p : null; }
    public void input(Player sender,int mask) {
        if(driver()==sender){ controls=mask & 31; lastInput=tickCount; }
    }
    private Block surface(){
        // Sample the contact footprint, not just the center point. The center
        // can be over air while the track is still supporting the vehicle.
        Block fallback=null;
        int[][] probes={{0,0},{1,0},{-1,0},{0,1},{0,-1}};
        for(int[] probe:probes){
            double x=getX()+probe[0]*0.55,z=getZ()+probe[1]*0.55;
            for(double depth:new double[]{0.03,-0.13,-0.55,-1.05}){
                BlockPos pos=BlockPos.containing(x,getY()+depth,z);
                BlockState state=level().getBlockState(pos);
                if(isSnowSurface(state)||ice(state.getBlock()))return state.getBlock();
                if(!state.isAir()&&!state.getCollisionShape(level(),pos).isEmpty()){
                    if(fallback==null)fallback=state.getBlock();
                    break;
                }
            }
        }
        if(fallback!=null)lastSurface=fallback;
        return lastSurface;
    }
    private boolean supported(){
        return level().getBlockCollisions(this,getBoundingBox().move(0,-0.045,0)).iterator().hasNext();
    }
    // Distance to a genuine solid contact below the chassis. A one-block
    // step down is terrain-following; a cliff remains a normal fall.
    private double supportDrop(double maxDrop){
        AABB box=getBoundingBox();
        AABB sweep=box.expandTowards(0,-maxDrop-0.002,0);
        double top=Double.NEGATIVE_INFINITY;
        for(VoxelShape shape:level().getBlockCollisions(this,sweep)){
            for(AABB b:shape.toAabbs()){
                if(b.maxX>box.minX+1e-5&&b.minX<box.maxX-1e-5
                        &&b.maxZ>box.minZ+1e-5&&b.minZ<box.maxZ-1e-5
                        &&b.maxY<=box.minY+1e-5&&b.maxY>=box.minY-maxDrop-1e-5)
                    top=Math.max(top,b.maxY);
            }
        }
        return Double.isFinite(top)?Math.max(0,box.minY-top):Double.POSITIVE_INFINITY;
    }
    private boolean snow(Block b){return isSnowSurface(b.defaultBlockState());}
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
            prevPitchVisual=pitchVisual;prevRollVisual=rollVisual;prevHeightVisual=heightVisual;
            pitchVisual=TerrainPose.approach(pitchVisual,entityData.get(TERRAIN_PITCH),9F);
            rollVisual=TerrainPose.approach(rollVisual,entityData.get(TERRAIN_ROLL),9F);
            double priorBaseY=getY();
            if(lerpSteps>0){
                setPos(Mth.lerp(1.0/lerpSteps,getX(),lx),Mth.lerp(1.0/lerpSteps,getY(),ly),Mth.lerp(1.0/lerpSteps,getZ(),lz));
                float yawChange=Mth.wrapDegrees(lyaw-getYRot())/lerpSteps;
                setYRot(getYRot()+yawChange);
                setXRot(Mth.lerp(1F/lerpSteps,getXRot(),lpitch)); lerpSteps--;
            }
            // Smooth the actual world-space chassis height, not just its offset.
            heightVisual=TerrainPose.smoothOffset(heightVisual,priorBaseY,getY(),entityData.get(TERRAIN_HEIGHT),0.40F);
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
        boolean powered=driver!=null && !water;
        entityData.set(ENGINE,powered);
        boolean groundBefore=supported();
        boolean nearSupport=!groundBefore&&!water&&!isNoGravity()&&TerrainPose.isStepDown(supportDrop(TerrainPose.MAX_STEP_DOWN));
        Block ground=surface();
        lastSurface=ground;
        SnowmobilePhysics.Surface terrain=ice(ground)?SnowmobilePhysics.ICE:snow(ground)?SnowmobilePhysics.SNOW:SnowmobilePhysics.LAND;
        if(terrain==SnowmobilePhysics.LAND){
            float slipperiness=Mth.clamp((ground.getFriction()-0.6F)/0.4F,0F,1F);
            float grip=1F-slipperiness*(1F-0.84F);
            terrain=new SnowmobilePhysics.Surface(SnowmobilePhysics.LAND.topSpeed(),grip*grip,SnowmobilePhysics.LAND.rollingDrag());
        }
        SnowmobilePhysics.Motion motion=physics.tick(terrain,getYRot(),groundBefore||nearSupport,powered,water,controls);
        setYRot(Mth.wrapDegrees(getYRot()+motion.yawChange()));
        if(driver!=null)driver.setYBodyRot(getYRot());
        entityData.set(STEER,motion.steering());
        if(groundBefore||nearSupport)verticalSpeed=-0.10;
        else verticalSpeed=Math.max(-1.2,verticalSpeed-0.08);
        if(water)verticalSpeed=Math.max(-0.12,verticalSpeed);
        if(isNoGravity())verticalSpeed=0;
        Vec3 before=position();
        // Smaller horizontal collision steps keep fast travel from skipping
        // short ledges. The vanilla step-up solver still handles climbing.
        setDeltaMovement(motion.x(),verticalSpeed,motion.z());
        int substeps=Math.max(1,(int)Math.ceil(Math.hypot(motion.x(),motion.z())/0.55));
        boolean hitWall=false, followedGround=groundBefore||nearSupport;
        for(int i=0;i<substeps;i++){
            double dy=followedGround&&!water&&!isNoGravity()?-0.10:verticalSpeed/substeps;
            move(MoverType.SELF,new Vec3(motion.x()/substeps,dy,motion.z()/substeps));
            hitWall|=horizontalCollision;
            boolean hasSupport=supported();
            if(followedGround&&!water&&!isNoGravity()&&!hasSupport){
                double drop=supportDrop(TerrainPose.MAX_STEP_DOWN);
                if(TerrainPose.isStepDown(drop)&&drop>0.001){
                    move(MoverType.SELF,new Vec3(0,-drop-0.002,0));
                    hasSupport=supported();
                }
            }
            followedGround=hasSupport;
            if(hitWall)break;
        }
        Vec3 travelled=position().subtract(before);
        physics.afterMove(travelled.x,travelled.z,hitWall);
        entityData.set(DRIFT,physics.drifting());entityData.set(DRIFT_CHARGE,physics.driftCharge());entityData.set(BOOSTING,physics.boosting());
        boolean groundAfter=followedGround;
        double landingSpeed=verticalSpeed;
        if(groundAfter)verticalSpeed=0;
        else if(groundBefore||nearSupport)verticalSpeed=-0.10;
        else if(verticalCollision)verticalSpeed=Math.min(0,verticalSpeed);
        if(Math.abs(physics.actualSpeed())>0.02F||!groundAfter||tickCount%4==0){
            SnowmobileDisplacement.Sample contact=SnowmobileDisplacement.scan(level(),this);
            TerrainPose.Pose target=contact.pose();
            if(contact.anyGround()){
                displacementPitch=TerrainPose.approach(displacementPitch,target.pitch(),9F);
                displacementRoll=TerrainPose.approach(displacementRoll,target.roll(),9F);
                // Do not keep a stale negative contact offset after the
                // chassis itself has descended onto the lower block.
                if(travelled.y < -0.15 && groundAfter)displacementHeight=target.height();
                else displacementHeight=TerrainPose.approach(displacementHeight,target.height(),0.24F);
            }else{
                displacementPitch=TerrainPose.approach(displacementPitch,0,3F);
                displacementRoll=TerrainPose.approach(displacementRoll,0,3F);
                displacementHeight=TerrainPose.approach(displacementHeight,0,0.10F);
            }
            if(contact.allGround()&&!allContacts&&!groundBefore&&!nearSupport&&landingSpeed<-0.32){
                bounce=(float)Math.min(0.045,-landingSpeed*0.07);
                level().playSound(null,blockPosition(),net.minecraft.sounds.SoundEvents.IRON_TRAPDOOR_CLOSE,net.minecraft.sounds.SoundSource.NEUTRAL,0.35F,0.68F);
            }
            allContacts=contact.allGround();
        }
        bounce=TerrainPose.approach(bounce,0,0.037F);
        entityData.set(TERRAIN_PITCH,displacementPitch);
        entityData.set(TERRAIN_ROLL,displacementRoll);
        entityData.set(TERRAIN_HEIGHT,displacementHeight-bounce);
        long time=level().getDayTime()%24000L;
        boolean night=powered&&level().dimensionType().hasSkyLight()&&(time>=12500&&time<=23500);
        entityData.set(HEADLIGHT,night);
        if(night){
            for(BlockPos lamp:headlightPositions()){
                if(level().getBlockState(lamp).isAir())
                    level().setBlock(lamp,Gadgets.SNOWMOBILE_LIGHT.get().defaultBlockState(),Block.UPDATE_ALL);
            }
        }
        float v=physics.actualSpeed();
        entityData.set(SPEED,v);
        setDeltaMovement(travelled.x,verticalSpeed,travelled.z);
    }
    @Override public void lerpTo(double x,double y,double z,float yaw,float pitch,int steps,boolean teleport){
        if(teleport){setPos(x,y,z);setYRot(yaw);setXRot(pitch);lerpSteps=0;return;}
        lx=x;ly=y;lz=z;lyaw=yaw;lpitch=pitch;lerpSteps=Math.max(1,Math.min(2,steps));
    }
    @Override public boolean isPickable(){return !isRemoved();}
    @Override public boolean canBeCollidedWith(){return !isRemoved();}
    @Override public boolean isPushable(){return false;}
    @Override protected boolean canAddPassenger(Entity entity){return getPassengers().isEmpty()&&entity instanceof Player;}
    @Override protected void positionRider(Entity passenger, MoveFunction move){
        if(!hasPassenger(passenger))return;
        // Rotate the seat anchor with the chassis before transforming to world yaw.
        double roll=Math.toRadians(terrainRoll(1)),pitch=Math.toRadians(terrainPitch(1));
        double y=SEAT_Y,z=SEAT_Z;
        double x=-Math.sin(roll)*y;y*=Math.cos(roll);
        double yp=y*Math.cos(pitch)-z*Math.sin(pitch);
        double zp=y*Math.sin(pitch)+z*Math.cos(pitch);
        double rad=Math.toRadians(180-getYRot());
        move.accept(passenger,getX()+Math.cos(rad)*x+Math.sin(rad)*zp,
            getY()+terrainHeight(1)+yp,getZ()-Math.sin(rad)*x+Math.cos(rad)*zp);
    }
    private ItemStack asItem(){
        return new ItemStack(color()<0?Gadgets.SNOWMOBILE.get():Gadgets.SNOWMOBILE_COLORS.get(DyeColor.byId(color())).get());
    }
    @Override public ItemStack getPickResult(){return asItem();}
    @Override public InteractionResult interact(Player player,InteractionHand hand){
        ItemStack held=player.getItemInHand(hand);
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
    @Override protected void readAdditionalSaveData(CompoundTag tag){damage=tag.getFloat("Damage");setColor(tag.contains("Color")?tag.getInt("Color"):-1);}
    @Override protected void addAdditionalSaveData(CompoundTag tag){tag.putFloat("Damage",damage);tag.putInt("Color",color());}
    @Override public Packet<ClientGamePacketListener> getAddEntityPacket(){return NetworkHooks.getEntitySpawningPacket(this);}
}

