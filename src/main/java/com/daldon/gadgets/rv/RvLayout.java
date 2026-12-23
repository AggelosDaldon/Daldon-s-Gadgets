package com.daldon.gadgets.rv;
import java.util.*;
import net.minecraft.world.phys.*;
/** All dimensions are local world-block coordinates; +Z is the front. */
public final class RvLayout {
 public static final double FLOOR=.87,ROOF=3.12,HALF=1.57,REAR=-3.56,FRONT=3.72;
 public static final double DOOR_MIN=-.86,DOOR_MAX=.46;
 public record Target(String name,AABB bounds){}
 public static final List<Target> TARGETS=List.of(
  new Target("door",new AABB(1.39,1.70,-1.04,1.70,2.10,-.86)),
  new Target("entry",new AABB(1.40,.88,DOOR_MIN,1.80,1.70,DOOR_MAX)),
  new Target("driver",new AABB(-1.22,1.0,1.78,-.15,2.0,2.54)),
  new Target("engine",new AABB(-1.05,1.75,2.78,-.67,2.03,3.00)),
  new Target("headlights",new AABB(-.64,1.75,2.78,-.30,2.03,3.00)),
  new Target("interior",new AABB(1.39,1.69,.55,1.57,2.07,.87)),
  new Target("cargo",new AABB(-1.43,.95,-.72,-.63,1.63,.69)),
  new Target("bed",new AABB(-1.44,.88,-3.38,.13,1.43,-1.62)),
  new Target("fridge",new AABB(.83,.88,-3.34,1.43,2.16,-2.62)));
 public static List<AABB> solids(boolean doorOpen){
  var a=new ArrayList<AABB>();
  a.add(new AABB(-HALF,.65,REAR,HALF,FLOOR,3.38));
  a.add(new AABB(-HALF,ROOF,REAR,HALF,3.29,3.30));
  a.add(new AABB(-HALF,FLOOR,REAR,-1.43,ROOF,3.30));
  a.add(new AABB(1.43,FLOOR,REAR,HALF,ROOF,DOOR_MIN));
  a.add(new AABB(1.43,FLOOR,DOOR_MAX,HALF,ROOF,3.30));
  if(!doorOpen)a.add(new AABB(1.43,FLOOR,DOOR_MIN,HALF,ROOF,DOOR_MAX));
  a.add(new AABB(-1.43,FLOOR,REAR,1.43,ROOF,-3.40));
  a.add(new AABB(-1.43,FLOOR,3.25,1.43,ROOF,3.43));
  a.add(new AABB(-1.44,FLOOR,-3.38,.13,1.31,-1.62));
  a.add(new AABB(-1.43,FLOOR,-.72,-.63,1.63,.69));
  a.add(new AABB(.83,FLOOR,-3.34,1.43,2.16,-2.62));
  a.add(new AABB(-1.40,FLOOR,1.78,-.15,1.39,2.54));
  a.add(new AABB(.31,FLOOR,1.78,1.35,1.39,2.54));
  a.add(new AABB(-1.36,FLOOR,2.83,1.36,1.85,3.25));
  a.add(new AABB(1.43,.39,DOOR_MIN,1.88,.50,DOOR_MAX));
  return a;
 }
}
