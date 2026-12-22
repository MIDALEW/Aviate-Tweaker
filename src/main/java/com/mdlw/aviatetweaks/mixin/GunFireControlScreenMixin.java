package com.mdlw.aviatetweaks.mixin;

import com.mdlw.aviatetweaks.client.ModifierKeys;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(targets = "com.cappe.aviate.client.GunFireControlScreen")
public abstract class GunFireControlScreenMixin {
    @Redirect(
            method = "adjustValue",
            at = @At(value = "INVOKE", target = "Lcom/cappe/aviate/client/GunFireControlScreen;hasShiftDown()Z", ordinal = 0))
    private static boolean aviate_tweaks$shift0() {
        return ModifierKeys.shift();
    }
}
