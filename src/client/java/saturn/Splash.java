package saturn;

import net.minecraft.client.gui.GuiGraphics;

/** The Saturn loading screen. */
public final class Splash {
	public static void draw(GuiGraphics g, float progress, float alpha) {
		int w = g.guiWidth(), h = g.guiHeight();
		int a = Math.round(255 * Math.max(0, Math.min(1, alpha)));
		if (a < 8) return;
		g.nextStratum();
		if (a == 255) {
			Ui.sky(g, w, h);
			Ui.planet(g, w / 2f, h / 2f - 30, Math.max(10, Math.min(28, h / 8)));
		} else {
			g.fill(0, 0, w, h, a << 24 | 0x0D0A22);
		}
		Ui.wordmark(g, w / 2f, h / 2f + 14, 18, a << 24 | 0xF2CE7E);
		int bar = Math.min(180, w - 40);
		float left = (w - bar) / 2f;
		Ui.round(g, left, h / 2f + 46, bar, 4, 2, a << 24 | 0x3A3460);
		Ui.round(g, left, h / 2f + 46, Math.max(4, bar * Math.max(0, Math.min(1, progress))), 4, 2, Ui.alpha(Ui.accent(), a));
	}

	public static void background(GuiGraphics g) {
		Ui.sky(g, g.guiWidth(), g.guiHeight());
	}
}
