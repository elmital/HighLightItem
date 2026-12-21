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

import be.elmital.highlightitem.Configurator;
import be.elmital.highlightitem.Constants;
import be.elmital.highlightitem.HighLightItemCommon;
import be.elmital.highlightitem.ItemComparator;
import be.elmital.highlightitem.UnsupportedMinecraftClassOperationException;
import be.elmital.highlightitem.utils.Utils;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.inventory.SlotGroup;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;


@Mixin(AbstractContainerScreen.class)
public abstract class AbstractContainerScreenMixin {
	@Shadow
	protected abstract SlotWidget getHoveredSlot();

	@Unique private boolean highLightItem$compatible;

	@Inject(method = "<init>(Lnet/minecraft/world/inventory/AbstractContainerMenu;Lnet/minecraft/world/entity/player/Inventory;Lnet/minecraft/network/chat/Component;II)V", at	= @At(value = "TAIL"))
	private void highLightItem$checkCompatibility(CallbackInfo ci, @Local(argsOnly = true) AbstractContainerMenu menu) {
		// Check possible incompatibility
		try {
			Utils.isInPlayerInventory(menu.getSlot(0), (AbstractContainerScreen<? extends AbstractContainerMenu>) (Object) this);
			this.highLightItem$compatible = true;
		} catch (UnsupportedMinecraftClassOperationException e) {
			this.highLightItem$compatible = false;
			Constants.LOG.error("Unsupported Class found!", e);
		} catch (UnsupportedOperationException e) {
			// Change Screen context value if the Screen context is set to non default value
			if (!Configurator.SCREEN_CONTEXT.equals(Configurator.ScreenContext.EVERYWHERE) || !Configurator.SCREEN_CONTEXT.equals(Configurator.ScreenContext.EXCLUDE_CREATIVE)) {
				Configurator.SCREEN_CONTEXT = Configurator.ScreenContext.EXCLUDE_CREATIVE;
				Minecraft.getInstance().player.sendSystemMessage(Component.literal("The option for Screen limitation have been deactivated due to a compatibility issue! Please, check your logs and report it to the HighLightItem issue tracker.").withColor(TextColor.RED));
			}

			this.highLightItem$compatible = false;
			Constants.LOG.error("Unsupported Class found!", e);
		}
	}

	@WrapOperation(method = "extractSlots", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/inventory/SlotGroup;extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V"))
	private void highLightItem$drawSlotsHighlight(SlotGroup group, GuiGraphicsExtractor guiGraphicsExtractor, Operation<Void> original) {
		original.call(group, guiGraphicsExtractor);

		if (!Configurator.TOGGLE) {
			return;
		}

		if (this.getHoveredSlot() == null)
			return;

		for (SlotWidget slot : group.children()) {
			if (this.getHoveredSlot().equals(slot))  {
				if (!slot.slot().isHighlightable())
					continue;
				if (Configurator.COLOR_HOVERED.equals(Configurator.ColorHoveredOptions.COLORED) || (Configurator.COLOR_HOVERED.equals(Configurator.ColorHoveredOptions.COLORED_NOT_EMPTY) && !slot.slot().getItem().isEmpty())) {
					HighLightItemCommon.toDrawFromMod = true;
					slot.extractSlotHighlight(guiGraphicsExtractor, SlotWidgetAccessor.vanillaSprite());
					HighLightItemCommon.toDrawFromMod = false;
				} else if (Configurator.COLOR_HOVERED.equals(Configurator.ColorHoveredOptions.VANILLA_COLORED) || (Configurator.COLOR_HOVERED.equals(Configurator.ColorHoveredOptions.VANILLA_COLORED_NOT_EMPTY) && !slot.slot().getItem().isEmpty())) {
					slot.extractSlotHighlight(guiGraphicsExtractor, SlotWidgetAccessor.vanillaSprite());
				}
				continue;
			}

			if (!slot.isActive() || slot.slot().getItem().isEmpty())
				continue;

			if (highLightItem$shouldSkip(slot.slot()))
				continue;

			if (ItemComparator.test(Configurator.COMPARATOR, getHoveredSlot().slot().getItem(), slot.slot().getItem())) {
				HighLightItemCommon.toDrawFromMod = true;
				slot.extractSlotHighlight(guiGraphicsExtractor, SlotWidgetAccessor.vanillaSprite());
				HighLightItemCommon.toDrawFromMod = false;
			}
		}
	}

	@Unique
    @SuppressWarnings("ConstantConditions")
	private boolean highLightItem$shouldSkip(Slot slot) {
		if (!this.highLightItem$compatible)
			return false;

		if (Configurator.SCREEN_CONTEXT.equals(Configurator.ScreenContext.EVERYWHERE))
			return false;

		if (Configurator.SCREEN_CONTEXT.excludeCreativeScreen() && CreativeModeInventoryScreen.class.isInstance(this))
			return true;

		try {
			if (Configurator.SCREEN_CONTEXT.inContainer() && Utils.isInPlayerInventory(slot, (AbstractContainerScreen<? extends AbstractContainerMenu>) (Object) this))
				return true;

			if (Configurator.SCREEN_CONTEXT.inPlayerInventoryPart() && !Utils.isInPlayerInventory(slot, (AbstractContainerScreen<? extends AbstractContainerMenu>) (Object) this))
				return true;
		} catch (UnsupportedOperationException _) {}

		return false;
	}

	@Inject(method = "keyPressed", at = @At("RETURN"))
	private void highLightItem$onKeyPressed(KeyEvent input, CallbackInfoReturnable<Boolean> info) {
		if (((AbstractContainerScreen<? extends AbstractContainerMenu>) (Object) this) instanceof CreativeModeInventoryScreen creaScreen && creaScreen.isInputCaptured())
			return;

		if (Configurator.TOGGLE_BIND.matches(input)) {
			HighLightItemCommon.configurator.updateToggle(Minecraft.getInstance().player, Configurator.NotificationContext.ON_SCREEN);
			return;
		}

		if (!Configurator.TOGGLE)
			return;

		if (Configurator.COLOR_HOVERED_BIND.matches(input)) {
			HighLightItemCommon.configurator.changeColorHovered(Minecraft.getInstance().player, Configurator.NotificationContext.ON_SCREEN);
			return;
		}

		if (Configurator.COMPARATOR_BIND.matches(input))
			HighLightItemCommon.configurator.changeMode(Minecraft.getInstance().player, Configurator.NotificationContext.ON_SCREEN);
	}
}
