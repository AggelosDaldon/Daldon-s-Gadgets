package com.daldon.gadgets.mixin;
import com.daldon.gadgets.rv.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.phys.*;
import net.minecraft.world.phys.shapes.*;
import net.minecraft.core.Direction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import java.util.*;
@Mixin(Entity.class)
public abstract class RvCollisionMixin {
 @ModifyVariable(method="collide",at=@At("HEAD"),argsOnly=true)
 private Vec3 gadgets$rvCollision(Vec3 motion){
  Entity e=(Entity)(Object)this;
  if(!(e instanceof LivingEntity)||e.isPassenger()||motion.lengthSqr()<1e-10)return motion;
  for(RvEntity rv:e.level().getEntitiesOfClass(RvEntity.class,e.getBoundingBox().expandTowards(motion).inflate(5),v->true)){
   Vec3 q=rv.toLocal(e.position()),d=motion.yRot(rv.getYRot()*net.minecraft.util.Mth.DEG_TO_RAD);
   double r=e.getBbWidth()/2,h=e.getBbHeight();
   AABB box=new AABB(q.x-r,q.y,q.z-r,q.x+r,q.y+h,q.z+r);
   List<VoxelShape> shapes=new ArrayList<>();for(AABB b:RvLayout.solids(rv.doorOpen()))shapes.add(Shapes.create(b));
   double y=Shapes.collide(Direction.Axis.Y,box,shapes,d.y);box=box.move(0,y,0);
   double x=Shapes.collide(Direction.Axis.X,box,shapes,d.x);box=box.move(x,0,0);
   double z=Shapes.collide(Direction.Axis.Z,box,shapes,d.z);
   motion=new Vec3(x,y,z).yRot(-rv.getYRot()*net.minecraft.util.Mth.DEG_TO_RAD);
  }
  return motion;
 }
}
