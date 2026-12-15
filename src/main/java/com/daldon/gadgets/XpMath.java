package com.daldon.gadgets;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

public final class XpMath {
    private XpMath(){}
    public static final int MAX_PLAYER_XP=Integer.MAX_VALUE;
    public static long base(int level){
        long l=level;
        if(l<=16)return l*l+6*l;
        if(l<=31)return (5*l*l-81*l+720)/2;
        return (9*l*l-325*l+4440)/2;
    }
    public static int next(int level){return level>=31?112+(level-31)*9:level>=16?37+(level-16)*5:7+level*2;}
    // Read the level and progress rather than totalExperience: vanilla totalExperience
    // can remain stale after enchanting or commands that change levels.
    public static long points(Player p){
        int l=Math.max(0,p.experienceLevel);
        if(l>100000)return (long)MAX_PLAYER_XP+1;
        int n=next(l);
        return base(l)+Math.max(0,Math.min(n-1,Math.round(p.experienceProgress*n)));
    }
    public static int levelFor(long points){
        int lo=0,hi=100000;
        while(lo<hi){int m=(lo+hi+1)/2;if(base(m)<=points)lo=m;else hi=m-1;}
        return lo;
    }
    // Preserve proportional progress, while banking only the exact raw XP delta.
    public static long levelTransfer(long held,int levels,boolean deposit){
        if(held<0||held>MAX_PLAYER_XP||levels<=0||levels>100000)return -1;
        int from=levelFor(held),to=deposit?from-levels:from+levels;
        if(to<0||to>100000)return -1;
        long target=base(to)+(held-base(from))*next(to)/next(from);
        if(target<0||target>MAX_PLAYER_XP)return -1;
        return deposit?held-target:target-held;
    }
    public static void setPoints(ServerPlayer p,long points){
        if(points<0||points>MAX_PLAYER_XP)throw new IllegalArgumentException("XP outside supported player range");
        int l=levelFor(points),fraction=(int)(points-base(l));
        p.setExperienceLevels(l);p.setExperiencePoints(fraction);p.totalExperience=(int)points;
    }
}
