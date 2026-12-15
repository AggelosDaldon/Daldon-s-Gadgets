package com.daldon.gadgets;

import net.minecraft.core.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.*;
import net.minecraftforge.common.util.BlockSnapshot;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import java.util.List;
import javax.annotation.Nullable;

public final class PortableLadderBlock extends Block {
    public static final int MAX_HEIGHT=16;
    public static final DirectionProperty FACING=HorizontalDirectionalBlock.FACING;
    public static final BooleanProperty BASE=BooleanProperty.create("base");
    public PortableLadderBlock(BlockBehaviour.Properties p){
        super(p);registerDefaultState(stateDefinition.any().setValue(FACING,Direction.NORTH).setValue(BASE,true));
    }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(FACING,BASE);}
    @Override public BlockState getStateForPlacement(BlockPlaceContext c){return defaultBlockState().setValue(FACING,c.getHorizontalDirection().getOpposite());}
    @Override public BlockState rotate(BlockState s,Rotation r){return s.setValue(FACING,r.rotate(s.getValue(FACING)));}
    @Override public BlockState mirror(BlockState s,Mirror m){return s.setValue(FACING,m.mirror(s.getValue(FACING)));}
    @Override public VoxelShape getShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){
        VoxelShape ladder=s.getValue(FACING).getAxis()==Direction.Axis.Z?box(2,0,6,14,16,10):box(6,0,2,10,16,14);
        return s.getValue(BASE)?Shapes.or(ladder,box(1,0,1,15,2,15)):ladder;
    }
    // A real thin collision surface is necessary for forward-to-climb movement.
    // Keep both sides accessible; the full base outline is only a selection shape.
    @Override public VoxelShape getCollisionShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){
        return s.getValue(FACING).getAxis()==Direction.Axis.Z?box(2,0,7.5,14,16,8.5):box(7.5,0,2,8.5,16,14);
    }
    @Override public boolean isLadder(BlockState s,LevelReader l,BlockPos p,LivingEntity entity){return true;}
    private boolean matches(BlockState s,Direction f){return s.is(this)&&s.getValue(FACING)==f;}
    @Override public boolean canSurvive(BlockState s,LevelReader l,BlockPos p){
        BlockState below=l.getBlockState(p.below());
        return s.getValue(BASE)?below.isFaceSturdy(l,p.below(),Direction.UP):matches(below,s.getValue(FACING));
    }
    @Override public BlockState updateShape(BlockState s,Direction d,BlockState neighbor,LevelAccessor l,BlockPos p,BlockPos q){
        if(d==Direction.DOWN&&!canSurvive(s,l,p))l.scheduleTick(p,this,1);
        return super.updateShape(s,d,neighbor,l,p,q);
    }
    @Override public void tick(BlockState s,ServerLevel l,BlockPos p,net.minecraft.util.RandomSource random){
        if(!canSurvive(s,l,p))l.destroyBlock(p,s.getValue(BASE));
    }
    @Override public void appendHoverText(ItemStack s,@Nullable BlockGetter l,List<Component> lines,TooltipFlag f){
        lines.add(Component.translatable("ladder.daldonsgadgets.help").withStyle(net.minecraft.ChatFormatting.GRAY));
        lines.add(Component.translatable("ladder.daldonsgadgets.fold").withStyle(net.minecraft.ChatFormatting.GRAY));
    }
    private BlockPos findBase(Level l,BlockPos p,Direction f){
        for(int i=0;i<MAX_HEIGHT;i++){
            if(!l.hasChunkAt(p))return null;
            BlockState s=l.getBlockState(p);if(!matches(s,f))return null;
            if(s.getValue(BASE))return p;
            p=p.below();
        }return null;
    }
    @Override public InteractionResult use(BlockState s,Level l,BlockPos p,Player player,InteractionHand hand,BlockHitResult hit){
        if(!player.mayBuild()||player.isSpectator())return InteractionResult.PASS;
        if(!player.getItemInHand(hand).isEmpty())return InteractionResult.PASS;
        if(l instanceof ServerLevel server){
            Direction f=s.getValue(FACING);BlockPos base=findBase(l,p,f);
            if(base==null)return InteractionResult.FAIL;
            if(player.isShiftKeyDown()){
                if(!l.mayInteract(player,base)||net.minecraftforge.common.ForgeHooks.onBlockBreakEvent(l,((net.minecraft.server.level.ServerPlayer)player).gameMode.getGameModeForPlayer(),(net.minecraft.server.level.ServerPlayer)player,base)==-1)return InteractionResult.FAIL;
                // Remove only extensions belonging to this base, top down.
                // Check protection for every section before making any change.
                int height=1;
                while(height<MAX_HEIGHT){
                    BlockState above=l.getBlockState(base.above(height));
                    if(!matches(above,f)||above.getValue(BASE))break;
                    height++;
                }
                for(int i=1;i<height;i++){
                    BlockPos part=base.above(i);
                    if(!l.mayInteract(player,part)||net.minecraftforge.common.ForgeHooks.onBlockBreakEvent(l,((net.minecraft.server.level.ServerPlayer)player).gameMode.getGameModeForPlayer(),(net.minecraft.server.level.ServerPlayer)player,part)==-1)return InteractionResult.FAIL;
                }
                for(int i=height-1;i>0;i--)l.removeBlock(base.above(i),false);
                l.destroyBlock(base,!player.isCreative(),player);
                l.playSound(null,base,SoundEvents.IRON_TRAPDOOR_CLOSE,SoundSource.BLOCKS,.5f,1.3f);
                return InteractionResult.CONSUME;
            }
            int height=1;
            while(height<MAX_HEIGHT){
                BlockState above=l.getBlockState(base.above(height));
                if(!matches(above,f)||above.getValue(BASE))break;height++;
            }
            BlockPos top=base.above(height);
            if(height>=MAX_HEIGHT||l.isOutsideBuildHeight(top)||!l.hasChunkAt(top)||!l.getBlockState(top).isAir()||!l.mayInteract(player,top)||!player.mayUseItemAt(top,Direction.UP,player.getItemInHand(hand))){
                player.displayClientMessage(Component.translatable("ladder.daldonsgadgets.blocked",MAX_HEIGHT),true);return InteractionResult.CONSUME;
            }
            BlockState next=defaultBlockState().setValue(FACING,f).setValue(BASE,false);
            if(!l.isUnobstructed(next,top,CollisionContext.empty())){
                player.displayClientMessage(Component.translatable("ladder.daldonsgadgets.blocked",MAX_HEIGHT),true);return InteractionResult.CONSUME;
            }
            BlockSnapshot snapshot=BlockSnapshot.create(l.dimension(),l,top);
            if(l.setBlock(top,next,3)){
                if(ForgeEventFactory.onBlockPlace(player,snapshot,Direction.UP)){snapshot.restore(true,false);return InteractionResult.FAIL;}
                l.playSound(null,p,SoundEvents.IRON_TRAPDOOR_OPEN,SoundSource.BLOCKS,.45f,1.5f);
                player.displayClientMessage(Component.translatable("ladder.daldonsgadgets.height",height+1),true);
            }
        }
        return InteractionResult.sidedSuccess(l.isClientSide);
    }
}
