package com.daldon.gadgets;
import java.util.*;
public class TestWoodFamily {
    public static void main(String[] args){
        List<String> names=List.of("nordic_spruce","dark_oak","spruce","oak","birch");
        var a=WoodFamily.parse("furniture","dark_oak_chair",names);
        var b=WoodFamily.parse("furniture","birch_chair",names);
        var c=WoodFamily.parse("everycomp","fur/northernbiomes/nordic_spruce_chair",names);
        if(!a.species().equals("dark_oak")||!a.family().equals("chair")||!WoodFamily.matches(a,b,Set.of("furniture"),Set.of()))throw new AssertionError("wood furniture matching");
        if(!WoodFamily.matches(a,c,Set.of("furniture"),Set.of("everycomp/fur")))throw new AssertionError("Every Compat bridge");
        if(WoodFamily.matches(a,c,Set.of("furniture","another"),Set.of("everycomp/fur")))throw new AssertionError("ambiguous provider");
        var d=WoodFamily.parse("furniture","birch_table",names);
        if(WoodFamily.matches(a,d,Set.of("furniture"),Set.of()))throw new AssertionError("chair to table");
        var e=WoodFamily.parse("minecraft","oak_stairs",names);
        var f=WoodFamily.parse("northernbiomes","nordic_spruce_stairs",names);
        if(!WoodFamily.matches(e,f,Set.of("minecraft","northernbiomes"),Set.of()))throw new AssertionError("stairs cross mod");
        if(!"nordic_spruce".equals(WoodFamily.speciesFrom("stripped_nordic_spruce_log")))throw new AssertionError("species detection");
        if(!WoodFamily.searchMatches("nordic spruce","northernbiomes","nordic_spruce_log","Nordic Spruce Log"))throw new AssertionError("multiword search");
        if(!WoodFamily.searchMatches("@northern spruce","northernbiomes","nordic_spruce_log","Nordic Spruce Log"))throw new AssertionError("mod search");
        if(WoodFamily.searchMatches("birch","northernbiomes","nordic_spruce_log","Nordic Spruce Log"))throw new AssertionError("wrong variant search");
        System.out.println("PASS: longest wood name, matching furniture, Every Compat bridge, ambiguity, block type and cross-mod stairs");
    }
}
