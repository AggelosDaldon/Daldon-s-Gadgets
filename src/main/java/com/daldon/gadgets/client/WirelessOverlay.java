package com.daldon.gadgets.client;
import com.daldon.gadgets.*;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import java.util.List;
@Mod.EventBusSubscriber(modid=Gadgets.ID,value=Dist.CLIENT)
public final class WirelessOverlay {
    private static List<WirelessData.Link> links=List.of();
    private static Object lastLevel;
    public static void receive(WirelessNetwork.Snapshot s){links=s.links();lastLevel=Minecraft.getInstance().level;}
    @SubscribeEvent public static void render(RenderLevelStageEvent e){
        if(e.getStage()!=RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS)return;
        Minecraft mc=Minecraft.getInstance();if(mc.player==null||mc.level==null)return;
        if(lastLevel!=mc.level){links=List.of();lastLevel=mc.level;}
        ItemStack stack=mc.player.getMainHandItem();if(!stack.is(Gadgets.CONNECTOR.get()))stack=mc.player.getOffhandItem();if(!stack.is(Gadgets.CONNECTOR.get()))return;
        PoseStack p=e.getPoseStack();Vec3 cam=e.getCamera().getPosition();
        MultiBufferSource.BufferSource buffer=mc.renderBuffers().bufferSource();VertexConsumer v=buffer.getBuffer(RenderType.lines());
        p.pushPose();p.translate(-cam.x,-cam.y,-cam.z);
        for(var link:links)line(v,p,Vec3.atCenterOf(link.from()),Vec3.atCenterOf(link.to()),link.on()?0x75ed91:0xe9a64a);
        BlockPos target=SignalConnectorItem.selected(stack,mc.level);
        if(target!=null){Vec3 end=mc.hitResult!=null?mc.hitResult.getLocation():cam.add(mc.player.getLookAngle().scale(5));line(v,p,Vec3.atCenterOf(target),end,0x68d8f6);}
        p.popPose();buffer.endBatch(RenderType.lines());
    }
    private static void line(VertexConsumer v,PoseStack p,Vec3 a,Vec3 b,int c){
        Vec3 n=b.subtract(a).normalize();if(n.lengthSqr()<.001)return;
        for(Vec3 q:new Vec3[]{a,b})v.vertex(p.last().pose(),(float)q.x,(float)q.y,(float)q.z).color((c>>16)&255,(c>>8)&255,c&255,255).normal(p.last().normal(),(float)n.x,(float)n.y,(float)n.z).endVertex();
    }
}
