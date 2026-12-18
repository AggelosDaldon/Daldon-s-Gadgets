package com.daldon.gadgets.client;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

/** Pose only the arm that holds our staff; the other arm keeps its normal animation. */
public final class HikingStickClient implements IClientItemExtensions {
    private static final HumanoidModel.ArmPose STAFF_POSE = HumanoidModel.ArmPose.create(
            "DALDONS_HIKING_STICK", false, (model, entity, side) -> {
                boolean right = side == HumanoidArm.RIGHT;
                ModelPart arm = right ? model.rightArm : model.leftArm;
                // Extend out from the torso and reach slightly forward.
                arm.xRot = -0.42F;
                arm.yRot = right ? -0.06F : 0.06F;
                arm.zRot = right ? 0.32F : -0.32F;
            });

    @Override
    public HumanoidModel.ArmPose getArmPose(LivingEntity entity, InteractionHand hand, ItemStack stack) {
        return STAFF_POSE;
    }
}
