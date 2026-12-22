package com.daldon.gadgets;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.*;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.registries.ForgeRegistries;

/** Conservative stone allowlist and explicit opt-in tags, never an unrestricted block exchange. */
public final class StoneConverterIndex {
    private final Map<Item,StoneFamily.Kind> kinds=new HashMap<>();
    private final Map<StoneFamily.Kind,List<Item>> groups=new EnumMap<>(StoneFamily.Kind.class);
    private static boolean tagged(ItemStack stack,BlockState state,String namespace,String path){
        ResourceLocation id=new ResourceLocation(namespace,path);
        return stack.is(TagKey.create(Registries.ITEM,id))||state.is(TagKey.create(Registries.BLOCK,id));
    }
    private static boolean safe(Item item){
        if(!(item instanceof BlockItem bi))return false;
        ResourceLocation id=ForgeRegistries.ITEMS.getKey(item);
        if(id==null||StoneFamily.forbidden(id.getPath()))return false;
        Block block=bi.getBlock();BlockState state=block.defaultBlockState();
        if(block instanceof EntityBlock||block instanceof DropExperienceBlock||state.hasBlockEntity())return false;
        ItemStack stack=new ItemStack(item);
        if(tagged(stack,state,"forge","ores")||tagged(stack,state,"forge","storage_blocks")
            ||tagged(stack,state,"forge","obsidian")||tagged(stack,state,Gadgets.ID,"stone_converter/blacklist"))return false;
        try{
            float hardness=state.getDestroySpeed(EmptyBlockGetter.INSTANCE,BlockPos.ZERO);
            return Float.isFinite(hardness)&&hardness>=0&&hardness<=5F
                    &&Float.isFinite(block.getExplosionResistance())&&block.getExplosionResistance()<=15F;
        }catch(RuntimeException ex){return false;}
    }
    private static StoneFamily.Kind physicalKind(Block block){
        if(block instanceof StairBlock)return StoneFamily.Kind.STAIRS;
        if(block instanceof SlabBlock)return StoneFamily.Kind.SLAB;
        if(block instanceof WallBlock)return StoneFamily.Kind.WALL;
        return StoneFamily.Kind.BLOCK;
    }
    private static boolean explicit(Item item,StoneFamily.Kind k){
        BlockState state=((BlockItem)item).getBlock().defaultBlockState();
        return tagged(new ItemStack(item),state,Gadgets.ID,"stone_converter/"+k.name().toLowerCase(Locale.ROOT));
    }
    public StoneConverterIndex(){
        // First discover the set of trustworthy solid stone materials.
        for(Item item:ForgeRegistries.ITEMS.getValues()){
            if(!(item instanceof BlockItem bi))continue;
            ResourceLocation id=ForgeRegistries.ITEMS.getKey(item);
            if(id==null||!safe(item)||physicalKind(bi.getBlock())!=StoneFamily.Kind.BLOCK)continue;
            boolean allowed=id.getNamespace().equals("minecraft")?StoneFamily.vanillaKind(id.getPath())==StoneFamily.Kind.BLOCK:
                tagged(new ItemStack(item),bi.getBlock().defaultBlockState(),"forge","stone")||explicit(item,StoneFamily.Kind.BLOCK);
            if(allowed)put(item,StoneFamily.Kind.BLOCK);
        }
        // Shapes must be the same form and belong to an allowed stone material.
        for(Item item:ForgeRegistries.ITEMS.getValues()){
            if(!(item instanceof BlockItem bi))continue;
            ResourceLocation id=ForgeRegistries.ITEMS.getKey(item);
            if(id==null||!safe(item))continue;
            StoneFamily.Kind k=physicalKind(bi.getBlock());
            if(k==StoneFamily.Kind.BLOCK)continue;
            if(id.getNamespace().equals("minecraft")){
                if(StoneFamily.vanillaKind(id.getPath())==k)put(item,k);
                continue;
            }
            if(explicit(item,k)){put(item,k);continue;}
            if(StoneFamily.shapeKind(id.getPath())!=k)continue;
            String base=StoneFamily.shapeBase(id.getPath(),k);
            Item material=ForgeRegistries.ITEMS.getValue(new ResourceLocation(id.getNamespace(),base));
            if(material!=null&&kinds.get(material)==StoneFamily.Kind.BLOCK)put(item,k);
            else{
                Item plural=ForgeRegistries.ITEMS.getValue(new ResourceLocation(id.getNamespace(),base+"s"));
                if(plural!=null&&kinds.get(plural)==StoneFamily.Kind.BLOCK)put(item,k);
            }
        }
        for(var group:groups.values())group.sort(Comparator.comparing(i->ForgeRegistries.ITEMS.getKey(i).toString()));
    }
    private void put(Item item,StoneFamily.Kind k){kinds.put(item,k);groups.computeIfAbsent(k,ignored->new ArrayList<>()).add(item);}
    public List<Item> options(ItemStack input){
        if(input.isEmpty()||input.hasTag()||!safe(input.getItem()))return List.of();
        StoneFamily.Kind k=kinds.get(input.getItem());
        if(k==null)return List.of();
        return groups.getOrDefault(k,List.of()).stream().filter(i->i!=input.getItem()&&safe(i)).toList();
    }
    public boolean permits(ItemStack input,Item target){
        return !input.isEmpty()&&!input.hasTag()&&input.getItem()!=target&&safe(input.getItem())&&safe(target)
                &&StoneFamily.compatible(kinds.get(input.getItem()),kinds.get(target));
    }
}
