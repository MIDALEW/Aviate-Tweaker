package com.mdlw.aviatetweaks.mixin;

import com.mdlw.aviatetweaks.client.ModifierKeys;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(targets = "com.cappe.aviate.client.ValueSliderScreen")
public abstract class ValueSliderScreenMixin {
    @Redirect(
            method = "mouseScrolled",
            at = @At(value = "INVOKE", target = "Lcom/cappe/aviate/client/ValueSliderScreen;hasShiftDown()Z", ordinal = 0))
    private static boolean aviate_tweaks$shift0() {
        return ModifierKeys.shift();
    }

    @Redirect(
            method = "keyPressed",
            at = @At(value = "INVOKE", target = "Lcom/cappe/aviate/client/ValueSliderScreen;hasShiftDown()Z", ordinal = 0))
    private static boolean aviate_tweaks$shift1() {
        return ModifierKeys.shift();
    }

    @Redirect(
            method = "keyPressed",
            at = @At(value = "INVOKE", target = "Lcom/cappe/aviate/client/ValueSliderScreen;hasShiftDown()Z", ordinal = 1))
    private static boolean aviate_tweaks$shift2() {
        return ModifierKeys.shift();
    }
}
