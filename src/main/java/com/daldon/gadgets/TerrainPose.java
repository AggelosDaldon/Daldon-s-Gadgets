package com.daldon.gadgets;
/** Pure contact-plane math, useful for regression tests outside Minecraft. */
public final class TerrainPose {
    public record Pose(float pitch,float roll,float height){}
    public static float clamp(float a,float lo,float hi){return Math.max(lo,Math.min(hi,a));}
    public static Pose solve(double fl,double fr,double rl,double rr,double frontRear,double frontWidth,double rearWidth){
        double f=(fl+fr)*0.5,r=(rl+rr)*0.5;
        double cross=0.5*((fr-fl)/frontWidth+(rr-rl)/rearWidth);
        float pitch=clamp((float)Math.toDegrees(Math.atan2(f-r,frontRear)),-30,30);
        float roll=clamp((float)Math.toDegrees(Math.atan(cross)),-22,22);
        double lo=Math.min(Math.min(fl,fr),Math.min(rl,rr));
        double hi=Math.max(Math.max(fl,fr),Math.max(rl,rr));
        return new Pose(pitch,roll,clamp((float)((lo+hi)*0.5),-.40F,.42F));
    }
    public static final double MAX_STEP_DOWN=1.02;
    public static boolean isStepDown(double distance){
        return Double.isFinite(distance)&&distance>=0&&distance<=MAX_STEP_DOWN;
    }
    public static float smoothOffset(float previous,double previousBase,double newBase,float target,float step){
        float relative=(float)(previousBase+previous-newBase);
        return clamp(approach(relative,target,step),-.65F,.85F);
    }
    public static float approach(float a,float b,float step){return a<b?Math.min(b,a+step):Math.max(b,a-step);}
}

