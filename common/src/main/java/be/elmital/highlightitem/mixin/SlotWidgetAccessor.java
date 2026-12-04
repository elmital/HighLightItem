package be.elmital.highlightitem.mixin;

import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(SlotWidget.class)
public interface SlotWidgetAccessor {
    @Accessor("SLOT_HIGHLIGHT_FRONT_SPRITE")
    static Identifier vanillaSprite() {
        throw new AssertionError();
    }
}
