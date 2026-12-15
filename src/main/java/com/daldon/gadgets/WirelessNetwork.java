package com.daldon.gadgets;
import java.util.*;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.*;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.*;
import net.minecraftforge.network.simple.SimpleChannel;
@Mod.EventBusSubscriber(modid=Gadgets.ID)
public final class WirelessNetwork {
    public record Snapshot(List<WirelessData.Link> links){}
    public static void register(SimpleChannel c){c.registerMessage(2,Snapshot.class,WirelessNetwork::encode,WirelessNetwork::decode,WirelessNetwork::receive,Optional.of(NetworkDirection.PLAY_TO_CLIENT));}
    private static void encode(Snapshot s,FriendlyByteBuf b){b.writeVarInt(s.links().size());for(var link:s.links()){b.writeBlockPos(link.from());b.writeBlockPos(link.to());b.writeBoolean(link.on());}}
    private static Snapshot decode(FriendlyByteBuf b){int n=b.readVarInt();if(n<0||n>512)throw new IllegalArgumentException("Invalid wireless snapshot");List<WirelessData.Link> links=new ArrayList<>();for(int i=0;i<n;i++)links.add(new WirelessData.Link(b.readBlockPos(),b.readBlockPos(),b.readBoolean()));return new Snapshot(links);}
    private static void receive(Snapshot s,Supplier<NetworkEvent.Context> supplier){var c=supplier.get();c.enqueueWork(()->DistExecutor.unsafeRunWhenOn(Dist.CLIENT,()->()->com.daldon.gadgets.client.WirelessOverlay.receive(s)));c.setPacketHandled(true);}
    public static void send(ServerPlayer p){BoardNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(()->p),new Snapshot(WirelessData.get(p.serverLevel()).nearby(p.blockPosition())));}
    @SubscribeEvent public static void tick(TickEvent.PlayerTickEvent e){if(e.phase==TickEvent.Phase.END&&e.player instanceof ServerPlayer p&&p.tickCount%10==0&&(p.getMainHandItem().is(Gadgets.CONNECTOR.get())||p.getOffhandItem().is(Gadgets.CONNECTOR.get())))send(p);}
    @SubscribeEvent public static void loaded(LevelEvent.Load e){if(e.getLevel() instanceof ServerLevel l)WirelessData.get(l);}
    @SubscribeEvent(priority=net.minecraftforge.eventbus.api.EventPriority.LOWEST) public static void broken(BlockEvent.BreakEvent e){if(!e.isCanceled()&&e.getLevel() instanceof ServerLevel l)WirelessData.get(l).removeTarget(l,e.getPos());}
}
