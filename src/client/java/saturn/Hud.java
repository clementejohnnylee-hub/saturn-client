package saturn;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

import java.util.HashMap;
import java.util.Map;

public final class Hud {
	/** Gap kept between modules and the screen edges. */
	public static final int MARGIN = 4;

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
		overlays(g, mc);
		for (Module m : Modules.ALL) {
			if (!m.isHud()) continue;
			// Modules slide in from the nearest side when switched on and back out when off.
			float shown = Ui.toward("show-" + m.id, m.enabled ? 1 : 0);
			if (shown <= 0.02f) continue;
			g.pose().pushMatrix();
			if (shown < 1) {
				float away = (1 - shown) * (1 - shown);
				g.pose().translate((m.x < 0.34 ? -60 : m.x > 0.66 ? 60 : 0) * away, m.x >= 0.34 && m.x <= 0.66 ? -40 * away : 0);
			}
			draw(g, m, false);
			g.pose().popMatrix();
		}
	}

	private static void overlays(GuiGraphics g, Minecraft mc) {
		int w = g.guiWidth(), h = g.guiHeight();
		if (Modules.LOW_HEALTH.enabled && !mc.player.isCreative() && !mc.player.isSpectator() && mc.player.getHealth() <= 6) {
			int red = Ui.alpha(0xE02040, 90 + (int) (50 * Math.sin(System.currentTimeMillis() / 200.0)));
			g.fillGradient(0, 0, w, h / 5, red, 0x00E02040);
			g.fillGradient(0, h - h / 5, w, h, 0x00E02040, red);
		}
		if (Modules.DAMAGE_TINT.enabled && mc.player.hurtTime > 0) {
			g.fill(0, 0, w, h, Ui.alpha(0xE02040, Math.min(90, mc.player.hurtTime * 9)));
		}
		if (Modules.HIT_MARKER.enabled && Stats.sinceHit() < 180) {
			int color = Ui.alpha(0xFFFFFF, 255 - (int) Stats.sinceHit());
			for (float i = 4; i < 7.5f; i += 0.5f) {
				for (int sx : new int[] {-1, 1}) {
					for (int sy : new int[] {-1, 1}) Ui.dot(g, w / 2f + sx * i, h / 2f + sy * i, 0.6f, color);
				}
			}
		}
		if (Modules.DAMAGE_NUMBERS.enabled && Stats.sinceDamage() < 800) {
			// Rises from beside the crosshair and fades out.
			float t = Stats.sinceDamage() / 800f;
			String text = String.format(java.util.Locale.ROOT, "-%.1f", Stats.damage());
			Ui.text(g, text, w / 2 + 12, Math.round(h / 2f - 8 - t * 18), Ui.alpha(0xFFDD55, (int) (255 * (1 - t * 0.8f))), true);
		}
		var tool = mc.player.getMainHandItem();
		if (Modules.TOOL_WARNING.enabled && tool.isDamageableItem() && tool.getMaxDamage() - tool.getDamageValue() <= tool.getMaxDamage() / 10) {
			Ui.center(g, "Your item is about to break!", w / 2, h / 2 + 20, 0xFFFF6070);
		}
	}

	/** Draws one module and returns its on-screen box {x, y, width, height}, or null if it drew nothing. */
	public static int[] draw(GuiGraphics g, Module m, boolean preview) {
		int[] size = SIZES.getOrDefault(m, new int[] {60, 14});
		float scale = (float) m.scale;
		int x = MARGIN + (int) Math.round(m.x * Math.max(0, g.guiWidth() - size[0] * scale - MARGIN * 2));
		int y = MARGIN + (int) Math.round(m.y * Math.max(0, g.guiHeight() - size[1] * scale - MARGIN * 2));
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
					if (dx != 0 && dy == 0 || dx == 0 && dy != 0) shape(g, m, dx, dy, 0xFF101018);
				}
			}
		}
		shape(g, m, 0, 0, m.get("color").argb());
		g.pose().popMatrix();
	}

	/** The crosshair centred on 0,0; also used for the settings preview. */
	public static void shape(GuiGraphics g, Module m, int ox, int oy, int color) {
		float size = m.get("size").index();
		float gap = m.get("gap").index();
		float t = m.get("thickness").index();
		float a = -(t / 2);
		float round = Math.min(t / 2, 1);
		switch (m.get("style").index()) {
			case 0 -> {
				Ui.round(g, ox - gap - size, oy + a, size, t, round, color);
				Ui.round(g, ox + gap, oy + a, size, t, round, color);
				Ui.round(g, ox + a, oy - gap - size, t, size, round, color);
				Ui.round(g, ox + a, oy + gap, t, size, round, color);
			}
			case 1 -> Ui.dot(g, ox, oy, Math.max(1, size / 2), color);
			case 2 -> {
				float r = size + gap;
				int steps = (int) (r * 10);
				// Solid dots along the circle; translucent ones would add up unevenly.
				for (int i = 0; i < steps; i++) {
					double angle = i * Math.PI * 2 / steps;
					Ui.dot(g, ox + (float) Math.cos(angle) * r, oy + (float) Math.sin(angle) * r, t / 2, color);
				}
			}
			case 3 -> {
				Ui.dot(g, ox, oy, 1.2f, color);
				for (float i = -size - 1; i <= size + 1; i += 0.4f) {
					if (Math.abs(i) < 2.5f) continue;
					Ui.dot(g, ox + i, oy - i / 3, t / 2, color);
				}
			}
			default -> {
				float r = size + gap;
				Ui.round(g, ox - r, oy - r, r * 2, t, round, color);
				Ui.round(g, ox - r, oy + r - t, r * 2, t, round, color);
				Ui.round(g, ox - r, oy - r + t, t, r * 2 - t * 2, 0, color);
				Ui.round(g, ox + r - t, oy - r + t, t, r * 2 - t * 2, 0, color);
			}
		}
		if (m.get("dot").on()) Ui.dot(g, ox, oy, 0.8f, color);
	}
}
