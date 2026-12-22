package com.daldon.gadgets.client;
import com.daldon.gadgets.Gadgets;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
@Mod.EventBusSubscriber(modid=Gadgets.ID,bus=Mod.EventBusSubscriber.Bus.MOD,value=Dist.CLIENT)
public final class GeneratorClient {
    @SubscribeEvent public static void setup(FMLClientSetupEvent e){e.enqueueWork(()->{MenuScreens.register(Gadgets.GENERATOR_MENU.get(),GeneratorScreen::new);MenuScreens.register(Gadgets.XP_BANK_MENU.get(),XpBankScreen::new);MenuScreens.register(Gadgets.WOOD_CONVERTER_MENU.get(),WoodConverterScreen::new);MenuScreens.register(Gadgets.STONE_CONVERTER_MENU.get(),WoodConverterScreen::new);});}
}

