package com.daldon.gadgets;
import java.util.List;
import net.minecraft.core.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.network.NetworkHooks;
public final class ExchangeBlock extends BaseEntityBlock {
    public static final DirectionProperty FACING=HorizontalDirectionalBlock.FACING;
    public ExchangeBlock(BlockBehaviour.Properties p){super(p);registerDefaultState(stateDefinition.any().setValue(FACING,Direction.NORTH));}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(FACING);}
    @Override public BlockState getStateForPlacement(BlockPlaceContext c){return defaultBlockState().setValue(FACING,c.getHorizontalDirection().getOpposite());}
    @Override public BlockState rotate(BlockState s,Rotation r){return s.setValue(FACING,r.rotate(s.getValue(FACING)));}
    @Override public BlockState mirror(BlockState s,Mirror m){return s.setValue(FACING,m.mirror(s.getValue(FACING)));}
    @Override public RenderShape getRenderShape(BlockState s){return RenderShape.MODEL;}
    @Override public BlockEntity newBlockEntity(BlockPos p,BlockState s){return new ExchangeEntity(p,s);}
    @Override public void appendHoverText(ItemStack s,BlockGetter l,List<Component> lines,TooltipFlag f){lines.add(Component.translatable("gui.daldonsgadgets.exchange.admin_only").withStyle(net.minecraft.ChatFormatting.GRAY));}
    @Override public InteractionResult use(BlockState s,Level l,BlockPos p,Player player,InteractionHand h,BlockHitResult hit){
        if(!l.isClientSide&&player instanceof ServerPlayer sp&&!sp.isSpectator()&&l.getBlockEntity(p) instanceof ExchangeEntity e){
            boolean tool=sp.getItemInHand(h).is(Gadgets.EXCHANGE_CONFIG.get());
            if(tool&&!e.canConfigure(sp)){sp.displayClientMessage(Component.translatable("gui.daldonsgadgets.exchange.denied"),true);return InteractionResult.CONSUME;}
            NetworkHooks.openScreen(sp,new SimpleMenuProvider((id,inv,u)->new ExchangeMenu(id,inv,e,tool),Component.translatable(tool?"gui.daldonsgadgets.exchange.config_title":"block.daldonsgadgets.exchange_station")),buf->buf.writeBoolean(tool));
        }return InteractionResult.sidedSuccess(l.isClientSide);
    }
    @Override public void onRemove(BlockState s,Level l,BlockPos p,BlockState next,boolean moving){
        if(!s.is(next.getBlock())&&!l.isClientSide&&l.getBlockEntity(p) instanceof ExchangeEntity e)for(int i=0;i<ExchangeEntity.REAL;i++)Containers.dropItemStack(l,p.getX(),p.getY(),p.getZ(),e.inventory.getStackInSlot(i));
        super.onRemove(s,l,p,next,moving);
    }
}
