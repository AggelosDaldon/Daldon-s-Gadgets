package com.daldon.gadgets;

import java.util.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.*;
import net.minecraftforge.registries.ForgeRegistries;

/** Built on the logical server when the menu first needs a list. No hard mod dependency. */
public final class WoodConverterIndex {
    private record Entry(Item item,ResourceLocation id,WoodFamily.Key key){}
    private final Map<Item,Entry> entries=new HashMap<>();
    private final Map<String,List<Entry>> families=new HashMap<>();
    private final List<Item> raw=new ArrayList<>(),stripped=new ArrayList<>(),planks=new ArrayList<>();
    private final Set<Item> logs=new HashSet<>(),strippedLogs=new HashSet<>(),plankItems=new HashSet<>();
    public WoodConverterIndex(){
        Set<String> names=new HashSet<>(List.of("oak","spruce","birch","jungle","acacia","dark_oak","mangrove","cherry","bamboo","crimson","warped"));
        for(Item item:ForgeRegistries.ITEMS.getValues()){
            ResourceLocation id=ForgeRegistries.ITEMS.getKey(item);
            if(id==null||!(item instanceof BlockItem))continue;
            ItemStack stack=new ItemStack(item);
            String leaf=id.getPath().substring(id.getPath().lastIndexOf('/')+1);
            boolean log=stack.is(ItemTags.LOGS)||leaf.matches("(stripped_)?[a-z0-9_]+_(log|wood|stem|hyphae)")||leaf.equals("bamboo_block")||leaf.equals("stripped_bamboo_block");
            boolean plank=stack.is(ItemTags.PLANKS)||leaf.endsWith("_planks");
            if(log||plank){
                String wood=WoodFamily.speciesFrom(id.getPath());if(wood!=null)names.add(wood);
                if(log){boolean strip=leaf.startsWith("stripped_");(strip?stripped:raw).add(item);(strip?strippedLogs:logs).add(item);}
                else{planks.add(item);plankItems.add(item);}
            }
        }
        List<String> ordered=new ArrayList<>(names);
        ordered.sort(Comparator.comparingInt(String::length).reversed().thenComparing(Comparator.naturalOrder()));
        for(Item item:ForgeRegistries.ITEMS.getValues()){
            ResourceLocation id=ForgeRegistries.ITEMS.getKey(item);
            if(id==null||item==Items.AIR||item.getMaxStackSize()==1&&item.canBeDepleted())continue;
            WoodFamily.Key key=WoodFamily.parse(id.getNamespace(),id.getPath(),ordered);
            if(key==null)continue;
            Entry e=new Entry(item,id,key);entries.put(item,e);
            families.computeIfAbsent(key.family(),ignored->new ArrayList<>()).add(e);
        }
    }
    public List<Item> options(ItemStack input){
        if(input.isEmpty()||input.hasTag())return List.of();
        Item item=input.getItem();List<Item> choices=new ArrayList<>();
        if(logs.contains(item))choices.addAll(raw);
        else if(strippedLogs.contains(item))choices.addAll(stripped);
        else if(plankItems.contains(item))choices.addAll(planks);
        else{
            Entry source=entries.get(item);
            if(source==null)return List.of();
            var group=families.getOrDefault(source.key.family(),List.of());
            Set<String> nativeProviders=new HashSet<>(),compatProviders=new HashSet<>();
            for(Entry e:group)(e.key.compat()?compatProviders:nativeProviders).add(e.key.provider());
            for(Entry e:group){
                if((item instanceof BlockItem)!=(e.item instanceof BlockItem))continue;
                if(WoodFamily.matches(source.key,e.key,nativeProviders,compatProviders))choices.add(e.item);
            }
        }
        choices.removeIf(i->i==item);
        choices.sort(Comparator.comparing(i->ForgeRegistries.ITEMS.getKey(i).toString()));
        return List.copyOf(new LinkedHashSet<>(choices));
    }
}
