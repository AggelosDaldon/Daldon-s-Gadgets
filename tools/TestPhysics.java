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
        if(yaw-start<65)throw new AssertionError("slow steering: "+(yaw-start));
        for(int i=0;i<8;i++){var n=p.tick(SnowmobilePhysics.SNOW,yaw,true,true,false,16);yaw+=n.yawChange();p.afterMove(n.x(),n.z(),false);}
        if(Math.abs(p.actualSpeed())>.02F)throw new AssertionError("brake skid: "+p.actualSpeed());
        System.out.println("PASS: faster acceleration, snow/ice caps, responsive steering, drift, reverse, braking, wall collision");
    }
}

