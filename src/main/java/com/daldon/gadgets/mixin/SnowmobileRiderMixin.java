package com.daldon.gadgets.mixin;
import com.daldon.gadgets.SnowmobileEntity;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(HumanoidModel.class)
public abstract class SnowmobileRiderMixin {
    @Inject(method="setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V",at=@At("TAIL"))
    private void gadgets$snowmobileArms(LivingEntity entity,float swing,float amount,float age,float yaw,float pitch,CallbackInfo ci){
        if(!(entity instanceof Player)||!(entity.getVehicle() instanceof SnowmobileEntity sled))return;
        HumanoidModel<?> model=(HumanoidModel<?>)(Object)this;
        float turn=sled.steer()*0.13F;
        model.rightArm.xRot=-1.06F;model.leftArm.xRot=-1.06F;
        model.rightArm.yRot=-0.10F+turn;model.leftArm.yRot=0.10F+turn;
        model.rightArm.zRot=-0.08F;model.leftArm.zRot=0.08F;
        model.body.yRot=0;
    }
}
