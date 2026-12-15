package com.daldon.gadgets.client;

import com.daldon.gadgets.*;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid=Gadgets.ID,bus=Mod.EventBusSubscriber.Bus.MOD,value=Dist.CLIENT)
public final class BoardClient {
    @SubscribeEvent public static void renderers(EntityRenderersEvent.RegisterRenderers e) { e.registerBlockEntityRenderer(Gadgets.BOARD_ENTITY.get(),BoardRenderer::new); }
    public static void receive(BoardNetwork.Snapshot s) {
        Minecraft mc=Minecraft.getInstance();
        if(s.open()&&s.panels()>0) mc.setScreen(new BoardScreen(s));
        else if(mc.screen instanceof BoardScreen board) board.receive(s);
    }
}
