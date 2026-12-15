package com.daldon.gadgets;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

public final class TapeMeasureItem extends Item {
    public static final int MAX_SIDE=512;
    public TapeMeasureItem(Properties p){super(p);}
    public static BlockPos point(ItemStack stack,Level l,String key){
        CompoundTag tag=stack.getTag();
        return tag!=null&&tag.contains(key)&&tag.getString("Dimension").equals(l.dimension().location().toString())?BlockPos.of(tag.getLong(key)):null;
    }
    public static int size(int a,int b){return Math.abs(a-b)+1;}
    public static boolean valid(BlockPos a,BlockPos b){return size(a.getX(),b.getX())<=MAX_SIDE&&size(a.getY(),b.getY())<=MAX_SIDE&&size(a.getZ(),b.getZ())<=MAX_SIDE;}
    private static void clear(ItemStack s){s.removeTagKey("A");s.removeTagKey("B");s.removeTagKey("Dimension");}
    @Override public InteractionResult onItemUseFirst(ItemStack stack,UseOnContext c){
        Player p=c.getPlayer();Level l=c.getLevel();
        if(p==null)return InteractionResult.PASS;
        if(!l.isClientSide){
            if(p.isShiftKeyDown()){
                clear(stack);p.displayClientMessage(Component.translatable("tape.daldonsgadgets.clear"),true);
            }else{
                BlockPos a=point(stack,l,"A"),b=point(stack,l,"B"),hit=c.getClickedPos();
                if(a==null||b!=null){
                    clear(stack);CompoundTag t=stack.getOrCreateTag();t.putString("Dimension",l.dimension().location().toString());t.putLong("A",hit.asLong());
                    p.displayClientMessage(Component.translatable("tape.daldonsgadgets.a"),true);
                }else if(valid(a,hit)){
                    stack.getOrCreateTag().putLong("B",hit.asLong());
                    int x=size(a.getX(),hit.getX()),y=size(a.getY(),hit.getY()),z=size(a.getZ(),hit.getZ());
                    p.displayClientMessage(Component.translatable("tape.daldonsgadgets.result",x,y,z,(long)x*z,(long)x*y*z),true);
                }else p.displayClientMessage(Component.translatable("tape.daldonsgadgets.limit",MAX_SIDE),true);
            }
        }
        return InteractionResult.sidedSuccess(l.isClientSide);
    }
    @Override public InteractionResultHolder<ItemStack> use(Level l,Player p,InteractionHand h){
        ItemStack s=p.getItemInHand(h);
        if(p.isShiftKeyDown()){
            if(!l.isClientSide){clear(s);p.displayClientMessage(Component.translatable("tape.daldonsgadgets.clear"),true);}
            return InteractionResultHolder.sidedSuccess(s,l.isClientSide);
        }return InteractionResultHolder.pass(s);
    }
}
