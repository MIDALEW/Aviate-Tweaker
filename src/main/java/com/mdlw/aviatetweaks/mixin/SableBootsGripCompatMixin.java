package com.mdlw.aviatetweaks.mixin;

import com.cappe.aviate.content.AviatorWear;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.entity.Entity;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(targets = "dev.ryanhcode.sable.sublevel.entity_collision.SubLevelEntityCollision")
public abstract class SableBootsGripCompatMixin {
    private static final String CONSTANTS = "Ldev/ryanhcode/sable/sublevel/entity_collision/SubLevelCollisionConstants;";

    @ModifyExpressionValue(
            method = "collide",
            at = @At(
                    value = "FIELD",
                    target = CONSTANTS + "VERTICAL_COLLISION_MIN_DOT:D",
                    opcode = Opcodes.GETSTATIC),
            require = 0)
    private static double aviate_tweaks$gripStands(double original, @Local(argsOnly = true) Entity entity) {
        return AviatorWear.grips(entity) ? AviatorWear.GRIP_STANDS : original;
    }

    @ModifyExpressionValue(
            method = "collide",
            at = @At(
                    value = "FIELD",
                    target = CONSTANTS + "WALKABLE_SLOPE_MIN_DOT:D",
                    opcode = Opcodes.GETSTATIC),
            require = 0)
    private static double aviate_tweaks$gripHolds(double original, @Local(argsOnly = true) Entity entity) {
        return AviatorWear.grips(entity) ? AviatorWear.GRIP_HOLDS : original;
    }
}
