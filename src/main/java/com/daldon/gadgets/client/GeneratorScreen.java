package com.daldon.gadgets.client;

import com.daldon.gadgets.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public final class GeneratorScreen extends AbstractContainerScreen<GeneratorMenu> {
    public GeneratorScreen(GeneratorMenu menu,Inventory inv,Component title){
        super(menu,inv,title);imageWidth=176;imageHeight=187;
    }
    private void text(GuiGraphics g,String s,int x,int y,int c){g.drawString(font,s,x,y,c,false);}
    private void center(GuiGraphics g,String s,int x,int y,int c){text(g,s,x-font.width(s)/2,y,c);}
    private String tr(String k){return Component.translatable("gui.daldonsgadgets.generator."+k).getString();}
    private void slot(GuiGraphics g,int x,int y){
        g.fill(x-1,y-1,x+17,y+17,0xff77746a);
        g.fill(x,y,x+16,y+16,0xffaaa79b);
        g.fill(x,y,x+16,y+1,0xff77746a);g.fill(x,y,x+1,y+16,0xff77746a);
        g.fill(x,y+15,x+16,y+16,0xffeeeae0);g.fill(x+15,y,x+16,y+16,0xffeeeae0);
    }
    @Override protected void renderBg(GuiGraphics g,float partial,int mouseX,int mouseY){
        int x=leftPos,y=topPos;
        g.fill(x-1,y-1,x+177,y+188,0xff3d3b35);g.fill(x,y,x+176,y+187,0xff929087);g.fill(x+1,y+1,x+175,y+186,0xfff0eee3);
        g.fill(x+3,y+3,x+173,y+184,0xffd6d3c7);
        g.fill(x+4,y+4,x+172,y+23,0xff555a4d);
        g.fill(x+8,y+27,x+168,y+88,0xff8e8b80);g.fill(x+9,y+28,x+167,y+87,0xffc5c2b6);
        slot(g,x+44,y+43);slot(g,x+116,y+43);
        int progress=Math.max(0,Math.min(30,30*menu.progress()/menu.duration()));
        g.fill(x+73,y+48,x+103,y+54,0xff77746a);
        if(progress>0)g.fill(x+73,y+48,x+73+progress,y+54,menu.obsidian()?0xff9473b2:0xff7c9d66);
        g.fill(x+103,y+45,x+105,y+57,0xff77746a);
        g.fill(x+105,y+48,x+108,y+54,0xff77746a);
        g.fill(x+108,y+50,x+110,y+52,0xff77746a);
        for(int r=0;r<3;r++)for(int c=0;c<9;c++)slot(g,x+8+c*18,y+105+r*18);
        for(int c=0;c<9;c++)slot(g,x+8+c*18,y+163);
        int bar=Math.min(148,Math.max(0,148*menu.stored()/GeneratorEntity.CAPACITY));
        g.fill(x+14,y+78,x+162,y+83,0xff77746a);
        if(bar>0)g.fill(x+14,y+78,x+14+bar,y+83,0xff7d9860);
    }
    @Override protected void renderLabels(GuiGraphics g,int mx,int my){
        center(g,font.plainSubstrByWidth(title.getString(),160),88,10,0xfff4f3e7);
        center(g,tr("tool"),52,32,0xff46483f);center(g,tr("output"),124,32,0xff46483f);
        center(g,String.format(java.util.Locale.ROOT,"%,d / %,d",menu.stored(),GeneratorEntity.CAPACITY),88,66,0xff46483f);
        text(g,playerInventoryTitle.getString(),8,94,0xff46483f);
    }
    @Override public void render(GuiGraphics g,int mx,int my,float partial){
        renderBackground(g);super.render(g,mx,my,partial);renderTooltip(g,mx,my);
    }
}
