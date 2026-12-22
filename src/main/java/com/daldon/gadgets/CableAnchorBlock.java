package com.daldon.gadgets;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public final class CableAnchorBlock extends BaseEntityBlock {
    final boolean station;
    public CableAnchorBlock(boolean station,Properties p){super(p);this.station=station;}
    @Override public RenderShape getRenderShape(BlockState s){return RenderShape.MODEL;}
    @Override public BlockEntity newBlockEntity(BlockPos p,BlockState s){return new CableAnchorEntity(p,s);}
    @Override public InteractionResult use(BlockState state,Level level,BlockPos pos,Player player,InteractionHand hand,BlockHitResult hit){
        if(player.getItemInHand(hand).getItem() instanceof CableLinkItem)return InteractionResult.PASS;
        if(!station)return InteractionResult.PASS;
        if(level instanceof ServerLevel server && level.getBlockEntity(pos) instanceof CableAnchorEntity a){
            if(a.route==null){player.displayClientMessage(Component.literal("Use the Cable Linker to connect this station."),true);}
            else CableService.call(server,a,player);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
    @Override public void onRemove(BlockState old,Level level,BlockPos pos,BlockState next,boolean moving){
        if(!old.is(next.getBlock())&&level instanceof ServerLevel server&&level.getBlockEntity(pos) instanceof CableAnchorEntity a&&a.route!=null)CableService.remove(server,a.route);
        super.onRemove(old,level,pos,next,moving);
    }
}
