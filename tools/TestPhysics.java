package com.daldon.gadgets;
public class TestPhysics {
    public static void main(String[] args) {
        SnowmobilePhysics p=new SnowmobilePhysics();
        float yaw=0;
        for(int i=0;i<40;i++){var m=p.tick(SnowmobilePhysics.SNOW,yaw,true,true,false,1);yaw+=m.yawChange();p.afterMove(m.x(),m.z(),false);}
        if(p.actualSpeed()<1.39||p.actualSpeed()>1.43)throw new AssertionError("snow top speed "+p.actualSpeed());
        float startYaw=yaw;
        for(int i=0;i<15;i++){var m=p.tick(SnowmobilePhysics.SNOW,yaw,true,true,false,1|8|16);yaw+=m.yawChange();p.afterMove(m.x(),m.z(),false);}
        if(!p.drifting()||yaw<=startYaw)throw new AssertionError("drift");
        for(int i=0;i<40;i++){var m=p.tick(SnowmobilePhysics.SNOW,yaw,true,true,false,2);yaw+=m.yawChange();p.afterMove(m.x(),m.z(),false);}
        if(p.actualSpeed()>=0)throw new AssertionError("reverse");
        p.stop();
        for(int i=0;i<40;i++){var m=p.tick(SnowmobilePhysics.ICE,0,true,true,false,1);p.afterMove(m.x(),m.z(),false);}
        if(p.actualSpeed()<1.59||p.actualSpeed()>1.63)throw new AssertionError("ice top speed "+p.actualSpeed());
        var m=p.tick(SnowmobilePhysics.ICE,0,true,true,false,1);
        p.afterMove(0,0,true);
        if(p.actualSpeed()!=0)throw new AssertionError("collision");
        p.stop();
        yaw=0;
        for(int i=0;i<20;i++){var n=p.tick(SnowmobilePhysics.SNOW,yaw,true,true,false,1);yaw+=n.yawChange();p.afterMove(n.x(),n.z(),false);}
        if(p.actualSpeed()<1.30F)throw new AssertionError("slow acceleration: "+p.actualSpeed());
        float start=yaw;
        for(int i=0;i<10;i++){var n=p.tick(SnowmobilePhysics.SNOW,yaw,true,true,false,1|8);yaw+=n.yawChange();p.afterMove(n.x(),n.z(),false);}
        if(yaw-start<49||yaw-start>74)throw new AssertionError("slow steering: "+(yaw-start));
        for(int i=0;i<6;i++){var n=p.tick(SnowmobilePhysics.SNOW,yaw,true,true,false,2);yaw+=n.yawChange();p.afterMove(n.x(),n.z(),false);}
        if(Math.abs(p.actualSpeed())>.12F)throw new AssertionError("brake skid: "+p.actualSpeed());
        // Long, held drift charges to the final tier, countersteering widens the arc.
        p.stop();yaw=0;
        for(int i=0;i<30;i++){var n=p.tick(SnowmobilePhysics.SNOW,yaw,true,true,false,1);yaw+=n.yawChange();p.afterMove(n.x(),n.z(),false);}
        for(int i=0;i<63;i++){var n=p.tick(SnowmobilePhysics.SNOW,yaw,true,true,false,1|8|16);yaw+=n.yawChange();p.afterMove(n.x(),n.z(),false);}
        if(!p.drifting()||p.driftCharge()!=115)throw new AssertionError("turbo charge "+p.driftCharge());
        var n=p.tick(SnowmobilePhysics.SNOW,yaw,true,true,false,1);
        p.afterMove(n.x(),n.z(),false);
        if(p.drifting()||!p.boosting()||p.driftCharge()!=0)throw new AssertionError("release boost");
        p.stop();yaw=0;
        for(int i=0;i<20;i++){n=p.tick(SnowmobilePhysics.SNOW,yaw,true,true,false,1);yaw+=n.yawChange();p.afterMove(n.x(),n.z(),false);}
        n=p.tick(SnowmobilePhysics.SNOW,yaw,true,true,false,1|16);
        p.afterMove(n.x(),n.z(),false);
        if(p.drifting()||p.actualSpeed()<1.30F)throw new AssertionError("Space alone must not brake");
        System.out.println("PASS: faster acceleration, snow/ice caps, responsive steering, drift, reverse, braking, wall collision");
    }
}

