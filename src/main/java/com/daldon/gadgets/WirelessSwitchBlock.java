package com.daldon.gadgets;
import net.minecraft.core.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.*;
public final class WirelessSwitchBlock extends Block {
    public static final DirectionProperty FACING=HorizontalDirectionalBlock.FACING;
    public static final BooleanProperty POWERED=BlockStateProperties.POWERED;
    public WirelessSwitchBlock(BlockBehaviour.Properties p){super(p);registerDefaultState(stateDefinition.any().setValue(FACING,Direction.NORTH).setValue(POWERED,false));}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(FACING,POWERED);}
    @Override public BlockState getStateForPlacement(BlockPlaceContext c){Direction d=c.getClickedFace();if(!d.getAxis().isHorizontal())d=c.getHorizontalDirection().getOpposite();return defaultBlockState().setValue(FACING,d);}
    @Override public BlockState rotate(BlockState s,Rotation r){return s.setValue(FACING,r.rotate(s.getValue(FACING)));}
    @Override public BlockState mirror(BlockState s,Mirror m){return s.setValue(FACING,m.mirror(s.getValue(FACING)));}
    @Override public VoxelShape getShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){
        return switch(s.getValue(FACING)){case SOUTH->box(4,4,0,12,12,2.5);case EAST->box(0,4,4,2.5,12,12);case WEST->box(13.5,4,4,16,12,12);default->box(4,4,13.5,12,12,16);};
    }
    @Override public InteractionResult use(BlockState s,Level l,BlockPos p,Player player,InteractionHand hand,BlockHitResult hit){
        if(player.getItemInHand(hand).is(Gadgets.CONNECTOR.get()))return InteractionResult.PASS;
        if(l instanceof ServerLevel server && !player.isSpectator()){
            boolean on=!s.getValue(POWERED);l.setBlock(p,s.setValue(POWERED,on),3);WirelessData.get(server).setOn(server,p,on);
            l.playSound(null,p,SoundEvents.LEVER_CLICK,SoundSource.BLOCKS,.5f,on?.65f:.5f);
        }return InteractionResult.sidedSuccess(l.isClientSide);
    }
    @Override public void onRemove(BlockState s,Level l,BlockPos p,BlockState next,boolean moving){
        if(!s.is(next.getBlock())&&l instanceof ServerLevel server)WirelessData.get(server).remove(server,p);
        super.onRemove(s,l,p,next,moving);
    }
}
