package com.daldon.gadgets;

import java.util.*;
import net.minecraft.nbt.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.saveddata.SavedData;

public final class XpBankData extends SavedData {
    private final Map<UUID,Long> accounts=new HashMap<>();
    public static XpBankData get(ServerPlayer p){return p.serverLevel().getServer().overworld().getDataStorage().computeIfAbsent(XpBankData::load,XpBankData::new,"daldonsgadgets_xp_bank");}
    public long balance(UUID player){return accounts.getOrDefault(player,0L);}
    public void set(UUID player,long value){if(value<0)throw new IllegalArgumentException("Negative XP balance");if(value==0)accounts.remove(player);else accounts.put(player,value);setDirty();}
    public static XpBankData load(CompoundTag t){
        XpBankData bank=new XpBankData();ListTag list=t.getList("Accounts",Tag.TAG_COMPOUND);
        for(int i=0;i<list.size();i++){CompoundTag row=list.getCompound(i);if(row.hasUUID("Player")&&row.getLong("XP")>0)bank.accounts.put(row.getUUID("Player"),row.getLong("XP"));}
        return bank;
    }
    @Override public CompoundTag save(CompoundTag t){
        ListTag list=new ListTag();accounts.forEach((uuid,amount)->{CompoundTag row=new CompoundTag();row.putUUID("Player",uuid);row.putLong("XP",amount);list.add(row);});t.put("Accounts",list);return t;
    }
}
