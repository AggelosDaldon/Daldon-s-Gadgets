package com.daldon.gadgets;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Terrain-contact scan at skis and track, including snow layer visual surfaces. */
public final class SnowmobileDisplacement {
    private static final double STEP=1.0/20.0;
    private static final double FRONT=0.83*SnowmobileEntity.MODEL_SCALE, REAR=-0.88*SnowmobileEntity.MODEL_SCALE, FRONT_X=0.56*SnowmobileEntity.MODEL_SCALE, REAR_X=0.28*SnowmobileEntity.MODEL_SCALE;
    private record Contact(double height,boolean grounded){}
    public record Sample(TerrainPose.Pose pose,boolean anyGround,boolean allGround){}
    public static Sample scan(Level level,SnowmobileEntity entity){
        Vec3 center=entity.position();
        AABB region=new AABB(center.x-2.0,center.y-1.55,center.z-2.0,center.x+2.0,center.y+1.15,center.z+2.0);
        List<AABB> colliders=new ArrayList<>();
        for(VoxelShape shape:level.getBlockCollisions(entity,region))colliders.addAll(shape.toAabbs());
        // Vanilla collision omits the upper 1/8 block of a snow layer. Its visible
        // top is a separate support surface so the skis and rider do not sink into it.
        for(BlockPos pos:BlockPos.betweenClosed(BlockPos.containing(region.minX,region.minY,region.minZ),
                BlockPos.containing(region.maxX,region.maxY,region.maxZ))){
            BlockState s=level.getBlockState(pos);
            if(entity.isSnowSurface(s)&&s.hasProperty(SnowLayerBlock.LAYERS)){
                double h=s.getValue(SnowLayerBlock.LAYERS)/8.0;
                colliders.add(new AABB(pos.getX(),pos.getY(),pos.getZ(),pos.getX()+1,pos.getY()+h,pos.getZ()+1));
            }
        }
        double yaw=Math.toRadians(entity.getYRot());
        Contact fl=point(center,yaw,-FRONT_X,FRONT,colliders,entity.maxUpStep());
        Contact fr=point(center,yaw,FRONT_X,FRONT,colliders,entity.maxUpStep());
        Contact rl=point(center,yaw,-REAR_X,REAR,colliders,entity.maxUpStep());
        Contact rr=point(center,yaw,REAR_X,REAR,colliders,entity.maxUpStep());
        boolean any=fl.grounded||fr.grounded||rl.grounded||rr.grounded;
        boolean all=fl.grounded&&fr.grounded&&rl.grounded&&rr.grounded;
        if(!any)return new Sample(new TerrainPose.Pose(0,0,0),false,false);
        TerrainPose.Pose pose=TerrainPose.solve(fl.height,fr.height,rl.height,rr.height,FRONT-REAR,2*FRONT_X,2*REAR_X);
        return new Sample(pose,any,all);
    }
    private static Contact point(Vec3 center,double yaw,double right,double forward,List<AABB> colliders,double stepHeight){
        // Minecraft yaw zero faces +Z, right is -X.
        double dx=-Math.cos(yaw)*right-Math.sin(yaw)*forward;
        double dz=-Math.sin(yaw)*right+Math.cos(yaw)*forward;
        int n=Math.max(1,(int)Math.ceil(Math.hypot(dx,dz)/STEP));
        double y=center.y;
        boolean supported=false;
        for(int i=0;i<=n;i++){
            double x=center.x+dx*i/n,z=center.z+dz*i/n;
            y-=STEP*1.5;
            double top=Double.NEGATIVE_INFINITY;
            for(AABB b:colliders){
                if(x>=b.minX&&x<=b.maxX&&z>=b.minZ&&z<=b.maxZ&&y>=b.minY-.10&&y<=b.maxY+.15
                        &&b.maxY-y<=stepHeight+STEP*1.5)top=Math.max(top,b.maxY);
            }
            if(!Double.isFinite(top)&&i==n){
                // Support immediately below the ski at a sharp downhill edge.
                for(AABB b:colliders){
                    if(x>=b.minX&&x<=b.maxX&&z>=b.minZ&&z<=b.maxZ
                            &&b.maxY<=y&&b.maxY>=center.y-1.15)top=Math.max(top,b.maxY);
                }
            }
            supported=Double.isFinite(top);
            if(supported)y=top;
        }
        double h=y-center.y;
        if(!supported)h=Math.max(-.55,h);
        return new Contact(h,supported);
    }
}

