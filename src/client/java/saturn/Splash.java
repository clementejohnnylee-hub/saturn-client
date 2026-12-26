package saturn;

import net.minecraft.client.gui.GuiGraphics;

/** The Saturn loading screen. Text is drawn from blocks because fonts may not be loaded yet. */
public final class Splash {
	// Five rows per letter, three bits per row.
	private static final int[][] LETTERS = {
			{7, 4, 7, 1, 7}, // S
			{2, 5, 7, 5, 5}, // A
			{7, 2, 2, 2, 2}, // T
			{5, 5, 5, 5, 7}, // U
			{6, 5, 6, 5, 5}, // R
			{6, 5, 5, 5, 5}, // N
	};

	public static void draw(GuiGraphics g, float progress, float alpha) {
		int w = g.guiWidth();
		int h = g.guiHeight();
		int a = Math.round(255 * Math.max(0, Math.min(1, alpha)));
		if (a < 8) return;
		g.nextStratum();
		if (a == 255) {
			Theme.background(g, w, h);
			Theme.saturn(g, w / 2, h / 2 - 30, Math.max(10, Math.min(28, h / 8)));
		} else {
			g.fill(0, 0, w, h, a << 24 | 0x0D0A22);
		}
		int size = 4;
		int x = w / 2 - (LETTERS.length * 4 - 1) * size / 2;
		int y = h / 2 + 16;
		for (int[] letter : LETTERS) {
			for (int row = 0; row < 5; row++) {
				for (int column = 0; column < 3; column++) {
					if ((letter[row] & 4 >> column) != 0) {
						int px = x + column * size;
						int py = y + row * size;
						g.fill(px, py, px + size, py + size, a << 24 | Theme.GOLD & 0x00FFFFFF);
					}
				}
			}
			x += 4 * size;
		}
		int bar = Math.min(200, w - 40);
		int left = (w - bar) / 2;
		int top = y + 32;
		g.fill(left, top, left + bar, top + 4, a << 24 | 0x3A3460);
		g.fill(left, top, left + Math.round(bar * Math.max(0, Math.min(1, progress))), top + 4,
				a << 24 | Theme.accent.color & 0x00FFFFFF);
	}

	public static void background(GuiGraphics g) {
		Theme.background(g, g.guiWidth(), g.guiHeight());
	}
}
