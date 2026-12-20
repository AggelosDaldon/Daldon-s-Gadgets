package com.daldon.gadgets;
public class TestTerrainPose {
    public static void main(String[] args){
        var flat=TerrainPose.solve(.125,.125,.125,.125,1.71,1.12,.56);
        if(flat.pitch()!=0||flat.roll()!=0||Math.abs(flat.height()-.125)>1e-5)throw new AssertionError("snow layer");
        var uphill=TerrainPose.solve(.5,.5,0,0,1.71,1.12,.56);
        if(uphill.pitch()<15||uphill.pitch()>18||uphill.roll()!=0)throw new AssertionError("uphill");
        var side=TerrainPose.solve(0,.35,0,.175,1.71,1.12,.56);
        if(side.roll()<15||side.roll()>19)throw new AssertionError("side gradient");
        if(!TerrainPose.isStepDown(.125)||!TerrainPose.isStepDown(1.0)||TerrainPose.isStepDown(1.1)||TerrainPose.isStepDown(Double.POSITIVE_INFINITY))throw new AssertionError("one-block contact vs cliff");
        float offset=TerrainPose.smoothOffset(0,10,9.5,0,.28F);
        if(Math.abs(offset-.22F)>1e-5)throw new AssertionError("world-space descending smoothing");
        System.out.println("PASS: snow layer support, uphill pitch, side roll");
    }
}

