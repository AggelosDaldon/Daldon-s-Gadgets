package com.daldon.gadgets;

import java.util.*;

/** Registry-name matching; independent of Minecraft so it can be regression tested. */
public final class WoodFamily {
    private WoodFamily(){}
    public record Key(String provider,String family,String species,boolean compat){}
    public static String speciesFrom(String path){
        String leaf=path.substring(path.lastIndexOf('/')+1);
        if(leaf.startsWith("stripped_"))leaf=leaf.substring(9);
        for(String suffix:new String[]{"_planks","_log","_wood","_stem","_hyphae","_block"}){
            if(leaf.endsWith(suffix)&&leaf.length()>suffix.length())return leaf.substring(0,leaf.length()-suffix.length());
        }
        return null;
    }
    public static Key parse(String namespace,String path,List<String> species){
        String[] parts=path.split("/");
        String leaf=parts[parts.length-1];
        boolean compat=namespace.equals("everycomp")&&parts.length>=3;
        String provider=compat?"everycomp/"+parts[0]:namespace;
        String chosen=null;int at=-1;
        for(String wood:species){
            int index=leaf.indexOf(wood);
            while(index>=0){
                int end=index+wood.length();
                if((index==0||leaf.charAt(index-1)=='_')&&(end==leaf.length()||leaf.charAt(end)=='_')){
                    chosen=wood;at=index;break;
                }
                index=leaf.indexOf(wood,index+1);
            }
            if(chosen!=null)break;
        }
        if(chosen==null)return null;
        String prefix=leaf.substring(0,at),suffix=leaf.substring(at+chosen.length());
        String family=(prefix+"_"+suffix).replaceAll("_+","_").replaceAll("^_|_$","");
        if(family.isEmpty())return null;
        // Preserve subfolders for ordinary mods; Every Compat's source wood
        // namespace is intentionally omitted from the family.
        if(!compat&&parts.length>1)family=String.join("/",Arrays.copyOf(parts,parts.length-1))+"/"+family;
        else if(compat&&parts.length>3)family=String.join("/",Arrays.copyOfRange(parts,2,parts.length-1))+"/"+family;
        return new Key(provider,family,chosen,compat);
    }
    // Match every search word against display name, registry path or mod ID;
    // underscores are equivalent to spaces, and @mod filters by namespace.
    public static boolean searchMatches(String query,String namespace,String path,String displayName){
        String q=query.strip().toLowerCase(Locale.ROOT);
        if(q.isEmpty())return true;
        String id=(namespace+":"+path).toLowerCase(Locale.ROOT);
        String searchable=(id+" "+displayName.toLowerCase(Locale.ROOT)).replace('_',' ').replace('/',' ');
        for(String word:q.split("\s+")){
            if(word.startsWith("@")){
                if(!namespace.toLowerCase(Locale.ROOT).contains(word.substring(1).replace(' ','_')))return false;
            }else if(!searchable.contains(word.replace('_',' '))&&!id.contains(word))return false;
        }
        return true;
    }
    public static boolean standard(String family){
        return Set.of("planks","stairs","slab","fence","fence_gate","door","trapdoor","button",
                "pressure_plate","sign","hanging_sign","boat","chest_boat").contains(family);
    }
    public static boolean matches(Key a,Key b,Set<String> nativeProviders,Set<String> compatProviders){
        if(!a.family.equals(b.family)||a.species.equals(b.species))return false;
        if(a.provider.equals(b.provider))return true;
        if(standard(a.family)&&!a.compat&&!b.compat)return true;
        // A unique native furniture family can be bridged to a unique
        // Every Compat module; never mix similarly named furniture from
        // several unrelated mods.
        return a.compat!=b.compat&&nativeProviders.size()==1&&compatProviders.size()==1;
    }
}
