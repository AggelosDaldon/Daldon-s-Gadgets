package com.daldon.gadgets;

/**
 * Snow-oriented adaptation of the acceleration, steering, and grip interpolation
 * approach of Automobility 1.20 by FoundationGames (MIT).
 * See META-INF/licenses/Automobility-MIT.txt.
 * No Automobility dependency; this class is independent of the Minecraft runtime.
 */
public final class SnowmobilePhysics {
    public record Surface(float topSpeed, float grip, float rollingDrag) {}
    public static final Surface SNOW = new Surface(1.02F,0.82F,0.018F);
    public static final Surface ICE = new Surface(1.20F,0.32F,0.007F);
    public static final Surface LAND = new Surface(0.40F,0.95F,0.025F);
    public record Motion(double x,double z,float yawChange,float steering,boolean drifting) {}
    private float engine, steering, angular, boost;
    private double vx,vz;
    private int driftDirection,driftCharge,boostTicks;
    private boolean drifting,spaceBefore;

    public float engineSpeed(){return engine;}
    public float steering(){return steering;}
    public boolean drifting(){return drifting;}
    public void stop(){
        engine=steering=angular=boost=0;vx=vz=0;driftDirection=driftCharge=boostTicks=0;drifting=spaceBefore=false;
    }
    private static float clamp(float a,float lo,float hi){return Math.max(lo,Math.min(hi,a));}
    private static float approach(float a,float target,float step){return a<target?Math.min(target,a+step):Math.max(target,a-step);}
    // Automobility's inverse-speed acceleration curve, scaled for tracked snow vehicles.
    private static float acceleration(float speed){
        float torque=0.76F;
        return (1F/(170F*Math.max(0,speed)+18.5F-5.3F*torque))*(1.65F*(torque+1F)/2F);
    }

    public Motion tick(Surface surface, float yaw, boolean ground, boolean powered, boolean water, int keys){
        boolean throttle=powered&&(keys&1)!=0, reverse=powered&&(keys&2)!=0;
        int direction=powered?((keys&8)!=0?1:0)-((keys&4)!=0?1:0):0;
        boolean space=powered&&(keys&16)!=0;
        steering=approach(steering,direction,0.42F);
        if(ground&&space&&!spaceBefore&&direction!=0&&engine>0.30F){
            drifting=true;driftDirection=direction;driftCharge=0;engine*=0.972F;
        }
        if(drifting){
            if(!powered||reverse||engine<0.24F||water){drifting=false;driftCharge=0;}
            else if(!space){
                drifting=false;
                if(driftCharge>=16){boostTicks=driftCharge>=36?24:14;boost=driftCharge>=36?0.12F:0.07F;}
                driftCharge=0;
            }else if(ground){driftCharge=Math.min(60,driftCharge+(direction==driftDirection?2:1));}
        }
        spaceBefore=space;
        if(!powered||water||reverse){boostTicks=0;boost=0;}
        if(boostTicks>0){boostTicks--; }else boost=approach(boost,0,0.025F);
        float grip=surface.grip();
        boolean brake=space&&!drifting;
        float cap=surface.topSpeed();
        if(ground){
            if(water)engine=approach(engine,0,0.12F);
            else if(reverse)engine=approach(engine,-cap*0.39F,engine>0?0.115F:0.027F);
            else if(brake)engine=approach(engine,0,0.095F);
            else if(throttle){
                if(engine<0)engine=approach(engine,0,0.09F);
                else{
                    float speedFactor=engine>cap*0.75F?0.55F:1F;
                    float curveFactor=drifting?0.86F:(Math.abs(steering)>0.1F&&engine>cap*0.75F?0.42F:1F);
                    engine=Math.min(cap,engine+acceleration(engine)*speedFactor*curveFactor*(0.55F+0.45F*grip));
                }
            }else engine=approach(engine,0,surface.rollingDrag());
            if(engine>cap)engine=approach(engine,cap,0.035F);
            if(engine<-cap*0.39F)engine=approach(engine,-cap*0.39F,0.035F);
            float signedDirection=engine<0?-1F:1F;
            float steerTarget=steering*(2F+3F*Math.min(0.8F,Math.abs(engine)))*signedDirection;
            if(drifting)steerTarget=driftDirection*(3.0F+2.2F*steering*driftDirection);
            if(Math.abs(engine)<0.012F)steerTarget=0;
            float angularResponse=0.40F+0.60F*grip;
            angular=approach(angular,steerTarget,1.8F*angularResponse);
        }else angular*=0.86F;

        // Direction of travel and chassis heading are separate; blend old momentum with track force.
        if(ground){
            float slip=drifting?-driftDirection*(19F+Math.min(driftCharge,30)*0.45F):steering*12F;
            double angle=Math.toRadians(yaw+angular+slip);
            float propulsion=engine+(engine>0.01F?boost:0F);
            if(water)propulsion*=0.25F;
            double targetX=-Math.sin(angle)*propulsion,targetZ=Math.cos(angle)*propulsion;
            float blend=drifting?grip*0.48F:grip;
            if(brake)blend=Math.max(blend,0.55F);
            vx=targetX*blend+vx*(1F-blend);vz=targetZ*blend+vz*(1F-blend);
        }else{vx*=0.995;vz*=0.995;}
        if(Math.hypot(vx,vz)<0.002&&Math.abs(engine)<0.002){vx=0;vz=0;}
        return new Motion(vx,vz,angular,steering,drifting);
    }
    /** Keep actual collision-resolved movement instead of storing a velocity through a wall. */
    public void afterMove(double dx,double dz,boolean hitWall){
        vx=dx;vz=dz;
        if(hitWall){engine*=0.36F;boost=0;boostTicks=0;drifting=false;driftCharge=0;vx*=0.2;vz*=0.2;angular*=0.25F;}
    }
    public float actualSpeed(){
        float magnitude=(float)Math.hypot(vx,vz);
        return engine<0?-magnitude:magnitude;
    }
}

