package saturn;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;

import java.util.HashMap;
import java.util.Map;

/**
 * Smooth drawing. Shapes are generated at the exact number of screen pixels they cover, with soft
 * edges, so nothing shows the blocky steps of the normal GUI scale.
 */
public final class Ui {
	public static final int WHITE = 0xFFFFFFFF, MUTED = 0xFF9FA0A9, PANEL = 0xEE0F1013, CARD = 0xFF1D1E23,
			CARD_HOVER = 0xFF2C2D34, OFF = 0xFF41424B;
	public static final String[] ACCENT_NAMES = {"Saturn gold", "Ring purple", "Titan teal", "Nebula rose", "Neptune blue"};
	private static final int[] ACCENTS = {0xFFD9A84E, 0xFF9D7BFF, 0xFF35B8AE, 0xFFE0679B, 0xFF4F8DF7};
	public static int accent;
	public static boolean smoothFont = true;

	public static int accent() {
		return ACCENTS[Math.floorMod(accent, ACCENTS.length)];
	}

	public static int alpha(int color, int alpha) {
		return color & 0x00FFFFFF | alpha << 24;
	}

	// ---- text ----

	private static Component styled(String text) {
		if (!smoothFont) return Component.literal(text);
		int n = Math.max(2, Math.min(4, (int) Minecraft.getInstance().getWindow().getGuiScale()));
		return Component.literal(text).withStyle(Style.EMPTY.withFont(
				new FontDescription.Resource(Identifier.fromNamespaceAndPath("saturn", "smooth" + n))));
	}

	private static Font font() {
		return Minecraft.getInstance().font;
	}

	public static int width(String text) {
		return font().width(styled(text));
	}

	public static void text(GuiGraphics g, String text, int x, int y, int color, boolean shadow) {
		g.drawString(font(), styled(text), x, y, color, shadow);
	}

	public static void center(GuiGraphics g, String text, int x, int y, int color) {
		text(g, text, x - width(text) / 2, y, color, false);
	}

	/** Cuts text to fit, ending with two dots. */
	public static String trim(String text, int max) {
		if (width(text) <= max) return text;
		while (!text.isEmpty() && width(text + "..") > max) text = text.substring(0, text.length() - 1);
		return text + "..";
	}

	/** Text drawn at another size, with a little extra room between letters, centred on cx. */
	public static void caps(GuiGraphics g, String text, float cx, float y, float size, int color) {
		float total = -0.8f;
		for (int i = 0; i < text.length(); i++) total += width(text.substring(i, i + 1)) + 0.8f;
		g.pose().pushMatrix();
		g.pose().translate(cx - total * size / 2, y);
		g.pose().scale(size, size);
		float x = 0;
		for (int i = 0; i < text.length(); i++) {
			String letter = text.substring(i, i + 1);
			g.pose().pushMatrix();
			g.pose().translate(x, 0);
			text(g, letter, 0, 0, color, false);
			g.pose().popMatrix();
			x += width(letter) + 0.8f;
		}
		g.pose().popMatrix();
	}

	/** A switch that says ON in green on the right, or OFF in red on the left. */
	public static void onOff(GuiGraphics g, int x, int y, float position) {
		round(g, x, y, 30, 12, 3, 0xFF2B2C31);
		float knob = x + 1 + 12 * position;
		round(g, knob, y + 1, 16, 10, 2, mix(0xFFB0314F, 0xFF2E9E62, position));
		caps(g, position > 0.5f ? "ON" : "OFF", knob + 8, y + 3, 0.65f, WHITE);
	}

	// ---- shapes ----

	private static final Map<String, Identifier> IMAGES = new HashMap<>();
	private static int images;

	/** Gives the colour of a point; coordinates run from 0 to the image size. */
	public interface Painter {
		int argb(double x, double y);
	}

