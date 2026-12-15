package com.daldon.gadgets;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
public final class SignalConnectorItem extends Item {
    public SignalConnectorItem(Properties p){super(p);}
    public static BlockPos selected(ItemStack s,Level l){CompoundTag t=s.getTag();return t!=null&&t.contains("Target")&&t.getString("Dimension").equals(l.dimension().location().toString())?BlockPos.of(t.getLong("Target")):null;}
    private static void clear(ItemStack s){s.removeTagKey("Target");s.removeTagKey("Dimension");}
    @Override public InteractionResult onItemUseFirst(ItemStack stack,UseOnContext c){
        Level l=c.getLevel();Player p=c.getPlayer();if(p==null||p.isSpectator()||!p.mayBuild())return InteractionResult.PASS;
        BlockPos at=c.getClickedPos();BlockState state=l.getBlockState(at);
        if(l instanceof ServerLevel server){
            if(p.isShiftKeyDown()){clear(stack);p.displayClientMessage(Component.translatable("wireless.daldonsgadgets.cleared"),true);}
            else if(state.is(Gadgets.SWITCH.get())){
                BlockPos target=selected(stack,l);
                if(target==null||!l.hasChunkAt(target)||l.getBlockState(target).isAir()){p.displayClientMessage(Component.translatable("wireless.daldonsgadgets.select_first"),true);}
                else{
                    WirelessData d=WirelessData.get(server);boolean was=d.linked(at,target);
                    if(d.toggleLink(server,at,target,state.getValue(WirelessSwitchBlock.POWERED))){
                        clear(stack);p.displayClientMessage(Component.translatable(was?"wireless.daldonsgadgets.unlinked":"wireless.daldonsgadgets.linked"),true);
                    }else p.displayClientMessage(Component.translatable("wireless.daldonsgadgets.failed"),true);
                }
            }else if(!state.isAir()){
                CompoundTag tag=stack.getOrCreateTag();tag.putLong("Target",at.asLong());tag.putString("Dimension",l.dimension().location().toString());
                p.displayClientMessage(Component.translatable("wireless.daldonsgadgets.selected"),true);
            }
            if(p instanceof ServerPlayer sp)WirelessNetwork.send(sp);
        }
        return InteractionResult.sidedSuccess(l.isClientSide);
    }
    @Override public InteractionResultHolder<ItemStack> use(Level l,Player p,InteractionHand h){
        ItemStack s=p.getItemInHand(h);if(p.isShiftKeyDown()){if(!l.isClientSide){clear(s);p.displayClientMessage(Component.translatable("wireless.daldonsgadgets.cleared"),true);}return InteractionResultHolder.sidedSuccess(s,l.isClientSide);}return InteractionResultHolder.pass(s);
    }
}
