package com.daldon.gadgets.client;

import com.daldon.gadgets.*;
import com.mojang.blaze3d.vertex.*;
import com.mojang.math.Axis;
import java.util.Random;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.blockentity.*;
import net.minecraft.resources.ResourceLocation;

public final class BoardRenderer implements BlockEntityRenderer<BoardEntity> {
    private static final ResourceLocation PAPER=new ResourceLocation(Gadgets.ID,"textures/block/paper_white.png");
    public BoardRenderer(BlockEntityRendererProvider.Context context) {}
    @Override public void render(BoardEntity board,float partial,PoseStack pose,MultiBufferSource buffers,int light,int overlay) {
        if(board.notes().isEmpty()) return;
        pose.pushPose(); pose.translate(.5,.5,.5);
        float angle=switch(board.getBlockState().getValue(NoticeBoardBlock.FACING)) { case EAST -> -90; case SOUTH -> 180; case WEST -> 90; default -> 0; };
        pose.mulPose(Axis.YP.rotationDegrees(angle)); pose.translate(-.5,-.5,-.5);
        VertexConsumer v=buffers.getBuffer(RenderType.entityCutoutNoCull(PAPER));
        for(Note n:board.notes()) {
            Random r=new Random(n.id().getMostSignificantBits()^n.id().getLeastSignificantBits());
            int slot=n.slot(); float x=.205f+(slot%3)*.295f+(r.nextFloat()-.5f)*.009f, y=.205f+(slot/3)*.295f+(r.nextFloat()-.5f)*.009f;
            float w=.205f+r.nextFloat()*.025f,h=.215f+r.nextFloat()*.025f;
            int color=Note.COLORS[n.color()]; pose.pushPose(); pose.translate(x,y,.919f); pose.mulPose(Axis.ZP.rotationDegrees((r.nextFloat()-.5f)*16));
            quad(v,pose,-w/2+.009f,-h/2-.009f,w/2+.009f,h/2-.009f,.001f,0x68472d,light,overlay);
            quad(v,pose,-w/2,-h/2,w/2,h/2,-.001f,color,light,overlay);
            quad(v,pose,-w/2,-h/2,w/2,-h/2+.012f,-.002f,tone(color,.84f),light,overlay);
            quad(v,pose,-w/2,h/2-.012f,w/2,h/2,-.002f,tone(color,1.09f),light,overlay);
            int lines=2+Math.min(3,n.body().length()/28);
            for(int i=0;i<lines;i++) {
                float yy=h/2-.060f-i*.028f; float len=w*(.38f+r.nextFloat()*.37f);
                quad(v,pose,-w*.36f,yy,-w*.36f+len,yy+.007f,-.003f,tone(color,.52f),light,overlay);
            }
            quad(v,pose,-.013f,h/2-.028f,.013f,h/2-.003f,-.008f,0x8c4c36,light,overlay);
            quad(v,pose,-.010f,h/2-.014f,.004f,h/2-.004f,-.009f,0xd8946c,light,overlay);
            pose.popPose();
        }
        pose.popPose();
    }
    private static int tone(int c,float f) { return (Math.min(255,(int)(((c>>16)&255)*f))<<16)|(Math.min(255,(int)(((c>>8)&255)*f))<<8)|Math.min(255,(int)((c&255)*f)); }
    private static void quad(VertexConsumer v,PoseStack p,float x1,float y1,float x2,float y2,float z,int color,int light,int overlay) {
        vertex(v,p,x1,y1,z,color,0,1,light,overlay); vertex(v,p,x1,y2,z,color,0,0,light,overlay); vertex(v,p,x2,y2,z,color,1,0,light,overlay); vertex(v,p,x2,y1,z,color,1,1,light,overlay);
    }
    private static void vertex(VertexConsumer v,PoseStack p,float x,float y,float z,int c,float u,float t,int light,int overlay) {
        v.vertex(p.last().pose(),x,y,z).color((c>>16)&255,(c>>8)&255,c&255,255).uv(u,t).overlayCoords(overlay).uv2(light).normal(p.last().normal(),0,0,-1).endVertex();
    }
}
