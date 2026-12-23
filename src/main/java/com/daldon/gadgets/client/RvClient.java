package com.daldon.gadgets.client;
import com.daldon.gadgets.Gadgets;
import com.daldon.gadgets.rv.*;
import net.minecraft.client.*;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.*;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;
import java.util.*;
@Mod.EventBusSubscriber(modid=Gadgets.ID,value=Dist.CLIENT,bus=Mod.EventBusSubscriber.Bus.FORGE)
public final class RvClient {
 private static final String CATEGORY="key.categories.daldonsgadgets.rv";
 private static final KeyMapping ENGINE=new KeyMapping("key.daldonsgadgets.rv.engine",GLFW.GLFW_KEY_I,CATEGORY);
 private static final KeyMapping HEAD=new KeyMapping("key.daldonsgadgets.rv.headlights",GLFW.GLFW_KEY_L,CATEGORY);
 private static final KeyMapping CABIN=new KeyMapping("key.daldonsgadgets.rv.interior",GLFW.GLFW_KEY_K,CATEGORY);
 private static int previous=-1,vehicle=-1,ticks;
 private static ClientLevel lastLevel;
 private static final Map<Integer,EngineSound> SOUNDS=new HashMap<>();
 @Mod.EventBusSubscriber(modid=Gadgets.ID,value=Dist.CLIENT,bus=Mod.EventBusSubscriber.Bus.MOD)
 public static final class Registration{
  @SubscribeEvent public static void register(EntityRenderersEvent.RegisterRenderers e){e.registerEntityRenderer(RvRegistry.RV.get(),RvRenderer::new);}
  @SubscribeEvent public static void keys(RegisterKeyMappingsEvent e){e.register(ENGINE);e.register(HEAD);e.register(CABIN);}
 }
 @SubscribeEvent public static void interaction(InputEvent.InteractionKeyMappingTriggered event){
  if(!event.isUseItem()||event.getHand()!=InteractionHand.MAIN_HAND)return;
  var mc=Minecraft.getInstance();if(mc.level==null||mc.player==null||mc.screen!=null)return;
  RvEntity rv=null;
  if(mc.hitResult instanceof EntityHitResult hit&&hit.getEntity() instanceof RvEntity r)rv=r;
  if(rv==null)for(var e:mc.level.getEntitiesOfClass(RvEntity.class,mc.player.getBoundingBox().inflate(5),r->r.inside(mc.player.position()))) {rv=e;break;}
  if(rv!=null&&(rv.aim(mc.player).isPresent()||mc.player.isShiftKeyDown()&&!rv.inside(mc.player.position()))){event.setCanceled(true);event.setSwingHand(true);RvNetwork.CHANNEL.sendToServer(new RvNetwork.Use(rv.getId()));}
 }
 @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e){
  if(e.phase!=TickEvent.Phase.END)return;Minecraft m=Minecraft.getInstance();
  if(lastLevel!=m.level){for(var s:SOUNDS.values())m.getSoundManager().stop(s);SOUNDS.clear();previous=-1;vehicle=-1;lastLevel=m.level;}
  if(m.player==null||m.level==null)return;
  boolean driving=m.player.getVehicle() instanceof RvEntity r&&r.driver()==m.player;
  if(driving){
   RvEntity rv=(RvEntity)m.player.getVehicle();int k=0;
   if(m.screen==null){if(m.options.keyUp.isDown())k|=1;if(m.options.keyDown.isDown())k|=2;if(m.options.keyLeft.isDown())k|=4;if(m.options.keyRight.isDown())k|=8;if(m.options.keyJump.isDown())k|=16;}
   if(k!=previous||vehicle!=rv.getId()||++ticks%5==0){RvNetwork.CHANNEL.sendToServer(new RvNetwork.Input(k));previous=k;vehicle=rv.getId();}
   while(ENGINE.consumeClick())RvNetwork.CHANNEL.sendToServer(new RvNetwork.Toggle(0));
   while(HEAD.consumeClick())RvNetwork.CHANNEL.sendToServer(new RvNetwork.Toggle(1));
   while(CABIN.consumeClick())RvNetwork.CHANNEL.sendToServer(new RvNetwork.Toggle(2));
  }else{previous=-1;vehicle=-1;while(ENGINE.consumeClick()){}while(HEAD.consumeClick()){}while(CABIN.consumeClick()){}}
  SOUNDS.entrySet().removeIf(x->x.getValue().isStopped());
  for(var ent:m.level.entitiesForRendering())if(ent instanceof RvEntity rv&&rv.engine()&&!SOUNDS.containsKey(rv.getId())){var s=new EngineSound(rv);SOUNDS.put(rv.getId(),s);m.getSoundManager().play(s);}
 }
 private static final class EngineSound extends AbstractTickableSoundInstance{
  final RvEntity rv;
  EngineSound(RvEntity r){super(RvRegistry.ENGINE.get(),SoundSource.NEUTRAL,RandomSource.create());rv=r;looping=true;delay=0;volume=.32f;pitch=.8f;}
  @Override public void tick(){if(rv.isRemoved()||!rv.engine()){stop();return;}x=rv.getX();y=rv.getY();z=rv.getZ();float f=Math.min(1,Math.abs(rv.speed())/.49f);pitch+=(.75f+f*.65f-pitch)*.18f;volume=.28f+f*.26f;}
 }
}
