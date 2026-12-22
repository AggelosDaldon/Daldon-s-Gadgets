package com.daldon.gadgets.client;
import com.daldon.gadgets.*;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
@Mod.EventBusSubscriber(modid=Gadgets.ID,value=Dist.CLIENT,bus=Mod.EventBusSubscriber.Bus.MOD)
public final class CableClient {
    @SubscribeEvent public static void register(EntityRenderersEvent.RegisterRenderers e){
        e.registerEntityRenderer(Gadgets.CABLE_CABIN.get(),CableCabinRenderer::new);
        e.registerBlockEntityRenderer(Gadgets.CABLE_ANCHOR_ENTITY.get(),CableAnchorRenderer::new);
    }
}
