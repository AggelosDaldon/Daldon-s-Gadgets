package com.daldon.gadgets;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.Vec3;

public final class CableRoute extends SavedData {
    public static final int MAX_NODES=32, MAX_SPAN=64;
    public record Node(BlockPos pos, boolean station) {
        public Vec3 anchor(){return Vec3.atCenterOf(pos);}
        public Vec3 floor(){return anchor().add(0,-3.375,0);}
    }
    public static class Line {
        public UUID id, cabin;
        public List<Node> nodes;
        public BlockPos last;
        public int request=-1, requestTicks=0;
        Line(UUID id,List<Node> nodes){this.id=id;this.nodes=List.copyOf(nodes);last=nodes.get(0).pos();}
        public CompoundTag save(){
            CompoundTag t=new CompoundTag();t.putUUID("Id",id);
            if(cabin!=null)t.putUUID("Cabin",cabin);
            t.putLong("Last",last.asLong());t.put("Nodes",encode(nodes));return t;
        }
    }
    final Map<UUID,Line> lines=new HashMap<>();
    public static CableRoute get(ServerLevel l){return l.getDataStorage().computeIfAbsent(CableRoute::load,CableRoute::new,"daldons_cable_routes");}
    public static ListTag encode(List<Node> nodes){
        ListTag list=new ListTag();
        for(Node n:nodes){CompoundTag p=new CompoundTag();p.putLong("P",n.pos.asLong());p.putBoolean("Station",n.station);list.add(p);}
        return list;
    }
    public static List<Node> decode(ListTag list){
        List<Node> nodes=new ArrayList<>();for(int i=0;i<Math.min(MAX_NODES,list.size());i++){CompoundTag p=list.getCompound(i);nodes.add(new Node(BlockPos.of(p.getLong("P")),p.getBoolean("Station")));}return nodes;
    }
    static CableRoute load(CompoundTag t){
        CableRoute d=new CableRoute();ListTag ls=t.getList("Lines",10);
        for(int i=0;i<ls.size();i++){CompoundTag q=ls.getCompound(i);List<Node> n=decode(q.getList("Nodes",10));if(n.size()<2||!q.hasUUID("Id"))continue;Line l=new Line(q.getUUID("Id"),n);if(q.hasUUID("Cabin"))l.cabin=q.getUUID("Cabin");l.last=BlockPos.of(q.getLong("Last"));d.lines.put(l.id,l);}return d;
    }
    @Override public CompoundTag save(CompoundTag t){ListTag list=new ListTag();for(Line l:lines.values())list.add(l.save());t.put("Lines",list);return t;}
    public Line find(UUID id){return lines.get(id);}
    public void add(Line line){lines.put(line.id,line);setDirty();}
    public void remove(UUID id){lines.remove(id);setDirty();}
}
