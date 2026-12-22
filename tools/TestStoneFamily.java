package com.daldon.gadgets;
public class TestStoneFamily {
    public static void main(String[] args){
        for(String id:new String[]{"bedrock","obsidian","crying_obsidian","obsidian_stairs","ancient_debris","diamond_ore","deepslate_iron_ore","iron_block","reinforced_deepslate","end_stone","quartz_block","prismarine","infested_stone","compressed_cobblestone"}){
            if(StoneFamily.vanillaKind(id)!=null)throw new AssertionError("forbidden vanilla "+id);
        }
        for(String id:new String[]{"obsidian_bricks","polished_bedrock","ruby_ore","compressed_marble","dark_obsidian_slab"})if(!StoneFamily.forbidden(id))throw new AssertionError("forbidden mod name "+id);
        for(String id:new String[]{"granite","cobblestone","stone_bricks","calcite","tuff","blackstone","polished_deepslate","red_sandstone"})if(StoneFamily.vanillaKind(id)!=StoneFamily.Kind.BLOCK)throw new AssertionError("missing "+id);
        if(StoneFamily.vanillaKind("stone_brick_stairs")!=StoneFamily.Kind.STAIRS||StoneFamily.vanillaKind("andesite_slab")!=StoneFamily.Kind.SLAB||StoneFamily.vanillaKind("cobbled_deepslate_wall")!=StoneFamily.Kind.WALL)throw new AssertionError("shape");
        if(StoneFamily.compatible(StoneFamily.Kind.SLAB,StoneFamily.Kind.BLOCK)||StoneFamily.compatible(null,StoneFamily.Kind.BLOCK))throw new AssertionError("shape exploit");
        System.out.println("PASS: stone allowlist, forbidden materials and shape-preserving conversion");
    }
}
