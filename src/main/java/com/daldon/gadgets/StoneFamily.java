package com.daldon.gadgets;

import java.util.*;

/** Fail closed: only enumerated vanilla decorative stone and selected modded stone families. */
public final class StoneFamily {
    private StoneFamily(){}
    public enum Kind { BLOCK, STAIRS, SLAB, WALL }
    private static final Set<String> VANILLA_BLOCKS=Set.of(
        "stone","cobblestone","mossy_cobblestone","smooth_stone","stone_bricks","mossy_stone_bricks",
        "cracked_stone_bricks","chiseled_stone_bricks","granite","polished_granite","diorite","polished_diorite",
        "andesite","polished_andesite","calcite","tuff","dripstone_block","deepslate","cobbled_deepslate",
        "polished_deepslate","deepslate_bricks","cracked_deepslate_bricks","deepslate_tiles","cracked_deepslate_tiles",
        "chiseled_deepslate","blackstone","polished_blackstone","polished_blackstone_bricks",
        "cracked_polished_blackstone_bricks","chiseled_polished_blackstone","basalt","smooth_basalt","polished_basalt",
        "sandstone","cut_sandstone","smooth_sandstone","chiseled_sandstone","red_sandstone",
        "cut_red_sandstone","smooth_red_sandstone","chiseled_red_sandstone");
    private static final Set<String> VANILLA_SHAPES=Set.of(
        "stone","cobblestone","mossy_cobblestone","smooth_stone","stone_brick","mossy_stone_brick",
        "granite","polished_granite","diorite","polished_diorite","andesite","polished_andesite",
        "cobbled_deepslate","polished_deepslate","deepslate_brick","deepslate_tile","blackstone",
        "polished_blackstone","polished_blackstone_brick","sandstone","cut_sandstone","smooth_sandstone",
        "red_sandstone","cut_red_sandstone","smooth_red_sandstone");
    private static final String[] DENIED={"bedrock","obsidian","ore","ancient_debris","debris","netherite","diamond",
        "emerald","gold","iron","copper","coal","lapis","redstone","quartz","amethyst","spawner","portal","budding",
        "reinforced","command","barrier","structure","jigsaw","storage","raw","infested","crystal","gem",
        "uranium","silver","lead","tin","zinc","nickel","platinum","osmium","ruby","sapphire","peridot","topaz",
        "void","prismarine","glowstone","end_stone","nether_brick","netherrack","bone","compressed","dense"};
    public static boolean forbidden(String path){
        String lower=path.toLowerCase(Locale.ROOT);
        // Substring for bedrock/obsidian even when a mod combines words.
        if(lower.contains("bedrock")||lower.contains("obsidian"))return true;
        String tokens="_"+lower.replace('/','_').replace('-','_')+"_";
        for(String bad:DENIED)if(tokens.contains("_"+bad+"_"))return true;
        return false;
    }
    public static Kind vanillaKind(String path){
        if(forbidden(path))return null;
        if(VANILLA_BLOCKS.contains(path))return Kind.BLOCK;
        Kind k=shapeKind(path);
        if(k!=null&&VANILLA_SHAPES.contains(shapeBase(path,k)))return k;
        return null;
    }
    public static Kind shapeKind(String path){
        if(path.endsWith("_stairs"))return Kind.STAIRS;
        if(path.endsWith("_slab"))return Kind.SLAB;
        if(path.endsWith("_wall"))return Kind.WALL;
        return null;
    }
    public static String shapeBase(String path,Kind k){
        String suffix="_"+k.name().toLowerCase(Locale.ROOT);
        return path.endsWith(suffix)?path.substring(0,path.length()-suffix.length()):path;
    }
    public static boolean compatible(Kind source,Kind target){return source!=null&&source==target;}
}
