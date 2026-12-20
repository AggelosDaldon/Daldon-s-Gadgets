package com.daldon.gadgets;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
public final class SnowmobileItem extends Item {
    public SnowmobileItem(){super(new Properties().stacksTo(1));}
    @Override public InteractionResult useOn(UseOnContext c){
        if(c.getPlayer()==null||!c.getPlayer().mayBuild()||c.getClickedFace()!=Direction.UP)return InteractionResult.PASS;
        Level l=c.getLevel();
        if(l.isClientSide)return InteractionResult.SUCCESS;
        SnowmobileEntity e=Gadgets.SNOWMOBILE_ENTITY.get().create(l);
        if(e==null)return InteractionResult.FAIL;
        e.setPos(c.getClickedPos().getX()+0.5,c.getClickLocation().y+0.015,c.getClickedPos().getZ()+0.5);
        e.setYRot(c.getPlayer().getYRot()); e.setFuel(c.getItemInHand().hasTag()?c.getItemInHand().getTag().getInt("Fuel"):0);
        if(!l.noCollision(e))return InteractionResult.FAIL;
        if(!l.addFreshEntity(e))return InteractionResult.FAIL;
        l.gameEvent(c.getPlayer(),GameEvent.ENTITY_PLACE,e.position());
        if(!c.getPlayer().getAbilities().instabuild)c.getItemInHand().shrink(1);
        return InteractionResult.CONSUME;
    }
    @Override public void appendHoverText(ItemStack s,Level l,List<Component> lines,TooltipFlag f){
        lines.add(Component.translatable("snowmobile.daldonsgadgets.tooltip").withStyle(ChatFormatting.GRAY));
        int fuel=s.hasTag()?s.getTag().getInt("Fuel"):0;
        lines.add(Component.translatable("snowmobile.daldonsgadgets.fueled",Math.round(fuel*100F/SnowmobileEntity.MAX_FUEL)).withStyle(ChatFormatting.GRAY));
    }
}
