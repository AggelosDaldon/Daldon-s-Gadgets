package com.daldon.gadgets;

import java.util.Optional;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.*;
import net.minecraftforge.network.simple.SimpleChannel;

public final class WoodConverterNetwork {
    public static final int MAX_QUERY=64;
    private static final String VERSION="1";
    public static final SimpleChannel CHANNEL=NetworkRegistry.newSimpleChannel(new ResourceLocation(Gadgets.ID,"wood_converter"),()->VERSION,VERSION::equals,VERSION::equals);
    public record Search(int menuId,String query){}
    public record Select(int menuId,ResourceLocation item){}
    public static void init(){
        CHANNEL.registerMessage(0,Search.class,(p,b)->{b.writeVarInt(p.menuId());b.writeUtf(p.query(),MAX_QUERY);},
            b->new Search(b.readVarInt(),b.readUtf(MAX_QUERY)),(p,s)->{
                NetworkEvent.Context c=s.get();
                c.enqueueWork(()->{var sender=c.getSender();if(sender!=null&&sender.containerMenu instanceof WoodConverterMenu m&&m.containerId==p.menuId())m.search(sender,p.query());});
                c.setPacketHandled(true);
            },Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(1,Select.class,(p,b)->{b.writeVarInt(p.menuId());b.writeResourceLocation(p.item());},
            b->new Select(b.readVarInt(),b.readResourceLocation()),(p,s)->{
                NetworkEvent.Context c=s.get();
                c.enqueueWork(()->{var sender=c.getSender();if(sender!=null&&sender.containerMenu instanceof WoodConverterMenu m&&m.containerId==p.menuId())m.select(sender,p.item());});
                c.setPacketHandled(true);
            },Optional.of(NetworkDirection.PLAY_TO_SERVER));
    }
}
