package com.mdlw.aviatetweaks.client;

import com.mdlw.aviatetweaks.AviateTweaks;
import java.util.List;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@EventBusSubscriber(modid = AviateTweaks.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class MixinVerifier {
    private static final Logger LOGGER = LoggerFactory.getLogger("aviate_tweaks");

    private static final List<String> TARGETS = List.of(
            "dev.ryanhcode.sable.sublevel.entity_collision.SubLevelEntityCollision",
            "com.cappe.aviate.client.AirfoilDiagramScreen",
            "com.cappe.aviate.client.AirframeAdjustmentOverlay$DragState",
            "com.cappe.aviate.client.BrushColourScreen",
            "com.cappe.aviate.client.CableEditorControls",
            "com.cappe.aviate.client.CableModuleOverlay",
            "com.cappe.aviate.client.GearAdjustmentOverlay$Drag",
            "com.cappe.aviate.client.GearAdjustmentOverlay$WheelDrag",
            "com.cappe.aviate.client.GunAlignmentScreen",
            "com.cappe.aviate.client.GunFireControlScreen",
            "com.cappe.aviate.client.GunMountRenderer",
            "com.cappe.aviate.client.Rangefinder",
            "com.cappe.aviate.client.RatchetPanel",
            "com.cappe.aviate.client.RedstoneMotorScreen",
            "com.cappe.aviate.client.StencilClient",
            "com.cappe.aviate.client.StencilScreen",
            "com.cappe.aviate.client.ValueSliderScreen",
            "com.cappe.aviate.client.WingShapeEditorOverlay"
    );

    private MixinVerifier() {
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        if (!Boolean.getBoolean("aviate_tweaks.verify_mixins")) {
            return;
        }
        ClassLoader loader = MixinVerifier.class.getClassLoader();
        for (String target : TARGETS) {
            try {
                Class.forName(target, false, loader);
                LOGGER.info("[aviate_tweaks] loaded mixin target {}", target);
            } catch (Throwable t) {
                LOGGER.error("[aviate_tweaks] could not load mixin target {}", target, t);
            }
        }
    }
}
