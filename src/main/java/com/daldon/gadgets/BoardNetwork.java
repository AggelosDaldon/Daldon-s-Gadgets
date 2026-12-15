package com.daldon.gadgets;

import java.util.*;
import java.util.function.Supplier;
import net.minecraft.core.*;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.*;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.*;
import net.minecraftforge.network.simple.SimpleChannel;

public final class BoardNetwork {
    private static final String VERSION="5";
    private static final int MAX_PANELS=32;
    public static final SimpleChannel CHANNEL=NetworkRegistry.newSimpleChannel(new ResourceLocation(Gadgets.ID,"board"),()->VERSION,VERSION::equals,VERSION::equals);
    public record Entry(BlockPos panel,Note note) {}
    public record Snapshot(BlockPos anchor,boolean open,int panels,List<Entry> entries) {}
    // 0 refresh, 1 create, 2 edit, 3 delete
    public record Action(BlockPos anchor,BlockPos panel,UUID id,int kind,String title,String body,int color) {}
    public static void init() {
        WirelessNetwork.register(CHANNEL);
        XpBankNetwork.register(CHANNEL);
        CHANNEL.registerMessage(0,Action.class,BoardNetwork::writeAction,BoardNetwork::readAction,BoardNetwork::action,Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(1,Snapshot.class,BoardNetwork::writeSnapshot,BoardNetwork::readSnapshot,BoardNetwork::snapshot,Optional.of(NetworkDirection.PLAY_TO_CLIENT));
    }
    private static void writeAction(Action a,FriendlyByteBuf b) { b.writeBlockPos(a.anchor()); b.writeBlockPos(a.panel()); b.writeUUID(a.id()); b.writeVarInt(a.kind()); b.writeUtf(a.title(),Note.MAX_TITLE); b.writeUtf(a.body(),Note.MAX_BODY); b.writeVarInt(a.color()); }
    private static Action readAction(FriendlyByteBuf b) { return new Action(b.readBlockPos(),b.readBlockPos(),b.readUUID(),b.readVarInt(),b.readUtf(Note.MAX_TITLE),b.readUtf(Note.MAX_BODY),b.readVarInt()); }
    private static void writeSnapshot(Snapshot s,FriendlyByteBuf b) { b.writeBlockPos(s.anchor()); b.writeBoolean(s.open()); b.writeVarInt(s.panels()); b.writeVarInt(s.entries().size()); for(Entry e:s.entries()) { b.writeBlockPos(e.panel()); e.note().encode(b); } }
    private static Snapshot readSnapshot(FriendlyByteBuf b) {
        BlockPos p=b.readBlockPos(); boolean open=b.readBoolean(); int panels=b.readVarInt(), count=b.readVarInt();
        if(panels<0||panels>MAX_PANELS||count<0||count>MAX_PANELS*Note.SLOTS) throw new IllegalArgumentException("Invalid board snapshot");
        List<Entry> list=new ArrayList<>(count); for(int i=0;i<count;i++) list.add(new Entry(b.readBlockPos(),Note.decode(b))); return new Snapshot(p,open,panels,list);
    }
    private static List<BoardEntity> connected(ServerLevel l,BlockPos start) {
        List<BoardEntity> boards=new ArrayList<>(); if(!l.hasChunkAt(start)||!(l.getBlockEntity(start) instanceof BoardEntity root)) return boards;
        Direction f=root.getBlockState().getValue(NoticeBoardBlock.FACING);
        Set<BlockPos> visited=new HashSet<>(); ArrayDeque<BlockPos> queue=new ArrayDeque<>(); queue.add(start); visited.add(start);
        while(!queue.isEmpty()&&boards.size()<MAX_PANELS) {
            BlockPos p=queue.removeFirst(); if(!l.hasChunkAt(p)||!(l.getBlockEntity(p) instanceof BoardEntity board)||board.getBlockState().getValue(NoticeBoardBlock.FACING)!=f) continue;
            boards.add(board); for(Direction d:NoticeBoardBlock.edges(f)) { BlockPos n=p.relative(d); if(visited.add(n)) queue.addLast(n); }
        }
        return boards;
    }
    private static boolean near(ServerPlayer p,BlockPos anchor) { return p.distanceToSqr(Vec3.atCenterOf(anchor))<=64 && p.serverLevel().hasChunkAt(anchor); }
    public static void sendSnapshot(ServerPlayer p,BlockPos anchor,boolean open) {
        if(!near(p,anchor)) return;
        List<BoardEntity> boards=connected(p.serverLevel(),anchor); List<Entry> entries=new ArrayList<>();
        for(BoardEntity b:boards) for(Note n:b.notes()) entries.add(new Entry(b.getBlockPos(),n));
        entries.sort(Comparator.comparingLong((Entry e)->e.note().created()).reversed().thenComparing(e->e.note().id()));
        CHANNEL.send(PacketDistributor.PLAYER.with(()->p),new Snapshot(anchor,open,boards.size(),entries));
    }
    private static void action(Action a,Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context c=supplier.get(); c.enqueueWork(()->{
            ServerPlayer p=c.getSender(); if(p==null||!near(p,a.anchor())||a.kind()<0||a.kind()>3) return;
            if(a.kind()!=0&&!p.isSpectator()&&p.mayBuild()) {
                List<BoardEntity> boards=connected(p.serverLevel(),a.anchor());
                String title=a.title().strip(); boolean ok=false;
                if(a.kind()==1&&!title.isEmpty()) {
                    for(BoardEntity b:boards) if(b.hasRoom()&&b.add(title,a.body(),a.color())) { ok=true; break; }
                } else if(a.kind()==2||a.kind()==3) {
                    for(BoardEntity b:boards) if(b.getBlockPos().equals(a.panel())) { ok=a.kind()==3?b.delete(a.id()):!title.isEmpty()&&b.edit(a.id(),title,a.body(),a.color()); break; }
                }
                if(!ok) p.displayClientMessage(Component.translatable("gui.daldonsgadgets.failed"),true);
            }
            sendSnapshot(p,a.anchor(),false);
        }); c.setPacketHandled(true);
    }
    private static void snapshot(Snapshot s,Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context c=supplier.get(); c.enqueueWork(()->DistExecutor.unsafeRunWhenOn(Dist.CLIENT,()->()->com.daldon.gadgets.client.BoardClient.receive(s))); c.setPacketHandled(true);
    }
}
