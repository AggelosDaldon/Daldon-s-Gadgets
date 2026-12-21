package com.daldon.gadgets.client;

import com.daldon.gadgets.WoodConverterMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public final class WoodConverterScreen extends AbstractContainerScreen<WoodConverterMenu>{
    public WoodConverterScreen(WoodConverterMenu menu,Inventory inv,Component title){
        super(menu,inv,title);imageWidth=176;imageHeight=215;inventoryLabelY=121;
    }
    private void slot(GuiGraphics g,int x,int y,boolean selected){
        g.fill(x-1,y-1,x+17,y+17,selected?0xff73552b:0xff373737);
        g.fill(x,y,x+16,y+16,selected?0xffba9560:0xff8b8b8b);
        g.fill(x,y+15,x+16,y+16,0xffffffff);g.fill(x+15,y,x+16,y+16,0xffffffff);
    }
    private void button(GuiGraphics g,int x,int y,boolean active,String text){
        g.fill(x,y,x+18,y+13,0xff555555);g.fill(x+1,y+1,x+17,y+12,active?0xffb5b5b5:0xff777777);
        g.fill(x+1,y+1,x+17,y+2,0xffeeeeee);
        g.drawCenteredString(font,text,x+9,y+3,active?0xffffffff:0xffbcbcbc);
    }
    @Override protected void renderBg(GuiGraphics g,float partial,int mouseX,int mouseY){
        int x=leftPos,y=topPos;
        g.fill(x,y,x+176,y+215,0xff000000);
        g.fill(x+1,y+1,x+175,y+214,0xff555555);
        g.fill(x+2,y+2,x+174,y+213,0xffc6c6c6);
        g.fill(x+2,y+2,x+174,y+4,0xffeeeeee);g.fill(x+2,y+2,x+4,y+213,0xffeeeeee);
        g.fill(x+172,y+4,x+174,y+213,0xff777777);g.fill(x+4,y+211,x+174,y+213,0xff777777);
        slot(g,x+20,y+42,false);slot(g,x+20,y+88,false);
        for(int i=0;i<WoodConverterMenu.PAGE_SIZE;i++)slot(g,x+62+(i%6)*18,y+25+(i/6)*18,menu.selected()==i);
        // Right arrow from input and down arrow into the output, in vanilla style.
        g.fill(x+41,y+48,x+51,y+52,0xff757575);g.fill(x+50,y+45,x+53,y+55,0xff757575);g.fill(x+53,y+47,x+55,y+53,0xff757575);
        g.fill(x+26,y+63,x+30,y+74,0xff757575);g.fill(x+23,y+73,x+33,y+76,0xff757575);g.fill(x+25,y+76,x+31,y+78,0xff757575);
        for(int r=0;r<3;r++)for(int c=0;c<9;c++)slot(g,x+8+c*18,y+133+r*18,false);
        for(int c=0;c<9;c++)slot(g,x+8+c*18,y+191,false);
        button(g,x+62,y+99,menu.page()>0,"<");
        button(g,x+152,y+99,menu.page()+1<menu.pages(),">");
        g.drawCenteredString(font,(menu.page()+1)+" / "+menu.pages(),x+116,y+102,0xff404040);
    }
    @Override protected void renderLabels(GuiGraphics g,int mouseX,int mouseY){
        g.drawString(font,title,8,7,0xff404040,false);
        g.drawString(font,Component.translatable("gui.daldonsgadgets.wood_converter.input"),8,30,0xff404040,false);
        g.drawString(font,Component.translatable("gui.daldonsgadgets.wood_converter.output"),8,78,0xff404040,false);
        g.drawString(font,playerInventoryTitle,8,121,0xff404040,false);
        if(menu.getSlot(0).hasItem()&&!menu.getSlot(2).hasItem()){
            String key=menu.getSlot(0).getItem().hasTag()?"tagged":"no_variants";
            g.drawWordWrap(font,Component.translatable("gui.daldonsgadgets.wood_converter."+key),64,46,99,0xff404040);
        }
    }
    private boolean inside(double x,double y,int sx,int sy,int width,int height){
        return x>=leftPos+sx&&x<leftPos+sx+width&&y>=topPos+sy&&y<topPos+sy+height;
    }
    private void send(int id){if(minecraft!=null&&minecraft.gameMode!=null)minecraft.gameMode.handleInventoryButtonClick(menu.containerId,id);}
    @Override public boolean mouseClicked(double x,double y,int button){
        if(button==0){
            if(inside(x,y,62,99,18,13)){if(menu.page()>0)send(WoodConverterMenu.PREV);return true;}
            if(inside(x,y,152,99,18,13)){if(menu.page()+1<menu.pages())send(WoodConverterMenu.NEXT);return true;}
            for(int i=0;i<WoodConverterMenu.PAGE_SIZE;i++)if(inside(x,y,61+i%6*18,24+i/6*18,18,18)){
                if(menu.getSlot(2+i).hasItem())send(i);return true;
            }
        }
        return super.mouseClicked(x,y,button);
    }
    @Override public boolean mouseScrolled(double x,double y,double delta){
        if(inside(x,y,61,24,108,72)&&delta!=0){if(delta>0&&menu.page()>0)send(WoodConverterMenu.PREV);else if(delta<0&&menu.page()+1<menu.pages())send(WoodConverterMenu.NEXT);return true;}
        return super.mouseScrolled(x,y,delta);
    }
    @Override public void render(GuiGraphics g,int mouseX,int mouseY,float partial){
        renderBackground(g);super.render(g,mouseX,mouseY,partial);renderTooltip(g,mouseX,mouseY);
    }
}
