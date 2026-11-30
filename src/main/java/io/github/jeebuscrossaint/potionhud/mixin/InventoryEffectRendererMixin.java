package io.github.jeebuscrossaint.potionhud.mixin;

import io.github.jeebuscrossaint.potionhud.config.PotionHUDConfig;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.InventoryEffectRenderer;
import net.minecraft.inventory.Container;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Vanilla pushes the inventory 60px right and lists effects beside it whenever
 * one is active. With the HUD on that list is redundant, so skip both: keep the
 * inventory centered and never flag effects as present, which is what drawScreen
 * checks before drawing them.
 */
@Mixin(InventoryEffectRenderer.class)
public abstract class InventoryEffectRendererMixin extends GuiContainer {
    @Shadow
    private boolean hasActivePotionEffects;

    public InventoryEffectRendererMixin(Container container) {
        super(container);
    }

    @Inject(method = "updateActivePotionEffects", at = @At("HEAD"), cancellable = true)
    private void potionhud$keepCentered(CallbackInfo ci) {
        if (PotionHUDConfig.hidingInventoryEffects()) {
            this.guiLeft = (this.width - this.xSize) / 2;
            this.hasActivePotionEffects = false;
            ci.cancel();
        }
    }
}
