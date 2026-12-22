package com.mdlw.aviatetweaks.compat;

import java.util.List;
import java.util.Set;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.LdcInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

public final class AviateTweaksMixinPlugin implements IMixinConfigPlugin {
    private static final Logger LOGGER = LoggerFactory.getLogger("aviate_tweaks");

    private static final String SABLE_COLLISION =
            "dev.ryanhcode.sable.sublevel.entity_collision.SubLevelEntityCollision";
    private static final String COLLIDE_DESC =
            "(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/Vec3;"
                    + "Lnet/minecraft/world/phys/Vec3;Ldev/ryanhcode/sable/api/math/LevelReusedVectors;)"
                    + "Ldev/ryanhcode/sable/sublevel/entity_collision/SubLevelEntityCollision$CollisionInfo;";

    private static final double STANDS_CONSTANT = 0.6d;
    private static final double HOLDS_CONSTANT = 0.8d;

    private boolean patched;

    @Override
    public void onLoad(String mixinPackage) {
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
        if (this.patched || !SABLE_COLLISION.equals(targetClassName)) {
            return;
        }
        this.patched = true;
        try {
            MethodNode collide = findCollide(targetClass);
            if (collide == null) {
                return;
            }
            boolean needsStands = !contains(collide, STANDS_CONSTANT);
            boolean needsHolds = !contains(collide, HOLDS_CONSTANT);
            if (!needsStands && !needsHolds) {
                return;
            }
            InsnList anchor = new InsnList();
            if (needsStands) {
                anchor.add(new LdcInsnNode(STANDS_CONSTANT));
                anchor.add(new InsnNode(Opcodes.POP2));
            }
            if (needsHolds) {
                anchor.add(new LdcInsnNode(HOLDS_CONSTANT));
                anchor.add(new InsnNode(Opcodes.POP2));
            }
            collide.instructions.insert(anchor);
            collide.maxStack = Math.max(collide.maxStack, 2);
            LOGGER.info("[aviate_tweaks] restored Sable 2.0.7 anchor constants for Create: Aviate's grip-boots mixin");
        } catch (Throwable t) {
            LOGGER.warn("[aviate_tweaks] could not restore Sable 2.0.7 anchor constants", t);
        }
    }

    private static MethodNode findCollide(ClassNode classNode) {
        for (MethodNode method : classNode.methods) {
            if ("collide".equals(method.name) && COLLIDE_DESC.equals(method.desc)) {
                return method;
            }
        }
        return null;
    }

    private static boolean contains(MethodNode method, double value) {
        for (AbstractInsnNode insn : method.instructions) {
            if (insn instanceof LdcInsnNode ldc
                    && ldc.cst instanceof Double found
                    && found.doubleValue() == value) {
                return true;
            }
        }
        return false;
    }

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        return true;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }
}
