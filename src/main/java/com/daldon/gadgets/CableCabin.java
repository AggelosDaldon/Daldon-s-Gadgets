package com.daldon.gadgets;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.*;
import net.minecraft.util.Mth;
import net.minecraft.world.*;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.*;
import net.minecraftforge.network.NetworkHooks;

public final class CableCabin extends Entity {
    static final EntityDataAccessor<Integer> DOOR=SynchedEntityData.defineId(CableCabin.class,EntityDataSerializers.INT);
    static final EntityDataAccessor<Boolean> STOPPED=SynchedEntityData.defineId(CableCabin.class,EntityDataSerializers.BOOLEAN);
    UUID route; List<CableRoute.Node> nodes=List.of();
    int node=0,next=1,direction=1,dwell=160,target=-1; double progress=0,speed=0;
    boolean stopped=true,evacuating=false;
    int lerpSteps;double lx,ly,lz;float lyaw;float lastDoor,visualDoor;
    public CableCabin(EntityType<? extends CableCabin> t,Level l){super(t,l);setNoGravity(true);}
    @Override protected void defineSynchedData(){entityData.define(DOOR,20);entityData.define(STOPPED,true);}
    void configure(CableRoute.Line line){route=line.id;nodes=line.nodes;Vec3 a=nodes.get(0).floor();setPos(a.x,a.y,a.z);setYRot(yawFor(0,1));}
    public float door(float partial){return Mth.lerp(partial,lastDoor,visualDoor)/20f;}
    public boolean canExit(){return evacuating||entityData.get(STOPPED)&&entityData.get(DOOR)>=18;}
    boolean atStation(int i){return stopped&&node==i;}
    void call(int i){if(i>=0&&i<nodes.size()&&nodes.get(i).station()){target=i;if(stopped)dwell=Math.min(dwell,20);}}
    float yawFor(int a,int b){Vec3 d=nodes.get(b).floor().subtract(nodes.get(a).floor());return (float)Math.toDegrees(Math.atan2(-d.x,d.z));}
    void announce(String s){for(Entity e:getPassengers())if(e instanceof Player p)CableLinkItem.msg(p,s);}
    void evacuate(){
        evacuating=true;
        if(!nodes.isEmpty()){int i=Math.max(0,Math.min(node,nodes.size()-1));while(i>0&&!nodes.get(i).station())i--;Vec3 p=nodes.get(i).floor();setPos(p.x,p.y,p.z);}
        ejectPassengers();discard();
    }
    @Override public void tick(){
        super.tick();
        if(level().isClientSide){
            lastDoor=visualDoor;visualDoor+=Mth.clamp(entityData.get(DOOR)-visualDoor,-2f,2f);
            if(lerpSteps>0){setPos(getX()+(lx-getX())/lerpSteps,getY()+(ly-getY())/lerpSteps,getZ()+(lz-getZ())/lerpSteps);setYRot(Mth.rotLerp(1f/lerpSteps,getYRot(),lyaw));lerpSteps--;}
            return;
        }
        ServerLevel l=(ServerLevel)level();CableRoute data=CableRoute.get(l);CableRoute.Line line=route==null?null:data.find(route);
        if(line==null||!getUUID().equals(line.cabin)||nodes.size()<2){evacuate();return;}
        if(tickCount%20==0){line.last=blockPosition();data.setDirty();}
        if(!stopped||target>=0||!getPassengers().isEmpty())CableService.ticket(l,blockPosition(),route);
        if(stopped){
            entityData.set(STOPPED,true);
            if(target==node)target=-1;
            boolean depart=target>=0||!getPassengers().isEmpty();
            if(depart&&dwell>0)dwell--;
            if(!depart)dwell=160;
            if(dwell>20||!depart){entityData.set(DOOR,Math.min(20,entityData.get(DOOR)+1));return;}
            if(entityData.get(DOOR)>0){entityData.set(DOOR,entityData.get(DOOR)-1);return;}
            if(target>=0)direction=target>node?1:-1;else if(node==0)direction=1;else if(node==nodes.size()-1)direction=-1;
            next=node+direction;stopped=false;entityData.set(STOPPED,false);
            l.playSound(null,blockPosition(),SoundEvents.NOTE_BLOCK_BELL.value(),SoundSource.BLOCKS,.7f,1f);
            announce("Cable car departing.");
        }
        Vec3 a=nodes.get(node).floor(),b=nodes.get(next).floor();double length=a.distanceTo(b);
        boolean station=nodes.get(next).station();
        double remain=length-progress;
        double max=station?Math.min(.34,Math.sqrt(Math.max(.001,2*.013*remain))):.34;
        speed=Math.max(.035,Math.min(max,speed+.012));
        double newProgress=Math.min(length,progress+speed);Vec3 pos=a.lerp(b,newProgress/length);
        CableService.ticket(l,BlockPos.containing(pos),route);
        if(!l.noCollision(this,CableService.box(pos))){
            announce("Cable route blocked. Returning to previous station.");
            int old=node;while(!nodes.get(old).station())old-=direction;
            node=old;Vec3 floor=nodes.get(node).floor();setPos(floor.x,floor.y,floor.z);stopped=true;speed=progress=0;target=-1;dwell=160;
            entityData.set(STOPPED,true);return;
        }
        setPos(pos.x,pos.y,pos.z);setYRot(Mth.approachDegrees(getYRot(),yawFor(node,next),5f));progress=newProgress;
        if(progress>=length-1e-5){
            node=next;progress=0;
            if(station){stopped=true;speed=0;dwell=160;entityData.set(STOPPED,true);if(target==node)target=-1;l.playSound(null,blockPosition(),SoundEvents.NOTE_BLOCK_BELL.value(),SoundSource.BLOCKS,.6f,1.3f);announce("Station reached. Sneak to exit when doors open.");}
            else next=node+direction;
        }
    }
    @Override public void lerpTo(double x,double y,double z,float yaw,float pitch,int steps,boolean teleport){lx=x;ly=y;lz=z;lyaw=yaw;lerpSteps=3;}
    @Override public boolean isPickable(){return !isRemoved();}
    @Override public boolean isPushable(){return false;}
    @Override protected boolean canAddPassenger(Entity e){return e instanceof Player&&getPassengers().size()<4&&canExit();}
    @Override public InteractionResult interact(Player p,InteractionHand hand){
        if(!level().isClientSide){if(!canExit())CableLinkItem.msg(p,"Wait for the doors to open.");else if(getPassengers().size()>=4)CableLinkItem.msg(p,"Cabin is full.");else if(p.startRiding(this))dwell=160;}
        return InteractionResult.sidedSuccess(level().isClientSide);
    }
    @Override protected void positionRider(Entity p,MoveFunction move){
        int i=getPassengers().indexOf(p);if(i<0)return;
        double x=i<2?-.83:.83,z=(i%2==0?-.52:.52);
        Vec3 v=new Vec3(x,.48,z).yRot(-getYRot()*Mth.DEG_TO_RAD);
        move.accept(p,getX()+v.x,getY()+v.y,getZ()+v.z);
    }
    @Override public Vec3 getDismountLocationForPassenger(LivingEntity p){
        Vec3 forward=new Vec3(0,0,-1).yRot(-getYRot()*Mth.DEG_TO_RAD);
        for(double dist:new double[]{1.65,2.1,2.65,-1.65}){Vec3 q=position().add(forward.scale(dist));BlockPos below=BlockPos.containing(q.x,q.y-.15,q.z);if(!level().getBlockState(below).getCollisionShape(level(),below).isEmpty()&&level().noCollision(p,p.getBoundingBox().move(q.subtract(p.position()))))return q;}
        return position().add(0,.27,0);
    }
    @Override public boolean hurt(DamageSource s,float a){return false;}
    @Override protected void readAdditionalSaveData(CompoundTag t){
        if(t.hasUUID("Route"))route=t.getUUID("Route");nodes=CableRoute.decode(t.getList("Nodes",10));node=t.getInt("Node");next=t.getInt("Next");direction=t.getInt("Direction");progress=t.getDouble("Progress");stopped=t.getBoolean("Stopped");dwell=160;entityData.set(STOPPED,stopped);entityData.set(DOOR,stopped?20:0);
        if(node<0||node>=nodes.size()||next<0||next>=nodes.size()||direction==0){nodes=List.of();}
    }
    @Override protected void addAdditionalSaveData(CompoundTag t){if(route!=null)t.putUUID("Route",route);t.put("Nodes",CableRoute.encode(nodes));t.putInt("Node",node);t.putInt("Next",next);t.putInt("Direction",direction);t.putDouble("Progress",progress);t.putBoolean("Stopped",stopped);}
    @Override public Packet<ClientGamePacketListener> getAddEntityPacket(){return NetworkHooks.getEntitySpawningPacket(this);}
}
