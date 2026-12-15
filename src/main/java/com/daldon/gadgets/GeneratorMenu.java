package com.daldon.gadgets;

import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.items.*;
import javax.annotation.Nullable;

public final class GeneratorMenu extends AbstractContainerMenu {
    private final ContainerData data;
    private final boolean obsidian;
    private final GeneratorEntity entity;
    public GeneratorMenu(int id,Inventory player,boolean obsidian){this(id,player,obsidian,new ItemStackHandler(2),new SimpleContainerData(3),null);}
    public GeneratorMenu(int id,Inventory player,GeneratorEntity entity){this(id,player,entity.obsidian(),entity.inventory,entity.data,entity);}
    private GeneratorMenu(int id,Inventory player,boolean obsidian,ItemStackHandler inv,ContainerData data,@Nullable GeneratorEntity entity){
        super(Gadgets.GENERATOR_MENU.get(),id);this.data=data;this.obsidian=obsidian;this.entity=entity;
        addSlot(new SlotItemHandler(inv,0,44,43){
            @Override public boolean mayPlace(ItemStack s){return GeneratorEntity.validTool(s,obsidian);}
            @Override public int getMaxStackSize(){return 1;}
            @Override public void setChanged(){super.setChanged();if(entity!=null)entity.setChanged();}
        });
        addSlot(new SlotItemHandler(inv,1,116,43){
            @Override public boolean mayPlace(ItemStack s){return false;}
            @Override public void setChanged(){super.setChanged();if(entity!=null)entity.setChanged();}
        });
        for(int row=0;row<3;row++)for(int col=0;col<9;col++)addSlot(new Slot(player,col+row*9+9,8+col*18,105+row*18));
        for(int col=0;col<9;col++)addSlot(new Slot(player,col,8+col*18,163));
        addDataSlots(data);
    }
    public boolean obsidian(){return obsidian;}
    public int stored(){return data.get(0);}
    public int progress(){return data.get(1);}
    public int duration(){return Math.max(1,data.get(2));}
    @Override public boolean stillValid(Player p){return entity==null||(!entity.isRemoved()&&p.level()==entity.getLevel()&&p.distanceToSqr(Vec3.atCenterOf(entity.getBlockPos()))<=64);}
    @Override public ItemStack quickMoveStack(Player p,int index){
        if(index<0||index>=slots.size())return ItemStack.EMPTY;
        Slot slot=slots.get(index);if(!slot.hasItem())return ItemStack.EMPTY;
        ItemStack stack=slot.getItem(),original=stack.copy();
        if(index<2){
            if(!moveItemStackTo(stack,2,38,true))return ItemStack.EMPTY;
        }else if(slots.get(0).mayPlace(stack)&&!slots.get(0).hasItem()){
            if(!moveItemStackTo(stack,0,1,false))return ItemStack.EMPTY;
        }else if(index<29){
            if(!moveItemStackTo(stack,29,38,false))return ItemStack.EMPTY;
        }else if(!moveItemStackTo(stack,2,29,false))return ItemStack.EMPTY;
        if(stack.isEmpty())slot.set(ItemStack.EMPTY);else slot.setChanged();
        if(stack.getCount()==original.getCount())return ItemStack.EMPTY;
        slot.onTake(p,stack);return original;
    }
}
