package com.daldon.gadgets;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.*;

@Mod(Gadgets.ID)
public final class Gadgets {
    public static final String ID = "daldonsgadgets";
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, ID);
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ID);
    public static final DeferredRegister<BlockEntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, ID);
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ID);
    public static final RegistryObject<NoticeBoardBlock> BOARD = BLOCKS.register("notice_board", () -> new NoticeBoardBlock(BlockBehaviour.Properties.copy(Blocks.OAK_PLANKS).noOcclusion().strength(0.8F).sound(SoundType.WOOD)));
    public static final RegistryObject<Item> BOARD_ITEM = ITEMS.register("notice_board", () -> new BlockItem(BOARD.get(), new Item.Properties()));
    public static final RegistryObject<BlockEntityType<BoardEntity>> BOARD_ENTITY = ENTITIES.register("notice_board", () -> BlockEntityType.Builder.of(BoardEntity::new, BOARD.get()).build(null));
    public static final RegistryObject<WirelessSwitchBlock> SWITCH = BLOCKS.register("wireless_switch", () -> new WirelessSwitchBlock(BlockBehaviour.Properties.copy(Blocks.OAK_PLANKS).noOcclusion().strength(0.7F).sound(SoundType.WOOD)));
    public static final RegistryObject<Item> SWITCH_ITEM = ITEMS.register("wireless_switch", () -> new BlockItem(SWITCH.get(), new Item.Properties()));
    public static final RegistryObject<Item> CONNECTOR = ITEMS.register("signal_connector", () -> new SignalConnectorItem(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<CreativeModeTab> TAB = TABS.register("gadgets", () -> CreativeModeTab.builder().title(Component.translatable("itemGroup.daldonsgadgets")).icon(() -> new ItemStack(BOARD_ITEM.get())).displayItems((p,o) -> { o.accept(BOARD_ITEM.get()); o.accept(SWITCH_ITEM.get()); o.accept(CONNECTOR.get()); }).build());
    public Gadgets() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        BLOCKS.register(bus); ITEMS.register(bus); ENTITIES.register(bus); TABS.register(bus);
        BoardNetwork.init();
    }
}
