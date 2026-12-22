package com.mdlw.aviatetweaks.mixin;

import com.cappe.aviate.client.gui.AviateFont;
import com.cappe.aviate.client.gui.AviateGui;
import com.cappe.aviate.content.WingAirfoil;
import com.cappe.aviate.content.WingAirfoil.Lattice;
import com.cappe.aviate.content.WingAirfoil.Vertex;
import java.util.List;
import java.util.Set;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "com.cappe.aviate.client.AirfoilDiagramScreen")
public abstract class AirfoilLinePickerMixin {
    private static final int aviate_tweaks$BAR_H = 12;

    @Shadow
    private Lattice lattice;
    @Shadow
    private int line;
    @Shadow
    private int tab;
    @Shadow
    private int sx;
    @Shadow
    private int sy;
    @Shadow
    private float zoom;
    @Shadow
    @Final
    private Set<Long> selected;

    @Shadow
    private void click() {
        throw new AssertionError();
    }

    @Inject(method = "sheet", at = @At("TAIL"))
    private void aviate_tweaks$drawLinePicker(GuiGraphics graphics, int mouseX, int mouseY, CallbackInfo ci) {
        if (this.tab != 0 || this.lattice == null) {
            return;
        }

        int x = this.sx + 8;
        int y = this.sy + 194;
        int cellsX = x + 24;
        int cellsW = 216;
        int lines = this.lattice.maxS - this.lattice.minS + 1;
        float cellW = (float) cellsW / (float) Math.max(1, lines);

        boolean every = this.aviate_tweaks$allSelected();
        boolean overAll = this.aviate_tweaks$over(mouseX, mouseY, x, y, 20, aviate_tweaks$BAR_H);
        AviateGui.fill(graphics, x, y, x + 20, y + aviate_tweaks$BAR_H, every ? 13344345 : (overAll ? 9840680 : 14867401));
        AviateFont.centred(graphics, "ALL", x + 10, y + 2, every ? 7172471 : 16777142, -1);

        for (int i = 0; i < lines; i++) {
            int s = this.lattice.minS + i;
            int x0 = Math.round((float) cellsX + cellW * (float) i);
            int x1 = Math.round((float) cellsX + cellW * (float) (i + 1));
            boolean on = this.aviate_tweaks$lineSelected(s);
            boolean current = s == this.line;
            boolean hover = this.aviate_tweaks$over(mouseX, mouseY, x0, y, Math.max(1, x1 - x0), aviate_tweaks$BAR_H);
            int fill = on ? 13344345 : (hover ? 9840680 : 14867401);
            if (current && !on) {
                fill = 12170406;
            }
            AviateGui.fill(graphics, x0, y, Math.max(x0 + 1, x1 - 1), y + aviate_tweaks$BAR_H, fill);
            if (cellW >= 7.0F) {
                AviateFont.centred(graphics, Integer.toString(i + 1), (x0 + x1) / 2, y + 2, on ? 7172471 : 16777142, -1);
            }
        }
    }

    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void aviate_tweaks$clickLinePicker(double realX, double realY, int button, CallbackInfoReturnable<Boolean> cir) {
        if (this.tab != 0 || this.lattice == null || button != 0) {
            return;
        }

        double mouseX = realX / (double) this.zoom;
        double mouseY = realY / (double) this.zoom;
        int x = this.sx + 8;
        int y = this.sy + 194;
        int cellsX = x + 24;
        int cellsW = 216;
        int lines = this.lattice.maxS - this.lattice.minS + 1;
        float cellW = (float) cellsW / (float) Math.max(1, lines);

        if (this.aviate_tweaks$over(mouseX, mouseY, x, y, 20, aviate_tweaks$BAR_H)) {
            this.aviate_tweaks$toggleAll();
            cir.setReturnValue(true);
        } else if (this.aviate_tweaks$over(mouseX, mouseY, cellsX, y, cellsW, aviate_tweaks$BAR_H)) {
            int i = Mth.clamp((int) ((mouseX - (double) cellsX) / (double) cellW), 0, lines - 1);
            this.aviate_tweaks$toggleLine(this.lattice.minS + i);
            cir.setReturnValue(true);
        }
    }

    @Unique
    private boolean aviate_tweaks$allSelected() {
        for (Vertex vertex : this.lattice.vertices.values()) {
            if (!this.selected.contains(WingAirfoil.key(vertex.u, vertex.s))) {
                return false;
            }
        }
        return true;
    }

    @Unique
    private boolean aviate_tweaks$lineSelected(int s) {
        List<Vertex> vertices = this.lattice.line(s);
        if (vertices.isEmpty()) {
            return false;
        }
        for (Vertex vertex : vertices) {
            if (!this.selected.contains(WingAirfoil.key(vertex.u, vertex.s))) {
                return false;
            }
        }
        return true;
    }

    @Unique
    private void aviate_tweaks$toggleLine(int s) {
        boolean on = this.aviate_tweaks$lineSelected(s);
        for (Vertex vertex : this.lattice.line(s)) {
            long key = WingAirfoil.key(vertex.u, vertex.s);
            if (on) {
                this.selected.remove(key);
            } else {
                this.selected.add(key);
            }
        }
        this.click();
    }

    @Unique
    private void aviate_tweaks$toggleAll() {
        boolean on = this.aviate_tweaks$allSelected();
        for (Vertex vertex : this.lattice.vertices.values()) {
            long key = WingAirfoil.key(vertex.u, vertex.s);
            if (on) {
                this.selected.remove(key);
            } else {
                this.selected.add(key);
            }
        }
        this.click();
    }

    @Unique
    private boolean aviate_tweaks$over(double mouseX, double mouseY, int x, int y, int w, int h) {
        return mouseX >= (double) x && mouseX < (double) (x + w) && mouseY >= (double) y && mouseY < (double) (y + h);
    }
}
