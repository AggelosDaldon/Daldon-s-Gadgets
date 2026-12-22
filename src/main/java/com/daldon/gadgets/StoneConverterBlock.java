package com.daldon.gadgets;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.network.NetworkHooks;

public final class StoneConverterBlock extends Block {
    public StoneConverterBlock(BlockBehaviour.Properties properties){super(properties);}
    @Override public InteractionResult use(BlockState state,Level level,BlockPos pos,Player player,InteractionHand hand,BlockHitResult hit){
        if(!level.isClientSide && player instanceof ServerPlayer sp && !sp.isSpectator())
            NetworkHooks.openScreen(sp,new SimpleMenuProvider((id,inv,p)->new WoodConverterMenu(id,inv,ContainerLevelAccess.create(level,pos),true),getName()),buf->{});
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
