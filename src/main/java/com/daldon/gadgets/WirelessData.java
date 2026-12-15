package com.daldon.gadgets;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.ForgeRegistries;
public final class WirelessData extends SavedData {
    public static final int RANGE=128, MAX_LINKS=64;
    private static final Map<ServerLevel,WirelessData> CACHE=new WeakHashMap<>();
    private final Map<BlockPos,LinkedHashSet<BlockPos>> links=new HashMap<>();
    private final Set<BlockPos> enabled=new HashSet<>();
    private final Map<BlockPos,Integer> power=new HashMap<>();
    public static WirelessData get(ServerLevel l) {
        return CACHE.computeIfAbsent(l,s->s.getDataStorage().computeIfAbsent(WirelessData::load,WirelessData::new,"daldonsgadgets_wireless"));
    }
    public static boolean powered(ServerLevel l,BlockPos target) {
        WirelessData d=CACHE.get(l); if(d==null) return false;
        return d.power.containsKey(target);
    }
    public record Link(BlockPos from,BlockPos to,boolean on) {}
    public static WirelessData load(CompoundTag t) {
        WirelessData d=new WirelessData(); ListTag list=t.getList("Switches",Tag.TAG_COMPOUND);
        for(int i=0;i<list.size();i++) {
            CompoundTag e=list.getCompound(i); BlockPos s=BlockPos.of(e.getLong("Switch"));
            LinkedHashSet<BlockPos> set=new LinkedHashSet<>(); for(long v:e.getLongArray("Targets")) if(set.size()<MAX_LINKS) set.add(BlockPos.of(v));
            if(!set.isEmpty()) {d.links.put(s,set); if(e.getBoolean("On")) {d.enabled.add(s);for(BlockPos p:set)d.change(p,1);}}
        } return d;
    }
    @Override public CompoundTag save(CompoundTag t) {
        ListTag list=new ListTag(); links.forEach((s,targets)->{CompoundTag e=new CompoundTag();e.putLong("Switch",s.asLong());e.putBoolean("On",enabled.contains(s));e.putLongArray("Targets",targets.stream().mapToLong(BlockPos::asLong).toArray());list.add(e);}); t.put("Switches",list);return t;
    }
    private void change(BlockPos p,int delta) { int n=power.getOrDefault(p,0)+delta; if(n<=0)power.remove(p);else power.put(p,n); }
    private void notifyTarget(ServerLevel l,BlockPos p) {
        if(!l.hasChunkAt(p))return;
        BlockState s=l.getBlockState(p); if(s.isAir())return;
        // Re-evaluate the receiving block and adjacent redstone consumers.
        l.neighborChanged(p,Gadgets.SWITCH.get(),p.below());
        l.updateNeighborsAt(p,s.getBlock());
    }
    public boolean toggleLink(ServerLevel l,BlockPos sw,BlockPos target,boolean on) {
        if(sw.equals(target)||sw.distSqr(target)>RANGE*RANGE)return false;
        LinkedHashSet<BlockPos> set=links.computeIfAbsent(sw,k->new LinkedHashSet<>());
        boolean active=enabled.contains(sw);
        if(set.contains(target)) {
            set.remove(target); if(active)change(target,-1);
            if(set.isEmpty()){links.remove(sw);enabled.remove(sw);}
        } else {
            if(set.size()>=MAX_LINKS)return false;
            if(on&&!active){enabled.add(sw);for(BlockPos p:set)change(p,1);}
            set.add(target);if(on)change(target,1);
        }
        setDirty();notifyTarget(l,target);return true;
    }
    public boolean linked(BlockPos sw,BlockPos p) {return links.getOrDefault(sw,new LinkedHashSet<>()).contains(p);}
    public void setOn(ServerLevel l,BlockPos sw,boolean on) {
        Set<BlockPos> targets=links.get(sw); if(targets==null||targets.isEmpty())return;
        if(on==enabled.contains(sw))return;
        if(on)enabled.add(sw);else enabled.remove(sw);
        for(BlockPos p:targets)change(p,on?1:-1);
        setDirty();for(BlockPos p:targets)notifyTarget(l,p);
    }
    public void remove(ServerLevel l,BlockPos sw) {
        Set<BlockPos> set=links.remove(sw);boolean on=enabled.remove(sw);
        if(set==null)return;
        if(on)for(BlockPos p:set)change(p,-1);
        setDirty(); for(BlockPos p:set)notifyTarget(l,p);
    }
    public void removeTarget(ServerLevel l,BlockPos target) {
        if(!power.containsKey(target)&&links.values().stream().noneMatch(s->s.contains(target)))return;
        Iterator<Map.Entry<BlockPos,LinkedHashSet<BlockPos>>> it=links.entrySet().iterator();
        while(it.hasNext()){var e=it.next();if(e.getValue().remove(target)&&enabled.contains(e.getKey()))change(target,-1);if(e.getValue().isEmpty()){enabled.remove(e.getKey());it.remove();}}
        setDirty();
    }
    public List<Link> nearby(BlockPos center) {
        List<Link> result=new ArrayList<>(); double radius=RANGE*RANGE;
        for(var e:links.entrySet()) for(BlockPos p:e.getValue()) {
            if(e.getKey().distSqr(center)<=radius||p.distSqr(center)<=radius)result.add(new Link(e.getKey(),p,enabled.contains(e.getKey())));
            if(result.size()>=512)return result;
        }return result;
    }
}
