package com.daldon.gadgets.client;
import com.daldon.gadgets.*;
import java.text.NumberFormat;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class XpBankScreen extends AbstractContainerScreen<XpBankMenu> {
    private int levels=1;
    private PanelButton minus,plus,deposit,withdraw,depositAll,withdrawAll;
    public XpBankScreen(XpBankMenu menu,Inventory inv,Component title){super(menu,inv,title);imageWidth=236;imageHeight=188;}
    private String tr(String key){return Component.translatable("gui.daldonsgadgets.xp_bank."+key).getString();}
    private String fmt(long value){return NumberFormat.getIntegerInstance().format(value);}
    private void text(GuiGraphics g,String s,int x,int y,int c){g.drawString(font,s,x,y,c,false);}
    private void center(GuiGraphics g,String s,int x,int y,int c){text(g,s,x-font.width(s)/2,y,c);}
    private String fit(String s,int w){return font.plainSubstrByWidth(s,w);}
    private PanelButton button(int x,int y,int w,int h,String label,Runnable action,int tone){return addRenderableWidget(new PanelButton(leftPos+x,topPos+y,w,h,Component.literal(label),action,tone));}
    private final class PanelButton extends AbstractButton{
        private final Runnable action;private final int tone;
        PanelButton(int x,int y,int w,int h,Component label,Runnable action,int tone){super(x,y,w,h,label);this.action=action;this.tone=tone;}
        @Override public void onPress(){action.run();}
        @Override protected void renderWidget(GuiGraphics g,int mx,int my,float delta){
            int x=getX(),y=getY(),w=getWidth(),h=getHeight();
            g.fill(x,y,x+w,y+h,0xff48443c);
            g.fill(x+1,y+1,x+w-1,y+h-1,!active?0xffaaa69c:isHoveredOrFocused()?0xffd5e0bb:tone);
            g.fill(x+2,y+2,x+w-2,y+3,0xffe7e5d6);g.fill(x+2,y+h-3,x+w-2,y+h-2,0xff77746a);
            center(g,fit(getMessage().getString(),w-6),x+w/2,y+(h-8)/2,active?0xff333b2c:0xff66645d);
        }
        @Override protected void updateWidgetNarration(NarrationElementOutput out){defaultButtonNarrationText(out);}
    }
    @Override protected void init(){
        super.init();
        minus=button(65,86,24,22,"-",()->change(-1),0xffc7c4b8);
        plus=button(147,86,24,22,"+",()->change(1),0xffc7c4b8);
        deposit=button(12,126,104,22,tr("deposit"),()->send(true,false),0xffa5bf85);
        withdraw=button(120,126,104,22,tr("withdraw"),()->send(false,false),0xffb8c2ac);
        depositAll=button(12,153,104,21,tr("deposit_all"),()->send(true,true),0xffc4cbb5);
        withdrawAll=button(120,153,104,21,tr("withdraw_all"),()->send(false,true),0xffc4cbb5);
        updateButtons();
    }
    private void change(int d){levels=Math.max(1,Math.min(100000,levels+d*(Screen.hasShiftDown()?10:1)));updateButtons();}
    private void send(boolean deposit,boolean all){BoardNetwork.CHANNEL.sendToServer(new XpBankNetwork.Transfer(menu.containerId,deposit,all,levels));}
    private void updateButtons(){
        long held=menu.playerXp(),stored=menu.balance();
        boolean allowed=minecraft!=null&&minecraft.player!=null&&!minecraft.player.isCreative()&&!minecraft.player.isSpectator()&&held<=XpMath.MAX_PLAYER_XP;
        long put=allowed?Math.min(held,Long.MAX_VALUE-stored):0,take=allowed?Math.min(stored,(long)XpMath.MAX_PLAYER_XP-held):0;
        long pd=XpMath.levelTransfer(held,levels,true),wd=XpMath.levelTransfer(held,levels,false);
        deposit.active=pd>0&&pd<=put;withdraw.active=wd>0&&wd<=take;depositAll.active=put>0;withdrawAll.active=take>0;
        minus.active=levels>1;plus.active=levels<100000;
    }
    @Override public void containerTick(){super.containerTick();updateButtons();}
    private void panel(GuiGraphics g,int x,int y,int w,int h,int fill){
        g.fill(x,y,x+w,y+h,0xff77746a);g.fill(x+1,y+1,x+w-1,y+h-1,fill);
        g.fill(x+1,y+1,x+w-1,y+2,0xffa4a295);
    }
    @Override protected void renderBg(GuiGraphics g,float partial,int mx,int my){
        int x=leftPos,y=topPos;
        g.fill(x-1,y-1,x+237,y+189,0xff3d3b35);g.fill(x,y,x+236,y+188,0xff929087);
        g.fill(x+1,y+1,x+235,y+187,0xfff0eee3);g.fill(x+3,y+3,x+233,y+185,0xffd6d3c7);
        g.fill(x+5,y+5,x+231,y+25,0xff555a4d);g.fill(x+5,y+24,x+231,y+25,0xff343b30);
        panel(g,x+12,y+31,104,40,0xffe7e4d7);panel(g,x+120,y+31,104,40,0xff304638);
        g.fill(x+90,y+86,x+146,y+108,0xff77746a);g.fill(x+91,y+87,x+145,y+107,0xffeeece0);
        g.fill(x+12,y+120,x+224,y+121,0xffaaa79b);
        g.renderItem(new ItemStack(Items.EXPERIENCE_BOTTLE),x+17,y+40);
    }
    @Override protected void renderLabels(GuiGraphics g,int mx,int my){
        long held=menu.playerXp(),stored=menu.balance();
        center(g,title.getString(),118,12,0xfff4f3e7);
        center(g,fit(tr("your_xp"),74),75,37,0xff655f52);
        center(g,fit(tr("level")+" "+XpMath.levelFor(held),74),75,48,0xff35442b);
        center(g,fit(fmt(held)+" XP",74),75,59,0xff655f52);
        center(g,fit(tr("balance"),96),172,37,0xffb9cbb4);
        center(g,fit(fmt(stored)+" XP",96),172,48,0xffc4ee96);
        center(g,fit(tr("level")+" "+XpMath.levelFor(Math.min(stored,XpMath.MAX_PLAYER_XP))+" "+tr("from_zero"),96),172,59,0xffb9cbb4);
        center(g,tr("levels"),118,76,0xff514f45);
        center(g,fmt(levels),118,93,0xff333e2b);
        long pd=XpMath.levelTransfer(held,levels,true),wd=XpMath.levelTransfer(held,levels,false);
        center(g,(pd>0?"-"+fmt(pd):"—")+" XP",64,111,0xff4b6340);
        center(g,(wd>0?"+"+fmt(wd):"—")+" XP",172,111,0xff4b6340);
    }
    @Override public void render(GuiGraphics g,int mx,int my,float partial){
        updateButtons();renderBackground(g);super.render(g,mx,my,partial);
        if(mx>=leftPos+120&&mx<leftPos+224&&my>=topPos+31&&my<topPos+71)g.renderTooltip(font,Component.literal(fmt(menu.balance())+" XP"),mx,my);
        if(mx>=leftPos+12&&mx<leftPos+116&&my>=topPos+31&&my<topPos+71)g.renderTooltip(font,Component.literal(fmt(menu.playerXp())+" XP"),mx,my);
    }
}
