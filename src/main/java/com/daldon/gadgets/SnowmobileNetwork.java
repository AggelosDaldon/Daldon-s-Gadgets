package com.daldon.gadgets;
import java.util.Optional;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.*;
import net.minecraftforge.network.simple.SimpleChannel;
public final class SnowmobileNetwork {
    private static final String VERSION="1";
    public static final SimpleChannel CHANNEL=NetworkRegistry.newSimpleChannel(new ResourceLocation(Gadgets.ID,"snowmobile"),()->VERSION,VERSION::equals,VERSION::equals);
    public record Input(int keys){}
    public static void init(){
        CHANNEL.registerMessage(0,Input.class,(p,b)->b.writeByte(p.keys()),b->new Input(b.readUnsignedByte()),(p,s)->{
            NetworkEvent.Context c=s.get();
            c.enqueueWork(()->{var sender=c.getSender();if(sender!=null&&sender.getVehicle() instanceof SnowmobileEntity e)e.input(sender,p.keys());});
            c.setPacketHandled(true);
        },Optional.of(NetworkDirection.PLAY_TO_SERVER));
    }
}
