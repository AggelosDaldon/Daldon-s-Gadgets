package com.daldon.gadgets.client;
import com.daldon.gadgets.ExchangeMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
public final class ExchangeScreen extends AbstractContainerScreen<ExchangeMenu>{
    public ExchangeScreen(ExchangeMenu m,Inventory i,Component t){super(m,i,t);imageWidth=256;imageHeight=272;}
    private String tr(String s){return Component.translatable("gui.daldonsgadgets.exchange."+s).getString();}
    private void button(String text,int x,int y,int w,int id){addRenderableWidget(Button.builder(Component.literal(text),b->{if(minecraft!=null&&minecraft.gameMode!=null)minecraft.gameMode.handleInventoryButtonClick(menu.containerId,id);}).bounds(leftPos+x,topPos+y,w,18).build());}
    @Override protected void init(){super.init();
        if(!menu.configure)button(tr("deposit"),176,151,72,0);
        else{button("-",175,66,21,3);button("+",225,66,21,4);if(minecraft.player!=null&&minecraft.player.hasPermissions(2))button(tr("mode"),8,124,104,6);}
    }
    @Override protected void renderBg(GuiGraphics g,float p,int mx,int my){
        int x=leftPos,y=topPos;g.fill(x-1,y-1,x+257,y+273,0xff463020);g.fill(x,y,x+256,y+272,0xff8a6240);g.fill(x+3,y+3,x+253,y+269,0xffd5c6a5);g.fill(x+5,y+5,x+251,y+20,0xff534332);
        for(int i=0;i<menu.slots.size();i++){var s=menu.getSlot(i);if(!s.isActive())continue;int a=x+s.x,b=y+s.y;g.fill(a-1,b-1,a+17,b+17,0xff78654c);g.fill(a,b,a+16,b+16,i>=29&&i<57?0xff918b6d:0xffb5aa92);}
    }
    @Override protected void renderLabels(GuiGraphics g,int mx,int my){
        g.drawCenteredString(font,title,128,8,0xfff2e7cb);
        g.drawString(font,tr("filters"),8,25,0xff574831,false);
        g.drawString(font,tr("per_item"),175,25,0xff574831,false);
        g.drawString(font,"x"+menu.value(1),199,49,0xff574831,false);
        if(menu.configure){
            g.drawString(font,tr("template_help"),8,94,0xff574831,false);
            g.drawString(font,menu.value(2)==1?"ADMIN":"STOCK",8,111,0xff574831,false);
            g.drawString(font,tr("stock"),181,119,0xff574831,false);
        }else{
            g.drawString(font,tr("deposit_items"),8,101,0xff574831,false);
            g.drawString(font,tr("deposited")+": "+menu.value(4),8,169,0xff574831,false);
        }
        g.drawString(font,tr("output"),222,119,0xff574831,false);
        g.drawString(font,playerInventoryTitle,44,180,0xff574831,false);
    }
    @Override public void render(GuiGraphics g,int mx,int my,float p){renderBackground(g);super.render(g,mx,my,p);renderTooltip(g,mx,my);}
}
