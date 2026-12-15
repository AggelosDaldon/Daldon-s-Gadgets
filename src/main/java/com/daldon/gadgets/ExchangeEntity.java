package com.daldon.gadgets;
import java.util.UUID;
import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.*;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.*;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
public final class ExchangeEntity extends BlockEntity {
    public static final int INPUTS=27,STOCK=27,OUTPUT=28,REAL=29,FILTERS=27,REWARD=27;
    UUID owner;
    int required=10,rewardCount=1;
    boolean admin,automatic;
    public ExchangeEntity(BlockPos p,BlockState s){super(Gadgets.EXCHANGE_ENTITY.get(),p,s);}
    boolean canConfigure(Player p){return p.hasPermissions(2)||(!admin&&owner!=null&&owner.equals(p.getUUID()));}
    Component getDisplayName(){return getBlockState().getBlock().getName();}
    final ItemStackHandler templates=new ItemStackHandler(28){
        @Override public int getSlotLimit(int slot){return 1;}
        @Override protected void onContentsChanged(int slot){setChanged();}
    };
    boolean accepts(ItemStack s){
        if(s.isEmpty())return false;
        for(int i=0;i<FILTERS;i++){ItemStack f=templates.getStackInSlot(i);if(!f.isEmpty()&&ItemStack.isSameItemSameTags(f,s))return true;}
        return false;
    }
    final ItemStackHandler inventory=new ItemStackHandler(REAL){
        @Override public boolean isItemValid(int slot,ItemStack s){return slot<INPUTS?accepts(s):slot==STOCK&&!admin;}
        @Override protected void onContentsChanged(int slot){setChanged();}
    };
    int deposited(){int total=0;for(int i=0;i<INPUTS;i++){ItemStack s=inventory.getStackInSlot(i);if(accepts(s))total+=s.getCount();}return total;}
    boolean exchange(){
        ItemStack reward=templates.getStackInSlot(REWARD);
        if(reward.isEmpty()||required<1||rewardCount<1||rewardCount>reward.getMaxStackSize()||deposited()<required)return false;
        ItemStack out=inventory.getStackInSlot(OUTPUT),stock=inventory.getStackInSlot(STOCK);
        if(!out.isEmpty()&&!ItemStack.isSameItemSameTags(out,reward)||out.getCount()+rewardCount>reward.getMaxStackSize())return false;
        if(!admin&&(!ItemStack.isSameItemSameTags(stock,reward)||stock.getCount()<rewardCount))return false;
        int left=required;
        for(int i=0;i<INPUTS&&left>0;i++){ItemStack s=inventory.getStackInSlot(i);if(accepts(s))left-=inventory.extractItem(i,Math.min(left,s.getCount()),false).getCount();}
        if(!admin)inventory.extractItem(STOCK,rewardCount,false);
        inventory.setStackInSlot(OUTPUT,reward.copyWithCount(out.getCount()+rewardCount));
        setChanged();return true;
    }
    static void tick(Level l,BlockPos p,BlockState s,ExchangeEntity e){if(e.automatic&&l.getGameTime()%5==0)e.exchange();}
    final IItemHandler automation=new IItemHandler(){
        public int getSlots(){return REAL;}
        public ItemStack getStackInSlot(int i){return i==STOCK?ItemStack.EMPTY:inventory.getStackInSlot(i).copy();}
        public ItemStack insertItem(int i,ItemStack s,boolean sim){return i<INPUTS?inventory.insertItem(i,s,sim):s;}
        public ItemStack extractItem(int i,int n,boolean sim){return i==OUTPUT?inventory.extractItem(i,n,sim):ItemStack.EMPTY;}
        public int getSlotLimit(int i){return inventory.getSlotLimit(i);}
        public boolean isItemValid(int i,ItemStack s){return i<INPUTS&&accepts(s);}
    };
    private LazyOptional<IItemHandler> cap=LazyOptional.of(()->automation);
    @Override public <T> @NotNull LazyOptional<T> getCapability(@NotNull Capability<T> c,@Nullable Direction side){return c==ForgeCapabilities.ITEM_HANDLER?cap.cast():super.getCapability(c,side);}
    @Override public void invalidateCaps(){super.invalidateCaps();cap.invalidate();}
    @Override public void reviveCaps(){super.reviveCaps();cap=LazyOptional.of(()->automation);}
    @Override protected void saveAdditional(CompoundTag t){super.saveAdditional(t);t.put("Inventory",inventory.serializeNBT());t.put("Templates",templates.serializeNBT());if(owner!=null)t.putUUID("Owner",owner);t.putInt("Required",required);t.putInt("RewardCount",rewardCount);t.putBoolean("Admin",admin);t.putBoolean("Auto",automatic);}
    @Override public void load(CompoundTag t){super.load(t);inventory.deserializeNBT(t.getCompound("Inventory"));if(inventory.getSlots()!=REAL)inventory.setSize(REAL);templates.deserializeNBT(t.getCompound("Templates"));if(templates.getSlots()!=28)templates.setSize(28);owner=t.hasUUID("Owner")?t.getUUID("Owner"):null;required=Math.max(1,Math.min(1728,t.getInt("Required")));rewardCount=Math.max(1,Math.min(64,t.getInt("RewardCount")));admin=t.getBoolean("Admin");automatic=t.getBoolean("Auto");}
}
