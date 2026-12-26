package saturn;

import net.minecraft.client.gui.GuiGraphics;

import java.util.ArrayList;
import java.util.List;

/** Colours and drawing shared by the Saturn screens. */
final class Theme {
	static final int WHITE = 0xFFFFFFFF;
	static final int MUTED = 0xFF9D9ABF;
	static final int GOLD = 0xFFF2CE7E;
	static final int PURPLE = 0xFF9D7BFF;
	static final int PANEL = 0xEC0F0D20;
	static final int CARD = 0xFF1B1834;
	static final int CARD_HOVER = 0xFF29244C;
	static final int OFF = 0xFF3A3460;

	enum Accent {
		GOLD("Saturn gold", 0xFFD9A84E),
		PURPLE("Ring purple", 0xFF9D7BFF),
		TEAL("Titan teal", 0xFF35B8AE),
		ROSE("Nebula rose", 0xFFE0679B),
		BLUE("Neptune blue", 0xFF4F8DF7);

		final String label;
		final int color;

		Accent(String label, int color) {
			this.label = label;
			this.color = color;
		}
	}

	static Accent accent = Accent.GOLD;

	/** Sky gradient, two soft glows, twinkling stars and a shooting star. */
	static void background(GuiGraphics g, int width, int height) {
		g.fillGradient(0, 0, width, height, 0xFF05050F, 0xFF1D1240);
		g.fillGradient(0, height / 2, width, height, 0x00000000, accent.color & 0x00FFFFFF | 0x38000000);
		long now = System.currentTimeMillis();
		for (int i = 0; i < 110; i++) {
			int speed = 1 + i % 3;
			int x = (int) Math.floorMod(i * 7919L + now * speed / 900, (long) Math.max(1, width));
			int y = Math.floorMod(i * 104729 + i * i * 31, Math.max(1, height));
			int alpha = 60 + (int) (150 * (0.5 + 0.5 * Math.sin(now / 600.0 + i)));
			int size = i % 23 == 0 ? 2 : 1;
			g.fill(x, y, x + size, y + size, alpha << 24 | 0xFFFFFF);
		}
		float t = now % 5000 / 700F;
		if (t < 1) {
			int sx = (int) (width * 0.15F + width * 0.5F * t);
			int sy = (int) (height * 0.08F + height * 0.25F * t);
			for (int i = 0; i < 18; i++) {
				int alpha = (int) ((18 - i) * 12 * (1 - t));
				g.fill(sx - i * 2, sy - i, sx - i * 2 + 2, sy - i + 1, alpha << 24 | 0xFFFFFF);
			}
		}
	}

	private record Run(int x, int y, int w, int color) {
	}

	private static final java.util.Map<Integer, List<Run>> PLANETS = new java.util.HashMap<>();

	/** A banded planet with a tilted ring. The shape is computed once per size, then reused. */
	static void saturn(GuiGraphics g, int cx, int cy, int r) {
		for (Run run : PLANETS.computeIfAbsent(r, Theme::build)) {
			g.fill(cx + run.x, cy + run.y, cx + run.x + run.w, cy + run.y + 1, run.color);
		}
	}

	private static List<Run> build(int r) {
		List<Run> runs = new ArrayList<>();
		int halfWidth = r * 5 / 2;
		int halfHeight = r * 3 / 2;
		for (int y = -halfHeight; y <= halfHeight; y++) {
			int start = -halfWidth;
			int color = pixel(start, y, r);
			for (int x = start + 1; x <= halfWidth + 1; x++) {
				int next = x > halfWidth ? 0 : pixel(x, y, r);
				if (next != color || x > halfWidth) {
					if (color != 0) runs.add(new Run(start, y, x - start, color));
					start = x;
					color = next;
				}
			}
		}
		return runs;
	}

	private static int pixel(int x, int y, int r) {
		double cos = 0.940, sin = 0.342;
		double u = x * cos - y * sin;
		double v = x * sin + y * cos;
		double ring = Math.sqrt(u * u + (v * 3.4) * (v * 3.4)) / r;
		boolean planet = x * x + y * y <= r * r;
		if (ring > 1.35 && ring < 2.25 && (!planet || v > 0) && !(ring > 1.78 && ring < 1.88)) {
			return ring < 1.8 ? GOLD : PURPLE;
		}
		if (!planet) return 0;
		int[] bands = {0xFFC9A465, 0xFFEFD08C, 0xFFD6AE6E, 0xFFF8E3AE, 0xFFDDB97A, 0xFFB08652};
		int base = bands[Math.min(bands.length - 1, (y + r) * bands.length / (2 * r + 1))];
		// Shade the side facing away from the light.
		float shade = (float) Math.max(0, Math.min(0.55, (x + y * 0.6) / (double) r * 0.45));
		return Smooth.mix(base, 0xFF2A1A45, shade);
	}
}
