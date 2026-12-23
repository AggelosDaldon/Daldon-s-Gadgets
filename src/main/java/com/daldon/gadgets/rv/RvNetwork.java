package com.daldon.gadgets.rv;
import com.daldon.gadgets.Gadgets;
import java.util.Optional;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.*;
import net.minecraftforge.network.simple.SimpleChannel;
public final class RvNetwork {
 private static final String VERSION="1";
 public static final SimpleChannel CHANNEL=NetworkRegistry.newSimpleChannel(new ResourceLocation(Gadgets.ID,"rv"),()->VERSION,VERSION::equals,VERSION::equals);
 public record Input(int keys){}
 public record Toggle(int action){}
 public record Use(int id){}
 public static void init(){
  CHANNEL.registerMessage(0,Input.class,(p,b)->b.writeByte(p.keys()),b->new Input(b.readUnsignedByte()),(p,s)->{var c=s.get();c.enqueueWork(()->{var user=c.getSender();if(user!=null&&user.getVehicle() instanceof RvEntity rv)rv.input(user,p.keys());});c.setPacketHandled(true);},Optional.of(NetworkDirection.PLAY_TO_SERVER));
  CHANNEL.registerMessage(2,Use.class,(p,b)->b.writeVarInt(p.id()),b->new Use(b.readVarInt()),(p,s)->{var c=s.get();c.enqueueWork(()->{var user=c.getSender();if(user!=null&&user.level().getEntity(p.id()) instanceof RvEntity rv&&user.distanceToSqr(rv)<100)rv.interact(user,net.minecraft.world.InteractionHand.MAIN_HAND);});c.setPacketHandled(true);},Optional.of(NetworkDirection.PLAY_TO_SERVER));
  CHANNEL.registerMessage(1,Toggle.class,(p,b)->b.writeByte(p.action()),b->new Toggle(b.readUnsignedByte()),(p,s)->{var c=s.get();c.enqueueWork(()->{var user=c.getSender();if(user!=null&&user.getVehicle() instanceof RvEntity rv&&rv.driver()==user)rv.dashboard(user,p.action());});c.setPacketHandled(true);},Optional.of(NetworkDirection.PLAY_TO_SERVER));
 }
}