	/** An image generated once, with every pixel averaged from a few samples to keep edges soft. */
	public static Identifier image(String key, int w, int h, int samples, Painter painter) {
		Identifier id = IMAGES.get(key);
		if (id != null) return id;
		NativeImage image = new NativeImage(w, h, false);
		for (int x = 0; x < w; x++) {
			for (int y = 0; y < h; y++) {
				int a = 0, r = 0, gr = 0, b = 0;
				for (int i = 0; i < samples; i++) {
					for (int j = 0; j < samples; j++) {
						int c = painter.argb(x + (i + 0.5) / samples, y + (j + 0.5) / samples);
						int ca = c >>> 24;
						a += ca;
						r += (c >> 16 & 255) * ca;
						gr += (c >> 8 & 255) * ca;
						b += (c & 255) * ca;
					}
				}
				image.setPixel(x, y, a == 0 ? 0 : a / (samples * samples) << 24 | r / a << 16 | gr / a << 8 | b / a);
			}
		}
		id = Identifier.fromNamespaceAndPath("saturn", "gen/" + images++);
		Minecraft.getInstance().getTextureManager().register(id, new DynamicTexture(() -> "Saturn " + key, image));
		IMAGES.put(key, id);
		return id;
	}

	/** Screen pixels per unit under the current transform. */
	private static float density(GuiGraphics g) {
		return Math.max(0.25f, Minecraft.getInstance().getWindow().getGuiScale() * Math.abs(g.pose().m00()));
	}

	/** A rounded rectangle with anti-aliased corners. */
	public static void round(GuiGraphics g, float x, float y, float w, float h, float radius, int color) {
		if ((color >>> 24) == 0 || w <= 0 || h <= 0) return;
		float k = density(g);
		g.pose().pushMatrix();
		g.pose().scale(1 / k, 1 / k);
		int left = Math.round(x * k), top = Math.round(y * k);
		int right = Math.round((x + w) * k), bottom = Math.round((y + h) * k);
		int r = Math.max(0, Math.min(Math.min(Math.round(radius * k), 128), Math.min(right - left, bottom - top) / 2));
		if (r > 0) {
			int d = r * 2;
			Identifier disc = image("disc" + r, d, d, 4, (px, py) -> Math.hypot(px - r, py - r) <= r ? 0xFFFFFFFF : 0);
			corner(g, disc, left, top, 0, 0, r, color);
			corner(g, disc, right - r, top, r, 0, r, color);
			corner(g, disc, left, bottom - r, 0, r, r, color);
			corner(g, disc, right - r, bottom - r, r, r, r, color);
			g.fill(left + r, top, right - r, top + r, color);
			g.fill(left + r, bottom - r, right - r, bottom, color);
		}
		g.fill(left, top + r, right, bottom - r, color);
		g.pose().popMatrix();
	}

	private static void corner(GuiGraphics g, Identifier disc, int x, int y, int u, int v, int r, int color) {
		g.blit(RenderPipelines.GUI_TEXTURED, disc, x, y, (float) u, (float) v, r, r, r * 2, r * 2, color);
	}

	/** A one-line rounded outline, one GUI pixel thinned to stay crisp. */
	public static void ring(GuiGraphics g, float x, float y, float w, float h, float radius, int color) {
		if ((color >>> 24) == 0 || w <= 0 || h <= 0) return;
		float k = density(g);
		g.pose().pushMatrix();
		g.pose().scale(1 / k, 1 / k);
		int left = Math.round(x * k), top = Math.round(y * k);
		int right = Math.round((x + w) * k), bottom = Math.round((y + h) * k);
		int t = Math.max(1, Math.round(k * 0.5f));
		int r = Math.max(0, Math.min(Math.min(Math.round(radius * k), 128), Math.min(right - left, bottom - top) / 2));
		if (r > 0) {
			int d = r * 2;
			Identifier id = image("ring" + r + "-" + t, d, d, 4, (px, py) -> {
				double distance = Math.hypot(px - r, py - r);
				return distance <= r && distance >= r - t ? 0xFFFFFFFF : 0;
			});
			corner(g, id, left, top, 0, 0, r, color);
			corner(g, id, right - r, top, r, 0, r, color);
			corner(g, id, left, bottom - r, 0, r, r, color);
			corner(g, id, right - r, bottom - r, r, r, r, color);
		}
		g.fill(left + r, top, right - r, top + t, color);
		g.fill(left + r, bottom - t, right - r, bottom, color);
		g.fill(left, top + Math.max(r, t), left + t, bottom - Math.max(r, t), color);
		g.fill(right - t, top + Math.max(r, t), right, bottom - Math.max(r, t), color);
		g.pose().popMatrix();
	}

