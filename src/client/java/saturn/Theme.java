package saturn;

import net.minecraft.client.gui.GuiGraphics;

/** Colours and drawing shared by the Saturn screens. */
final class Theme {
	static final int WHITE = 0xFFFFFFFF;
	static final int MUTED = 0xFFA9A6C4;
	static final int GOLD = 0xFFE8C476;
	static final int PURPLE = 0xFF8B6FD6;
	static final int PANEL = 0xE0141228;
	static final int CARD = 0xFF211E3D;
	static final int CARD_HOVER = 0xFF2E2954;
	static final int OFF = 0xFF443D6B;

	enum Accent {
		GOLD("Saturn gold", 0xFFC99A45),
		PURPLE("Ring purple", 0xFF8B6FD6),
		TEAL("Titan teal", 0xFF3F9E98);

		final String label;
		final int color;

		Accent(String label, int color) {
			this.label = label;
			this.color = color;
		}
	}

	static Accent accent = Accent.GOLD;

	static void background(GuiGraphics g, int width, int height) {
		g.fillGradient(0, 0, width, height, 0xFF070716, 0xFF241A46);
		long time = System.currentTimeMillis() / 400;
		for (int i = 0; i < 90; i++) {
			int x = Math.floorMod(i * 7919, Math.max(1, width));
			int y = Math.floorMod(i * 104729 + i * i * 31, Math.max(1, height));
			boolean bright = (i + time) % 11 == 0;
			g.fill(x, y, x + 1, y + 1, bright ? WHITE : 0x70FFFFFF);
		}
	}

	/** A banded planet with a tilted ring, drawn one horizontal run at a time. */
	static void saturn(GuiGraphics g, int cx, int cy, int r) {
		int halfWidth = r * 5 / 2;
		int halfHeight = r * 3 / 2;
		for (int y = -halfHeight; y <= halfHeight; y++) {
			int start = -halfWidth;
			int color = pixel(start, y, r);
			for (int x = -halfWidth + 1; x <= halfWidth + 1; x++) {
				int next = x > halfWidth ? 0 : pixel(x, y, r);
				if (next != color || x > halfWidth) {
					if (color != 0) g.fill(cx + start, cy + y, cx + x, cy + y + 1, color);
					start = x;
					color = next;
				}
			}
		}
	}

	private static int pixel(int x, int y, int r) {
		double cos = 0.940, sin = 0.342;
		double u = x * cos - y * sin;
		double v = x * sin + y * cos;
		double ring = Math.sqrt(u * u + (v * 3.4) * (v * 3.4)) / r;
		boolean planet = x * x + y * y <= r * r;
		if (ring > 1.35 && ring < 2.25 && (!planet || v > 0)) {
			if (ring > 1.78 && ring < 1.88) return planet ? band(y, r) : 0;
			return ring < 1.8 ? GOLD : PURPLE;
		}
		return planet ? band(y, r) : 0;
	}

	private static int band(int y, int r) {
		int[] bands = {0xFFC9A465, 0xFFE8C987, 0xFFD6AE6E, 0xFFF2DCA6, 0xFFDDB97A, 0xFFB98F5A};
		return bands[Math.min(bands.length - 1, (y + r) * bands.length / (2 * r + 1))];
	}
}
