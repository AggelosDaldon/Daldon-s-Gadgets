package com.daldon.gadgets;

import java.util.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.registries.ForgeRegistries;

public final class WoodConverterMenu extends AbstractContainerMenu {
    public static final int COLS=6,ROWS=4,PAGE_SIZE=COLS*ROWS,PREV=PAGE_SIZE,NEXT=PAGE_SIZE+1;
    private static final int INPUT=0,OUTPUT=1,FIRST_PREVIEW=2,FIRST_PLAYER=FIRST_PREVIEW+PAGE_SIZE;
    private final ContainerLevelAccess access;
    private final Player owner;
    private final boolean server,stone;
    private final SimpleContainer result=new SimpleContainer(1),preview=new SimpleContainer(PAGE_SIZE);
    private final SimpleContainer input=new SimpleContainer(1){
        @Override public void setChanged(){super.setChanged();WoodConverterMenu.this.slotsChanged(this);}
    };
    private final SimpleContainerData data=new SimpleContainerData(3);
    private WoodConverterIndex index;
    private StoneConverterIndex stoneIndex;
    private ItemStack lastInput=ItemStack.EMPTY;
    private List<Item> allOptions=List.of(),options=List.of();
    private String query="";
    private Item chosen;
    public WoodConverterMenu(int id,Inventory inv){this(id,inv,ContainerLevelAccess.NULL,false,false);}
    public WoodConverterMenu(int id,Inventory inv,boolean stone){this(id,inv,ContainerLevelAccess.NULL,false,stone);}
    public WoodConverterMenu(int id,Inventory inv,ContainerLevelAccess access){this(id,inv,access,true,false);}
    public WoodConverterMenu(int id,Inventory inv,ContainerLevelAccess access,boolean stone){this(id,inv,access,true,stone);}
    private WoodConverterMenu(int id,Inventory inv,ContainerLevelAccess access,boolean server,boolean stone){
        super(stone?Gadgets.STONE_CONVERTER_MENU.get():Gadgets.WOOD_CONVERTER_MENU.get(),id);this.owner=inv.player;this.server=server;this.access=access;this.stone=stone;
        data.set(1,1);data.set(2,-1);
        addSlot(new Slot(input,0,20,42));
        addSlot(new Slot(result,0,20,88){
            @Override public boolean mayPlace(ItemStack stack){return false;}
            @Override public boolean mayPickup(Player p){return !server||canConvert(p);}
            @Override public void onTake(Player p,ItemStack stack){
                if(server&&canConvert(p)){
                    input.removeItem(0,1);
                    access.execute((level,pos)->level.playSound(null,pos,stone?net.minecraft.sounds.SoundEvents.STONE_PLACE:net.minecraft.sounds.SoundEvents.WOOD_PLACE,net.minecraft.sounds.SoundSource.BLOCKS,0.5F,1.15F));
                    refresh();
                }
                super.onTake(p,stack);
            }
        });
        for(int i=0;i<PAGE_SIZE;i++)addSlot(new Slot(preview,i,62+i%COLS*18,42+i/COLS*18){
            @Override public boolean mayPlace(ItemStack stack){return false;}
            @Override public boolean mayPickup(Player p){return false;}
        });
        for(int r=0;r<3;r++)for(int c=0;c<9;c++)addSlot(new Slot(inv,c+r*9+9,8+c*18,150+r*18));
        for(int c=0;c<9;c++)addSlot(new Slot(inv,c,8+c*18,208));
        addDataSlots(data);
    }
    public int page(){return data.get(0);}
    public int pages(){return data.get(1);}
    public int selected(){return data.get(2);}
    private boolean canConvert(Player p){
        ItemStack stack=input.getItem(0);
        return stillValid(p)&&!stack.isEmpty()&&!stack.hasTag()&&chosen!=null&&allOptions.contains(chosen)&&options.contains(chosen)
                &&ItemStack.isSameItemSameTags(stack,lastInput)
                &&(!stone||stoneIndex!=null&&stoneIndex.permits(stack,chosen));
    }
    @Override public void slotsChanged(Container container){
        if(server){
            ItemStack stack=input.getItem(0);
            if(!ItemStack.isSameItemSameTags(stack,lastInput)){
                lastInput=stack.copy();chosen=null;data.set(0,0);
                if(stone){
                    if(stoneIndex==null&&!stack.isEmpty())stoneIndex=new StoneConverterIndex();
                    allOptions=stoneIndex==null?List.of():stoneIndex.options(stack);
                }else{
                    if(index==null&&!stack.isEmpty())index=new WoodConverterIndex();
                    allOptions=index==null?List.of():index.options(stack);
                }
                filterOptions();
                if(!options.isEmpty())chosen=options.get(0);
            }
            refresh();
        }
        super.slotsChanged(container);
    }
    private void filterOptions(){
        if(query.isBlank()){options=allOptions;return;}
        options=allOptions.stream().filter(item->{
            ResourceLocation id=ForgeRegistries.ITEMS.getKey(item);
            return id!=null&&WoodFamily.searchMatches(query,id.getNamespace(),id.getPath(),new ItemStack(item).getHoverName().getString());
        }).toList();
    }
    public void search(Player p,String value){
        if(!server||p!=owner||!stillValid(p)||value.length()>WoodConverterNetwork.MAX_QUERY||query.equals(value))return;
        query=value;data.set(0,0);
        filterOptions();
        // Keep the result only when it remains valid. Never silently replace a
        // selected output with another item while a search is in flight.
        if(chosen!=null&&!options.contains(chosen))chosen=null;
        refresh();broadcastChanges();
    }
    public void select(Player p,ResourceLocation id){
        if(!server||p!=owner||!stillValid(p)||!ForgeRegistries.ITEMS.containsKey(id))return;
        Item item=ForgeRegistries.ITEMS.getValue(id);
        if(item==null||!options.contains(item)||!allOptions.contains(item)||stone&&(stoneIndex==null||!stoneIndex.permits(input.getItem(0),item)))return;
        chosen=item;refresh();broadcastChanges();
    }
    private void refresh(){
        int pages=Math.max(1,(options.size()+PAGE_SIZE-1)/PAGE_SIZE);
        int page=Math.max(0,Math.min(pages-1,data.get(0)));
        data.set(0,page);data.set(1,pages);
        int start=page*PAGE_SIZE,selected=-1;
        for(int i=0;i<PAGE_SIZE;i++){
            Item option=start+i<options.size()?options.get(start+i):null;
            preview.setItem(i,option==null?ItemStack.EMPTY:new ItemStack(option));
            if(option!=null&&option==chosen)selected=i;
        }
        data.set(2,selected);
        result.setItem(0,canConvert(owner)?new ItemStack(chosen):ItemStack.EMPTY);
    }
    @Override public boolean clickMenuButton(Player p,int id){
        if(!server||!stillValid(p)||p!=owner)return false;
        if(id==PREV||id==NEXT){
            data.set(0,page()+(id==NEXT?1:-1));refresh();broadcastChanges();return true;
        }
        return false;
    }
    @Override public boolean stillValid(Player p){
        return !server||(p==owner&&!p.isSpectator()&&AbstractContainerMenu.stillValid(access,p,stone?Gadgets.STONE_CONVERTER.get():Gadgets.WOOD_CONVERTER.get()));
    }
    @Override public boolean canTakeItemForPickAll(ItemStack stack,Slot slot){return slot.container!=preview&&slot.container!=result&&super.canTakeItemForPickAll(stack,slot);}
    @Override public ItemStack quickMoveStack(Player player,int slotId){
        if(slotId<0||slotId>=slots.size()||!stillValid(player))return ItemStack.EMPTY;
        if(slotId>=FIRST_PREVIEW&&slotId<FIRST_PLAYER)return ItemStack.EMPTY;
        Slot slot=slots.get(slotId);if(!slot.hasItem()||!slot.mayPickup(player))return ItemStack.EMPTY;
        ItemStack stack=slot.getItem(),copy=stack.copy();
        if(slotId==OUTPUT){
            if(!moveItemStackTo(stack,FIRST_PLAYER,slots.size(),true))return ItemStack.EMPTY;
            slot.onTake(player,copy);
        }else{
            if(slotId==INPUT){
                if(!moveItemStackTo(stack,FIRST_PLAYER,slots.size(),false))return ItemStack.EMPTY;
            }else if(!moveItemStackTo(stack,INPUT,INPUT+1,false))return ItemStack.EMPTY;
            if(stack.isEmpty())slot.set(ItemStack.EMPTY);else slot.setChanged();
            slot.onTake(player,stack);
        }
        return copy;
    }
    @Override public void removed(Player p){super.removed(p);if(server)clearContainer(p,input);}
}
