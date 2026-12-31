package com.mdlw.aviatetweaks.mixin;

import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(targets = "com.cappe.aviate.content.VirtualCableSpools")
public abstract class BearingGateHostChunkMixin {

	@Redirect(method = "onLevelTick", at = @At(value = "INVOKE", target = "Lcom/cappe/aviate/compat/SableCompat;hostChunkLoaded(Lnet/minecraft/world/level/Level;Ljava/util/UUID;Lnet/minecraft/core/BlockPos;)Z", ordinal = 0))
	private static boolean aviateTweaks$hostChunkLoadedEndpointPos(Level level, UUID spaceId, BlockPos pos) {
		return hostChunkLoaded(level, pos);
	}

	@Redirect(method = "onLevelTick", at = @At(value = "INVOKE", target = "Lcom/cappe/aviate/compat/SableCompat;hostChunkLoaded(Lnet/minecraft/world/level/Level;Ljava/util/UUID;Lnet/minecraft/core/BlockPos;)Z", ordinal = 1))
	private static boolean aviateTweaks$hostChunkLoadedSupport(Level level, UUID spaceId, BlockPos pos) {
		return hostChunkLoaded(level, pos);
	}

	private static boolean hostChunkLoaded(Level level, BlockPos pos) {
		return level != null && pos != null && level.hasChunkAt(pos);
	}
}
