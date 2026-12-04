package be.elmital.highlightitem.mixin;

import be.elmital.highlightitem.Colors;
import be.elmital.highlightitem.Configurator;
import be.elmital.highlightitem.HighLightItemCommon;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(SlotWidget.class)
public abstract class SlotWidgetMixin extends AbstractWidget {
    public SlotWidgetMixin(int x, int y, int width, int height, Component message) {
        super(x, y, width, height, message);
    }

    @ModifyExpressionValue(method = "extractSlotHighlight", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/inventory/SlotWidget;isHovered()Z"))
    private boolean highlightItem$modifyCheck(boolean original) {
        return HighLightItemCommon.toDrawFromMod || original;
    }

    @ModifyArgs(method = "extractSlotHighlight", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lnet/minecraft/client/gui/GuiPipeline;Lnet/minecraft/resources/Identifier;IIII)V"))
    private void highlightItem$colorize(Args args) {
        if (HighLightItemCommon.toDrawFromMod) {
            if (Configurator.COLOR == Colors.HighLightColor.DEFAULT.colorInteger()) {
                args.set(2, getX() - 4);
                args.set(3, getY() - 4);
            } else {
                args.set(2, getX());
                args.set(3, getY());
                args.set(4, getX() + 16);
                args.set(5, getY() + 16);
            }
        }
    }
}
