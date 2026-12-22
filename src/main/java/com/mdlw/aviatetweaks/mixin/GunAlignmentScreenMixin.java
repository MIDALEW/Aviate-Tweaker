package com.mdlw.aviatetweaks.mixin;

import com.mdlw.aviatetweaks.client.ModifierKeys;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(targets = "com.cappe.aviate.client.GunAlignmentScreen")
public abstract class GunAlignmentScreenMixin {
    @Redirect(
            method = "stepFore",
            at = @At(value = "INVOKE", target = "Lcom/cappe/aviate/client/GunAlignmentScreen;hasShiftDown()Z", ordinal = 0))
    private static boolean aviate_tweaks$shift0() {
        return ModifierKeys.shift();
    }

    @Redirect(
            method = "stepSide",
            at = @At(value = "INVOKE", target = "Lcom/cappe/aviate/client/GunAlignmentScreen;hasShiftDown()Z", ordinal = 0))
    private static boolean aviate_tweaks$shift1() {
        return ModifierKeys.shift();
    }

    @Redirect(
            method = "stepHeight",
            at = @At(value = "INVOKE", target = "Lcom/cappe/aviate/client/GunAlignmentScreen;hasShiftDown()Z", ordinal = 0))
    private static boolean aviate_tweaks$shift2() {
        return ModifierKeys.shift();
    }

    @Redirect(
            method = "lambda$rebuildHitboxes$9",
            at = @At(value = "INVOKE", target = "Lcom/cappe/aviate/client/GunAlignmentScreen;hasShiftDown()Z", ordinal = 0))
    private static boolean aviate_tweaks$shift3() {
        return ModifierKeys.shift();
    }

    @Redirect(
            method = "lambda$rebuildHitboxes$8",
            at = @At(value = "INVOKE", target = "Lcom/cappe/aviate/client/GunAlignmentScreen;hasShiftDown()Z", ordinal = 0))
    private static boolean aviate_tweaks$shift4() {
        return ModifierKeys.shift();
    }

    @Redirect(
            method = "lambda$rebuildHitboxes$4",
            at = @At(value = "INVOKE", target = "Lcom/cappe/aviate/client/GunAlignmentScreen;hasShiftDown()Z", ordinal = 0))
    private static boolean aviate_tweaks$shift5() {
        return ModifierKeys.shift();
    }

    @Redirect(
            method = "lambda$rebuildHitboxes$3",
            at = @At(value = "INVOKE", target = "Lcom/cappe/aviate/client/GunAlignmentScreen;hasShiftDown()Z", ordinal = 0))
    private static boolean aviate_tweaks$shift6() {
        return ModifierKeys.shift();
    }
}
