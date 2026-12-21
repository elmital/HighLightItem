/*
 *  This file is part of the HighLightItem distribution (https://github.com/elmital/HighLightItem).
 *
 *  HighLightItem minecraft mod
 *  Copyright (C) 2022  elmital
 *
 *  This program is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  This program is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with this program.  If not, see <https://www.gnu.org/licenses/>.
 *
 *
 */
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
    private void highlightItem$modifyCoordinates(Args args) {
        if (HighLightItemCommon.toDrawFromMod) {
            if (Configurator.COLOR == Colors.HighLightColor.DEFAULT.colorInteger()) {
                args.set(2, getX() - 3);
                args.set(3, getY() - 3);
            } else {
                args.set(2, getX() + 1);
                args.set(3, getY() + 1);
                args.set(4, getX() + 17);
                args.set(5, getY() + 17);
            }
        }
    }
}
