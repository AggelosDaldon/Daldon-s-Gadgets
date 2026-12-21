package com.daldon.gadgets;

/**
 * Snow-oriented adaptation of the acceleration, steering, and grip interpolation
 * approach of Automobility 1.20 by FoundationGames (MIT).
 * See META-INF/licenses/Automobility-MIT.txt.
 * No Automobility dependency; this class is independent of the Minecraft runtime.
 */
public final class SnowmobilePhysics {
    public record Surface(float topSpeed, float grip, float rollingDrag) {}
    public static final Surface SNOW = new Surface(1.42F,0.96F,0.060F);
    public static final Surface ICE = new Surface(1.62F,0.70F,0.035F);
    public static final Surface LAND = new Surface(0.88F,0.98F,0.068F);
    public record Motion(double x,double z,float yawChange,float steering,boolean drifting) {}
    private float engine, steering, angular, boost, boostPower;
    private double vx,vz;
    private int driftDirection,driftCharge,boostTicks;
    private boolean drifting,driftConsumed;

    public float engineSpeed(){return engine;}
    public float steering(){return steering;}
    public boolean drifting(){return drifting;}
    public int driftCharge(){return driftCharge;}
    public boolean boosting(){return boostTicks>0||boost>0.01F;}
    public void stop(){
        engine=steering=angular=boost=boostPower=0;vx=vz=0;driftDirection=driftCharge=boostTicks=0;drifting=driftConsumed=false;
    }
    private static float clamp(float a,float lo,float hi){return Math.max(lo,Math.min(hi,a));}
    private static float approach(float a,float target,float step){return a<target?Math.min(target,a+step):Math.max(target,a-step);}
    // Automobility's inverse-speed acceleration curve, scaled for tracked snow vehicles.
    private static float acceleration(float speed,float cap){
        // Strong low-speed torque and a gradual taper near the speed limit.
        return 0.068F+0.125F/(1F+3.5F*Math.max(0,speed)/cap);
    }

    public Motion tick(Surface surface, float yaw, boolean ground, boolean powered, boolean water, int keys){
        boolean throttle=powered&&(keys&1)!=0, reverse=powered&&(keys&2)!=0;
        int direction=powered?((keys&8)!=0?1:0)-((keys&4)!=0?1:0):0;
        boolean space=powered&&(keys&16)!=0;
        steering=approach(steering,direction,0.54F);
        // Automobility-style charged drift: retain the initial direction,
        // countersteer to widen the arc, and release Space to consume charge.
        if(!space)driftConsumed=false;
        if(ground&&space&&!driftConsumed&&!reverse&&direction!=0&&engine>0.40F){
            drifting=true;driftConsumed=true;driftDirection=direction;driftCharge=0;engine*=0.972F;
        }
        if(drifting){
            if(!powered||reverse||engine<0.33F||water){drifting=false;driftCharge=0;}
            else if(!space){
                drifting=false;
                if(driftCharge>=115){boostTicks=38;boostPower=0.38F;}
                else if(driftCharge>=70){boostTicks=21;boostPower=0.30F;}
                else if(driftCharge>=35){boostTicks=9;boostPower=0.23F;}
                driftCharge=0;
            }else if(ground){driftCharge=Math.min(115,driftCharge+(direction==driftDirection?2:1));}
        }
        if(!powered||water||reverse){boostTicks=0;boost=boostPower=0;}
        if(boostTicks>0){boostTicks--;boost=approach(boost,boostPower,0.09F);}
        else boost=approach(boost,0,0.09F);
        float grip=surface.grip();
        boolean brake=reverse;
        float cap=surface.topSpeed();
        if(ground){
            if(water)engine=approach(engine,0,0.12F);
            else if(reverse)engine=approach(engine,-cap*0.39F,engine>0?0.24F:0.078F);
            else if(throttle){
                if(engine<0)engine=approach(engine,0,0.20F);
                else{
                    float speedFactor=engine>cap*0.85F?0.84F:1F;
                    float curveFactor=drifting?(direction==driftDirection?0.42F:0.86F):1F;
                    engine=Math.min(cap,engine+acceleration(engine,cap)*speedFactor*curveFactor*(0.55F+0.45F*grip));
                }
            }else engine=approach(engine,0,surface.rollingDrag());
            if(engine>cap)engine=approach(engine,cap,0.085F);
            if(engine<-cap*0.39F)engine=approach(engine,-cap*0.39F,0.085F);
            float signedDirection=engine<0?-1F:1F;
            float speedRatio=clamp(Math.abs(engine)/cap,0,1);
            // Tight low-speed steering, with a controlled limit at top speed.
            float steerTarget=steering*(9.6F-2.6F*speedRatio)*signedDirection;
            if(drifting)steerTarget=driftDirection*(1.5F+2.5F*(1F+steering*driftDirection));
            if(Math.abs(engine)<0.012F)steerTarget=0;
            else steerTarget*=Math.min(1F,Math.abs(engine)/0.12F);
            float angularResponse=0.65F+0.35F*grip;
            angular=approach(angular,steerTarget,4.5F*angularResponse);
        }else angular*=0.86F;

        // Direction of travel and chassis heading are separate; blend old momentum with track force.
        if(ground){
            float slip=drifting?-driftDirection*Math.min(driftCharge*6F,43F-steering*driftDirection*12F):steering*2F;
            double angle=Math.toRadians(yaw+angular+slip);
            float propulsion=engine+(engine>0.01F?boost:0F);
            if(water)propulsion*=0.25F;
            double targetX=-Math.sin(angle)*propulsion,targetZ=Math.cos(angle)*propulsion;
            float blend=drifting?grip*0.48F:Math.max(grip,0.83F);
            if(brake||!powered||(!throttle&&!reverse&&!drifting))blend=Math.max(blend,0.95F);
            vx=targetX*blend+vx*(1F-blend);vz=targetZ*blend+vz*(1F-blend);
        }else{double damping=brake||!powered?0.85:0.98;vx*=damping;vz*=damping;}
        if(Math.hypot(vx,vz)<0.002&&Math.abs(engine)<0.002){vx=0;vz=0;}
        return new Motion(vx,vz,angular,steering,drifting);
    }
    /** Keep actual collision-resolved movement instead of storing a velocity through a wall. */
    public void afterMove(double dx,double dz,boolean hitWall){
        vx=dx;vz=dz;
        if(hitWall){engine*=0.36F;boost=boostPower=0;boostTicks=0;drifting=false;driftCharge=0;vx*=0.2;vz*=0.2;angular*=0.25F;}
    }
    public float actualSpeed(){
        float magnitude=(float)Math.hypot(vx,vz);
        return engine<0?-magnitude:magnitude;
    }
}

