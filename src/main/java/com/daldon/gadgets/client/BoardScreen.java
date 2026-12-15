package com.daldon.gadgets.client;

import com.daldon.gadgets.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

public final class BoardScreen extends Screen {
    private static final int W=256,H=218,ROWS=4;
    private static final UUID EMPTY=new UUID(0,0);
    private static final DateTimeFormatter DATE=DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm");
    private BoardNetwork.Snapshot data;
    private BoardNetwork.Entry selected;
    private int page,viewPage,color,ticks,x,y,mode; // 0 list, 1 view, 2 edit, 3 delete confirm
    private boolean waiting;
    private EditBox titleBox;
    private MultiLineEditBox bodyBox;
    private String draftTitle="",draftBody="";
    public BoardScreen(BoardNetwork.Snapshot s) { super(Component.translatable("block.daldonsgadgets.notice_board")); data=s; }
    private Component tr(String s) { return Component.translatable("gui.daldonsgadgets."+s); }
    private int maxPage() { return Math.max(0,(data.entries().size()-1)/ROWS); }
    private String date(Note n) { return DATE.format(Instant.ofEpochMilli(n.created()).atZone(ZoneId.systemDefault())); }
    private void button(int xx,int yy,int w,int h,Component label,Runnable run) {
        addRenderableWidget(new WoodButton(x+xx,y+yy,w,h,label,run));
    }
    private final class WoodButton extends AbstractButton {
        private final Runnable action;
        WoodButton(int x,int y,int w,int h,Component label,Runnable action) { super(x,y,w,h,label); this.action=action; }
        @Override public void onPress() { action.run(); }
        @Override protected void renderWidget(GuiGraphics g,int mx,int my,float delta) {
            int a=getX(),b=getY(),w=getWidth(),h=getHeight();
            g.fill(a,b,a+w,b+h,0xff483321);
            g.fill(a+1,b+1,a+w-1,b+h-1,isHoveredOrFocused()?0xffdcb98a:0xffbc9569);
            g.fill(a+2,b+2,a+w-2,b+3,0xffe9cfaa); g.fill(a+2,b+h-3,a+w-2,b+h-2,0xff896541);
            String label=font.plainSubstrByWidth(getMessage().getString(),w-6);
            g.drawString(font,label,a+(w-font.width(label))/2,b+(h-8)/2,0xff352619,false);
        }
        @Override protected void updateWidgetNarration(net.minecraft.client.gui.narration.NarrationElementOutput out) { defaultButtonNarrationText(out); }
    }
    @Override protected void init() { rebuild(); }
    private void rebuild() {
        clearWidgets(); x=(width-W)/2; y=(height-H)/2; page=Math.min(page,maxPage());
        if(waiting) { button(186,187,54,20,tr("close"),this::onClose); return; }
        if(mode==0) {
            button(14,32,104,20,tr("new"),()->{ selected=null; draftTitle="";draftBody="";color=0;mode=2;rebuild(); });
            button(188,32,52,20,tr("close"),this::onClose);
            for(int i=0;i<ROWS;i++) {
                int index=page*ROWS+i; if(index>=data.entries().size()) break;
                BoardNetwork.Entry e=data.entries().get(index);
                button(210,58+i*30,30,27,Component.literal(">"),()->{selected=e;mode=1;viewPage=0;rebuild();});
            }
            button(14,187,52,20,Component.literal("<"),()->{page=Math.max(0,page-1);rebuild();});
            button(190,187,52,20,Component.literal(">"),()->{page=Math.min(maxPage(),page+1);rebuild();});
        } else if(mode==1) {
            button(14,187,70,20,tr("back"),()->{mode=0;rebuild();});
            button(92,187,70,20,tr("edit"),()->{Note n=selected.note();draftTitle=n.title();draftBody=n.body();color=n.color();mode=2;rebuild();});
            button(170,187,70,20,tr("delete"),()->{mode=3;rebuild();});
            button(14,158,30,20,Component.literal("<"),()->{viewPage=Math.max(0,viewPage-1);});
            button(210,158,30,20,Component.literal(">"),()->{viewPage=Math.min(viewMax(),viewPage+1);});
        } else if(mode==2) {
            titleBox=new EditBox(font,x+14,y+45,228,20,tr("title")); titleBox.setMaxLength(Note.MAX_TITLE);titleBox.setValue(draftTitle);addRenderableWidget(titleBox);
            titleBox.setResponder(v->draftTitle=v);
            bodyBox=new MultiLineEditBox(font,x+14,y+80,228,68,Component.empty(),tr("body"));bodyBox.setCharacterLimit(Note.MAX_BODY);bodyBox.setValue(draftBody);addRenderableWidget(bodyBox);
            bodyBox.setValueListener(v->draftBody=v);
            button(14,187,98,20,tr("cancel"),()->{mode=selected==null?0:1;rebuild();});
            button(144,187,98,20,tr("confirm"),()->{if(!draftTitle.isBlank()) send(selected==null?1:2,draftTitle,draftBody,color);});
        } else {
            button(14,187,98,20,tr("cancel"),()->{mode=1;rebuild();});
            button(144,187,98,20,tr("delete"),()->send(3,"","",0));
        }
    }
    private void send(int kind,String title,String body,int col) {
        BoardNetwork.CHANNEL.sendToServer(new BoardNetwork.Action(data.anchor(),selected==null?data.anchor():selected.panel(),selected==null?EMPTY:selected.note().id(),kind,title,body,col));
        waiting=true;ticks=0;rebuild();
    }
    public void receive(BoardNetwork.Snapshot s) {
        if(!s.anchor().equals(data.anchor())) return;
        if(s.panels()==0) {onClose();return;}
        if(waiting) { data=s; waiting=false; selected=null;mode=0;rebuild(); }
        else if(mode==0&&!s.equals(data)) {data=s;rebuild();}
    }
    @Override public void tick() {
        super.tick();
        if(minecraft!=null&&minecraft.player!=null&&minecraft.player.distanceToSqr(net.minecraft.world.phys.Vec3.atCenterOf(data.anchor()))>64) {onClose();return;}
        if(waiting&&++ticks>100) {waiting=false;mode=0;rebuild();}
        // No periodic requests while editing or awaiting a mutation.
    }
    private java.util.List<FormattedCharSequence> lines() { return font.split(Component.literal(selected.note().body()),206); }
    private int viewMax() {return Math.max(0,(lines().size()-1)/9);}
    @Override public boolean mouseClicked(double mx,double my,int button) {
        if(mode==0&&!waiting&&button==0&&mx>=x+14&&mx<x+210&&my>=y+58&&my<y+178) {
            int i=(int)(my-y-58)/30+page*ROWS;
            if(i<data.entries().size()) {selected=data.entries().get(i);mode=1;viewPage=0;rebuild();return true;}
        }
        if(mode==2&&!waiting&&button==0&&my>=y+161&&my<y+178) {
            int i=(int)(mx-x-15)/23;
            if(mx>=x+15&&i>=0&&i<Note.COLORS.length&&mx<x+15+i*23+19) {color=i;return true;}
        }
        return super.mouseClicked(mx,my,button);
    }
    @Override public boolean mouseScrolled(double mx,double my,double delta) {
        if(mode==0) {page=Math.max(0,Math.min(maxPage(),page+(delta<0?1:-1)));rebuild();return true;}
        if(mode==1) {viewPage=Math.max(0,Math.min(viewMax(),viewPage+(delta<0?1:-1)));return true;}
        return super.mouseScrolled(mx,my,delta);
    }
    private void center(GuiGraphics g,Component text,int xx,int yy,int c) { center(g,text.getString(),xx,yy,c); }
    private void center(GuiGraphics g,String text,int xx,int yy,int c) { g.drawString(font,text,xx-font.width(text)/2,yy,c,false); }
    @Override public boolean isPauseScreen() {return false;}
    @Override public void render(GuiGraphics g,int mx,int my,float partial) {
        renderBackground(g);
        g.fill(x-2,y-2,x+W+2,y+H+2,0xff39291e);g.fill(x,y,x+W,y+H,0xff9b7049);
        g.fill(x+4,y+4,x+W-4,y+H-4,0xffd2ab78);g.fill(x+8,y+8,x+W-8,y+H-8,0xffead5b1);
        g.fill(x+8,y+8,x+W-8,y+27,0xff705038);
        center(g,title,x+W/2,y+13,0xffffedcb);
        if(waiting) center(g,tr("saving"),x+128,y+100,0xff543b25);
        else if(mode==0) {
            if(data.entries().isEmpty()) center(g,tr("empty"),x+128,y+105,0xff70543a);
            for(int i=0;i<ROWS;i++) {
                int index=page*ROWS+i;if(index>=data.entries().size()) break;
                Note n=data.entries().get(index).note();int yy=y+58+i*30;
                g.fill(x+14,yy,x+242,yy+27,0xffac885c);g.fill(x+15,yy+1,x+241,yy+26,0xfff3e5c9);
                g.fill(x+19,yy+5,x+33,yy+21,0xff000000|Note.COLORS[n.color()]);
                g.fill(x+21,yy+8,x+30,yy+9,0xff8a7358);g.fill(x+21,yy+11,x+28,yy+12,0xff8a7358);
                g.drawString(font,font.plainSubstrByWidth(n.title(),168),x+39,yy+4,0xff4b3321,false);
                g.drawString(font,date(n),x+39,yy+15,0xff806c55,false);
            }
            center(g,(page+1)+" / "+(maxPage()+1)+"  •  "+data.entries().size()+"/"+(data.panels()*Note.SLOTS),x+128,y+193,0xff4b3321);
        } else if(mode==1&&selected!=null) {
            Note n=selected.note();g.fill(x+14,y+33,x+242,y+153,0xff000000|Note.COLORS[n.color()]);
            g.drawString(font,font.plainSubstrByWidth(n.title(),210),x+21,y+39,0xff463321,false);
            g.drawString(font,date(n),x+21,y+51,0xff79634c,false);
            java.util.List<FormattedCharSequence> ls=lines();
            for(int i=0;i<9&&viewPage*9+i<ls.size();i++) g.drawString(font,ls.get(viewPage*9+i),x+21,y+65+i*9,0xff463321,false);
            center(g,(viewPage+1)+" / "+(viewMax()+1),x+128,y+164,0xff543b25);
        } else if(mode==2) {
            g.drawString(font,tr("title"),x+14,y+34,0xff543b25,false);g.drawString(font,tr("body"),x+14,y+69,0xff543b25,false);g.drawString(font,tr("color"),x+14,y+150,0xff543b25,false);
            for(int i=0;i<Note.COLORS.length;i++) {int xx=x+15+i*23;g.fill(xx,y+161,xx+19,y+178,i==color?0xff39291e:0xffa1805e);g.fill(xx+2,y+163,xx+17,y+176,0xff000000|Note.COLORS[i]);}
        } else if(mode==3) center(g,tr("delete_question"),x+128,y+98,0xff543b25);
        super.render(g,mx,my,partial);
    }
}
