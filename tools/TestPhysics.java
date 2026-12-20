package com.daldon.gadgets;
public class TestPhysics {
    public static void main(String[] args) {
        SnowmobilePhysics p=new SnowmobilePhysics();
        float yaw=0;
        for(int i=0;i<180;i++){var m=p.tick(SnowmobilePhysics.SNOW,yaw,true,true,false,1);yaw+=m.yawChange();p.afterMove(m.x(),m.z(),false);}
        if(p.actualSpeed()<0.50||p.actualSpeed()>0.56)throw new AssertionError("snow top speed "+p.actualSpeed());
        float startYaw=yaw;
        for(int i=0;i<15;i++){var m=p.tick(SnowmobilePhysics.SNOW,yaw,true,true,false,1|8|16);yaw+=m.yawChange();p.afterMove(m.x(),m.z(),false);}
        if(!p.drifting()||yaw<=startYaw)throw new AssertionError("drift");
        for(int i=0;i<25;i++){var m=p.tick(SnowmobilePhysics.SNOW,yaw,true,true,false,2);yaw+=m.yawChange();p.afterMove(m.x(),m.z(),false);}
        if(p.actualSpeed()>=0)throw new AssertionError("reverse");
        p.stop();
        for(int i=0;i<180;i++){var m=p.tick(SnowmobilePhysics.ICE,0,true,true,false,1);p.afterMove(m.x(),m.z(),false);}
        if(p.actualSpeed()<0.63||p.actualSpeed()>0.70)throw new AssertionError("ice top speed "+p.actualSpeed());
        var m=p.tick(SnowmobilePhysics.ICE,0,true,true,false,1);
        p.afterMove(0,0,true);
        if(p.actualSpeed()!=0)throw new AssertionError("collision");
        System.out.println("PASS: acceleration, snow/ice caps, drift/steering, reverse, wall collision");
    }
}
