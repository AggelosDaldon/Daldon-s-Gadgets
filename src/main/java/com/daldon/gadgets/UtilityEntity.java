package com.daldon.gadgets;
import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.*;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.*;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class UtilityEntity extends BlockEntity implements MenuProvider {
    private int compost;
    public UtilityEntity(BlockPos p,BlockState s){super(Gadgets.UTILITY_ENTITY.get(),p,s);}
    public boolean trash(){return getBlockState().getBlock() instanceof UtilityBlock b&&b.trash;}
    public int count(){return trash()?27:10;}
    public static boolean compostable(ItemStack s){return !s.isEmpty()&&ComposterBlock.COMPOSTABLES.getFloat(s.getItem())>0;}
    final ItemStackHandler inventory=new ItemStackHandler(27){
        @Override public boolean isItemValid(int slot,ItemStack s){return trash()||slot<9&&compostable(s);}
        @Override protected void onContentsChanged(int slot){setChanged();}
    };
    public static void tick(Level l,BlockPos p,BlockState s,UtilityEntity e){
        // Vanilla compost chances and seven successful layers per bone meal.
        // Up to 16 inputs per tick; stop before consuming anything if output is full.
        for(int n=0;n<16;n++){
            ItemStack out=e.inventory.getStackInSlot(9);
            if(!out.isEmpty()&&(!out.is(Items.BONE_MEAL)||out.getCount()>=64))break;
            int slot=-1;for(int i=0;i<9;i++)if(compostable(e.inventory.getStackInSlot(i))){slot=i;break;}
            if(slot<0)break;
            ItemStack in=e.inventory.extractItem(slot,1,false);
            if(e.compost==0||l.random.nextFloat()<ComposterBlock.COMPOSTABLES.getFloat(in.getItem())){
                if(++e.compost>=7){e.compost=0;e.inventory.setStackInSlot(9,new ItemStack(Items.BONE_MEAL,out.getCount()+1));}
            }
            e.setChanged();
        }
    }
    public void discard(){if(!trash())return;for(int i=0;i<27;i++)inventory.setStackInSlot(i,ItemStack.EMPTY);setChanged();}
    final ContainerData data=new ContainerData(){
        public int get(int i){return compost;}
        public void set(int i,int v){}
        public int getCount(){return 1;}
    };
    private final IItemHandler automation=new IItemHandler(){
        public int getSlots(){return count();}
        public ItemStack getStackInSlot(int i){return inventory.getStackInSlot(i).copy();}
        public ItemStack insertItem(int i,ItemStack s,boolean sim){return inventory.insertItem(i,s,sim);}
        public ItemStack extractItem(int i,int n,boolean sim){return trash()||i==9?inventory.extractItem(i,n,sim):ItemStack.EMPTY;}
        public int getSlotLimit(int i){return inventory.getSlotLimit(i);}
        public boolean isItemValid(int i,ItemStack s){return inventory.isItemValid(i,s);}
    };
    private LazyOptional<IItemHandler> cap=LazyOptional.of(()->automation);
    @Override public <T> @NotNull LazyOptional<T> getCapability(@NotNull Capability<T> c,@Nullable Direction side){return c==ForgeCapabilities.ITEM_HANDLER?cap.cast():super.getCapability(c,side);}
    @Override public void invalidateCaps(){super.invalidateCaps();cap.invalidate();}
    @Override public void reviveCaps(){super.reviveCaps();cap=LazyOptional.of(()->automation);}
    @Override protected void saveAdditional(CompoundTag t){super.saveAdditional(t);t.put("Inventory",inventory.serializeNBT());t.putInt("Compost",compost);}
    @Override public void load(CompoundTag t){super.load(t);inventory.deserializeNBT(t.getCompound("Inventory"));if(inventory.getSlots()!=27)inventory.setSize(27);compost=Math.max(0,Math.min(6,t.getInt("Compost")));}
    @Override public Component getDisplayName(){return getBlockState().getBlock().getName();}
    @Override public AbstractContainerMenu createMenu(int id,Inventory inv,Player p){return new UtilityMenu(id,inv,this);}
}
