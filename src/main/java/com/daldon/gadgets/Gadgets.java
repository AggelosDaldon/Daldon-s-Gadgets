package com.daldon.gadgets;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.common.extensions.IForgeMenuType;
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
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(ForgeRegistries.MENU_TYPES, ID);
    public static final RegistryObject<GeneratorBlock> COBBLE_GENERATOR = BLOCKS.register("cobblestone_generator", () -> new GeneratorBlock(false, BlockBehaviour.Properties.copy(Blocks.IRON_BLOCK).strength(2.5F).noOcclusion()));
    public static final RegistryObject<GeneratorBlock> OBSIDIAN_GENERATOR = BLOCKS.register("obsidian_generator", () -> new GeneratorBlock(true, BlockBehaviour.Properties.copy(Blocks.IRON_BLOCK).strength(2.5F).noOcclusion()));
    public static final RegistryObject<Item> COBBLE_ITEM = ITEMS.register("cobblestone_generator", () -> new BlockItem(COBBLE_GENERATOR.get(), new Item.Properties()));
    public static final RegistryObject<Item> OBSIDIAN_ITEM = ITEMS.register("obsidian_generator", () -> new BlockItem(OBSIDIAN_GENERATOR.get(), new Item.Properties()));
    public static final RegistryObject<BlockEntityType<GeneratorEntity>> GENERATOR_ENTITY = ENTITIES.register("generator", () -> BlockEntityType.Builder.of(GeneratorEntity::new, COBBLE_GENERATOR.get(), OBSIDIAN_GENERATOR.get()).build(null));
    public static final RegistryObject<MenuType<GeneratorMenu>> GENERATOR_MENU = MENUS.register("generator", () -> IForgeMenuType.create((id, inv, buf) -> new GeneratorMenu(id, inv, buf.readBoolean())));
    public static final RegistryObject<XpBankBlock> XP_BANK = BLOCKS.register("xp_bank", () -> new XpBankBlock(BlockBehaviour.Properties.copy(Blocks.IRON_BLOCK).strength(2.5F).noOcclusion()));
    public static final RegistryObject<Item> XP_BANK_ITEM = ITEMS.register("xp_bank", () -> new BlockItem(XP_BANK.get(), new Item.Properties()));
    public static final RegistryObject<MenuType<XpBankMenu>> XP_BANK_MENU = MENUS.register("xp_bank", () -> IForgeMenuType.create((id, inv, buf) -> new XpBankMenu(id, inv)));
    public static final RegistryObject<PortableLadderBlock> PORTABLE_LADDER = BLOCKS.register("portable_ladder", () -> new PortableLadderBlock(BlockBehaviour.Properties.copy(Blocks.IRON_BLOCK).noOcclusion().strength(0.8F).sound(SoundType.METAL)));
    public static final RegistryObject<Item> PORTABLE_LADDER_ITEM = ITEMS.register("portable_ladder", () -> new BlockItem(PORTABLE_LADDER.get(), new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> TAPE_MEASURE = ITEMS.register("tape_measure", () -> new TapeMeasureItem(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<ExchangeBlock> EXCHANGE = BLOCKS.register("exchange_station", () -> new ExchangeBlock(BlockBehaviour.Properties.copy(Blocks.IRON_BLOCK).strength(2.5F).noOcclusion()));
    public static final RegistryObject<Item> EXCHANGE_ITEM = ITEMS.register("exchange_station", () -> new BlockItem(EXCHANGE.get(), new Item.Properties()));
    public static final RegistryObject<BlockEntityType<ExchangeEntity>> EXCHANGE_ENTITY = ENTITIES.register("exchange_station", () -> BlockEntityType.Builder.of(ExchangeEntity::new, EXCHANGE.get()).build(null));
    public static final RegistryObject<MenuType<ExchangeMenu>> EXCHANGE_MENU = MENUS.register("exchange_station", () -> IForgeMenuType.create((id, inv, buf) -> new ExchangeMenu(id, inv, buf.readBoolean())));
    public static final RegistryObject<Item> EXCHANGE_CONFIG = ITEMS.register("exchange_configurator", () -> new Item(new Item.Properties().stacksTo(1)) {
        @Override public void appendHoverText(ItemStack s, net.minecraft.world.level.Level l, java.util.List<Component> lines, TooltipFlag f){lines.add(Component.literal("Configurable by admin only").withStyle(net.minecraft.ChatFormatting.GRAY));}
    });
    public static final RegistryObject<CreativeModeTab> TAB = TABS.register("gadgets", () -> CreativeModeTab.builder().title(Component.translatable("itemGroup.daldonsgadgets")).icon(() -> new ItemStack(BOARD_ITEM.get())).displayItems((p,o) -> { o.accept(BOARD_ITEM.get()); o.accept(SWITCH_ITEM.get()); o.accept(CONNECTOR.get()); o.accept(COBBLE_ITEM.get()); o.accept(OBSIDIAN_ITEM.get()); o.accept(XP_BANK_ITEM.get()); o.accept(PORTABLE_LADDER_ITEM.get()); o.accept(TAPE_MEASURE.get()); o.accept(EXCHANGE_ITEM.get()); o.accept(EXCHANGE_CONFIG.get()); }).build());
    public Gadgets() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        BLOCKS.register(bus); ITEMS.register(bus); ENTITIES.register(bus); TABS.register(bus); MENUS.register(bus);
        BoardNetwork.init();
    }
}
