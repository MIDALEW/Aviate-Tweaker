package com.mdlw.aviatetweaks.mixin;

import com.mdlw.aviatetweaks.client.ModifierKeys;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(targets = "com.cappe.aviate.client.BrushColourScreen")
public abstract class BrushColourScreenMixin {
    @Redirect(
            method = "mouseScrolled",
            at = @At(value = "INVOKE", target = "Lcom/cappe/aviate/client/BrushColourScreen;hasShiftDown()Z", ordinal = 0))
    private static boolean aviate_tweaks$shift0() {
        return ModifierKeys.shift();
    }

    @Redirect(
            method = "keyPressed",
            at = @At(value = "INVOKE", target = "Lcom/cappe/aviate/client/BrushColourScreen;hasControlDown()Z", ordinal = 0))
    private static boolean aviate_tweaks$control0() {
        return ModifierKeys.control();
    }

    @Redirect(
            method = "keyPressed",
            at = @At(value = "INVOKE", target = "Lcom/cappe/aviate/client/BrushColourScreen;hasControlDown()Z", ordinal = 1))
    private static boolean aviate_tweaks$control1() {
        return ModifierKeys.control();
    }
}
