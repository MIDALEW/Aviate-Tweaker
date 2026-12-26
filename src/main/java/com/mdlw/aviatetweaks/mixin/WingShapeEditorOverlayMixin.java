package com.mdlw.aviatetweaks.mixin;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.cappe.aviate.client.EditorFeel;
import com.cappe.aviate.client.EditorOverlays;
import com.cappe.aviate.client.HosePortOverlay;
import com.cappe.aviate.client.RatchetClicks;
import com.cappe.aviate.client.WingShapeEditorOverlay;
import com.cappe.aviate.content.PartPlacement;
import com.cappe.aviate.content.RatchetModes;
import com.cappe.aviate.content.ReinforcedWingBlockEntity;
import com.cappe.aviate.network.SetWingCornerPacket;
import com.cappe.aviate.network.SetWingSkinPacket;
import com.cappe.aviate.network.WingSpanPacket;
import com.mdlw.aviatetweaks.client.ModifierKeys;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Style;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent.Stage;
import net.neoforged.neoforge.network.PacketDistributor;

@Mixin(WingShapeEditorOverlay.class)
public abstract class WingShapeEditorOverlayMixin {

	@Shadow(remap = false)
	private static ReinforcedWingBlockEntity active;

	@Shadow(remap = false)
	private static int hovered;

	@Shadow(remap = false)
	private static boolean attackLatched;

	@Shadow(remap = false)
	private static boolean useLatched;

	@Shadow(remap = false)
	private static boolean airfoil;

	@Shadow(remap = false)
	private static boolean lookingAtWing;

	@Shadow(remap = false)
	private static Set<Long> UNLINKED;

	@Shadow(remap = false)
	private static long cornerKey(ReinforcedWingBlockEntity wing, int corner) {
		throw new AssertionError();
	}

	@Shadow(remap = false)
	private static void ensureValidAxis(ReinforcedWingBlockEntity wing, int corner) {
		throw new AssertionError();
	}

	@Shadow(remap = false)
	private static int step() {
		throw new AssertionError();
	}

	@Shadow(remap = false)
	private static int snapped(double units) {
		throw new AssertionError();
	}

