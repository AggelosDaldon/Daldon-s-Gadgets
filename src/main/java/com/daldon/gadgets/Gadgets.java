package com.daldon.gadgets;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.*;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.enchantment.Enchantment;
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
    public static final DeferredRegister<Enchantment> ENCHANTMENTS = DeferredRegister.create(ForgeRegistries.ENCHANTMENTS, ID);
    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, ID);
    public static final RegistryObject<SoundEvent> HIKING_TAP = SOUNDS.register("hiking_tap", () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(ID, "hiking_tap")));
    public static final RegistryObject<Item> HIKING_STICK = ITEMS.register("hiking_stick", HikingStickItem::new);
    public static final RegistryObject<Enchantment> HIGH_LEAP = ENCHANTMENTS.register("high_leap", HikingStickItem.TrailEnchantment::new);
    public static final RegistryObject<Enchantment> TRAIL_VAULT = ENCHANTMENTS.register("trail_vault", HikingStickItem.TrailEnchantment::new);
    public static final DeferredRegister<EntityType<?>> VEHICLES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, ID);
    public static final RegistryObject<EntityType<SnowmobileEntity>> SNOWMOBILE_ENTITY = VEHICLES.register("snowmobile", () -> EntityType.Builder.<SnowmobileEntity>of(SnowmobileEntity::new, MobCategory.MISC).sized(1.75F,1.65F).clientTrackingRange(10).updateInterval(1).build(ID+":snowmobile"));
    public static final RegistryObject<Block> SNOWMOBILE_LIGHT = BLOCKS.register("snowmobile_light", SnowmobileLightBlock::new);
    public static final RegistryObject<Item> SNOWMOBILE = ITEMS.register("snowmobile", SnowmobileItem::new);
    public static final java.util.Map<DyeColor,RegistryObject<Item>> SNOWMOBILE_COLORS = new java.util.EnumMap<>(DyeColor.class);
    static {
        for(DyeColor color:DyeColor.values())
            SNOWMOBILE_COLORS.put(color,ITEMS.register(color.getName()+"_snowmobile",()->new SnowmobileItem(color.getId())));
    }
    public static final RegistryObject<SoundEvent> SNOWMOBILE_ENGINE_REV = SOUNDS.register("snowmobile_engine_rev", () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(ID,"snowmobile_engine_rev")));
    public static final RegistryObject<SoundEvent> SNOWMOBILE_ENGINE = SOUNDS.register("snowmobile_engine", () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(ID,"snowmobile_engine")));
    public static final RegistryObject<Block> WOOD_CONVERTER = BLOCKS.register("wood_converter",()->new WoodConverterBlock(BlockBehaviour.Properties.copy(Blocks.CRAFTING_TABLE).strength(2.5F)));
    public static final RegistryObject<Item> WOOD_CONVERTER_ITEM = ITEMS.register("wood_converter",()->new BlockItem(WOOD_CONVERTER.get(),new Item.Properties()));
    public static final RegistryObject<MenuType<WoodConverterMenu>> WOOD_CONVERTER_MENU = MENUS.register("wood_converter",()->IForgeMenuType.create((id,inv,buf)->new WoodConverterMenu(id,inv)));
    public static final RegistryObject<Block> STONE_CONVERTER = BLOCKS.register("stone_converter",()->new StoneConverterBlock(BlockBehaviour.Properties.copy(Blocks.STONE).strength(2.5F)));
    public static final RegistryObject<Item> STONE_CONVERTER_ITEM = ITEMS.register("stone_converter",()->new BlockItem(STONE_CONVERTER.get(),new Item.Properties()));
    public static final RegistryObject<MenuType<WoodConverterMenu>> STONE_CONVERTER_MENU = MENUS.register("stone_converter",()->IForgeMenuType.create((id,inv,buf)->new WoodConverterMenu(id,inv,true)));
    public static final RegistryObject<CableAnchorBlock> CABLE_STATION = BLOCKS.register("cable_station",()->new CableAnchorBlock(true,BlockBehaviour.Properties.copy(Blocks.IRON_BLOCK).strength(3F).noOcclusion()));
    public static final RegistryObject<CableAnchorBlock> CABLE_SUPPORT = BLOCKS.register("cable_support",()->new CableAnchorBlock(false,BlockBehaviour.Properties.copy(Blocks.IRON_BLOCK).strength(3F).noOcclusion()));
    public static final RegistryObject<Item> CABLE_STATION_ITEM = ITEMS.register("cable_station",()->new BlockItem(CABLE_STATION.get(),new Item.Properties()));
    public static final RegistryObject<Item> CABLE_SUPPORT_ITEM = ITEMS.register("cable_support",()->new BlockItem(CABLE_SUPPORT.get(),new Item.Properties()));
    public static final RegistryObject<Item> CABLE_LINKER = ITEMS.register("cable_linker",CableLinkItem::new);
    public static final RegistryObject<BlockEntityType<CableAnchorEntity>> CABLE_ANCHOR_ENTITY = ENTITIES.register("cable_anchor",()->BlockEntityType.Builder.of(CableAnchorEntity::new,CABLE_STATION.get(),CABLE_SUPPORT.get()).build(null));
    public static final RegistryObject<EntityType<CableCabin>> CABLE_CABIN = VEHICLES.register("cable_cabin",()->EntityType.Builder.<CableCabin>of(CableCabin::new,MobCategory.MISC).sized(2.5F,2.5F).clientTrackingRange(16).updateInterval(1).build(ID+":cable_cabin"));
    public static final RegistryObject<CreativeModeTab> TAB = TABS.register("gadgets", () -> CreativeModeTab.builder().title(Component.translatable("itemGroup.daldonsgadgets")).icon(() -> new ItemStack(BOARD_ITEM.get())).displayItems((p,o) -> { o.accept(BOARD_ITEM.get()); o.accept(CABLE_STATION_ITEM.get()); o.accept(CABLE_SUPPORT_ITEM.get()); o.accept(CABLE_LINKER.get()); o.accept(WOOD_CONVERTER_ITEM.get()); o.accept(STONE_CONVERTER_ITEM.get()); o.accept(SWITCH_ITEM.get()); o.accept(CONNECTOR.get()); o.accept(COBBLE_ITEM.get()); o.accept(OBSIDIAN_ITEM.get()); o.accept(XP_BANK_ITEM.get()); o.accept(PORTABLE_LADDER_ITEM.get()); o.accept(TAPE_MEASURE.get()); o.accept(HIKING_STICK.get()); o.accept(SNOWMOBILE.get()); for(var item:SNOWMOBILE_COLORS.values())o.accept(item.get()); }).build());
    public Gadgets() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        BLOCKS.register(bus); ITEMS.register(bus); ENTITIES.register(bus); TABS.register(bus); MENUS.register(bus); ENCHANTMENTS.register(bus); SOUNDS.register(bus); VEHICLES.register(bus);
        BoardNetwork.init(); SnowmobileNetwork.init(); WoodConverterNetwork.init();
    }
}


