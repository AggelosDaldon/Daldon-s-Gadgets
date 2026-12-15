package com.daldon.gadgets.client;

import com.daldon.gadgets.*;
import java.text.NumberFormat;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public final class XpBankScreen extends AbstractContainerScreen<XpBankMenu> {
    private EditBox amount;
    private String draft="100";
    private WoodButton deposit,withdraw,depositAll,withdrawAll;
    public XpBankScreen(XpBankMenu menu,Inventory inv,Component title){super(menu,inv,title);imageWidth=242;imageHeight=200;}
    private String tr(String key){return Component.translatable("gui.daldonsgadgets.xp_bank."+key).getString();}
    private String fmt(long value){return NumberFormat.getIntegerInstance().format(value);}
    private long entered(){try{return Math.max(0,Long.parseLong(draft));}catch(NumberFormatException e){return 0;}}
    private void text(GuiGraphics g,String s,int x,int y,int c){g.drawString(font,s,x,y,c,false);}
    private void center(GuiGraphics g,String s,int x,int y,int c){text(g,s,x-font.width(s)/2,y,c);}
    private String fit(String s,int w){return font.plainSubstrByWidth(s,w);}
    private WoodButton button(int x,int y,int w,int h,String label,Runnable action,int tone){return addRenderableWidget(new WoodButton(leftPos+x,topPos+y,w,h,Component.literal(label),action,tone));}
    private final class WoodButton extends AbstractButton{
        private final Runnable action;private final int tone;
        WoodButton(int x,int y,int w,int h,Component label,Runnable action,int tone){super(x,y,w,h,label);this.action=action;this.tone=tone;}
        @Override public void onPress(){action.run();}
        @Override protected void renderWidget(GuiGraphics g,int mx,int my,float delta){
            int x=getX(),y=getY(),w=getWidth(),h=getHeight();
            g.fill(x,y,x+w,y+h,0xff62482f);
            g.fill(x+1,y+1,x+w-1,y+h-1,!active?0xffb9a78d:isHoveredOrFocused()?0xffd5ce9e:tone);
            g.fill(x+2,y+2,x+w-2,y+3,0xffe6d5b6);g.fill(x+2,y+h-3,x+w-2,y+h-2,0xff8e7655);
            center(g,fit(getMessage().getString(),w-6),x+w/2,y+(h-8)/2,active?0xff3d3021:0xff766b58);
        }
        @Override protected void updateWidgetNarration(NarrationElementOutput out){defaultButtonNarrationText(out);}
    }
    @Override protected void init(){
        super.init();
        amount=new EditBox(font,leftPos+14,topPos+87,214,20,Component.literal(tr("amount")));
        amount.setMaxLength(19);amount.setFilter(v->v.matches("[0-9]*"));amount.setValue(draft);amount.setResponder(v->draft=v);addRenderableWidget(amount);
        for(int i=0;i<3;i++){int n=new int[]{10,100,1000}[i];button(14+i*73,112,68,17,Integer.toString(n),()->amount.setValue(Integer.toString(n)),0xffd5ba91);}
        deposit=button(14,137,104,23,tr("deposit"),()->send(true,false),0xffa4bd80);
        withdraw=button(124,137,104,23,tr("withdraw"),()->send(false,false),0xffddbe83);
        depositAll=button(14,166,104,21,tr("deposit_all"),()->send(true,true),0xffc2cc9c);
        withdrawAll=button(124,166,104,21,tr("withdraw_all"),()->send(false,true),0xffe0cba6);
        updateButtons();
    }
    private void send(boolean deposit,boolean all){BoardNetwork.CHANNEL.sendToServer(new XpBankNetwork.Transfer(menu.containerId,deposit,all,entered()));}
    private void updateButtons(){
        long held=menu.playerXp(),stored=menu.balance(),n=entered();
        boolean allowed=minecraft!=null&&minecraft.player!=null&&!minecraft.player.isCreative()&&!minecraft.player.isSpectator()&&held<=XpMath.MAX_PLAYER_XP;
        long put=allowed?Math.min(held,Long.MAX_VALUE-stored):0,take=allowed?Math.min(stored,(long)XpMath.MAX_PLAYER_XP-held):0;
        deposit.active=n>0&&n<=put;withdraw.active=n>0&&n<=take;depositAll.active=put>0;withdrawAll.active=take>0;
    }
    @Override public void containerTick(){super.containerTick();updateButtons();}
    @Override public boolean keyPressed(int key,int scan,int modifiers){
        if(amount!=null&&amount.isFocused()&&key!=256){if(amount.keyPressed(key,scan,modifiers))return true;if(key!=258)return true;}
        return super.keyPressed(key,scan,modifiers);
    }
    @Override protected void renderBg(GuiGraphics g,float partial,int mx,int my){
        int x=leftPos,y=topPos;
        g.fill(x-1,y-1,x+243,y+201,0xff463022);g.fill(x,y,x+242,y+200,0xff99714c);g.fill(x+3,y+3,x+239,y+197,0xffecd6b2);
        g.fill(x+5,y+5,x+237,y+25,0xff705038);
        g.fill(x+14,y+32,x+118,y+70,0xff977751);g.fill(x+15,y+33,x+117,y+69,0xfff4e3c4);
        g.fill(x+124,y+32,x+228,y+70,0xff6d7851);g.fill(x+125,y+33,x+227,y+69,0xffe0e6ba);
        g.fill(x+19,y+63,x+113,y+66,0xffd3be99);g.fill(x+129,y+63,x+223,y+66,0xffa5b67b);
    }
    @Override protected void renderLabels(GuiGraphics g,int mx,int my){
        center(g,title.getString(),121,12,0xffffedcb);
        center(g,fit(tr("your_xp"),96),66,38,0xff6e533b);center(g,fit(tr("balance"),96),176,38,0xff53633d);
        String held=fmt(menu.playerXp()),bank=fmt(menu.balance());
        center(g,fit(held,96),66,50,0xff423321);center(g,fit(bank,96),176,50,0xff35482b);
        text(g,tr("amount"),14,76,0xff60482f);
    }
    @Override public void render(GuiGraphics g,int mx,int my,float partial){
        updateButtons();renderBackground(g);super.render(g,mx,my,partial);
        if(mx>=leftPos+124&&mx<leftPos+228&&my>=topPos+32&&my<topPos+70)g.renderTooltip(font,Component.literal(fmt(menu.balance())+" XP"),mx,my);
        if(mx>=leftPos+14&&mx<leftPos+118&&my>=topPos+32&&my<topPos+70)g.renderTooltip(font,Component.literal(fmt(menu.playerXp())+" XP"),mx,my);
    }
}
