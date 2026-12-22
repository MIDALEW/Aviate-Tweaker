package com.mdlw.aviatetweaks.client;

import com.mdlw.aviatetweaks.AviateTweaks;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import org.lwjgl.glfw.GLFW;

@EventBusSubscriber(modid = AviateTweaks.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ModifierKeys {
    public static final String CATEGORY = "key.categories.aviate_tweaks";

    public static final KeyMapping ALT = new KeyMapping(
            "key.aviate_tweaks.modifier_alt", InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_LEFT_ALT, CATEGORY);

    public static final KeyMapping CONTROL = new KeyMapping(
            "key.aviate_tweaks.modifier_control", InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_LEFT_CONTROL, CATEGORY);

    public static final KeyMapping SHIFT = new KeyMapping(
            "key.aviate_tweaks.modifier_shift", InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_LEFT_SHIFT, CATEGORY);

    public static final KeyMapping UNDO = new KeyMapping(
            "key.aviate_tweaks.undo", InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_Z, CATEGORY);

    private ModifierKeys() {
    }

    @SubscribeEvent
    public static void register(RegisterKeyMappingsEvent event) {
        event.register(ALT);
        event.register(CONTROL);
        event.register(SHIFT);
        event.register(UNDO);
    }

    public static boolean alt() {
        return ALT.isDown();
    }

    public static boolean control() {
        return CONTROL.isDown();
    }

    public static boolean shift() {
        return SHIFT.isDown();
    }

    public static boolean keyDown(long window, int key) {
        if (key == GLFW.GLFW_KEY_Z) {
            return UNDO.isDown();
        }
        return InputConstants.isKeyDown(window, key);
    }
}
