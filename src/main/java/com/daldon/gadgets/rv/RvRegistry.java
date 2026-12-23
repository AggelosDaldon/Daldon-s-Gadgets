package com.daldon.gadgets.rv;
import com.daldon.gadgets.Gadgets;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.*;
public final class RvRegistry {
 public static final DeferredRegister<EntityType<?>> VEHICLES=DeferredRegister.create(ForgeRegistries.ENTITY_TYPES,Gadgets.ID);
 public static final RegistryObject<EntityType<RvEntity>> RV=VEHICLES.register("expedition_rv",()->EntityType.Builder.<RvEntity>of(RvEntity::new,MobCategory.MISC).sized(3.2f,3.2f).clientTrackingRange(16).updateInterval(1).build(Gadgets.ID+":expedition_rv"));
 public static final RegistryObject<Item> ITEM=Gadgets.ITEMS.register("expedition_rv",RvItem::new);
 public static final RegistryObject<Block> LIGHT=Gadgets.BLOCKS.register("rv_light",RvLight::new);
 public static final RegistryObject<SoundEvent> ENGINE=Gadgets.SOUNDS.register("rv_engine",()->SoundEvent.createVariableRangeEvent(new ResourceLocation(Gadgets.ID,"rv_engine")));
 public static void init(IEventBus bus){VEHICLES.register(bus);RvNetwork.init();}
}