	@Redirect(
			method = "step",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/client/gui/screens/Screen;hasControlDown()Z",
					ordinal = 0))
	private static boolean aviate_tweaks$controlStep() {
		return ModifierKeys.control();
	}

	@Unique
	private static Field dragStateField;

	@Unique
	private static Field pinStateField;

	@Unique
	private static Field selectedStateField;

	@Unique
	private static Field dragCornerField;

	@Unique
	private static Field dragGhostField;

	@Unique
	private static Field dragChangedField;

	@Unique
	private static Method dragUpdateFromAimMethod;

	@Unique
	private static Method pinCornerMethod;

	@Unique
	private static Method pinIsMethod;

	@Unique
	private static Method pinWingMethod;

	@Unique
	private static Constructor<?> pinConstructor;

	@Unique
	private static Method dragRevertMethod;

	@Unique
	private static Method curvesRayDistanceMethod;

	@Unique
	private static Method cornerLockedMethod;

	@Unique
	private static Method hoseRenderSelectionBoxMethod;

	@Unique
	private static Method hoseFlushSelectionBoxesMethod;

	@Unique
	private static int allGrayPrimaryColor;

	@Unique
	private static int standardCreateHighlightColor;

	@Unique
	private static int standardCreatePrimaryColor;

	@Unique
	private static Field editAxisField;

	@Unique
	private static Method editAxisChoicesMethod;

	@Unique
	private static volatile boolean accessReady;

	@Unique
	private static final List<Object> selectedPins = new ArrayList<>();

	@Unique
	private static final List<Object> pinnedPins = new ArrayList<>();

	@Unique
	private static ReinforcedWingBlockEntity hoveredWing;

	@Unique
	private static void initAccess() {
		if (accessReady) {
			return;
		}
		synchronized (WingShapeEditorOverlay.class) {
			if (accessReady) {
				return;
			}
			try {
				dragStateField = WingShapeEditorOverlay.class.getDeclaredField("drag");
				dragStateField.setAccessible(true);
				pinStateField = WingShapeEditorOverlay.class.getDeclaredField("pin");
				pinStateField.setAccessible(true);
				selectedStateField = WingShapeEditorOverlay.class.getDeclaredField("selected");
				selectedStateField.setAccessible(true);

				Class<?> dragClass = dragStateField.getType();
				dragCornerField = dragClass.getDeclaredField("corner");
				dragCornerField.setAccessible(true);
				dragGhostField = dragClass.getDeclaredField("ghost");
				dragGhostField.setAccessible(true);
				dragChangedField = dragClass.getDeclaredField("changed");
				dragChangedField.setAccessible(true);
				dragUpdateFromAimMethod = dragClass.getDeclaredMethod(
						"updateFromAim",
						ReinforcedWingBlockEntity.class,
						Vec3.class,
						Vec3.class);
				dragUpdateFromAimMethod.setAccessible(true);

				Class<?> pinClass = pinStateField.getType();
				pinCornerMethod = pinClass.getDeclaredMethod("corner");
				pinCornerMethod.setAccessible(true);
				pinIsMethod = pinClass.getDeclaredMethod(
						"is",
						ReinforcedWingBlockEntity.class,
						int.class);
				pinIsMethod.setAccessible(true);
				pinWingMethod = pinClass.getDeclaredMethod("wing");
				pinWingMethod.setAccessible(true);
				pinConstructor = pinClass.getDeclaredConstructor(
						BlockPos.class,
						boolean.class,
						int.class);
				pinConstructor.setAccessible(true);
				editAxisField = WingShapeEditorOverlay.class.getDeclaredField("editAxis");
				editAxisField.setAccessible(true);
				Class<?> editAxisClass = editAxisField.getType();
				editAxisChoicesMethod = editAxisClass.getDeclaredMethod(
						"choices",
						boolean.class,
						boolean.class);
				editAxisChoicesMethod.setAccessible(true);
				dragRevertMethod = dragClass.getDeclaredMethod(
						"revert",
						ReinforcedWingBlockEntity.class);
				dragRevertMethod.setAccessible(true);

				Class<?> curvesClass = Class.forName("com.cappe.aviate.client.Curves");
				curvesRayDistanceMethod = curvesClass.getDeclaredMethod(
						"rayDistance",
						Vec3.class,
						Vec3.class,
						Vec3.class,
						double.class);
				curvesRayDistanceMethod.setAccessible(true);

				cornerLockedMethod = ReinforcedWingBlockEntity.class.getDeclaredMethod(
						"cornerLocked",
						int.class);
				cornerLockedMethod.setAccessible(true);

				Class<?> paletteClass = Class.forName("net.createmod.catnip.lang.FontHelper$Palette");
				Field allGrayField = paletteClass.getDeclaredField("ALL_GRAY");
				Field standardCreateField = paletteClass.getDeclaredField("STANDARD_CREATE");
				Method primaryMethod = paletteClass.getDeclaredMethod("primary");
				Method highlightMethod = paletteClass.getDeclaredMethod("highlight");
				allGrayPrimaryColor = ((Style) primaryMethod.invoke(allGrayField.get(null)))
						.getColor()
						.getValue();
				standardCreateHighlightColor = ((Style) highlightMethod
						.invoke(standardCreateField.get(null)))
						.getColor()
						.getValue();
				standardCreatePrimaryColor = ((Style) primaryMethod
						.invoke(standardCreateField.get(null)))
						.getColor()
						.getValue();

				hoseRenderSelectionBoxMethod = HosePortOverlay.class.getDeclaredMethod(
						"renderSelectionBox",
						PoseStack.class,
						MultiBufferSource.BufferSource.class,
						Vec3.class,
						BlockEntity.class,
						AABB.class,
						int.class,
						float.class);
				hoseRenderSelectionBoxMethod.setAccessible(true);
				hoseFlushSelectionBoxesMethod = HosePortOverlay.class.getDeclaredMethod(
						"flushSelectionBoxes",
						MultiBufferSource.BufferSource.class);
				hoseFlushSelectionBoxesMethod.setAccessible(true);

				accessReady = true;
			} catch (ReflectiveOperationException e) {
				throw new IllegalStateException("Failed to resolve Aviate rendering members", e);
			}
		}
	}

	@Unique
	private static Object getState(Field field) {
		try {
			return field.get(null);
		} catch (IllegalAccessException e) {
			throw new IllegalStateException(e);
		}
	}

	@Unique
	private static void setState(Field field, Object value) {
		try {
			field.set(null, value);
		} catch (IllegalAccessException e) {
			throw new IllegalStateException(e);
		}
	}

	@Unique
	private static void clearState(Field field) {
		setState(field, null);
	}

	@Unique
	private static Object newPin(BlockPos pos, boolean friend, int corner) {
		try {
			return pinConstructor.newInstance(pos, friend, corner);
		} catch (ReflectiveOperationException e) {
			throw new IllegalStateException(e);
		}
	}

	@Unique
	private static void dragRevert(Object drag, ReinforcedWingBlockEntity wing) {
		try {
			dragRevertMethod.invoke(drag, wing);
		} catch (ReflectiveOperationException e) {
			throw new IllegalStateException(e);
		}
	}

	@Unique
	private static int dragCorner(Object drag) {
		try {
			return dragCornerField.getInt(drag);
		} catch (IllegalAccessException e) {
			throw new IllegalStateException(e);
		}
	}

	@Unique
	private static float[] dragGhost(Object drag) {
		try {
			return (float[]) dragGhostField.get(drag);
		} catch (IllegalAccessException e) {
			throw new IllegalStateException(e);
		}
	}

	@Unique
	private static boolean dragChanged(Object drag) {
		try {
			return dragChangedField.getBoolean(drag);
		} catch (IllegalAccessException e) {
			throw new IllegalStateException(e);
		}
	}

	@Unique
	private static void dragUpdateFromAim(
			Object drag,
			ReinforcedWingBlockEntity wing,
			Vec3 eye,
			Vec3 end) {
		try {
			dragUpdateFromAimMethod.invoke(drag, wing, eye, end);
		} catch (ReflectiveOperationException e) {
			throw new IllegalStateException(e);
		}
	}

	@Unique
	private static int pinCorner(Object pin) {
		try {
			return (Integer) pinCornerMethod.invoke(pin);
		} catch (ReflectiveOperationException e) {
			throw new IllegalStateException(e);
		}
	}

	@Unique
	private static boolean pinIs(
			Object pin,
			ReinforcedWingBlockEntity wing,
			int corner) {
		try {
			return (Boolean) pinIsMethod.invoke(pin, wing, corner);
		} catch (ReflectiveOperationException e) {
			throw new IllegalStateException(e);
		}
	}

	@Unique
	private static ReinforcedWingBlockEntity pinWing(Object pin) {
		try {
			return (ReinforcedWingBlockEntity) pinWingMethod.invoke(pin);
		} catch (ReflectiveOperationException e) {
			throw new IllegalStateException(e);
		}
	}

	@Unique
	private static boolean cornerLocked(
			ReinforcedWingBlockEntity wing,
			int corner) {
		try {
			return (Boolean) cornerLockedMethod.invoke(wing, corner);
		} catch (ReflectiveOperationException e) {
			throw new IllegalStateException(e);
		}
	}

	@Unique
	private static double rayDistance(
			Vec3 start,
			Vec3 end,
			Vec3 point,
			double radius) {
		try {
			return (Double) curvesRayDistanceMethod.invoke(null, start, end, point, radius);
		} catch (ReflectiveOperationException e) {
			throw new IllegalStateException(e);
		}
	}

	@Unique
	private static void renderSelectionBox(
			PoseStack poses,
			MultiBufferSource.BufferSource buffers,
			Vec3 camera,
			BlockEntity owner,
			AABB box,
			int color,
			float partial) {
		try {
			hoseRenderSelectionBoxMethod.invoke(null, poses, buffers, camera, owner, box, color, partial);
		} catch (ReflectiveOperationException e) {
			throw new IllegalStateException(e);
		}
	}

	@Unique
	private static void flushSelectionBoxes(MultiBufferSource.BufferSource buffers) {
		try {
			hoseFlushSelectionBoxesMethod.invoke(null, buffers);
		} catch (ReflectiveOperationException e) {
			throw new IllegalStateException(e);
		}
	}

	@Unique
	private static boolean wingHasSelectedPin(
			ReinforcedWingBlockEntity wing,
			int corner) {
		for (Object pin : selectedPins) {
			if (pinIs(pin, wing, corner)) {
				return true;
			}
		}
		return false;
	}

	@Unique
	private static boolean wingHasPinnedPin(
			ReinforcedWingBlockEntity wing,
			int corner) {
		for (Object pin : pinnedPins) {
			if (pinIs(pin, wing, corner)) {
				return true;
			}
		}
		return false;
	}

	@Unique
	private static void syncPrimaryStates() {
		setState(selectedStateField,
				selectedPins.isEmpty() ? null : selectedPins.get(0));
		setState(pinStateField,
				pinnedPins.isEmpty() ? null : pinnedPins.get(0));
	}

	@Unique
	private static void reconcileSelection() {
		Object stored = getState(selectedStateField);
		if (stored == null) {
			selectedPins.clear();
		} else if (!selectedPins.contains(stored)) {
			selectedPins.clear();
			selectedPins.add(stored);
		}
		selectedPins.removeIf(pin -> !isValidWing(pinWing(pin)));
		pinnedPins.removeIf(pin -> !isValidWing(pinWing(pin)));
		syncPrimaryStates();
	}

	@Unique
	private static Object[] editAxisChoices(
			ReinforcedWingBlockEntity wing,
			int corner) {
		try {
			return (Object[]) editAxisChoicesMethod.invoke(
					null,
					unlinked(wing, corner),
					cornerLocked(wing, corner));
		} catch (ReflectiveOperationException e) {
			throw new IllegalStateException(e);
		}
	}

	@Unique
	private static String editAxisName() {
		Object axis = getState(editAxisField);
		return axis == null ? "LIFT" : ((Enum<?>) axis).name();
	}

	@Unique
	private static void spanToAllPins(
			ReinforcedWingBlockEntity wing,
			int corner) {
		for (Object pin : new ArrayList<>(pinnedPins)) {
			ReinforcedWingBlockEntity root = pinWing(pin);
			if (root == null || !isValidWing(root)
					|| pinIs(pin, wing, corner)) {
				continue;
			}
			PacketDistributor.sendToServer(
					new WingSpanPacket(
							root.getBlockPos(),
							root.isFriend(),
							(byte) pinCorner(pin),
							wing.getBlockPos(),
							wing.isFriend(),
							(byte) corner),
					new CustomPacketPayload[0]);
		}
	}

	@Shadow(remap = false)
	private static ReinforcedWingBlockEntity lookedAtWing(
			Minecraft mc,
			float partial) {
		throw new AssertionError();
	}

	@Shadow(remap = false)
	private static void renderAirfoils(
			RenderLevelStageEvent event,
			Minecraft mc) {
		throw new AssertionError();
	}

	@Shadow(remap = false)
	private static boolean holdingWrench(Minecraft mc) {
		throw new AssertionError();
	}

	@Shadow(remap = false)
	private static void renderStandaloneOutline(
			RenderLevelStageEvent event,
			ReinforcedWingBlockEntity wing) {
		throw new AssertionError();
	}

	@Shadow(remap = false)
	private static void renderSmoothOutline(
			PoseStack.Pose pose,
			VertexConsumer out,
			ReinforcedWingBlockEntity wing) {
		throw new AssertionError();
	}

	@Shadow(remap = false)
	private static Vec3 handlePoint(
			ReinforcedWingBlockEntity wing,
			int corner) {
		throw new AssertionError();
	}

	@Shadow(remap = false)
	private static Vec3 handlePointLocal(
			ReinforcedWingBlockEntity wing,
			int corner) {
		throw new AssertionError();
	}

	@Shadow(remap = false)
	private static boolean unlinked(
			ReinforcedWingBlockEntity wing,
			int corner) {
		throw new AssertionError();
	}

	@Shadow(remap = false)
	private static void renderGrid(
			PoseStack poses,
			VertexConsumer out,
			ReinforcedWingBlockEntity wing) {
		throw new AssertionError();
	}

	@Shadow(remap = false)
	private static void renderGhost(
			PoseStack.Pose pose,
			VertexConsumer out,
			ReinforcedWingBlockEntity wing,
			float[] points) {
		throw new AssertionError();
	}

	@Shadow(remap = false)
	private static void tagHandle(
			ReinforcedWingBlockEntity wing,
			int corner) {
		throw new AssertionError();
	}

	@Unique
	private static final double PICK_RADIUS = 0.16;
	@Unique
	private static final double REACH_IDLE = 8.0;
	@Unique
	private static final double REACH_DRAGGING = 128.0;
	@Unique
	private static final double HANDLE_RADIUS = 0.047;
	@Unique
	private static final double HANDLE_RADIUS_ACTIVE = 0.06;

	@Unique
	private static final int COLOR_SELECTED = 0x70FF88; // 7405448
	@Unique
	private static final int COLOR_PINNED = 0xE8482E; // 15222830
	@Unique
	private static final int COLOR_UNLINKED_HOVERED = 0x8CC4FF; // 9225471
	@Unique
	private static final int COLOR_UNLINKED = 0x3D8FF2; // 4034546

	@Overwrite(remap = false)
	public static void onRenderLevel(RenderLevelStageEvent event) {
		initAccess();

		if (event.getStage() != Stage.AFTER_BLOCK_ENTITIES) {
			return;
		}

		Minecraft mc = Minecraft.getInstance();

		if (mc.player == null
				|| mc.level == null
				|| mc.screen != null
				|| EditorOverlays.hidden()) {
			resetEditor(false);
			return;
		}

		if (!mc.options.keyAttack.isDown()) {
			attackLatched = false;
		}
		if (!mc.options.keyUse.isDown()) {
			useLatched = false;
		}

		float partial = event.getPartialTick().getGameTimeDeltaPartialTick(false);

		ReinforcedWingBlockEntity looked = lookedAtWing(mc, partial);
		lookingAtWing = looked != null;

		if (airfoil) {
			renderAirfoils(event, mc);
		}

		if (!holdingWrench(mc)) {
			resetEditor(true);
			if (looked != null) {
				renderStandaloneOutline(event, looked);
			}
			return;
		}

		reconcileSelection();
		ReinforcedWingBlockEntity activeWing = resolveActiveWing(looked);

		Object drag = finishDragIfReleased(mc, getState(dragStateField));
		Vec3 eye = mc.player.getEyePosition(partial);
		Vec3 end = eye.add(mc.player.getViewVector(partial)
				.scale(drag == null ? REACH_IDLE : REACH_DRAGGING));

		if (drag != null && activeWing != null && isValidWing(activeWing)) {
			dragUpdateFromAim(drag, activeWing, eye, end);
		}

		hovered = -1;
		hoveredWing = null;
		if (drag != null && activeWing != null) {
			hovered = dragCorner(drag);
			hoveredWing = activeWing;
		} else {
			if (looked != null && isValidWing(looked)) {
				int picked = pickHoveredCorner(looked, eye, end);
				if (picked >= 0) {
					hovered = picked;
					hoveredWing = looked;
				}
			}
			if (hovered < 0 && activeWing != null && isValidWing(activeWing)) {
				int picked = pickHoveredCorner(activeWing, eye, end);
				if (picked >= 0) {
					hovered = picked;
					hoveredWing = activeWing;
				}
			}
		}

		if (activeWing != null && isValidWing(activeWing)) {
			renderActiveWingEditor(event, mc, activeWing, drag, partial);
		}

		if (looked != null
				&& looked != activeWing
				&& isValidWing(looked)) {
			renderPassiveWingEditor(event, mc, looked, partial);
		}

		renderExtraHandleLayer(event, mc, activeWing, looked, partial);
	}

	@Unique
	private static boolean isValidWing(ReinforcedWingBlockEntity wing) {
		return wing != null
				&& !((BlockEntity) wing).isRemoved()
				&& ((BlockEntity) wing).getLevel() != null;
	}

	@Unique
	private static void renderActiveWingEditor(
			RenderLevelStageEvent event,
			Minecraft mc,
			ReinforcedWingBlockEntity wing,
			Object drag,
			float partial) {

		renderLineLayer(event, mc, wing, null, drag);
		renderHandleLayer(event, mc, wing, partial);
	}

	@Unique
	private static void renderPassiveWingEditor(
			RenderLevelStageEvent event,
			Minecraft mc,
			ReinforcedWingBlockEntity wing,
			float partial) {

		renderLineLayer(event, mc, wing, null, null);
		renderHandleLayer(event, mc, wing, partial);
	}

	@Unique
	private static void resetEditor(boolean clearPin) {
		active = null;
		selectedPins.clear();
		clearState(selectedStateField);
		hovered = -1;
		hoveredWing = null;
		clearState(dragStateField);
		if (clearPin) {
			pinnedPins.clear();
			clearState(pinStateField);
		}
	}

	@Unique
	private static ReinforcedWingBlockEntity resolveActiveWing(
			ReinforcedWingBlockEntity looked) {

		Object selected = getState(selectedStateField);
		ReinforcedWingBlockEntity selWing = selected == null ? null : pinWing(selected);

		if (selected != null
				&& (selWing == null || ((BlockEntity) selWing).isRemoved())) {
			clearState(selectedStateField);
			selWing = null;
		}

		active = selWing != null ? selWing : looked;
		return active;
	}

	@Unique
	private static Object finishDragIfReleased(Minecraft mc, Object drag) {
		if (drag != null && !mc.options.keyUse.isDown()) {
			if (dragChanged(drag)) {
				EditorFeel.confirm();
			}
			clearState(dragStateField);
			return null;
		}
		return drag;
	}

	@Unique
	private static int pickHoveredCorner(
			ReinforcedWingBlockEntity wing,
			Vec3 eye,
			Vec3 end) {

		int best = -1;
		double bestDist = Double.POSITIVE_INFINITY;

		for (int corner = 0; corner < 4; corner++) {
			double dist = rayDistance(eye, end, handlePoint(wing, corner), PICK_RADIUS);
			if (Double.isFinite(dist) && dist < bestDist) {
				bestDist = dist;
				best = corner;
			}
		}
		return best;
	}

	@Unique
	private static void renderLineLayer(
			RenderLevelStageEvent event,
			Minecraft mc,
			ReinforcedWingBlockEntity wing,
			ReinforcedWingBlockEntity looked,
			Object drag) {

		PoseStack poses = event.getPoseStack();
		Vec3 camera = event.getCamera().getPosition();

		poses.pushPose();
		poses.translate(-camera.x, -camera.y, -camera.z);

		MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
		VertexConsumer lines = buffers.getBuffer(RenderType.lines());

		if (looked != null) {
			renderSmoothOutline(poses.last(), lines, looked);
		}

		renderGrid(poses, lines, wing);

		if (drag != null && dragGhost(drag) != null) {
			renderGhost(poses.last(), lines, wing, dragGhost(drag));
		}

		buffers.endBatch(RenderType.lines());

		tagHandle(wing, tagCorner(wing, drag));

		poses.popPose();
	}

	@Unique
	private static int tagCorner(ReinforcedWingBlockEntity wing, Object drag) {
		Object selected = getState(selectedStateField);
		if (selected != null && pinIs(selected, wing, pinCorner(selected))) {
			return pinCorner(selected);
		}
		if (drag != null) {
			return dragCorner(drag);
		}
		return hoveredWing == wing ? hovered : -1;
	}

	@Unique
	private static void renderHandleLayer(
			RenderLevelStageEvent event,
			Minecraft mc,
			ReinforcedWingBlockEntity wing,
			float partial) {

		PoseStack poses = event.getPoseStack();
		Vec3 camera = event.getCamera().getPosition();
		MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();

		for (int corner = 0; corner < 4; corner++) {
			boolean isSel = wingHasSelectedPin(wing, corner);
			boolean isPin = wingHasPinnedPin(wing, corner);

			renderHandleBox(
					poses, buffers, camera, wing,
					handlePointLocal(wing, corner),
					isSel || isPin ? HANDLE_RADIUS_ACTIVE : HANDLE_RADIUS,
					handleColor(wing, corner, isSel, isPin),
					partial);
		}

		flushSelectionBoxes(buffers);
	}

	@Unique
	private static void renderExtraHandleLayer(
			RenderLevelStageEvent event,
			Minecraft mc,
			ReinforcedWingBlockEntity activeWing,
			ReinforcedWingBlockEntity lookedWing,
			float partial) {

		List<ReinforcedWingBlockEntity> wings = new ArrayList<>();
		for (Object pin : selectedPins) {
			addExtraWing(wings, pinWing(pin), activeWing, lookedWing);
		}
		for (Object pin : pinnedPins) {
			addExtraWing(wings, pinWing(pin), activeWing, lookedWing);
		}
		if (wings.isEmpty()) {
			return;
		}

		PoseStack poses = event.getPoseStack();
		Vec3 camera = event.getCamera().getPosition();
		MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();

		for (ReinforcedWingBlockEntity wing : wings) {
			for (int corner = 0; corner < 4; corner++) {
				boolean isSel = wingHasSelectedPin(wing, corner);
				boolean isPin = wingHasPinnedPin(wing, corner);
				if (!isSel && !isPin) {
					continue;
				}
				renderHandleBox(
						poses, buffers, camera, wing,
						handlePointLocal(wing, corner),
						HANDLE_RADIUS_ACTIVE,
						handleColor(wing, corner, isSel, isPin),
						partial);
			}
		}

		flushSelectionBoxes(buffers);
	}

	@Unique
	private static void addExtraWing(
			List<ReinforcedWingBlockEntity> wings,
			ReinforcedWingBlockEntity wing,
			ReinforcedWingBlockEntity activeWing,
			ReinforcedWingBlockEntity lookedWing) {
		if (wing == null || !isValidWing(wing)
				|| wing == activeWing || wing == lookedWing
				|| wings.contains(wing)) {
			return;
		}
		wings.add(wing);
	}

	@Unique
	private static void renderHandleBox(
			PoseStack poses,
			MultiBufferSource.BufferSource buffers,
			Vec3 camera,
			BlockEntity owner,
			Vec3 point,
			double radius,
			int color,
			float partial) {

		renderSelectionBox(
				poses, buffers, camera, owner,
				new AABB(
						point.x - radius, point.y - radius, point.z - radius,
						point.x + radius, point.y + radius, point.z + radius),
				color, partial);
	}

	@Unique
	private static int handleColor(
			ReinforcedWingBlockEntity wing,
			int corner,
			boolean isSelected,
			boolean isPinned) {

		if (isSelected) {
			return COLOR_SELECTED;
		}
		if (isPinned) {
			return COLOR_PINNED;
		}

		boolean isHovered = wing == hoveredWing && corner == hovered;

		if (unlinked(wing, corner)) {
			return isHovered ? COLOR_UNLINKED_HOVERED : COLOR_UNLINKED;
		}
		if (cornerLocked(wing, corner) && !isHovered) {
			return allGrayPrimaryColor;
		}
		return isHovered ? standardCreateHighlightColor : standardCreatePrimaryColor;
	}

	@Overwrite(remap = false)
	public static void onInteraction(InputEvent.InteractionKeyMappingTriggered event) {
		initAccess();

		if (!event.isCanceled() && (event.isUseItem() || event.isAttack())) {
			Minecraft mc = Minecraft.getInstance();
			if (mc.player != null && mc.level != null) {
				InteractionHand hand = PartPlacement.isRatchet(mc.player.getMainHandItem())
						? InteractionHand.MAIN_HAND
						: InteractionHand.OFF_HAND;
				ItemStack held = mc.player.getItemInHand(hand);
				if (RatchetModes.shape(held)) {
					reconcileSelection();
					Object drag = getState(dragStateField);
					if (event.isUseItem()) {
						boolean ctrl = ModifierKeys.control();
						boolean air = (mc.hitResult == null
								|| mc.hitResult.getType() == HitResult.Type.MISS)
								&& !lookingAtWing
								&& hoveredWing == null
								&& hovered < 0;
						if (air) {
							if (!selectedPins.isEmpty() || !pinnedPins.isEmpty()) {
								selectedPins.clear();
								pinnedPins.clear();
								syncPrimaryStates();
								event.setCanceled(true);
								event.setSwingHand(false);
							}
						} else if (hoveredWing != null && hovered >= 0
								&& mc.player.isShiftKeyDown()) {
							Object pin = newPin(
									hoveredWing.getBlockPos(),
									hoveredWing.isFriend(), hovered);
							boolean added = !pinnedPins.remove(pin);
							if (added) {
								pinnedPins.add(pin);
							}
							syncPrimaryStates();
							mc.level.playLocalSound(mc.player.blockPosition(),
									added ? SoundEvents.ITEM_FRAME_ADD_ITEM
											: SoundEvents.ITEM_FRAME_REMOVE_ITEM,
									SoundSource.PLAYERS, 0.5F, 1.3F, false);
							event.setCanceled(true);
							event.setSwingHand(false);
						} else if (hoveredWing != null && hovered >= 0
								&& !mc.player.isShiftKeyDown()) {
							Object pin = newPin(
									hoveredWing.getBlockPos(),
									hoveredWing.isFriend(), hovered);
							if (ctrl) {
								if (!selectedPins.remove(pin)) {
									selectedPins.add(pin);
									ensureValidAxis(hoveredWing, hovered);
								}
							} else {
								boolean only = selectedPins.size() == 1
										&& selectedPins.contains(pin);
								selectedPins.clear();
								if (!only) {
									selectedPins.add(pin);
									ensureValidAxis(hoveredWing, hovered);
								}
							}
							syncPrimaryStates();
							mc.level.playLocalSound(mc.player.blockPosition(),
									(SoundEvent) SoundEvents.UI_BUTTON_CLICK
											.value(),
									SoundSource.PLAYERS, 0.35F, 1.3F, false);
							event.setCanceled(true);
							event.setSwingHand(false);
						} else if (!selectedPins.isEmpty()
								&& !mc.player.isShiftKeyDown()) {
							event.setCanceled(true);
							event.setSwingHand(false);
						}
					} else if (drag != null) {
						if (!attackLatched) {
							attackLatched = true;
							dragRevert(drag, active);
							drag = null;
							setState(dragStateField, null);
							useLatched = true;
							EditorFeel.cancel();
						}

						event.setCanceled(true);
						event.setSwingHand(false);
					} else {
						List<Object> targets = new ArrayList<>();
						if (hoveredWing != null && hovered >= 0) {
							targets.add(newPin(
									hoveredWing.getBlockPos(),
									hoveredWing.isFriend(), hovered));
						} else if (!selectedPins.isEmpty()) {
							targets.addAll(selectedPins);
						}
						if (!targets.isEmpty()) {
							if (!attackLatched) {
								attackLatched = true;
								boolean soundPlayed = false;
								for (Object target : targets) {
									ReinforcedWingBlockEntity wing = pinWing(target);
									if (!isValidWing(wing)) {
										continue;
									}
									int corner = pinCorner(target);
									long key = cornerKey(wing, corner);
									boolean freed = UNLINKED.add(key);
									if (!freed) {
										UNLINKED.remove(key);
									}
									ensureValidAxis(wing, corner);
									if (!soundPlayed) {
										mc.level.playLocalSound(
												mc.player.blockPosition(),
												freed ? SoundEvents.CHAIN_BREAK
														: SoundEvents.CHAIN_PLACE,
												SoundSource.PLAYERS,
												0.5F, 1.4F, false);
										soundPlayed = true;
									}
								}
							}

							event.setCanceled(true);
							event.setSwingHand(false);
						}
					}
				}
			}
		}
	}

	@Overwrite(remap = false)
	public static void onScroll(InputEvent.MouseScrollingEvent event) {
		initAccess();
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null || mc.screen != null
				|| !holdingWrench(mc) || event.getScrollDeltaY() == 0.0) {
			return;
		}
		reconcileSelection();
		if (selectedPins.isEmpty()) {
			return;
		}

		event.setCanceled(true);
		int dir = event.getScrollDeltaY() > 0.0 ? 1 : -1;
		if (ModifierKeys.alt()) {
			Object first = selectedPins.get(0);
			ReinforcedWingBlockEntity wing = pinWing(first);
			int corner = pinCorner(first);
			if (!isValidWing(wing) || corner < 0) {
				return;
			}
			Object[] choices = editAxisChoices(wing, corner);
			Object current = getState(editAxisField);
			int index = 0;
			for (int i = 0; i < choices.length; i++) {
				if (choices[i] == current) {
					index = i;
					break;
				}
			}
			Object next = choices[Math.floorMod(
					index + (dir < 0 ? 1 : -1), choices.length)];
			setState(editAxisField, next);
			mc.level.playLocalSound(mc.player.blockPosition(),
					(SoundEvent) SoundEvents.UI_BUTTON_CLICK.value(),
					SoundSource.PLAYERS, 0.35F, 1.4F, false);
			return;
		}

		for (Object pin : new ArrayList<>(selectedPins)) {
			ReinforcedWingBlockEntity wing = pinWing(pin);
			if (!isValidWing(wing)) {
				continue;
			}
			int corner = pinCorner(pin);
			if (wingHasPinnedPin(wing, corner)) {
				continue;
			}
			ensureValidAxis(wing, corner);
			editSelectedHandle(mc, wing, corner, dir);
		}
	}

	@Unique
	private static void editSelectedHandle(
			Minecraft mc,
			ReinforcedWingBlockEntity wing,
			int corner,
			int dir) {
		if (wingHasPinnedPin(wing, corner)) {
			return;
		}
		String axis = editAxisName();
		InteractionHand held = PartPlacement.isRatchet(mc.player.getMainHandItem())
				? InteractionHand.MAIN_HAND
				: InteractionHand.OFF_HAND;
		boolean main = held == InteractionHand.MAIN_HAND;
		int top = 0;
		int bottom = 1;
		int reach = 64;
		switch (axis) {
			case "X":
			case "Z": {
				if (wing.cornerLocked(corner)) {
					return;
				}
				int cx = wing.cornerX(corner);
				int cz = wing.cornerZ(corner);
				int nextX = "X".equals(axis) ? Mth.clamp(cx + dir, 0, 16) : cx;
				int nextZ = "Z".equals(axis) ? Mth.clamp(cz + dir, 0, 16) : cz;
				if ((nextX != cx || nextZ != cz)
						&& wing.canSetCorner(corner, nextX, nextZ)) {
					RatchetClicks.turn(1);
					PacketDistributor.sendToServer(
							new SetWingCornerPacket(
									wing.getBlockPos(), (byte) corner,
									(byte) nextX, (byte) nextZ,
									main, wing.isFriend()),
							new CustomPacketPayload[0]);
					spanToAllPins(wing, corner);
				}
				break;
			}
			case "LIFT": {
				int wayx = dir * step();
				int[] next = new int[] {
						Mth.clamp(snapped(wing.skin(top, corner, 1) + wayx), -reach, reach),
						Mth.clamp(snapped(wing.skin(bottom, corner, 1) + wayx), -reach, reach)
				};
				for (int which : wayx > 0
						? new int[] { top, bottom }
						: new int[] { bottom, top }) {
					RatchetClicks.turn(1);
					PacketDistributor.sendToServer(
							new SetWingSkinPacket(
									wing.getBlockPos(), wing.isFriend(),
									(byte) which, (byte) corner,
									(byte) wing.skin(which, corner, 0),
									(byte) next[which],
									(byte) wing.skin(which, corner, 2),
									main),
							new CustomPacketPayload[0]);
				}
				spanToAllPins(wing, corner);
				break;
			}
			case "THICK": {
				int way = dir * step();
				int nextTop = Mth.clamp(
						snapped(wing.skin(top, corner, 1) + way), -reach, reach);
				int nextBot = Mth.clamp(
						snapped(wing.skin(bottom, corner, 1) - way), -reach, reach);
				if (wing.canSetSkin(top, corner,
						wing.skin(top, corner, 0), nextTop,
						wing.skin(top, corner, 2))
						&& wing.canSetSkin(bottom, corner,
								wing.skin(bottom, corner, 0), nextBot,
								wing.skin(bottom, corner, 2))) {
					for (int which : new int[] { top, bottom }) {
						int ny = which == top ? nextTop : nextBot;
						RatchetClicks.turn(1);
						PacketDistributor.sendToServer(
								new SetWingSkinPacket(
										wing.getBlockPos(), wing.isFriend(),
										(byte) which, (byte) corner,
										(byte) wing.skin(which, corner, 0),
										(byte) ny,
										(byte) wing.skin(which, corner, 2),
										main),
								new CustomPacketPayload[0]);
					}
					spanToAllPins(wing, corner);
				}
				break;
			}
			case "TOP":
			case "BOT": {
				int side = "TOP".equals(axis) ? top : bottom;
				int dy = snapped(wing.skin(side, corner, 1) + dir * step());
				int dx = wing.skin(side, corner, 0);
				int dz = wing.skin(side, corner, 2);
				if (wing.canSetSkin(side, corner, dx, dy, dz)) {
					RatchetClicks.turn(1);
					PacketDistributor.sendToServer(
							new SetWingSkinPacket(
									wing.getBlockPos(), wing.isFriend(),
									(byte) side, (byte) corner,
									(byte) dx, (byte) dy, (byte) dz,
									main),
							new CustomPacketPayload[0]);
					spanToAllPins(wing, corner);
				}
				break;
			}
			default:
				break;
		}
	}
}
