package com.daldon.gadgets.rv;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import java.util.List;
public final class RvItem extends Item {
 public RvItem(){super(new Properties().stacksTo(1));}
 @Override public InteractionResult useOn(UseOnContext c){
  if(c.getPlayer()==null||!c.getPlayer().mayBuild()||c.getClickedFace()!=Direction.UP)return InteractionResult.PASS;
  if(c.getLevel().isClientSide)return InteractionResult.SUCCESS;
  RvEntity e=RvRegistry.RV.get().create(c.getLevel());if(e==null)return InteractionResult.FAIL;
  e.setPos(c.getClickedPos().getX()+.5,c.getClickLocation().y+.015,c.getClickedPos().getZ()+.5);
  e.setYRot(c.getPlayer().getYRot());e.updateBounds();
  if(!e.clearAt(e.position(),e.getYRot())||!c.getLevel().getEntitiesOfClass(RvEntity.class,e.getBoundingBox(),r->true).isEmpty()){
   c.getPlayer().displayClientMessage(Component.literal("The RV needs a clear 8 x 4 block space."),true);return InteractionResult.FAIL;
  }
  if(!c.getLevel().addFreshEntity(e))return InteractionResult.FAIL;
  if(!c.getPlayer().getAbilities().instabuild)c.getItemInHand().shrink(1);return InteractionResult.CONSUME;
 }
 @Override public void appendHoverText(ItemStack s,Level l,List<Component> lines,TooltipFlag f){lines.add(Component.literal("Expedition camper • experimental").withStyle(ChatFormatting.GRAY));lines.add(Component.literal("Right-click door and interior controls").withStyle(ChatFormatting.GRAY));}
}
