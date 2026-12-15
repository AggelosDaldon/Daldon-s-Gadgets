package com.daldon.gadgets.mixin;
import com.daldon.gadgets.client.BoardScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
@Mixin(GuiGraphics.class)
public abstract class GuiTextMixin {
    @ModifyVariable(method={
        "drawString(Lnet/minecraft/client/gui/Font;Ljava/lang/String;IIIZ)I",
        "drawString(Lnet/minecraft/client/gui/Font;Lnet/minecraft/util/FormattedCharSequence;IIIZ)I"
    },at=@At("HEAD"),argsOnly=true,ordinal=0)
    private boolean gadgets$noBoardShadow(boolean original) {
        return !(Minecraft.getInstance().screen instanceof BoardScreen)&&original;
    }
}