	/** Saturn's rings sweeping across an area, drawn at screen resolution so the curves stay smooth. */
	public static void orbits(GuiGraphics g, int w, int h, float centreX, float centreY, float radius) {
		float k = density(g);
		int pw = Math.max(1, Math.round(w * k)), ph = Math.max(1, Math.round(h * k));
		double cx = centreX * k, cy = centreY * k, r = radius * k, cos = Math.cos(-0.34), sin = Math.sin(-0.34);
		// Each band: distance from the centre, width, opacity and colour.
		double[][] bands = {{1, 0.09, 60, 0xF2CE7E}, {1.14, 0.015, 120, 0xFFE7B0}, {1.27, 0.14, 38, 0x9D7BFF}, {1.52, 0.012, 80, 0xC9B4FF}};
		Identifier id = image("orbits-" + pw + "x" + ph + "-" + (int) cx + "-" + (int) cy + "-" + (int) r, pw, ph, 1, (x, y) -> {
			double u = (x - cx) * cos - (y - cy) * sin, v = ((x - cx) * sin + (y - cy) * cos) / 0.34;
			double d = Math.hypot(u, v);
			// Screen distance per unit of d, for soft edges one pixel wide.
			double slope = d < 1 ? 1 : Math.hypot(u, v / 0.34) / d;
			for (double[] band : bands) {
				double edge = (band[1] * r / 2 - Math.abs(d - band[0] * r)) / slope + 0.5;
				if (edge > 0) return (int) (band[2] * Math.min(1, edge)) << 24 | (int) band[3];
			}
			return 0;
		});
		g.pose().pushMatrix();
		g.pose().scale(1 / k, 1 / k);
		g.blit(RenderPipelines.GUI_TEXTURED, id, 0, 0, 0f, 0f, pw, ph, pw, ph);
		g.pose().popMatrix();
	}

	public static void dot(GuiGraphics g, float cx, float cy, float radius, int color) {
		round(g, cx - radius, cy - radius, radius * 2, radius * 2, radius, color);
	}

	/** An on/off switch; position runs from 0 (off) to 1 (on) so it can slide. */
	public static void toggle(GuiGraphics g, int x, int y, float position) {
		round(g, x, y, 22, 12, 6, mix(OFF, accent(), position));
		dot(g, x + 6 + 10 * position, y + 6, 4.5f, WHITE);
	}

	/** A banded planet with a tilted ring, centred on cx, cy. */
	public static void planet(GuiGraphics g, float cx, float cy, float radius) {
		float k = density(g);
		int r = Math.max(4, Math.min(120, Math.round(radius * k)));
		int w = r * 5, h = r * 3;
		Identifier id = image("planet" + r, w, h, 3, (px, py) -> planetPixel(px - w / 2.0, py - h / 2.0, r));
		g.pose().pushMatrix();
		g.pose().scale(1 / k, 1 / k);
		g.blit(RenderPipelines.GUI_TEXTURED, id, Math.round(cx * k) - w / 2, Math.round(cy * k) - h / 2, 0f, 0f, w, h, w, h);
		g.pose().popMatrix();
	}

	private static int planetPixel(double x, double y, double r) {
		double u = x * 0.94 - y * 0.342, v = x * 0.342 + y * 0.94;
		double ring = Math.hypot(u, v * 3.4) / r;
		boolean body = x * x + y * y <= r * r;
		if (ring > 1.35 && ring < 2.25 && (!body || v > 0) && !(ring > 1.78 && ring < 1.88)) {
			return ring < 1.8 ? 0xFFF2CE7E : 0xFF9D7BFF;
		}
		if (!body) return 0;
		int base = mix(0xFFF8E3AE, 0xFFB08652, (float) (0.5 + 0.5 * Math.sin(y / r * 7)));
		return mix(base, 0xFF2A1A45, (float) Math.max(0, Math.min(0.55, (x + y * 0.6) / r * 0.45)));
	}

