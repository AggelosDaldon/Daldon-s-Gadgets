package com.daldon.gadgets;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class CableAnchorEntity extends BlockEntity {
    public UUID route; public int index=-1; public BlockPos next;
    public CableAnchorEntity(BlockPos pos,BlockState state){super(Gadgets.CABLE_ANCHOR_ENTITY.get(),pos,state);}
    public void link(UUID id,int i,BlockPos n){route=id;index=i;next=n;setChanged();if(level!=null)level.sendBlockUpdated(worldPosition,getBlockState(),getBlockState(),3);}
    @Override protected void saveAdditional(CompoundTag t){super.saveAdditional(t);if(route!=null)t.putUUID("Route",route);t.putInt("Index",index);if(next!=null)t.putLong("Next",next.asLong());}
    @Override public void load(CompoundTag t){super.load(t);route=t.hasUUID("Route")?t.getUUID("Route"):null;index=t.getInt("Index");next=t.contains("Next")?BlockPos.of(t.getLong("Next")):null;}
    @Override public CompoundTag getUpdateTag(){return saveWithoutMetadata();}
    @Override public ClientboundBlockEntityDataPacket getUpdatePacket(){return ClientboundBlockEntityDataPacket.create(this);}
    @Override public net.minecraft.world.phys.AABB getRenderBoundingBox(){return next==null?new net.minecraft.world.phys.AABB(worldPosition):new net.minecraft.world.phys.AABB(worldPosition,next).inflate(2);}
}
