package com.daldon.gadgets.client;
import com.daldon.gadgets.CableAnchorEntity;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.blockentity.*;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;

public final class CableAnchorRenderer implements BlockEntityRenderer<CableAnchorEntity>{
    static final ResourceLocation STEEL=new ResourceLocation("minecraft","textures/block/iron_block.png");
    public CableAnchorRenderer(BlockEntityRendererProvider.Context c){}
    @Override public boolean shouldRenderOffScreen(CableAnchorEntity b){return b.next!=null;}
    @Override public int getViewDistance(){return 128;}
    @Override public void render(CableAnchorEntity b,float partial,PoseStack pose,MultiBufferSource buffers,int light,int overlay){
        if(b.next==null)return;
        Vec3 start=new Vec3(.5,.5,.5),end=start.add(b.next.getX()-b.getBlockPos().getX(),b.next.getY()-b.getBlockPos().getY(),b.next.getZ()-b.getBlockPos().getZ());
        Vec3 dir=end.subtract(start).normalize(),u=dir.cross(new Vec3(0,1,0));if(u.lengthSqr()<.01)u=dir.cross(new Vec3(1,0,0));u=u.normalize().scale(.035);Vec3 w=dir.cross(u).normalize().scale(.035);
        Vec3[] offsets={u.add(w),u.subtract(w),u.scale(-1).subtract(w),w.subtract(u)};
        VertexConsumer v=buffers.getBuffer(RenderType.entityCutoutNoCull(STEEL));var p=pose.last();
        for(int i=0;i<4;i++){Vec3 a=offsets[i],c=offsets[(i+1)%4],n=a.add(c).normalize();vertex(v,p,start.add(a),n,0,0,light);vertex(v,p,end.add(a),n,1,0,light);vertex(v,p,end.add(c),n,1,1,light);vertex(v,p,start.add(c),n,0,1,light);}
    }
    static void vertex(VertexConsumer v,PoseStack.Pose p,Vec3 q,Vec3 n,float u,float w,int light){
        v.vertex(p.pose(),(float)q.x,(float)q.y,(float)q.z).color(86,88,91,255).uv(u,w).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(p.normal(),(float)n.x,(float)n.y,(float)n.z).endVertex();
    }
}
