package saturn;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

import java.util.HashMap;
import java.util.Map;

public final class Hud {
	/** Size of each module the last time it was drawn, used by the editor. */
	private static final Map<Module, int[]> SIZES = new HashMap<>();

	/** Width and height before scaling, as last drawn. */
	public static int[] size(Module m) {
		return SIZES.getOrDefault(m, new int[] {60, 14}).clone();
	}

	static void render(GuiGraphics g) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null || mc.options.hideGui || mc.debugEntries.isOverlayVisible()) return;
		if (mc.screen instanceof saturn.gui.HudEditorScreen) return;
		for (Module m : Modules.ALL) {
			if (m.enabled && m.isHud()) draw(g, m, false);
		}
	}

	/** Draws one module and returns its on-screen box {x, y, width, height}, or null if it drew nothing. */
	public static int[] draw(GuiGraphics g, Module m, boolean preview) {
		int[] size = SIZES.getOrDefault(m, new int[] {60, 14});
		float scale = (float) m.scale;
		int x = (int) Math.round(m.x * Math.max(0, g.guiWidth() - size[0] * scale));
		int y = (int) Math.round(m.y * Math.max(0, g.guiHeight() - size[1] * scale));
		g.pose().pushMatrix();
		g.pose().translate((float) x, (float) y);
		g.pose().scale(scale, scale);
		int[] drawn = m.paint(g, preview);
		g.pose().popMatrix();
		if (drawn == null) return null;
		SIZES.put(m, drawn);
		return new int[] {x, y, Math.round(drawn[0] * scale), Math.round(drawn[1] * scale)};
	}

	static void crosshair(GuiGraphics g) {
		Module m = Modules.CROSSHAIR;
		g.pose().pushMatrix();
		g.pose().translate(g.guiWidth() / 2f, g.guiHeight() / 2f);
		if (m.get("outline").on()) {
			for (int dx = -1; dx <= 1; dx++) {
				for (int dy = -1; dy <= 1; dy++) {
					if (dx != 0 || dy != 0) shape(g, m, dx, dy, 0xC0000000);
				}
			}
		}
		shape(g, m, 0, 0, m.get("color").argb());
		g.pose().popMatrix();
	}

	/** The crosshair centred on 0,0; also used for the settings preview. */
	public static void shape(GuiGraphics g, Module m, int ox, int oy, int color) {
		int size = m.get("size").index();
		int gap = m.get("gap").index();
		int t = m.get("thickness").index();
		int a = -(t / 2);
		int b = a + t;
		switch (m.get("style").index()) {
			case 0 -> {
				g.fill(ox - gap - size, oy + a, ox - gap, oy + b, color);
				g.fill(ox + gap + 1, oy + a, ox + gap + 1 + size, oy + b, color);
				g.fill(ox + a, oy - gap - size, ox + b, oy - gap, color);
				g.fill(ox + a, oy + gap + 1, ox + b, oy + gap + 1 + size, color);
			}
			case 1 -> g.fill(ox - size / 2, oy - size / 2, ox - size / 2 + Math.max(1, size), oy - size / 2 + Math.max(1, size), color);
			case 2 -> {
				int r = size + gap;
				for (int i = 0; i < 48; i++) {
					double angle = i * Math.PI / 24;
					int px = ox + (int) Math.round(Math.cos(angle) * r);
					int py = oy + (int) Math.round(Math.sin(angle) * r);
					g.fill(px + a, py + a, px + b, py + b, color);
				}
			}
			case 3 -> {
				g.fill(ox - 1, oy - 1, ox + 1, oy + 1, color);
				for (int i = -size - 1; i <= size; i++) {
					if (i >= -2 && i <= 1) continue;
					int dy = Math.floorDiv(-i, 3);
					g.fill(ox + i, oy + dy + a, ox + i + 1, oy + dy + b, color);
				}
			}
			default -> {
				int r = size + gap;
				g.fill(ox - r, oy - r, ox + r + 1, oy - r + t, color);
				g.fill(ox - r, oy + r + 1 - t, ox + r + 1, oy + r + 1, color);
				g.fill(ox - r, oy - r + t, ox - r + t, oy + r + 1 - t, color);
				g.fill(ox + r + 1 - t, oy - r + t, ox + r + 1, oy + r + 1 - t, color);
			}
		}
		if (m.get("dot").on()) g.fill(ox, oy, ox + 1, oy + 1, color);
	}
}
