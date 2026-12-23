package com.daldon.gadgets.mixin;
import com.daldon.gadgets.rv.RvEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(LevelRenderer.class)
public abstract class RvWeatherMixin {
 @Inject(method="renderSnowAndRain",at=@At("HEAD"),cancellable=true)
 private void gadgets$rvShelter(LightTexture light,float partial,double x,double y,double z,CallbackInfo ci){
  var l=Minecraft.getInstance().level;if(l==null)return;Vec3 p=new Vec3(x,y,z);
  for(var e:l.entitiesForRendering())if(e instanceof RvEntity rv&&rv.inside(p)){ci.cancel();return;}
 }
}
