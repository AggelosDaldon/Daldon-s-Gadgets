package com.daldon.gadgets;

import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.*;
import net.minecraftforge.network.simple.SimpleChannel;

public final class XpBankNetwork {
    public record Transfer(int menuId,boolean deposit,boolean all,long amount){}
    public static void register(SimpleChannel c){c.registerMessage(3,Transfer.class,XpBankNetwork::write,XpBankNetwork::read,XpBankNetwork::handle,Optional.of(NetworkDirection.PLAY_TO_SERVER));}
    private static void write(Transfer t,FriendlyByteBuf b){b.writeVarInt(t.menuId());b.writeBoolean(t.deposit());b.writeBoolean(t.all());b.writeLong(t.amount());}
    private static Transfer read(FriendlyByteBuf b){return new Transfer(b.readVarInt(),b.readBoolean(),b.readBoolean(),b.readLong());}
    private static void handle(Transfer t,Supplier<NetworkEvent.Context> supplier){
        NetworkEvent.Context c=supplier.get();c.enqueueWork(()->{
            ServerPlayer p=c.getSender();if(p==null||!(p.containerMenu instanceof XpBankMenu m)||m.containerId!=t.menuId())return;
            m.transfer(p,t.deposit(),t.all(),t.amount());
        });c.setPacketHandled(true);
    }
}
