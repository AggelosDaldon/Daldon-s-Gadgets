package com.daldon.gadgets.client;
import com.daldon.gadgets.ExchangeMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
public final class ExchangeScreen extends AbstractContainerScreen<ExchangeMenu>{
    int lastEditor=-1,lastSelected=-2,lastPage=-1,lastCount=-1;
    boolean confirmDelete;
    public ExchangeScreen(ExchangeMenu m,Inventory i,Component t){super(m,i,t);imageWidth=288;imageHeight=276;}
    private String tr(String s){return Component.translatable("gui.daldonsgadgets.exchange."+s).getString();}
    private void send(int id){if(minecraft!=null&&minecraft.gameMode!=null)minecraft.gameMode.handleInventoryButtonClick(menu.containerId,id);}
    private Button button(String text,int x,int y,int w,Runnable run){return addRenderableWidget(Button.builder(Component.literal(text),b->run.run()).bounds(leftPos+x,topPos+y,w,18).build());}
    private Button button(String text,int x,int y,int w,int id){return button(text,x,y,w,()->send(id));}
    @Override protected void init(){super.init();widgets();}
    private void widgets(){
        clearWidgets();lastEditor=menu.value(1);lastSelected=menu.value(0);lastPage=menu.value(3);lastCount=menu.value(4);
        if(menu.configure&&lastEditor==1){
            button("-10",117,49,31,12);button("-",150,49,20,8);button("+",205,49,20,9);button("+10",227,49,31,13);
            button(tr("ok"),117,141,75,6);button(tr("cancel"),196,141,80,7);
            return;
        }
        for(int i=0;i<5;i++){final int k=i;Button b=button(">",91,25+i*28,20,()->{confirmDelete=false;send(20+k);});b.active=lastPage*5+i<lastCount;}
        button("<",8,165,24,10).active=lastPage>0;button(">",85,165,24,11).active=(lastPage+1)*5<lastCount;
        if(menu.configure){
            button(tr("add"),116,25,162,2).active=lastCount<256;
            button(tr("edit"),116,49,79,3).active=lastSelected>=0;
            button(tr("duplicate"),199,49,79,5).active=lastSelected>=0&&lastCount<256;
            button(confirmDelete?tr("confirm_delete"):tr("delete"),116,73,162,()->{if(confirmDelete){confirmDelete=false;send(4);}else{confirmDelete=true;widgets();}}).active=lastSelected>=0;
        }else button(tr("deposit"),116,139,162,()->send(Screen.hasShiftDown()?1:0)).active=lastSelected>=0;
    }
    @Override protected void containerTick(){super.containerTick();if(lastEditor!=menu.value(1)||lastSelected!=menu.value(0)||lastPage!=menu.value(3)||lastCount!=menu.value(4)){confirmDelete=false;widgets();}}
    @Override public boolean mouseScrolled(double x,double y,double delta){
        if(menu.value(1)==0&&x>=leftPos&&x<leftPos+114&&y>=topPos+22&&y<topPos+184){send(delta>0?10:11);return true;}return super.mouseScrolled(x,y,delta);
    }
    @Override protected void renderBg(GuiGraphics g,float p,int mx,int my){
        int x=leftPos,y=topPos;g.fill(x-1,y-1,x+289,y+277,0xff463020);g.fill(x,y,x+288,y+276,0xff8a6240);g.fill(x+3,y+3,x+285,y+273,0xffd5c6a5);g.fill(x+5,y+5,x+283,y+20,0xff534332);
        if(menu.value(1)==0){for(int i=0;i<5;i++)g.fill(x+6,y+23+i*28,x+112,y+48+i*28,menu.value(0)==menu.value(3)*5+i?0xffa4af83:0xffc1b292);}
        for(int i=0;i<menu.slots.size();i++){var s=menu.getSlot(i);if(!s.isActive())continue;int a=x+s.x,b=y+s.y;g.fill(a-1,b-1,a+17,b+17,0xff78654c);g.fill(a,b,a+16,b+16,i>=27&&i<65?0xff918b6d:0xffb5aa92);}
    }
    @Override protected void renderLabels(GuiGraphics g,int mx,int my){
        g.drawCenteredString(font,title,144,8,0xfff2e7cb);
        if(menu.configure&&menu.value(1)==1){
            g.drawString(font,tr("reward"),116,25,0xff574831,false);
            g.drawCenteredString(font,Integer.toString(menu.value(2)),188,54,0xff574831);
            g.drawString(font,tr("filters"),116,69,0xff574831,false);
            g.drawString(font,tr("template_help"),8,163,0xff574831,false);
        }else{
            for(int i=0;i<5;i++)if(menu.value(3)*5+i<menu.value(4))g.drawString(font,"→",43,31+i*28,0xff574831,false);
            g.drawCenteredString(font,(menu.value(3)+1)+"/"+Math.max(1,(menu.value(4)+4)/5),59,170,0xff574831);
            if(!menu.configure){g.drawString(font,tr("required")+": "+menu.value(2),116,72,0xff574831,false);g.drawString(font,tr("bulk_hint"),116,162,0xff574831,false);}
            else g.drawString(font,tr("admin_only"),116,102,0xff574831,false);
        }
        g.drawString(font,playerInventoryTitle,62,176,0xff574831,false);
        g.drawCenteredString(font,tr("admin_only"),144,265,0xff69583f);
    }
    @Override public void render(GuiGraphics g,int mx,int my,float p){renderBackground(g);super.render(g,mx,my,p);renderTooltip(g,mx,my);}
}
