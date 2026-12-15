package com.daldon.gadgets.client;

import com.daldon.gadgets.*;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.*;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.*;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid=Gadgets.ID,value=Dist.CLIENT)
public final class TapeMeasureOverlay {
    private static final int YELLOW=0xffdb42,WHITE=0xffffff;
    private record Selection(BlockPos a,BlockPos b,boolean preview){}
    private static ItemStack held(Minecraft mc){
        if(mc.player==null)return ItemStack.EMPTY;
        ItemStack s=mc.player.getMainHandItem();if(s.is(Gadgets.TAPE_MEASURE.get()))return s;
        s=mc.player.getOffhandItem();return s.is(Gadgets.TAPE_MEASURE.get())?s:ItemStack.EMPTY;
    }
    private static Selection selection(Minecraft mc){
        ItemStack s=held(mc);if(s.isEmpty()||mc.level==null)return null;
        BlockPos a=TapeMeasureItem.point(s,mc.level,"A");if(a==null)return null;
        BlockPos b=TapeMeasureItem.point(s,mc.level,"B");boolean preview=b==null;
        if(b==null&&mc.hitResult instanceof BlockHitResult hit&&hit.getType()==HitResult.Type.BLOCK)b=hit.getBlockPos();
        if(b==null||!TapeMeasureItem.valid(a,b))b=a;
        return new Selection(a,b,preview);
    }
    private static void line(VertexConsumer v,PoseStack p,Vec3 a,Vec3 b,int c){
        Vec3 n=b.subtract(a).normalize();if(n.lengthSqr()<.001)return;
        for(Vec3 q:new Vec3[]{a,b})v.vertex(p.last().pose(),(float)q.x,(float)q.y,(float)q.z)
                .color((c>>16)&255,(c>>8)&255,c&255,255).normal(p.last().normal(),(float)n.x,(float)n.y,(float)n.z).endVertex();
    }
    private static void striped(VertexConsumer v,PoseStack p,Vec3 a,Vec3 b,int count){
        for(int i=0;i<count;i++)line(v,p,a.lerp(b,(double)i/count),a.lerp(b,(double)(i+1)/count),i%2==0?YELLOW:WHITE);
    }
    private static void label(Minecraft mc,RenderLevelStageEvent e,PoseStack p,MultiBufferSource buffer,Vec3 world,String text){
        Vec3 cam=e.getCamera().getPosition();double dist=world.distanceTo(cam);
        if(dist>160)return;
        float scale=(float)Math.max(.022,Math.min(.10,dist*.0023));
        p.pushPose();p.translate(world.x,world.y,world.z);p.mulPose(e.getCamera().rotation());p.scale(-scale,-scale,scale);
        mc.font.drawInBatch(text,-mc.font.width(text)/2f,0,0xffffef99,false,p.last().pose(),buffer,Font.DisplayMode.SEE_THROUGH,0x99000000,LightTexture.FULL_BRIGHT);
        p.popPose();
    }
    @SubscribeEvent public static void render(RenderLevelStageEvent e){
        if(e.getStage()!=RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS)return;
        Minecraft mc=Minecraft.getInstance();Selection s=selection(mc);if(s==null)return;
        BlockPos a=s.a(),b=s.b();
        int nx=TapeMeasureItem.size(a.getX(),b.getX()),ny=TapeMeasureItem.size(a.getY(),b.getY()),nz=TapeMeasureItem.size(a.getZ(),b.getZ());
        double x0=Math.min(a.getX(),b.getX())-.012,x1=Math.max(a.getX(),b.getX())+1.012;
        double y0=Math.min(a.getY(),b.getY())-.012,y1=Math.max(a.getY(),b.getY())+1.018;
        double z0=Math.min(a.getZ(),b.getZ())-.012,z1=Math.max(a.getZ(),b.getZ())+1.012;
        PoseStack p=e.getPoseStack();Vec3 cam=e.getCamera().getPosition();
        MultiBufferSource.BufferSource buffer=mc.renderBuffers().bufferSource();VertexConsumer v=buffer.getBuffer(RenderType.lines());
        p.pushPose();p.translate(-cam.x,-cam.y,-cam.z);
        double[] ys=ny==1?new double[]{y1}:new double[]{y0,y1};
        for(double y:ys){
            striped(v,p,new Vec3(x0,y,z0),new Vec3(x1,y,z0),nx);
            striped(v,p,new Vec3(x0,y,z1),new Vec3(x1,y,z1),nx);
            striped(v,p,new Vec3(x0,y,z0),new Vec3(x0,y,z1),nz);
            striped(v,p,new Vec3(x1,y,z0),new Vec3(x1,y,z1),nz);
        }
        if(ny>1)for(double x:new double[]{x0,x1})for(double z:new double[]{z0,z1})striped(v,p,new Vec3(x,y0,z),new Vec3(x,y1,z),ny);
        buffer.endBatch(RenderType.lines());
        double cx=(x0+x1)/2,cz=(z0+z1)/2;
        String unit=Component.translatable("tape.daldonsgadgets.blocks").getString();
        label(mc,e,p,buffer,new Vec3(cx,y1+.22,z0),nx+" "+unit);
        label(mc,e,p,buffer,new Vec3(cx,y1+.22,z1),nx+" "+unit);
        label(mc,e,p,buffer,new Vec3(x0,y1+.22,cz),nz+" "+unit);
        label(mc,e,p,buffer,new Vec3(x1,y1+.22,cz),nz+" "+unit);
        if(ny>1)label(mc,e,p,buffer,new Vec3(x0,(y0+y1)/2,z0),ny+" "+unit);
        label(mc,e,p,buffer,new Vec3(cx,y1+.6,cz),Component.translatable("tape.daldonsgadgets.area",(long)nx*nz).getString());
        p.popPose();buffer.endBatch();
    }
    @SubscribeEvent public static void hud(RenderGuiEvent.Post e){
        Minecraft mc=Minecraft.getInstance();if(mc.options.hideGui||held(mc).isEmpty()||mc.screen!=null)return;
        Selection s=selection(mc);GuiGraphics g=e.getGuiGraphics();
        int x=8,y=8;
        if(s==null){
            g.drawString(mc.font,Component.translatable("tape.daldonsgadgets.hint"),x,y,0xffffdf69,false);return;
        }
        int nx=TapeMeasureItem.size(s.a().getX(),s.b().getX()),ny=TapeMeasureItem.size(s.a().getY(),s.b().getY()),nz=TapeMeasureItem.size(s.a().getZ(),s.b().getZ());
        String top=Component.translatable(s.preview()?"tape.daldonsgadgets.preview":"item.daldonsgadgets.tape_measure").getString();
        String dims=nx+" × "+nz+" × "+ny+" (X/Z/Y)";
        String area=Component.translatable("tape.daldonsgadgets.area",(long)nx*nz).getString();
        String volume=Component.translatable("tape.daldonsgadgets.volume",(long)nx*ny*nz).getString();
        int w=Math.max(Math.max(mc.font.width(top),mc.font.width(dims)),Math.max(mc.font.width(area),mc.font.width(volume)))+12;
        g.fill(x-4,y-4,x+w,y+(ny>1?45:33),0xcc242821);
        g.fill(x-4,y-4,x-2,y+(ny>1?45:33),0xffffd747);
        g.drawString(mc.font,top,x,y,0xffffdf69,false);g.drawString(mc.font,dims,x,y+11,0xffffffff,false);
        g.drawString(mc.font,area,x,y+22,0xffffdf69,false);
        if(ny>1)g.drawString(mc.font,volume,x,y+33,0xffffffff,false);
    }
}
