package com.mdlw.aviatetweaks.mixin;

import com.mdlw.aviatetweaks.client.ModifierKeys;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(targets = "com.cappe.aviate.client.AirfoilDiagramScreen")
public abstract class AirfoilDiagramScreenMixin {
    @Redirect(
            method = "stage",
            at = @At(value = "INVOKE", target = "Lcom/cappe/aviate/client/AirfoilDiagramScreen;hasControlDown()Z", ordinal = 0))
    private static boolean aviate_tweaks$control0() {
        return ModifierKeys.control();
    }

    @Redirect(
            method = "mouseClicked",
            at = @At(value = "INVOKE", target = "Lcom/cappe/aviate/client/AirfoilDiagramScreen;hasShiftDown()Z", ordinal = 0))
    private static boolean aviate_tweaks$shift0() {
        return ModifierKeys.shift();
    }

    @Redirect(
            method = "mouseClicked",
            at = @At(value = "INVOKE", target = "Lcom/cappe/aviate/client/AirfoilDiagramScreen;hasShiftDown()Z", ordinal = 1))
    private static boolean aviate_tweaks$shift1() {
        return ModifierKeys.shift();
    }

    @Redirect(
            method = "layOn",
            at = @At(value = "INVOKE", target = "Lcom/cappe/aviate/client/AirfoilDiagramScreen;hasShiftDown()Z", ordinal = 0))
    private static boolean aviate_tweaks$shift2() {
        return ModifierKeys.shift();
    }

    @Redirect(
            method = "moving",
            at = @At(value = "INVOKE", target = "Lcom/cappe/aviate/client/AirfoilDiagramScreen;hasAltDown()Z", ordinal = 0))
    private static boolean aviate_tweaks$alt0() {
        return ModifierKeys.alt();
    }

    @Redirect(
            method = "planClicked",
            at = @At(value = "INVOKE", target = "Lcom/cappe/aviate/client/AirfoilDiagramScreen;hasShiftDown()Z", ordinal = 0))
    private static boolean aviate_tweaks$shift3() {
        return ModifierKeys.shift();
    }

    @Redirect(
            method = "planClicked",
            at = @At(value = "INVOKE", target = "Lcom/cappe/aviate/client/AirfoilDiagramScreen;hasShiftDown()Z", ordinal = 1))
    private static boolean aviate_tweaks$shift4() {
        return ModifierKeys.shift();
    }

    @Redirect(
            method = "mouseReleased",
            at = @At(value = "INVOKE", target = "Lcom/cappe/aviate/client/AirfoilDiagramScreen;hasShiftDown()Z", ordinal = 0))
    private static boolean aviate_tweaks$shift5() {
        return ModifierKeys.shift();
    }

    @Redirect(
            method = "mouseScrolled",
            at = @At(value = "INVOKE", target = "Lcom/cappe/aviate/client/AirfoilDiagramScreen;hasShiftDown()Z", ordinal = 0))
    private static boolean aviate_tweaks$shift6() {
        return ModifierKeys.shift();
    }

    @Redirect(
            method = "mouseScrolled",
            at = @At(value = "INVOKE", target = "Lcom/cappe/aviate/client/AirfoilDiagramScreen;hasShiftDown()Z", ordinal = 1))
    private static boolean aviate_tweaks$shift7() {
        return ModifierKeys.shift();
    }

    @Redirect(
            method = "mouseScrolled",
            at = @At(value = "INVOKE", target = "Lcom/cappe/aviate/client/AirfoilDiagramScreen;hasAltDown()Z", ordinal = 0))
    private static boolean aviate_tweaks$alt1() {
        return ModifierKeys.alt();
    }

    @Redirect(
            method = "mouseScrolled",
            at = @At(value = "INVOKE", target = "Lcom/cappe/aviate/client/AirfoilDiagramScreen;hasControlDown()Z", ordinal = 0))
    private static boolean aviate_tweaks$control1() {
        return ModifierKeys.control();
    }

    @Redirect(
            method = "keyPressed",
            at = @At(value = "INVOKE", target = "Lcom/cappe/aviate/client/AirfoilDiagramScreen;hasControlDown()Z", ordinal = 0))
    private static boolean aviate_tweaks$control2() {
        return ModifierKeys.control();
    }

    @Redirect(
            method = "keyPressed",
            at = @At(value = "INVOKE", target = "Lcom/cappe/aviate/client/AirfoilDiagramScreen;hasShiftDown()Z", ordinal = 0))
    private static boolean aviate_tweaks$shift8() {
        return ModifierKeys.shift();
    }

    @Redirect(
            method = "keyPressed",
            at = @At(value = "INVOKE", target = "Lcom/cappe/aviate/client/AirfoilDiagramScreen;hasControlDown()Z", ordinal = 1))
    private static boolean aviate_tweaks$control3() {
        return ModifierKeys.control();
    }

    @Redirect(
            method = "keyPressed",
            at = @At(value = "INVOKE", target = "Lcom/cappe/aviate/client/AirfoilDiagramScreen;hasShiftDown()Z", ordinal = 1))
    private static boolean aviate_tweaks$shift9() {
        return ModifierKeys.shift();
    }

    @Redirect(
            method = "keyPressed",
            at = @At(value = "INVOKE", target = "Lcom/cappe/aviate/client/AirfoilDiagramScreen;hasControlDown()Z", ordinal = 2))
    private static boolean aviate_tweaks$control4() {
        return ModifierKeys.control();
    }

    @Redirect(
            method = "keyPressed",
            at = @At(value = "INVOKE", target = "Lcom/cappe/aviate/client/AirfoilDiagramScreen;hasControlDown()Z", ordinal = 3))
    private static boolean aviate_tweaks$control5() {
        return ModifierKeys.control();
    }
}
