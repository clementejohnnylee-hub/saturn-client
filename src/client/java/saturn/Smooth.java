package saturn;

import net.minecraft.client.gui.GuiGraphics;

import java.util.HashMap;
import java.util.Map;

/** Rounded shapes and frame-rate independent animation. */
final class Smooth {
	private static final class State {
		float value;
		long last;
	}

	private static final Map<String, State> STATES = new HashMap<>();

	/** Glides the value stored under key towards target (0 to 1). */
	static float toward(String key, float target) {
		long now = System.nanoTime();
		State s = STATES.get(key);
		if (s == null) {
			s = new State();
			s.value = target;
			s.last = now;
			STATES.put(key, s);
		}
		float seconds = (now - s.last) / 1_000_000_000F;
		s.last = now;
		s.value += (target - s.value) * (1 - (float) Math.exp(-14 * seconds));
		if (Math.abs(target - s.value) < 0.005F) s.value = target;
		return s.value;
	}

	static int mix(int from, int to, float t) {
		int result = 0;
		for (int shift = 0; shift <= 24; shift += 8) {
			int a = from >>> shift & 0xFF;
			int b = to >>> shift & 0xFF;
			result |= Math.round(a + (b - a) * t) << shift;
		}
		return result;
	}

	static void round(GuiGraphics g, int x, int y, int w, int h, int radius, int color) {
		int r = Math.max(0, Math.min(radius, Math.min(w, h) / 2));
		for (int row = 0; row < r; row++) {
			double dy = r - row - 0.5;
			double edge = r - Math.sqrt(r * r - dy * dy);
			int inset = (int) Math.ceil(edge);
			// A faint pixel at each end softens the curve.
			int alpha = (int) ((color >>> 24) * (inset - edge));
			int soft = color & 0x00FFFFFF | alpha << 24;
			for (int line : new int[] {y + row, y + h - 1 - row}) {
				g.fill(x + inset, line, x + w - inset, line + 1, color);
				if (inset > 0 && alpha > 0) {
					g.fill(x + inset - 1, line, x + inset, line + 1, soft);
					g.fill(x + w - inset, line, x + w - inset + 1, line + 1, soft);
				}
			}
		}
		g.fill(x, y + r, x + w, y + h - r, color);
	}
}
