package com.mdlw.aviatetweaks.mixin;

import com.mdlw.aviatetweaks.client.ModifierKeys;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(targets = "com.cappe.aviate.client.AirframeAdjustmentOverlay$DragState")
public abstract class AirframeAdjustmentOverlayDragStateMixin {
    @Redirect(
            method = "apply",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;hasControlDown()Z", ordinal = 0))
    private static boolean aviate_tweaks$control0() {
        return ModifierKeys.control();
    }

    @Redirect(
            method = "apply",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;hasControlDown()Z", ordinal = 1))
    private static boolean aviate_tweaks$control1() {
        return ModifierKeys.control();
    }
}
