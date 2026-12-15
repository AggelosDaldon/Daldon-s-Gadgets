package com.daldon.gadgets;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.*;

public final class NoticeBoardBlock extends BaseEntityBlock {
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    public static final BooleanProperty LEFT = BooleanProperty.create("left"), RIGHT = BooleanProperty.create("right"), TOP = BooleanProperty.create("top"), BOTTOM = BooleanProperty.create("bottom");
    public NoticeBoardBlock(BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(LEFT,false).setValue(RIGHT,false).setValue(TOP,false).setValue(BOTTOM,false));
    }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b) { b.add(FACING,LEFT,RIGHT,TOP,BOTTOM); }
    public static Direction[] edges(Direction front) { return new Direction[]{front.getCounterClockWise(), front.getClockWise(), Direction.UP, Direction.DOWN}; }
    private static boolean joins(BlockState other, Direction facing) { return other.getBlock() instanceof NoticeBoardBlock && other.getValue(FACING)==facing; }
    private BlockState connections(BlockState state, LevelReader level, BlockPos pos) {
        Direction f=state.getValue(FACING); Direction[] d=edges(f);
        return state.setValue(LEFT,joins(level.getBlockState(pos.relative(d[0])),f)).setValue(RIGHT,joins(level.getBlockState(pos.relative(d[1])),f)).setValue(TOP,joins(level.getBlockState(pos.above()),f)).setValue(BOTTOM,joins(level.getBlockState(pos.below()),f));
    }
    @Override public BlockState getStateForPlacement(BlockPlaceContext c) {
        Direction f=c.getClickedFace();
        BlockState attached=c.getLevel().getBlockState(c.getClickedPos().relative(f.getOpposite()));
        if (attached.getBlock() instanceof NoticeBoardBlock && f.getAxis()!=attached.getValue(FACING).getAxis()) f=attached.getValue(FACING);
        else if (!f.getAxis().isHorizontal()) f=c.getHorizontalDirection().getOpposite();
        return connections(defaultBlockState().setValue(FACING,f),c.getLevel(),c.getClickedPos());
    }
    @Override public BlockState updateShape(BlockState state, Direction direction, BlockState neighbor, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        return connections(state,level,pos);
    }
    @Override public BlockState rotate(BlockState state, Rotation rotation) { return state.setValue(FACING,rotation.rotate(state.getValue(FACING))); }
    @Override public BlockState mirror(BlockState state, Mirror mirror) {
        if(mirror==Mirror.NONE) return state;
        return state.setValue(FACING,mirror.mirror(state.getValue(FACING))).setValue(LEFT,state.getValue(RIGHT)).setValue(RIGHT,state.getValue(LEFT));
    }
    @Override public VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) {
        return switch(s.getValue(FACING)) {
            case SOUTH -> box(0,0,0,16,16,1.75);
            case EAST -> box(0,0,0,1.75,16,16);
            case WEST -> box(14.25,0,0,16,16,16);
            default -> box(0,0,14.25,16,16,16);
        };
    }
    @Override public RenderShape getRenderShape(BlockState s) { return RenderShape.MODEL; }
    @Override public BlockEntity newBlockEntity(BlockPos p, BlockState s) { return new BoardEntity(p,s); }
    @Override public InteractionResult use(BlockState s, Level l, BlockPos p, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!l.isClientSide && player instanceof ServerPlayer sp) BoardNetwork.sendSnapshot(sp,p,true);
        return InteractionResult.sidedSuccess(l.isClientSide);
    }
}
