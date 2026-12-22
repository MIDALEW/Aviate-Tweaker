package com.mdlw.aviatetweaks.mixin;

import com.mdlw.aviatetweaks.client.ModifierKeys;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(targets = "com.cappe.aviate.client.GunMountRenderer")
public abstract class GunMountRendererMixin {
    @Redirect(
            method = "onMouseScroll",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;hasAltDown()Z", ordinal = 0))
    private static boolean aviate_tweaks$alt0() {
        return ModifierKeys.alt();
    }
}
