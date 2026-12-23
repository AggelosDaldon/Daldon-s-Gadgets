package com.daldon.gadgets.rv;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.*;
public final class RvLight extends Block {
 public RvLight(){super(Properties.of().noCollission().noOcclusion().replaceable().strength(-1,3600000).noLootTable().lightLevel(s->15));}
 @Override public RenderShape getRenderShape(BlockState s){return RenderShape.INVISIBLE;}
 @Override public VoxelShape getShape(BlockState s,BlockGetter w,BlockPos p,CollisionContext c){return Shapes.empty();}
 @Override public void onPlace(BlockState s,Level l,BlockPos p,BlockState old,boolean moving){if(!l.isClientSide)l.scheduleTick(p,this,5);}
 @Override public void tick(BlockState s,ServerLevel l,BlockPos p,RandomSource r){
  if(l.getEntitiesOfClass(RvEntity.class,new AABB(p).inflate(16),rv->rv.lightPositions().contains(p)).isEmpty())l.removeBlock(p,false);else l.scheduleTick(p,this,5);
 }
}
