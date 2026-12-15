package com.daldon.gadgets;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;

public final class XpBankMenu extends AbstractContainerMenu {
    private final ContainerLevelAccess access;
    private final ContainerData data;
    private final Player owner;
    private final boolean server;
    public XpBankMenu(int id,Inventory inv){this(id,inv,ContainerLevelAccess.NULL,false);}
    public XpBankMenu(int id,Inventory inv,ContainerLevelAccess access){this(id,inv,access,true);}
    private XpBankMenu(int id,Inventory inv,ContainerLevelAccess access,boolean server){
        super(Gadgets.XP_BANK_MENU.get(),id);this.access=access;this.owner=inv.player;this.server=server;
        data=server?new ContainerData(){
            public int get(int i){
                long n=i<4?XpBankData.get((ServerPlayer)owner).balance(owner.getUUID()):XpMath.points(owner);
                return (int)((n>>>((i%4)*16))&65535L);
            }
            public void set(int i,int v){}
            public int getCount(){return 8;}
        }:new SimpleContainerData(8);
        addDataSlots(data);
    }
    private long decode(int offset){long n=0;for(int i=0;i<4;i++)n|=((long)data.get(offset+i)&65535L)<<(i*16);return n;}
    public long balance(){return decode(0);}
    public long playerXp(){return decode(4);}
    @Override public boolean stillValid(Player p){return !server||(!p.isSpectator()&&p==owner&&AbstractContainerMenu.stillValid(access,p,Gadgets.XP_BANK.get()));}
    @Override public ItemStack quickMoveStack(Player p,int slot){return ItemStack.EMPTY;}
    public void transfer(ServerPlayer p,boolean deposit,boolean all,long requested){
        if(!server||p!=owner||!stillValid(p)||p.isSpectator()||p.isCreative()||(!all&&requested<=0))return;
        XpBankData bank=XpBankData.get(p);
        long held=XpMath.points(p),stored=bank.balance(p.getUUID());
        if(held>XpMath.MAX_PLAYER_XP)return;
        long available=deposit?Math.min(held,Long.MAX_VALUE-stored):Math.min(stored,(long)XpMath.MAX_PLAYER_XP-held);
        long amount=all?available:requested>100000?-1:XpMath.levelTransfer(held,(int)requested,deposit);
        if(amount<=0||amount>available){p.displayClientMessage(Component.translatable("gui.daldonsgadgets.xp_bank.unavailable"),true);return;}
        long nextHeld=deposit?held-amount:held+amount;
        long nextBank=deposit?stored+amount:stored-amount;
        XpMath.setPoints(p,nextHeld);bank.set(p.getUUID(),nextBank);
        broadcastChanges();
    }
}
