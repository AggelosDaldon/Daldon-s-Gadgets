package com.daldon.gadgets;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.items.*;
public final class ExchangeMenu extends AbstractContainerMenu {
    final ExchangeEntity entity;
    public final boolean configure;
    final ContainerData data;
    public ExchangeMenu(int id,Inventory p,boolean configure){this(id,p,null,configure,new ItemStackHandler(29),new ItemStackHandler(28),new SimpleContainerData(5));}
    public ExchangeMenu(int id,Inventory p,ExchangeEntity e,boolean configure){this(id,p,e,configure,e.inventory,e.templates,new ContainerData(){
        public int get(int i){return switch(i){case 0->e.required;case 1->e.rewardCount;case 2->e.admin?1:0;case 3->e.automatic?1:0;case 4->e.deposited();default->0;};}
        public void set(int i,int v){}
        public int getCount(){return 5;}
    });}
    private ExchangeMenu(int id,Inventory p,ExchangeEntity e,boolean configure,ItemStackHandler real,ItemStackHandler filters,ContainerData data){
        super(Gadgets.EXCHANGE_MENU.get(),id);this.entity=e;this.configure=configure;this.data=data;
        for(int i=0;i<29;i++){
            int idx=i;int x=i<27?8+i%9*18:i==27?194:230;int y=i<27?112+i/9*18:130;
            addSlot(new SlotItemHandler(real,i,x,y){
                @Override public boolean mayPlace(ItemStack s){return idx<27?(entity==null||entity.accepts(s)):idx==27&&configure&&(entity==null||entity.canConfigure(p.player)&&!entity.admin);}
                @Override public boolean mayPickup(Player u){return idx==28||idx==27&&configure&&(entity==null||entity.canConfigure(u))||idx<27;}
                @Override public void setChanged(){super.setChanged();if(entity!=null)entity.setChanged();}
            });
        }
        for(int i=0;i<28;i++)addSlot(new SlotItemHandler(filters,i,i<27?8+i%9*18:230,i<27?26+i/9*18:44){
            @Override public boolean mayPlace(ItemStack s){return false;}
            @Override public boolean mayPickup(Player p){return false;}
        });
        for(int r=0;r<3;r++)for(int c=0;c<9;c++)addSlot(new Slot(p,9+r*9+c,44+c*18,190+r*18));
        for(int c=0;c<9;c++)addSlot(new Slot(p,c,44+c*18,248));
        addDataSlots(data);
    }
    public int value(int i){return data.get(i);}
    @Override public boolean stillValid(Player p){return entity==null||(!entity.isRemoved()&&p.level()==entity.getLevel()&&p.level().getBlockEntity(entity.getBlockPos())==entity&&p.distanceToSqr(Vec3.atCenterOf(entity.getBlockPos()))<=64);}
    @Override public void clicked(int id,int button,ClickType type,Player p){
        if(id>=29&&id<57){
            if(entity!=null&&configure&&entity.canConfigure(p)&&stillValid(p)&&type==ClickType.PICKUP){ItemStack cursor=getCarried();entity.templates.setStackInSlot(id-29,button==1||cursor.isEmpty()?ItemStack.EMPTY:cursor.copyWithCount(1));broadcastChanges();}return;
        }
        // Prevent collect-all from ever drawing a ghost template into the cursor.
        if(type==ClickType.PICKUP_ALL)return;
        super.clicked(id,button,type,p);
    }
    @Override public boolean clickMenuButton(Player p,int id){
        if(entity==null||p.isSpectator()||!stillValid(p))return false;
        if(id==0){boolean ok=entity.exchange();broadcastChanges();return ok;}
        if(!configure||!entity.canConfigure(p)||!p.mayBuild()||!p.level().mayInteract(p,entity.getBlockPos()))return false;
        switch(id){
            case 1->entity.required=Math.max(1,entity.required-1);
            case 2->entity.required=Math.min(1728,entity.required+1);
            case 3->entity.rewardCount=Math.max(1,entity.rewardCount-1);
            case 4->entity.rewardCount=Math.min(64,entity.rewardCount+1);
            case 5->entity.automatic=!entity.automatic;
            case 6->{if(!p.hasPermissions(2))return false;entity.admin=!entity.admin;}
            case 7->entity.required=Math.max(1,entity.required-10);
            case 8->entity.required=Math.min(1728,entity.required+10);
            default->{return false;}
        }
        entity.setChanged();broadcastChanges();return true;
    }
    @Override public ItemStack quickMoveStack(Player p,int i){
        if(i<0||i>=slots.size()||i>=29&&i<57)return ItemStack.EMPTY;Slot slot=slots.get(i);if(!slot.hasItem()||!slot.mayPickup(p))return ItemStack.EMPTY;
        ItemStack s=slot.getItem(),original=s.copy();
        if(i<29){if(!moveItemStackTo(s,57,93,true))return ItemStack.EMPTY;}
        else if(!moveItemStackTo(s,0,27,false))return ItemStack.EMPTY;
        if(s.isEmpty())slot.set(ItemStack.EMPTY);else slot.setChanged();
        if(s.getCount()==original.getCount())return ItemStack.EMPTY;slot.onTake(p,s);return original;
    }
}
