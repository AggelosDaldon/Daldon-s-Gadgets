package com.daldon.gadgets.client;
import com.daldon.gadgets.UtilityMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public final class UtilityScreen extends AbstractContainerScreen<UtilityMenu>{
    private Button discard;
    private boolean armed;
    public UtilityScreen(UtilityMenu m,Inventory i,Component t){super(m,i,t);imageWidth=176;imageHeight=205;}
    private Component tr(String s){return Component.translatable("gui.daldonsgadgets.utility."+s);}
    @Override protected void init(){
        super.init();armed=false;
        if(menu.trash())discard=addRenderableWidget(Button.builder(tr("discard"),b->{
            if(!armed){armed=true;b.setMessage(tr("confirm"));return;}
            if(minecraft!=null&&minecraft.gameMode!=null)minecraft.gameMode.handleInventoryButtonClick(menu.containerId,0);
            armed=false;b.setMessage(tr("discard"));
        }).bounds(leftPos+39,topPos+87,98,20).build());
    }
    @Override protected void containerTick(){super.containerTick();if(discard!=null){boolean any=false;for(int i=0;i<27;i++)any|=menu.getSlot(i).hasItem();discard.active=any;if(!any){armed=false;discard.setMessage(tr("discard"));}}}
    private void slot(GuiGraphics g,int x,int y){g.fill(x-1,y-1,x+17,y+17,0xff78654c);g.fill(x,y,x+16,y+16,0xffb5aa92);g.fill(x+15,y,x+16,y+16,0xffe6d9bb);g.fill(x,y+15,x+16,y+16,0xffe6d9bb);}
    @Override protected void renderBg(GuiGraphics g,float p,int mx,int my){
        int x=leftPos,y=topPos;
        g.fill(x-1,y-1,x+177,y+206,0xff4a3525);g.fill(x,y,x+176,y+205,0xff896747);g.fill(x+3,y+3,x+173,y+202,0xffd5c6a5);g.fill(x+5,y+5,x+171,y+22,0xff66523b);
        for(int i=0;i<(menu.trash()?27:10);i++){var s=menu.getSlot(i);slot(g,x+s.x,y+s.y);}
        for(int r=0;r<3;r++)for(int c=0;c<9;c++)slot(g,x+8+c*18,y+123+r*18);
        for(int c=0;c<9;c++)slot(g,x+8+c*18,y+181);
        if(!menu.trash()){
            g.fill(x+84,y+50,x+120,y+62,0xff78654c);g.fill(x+86,y+52,x+118,y+60,0xff474c38);
            g.fill(x+86,y+52,x+86+32*menu.compost()/7,y+60,0xff9cb56a);
            g.drawString(font,"→",x+98,y+39,0xff64543e,false);
        }
    }
    @Override protected void renderLabels(GuiGraphics g,int mx,int my){
        g.drawCenteredString(font,title,88,9,0xfff2e7cb);
        if(!menu.trash()){g.drawString(font,tr("input"),17,23,0xff574831,false);g.drawString(font,tr("output"),128,36,0xff574831,false);g.drawCenteredString(font,tr("layers").getString()+" "+menu.compost()+"/7",105,72,0xff574831);}
        g.drawString(font,playerInventoryTitle,8,113,0xff574831,false);
    }
    @Override public void render(GuiGraphics g,int mx,int my,float p){renderBackground(g);super.render(g,mx,my,p);renderTooltip(g,mx,my);}
}
