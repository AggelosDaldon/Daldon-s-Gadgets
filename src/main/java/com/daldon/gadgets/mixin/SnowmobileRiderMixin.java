package com.daldon.gadgets.mixin;
import com.daldon.gadgets.SnowmobileEntity;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(HumanoidModel.class)
public abstract class SnowmobileRiderMixin {
    @Inject(method="setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V",at=@At("TAIL"))
    private void gadgets$snowmobileArms(LivingEntity entity,float swing,float amount,float age,float yaw,float pitch,CallbackInfo ci){
        if(!(entity instanceof Player)||!(entity.getVehicle() instanceof SnowmobileEntity sled))return;
        HumanoidModel<?> model=(HumanoidModel<?>)(Object)this;
        model.body.xRot=0;model.body.yRot=0;model.body.zRot=0;
        model.rightArm.xRot=-1.18F;model.leftArm.xRot=-1.18F;
        float turn=sled.steer()*0.256F;
        gadgets$aim(model.rightArm,-1,turn);
        gadgets$aim(model.leftArm,1,turn);
        model.rightLeg.xRot=-1.12F;model.leftLeg.xRot=-1.12F;
        model.rightLeg.yRot=0.20F;model.leftLeg.yRot=-0.20F;
        model.rightLeg.zRot=0.09F;model.leftLeg.zRot=-0.09F;
    }
    @Unique private static void gadgets$aim(net.minecraft.client.model.geom.ModelPart arm,int side,float turn){
        // Grip centers relative to the steering pivot, transformed to player pixels.
        double gripX=side*4.6*Math.cos(turn);
        double gripZ=-side*4.6*Math.sin(turn)-1.0;
        double scale=SnowmobileEntity.MODEL_SCALE/0.9375;
        double x=gripX*scale-arm.x;
        double y=(3.5-24)*scale+SnowmobileEntity.SEAT_Y*16/0.9375+24-arm.y;
        double z=gripZ*scale-SnowmobileEntity.SEAT_Z*16/0.9375-arm.z;
        arm.xRot=(float)Math.atan2(z,y);
        arm.yRot=0;
        arm.zRot=(float)-Math.atan2(x,Math.hypot(y,z));
    }
}

