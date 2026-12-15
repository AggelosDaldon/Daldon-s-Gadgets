package com.daldon.gadgets;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.nbt.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.items.ItemStackHandler;

public final class ExchangeEntity extends BlockEntity {
    public static final int MAX_TRADES=256, ALTERNATIVES=27, REAL=29;
    public record Trade(UUID id,List<ItemStack> inputs,int amount,ItemStack reward){
        public boolean accepts(ItemStack s){return !s.isEmpty()&&inputs.stream().anyMatch(f->ItemStack.isSameItemSameTags(f,s));}
        public CompoundTag save(){CompoundTag t=new CompoundTag();t.putUUID("Id",id);t.putInt("Amount",amount);ListTag list=new ListTag();for(ItemStack s:inputs)list.add(s.save(new CompoundTag()));t.put("Inputs",list);t.put("Reward",reward.save(new CompoundTag()));return t;}
        public static Trade load(CompoundTag t){
            List<ItemStack> inputs=new ArrayList<>();ListTag list=t.getList("Inputs",10);
            for(int i=0;i<Math.min(ALTERNATIVES,list.size());i++){ItemStack s=ItemStack.of(list.getCompound(i));if(!s.isEmpty()&&inputs.stream().noneMatch(f->ItemStack.isSameItemSameTags(f,s)))inputs.add(s.copyWithCount(1));}
            ItemStack reward=ItemStack.of(t.getCompound("Reward"));int amount=t.getInt("Amount");
            if(inputs.isEmpty()||reward.isEmpty()||amount<1||amount>1728||reward.getCount()>reward.getMaxStackSize())return null;
            return new Trade(t.hasUUID("Id")?t.getUUID("Id"):UUID.randomUUID(),List.copyOf(inputs),amount,reward);
        }
    }
    final List<Trade> trades=new ArrayList<>();
    int revision;
    // Recover real stacks from older versions; never turn an old stock-funded
    // exchange into an infinite reward source without administrator approval.
    final ItemStackHandler inventory=new ItemStackHandler(REAL){@Override protected void onContentsChanged(int slot){setChanged();}};
    public ExchangeEntity(BlockPos p,BlockState s){super(Gadgets.EXCHANGE_ENTITY.get(),p,s);}
    boolean canConfigure(Player p){return p.hasPermissions(2)&&!p.isSpectator();}
    public void changed(){revision++;setChanged();}
    @Override protected void saveAdditional(CompoundTag t){super.saveAdditional(t);ListTag list=new ListTag();for(Trade tr:trades)list.add(tr.save());t.put("Trades",list);t.put("Inventory",inventory.serializeNBT());t.putInt("Revision",revision);}
    @Override public void load(CompoundTag t){super.load(t);trades.clear();ListTag list=t.getList("Trades",10);for(int i=0;i<Math.min(MAX_TRADES,list.size());i++){Trade tr=Trade.load(list.getCompound(i));if(tr!=null&&trades.stream().noneMatch(x->x.id().equals(tr.id())))trades.add(tr);}
        if(!t.contains("Trades")&&t.getBoolean("Admin")&&t.contains("Templates")){ItemStackHandler old=new ItemStackHandler(28);old.deserializeNBT(t.getCompound("Templates"));if(old.getSlots()==28){List<ItemStack> in=new ArrayList<>();for(int i=0;i<27;i++)if(!old.getStackInSlot(i).isEmpty())in.add(old.getStackInSlot(i).copyWithCount(1));ItemStack reward=old.getStackInSlot(27);if(!in.isEmpty()&&!reward.isEmpty())trades.add(new Trade(UUID.randomUUID(),List.copyOf(in),Math.max(1,Math.min(1728,t.getInt("Required"))),reward.copyWithCount(Math.max(1,Math.min(reward.getMaxStackSize(),t.getInt("RewardCount"))))));}}
        inventory.deserializeNBT(t.getCompound("Inventory"));if(inventory.getSlots()!=REAL)inventory.setSize(REAL);revision=t.getInt("Revision");
    }
}
