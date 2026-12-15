package com.daldon.gadgets;
import java.util.*;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.items.*;
public final class ExchangeMenu extends AbstractContainerMenu {
    final ExchangeEntity entity;
    public final boolean configure;
    final ItemStackHandler deposit=new ItemStackHandler(27), draft=new ItemStackHandler(28);
    final ContainerData data;
    int selected=-1, editing=-1, amount=1, revision=-1,page=0;
    boolean editor;
    public static final int PAGE=5;
    final ItemStackHandler preview=new ItemStackHandler(PAGE*2);
    public ExchangeMenu(int id,Inventory p,boolean configure){this(id,p,null,configure);}
    public ExchangeMenu(int id,Inventory p,ExchangeEntity e,boolean configure){
        super(Gadgets.EXCHANGE_MENU.get(),id);entity=e;this.configure=configure;
        data=e==null?new SimpleContainerData(7):new ContainerData(){
            public int get(int i){return switch(i){case 0->selected;case 1->editor?1:0;case 2->amount;case 3->page;case 4->e.trades.size();case 5->editing;case 6->revision;default->0;};}
            public void set(int i,int v){}public int getCount(){return 7;}
        };
        // Deposit slots are private to each menu, not shared between customers.
        for(int i=0;i<27;i++){final int idx=i;addSlot(new SlotItemHandler(deposit,i,116+i%9*18,78+i/9*18){
            @Override public boolean isActive(){return !configure;}
            @Override public boolean mayPlace(ItemStack s){return !configure&&(entity==null||current()!=null&&current().accepts(s));}
            @Override public boolean mayPickup(Player p){return !configure;}
        });}
        for(int i=0;i<28;i++)addSlot(new SlotItemHandler(draft,i,i<27?116+i%9*18:242,i<27?(configure?78:22)+i/9*18:(configure?37:8)){
            @Override public boolean isActive(){return configure?value(1)==1:value(1)==0;}
            @Override public boolean mayPlace(ItemStack s){return false;}@Override public boolean mayPickup(Player p){return false;}
        });
        // Player view uses the same ghost slots above the deposit grid.
        // Reposition them by mode at construction (no overlapping active slots).
        for(int i=0;i<PAGE*2;i++)addSlot(new SlotItemHandler(preview,i,i%2==0?10:69,26+i/2*28){
            @Override public boolean mayPlace(ItemStack s){return false;}@Override public boolean mayPickup(Player p){return false;}
            @Override public boolean isActive(){return value(1)==0;}
        });
        for(int r=0;r<3;r++)for(int c=0;c<9;c++)addSlot(new Slot(p,9+r*9+c,62+c*18,186+r*18));
        for(int c=0;c<9;c++)addSlot(new Slot(p,c,62+c*18,244));
        addDataSlots(data);
        if(e!=null){revision=e.revision;selected=e.trades.isEmpty()?-1:0;refresh();}
    }
    public int value(int i){return data.get(i);}
    ExchangeEntity.Trade current(){return entity!=null&&selected>=0&&selected<entity.trades.size()?entity.trades.get(selected):null;}
    void clearDraft(){for(int i=0;i<28;i++)draft.setStackInSlot(i,ItemStack.EMPTY);}
    void fill(ExchangeEntity.Trade t){clearDraft();if(t==null){amount=1;return;}for(int i=0;i<t.inputs().size();i++)draft.setStackInSlot(i,t.inputs().get(i).copy());draft.setStackInSlot(27,t.reward().copy());amount=t.amount();}
    void refresh(){
        if(entity==null)return;
        revision=entity.revision;page=Math.max(0,Math.min(page,Math.max(0,(entity.trades.size()-1)/PAGE)));
        if(selected>=entity.trades.size())selected=entity.trades.size()-1;
        for(int i=0;i<PAGE;i++){int j=page*PAGE+i;var t=j<entity.trades.size()?entity.trades.get(j):null;preview.setStackInSlot(i*2,t==null?ItemStack.EMPTY:t.inputs().get(0).copyWithCount(Math.min(t.amount(),64)));preview.setStackInSlot(i*2+1,t==null?ItemStack.EMPTY:t.reward().copy());}
        if(!editor)fill(current());
    }
    @Override public void broadcastChanges(){if(entity!=null&&revision!=entity.revision){editor=false;editing=-1;selected=-1;refresh();}super.broadcastChanges();}
    @Override public boolean stillValid(Player p){return entity==null||(!entity.isRemoved()&&p.level()==entity.getLevel()&&p.level().getBlockEntity(entity.getBlockPos())==entity&&p.distanceToSqr(Vec3.atCenterOf(entity.getBlockPos()))<=64&&(!configure||entity.canConfigure(p)));}
    boolean allowed(Player p){return entity!=null&&configure&&stillValid(p)&&entity.canConfigure(p)&&p.level().mayInteract(p,entity.getBlockPos());}
    @Override public void clicked(int id,int button,ClickType type,Player p){
        if(id>=27&&id<65){
            if(id<55&&allowed(p)&&editor&&revision==entity.revision&&type==ClickType.PICKUP){ItemStack cursor=getCarried();draft.setStackInSlot(id-27,button==1||cursor.isEmpty()?ItemStack.EMPTY:cursor.copyWithCount(id==54?Math.min(cursor.getCount(),cursor.getMaxStackSize()):1));super.broadcastChanges();}
            return;
        }
        if(id>=0&&id<27&&configure||type==ClickType.PICKUP_ALL)return;
        super.clicked(id,button,type,p);
    }
    @Override public boolean clickMenuButton(Player p,int id){
        if(entity==null||p.isSpectator()||!stillValid(p))return false;
        if(revision!=entity.revision){editor=false;editing=-1;selected=-1;refresh();broadcastChanges();return false;}
        if(id>=20&&id<25&&!editor){int next=page*PAGE+id-20;if(next>=entity.trades.size())return false;selected=next;refresh();}
        else if(id==10&&!editor){page--;refresh();}
        else if(id==11&&!editor){page++;refresh();}
        else if(!configure&&(id==0||id==1)){boolean ok=trade(p,id==1);broadcastChanges();return ok;}
        else if(allowed(p)){
            switch(id){
                case 2->{if(editor||entity.trades.size()>=ExchangeEntity.MAX_TRADES)return false;editor=true;editing=-1;fill(null);}
                case 3->{if(editor||current()==null)return false;editing=selected;editor=true;fill(current());}
                case 4->{if(editor||current()==null)return false;entity.trades.remove(selected);entity.changed();refresh();}
                case 5->{if(editor||current()==null||entity.trades.size()>=ExchangeEntity.MAX_TRADES)return false;var t=current();entity.trades.add(new ExchangeEntity.Trade(UUID.randomUUID(),t.inputs().stream().map(ItemStack::copy).toList(),t.amount(),t.reward().copy()));entity.changed();selected=entity.trades.size()-1;page=selected/PAGE;refresh();}
                case 6->{if(!editor)return false;List<ItemStack> in=new ArrayList<>();for(int i=0;i<27;i++){ItemStack s=draft.getStackInSlot(i);if(!s.isEmpty()&&in.stream().noneMatch(f->ItemStack.isSameItemSameTags(f,s)))in.add(s.copyWithCount(1));}ItemStack reward=draft.getStackInSlot(27);if(in.isEmpty()||reward.isEmpty())return false;
                    if(editing<0&&entity.trades.size()>=ExchangeEntity.MAX_TRADES)return false;
                    var t=new ExchangeEntity.Trade(editing<0?UUID.randomUUID():entity.trades.get(editing).id(),List.copyOf(in),amount,reward.copy());
                    if(editing<0){entity.trades.add(t);selected=entity.trades.size()-1;}else{entity.trades.set(editing,t);selected=editing;}entity.changed();editor=false;editing=-1;page=selected/PAGE;refresh();}
                case 7->{editor=false;editing=-1;refresh();}
                case 8->{if(!editor)return false;amount=Math.max(1,amount-1);}
                case 9->{if(!editor)return false;amount=Math.min(1728,amount+1);}
                case 12->{if(!editor)return false;amount=Math.max(1,amount-10);}
                case 13->{if(!editor)return false;amount=Math.min(1728,amount+10);}
                default->{return false;}
            }
        }else return false;
        broadcastChanges();return true;
    }
    boolean trade(Player p,boolean bulk){
        var t=current();if(t==null)return false;int count=0;for(int i=0;i<27;i++){ItemStack s=deposit.getStackInSlot(i);if(t.accepts(s))count+=s.getCount();}
        ItemStack reward=t.reward();int room=0;for(int i=0;i<36;i++){ItemStack s=p.getInventory().getItem(i);if(s.isEmpty())room+=reward.getMaxStackSize();else if(ItemStack.isSameItemSameTags(s,reward))room+=Math.max(0,reward.getMaxStackSize()-s.getCount());}
        int units=Math.min(count/t.amount(),room/reward.getCount());if(!bulk)units=Math.min(1,units);if(units<=0)return false;
        int left=units*t.amount();for(int i=0;i<27&&left>0;i++){ItemStack s=deposit.getStackInSlot(i);if(t.accepts(s))left-=deposit.extractItem(i,Math.min(left,s.getCount()),false).getCount();}
        int payout=units*reward.getCount();for(int i=0;i<36&&payout>0;i++){ItemStack s=p.getInventory().getItem(i);if(!s.isEmpty()&&!ItemStack.isSameItemSameTags(s,reward))continue;int n=Math.min(payout,reward.getMaxStackSize()-s.getCount());if(n>0){p.getInventory().setItem(i,reward.copyWithCount(s.getCount()+n));payout-=n;}}
        p.getInventory().setChanged();return true;
    }
    @Override public void removed(Player p){super.removed(p);if(!p.level().isClientSide)for(int i=0;i<27;i++){ItemStack s=deposit.extractItem(i,64,false);if(!s.isEmpty()&&!p.getInventory().add(s))p.drop(s,false);}}
    @Override public ItemStack quickMoveStack(Player p,int i){
        if(i<0||i>=slots.size()||i>=27&&i<65||configure)return ItemStack.EMPTY;Slot slot=slots.get(i);if(!slot.hasItem())return ItemStack.EMPTY;ItemStack s=slot.getItem(),original=s.copy();
        if(i<27){if(!moveItemStackTo(s,65,101,true))return ItemStack.EMPTY;}else if(!moveItemStackTo(s,0,27,false))return ItemStack.EMPTY;
        if(s.isEmpty())slot.set(ItemStack.EMPTY);else slot.setChanged();if(s.getCount()==original.getCount())return ItemStack.EMPTY;slot.onTake(p,s);return original;
    }
}
