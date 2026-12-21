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

public final class SnowmobileRenderer extends EntityRenderer<SnowmobileEntity> {
    private static final ResourceLocation TEXTURE=new ResourceLocation(Gadgets.ID,"textures/entity/snowmobile.png");
    // Original, low-poly snow machine. Each chunky assembly has a distinct material.
    private final ModelPart body, lamps, lit, leftSki,rightSki,bars;
    private final ModelPart[] wheels=new ModelPart[6], treads=new ModelPart[12];
    public SnowmobileRenderer(EntityRendererProvider.Context ctx){
        super(ctx);shadowRadius=0.84F;
        MeshDefinition mesh=new MeshDefinition();PartDefinition root=mesh.getRoot();
        PartDefinition b=root.addOrReplaceChild("body",CubeListBuilder.create(),PartPose.ZERO);
        box(b,"track",2,-4.75F,18F,-1F,9.5F,5.25F,18F);
        box(b,"track_front",2,-4.75F,19F,-2.5F,9.5F,3.3F,1.5F);
        box(b,"track_rear",2,-4.75F,19F,17F,9.5F,3.3F,1.5F);
        box(b,"frame",3,-5.7F,15.2F,-11F,11.4F,2.4F,27F);
        box(b,"tunnel",5,-5.6F,12.4F,0.6F,11.2F,3.1F,15.6F);
        box(b,"tail",0,-5.4F,11.3F,9.7F,10.8F,1.5F,6.6F);
        box(b,"tail_trim",9,-5.45F,12.75F,10F,10.9F,0.8F,6.1F);
        box(b,"seat_base",8,-2.85F,9.25F,-0.2F,5.7F,2.1F,12.7F);
        box(b,"seat",1,-2.7F,7.3F,0.3F,5.4F,1.95F,11.7F);
        box(b,"seat_nose",1,-2.3F,7.8F,-1.7F,4.6F,1.5F,2F);
        box(b,"seat_tail",1,-2.45F,7.8F,12F,4.9F,1.45F,1.2F);
        box(b,"grab",3,-4.6F,10.5F,15.5F,9.2F,1.0F,1.0F);
        box(b,"tail_light_mount",3,-3.0F,11.2F,16.3F,6F,1.4F,0.8F);
        box(b,"belly_pan",8,-6.0F,12.05F,-14.5F,12F,3F,14.7F);
        b.addOrReplaceChild("hood_wedge",add(CubeListBuilder.create(),0,-6.15F,-1.7F,-6.6F,12.3F,3.7F,13.2F),PartPose.offsetAndRotation(0F,9.7F,-8.6F,0.29671F,0.0F,0.0F));
        b.addOrReplaceChild("hood_crown",add(CubeListBuilder.create(),0,-4.8F,-0.4F,-5.6F,9.6F,0.65F,11.2F),PartPose.offsetAndRotation(0F,7.76F,-8.6F,0.29671F,0.0F,0.0F));
        b.addOrReplaceChild("hood_line",add(CubeListBuilder.create(),9,-5.85F,-0.35F,-5.95F,11.7F,0.35F,0.85F),PartPose.offsetAndRotation(0F,8.0F,-8.6F,0.29671F,0.0F,0.0F));
        box(b,"nose",0,-5.45F,10.5F,-16.1F,10.9F,3.2F,2.2F);
        box(b,"nose_trim",9,-5.6F,12.7F,-16.35F,11.2F,0.95F,2.3F);
        box(b,"nose_light_bezel",8,-4F,10.6F,-16.36F,8F,2.0F,0.4F);
        box(b,"front_bumper",3,-6.25F,14.4F,-17.1F,12.5F,1.15F,1.5F);
        box(b,"console",8,-4.8F,6.3F,-4.2F,9.6F,2.2F,2.8F);
        box(b,"meter",11,-2.8F,6.0F,-3.1F,5.6F,0.3F,1.5F);
        b.addOrReplaceChild("screen_frame",add(CubeListBuilder.create(),3,-3.8F,-0.8F,-0.6F,7.6F,1.0F,1.2F),PartPose.offsetAndRotation(0F,6.35F,-5.1F,-0.47124F,0.0F,0.0F));
        b.addOrReplaceChild("wedge_screen",add(CubeListBuilder.create(),4,-4.0F,-4.0F,-0.35F,8.0F,3.9F,0.65F),PartPose.offsetAndRotation(0F,6.35F,-5.1F,-0.47124F,0.0F,0.0F));
        b.addOrReplaceChild("screen_edge",add(CubeListBuilder.create(),3,-4.0F,-4.1F,-0.4F,8.0F,0.35F,0.7F),PartPose.offsetAndRotation(0F,6.35F,-5.1F,-0.47124F,0.0F,0.0F));
        box(b,"foot-1",3,-7.55F,14.2F,-1.5F,2.35F,1.1F,12.5F);
        box(b,"footrim-1",5,-7.55F,14.05F,-0.8F,2.35F,0.2F,10.7F);
        box(b,"footgrip-1_0",3,-7.4F,13.9F,0.3F,2.05F,0.2F,0.65F);
        box(b,"footgrip-1_1",3,-7.4F,13.9F,3.3F,2.05F,0.2F,0.65F);
        box(b,"footgrip-1_2",3,-7.4F,13.9F,6.3F,2.05F,0.2F,0.65F);
        b.addOrReplaceChild("hood_trim-1",add(CubeListBuilder.create(),9,-6.24F,1.05F,-5.7F,0.15F,0.65F,10.6F),PartPose.offsetAndRotation(0F,9.7F,-8.6F,0.29671F,0.0F,0.0F));
        box(b,"engine-1",5,-5.85F,11.15F,-3.4F,1.2F,3.8F,3.6F);
        box(b,"fins-1_0",3,-6.06F,11.45F,-3.25F,0.25F,0.35F,3.3F);
        box(b,"fins-1_1",3,-6.06F,12.4F,-3.25F,0.25F,0.35F,3.3F);
        box(b,"fins-1_2",3,-6.06F,13.35F,-3.25F,0.25F,0.35F,3.3F);
        box(b,"axle-1",5,-8.8F,17.2F,-11.8F,8.8F,1.05F,1.7F);
        b.addOrReplaceChild("strut-1",add(CubeListBuilder.create(),5,-0.65F,-4.0F,-0.6F,1.3F,8F,1.2F),PartPose.offsetAndRotation(-9F,17.8F,-11.3F,0.0F,0.0F,0.20944F));
        b.addOrReplaceChild("shock-1",add(CubeListBuilder.create(),3,-0.88F,-1.45F,-0.85F,1.76F,3.1F,1.7F),PartPose.offsetAndRotation(-9F,17.8F,-11.3F,0.0F,0.0F,0.20944F));
        b.addOrReplaceChild("brace-1",add(CubeListBuilder.create(),3,-0.55F,-4.3F,-0.5F,1.1F,8.6F,1.0F),PartPose.offsetAndRotation(-7.7F,17.5F,-10.9F,0.0F,0.0F,-0.47124F));
        box(b,"foot1",3,5.2F,14.2F,-1.5F,2.35F,1.1F,12.5F);
        box(b,"footrim1",5,5.2F,14.05F,-0.8F,2.35F,0.2F,10.7F);
        box(b,"footgrip1_0",3,5.35F,13.9F,0.3F,2.05F,0.2F,0.65F);
        box(b,"footgrip1_1",3,5.35F,13.9F,3.3F,2.05F,0.2F,0.65F);
        box(b,"footgrip1_2",3,5.35F,13.9F,6.3F,2.05F,0.2F,0.65F);
        b.addOrReplaceChild("hood_trim1",add(CubeListBuilder.create(),9,6.1F,1.05F,-5.7F,0.15F,0.65F,10.6F),PartPose.offsetAndRotation(0F,9.7F,-8.6F,0.29671F,0.0F,0.0F));
        box(b,"engine1",5,4.65F,11.15F,-3.4F,1.2F,3.8F,3.6F);
        box(b,"fins1_0",3,5.85F,11.45F,-3.25F,0.25F,0.35F,3.3F);
        box(b,"fins1_1",3,5.85F,12.4F,-3.25F,0.25F,0.35F,3.3F);
        box(b,"fins1_2",3,5.85F,13.35F,-3.25F,0.25F,0.35F,3.3F);
        box(b,"axle1",5,0F,17.2F,-11.8F,8.8F,1.05F,1.7F);
        b.addOrReplaceChild("strut1",add(CubeListBuilder.create(),5,-0.65F,-4.0F,-0.6F,1.3F,8F,1.2F),PartPose.offsetAndRotation(9F,17.8F,-11.3F,0.0F,0.0F,-0.20944F));
        b.addOrReplaceChild("shock1",add(CubeListBuilder.create(),3,-0.88F,-1.45F,-0.85F,1.76F,3.1F,1.7F),PartPose.offsetAndRotation(9F,17.8F,-11.3F,0.0F,0.0F,-0.20944F));
        b.addOrReplaceChild("brace1",add(CubeListBuilder.create(),3,-0.55F,-4.3F,-0.5F,1.1F,8.6F,1.0F),PartPose.offsetAndRotation(7.7F,17.5F,-10.9F,0.0F,0.0F,0.47124F));
        PartDefinition left=root.addOrReplaceChild("leftSki",ski(),PartPose.offset(-9F,22.5F,-11));
        left.addOrReplaceChild("tip",add(CubeListBuilder.create(),3,-1.58F,-0.45F,-2.0F,3.16F,1.05F,4.0F),PartPose.offsetAndRotation(0F,-0.1F,-8.6F,-0.40143F,0.0F,0.0F));
        PartDefinition right=root.addOrReplaceChild("rightSki",ski(),PartPose.offset(9F,22.5F,-11));
        right.addOrReplaceChild("tip",add(CubeListBuilder.create(),3,-1.58F,-0.45F,-2.0F,3.16F,1.05F,4.0F),PartPose.offsetAndRotation(0F,-0.1F,-8.6F,-0.40143F,0.0F,0.0F));
        CubeListBuilder handle=CubeListBuilder.create();
        add(handle,5,-0.65F,-3.0F,-0.65F,1.3F,4F,1.3F);
        add(handle,5,-5.3F,-3.0F,-0.5F,10.6F,1.0F,1.0F);
        add(handle,1,-6F,-3.25F,-0.8F,2.8F,1.5F,1.6F);
        add(handle,1,3.2F,-3.25F,-0.8F,2.8F,1.5F,1.6F);
        root.addOrReplaceChild("bars",handle,PartPose.offset(0,6.0F,-1.0F));
        CubeListBuilder w0=CubeListBuilder.create();
        add(w0,1,-0.8F,-2F,-2F,1.6F,4F,4F);
        add(w0,5,-0.95F,-1.32F,-1.32F,1.9F,2.64F,2.64F);
        add(w0,3,-1.05F,-0.45F,-0.45F,2.1F,0.9F,0.9F);
        root.addOrReplaceChild("wheel0",w0,PartPose.offset(-4.7F,20.55F,0.1F));
        CubeListBuilder w1=CubeListBuilder.create();
        add(w1,1,-0.8F,-2F,-2F,1.6F,4F,4F);
        add(w1,5,-0.95F,-1.32F,-1.32F,1.9F,2.64F,2.64F);
        add(w1,3,-1.05F,-0.45F,-0.45F,2.1F,0.9F,0.9F);
        root.addOrReplaceChild("wheel1",w1,PartPose.offset(4.7F,20.55F,0.1F));
        CubeListBuilder w2=CubeListBuilder.create();
        add(w2,1,-0.8F,-2F,-2F,1.6F,4F,4F);
        add(w2,5,-0.95F,-1.32F,-1.32F,1.9F,2.64F,2.64F);
        add(w2,3,-1.05F,-0.45F,-0.45F,2.1F,0.9F,0.9F);
        root.addOrReplaceChild("wheel2",w2,PartPose.offset(-4.7F,20.55F,7.7F));
        CubeListBuilder w3=CubeListBuilder.create();
        add(w3,1,-0.8F,-2F,-2F,1.6F,4F,4F);
        add(w3,5,-0.95F,-1.32F,-1.32F,1.9F,2.64F,2.64F);
        add(w3,3,-1.05F,-0.45F,-0.45F,2.1F,0.9F,0.9F);
        root.addOrReplaceChild("wheel3",w3,PartPose.offset(4.7F,20.55F,7.7F));
        CubeListBuilder w4=CubeListBuilder.create();
        add(w4,1,-0.8F,-2F,-2F,1.6F,4F,4F);
        add(w4,5,-0.95F,-1.32F,-1.32F,1.9F,2.64F,2.64F);
        add(w4,3,-1.05F,-0.45F,-0.45F,2.1F,0.9F,0.9F);
        root.addOrReplaceChild("wheel4",w4,PartPose.offset(-4.7F,20.55F,15.3F));
        CubeListBuilder w5=CubeListBuilder.create();
        add(w5,1,-0.8F,-2F,-2F,1.6F,4F,4F);
        add(w5,5,-0.95F,-1.32F,-1.32F,1.9F,2.64F,2.64F);
        add(w5,3,-1.05F,-0.45F,-0.45F,2.1F,0.9F,0.9F);
        root.addOrReplaceChild("wheel5",w5,PartPose.offset(4.7F,20.55F,15.3F));
        for(int i=0;i<treads.length;i++){
            CubeListBuilder tread=CubeListBuilder.create();
            add(tread,3,-4.98F,-0.43F,-0.65F,9.96F,0.86F,1.3F);
            root.addOrReplaceChild("tread"+i,tread,PartPose.ZERO);
        }
        CubeListBuilder lamp=CubeListBuilder.create();
        add(lamp,6,-3.65F,10.85F,-16.62F,7.3F,1.35F,0.35F);
        add(lamp,7,-2.55F,11.4F,17.03F,5.1F,0.85F,0.25F);
        root.addOrReplaceChild("lamps",lamp,PartPose.ZERO);
        root.addOrReplaceChild("lit",lamp,PartPose.ZERO);
        ModelPart r=LayerDefinition.create(mesh,512,192).bakeRoot();
        body=r.getChild("body");lamps=r.getChild("lamps");lit=r.getChild("lit");
        leftSki=r.getChild("leftSki");rightSki=r.getChild("rightSki");bars=r.getChild("bars");
        for(int i=0;i<wheels.length;i++)wheels[i]=r.getChild("wheel"+i);
        for(int i=0;i<treads.length;i++)treads[i]=r.getChild("tread"+i);
    }
    private static CubeListBuilder add(CubeListBuilder c,int mat,float x,float y,float z,float w,float h,float d){
        return c.texOffs((mat%4)*128,(mat/4)*64).addBox(x,y,z,w,h,d);
    }
    private static void box(PartDefinition p,String name,int mat,float x,float y,float z,float w,float h,float d){
        p.addOrReplaceChild(name,add(CubeListBuilder.create(),mat,x,y,z,w,h,d),PartPose.ZERO);
    }
    private static CubeListBuilder ski(){
        CubeListBuilder c=CubeListBuilder.create();
        add(c,3,-1.7F,0.05F,-7.2F,3.4F,1.15F,16.4F);
        add(c,5,-0.45F,1.0F,-6.6F,0.9F,0.4F,14.8F);
        add(c,8,-1.1F,-0.65F,-4.3F,2.2F,0.75F,9.2F);
        return c;
    }
    private static final ResourceLocation[] COLORS=new ResourceLocation[16];
    static {
        for(var dye:net.minecraft.world.item.DyeColor.values())
            COLORS[dye.getId()]=new ResourceLocation(Gadgets.ID,"textures/entity/snowmobile_"+dye.getName()+".png");
    }
    @Override public ResourceLocation getTextureLocation(SnowmobileEntity e){return e.color()<0?TEXTURE:COLORS[e.color()];}
    @Override public void render(SnowmobileEntity e,float yaw,float partial,PoseStack pose,MultiBufferSource buffers,int light){
        pose.pushPose();
        pose.translate(0,e.terrainHeight(partial),0);
        pose.mulPose(Axis.YP.rotationDegrees(180F-yaw));
        pose.mulPose(Axis.XP.rotationDegrees(e.terrainPitch(partial)));
        pose.mulPose(Axis.ZP.rotationDegrees(e.terrainRoll(partial)));
        pose.scale(-SnowmobileEntity.MODEL_SCALE,-SnowmobileEntity.MODEL_SCALE,SnowmobileEntity.MODEL_SCALE);pose.translate(0,-1.5,0);
        float steering=e.steer()*0.32F;
        leftSki.yRot=steering;rightSki.yRot=steering;bars.yRot=steering*0.8F;
        var vb=buffers.getBuffer(RenderType.entityCutoutNoCull(getTextureLocation(e)));
        body.render(pose,vb,light,OverlayTexture.NO_OVERLAY);
        leftSki.render(pose,vb,light,OverlayTexture.NO_OVERLAY);rightSki.render(pose,vb,light,OverlayTexture.NO_OVERLAY);
        bars.render(pose,vb,light,OverlayTexture.NO_OVERLAY);
        float distance=e.trackDistance(partial);
        for(ModelPart wheel:wheels){wheel.xRot=distance*16F/SnowmobileEntity.MODEL_SCALE/2F;wheel.render(pose,vb,light,OverlayTexture.NO_OVERLAY);}
        // Belt loop: two 19-unit straight sections and two 5.2-unit risers.
        float loop=48.4F;
        for(int i=0;i<treads.length;i++){
            ModelPart t=treads[i];
            float p=(i*loop/treads.length+distance*16F/SnowmobileEntity.MODEL_SCALE)%loop;
            if(p<0)p+=loop;
            if(p<19){t.y=23.45F;t.z=-1+p;t.xRot=0;}
            else if(p<24.2F){t.y=23.45F-(p-19);t.z=18.4F;t.xRot=1.5708F;}
            else if(p<43.2F){t.y=18.25F;t.z=18-(p-24.2F);t.xRot=0;}
            else{t.y=18.25F+(p-43.2F);t.z=-1.4F;t.xRot=1.5708F;}
            t.render(pose,vb,light,OverlayTexture.NO_OVERLAY);
        }
        if(e.headlightActive())lit.render(pose,vb,LightTexture.FULL_BRIGHT,OverlayTexture.NO_OVERLAY);
        else lamps.render(pose,vb,light,OverlayTexture.NO_OVERLAY);
        pose.popPose();
        super.render(e,yaw,partial,pose,buffers,light);
    }
}

