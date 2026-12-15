package com.daldon.gadgets.mixin;
import com.daldon.gadgets.WirelessData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockBehaviour;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(BlockBehaviour.BlockStateBase.class)
public abstract class RedstoneMixin {
    // Vanilla queries the adjacent source in the direction from the receiving block.
    @Inject(method="getSignal",at=@At("RETURN"),cancellable=true)
    private void gadgets$wireless(BlockGetter level,BlockPos source,Direction direction,CallbackInfoReturnable<Integer> cir) {
        if(cir.getReturnValueI()<15 && level instanceof ServerLevel server &&
           WirelessData.powered(server,source.relative(direction.getOpposite()))) cir.setReturnValue(15);
    }
}
