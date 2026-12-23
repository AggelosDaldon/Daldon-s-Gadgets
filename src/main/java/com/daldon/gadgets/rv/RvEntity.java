package com.daldon.gadgets.rv;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.*;
import net.minecraft.util.Mth;
import net.minecraft.world.*;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.*;
import net.minecraftforge.network.NetworkHooks;
public final class RvEntity extends Entity {
 // Flags: door, interior, headlights, engine.
 private static final EntityDataAccessor<Integer> FLAGS=SynchedEntityData.defineId(RvEntity.class,EntityDataSerializers.INT);
 private static final EntityDataAccessor<Integer> DRIVER=SynchedEntityData.defineId(RvEntity.class,EntityDataSerializers.INT);
 private static final EntityDataAccessor<Integer> REST=SynchedEntityData.defineId(RvEntity.class,EntityDataSerializers.INT);
 private static final EntityDataAccessor<Float> SPEED=SynchedEntityData.defineId(RvEntity.class,EntityDataSerializers.FLOAT);
 private static final EntityDataAccessor<Float> STEER=SynchedEntityData.defineId(RvEntity.class,EntityDataSerializers.FLOAT);
 private static final EntityDataAccessor<Boolean> BRAKE=SynchedEntityData.defineId(RvEntity.class,EntityDataSerializers.BOOLEAN);
 private UUID driverUUID,restUUID;
 private int controls,lastInput=-100,lerp;
 private double lx,ly,lz;
 private float lyaw,velocity,steering,visualDoor,oldDoor,wheel,oldWheel;
 private double vertical;
 private final Set<UUID> occupants=new HashSet<>();
 private final SimpleContainer fridge=new SimpleContainer(27){
  @Override public boolean stillValid(Player p){return !RvEntity.this.isRemoved()&&p.distanceToSqr(RvEntity.this)<100&&RvEntity.this.inside(p.position());}
 };
 private final SimpleContainer cargo=new SimpleContainer(54){
  @Override public boolean stillValid(Player p){return !RvEntity.this.isRemoved()&&p.distanceToSqr(RvEntity.this)<100&&RvEntity.this.inside(p.position());}
 };
 public RvEntity(EntityType<? extends RvEntity> t,Level l){super(t,l);setNoGravity(true);}
 @Override protected void defineSynchedData(){entityData.define(FLAGS,0);entityData.define(DRIVER,-1);entityData.define(REST,-1);entityData.define(SPEED,0F);entityData.define(STEER,0F);entityData.define(BRAKE,false);}
 public boolean flag(int b){return (entityData.get(FLAGS)&b)!=0;}
 private void flag(int b,boolean set){entityData.set(FLAGS,set?entityData.get(FLAGS)|b:entityData.get(FLAGS)&~b);}
 public boolean doorOpen(){return flag(1);}
 public float door(float partial){return Mth.lerp(partial,oldDoor,visualDoor);}
 public boolean interiorLights(){return flag(2);}
 public boolean headlights(){return flag(4);}
 public boolean engine(){return flag(8);}
 public float speed(){return entityData.get(SPEED);}
 public float steer(){return entityData.get(STEER);}
 public boolean brake(){return entityData.get(BRAKE);}
 public float wheel(float p){return Mth.lerp(p,oldWheel,wheel);}
 public Player driver(){for(Entity e:getPassengers())if(e instanceof Player p&&(e.getId()==entityData.get(DRIVER)||!level().isClientSide&&e.getUUID().equals(driverUUID)))return p;return null;}
 public void input(Player p,int n){if(p==driver()){controls=n&31;lastInput=tickCount;}}
 public Vec3 toLocal(Vec3 p){return p.subtract(position()).yRot(getYRot()*Mth.DEG_TO_RAD);}
 public Vec3 toWorld(Vec3 p){return position().add(p.yRot(-getYRot()*Mth.DEG_TO_RAD));}
 public boolean inside(Vec3 p){Vec3 q=toLocal(p);return Math.abs(q.x)<1.50&&q.z>RvLayout.REAR&&q.z<3.32&&q.y>.53&&q.y<3.18;}
 static AABB worldBox(AABB b,Vec3 origin,float angle){
  double ax=Double.POSITIVE_INFINITY,az=ax,bx=Double.NEGATIVE_INFINITY,bz=bx;
  for(double x:new double[]{b.minX,b.maxX})for(double z:new double[]{b.minZ,b.maxZ}){
   Vec3 p=new Vec3(x,0,z).yRot(-angle*Mth.DEG_TO_RAD).add(origin);
   ax=Math.min(ax,p.x);az=Math.min(az,p.z);bx=Math.max(bx,p.x);bz=Math.max(bz,p.z);
  }
  return new AABB(ax,origin.y+b.minY,az,bx,origin.y+b.maxY,bz);
 }
 public void updateBounds(){setBoundingBox(worldBox(new AABB(-1.88,0,-3.69,1.88,3.54,3.81),position(),getYRot()));}
 @Override public AABB getBoundingBoxForCulling(){return getBoundingBox().inflate(.3);}
 @Override public boolean shouldRenderAtSqrDistance(double d){return d<192*192;}
 @Override public boolean isPickable(){return !isRemoved();}
 @Override public boolean canBeCollidedWith(){return false;}
 @Override public boolean isPushable(){return false;}
 private boolean blocked(AABB b){return level().getBlockCollisions(this,b).iterator().hasNext();}
 public boolean clearAt(Vec3 p,float yaw){
  // Segment the body rather than collision-testing a huge bounding square when turning.
  for(double z=-3.52;z<3.50;z+=.75){
   AABB box=worldBox(new AABB(-1.48,.20,z,1.48,3.25,Math.min(3.71,z+.75)),p,yaw);
   if(!level().hasChunkAt(BlockPos.containing(box.minX,p.y,box.minZ))||!level().hasChunkAt(BlockPos.containing(box.maxX,p.y,box.maxZ))||blocked(box))return false;
  }
  return true;
 }
 private double support(Vec3 p,float yaw){
  double top=Double.NEGATIVE_INFINITY;
  for(double x:new double[]{-1.17,1.17})for(double z:new double[]{-2.25,2.50}){
   Vec3 q=p.add(new Vec3(x,0,z).yRot(-yaw*Mth.DEG_TO_RAD));
   if(!level().hasChunkAt(BlockPos.containing(q)))continue;
   AABB scan=new AABB(q.x-.25,p.y-1.12,q.z-.25,q.x+.25,p.y+1.02,q.z+.25);
   for(var sh:level().getBlockCollisions(this,scan))for(AABB b:sh.toAabbs())if(b.maxY<=p.y+1.01)top=Math.max(top,b.maxY);
  }
  return top;
 }
 private Map<Player,Vec3> collect(){
  Map<Player,Vec3> result=new HashMap<>();Set<UUID> next=new HashSet<>();
  for(Player p:level().getEntitiesOfClass(Player.class,getBoundingBox().inflate(1.0),a->!a.isSpectator()&&!a.isPassenger()&&!a.getAbilities().flying)){
   if(level().isClientSide&&!p.isLocalPlayer())continue;
   Vec3 q=toLocal(p.position());boolean known=occupants.contains(p.getUUID());
   if(q.y<(known?.48:.73)||q.y>2.42||q.z<-3.42||q.z>3.32)continue;
   if(doorOpen()&&q.x>1.18&&q.z>RvLayout.DOOR_MIN+.25&&q.z<RvLayout.DOOR_MAX-.25)continue;
   if(Math.abs(q.x)>(known?1.50:1.39))continue;
   next.add(p.getUUID());result.put(p,q);
  }
  occupants.clear();occupants.addAll(next);return result;
 }
 private void carry(Map<Player,Vec3> people){
  for(var entry:people.entrySet()){
   Player p=entry.getKey();Vec3 q=entry.getValue();
   boolean floor=q.y<RvLayout.FLOOR+.055;q=new Vec3(q.x,Math.max(RvLayout.FLOOR,q.y),q.z);
   Vec3 target=toWorld(q);
   if(target.distanceToSqr(p.position())>1e-8)p.setPos(target.x,target.y,target.z);
   p.fallDistance=0;
   if(floor){p.setOnGround(true);Vec3 v=p.getDeltaMovement();if(v.y<0)p.setDeltaMovement(v.x,0,v.z);}
  }
 }
 public Set<BlockPos> lightPositions(){
  Set<BlockPos> out=new HashSet<>();
  if(interiorLights())for(double z:new double[]{-2.3,-.4,1.45})out.add(BlockPos.containing(toWorld(new Vec3(0,2.50,z))));
  if(headlights())for(double z:new double[]{4.1,6.0,8.0,10.0})for(double x:new double[]{-.83,.83})out.add(BlockPos.containing(toWorld(new Vec3(x,1.1,z))));
  return out;
 }
 @Override public void tick(){
  super.tick();updateBounds();var people=collect();
  if(level().isClientSide){
   oldWheel=wheel;wheel+=speed()*95;oldDoor=visualDoor;visualDoor=Mth.approach(visualDoor,doorOpen()?1:0,.14F);
   if(lerp>0){setPos(getX()+(lx-getX())/lerp,getY()+(ly-getY())/lerp,getZ()+(lz-getZ())/lerp);setYRot(Mth.rotLerp(1f/lerp,getYRot(),lyaw));lerp--;}
   updateBounds();carry(people);return;
  }
  Player driver=driver();int d=driver==null?-1:driver.getId();entityData.set(DRIVER,d);
  if(driver==null){driverUUID=null;controls=0;flag(8,false);}
  int rest=-1;for(Entity e:getPassengers())if(e.getUUID().equals(restUUID))rest=e.getId();entityData.set(REST,rest);if(rest==-1)restUUID=null;
  if(tickCount-lastInput>12)controls=0;
  boolean handbrake=(controls&16)!=0||doorOpen()||!engine();
  boolean powered=driver!=null&&engine()&&!doorOpen()&&!isInWater();
  float target=powered&&!handbrake?((controls&1)!=0?.49f:(controls&2)!=0?-.19f:0):0;
  velocity=Mth.approach(velocity,target,handbrake?.075f:target==0?.014f:.018f);
  float st=powered?((controls&4)!=0?1:(controls&8)!=0?-1:0):0;
  steering=Mth.approach(steering,st,.22f);
  float oldYaw=getYRot(),candidateYaw=oldYaw+steering*(velocity<0?-1:1)*Math.min(2.6f,Math.abs(velocity)*8.0f);
  Vec3 old=position(),p=old.add(Vec3.directionFromRotation(0,candidateYaw).scale(velocity));
  double support=support(p,candidateYaw);
  if(Double.isFinite(support)&&support>=old.y-.48){p=new Vec3(p.x,support+.006,p.z);vertical=0;}
  else{vertical=Math.max(-.70,vertical-.065);double y=old.y+vertical;if(Double.isFinite(support)&&y<support+.006){y=support+.006;vertical=0;}p=new Vec3(p.x,y,p.z);}
  if(clearAt(p,candidateYaw)&&level().getEntitiesOfClass(RvEntity.class,worldBox(new AABB(-1.5,.1,-3.5,1.5,3.25,3.7),p,candidateYaw),r->r!=this).isEmpty()){
   setYRot(candidateYaw);setPos(p.x,p.y,p.z);
  }else{
   velocity=0;steering=0;double y=old.y+Math.min(0,vertical);Vec3 fall=new Vec3(old.x,y,old.z);if(clearAt(fall,oldYaw))setPos(fall.x,fall.y,fall.z);else vertical=0;
  }
  updateBounds();carry(people);
  entityData.set(SPEED,velocity);entityData.set(STEER,steering);entityData.set(BRAKE,handbrake||(controls&2)!=0);
  setDeltaMovement(position().subtract(old));
  if(tickCount%3==0)for(BlockPos pos:lightPositions())if(level().hasChunkAt(pos)&&level().getBlockState(pos).isAir())level().setBlock(pos,RvRegistry.LIGHT.get().defaultBlockState(),3);
 }
 @Override public void lerpTo(double x,double y,double z,float yaw,float pitch,int steps,boolean teleport){
  if(teleport&&position().distanceToSqr(new Vec3(x,y,z))>100){setPos(x,y,z);setYRot(yaw);updateBounds();lerp=0;return;}
  lx=x;ly=y;lz=z;lyaw=yaw;lerp=2;
 }
 @Override protected boolean canAddPassenger(Entity e){return getPassengers().size()<2&&e instanceof Player;}
 @Override protected void positionRider(Entity e,MoveFunction move){
  if(!hasPassenger(e))return;boolean rest=e.getId()==entityData.get(REST)||e.getUUID().equals(restUUID);
  Vec3 q=toWorld(rest?new Vec3(-.72,1.23,-2.62):new Vec3(-.70,1.31,2.08));move.accept(e,q.x,q.y,q.z);e.fallDistance=0;
  if(e instanceof LivingEntity living){living.yBodyRot=getYRot();living.yBodyRotO=getYRot();}
 }
 @Override public Vec3 getDismountLocationForPassenger(LivingEntity e){return toWorld(new Vec3(.20,RvLayout.FLOOR+.03,1.15));}
 public void dashboard(Player p,int action){
  if(action==0){if(doorOpen()){p.displayClientMessage(Component.literal("Close the door before driving."),true);return;}flag(8,!engine());if(!engine())controls=0;}
  else if(action==1)flag(4,!headlights());else if(action==2)flag(2,!interiorLights());else return;
  level().playSound(null,blockPosition(),SoundEvents.LEVER_CLICK,SoundSource.BLOCKS,.65F,1F);
  p.displayClientMessage(Component.literal(action==0?(engine()?"Engine on":"Engine off"):action==1?(headlights()?"Headlights on":"Headlights off"):(interiorLights()?"Cabin lights on":"Cabin lights off")),true);
 }
 public Optional<String> aim(Player p){
  Vec3 a=toLocal(p.getEyePosition()),b=toLocal(p.getEyePosition().add(p.getLookAngle().scale(5)));
  double best=Double.POSITIVE_INFINITY;String result=null;
  boolean inside=inside(p.position());
  for(var t:RvLayout.TARGETS){
   if(!inside&&!t.name().equals("door")&&!t.name().equals("entry"))continue;
   var hit=t.bounds().clip(a,b);if(hit.isPresent()){double v=a.distanceToSqr(hit.get());if(v<best){result=t.name();best=v;}}
  }
  return Optional.ofNullable(result);
 }
 @Override public InteractionResult interactAt(Player p,Vec3 hit,InteractionHand hand){return interact(p,hand);}
 @Override public InteractionResult interact(Player p,InteractionHand hand){
  if(hand!=InteractionHand.MAIN_HAND)return InteractionResult.PASS;
  if(p.isShiftKeyDown()&&!inside(p.position())&&p.getItemInHand(hand).isEmpty()&&Math.abs(speed())<.015&&p.mayBuild()){
   if(!level().isClientSide){
    if(isVehicle()||!occupants.isEmpty()||!cargo.isEmpty()||!fridge.isEmpty()){p.displayClientMessage(Component.literal("Empty the cargo and let everyone exit first."),true);return InteractionResult.CONSUME;}
    ItemStack s=new ItemStack(RvRegistry.ITEM.get());if(!p.addItem(s))p.drop(s,false);discard();
   }return InteractionResult.sidedSuccess(level().isClientSide);
  }
  String chosen=aim(p).orElse("");
  if(chosen.isEmpty())return InteractionResult.PASS;
  if(level().isClientSide)return InteractionResult.SUCCESS;
  boolean parked=Math.abs(speed())<.035;
  switch(chosen){
   case "door" -> {if(parked){flag(1,!doorOpen());level().playSound(null,blockPosition(),doorOpen()?SoundEvents.IRON_DOOR_OPEN:SoundEvents.IRON_DOOR_CLOSE,SoundSource.BLOCKS,.65f,.85f);}else p.displayClientMessage(Component.literal("Stop before opening the door."),true);}
   case "entry" -> {if(parked){if(!doorOpen()){flag(1,true);level().playSound(null,blockPosition(),SoundEvents.IRON_DOOR_OPEN,SoundSource.BLOCKS,.65f,.85f);}else {Vec3 dst=toWorld(inside(p.position())?new Vec3(2.12,.52,-.20):new Vec3(.79,RvLayout.FLOOR+.02,-.20));if(level().noCollision(p,p.getBoundingBox().move(dst.subtract(p.position())))){p.setPos(dst.x,dst.y,dst.z);p.fallDistance=0;}}}}
   case "driver" -> {if(parked&&driver()==null){driverUUID=p.getUUID();entityData.set(DRIVER,p.getId());if(!p.startRiding(this)){driverUUID=null;entityData.set(DRIVER,-1);}else p.displayClientMessage(Component.literal("WASD drive • Space brake • I engine • L headlights • K cabin lights"),false);}}
   case "engine" -> {if(driver()==null||driver()==p)dashboard(p,0);}
   case "headlights" -> dashboard(p,1);
   case "interior" -> dashboard(p,2);
   case "cargo" -> {if(p instanceof ServerPlayer sp)NetworkHooks.openScreen(sp,new SimpleMenuProvider((id,inv,user)->ChestMenu.sixRows(id,inv,cargo),Component.literal("Expedition RV • Storage")));}
   case "fridge" -> {if(p instanceof ServerPlayer sp)NetworkHooks.openScreen(sp,new SimpleMenuProvider((id,inv,user)->ChestMenu.threeRows(id,inv,fridge),Component.literal("Expedition RV • Fridge")));}
   case "bed" -> {if(parked&&restUUID==null){restUUID=p.getUUID();entityData.set(REST,p.getId());if(!p.startRiding(this)){restUUID=null;entityData.set(REST,-1);}else p.displayClientMessage(Component.literal("Resting on the bed • Shift to stand"),true);}}
  }
  return InteractionResult.CONSUME;
 }
 @Override public boolean hurt(DamageSource s,float a){return false;}
 @Override protected void readAdditionalSaveData(CompoundTag t){
  entityData.set(FLAGS,t.getInt("Flags")&7);if(t.hasUUID("Driver"))driverUUID=t.getUUID("Driver");if(t.hasUUID("Rest"))restUUID=t.getUUID("Rest");
  ListTag list=t.getList("Cargo",10);for(int i=0;i<list.size();i++){CompoundTag n=list.getCompound(i);int slot=n.getInt("Slot");if(slot>=0&&slot<54)cargo.setItem(slot,ItemStack.of(n));}
  ListTag cold=t.getList("Fridge",10);for(int i=0;i<cold.size();i++){CompoundTag n=cold.getCompound(i);int slot=n.getInt("Slot");if(slot>=0&&slot<27)fridge.setItem(slot,ItemStack.of(n));}
 }
 @Override protected void addAdditionalSaveData(CompoundTag t){
  t.putInt("Flags",entityData.get(FLAGS)&7);if(driverUUID!=null)t.putUUID("Driver",driverUUID);if(restUUID!=null)t.putUUID("Rest",restUUID);
  ListTag list=new ListTag();for(int i=0;i<54;i++){ItemStack s=cargo.getItem(i);if(!s.isEmpty()){CompoundTag n=s.save(new CompoundTag());n.putInt("Slot",i);list.add(n);}}t.put("Cargo",list);
  ListTag cold=new ListTag();for(int i=0;i<27;i++){ItemStack s=fridge.getItem(i);if(!s.isEmpty()){CompoundTag n=s.save(new CompoundTag());n.putInt("Slot",i);cold.add(n);}}t.put("Fridge",cold);
 }
 @Override public Packet<ClientGamePacketListener> getAddEntityPacket(){return NetworkHooks.getEntitySpawningPacket(this);}
}
