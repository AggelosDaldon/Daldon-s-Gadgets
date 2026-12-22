package com.daldon.gadgets.client;
import com.daldon.gadgets.*;
import com.mojang.blaze3d.vertex.*;
import com.mojang.math.Axis;
import java.io.*;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

public final class CableCabinRenderer extends EntityRenderer<CableCabin> {
    record Batch(int material,int door,float[] vertices){}
    final List<Batch> batches=new ArrayList<>();
    static ResourceLocation texture(int i){return new ResourceLocation(Gadgets.ID,"textures/entity/cable/m"+i+".png");}
    public CableCabinRenderer(EntityRendererProvider.Context c){
        super(c);shadowRadius=.4f;
        try(DataInputStream in=new DataInputStream(Minecraft.getInstance().getResourceManager().getResourceOrThrow(new ResourceLocation(Gadgets.ID,"models/entity/cable_cabin.bin")).open())){
            int n=in.readInt();for(int i=0;i<n;i++){int m=in.readInt(),door=in.readInt(),size=in.readInt();float[] vs=new float[size*8];for(int j=0;j<vs.length;j++)vs[j]=in.readFloat();batches.add(new Batch(m,door,vs));}
        }catch(IOException ex){throw new IllegalStateException("Cabin model missing",ex);}
    }
    @Override public ResourceLocation getTextureLocation(CableCabin e){return texture(0);}
    @Override public void render(CableCabin e,float yaw,float partial,PoseStack pose,MultiBufferSource buffers,int light){
        pose.pushPose();pose.mulPose(Axis.YP.rotationDegrees(-yaw));var p=pose.last();
        for(Batch b:batches){
            VertexConsumer v=buffers.getBuffer(b.material==6?RenderType.entityTranslucent(texture(b.material)):RenderType.entityCutoutNoCull(texture(b.material)));
            int brightness=b.material==12?LightTexture.FULL_BRIGHT:light;
            float offset=b.door*.66f*e.door(partial);
            float[] vs=b.vertices;for(int i=0;i<vs.length;i+=8)
                v.vertex(p.pose(),vs[i]+offset,vs[i+1],vs[i+2]).color(255,255,255,255).uv(vs[i+6],vs[i+7]).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(brightness).normal(p.normal(),vs[i+3],vs[i+4],vs[i+5]).endVertex();
        }
        pose.popPose();super.render(e,yaw,partial,pose,buffers,light);
    }
}