	// Strokes of each letter of SATURN on a 4 by 6 grid: x1, y1, x2, y2.
	private static final double[][][] WORD = {
			{{4, 0, 0, 0}, {0, 0, 0, 3}, {0, 3, 4, 3}, {4, 3, 4, 6}, {4, 6, 0, 6}},
			{{0, 6, 2, 0}, {2, 0, 4, 6}, {0.8, 3.8, 3.2, 3.8}},
			{{0, 0, 4, 0}, {2, 0, 2, 6}},
			{{0, 0, 0, 6}, {0, 6, 4, 6}, {4, 6, 4, 0}},
			{{0, 6, 0, 0}, {0, 0, 4, 0}, {4, 0, 4, 3}, {4, 3, 0, 3}, {1.5, 3, 4, 6}},
			{{0, 6, 0, 0}, {0, 0, 4, 6}, {4, 6, 4, 0}},
	};

	/** The word SATURN as smooth strokes. Works before any font has loaded. */
	public static void wordmark(GuiGraphics g, float cx, float y, float height, int color) {
		float k = density(g);
		double unit = Math.max(2, Math.min(24, Math.round(height * k / 6)));
		double half = unit * 0.5;
		int w = (int) (unit * 40), h = (int) (unit * 8);
		Identifier id = image("word" + (int) unit, w, h, 3, (px, py) -> {
			for (int i = 0; i < WORD.length; i++) {
				for (double[] s : WORD[i]) {
					double ax = unit * (1 + i * 6.5 + s[0]), ay = unit * (1 + s[1]);
					double dx = unit * (s[2] - s[0]), dy = unit * (s[3] - s[1]);
					double t = Math.max(0, Math.min(1, ((px - ax) * dx + (py - ay) * dy) / (dx * dx + dy * dy)));
					if (Math.hypot(px - ax - t * dx, py - ay - t * dy) <= half) return 0xFFFFFFFF;
				}
			}
			return 0;
		});
		g.pose().pushMatrix();
		g.pose().scale(1 / k, 1 / k);
		// The letters span 36.5 units, starting one unit in.
		g.blit(RenderPipelines.GUI_TEXTURED, id, (int) Math.round(cx * k - unit * 19.25), (int) Math.round(y * k - unit),
				0f, 0f, w, h, w, h, color);
		g.pose().popMatrix();
	}

	/** Night sky with soft glows, twinkling stars and a shooting star. */
	public static void sky(GuiGraphics g, int width, int height) {
		g.fillGradient(0, 0, width, height, 0xFF05050F, 0xFF1D1240);
		g.fillGradient(0, height / 2, width, height, 0x00000000, alpha(accent(), 0x38));
		long now = System.currentTimeMillis();
		for (int i = 0; i < 70; i++) {
			float x = Math.floorMod(i * 7919L * 16 + now * (1 + i % 3) / 60, (long) Math.max(1, width) * 16) / 16f;
			float y = Math.floorMod(i * 104729 + i * i * 31, Math.max(1, height));
			int a = 60 + (int) (150 * (0.5 + 0.5 * Math.sin(now / 600.0 + i)));
			dot(g, x, y, i % 11 == 0 ? 1.2f : 0.6f, alpha(0xFFFFFF, a));
		}
		float t = now % 5000 / 700f;
		if (t < 1) {
			for (int i = 0; i < 14; i++) {
				dot(g, width * (0.15f + 0.5f * t) - i * 2, height * (0.08f + 0.25f * t) - i, 0.7f,
						alpha(0xFFFFFF, (int) ((14 - i) * 16 * (1 - t))));
			}
		}
	}

	// ---- animation ----

	private static final Map<String, float[]> VALUES = new HashMap<>();
	private static final Map<String, Long> TIMES = new HashMap<>();

	/** Glides the value stored under key towards target, at the same speed on any frame rate. */
	public static float toward(String key, float target) {
		long now = System.nanoTime();
		float[] value = VALUES.computeIfAbsent(key, k -> new float[] {target});
		float seconds = Math.min(0.1f, (now - TIMES.getOrDefault(key, now)) / 1.0e9f);
		TIMES.put(key, now);
		value[0] += (target - value[0]) * (1 - (float) Math.exp(-14 * seconds));
		if (Math.abs(target - value[0]) < 0.005f) value[0] = target;
		return value[0];
	}

	public static int mix(int from, int to, float t) {
		t = Math.max(0, Math.min(1, t));
		int out = 0;
		for (int shift = 0; shift <= 24; shift += 8) {
			int a = from >>> shift & 255, b = to >>> shift & 255;
			out |= Math.round(a + (b - a) * t) << shift;
		}
		return out;
	}
}
