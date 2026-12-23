package com.daldon.gadgets.client;
import com.daldon.gadgets.Gadgets;
import com.daldon.gadgets.rv.*;
import com.mojang.blaze3d.vertex.*;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
/** Original expedition coach. Textures carry the panel seams, fasteners and surface finish. */
public final class RvRenderer extends EntityRenderer<RvEntity>{
 private enum Mat {
  PAINT("paint"),STEEL("steel"),RUBBER("rubber"),GLASS("glass"),FLOOR("floor"),FABRIC("fabric"),WOOD("wood"),LIGHT("light"),DASH("dash"),GRILLE("grille");
  final ResourceLocation texture;Mat(String n){texture=new ResourceLocation(Gadgets.ID,"textures/entity/rv/"+n+".png");}
 }
 private static final int CREAM=0xd5d1c5,RED=0xa8342b,DARK=0x434a4e,STEEL=0xb6b9b6,BLACK=0x33373b;
 public RvRenderer(EntityRendererProvider.Context c){super(c);shadowRadius=1.4f;}
 @Override public ResourceLocation getTextureLocation(RvEntity e){return Mat.PAINT.texture;}
 static void vertex(VertexConsumer v,PoseStack.Pose p,Vec3 q,Vec3 n,float u,float w,int rgb,int light){
  v.vertex(p.pose(),(float)q.x,(float)q.y,(float)q.z).color((rgb>>16)&255,(rgb>>8)&255,rgb&255,255).uv(u,w).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(p.normal(),(float)n.x,(float)n.y,(float)n.z).endVertex();
 }
 private static VertexConsumer consumer(MultiBufferSource b,Mat m){return b.getBuffer(m==Mat.GLASS?RenderType.entityTranslucent(m.texture):RenderType.entityCutoutNoCull(m.texture));}
 static void box(MultiBufferSource b,PoseStack.Pose p,Mat m,double x,double y,double z,double X,double Y,double Z,int c,int l){
  var v=consumer(b,m);Vec3[] a={new Vec3(x,y,z),new Vec3(X,y,z),new Vec3(X,Y,z),new Vec3(x,Y,z),new Vec3(x,y,Z),new Vec3(X,y,Z),new Vec3(X,Y,Z),new Vec3(x,Y,Z)};
  int[][] f={{0,3,2,1},{4,5,6,7},{0,4,7,3},{1,2,6,5},{3,7,6,2},{0,1,5,4}};
  for(int[] q:f){Vec3 n=a[q[1]].subtract(a[q[0]]).cross(a[q[2]].subtract(a[q[0]])).normalize();for(int i=0;i<4;i++)vertex(v,p,a[q[i]],n,i>=2?1:0,i==1||i==2?0:1,c,l);}
 }
 // Polygonal tire, real rotating tread and circular caps rather than a square wheel.
 static void tire(MultiBufferSource b,PoseStack.Pose p,double radius,double half,int light){
  int segments=16;for(int i=0;i<segments;i++){
   double a=2*Math.PI*i/segments,c=2*Math.PI*(i+1)/segments;
   Vec3 v0=new Vec3(-half,Math.cos(a)*radius,Math.sin(a)*radius),v1=new Vec3(half,v0.y,v0.z),v2=new Vec3(half,Math.cos(c)*radius,Math.sin(c)*radius),v3=new Vec3(-half,v2.y,v2.z);
   Vec3 n=new Vec3(0,Math.cos((a+c)/2),Math.sin((a+c)/2));
   var v=consumer(b,Mat.RUBBER);vertex(v,p,v0,n,0,0,0x44484b,light);vertex(v,p,v1,n,1,0,0x44484b,light);vertex(v,p,v2,n,1,1,0x44484b,light);vertex(v,p,v3,n,0,1,0x44484b,light);
   for(int side:new int[]{-1,1}){
    for(int ring=0;ring<2;ring++){
     double r0=ring==0?radius:radius*.53,r1=ring==0?radius*.53:0;
     double xx=side*(half+(ring==1?.013:0));
     Vec3[] pts={new Vec3(xx,Math.cos(a)*r0,Math.sin(a)*r0),new Vec3(xx,Math.cos(c)*r0,Math.sin(c)*r0),new Vec3(xx,Math.cos(c)*r1,Math.sin(c)*r1),new Vec3(xx,Math.cos(a)*r1,Math.sin(a)*r1)};
     var mat=ring==0?Mat.RUBBER:Mat.STEEL;var vv=consumer(b,mat);for(int j=0;j<4;j++)vertex(vv,p,pts[j],new Vec3(side,0,0),(float)(.5+pts[j].z/radius*.49),(float)(.5+pts[j].y/radius*.49),ring==0?0x41464a:0xb8bfc0,light);
    }
   }
  }
  for(int side:new int[]{-1,1})box(b,p,Mat.STEEL,side*half-.035,-.115,-.115,side*half+.035,.115,.115,0x5d6669,light);
 }
 private static void side(MultiBufferSource b,PoseStack.Pose p,int side,double z,double Z,int light,boolean glass){
  double x=side*1.50;double a=x-.065,A=x+.065;
  if(!glass){
   double bottom=(z<=-2.25&&Z>=-2.25||z<=2.50&&Z>=2.50)?1.37:.87;
   if(bottom>1)box(b,p,Mat.STEEL,a+.015,.87,z,A-.015,bottom,Z,DARK,light);
   if(bottom<1.46)box(b,p,Mat.PAINT,a,bottom,z,A,1.46,Z,CREAM,light);
   box(b,p,Mat.PAINT,a,1.46,z,A,1.68,Z,RED,light);
   box(b,p,Mat.PAINT,a,2.84,z,A,3.12,Z,RED,light);
   box(b,p,Mat.STEEL,a,1.68,z,A,1.73,Z,DARK,light);
   box(b,p,Mat.STEEL,a,2.79,z,A,2.84,Z,DARK,light);
   box(b,p,Mat.STEEL,a,1.73,z,A,2.79,z+.075,STEEL,light);
   box(b,p,Mat.STEEL,a,1.73,Z-.075,A,2.79,Z,STEEL,light);
  }else if(Z-z>.19)box(b,p,Mat.GLASS,x-.018,1.73,z+.075,x+.018,2.79,Z-.075,0xffffff,light);
 }
 private static void door(MultiBufferSource b,PoseStack stack,RvEntity e,float partial,int l,boolean glass){
  float f=e.door(partial);stack.pushPose();stack.translate(f*.13,0,-1.38*f);var p=stack.last();
  if(!glass){
   box(b,p,Mat.PAINT,1.43,.87,-.86,1.57,1.46,.46,CREAM,l);
   box(b,p,Mat.PAINT,1.43,1.46,-.86,1.57,1.68,.46,RED,l);
   box(b,p,Mat.PAINT,1.43,2.84,-.86,1.57,3.12,.46,RED,l);
   box(b,p,Mat.STEEL,1.43,1.68,-.86,1.57,2.84,-.78,DARK,l);
   box(b,p,Mat.STEEL,1.43,1.68,.38,1.57,2.84,.46,DARK,l);
   box(b,p,Mat.STEEL,1.43,1.68,-.78,1.57,1.73,.38,STEEL,l);
   box(b,p,Mat.STEEL,1.43,2.79,-.78,1.57,2.84,.38,STEEL,l);
   box(b,p,Mat.STEEL,1.57,1.49,-.68,1.61,1.60,-.41,STEEL,l);
  }else box(b,p,Mat.GLASS,1.48,1.73,-.78,1.52,2.79,.38,0xffffff,l);
  stack.popPose();
 }
 @Override public void render(RvEntity e,float yaw,float partial,PoseStack stack,MultiBufferSource b,int light){
  stack.pushPose();stack.mulPose(Axis.YP.rotationDegrees(-yaw));var p=stack.last();
  int inside=e.interiorLights()?LightTexture.pack(Math.max(13,LightTexture.block(light)),LightTexture.sky(light)):light;
  // Chassis and steel bumper, floor and rounded-step silhouette.
  box(b,p,Mat.STEEL,-1.20,.31,-3.37,1.20,.65,3.36,DARK,light);
  box(b,p,Mat.STEEL,-1.43,.51,-3.70,1.43,.74,-3.40,DARK,light);
  box(b,p,Mat.STEEL,-1.50,.50,3.37,1.50,.75,3.79,DARK,light);
  box(b,p,Mat.FLOOR,-1.57,.65,-3.56,1.57,.87,3.38,0xb4a58c,inside);
  box(b,p,Mat.STEEL,-1.57,3.12,-3.56,1.57,3.29,3.30,CREAM,inside);
  box(b,p,Mat.PAINT,-1.45,3.29,-3.44,1.45,3.38,3.14,CREAM,light);
  // Side wall fields, each panel has its own baked fasteners.
  double[] left={-3.56,-1.72,-.03,1.66,3.30};
  for(int i=0;i<left.length-1;i++)side(b,p,-1,left[i],left[i+1],light,false);
  double[][] right={{-3.56,-1.72},{-1.72,-.86},{.46,1.66},{1.66,3.30}};
  for(var s:right)side(b,p,1,s[0],s[1],light,false);
  door(b,stack,e,partial,light,false);
  // Running boards and entrance stair.
  box(b,p,Mat.STEEL,1.43,.39,-.86,1.88,.50,.46,STEEL,light);
  box(b,p,Mat.RUBBER,1.54,.50,-.76,1.83,.545,.36,BLACK,light);
  box(b,p,Mat.STEEL,-1.76,.61,-1.55,-1.43,.72,1.65,DARK,light);
  // Rear panel with window and taillights.
  box(b,p,Mat.PAINT,-1.43,.87,-3.56,1.43,1.68,-3.40,CREAM,light);
  box(b,p,Mat.PAINT,-1.43,2.82,-3.56,1.43,3.12,-3.40,RED,light);
  box(b,p,Mat.PAINT,-1.43,1.68,-3.56,-1.23,2.82,-3.40,RED,light);
  box(b,p,Mat.PAINT,1.23,1.68,-3.56,1.43,2.82,-3.40,RED,light);
  box(b,p,Mat.STEEL,-1.23,1.68,-3.56,1.23,1.74,-3.40,STEEL,light);
  box(b,p,Mat.STEEL,-1.23,2.76,-3.56,1.23,2.82,-3.40,STEEL,light);
  for(int s:new int[]{-1,1}){
   double x=s*1.10;box(b,p,Mat.STEEL,x-.22,1.00,-3.60,x+.22,1.31,-3.56,DARK,light);
   box(b,p,Mat.LIGHT,x-.17,1.035,-3.625,x+.17,1.19,-3.60,0xd53529,e.brake()?LightTexture.FULL_BRIGHT:light);
   box(b,p,Mat.LIGHT,x-.17,1.21,-3.625,x+.17,1.265,-3.60,0xe6a13d,light);
  }
  // Distinct sloped-ish nose, radiator grille and warm rectangular headlamps.
  box(b,p,Mat.PAINT,-1.43,.87,3.30,1.43,1.50,3.64,RED,light);
  box(b,p,Mat.PAINT,-1.27,1.50,3.30,1.27,1.72,3.53,RED,light);
  box(b,p,Mat.GRILLE,-.74,.94,3.64,.74,1.39,3.67,0x647074,light);
  for(int s:new int[]{-1,1}){
   double x=s*1.08;box(b,p,Mat.STEEL,x-.25,.99,3.64,x+.25,1.36,3.69,DARK,light);
   box(b,p,Mat.LIGHT,x-.20,1.04,3.69,x+.20,1.31,3.71,0xffdb9c,e.headlights()?LightTexture.FULL_BRIGHT:light);
  }
  box(b,p,Mat.PAINT,-1.43,2.84,3.17,1.43,3.12,3.30,RED,light);
  box(b,p,Mat.STEEL,-1.43,1.72,3.24,-1.32,2.84,3.38,STEEL,light);
  box(b,p,Mat.STEEL,1.32,1.72,3.24,1.43,2.84,3.38,STEEL,light);
  box(b,p,Mat.STEEL,-.04,1.72,3.24,.04,2.84,3.38,DARK,light);
  // Mirrors and rooftop equipment, attached to actual body.
  for(int s:new int[]{-1,1}){
   double x=s*1.57;box(b,p,Mat.STEEL,Math.min(x,x+s*.30)-.035,2.05,2.55,Math.max(x,x+s*.30)+.035,2.13,2.65,DARK,light);
   double a=s*1.87;box(b,p,Mat.STEEL,a-.075,1.94,2.53,a+.075,2.35,2.66,DARK,light);
   box(b,p,Mat.STEEL,a-.065,2.00,2.515,a+.065,2.28,2.53,STEEL,light);
  }
  box(b,p,Mat.STEEL,-.72,3.38,-1.95,.72,3.53,-.90,0x929896,light);
  box(b,p,Mat.GRILLE,-.58,3.53,-1.82,.58,3.56,-1.03,0x485054,light);
  box(b,p,Mat.STEEL,-.72,3.38,.05,.72,3.43,1.45,DARK,light);
  box(b,p,Mat.DASH,-.66,3.43,.11,.66,3.45,1.39,0x44576a,light);
  // Four high profile tires and visible rotating hubs.
  for(int side:new int[]{-1,1})for(double z:new double[]{-2.25,2.50}){
   box(b,p,Mat.STEEL,side*1.24-.12,.53,z-.16,side*1.24+.12,.93,z+.16,DARK,light);
   stack.pushPose();stack.translate(side*1.40,.66,z);if(z>0)stack.mulPose(Axis.YP.rotationDegrees(-e.steer()*22));stack.mulPose(Axis.XP.rotationDegrees(e.wheel(partial)));tire(b,stack.last(),.66,.26,light);stack.popPose();
   box(b,p,Mat.STEEL,side*1.44-.23,1.36,z-.81,side*1.44+.23,1.45,z+.81,DARK,light);
  }
  // Fixed furniture is playable: bed, chest, fridge, seat and controls.
  box(b,p,Mat.WOOD,-1.43,.87,-3.38,.13,1.12,-1.62,0x9b8064,inside);
  box(b,p,Mat.FABRIC,-1.43,1.12,-3.38,.13,1.31,-1.62,0xcac6b9,inside);
  box(b,p,Mat.FABRIC,-1.37,1.31,-2.84,.07,1.375,-1.68,0x8e453b,inside);
  box(b,p,Mat.FABRIC,-1.30,1.31,-3.31,-.02,1.42,-2.94,0xe9e1d0,inside);
  box(b,p,Mat.WOOD,-1.43,.87,-.72,-.63,1.55,.69,0xb09779,inside);
  box(b,p,Mat.STEEL,-1.43,1.55,-.72,-.63,1.63,.69,0x747c7c,inside);
  for(double z:new double[]{-.37,.34})box(b,p,Mat.STEEL,-.63,1.34,z-.18,-.60,1.41,z+.18,STEEL,inside);
  box(b,p,Mat.STEEL,.83,.87,-3.34,1.43,2.16,-2.62,0xb6b9ad,inside);
  box(b,p,Mat.STEEL,.80,.98,-3.03,.83,1.30,-2.95,DARK,inside);
  box(b,p,Mat.STEEL,.80,1.67,-3.03,.83,1.98,-2.95,DARK,inside);
  // Cabin seats, steering wheel and dashboard. Plenty of open central aisle.
  for(double x:new double[]{-.70,.83}){
   box(b,p,Mat.STEEL,x-.43,.87,1.86,x+.43,1.13,2.48,DARK,inside);
   box(b,p,Mat.FABRIC,x-.50,1.13,1.78,x+.50,1.39,2.54,0x55595a,inside);
   box(b,p,Mat.FABRIC,x-.50,1.39,1.78,x+.50,2.20,1.96,0x55595a,inside);
   box(b,p,Mat.FABRIC,x-.32,2.20,1.79,x+.32,2.39,1.95,0x454c4d,inside);
  }
  box(b,p,Mat.PAINT,-1.36,.87,2.83,1.36,1.62,3.25,DARK,inside);
  box(b,p,Mat.DASH,-1.36,1.62,2.83,1.36,1.85,3.25,0x606a6c,inside);
  for(int i=0;i<2;i++){
   double x=-.91+i*.34;box(b,p,Mat.STEEL,x-.14,1.79,2.77,x+.14,2.00,2.83,DARK,inside);
   box(b,p,Mat.LIGHT,x-.09,1.85,2.745,x+.09,1.95,2.77,i==0?(e.engine()?0x72b36e:0x9b3930):(e.headlights()?0xe2c688:0x545e5d),inside);
  }
  stack.pushPose();stack.translate(-.70,1.88,2.61);stack.mulPose(Axis.XP.rotationDegrees(25));stack.mulPose(Axis.ZP.rotationDegrees(e.steer()*55));
  var w=stack.last();for(int i=0;i<12;i++){
   stack.pushPose();stack.mulPose(Axis.ZP.rotationDegrees(i*30));box(b,stack.last(),Mat.RUBBER,-.068,.235,-.035,.068,.302,.035,0x343838,inside);stack.popPose();
  }
  box(b,w,Mat.STEEL,-.22,-.035,-.03,.22,.035,.03,0x71777a,inside);box(b,w,Mat.RUBBER,-.08,-.08,-.055,.08,.08,.055,0x373a3d,inside);stack.popPose();
  box(b,p,Mat.STEEL,1.43,1.71,.56,1.57,2.02,.86,DARK,inside);
  box(b,p,Mat.LIGHT,1.405,1.80,.62,1.43,1.92,.80,e.interiorLights()?0xf8dba0:0x64716e,inside);
  // Fixed door button on jamb; independent of sliding panel.
  box(b,p,Mat.STEEL,1.56,1.73,-.99,1.61,2.04,-.87,DARK,light);
  box(b,p,Mat.LIGHT,1.61,1.82,-.97,1.63,1.95,-.89,e.doorOpen()?0x8ed17d:0x9c5e40,light);
  for(double z:new double[]{-2.3,-.4,1.45}){
   box(b,p,Mat.STEEL,-.30,3.03,z-.26,.30,3.12,z+.26,0x939994,inside);
   box(b,p,Mat.LIGHT,-.23,2.99,z-.19,.23,3.03,z+.19,0xffdda2,e.interiorLights()?LightTexture.FULL_BRIGHT:light);
  }
  // Glass last, softly tinted with genuine transparency.
  for(int i=0;i<left.length-1;i++)side(b,p,-1,left[i],left[i+1],inside,true);
  for(var s:right)side(b,p,1,s[0],s[1],inside,true);
  door(b,stack,e,partial,inside,true);
  box(b,p,Mat.GLASS,-1.23,1.74,-3.51,1.23,2.76,-3.47,0xffffff,inside);
  box(b,p,Mat.GLASS,-1.32,1.72,3.29,-.04,2.84,3.33,0xffffff,inside);
  box(b,p,Mat.GLASS,.04,1.72,3.29,1.32,2.84,3.33,0xffffff,inside);
  stack.popPose();super.render(e,yaw,partial,stack,b,light);
 }
}
