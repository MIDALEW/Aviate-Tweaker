package com.mdlw.aviatetweaks.mixin;

import com.mdlw.aviatetweaks.client.ModifierKeys;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(targets = "com.cappe.aviate.client.WingShapeEditorOverlay")
public abstract class WingShapeEditorOverlayMixin {
    @Redirect(
            method = "step",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;hasControlDown()Z", ordinal = 0))
    private static boolean aviate_tweaks$control0() {
        return ModifierKeys.control();
    }

    @Redirect(
            method = "onScroll",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;hasAltDown()Z", ordinal = 0))
    private static boolean aviate_tweaks$alt0() {
        return ModifierKeys.alt();
    }

    @Redirect(
            method = "onRenderGui",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;hasControlDown()Z", ordinal = 0))
    private static boolean aviate_tweaks$control1() {
        return ModifierKeys.control();
    }

    @Redirect(
            method = "onClientTick",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;hasControlDown()Z", ordinal = 0))
    private static boolean aviate_tweaks$control2() {
        return ModifierKeys.control();
    }

    @Redirect(
            method = "onClientTick",
            at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/platform/InputConstants;isKeyDown(JI)Z", ordinal = 0))
    private static boolean aviate_tweaks$keyDown0(long window, int key) {
        return ModifierKeys.keyDown(window, key);
    }
}
