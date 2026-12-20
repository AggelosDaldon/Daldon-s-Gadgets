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
        super(ctx);shadowRadius=0.78F;
        MeshDefinition mesh=new MeshDefinition();PartDefinition root=mesh.getRoot();
        PartDefinition b=root.addOrReplaceChild("body",CubeListBuilder.create(),PartPose.ZERO);
        // Front is -Z; ground is Y=24. Compact, stepped body and exposed mechanical parts.
        box(b,"trackCore",2,-6.5F,17.5F,-1,13,5.5F,19);
        box(b,"trackFront",2,-6.5F,18.5F,-3,13,3.8F,2);
        box(b,"trackRear",2,-6.5F,18.5F,18,13,3.8F,2);
        box(b,"rail",3,-7.2F,16,-7,14.4F,2,24);
        box(b,"tunnel",5,-7.2F,13.8F,-1,14.4F,3,18);
        box(b,"rearDeck",0,-7.7F,11.8F,10,15.4F,2,8);
        box(b,"rearLip",8,-7,13.8F,17,14,2,1.3F);
        box(b,"seatMount",3,-5.7F,9.3F,0,11.4F,2.5F,12);
        box(b,"saddle",1,-5.7F,6.8F,0,11.4F,2.5F,12);
        box(b,"saddleFront",1,-4.7F,7.3F,-2,9.4F,2.6F,2);
        box(b,"saddleRear",1,-5.3F,7.3F,12,10.6F,2.1F,2);
        // Hood: separate bumper, lower cowl, tapered front, contrasting side stripe.
        box(b,"lowerCowl",0,-8.5F,11,-14,17,3.2F,13);
        box(b,"cowlShoulders",0,-7.5F,7,-12.5F,15,4,10.5F);
        box(b,"nose",0,-6.5F,8.5F,-16.2F,13,4.5F,3.7F);
        box(b,"topHood",0,-6,5.7F,-10,12,1.3F,8);
        box(b,"hoodRidge",8,-4.5F,5.2F,-11,9,0.5F,8);
        for(int side:new int[]{-1,1}){
            float outer=side<0?-8.6F:7.6F;
            box(b,"stripe"+side,9,outer,11.2F,-13.3F,1,1.8F,10.7F);
            box(b,"ventPlate"+side,3,side<0?-7.7F:7.45F,8,-9.6F,0.25F,2.5F,6);
            for(int i=0;i<3;i++)box(b,"vent"+side+"_"+i,5,side<0?-7.85F:7.7F,8.3F,-9.1F+i*1.65F,0.18F,1.8F,0.65F);
            box(b,"runningBoard"+side,3,side<0?-10.2F:7.2F,14.7F,-1,3,1.5F,13);
            for(int i=0;i<4;i++)box(b,"boardGrip"+side+"_"+i,5,side<0?-9.9F:7.5F,14.4F,0+i*2.7F,2.4F,0.3F,0.6F);
            box(b,"suspensionArm"+side,5,side<0?-10.5F:-0.5F,17,-12.4F,11,1.5F,2);
            box(b,"shock"+side,10,side*10-0.8F,12.7F,-12.3F,1.6F,9.7F,1.6F);
            for(int j=0;j<4;j++)box(b,"spring"+side+"_"+j,3,side*10-1.1F,14.1F+1.6F*j,-12.6F,2.2F,0.6F,2.2F);
        }
        box(b,"bumper",3,-7.6F,13.5F,-18,15.2F,1.7F,2);
        box(b,"grille",3,-4.1F,10.2F,-16.35F,8.2F,2.1F,0.3F);
        for(int i=0;i<4;i++)box(b,"grilleSlat"+i,5,-3.45F+i*2.1F,10.4F,-16.55F,0.45F,1.7F,0.15F);
        box(b,"lampHousing",3,-5.3F,7.4F,-14.5F,10.6F,2.1F,2);
        box(b,"rearLampHousing",3,-4,12,18,8,2,0.7F);
        box(b,"rearGrab",5,-6.8F,10.5F,17.7F,13.6F,1,1);
        box(b,"dash",3,-4.8F,5.1F,-3.7F,9.6F,2.4F,3);
        box(b,"dashPanel",11,-3.2F,4.8F,-3.2F,6.4F,0.3F,1.8F);
        // Short angular wind deflector, not a copied car model.
        box(b,"screenBase",3,-5.5F,5.1F,-7.5F,11,1.3F,1.35F);
        box(b,"screenBottom",4,-5.2F,2.8F,-7.3F,10.4F,2.3F,0.8F);
        box(b,"screenTop",4,-4.3F,1.5F,-6.7F,8.6F,1.3F,0.8F);
        box(b,"screenRim",3,-4.3F,1.2F,-6.8F,8.6F,0.3F,0.9F);
        root.addOrReplaceChild("leftSki",ski(),PartPose.offset(-10,22.5F,-11));
        root.addOrReplaceChild("rightSki",ski(),PartPose.offset(10,22.5F,-11));
        CubeListBuilder handle=CubeListBuilder.create();
        add(handle,5,-0.75F,-3.2F,-0.75F,1.5F,4.2F,1.5F);
        add(handle,5,-6.2F,-3.2F,-0.65F,12.4F,1.3F,1.3F);
        add(handle,1,-7,-3.55F,-1,3.2F,2,2);
        add(handle,1,3.8F,-3.55F,-1,3.2F,2,2);
        add(handle,8,-7.3F,-3.5F,-0.95F,0.3F,1.9F,1.9F);
        add(handle,8,7,-3.5F,-0.95F,0.3F,1.9F,1.9F);
        root.addOrReplaceChild("bars",handle,PartPose.offset(0,5.6F,-1.7F));
        for(int i=0;i<6;i++){
            CubeListBuilder wheel=CubeListBuilder.create();
            add(wheel,1,-1.0F,-2.05F,-2.05F,2,4.1F,4.1F);
            add(wheel,5,-1.15F,-1.2F,-1.2F,2.3F,2.4F,2.4F);
            add(wheel,3,-1.3F,-0.45F,-0.45F,2.6F,0.9F,0.9F);
            root.addOrReplaceChild("wheel"+i,wheel,PartPose.offset(i%2==0?-6.65F:6.65F,20.5F,0.6F+(i/2)*7.4F));
        }
        for(int i=0;i<treads.length;i++){
            CubeListBuilder tread=CubeListBuilder.create();
            add(tread,3,-6.9F,-0.45F,-0.65F,13.8F,0.9F,1.3F);
            root.addOrReplaceChild("tread"+i,tread,PartPose.ZERO);
        }
        CubeListBuilder lamp=CubeListBuilder.create();
        add(lamp,6,-4.8F,7.65F,-14.82F,4.3F,1.6F,0.4F);
        add(lamp,6,0.5F,7.65F,-14.82F,4.3F,1.6F,0.4F);
        add(lamp,7,-3.6F,12.3F,18.65F,7.2F,1.1F,0.3F);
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
        add(c,3,-2.35F,0,-7.8F,4.7F,1.3F,16.8F);
        add(c,3,-2.35F,-0.9F,-9.2F,4.7F,1.3F,1.4F);
        add(c,3,-2.05F,-1.8F,-10.4F,4.1F,1.2F,1.2F);
        add(c,0,-1.6F,-1.4F,-5.3F,3.2F,1.4F,10);
        add(c,5,-0.55F,1.0F,-7,1.1F,0.4F,15.5F);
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
        float distance=e.trackDistance(partial);
        for(ModelPart wheel:wheels){wheel.xRot=distance*16F/2.05F;wheel.render(pose,vb,light,OverlayTexture.NO_OVERLAY);}
        // Belt loop: two 19-unit straight sections and two 5.2-unit risers.
        float loop=48.4F;
        for(int i=0;i<treads.length;i++){
            ModelPart t=treads[i];
            float p=(i*loop/treads.length+distance*16F)%loop;
            if(p<0)p+=loop;
            if(p<19){t.y=23.45F;t.z=-1+p;t.xRot=0;}
            else if(p<24.2F){t.y=23.45F-(p-19);t.z=18.4F;t.xRot=1.5708F;}
            else if(p<43.2F){t.y=18.25F;t.z=18-(p-24.2F);t.xRot=0;}
            else{t.y=18.25F+(p-43.2F);t.z=-1.4F;t.xRot=1.5708F;}
            t.render(pose,vb,light,OverlayTexture.NO_OVERLAY);
        }
        if(e.engine())lit.render(pose,vb,LightTexture.FULL_BRIGHT,OverlayTexture.NO_OVERLAY);
        else lamps.render(pose,vb,light,OverlayTexture.NO_OVERLAY);
        pose.popPose();
        super.render(e,yaw,partial,pose,buffers,light);
    }
}
