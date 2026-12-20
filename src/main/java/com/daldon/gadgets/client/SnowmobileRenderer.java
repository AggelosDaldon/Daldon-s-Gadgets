package com.daldon.gadgets.client;

import com.daldon.gadgets.*;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.geom.*;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public final class SnowmobileRenderer extends EntityRenderer<SnowmobileEntity> {
    private static final ResourceLocation TEXTURE=new ResourceLocation(Gadgets.ID,"textures/entity/snowmobile.png");
    private final ModelPart body, lamps, lit, leftSki,rightSki,bars;
    private final ModelPart[] wheels=new ModelPart[4];
    public SnowmobileRenderer(EntityRendererProvider.Context ctx){
        super(ctx);shadowRadius=0.75F;
        MeshDefinition mesh=new MeshDefinition();PartDefinition root=mesh.getRoot();
        PartDefinition b=root.addOrReplaceChild("body",CubeListBuilder.create(),PartPose.ZERO);
        // Model coordinates: front is negative Z, ground is Y=24.
        box(b,"track",2,-6.8F,18,-2,13.6F,5,20);
        for(int i=0;i<9;i++)box(b,"tread"+i,3,-7.3F,23,-2+i*2.15F,14.6F,1,1.15F);
        box(b,"chassis",3,-7.5F,15,-9,15,4,26);
        box(b,"red_base",0,-9,12,-15,18,4,27);
        box(b,"bonnet",0,-8,6,-14,16,6,12);
        box(b,"nose",0,-7,8,-17,14,4,3);
        box(b,"hood_trim",3,-8.5F,11,-14.5F,17,1,13);
        box(b,"seat_base",3,-5.5F,10,-1,11,3,14);
        box(b,"seat",1,-5.5F,7,0,11,3,12);
        box(b,"back_pad",1,-5.5F,5,12,11,5,2);
        box(b,"rear_rack",3,-7,10,14,14,2,4);
        box(b,"foot_left",3,-10,15,-2,3,2,15);
        box(b,"foot_right",3,7,15,-2,3,2,15);
        box(b,"dashboard",1,-5,4,-6,10,3,5);
        box(b,"windscreen",4,-6,0,-8,12,4,1);
        box(b,"wind_left",3,-6.2F,0,-8.15F,1,4,1.25F);
        box(b,"wind_right",3,5.2F,0,-8.15F,1,4,1.25F);
        box(b,"engine_vent_l",3,-9.15F,8,-12,1,3,6);
        box(b,"engine_vent_r",3,8.15F,8,-12,1,3,6);
        box(b,"front_bumper",3,-8,13,-18,16,2,2);
        box(b,"rear_bumper",3,-7.5F,13,17,15,2,2);
        // Suspension arms, steering struts, snow skis.
        for(int s:new int[]{-1,1}){
            box(b,"arm"+s,5,s<0?-11:-1,17,-12,12,1,2);
            box(b,"strut"+s,5,s*10-0.8F,13,-12.5F,1.6F,9,2);
        }
        root.addOrReplaceChild("leftSki",ski(),PartPose.offset(-10,22.5F,-11));
        root.addOrReplaceChild("rightSki",ski(),PartPose.offset(10,22.5F,-11));
        CubeListBuilder handle=CubeListBuilder.create();
        add(handle,5,-0.75F,-4,-0.75F,1.5F,5,1.5F);
        add(handle,5,-7,-4,-0.7F,14,1.4F,1.4F);
        add(handle,1,-7.5F,-4.3F,-1,3.8F,2,2);
        add(handle,1,3.7F,-4.3F,-1,3.8F,2,2);
        root.addOrReplaceChild("bars",handle,PartPose.offset(0,5,-3));
        for(int i=0;i<4;i++){
            CubeListBuilder wheel=CubeListBuilder.create();
            add(wheel,1,-1.2F,-2.4F,-2.4F,2.4F,4.8F,4.8F);
            add(wheel,5,-1.4F,-0.6F,-2.5F,2.8F,1.2F,5);
            add(wheel,5,-1.4F,-2.5F,-0.6F,2.8F,5,1.2F);
            root.addOrReplaceChild("wheel"+i,wheel,PartPose.offset(i%2==0?-6.65F:6.65F,20.5F,i<2?2:14));
        }
        CubeListBuilder lampsBuilder=CubeListBuilder.create();
        add(lampsBuilder,6,-5,8.5F,-17.2F,4,2,0.3F);
        add(lampsBuilder,6,1,8.5F,-17.2F,4,2,0.3F);
        add(lampsBuilder,7,-4,10,18.05F,8,1.5F,0.3F);
        root.addOrReplaceChild("lamps",lampsBuilder,PartPose.ZERO);
        CubeListBuilder litBuilder=CubeListBuilder.create();
        add(litBuilder,6,-5,8.5F,-17.23F,4,2,0.3F);
        add(litBuilder,6,1,8.5F,-17.23F,4,2,0.3F);
        add(litBuilder,7,-4,10,18.08F,8,1.5F,0.3F);
        root.addOrReplaceChild("lit",litBuilder,PartPose.ZERO);
        ModelPart r=LayerDefinition.create(mesh,512,128).bakeRoot();
        body=r.getChild("body");lamps=r.getChild("lamps");lit=r.getChild("lit");
        leftSki=r.getChild("leftSki");rightSki=r.getChild("rightSki");bars=r.getChild("bars");
        for(int i=0;i<4;i++)wheels[i]=r.getChild("wheel"+i);
    }
    private static CubeListBuilder add(CubeListBuilder c,int mat,float x,float y,float z,float w,float h,float d){
        return c.texOffs((mat%4)*128,(mat/4)*64).addBox(x,y,z,w,h,d);
    }
    private static void box(PartDefinition p,String name,int mat,float x,float y,float z,float w,float h,float d){
        p.addOrReplaceChild(name,add(CubeListBuilder.create(),mat,x,y,z,w,h,d),PartPose.ZERO);
    }
    private static CubeListBuilder ski(){
        CubeListBuilder c=CubeListBuilder.create();
        add(c,3,-2.3F,0,-8,4.6F,1.3F,18);
        add(c,3,-2.3F,-1.2F,-10,4.6F,1.25F,2);
        add(c,5,-0.55F,1.05F,-7,1.1F,0.4F,16);
        return c;
    }
    @Override public ResourceLocation getTextureLocation(SnowmobileEntity e){return TEXTURE;}
    @Override public void render(SnowmobileEntity e,float yaw,float partial,PoseStack pose,MultiBufferSource buffers,int light){
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(180F-yaw));pose.scale(-1,-1,1);pose.translate(0,-1.5,0);
        float steering=e.steer()*0.32F;
        leftSki.yRot=steering;rightSki.yRot=steering;bars.yRot=steering*0.8F;
        var vb=buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
        body.render(pose,vb,light,OverlayTexture.NO_OVERLAY);
        leftSki.render(pose,vb,light,OverlayTexture.NO_OVERLAY);rightSki.render(pose,vb,light,OverlayTexture.NO_OVERLAY);
        bars.render(pose,vb,light,OverlayTexture.NO_OVERLAY);
        for(ModelPart wheel:wheels){wheel.xRot=(e.tickCount+partial)*e.speed()*2;wheel.render(pose,vb,light,OverlayTexture.NO_OVERLAY);}
        if(e.engine())lit.render(pose,vb,LightTexture.FULL_BRIGHT,OverlayTexture.NO_OVERLAY);
        else lamps.render(pose,vb,light,OverlayTexture.NO_OVERLAY);
        pose.popPose();
        super.render(e,yaw,partial,pose,buffers,light);
    }
}
