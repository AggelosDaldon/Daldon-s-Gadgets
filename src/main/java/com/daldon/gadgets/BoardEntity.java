package com.daldon.gadgets;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.*;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class BoardEntity extends BlockEntity {
    private final List<Note> notes = new ArrayList<>();
    public BoardEntity(BlockPos p, BlockState s) { super(Gadgets.BOARD_ENTITY.get(),p,s); }
    public List<Note> notes() { return Collections.unmodifiableList(notes); }
    public boolean hasRoom() { return notes.size()<Note.SLOTS; }
    public boolean add(String title,String body,int color) {
        boolean[] used=new boolean[Note.SLOTS]; for(Note n:notes) used[n.slot()]=true;
        List<Integer> free=new ArrayList<>(); for(int i=0;i<used.length;i++) if(!used[i]) free.add(i);
        if(free.isEmpty()) return false;
        int slot=free.get(java.util.concurrent.ThreadLocalRandom.current().nextInt(free.size()));
        notes.add(new Note(UUID.randomUUID(),title,body,Note.safeColor(color),System.currentTimeMillis(),slot)); sync(); return true;
    }
    public boolean edit(UUID id,String title,String body,int color) {
        for(int i=0;i<notes.size();i++) { Note n=notes.get(i); if(n.id().equals(id)) { notes.set(i,new Note(id,title,body,Note.safeColor(color),n.created(),n.slot())); sync(); return true; } } return false;
    }
    public boolean delete(UUID id) { if(notes.removeIf(n -> n.id().equals(id))) { sync(); return true; } return false; }
    private void sync() { setChanged(); if(level!=null&&!level.isClientSide) level.sendBlockUpdated(worldPosition,getBlockState(),getBlockState(),3); }
    @Override protected void saveAdditional(CompoundTag tag) { super.saveAdditional(tag); ListTag list=new ListTag(); for(Note n:notes) list.add(n.save()); tag.put("Notes",list); }
    @Override public void load(CompoundTag tag) { super.load(tag); notes.clear(); boolean[] used=new boolean[Note.SLOTS]; ListTag list=tag.getList("Notes",Tag.TAG_COMPOUND); for(int i=0;i<list.size()&&notes.size()<Note.SLOTS;i++) { Note n=Note.load(list.getCompound(i)); if(!used[n.slot()]) { used[n.slot()]=true; notes.add(n); } } }
    @Override public CompoundTag getUpdateTag() { return saveWithoutMetadata(); }
    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
}
