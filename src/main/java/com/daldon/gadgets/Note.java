package com.daldon.gadgets;

import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;

public record Note(UUID id, String title, String body, int color, long created, int slot) {
    public static final int MAX_TITLE=64, MAX_BODY=512, SLOTS=9;
    public static final int[] COLORS={0xffe6a1,0xf5bdad,0xe9a9bf,0xcbb9e9,0xaecde8,0xaddbd1,0xc5dea2,0xf2cc91,0xf1eddd,0xd3c6b5};
    public static int safeColor(int c) { return Math.max(0, Math.min(COLORS.length-1,c)); }
    public CompoundTag save() {
        CompoundTag t=new CompoundTag(); t.putUUID("Id",id); t.putString("Title",title); t.putString("Body",body); t.putInt("Color",color); t.putLong("Created",created); t.putInt("Slot",slot); return t;
    }
    public static Note load(CompoundTag t) {
        String title=t.getString("Title"), body=t.getString("Body");
        return new Note(t.hasUUID("Id")?t.getUUID("Id"):UUID.randomUUID(),title.substring(0,Math.min(title.length(),MAX_TITLE)),body.substring(0,Math.min(body.length(),MAX_BODY)),safeColor(t.getInt("Color")),t.getLong("Created"),Math.max(0,Math.min(SLOTS-1,t.getInt("Slot"))));
    }
    public void encode(FriendlyByteBuf b) { b.writeUUID(id); b.writeUtf(title,MAX_TITLE); b.writeUtf(body,MAX_BODY); b.writeVarInt(color); b.writeLong(created); b.writeVarInt(slot); }
    public static Note decode(FriendlyByteBuf b) { return new Note(b.readUUID(),b.readUtf(MAX_TITLE),b.readUtf(MAX_BODY),safeColor(b.readVarInt()),b.readLong(),b.readVarInt()); }
}
