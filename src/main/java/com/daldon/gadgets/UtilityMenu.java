package com.daldon.gadgets;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.items.*;

public final class UtilityMenu extends AbstractContainerMenu {
    private final UtilityEntity entity;
    private final boolean trash;
    private final int count;
    private final ContainerData data;
    public UtilityMenu(int id,Inventory p,boolean trash){this(id,p,trash,new ItemStackHandler(27),new SimpleContainerData(1),null);}
    public UtilityMenu(int id,Inventory p,UtilityEntity e){this(id,p,e.trash(),e.inventory,e.data,e);}
    private UtilityMenu(int id,Inventory p,boolean trash,ItemStackHandler inv,ContainerData data,UtilityEntity e){
        super(Gadgets.UTILITY_MENU.get(),id);this.trash=trash;this.entity=e;this.data=data;count=trash?27:10;
        for(int i=0;i<count;i++){
            int x=trash?8+(i%9)*18:i==9?134:17+(i%3)*18;
            int y=trash?30+(i/9)*18:i==9?48:30+(i/3)*18;
            final int idx=i;
            addSlot(new SlotItemHandler(inv,i,x,y){
                @Override public boolean mayPlace(ItemStack s){return trash||idx<9&&UtilityEntity.compostable(s);}
                @Override public void setChanged(){super.setChanged();if(entity!=null)entity.setChanged();}
            });
        }
        for(int r=0;r<3;r++)for(int c=0;c<9;c++)addSlot(new Slot(p,9+r*9+c,8+c*18,123+r*18));
        for(int c=0;c<9;c++)addSlot(new Slot(p,c,8+c*18,181));
        addDataSlots(data);
    }
    public boolean trash(){return trash;}
    public int compost(){return data.get(0);}
    @Override public boolean stillValid(Player p){return entity==null||(!entity.isRemoved()&&p.level()==entity.getLevel()&&p.level().getBlockEntity(entity.getBlockPos())==entity&&p.distanceToSqr(Vec3.atCenterOf(entity.getBlockPos()))<=64);}
    @Override public boolean clickMenuButton(Player p,int id){
        if(id!=0||!trash||entity==null||p.isSpectator()||!stillValid(p)||!p.mayBuild()||!p.level().mayInteract(p,entity.getBlockPos()))return false;
        entity.discard();broadcastChanges();return true;
    }
    @Override public ItemStack quickMoveStack(Player p,int i){
        if(i<0||i>=slots.size())return ItemStack.EMPTY;Slot slot=slots.get(i);if(!slot.hasItem())return ItemStack.EMPTY;
        ItemStack stack=slot.getItem(),original=stack.copy();
        if(i<count){if(!moveItemStackTo(stack,count,count+36,true))return ItemStack.EMPTY;}
        else if(trash||UtilityEntity.compostable(stack)){if(!moveItemStackTo(stack,0,trash?27:9,false))return ItemStack.EMPTY;}
        else if(i<count+27){if(!moveItemStackTo(stack,count+27,count+36,false))return ItemStack.EMPTY;}
        else if(!moveItemStackTo(stack,count,count+27,false))return ItemStack.EMPTY;
        if(stack.isEmpty())slot.set(ItemStack.EMPTY);else slot.setChanged();
        if(stack.getCount()==original.getCount())return ItemStack.EMPTY;
        slot.onTake(p,stack);return original;
    }
}
