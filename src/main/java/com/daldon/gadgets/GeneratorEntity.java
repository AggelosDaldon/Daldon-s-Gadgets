package com.daldon.gadgets;

import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.*;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.*;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class GeneratorEntity extends BlockEntity implements MenuProvider {
    public static final int CAPACITY=10000, COBBLE_TICKS=40, OBSIDIAN_TICKS=100;
    private int reserve, progress;
    public GeneratorEntity(BlockPos p,BlockState s){super(Gadgets.GENERATOR_ENTITY.get(),p,s);}
    public boolean obsidian(){return getBlockState().getBlock() instanceof GeneratorBlock b && b.obsidian();}
    public Item product(){return obsidian()?Items.OBSIDIAN:Items.COBBLESTONE;}
    public int duration(){return obsidian()?OBSIDIAN_TICKS:COBBLE_TICKS;}
    public static boolean validTool(ItemStack s,boolean obsidian){
        return !s.isEmpty() && s.isDamageableItem() && s.is(ItemTags.PICKAXES) &&
                (!obsidian || s.isCorrectToolForDrops(Blocks.OBSIDIAN.defaultBlockState()));
    }
    // A real, vanilla-sized output stack is exposed to automation and the menu.
    // The remaining items are stored as an integer, never an oversized ItemStack.
    final ItemStackHandler inventory=new ItemStackHandler(2){
        @Override public int getSlotLimit(int slot){return slot==0?1:64;}
        @Override public boolean isItemValid(int slot,ItemStack s){return slot==0&&validTool(s,obsidian());}
        @Override protected void onContentsChanged(int slot){setChanged();}
    };
    public int stored(){return reserve+inventory.getStackInSlot(1).getCount();}
    private void refill(){
        ItemStack out=inventory.getStackInSlot(1);
        int n=Math.min(reserve,64-out.getCount());
        if(n<=0)return;
        reserve-=n;
        inventory.setStackInSlot(1,new ItemStack(product(),out.getCount()+n));
        setChanged();
    }
    public static void tick(Level l,BlockPos p,BlockState s,GeneratorEntity e){
        e.refill();
        ItemStack tool=e.inventory.getStackInSlot(0);
        if(!validTool(tool,e.obsidian())){
            if(e.progress!=0){e.progress=0;e.setChanged();}
            return;
        }
        if(e.stored()>=CAPACITY)return;
        if(++e.progress>=e.duration()){
            e.progress=0;e.reserve++;
            if(tool.hurt(1,l.random,null))e.inventory.setStackInSlot(0,ItemStack.EMPTY);
            e.refill();
        }
        e.setChanged();
    }
    // All sides may extract output or insert a valid pickaxe; the installed tool
    // cannot be pulled out by automation. Simulation never modifies the buffer.
    private final IItemHandler automation=new IItemHandler(){
        public int getSlots(){return 2;}
        public ItemStack getStackInSlot(int slot){return inventory.getStackInSlot(slot).copy();}
        public ItemStack insertItem(int slot,ItemStack stack,boolean simulate){return slot==0?inventory.insertItem(slot,stack,simulate):stack;}
        public ItemStack extractItem(int slot,int amount,boolean simulate){
            if(slot!=1||amount<=0)return ItemStack.EMPTY;
            return inventory.extractItem(1,Math.min(amount,64),simulate);
        }
        public int getSlotLimit(int slot){return inventory.getSlotLimit(slot);}
        public boolean isItemValid(int slot,ItemStack stack){return inventory.isItemValid(slot,stack);}
    };
    private LazyOptional<IItemHandler> capability=LazyOptional.of(()->automation);
    @Override public <T> @NotNull LazyOptional<T> getCapability(@NotNull Capability<T> cap,@Nullable Direction side){
        return cap==ForgeCapabilities.ITEM_HANDLER?capability.cast():super.getCapability(cap,side);
    }
    @Override public void invalidateCaps(){super.invalidateCaps();capability.invalidate();}
    @Override public void reviveCaps(){super.reviveCaps();capability=LazyOptional.of(()->automation);}
    @Override protected void saveAdditional(CompoundTag t){
        super.saveAdditional(t);t.put("Inventory",inventory.serializeNBT());t.putInt("Reserve",reserve);t.putInt("Progress",progress);
    }
    @Override public void load(CompoundTag t){
        super.load(t);inventory.deserializeNBT(t.getCompound("Inventory"));
        // Keep exactly two slots even for a missing/malformed item tag.
        if(inventory.getSlots()!=2)inventory.setSize(2);
        ItemStack out=inventory.getStackInSlot(1);
        if(!out.isEmpty()&&!out.is(product()))inventory.setStackInSlot(1,ItemStack.EMPTY);
        reserve=Math.max(0,Math.min(CAPACITY-inventory.getStackInSlot(1).getCount(),t.getInt("Reserve")));
        progress=Math.max(0,Math.min(duration()-1,t.getInt("Progress")));
    }
    final ContainerData data=new ContainerData(){
        public int get(int i){return switch(i){case 0->stored();case 1->progress;case 2->duration();default->0;};}
        public void set(int i,int v){}
        public int getCount(){return 3;}
    };
    @Override public Component getDisplayName(){return getBlockState().getBlock().getName();}
    @Override public AbstractContainerMenu createMenu(int id,Inventory inv,Player player){return new GeneratorMenu(id,inv,this);}
}
