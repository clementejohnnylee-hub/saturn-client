package saturn.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import saturn.Ui;

/** Small single colour icons painted in code, on a 0 to 1 grid. */
final class Icons {
	enum Icon {
		PERSON, PEOPLE, DOOR, GEAR, SHIRT, GRID, PLANET, MOVE, CLOSE, BOLT, FOLDER, SEARCH, SLIDERS, SHIELD, CALENDAR, KEYS, SPARK,
		WIND, CHART, TAG, PULSE, CLOCK, CAMERA, CLOUD, ZOOM, AXES, SUN, BARS, CROSSHAIR, SWORD, EYE, HEART, CHAT, GLOBE
	}

	static void draw(GuiGraphics g, Icon icon, int cx, int cy, int size, int color) {
		int px = Math.max(8, (int) (size * Minecraft.getInstance().getWindow().getGuiScale()));
		Identifier id = Ui.image("icon-" + icon + "-" + px, px, px, 4, (x, y) -> inside(icon, x / px, y / px) ? 0xFFFFFFFF : 0);
		g.blit(RenderPipelines.GUI_TEXTURED, id, cx - size / 2, cy - size / 2, 0f, 0f, size, size, px, px, px, px, color);
	}

	private static boolean box(double x, double y, double x0, double y0, double x1, double y1) {
		return x >= x0 && x < x1 && y >= y0 && y < y1;
	}

	private static boolean person(double x, double y) {
		return Math.hypot(x - 0.5, y - 0.27) < 0.23 || y > 0.56 && y < 0.96 && Math.hypot((x - 0.5) / 0.4, (y - 0.96) / 0.4) < 1;
	}

	/** Whether a point is within half a width of the line from one end to the other. */
	private static boolean line(double x, double y, double ax, double ay, double bx, double by, double width) {
		double dx = bx - ax, dy = by - ay;
		double t = Math.max(0, Math.min(1, ((x - ax) * dx + (y - ay) * dy) / (dx * dx + dy * dy)));
		return Math.hypot(x - ax - t * dx, y - ay - t * dy) < width / 2;
	}

	/** A run of joined lines, given as x and y pairs. */
	private static boolean path(double x, double y, double... p) {
		for (int i = 0; i + 3 < p.length; i += 2) {
			if (line(x, y, p[i], p[i + 1], p[i + 2], p[i + 3], 0.11)) return true;
		}
		return false;
	}

	private static boolean circle(double x, double y, double cx, double cy, double radius) {
		return Math.abs(Math.hypot(x - cx, y - cy) - radius) < 0.055;
	}

	private static boolean inside(Icon icon, double x, double y) {
		double r = Math.hypot(x - 0.5, y - 0.5);
		return switch (icon) {
			case PERSON -> person(x, y);
			case PEOPLE -> person((x - 0.5) / 0.75 + 0.5, (y - 0.54) / 0.8 + 0.5)
					|| person((x - 0.17) / 0.55 + 0.5, (y - 0.54) / 0.65 + 0.5) || person((x - 0.83) / 0.55 + 0.5, (y - 0.54) / 0.65 + 0.5);
			case DOOR -> box(x, y, 0.1, 0.08, 0.55, 0.92) && !(Math.hypot(x - 0.44, y - 0.5) < 0.06) || box(x, y, 0.55, 0.44, 0.76, 0.56)
					|| x >= 0.72 && x < 0.96 && Math.abs(y - 0.5) < (0.96 - x);
			case GEAR -> r > 0.16 && r < 0.36 + (Math.cos(Math.atan2(y - 0.5, x - 0.5) * 8) > 0.2 ? 0.12 : 0);
			case SHIRT -> box(x, y, 0.28, 0.14, 0.72, 0.9) && Math.hypot(x - 0.5, y - 0.12) > 0.13
					|| y > 0.16 && y < 0.5 && Math.abs(x - 0.5) < 0.22 + (y - 0.16) * 1.1 && y < 0.62 - Math.abs(x - 0.5) * 0.4;
			case GRID -> (box(x, y, 0.08, 0.12, 0.28, 0.3) || box(x, y, 0.38, 0.12, 0.92, 0.3) || box(x, y, 0.08, 0.41, 0.28, 0.59)
					|| box(x, y, 0.38, 0.41, 0.92, 0.59) || box(x, y, 0.08, 0.7, 0.28, 0.88) || box(x, y, 0.38, 0.7, 0.92, 0.88));
			case PLANET -> {
				double u = (x - 0.5) * 0.9 - (y - 0.5) * 0.44, v = (x - 0.5) * 0.44 + (y - 0.5) * 0.9;
				double ring = Math.hypot(u / 0.5, v / 0.15);
				yield r < 0.29 && !(ring > 0.62 && ring < 0.82 && v > 0) || ring > 0.82 && ring < 1 && (r > 0.31 || v > 0);
			}
			case MOVE -> path(x, y, 0.5, 0.1, 0.5, 0.9) || path(x, y, 0.1, 0.5, 0.9, 0.5) || path(x, y, 0.36, 0.23, 0.5, 0.09, 0.64, 0.23)
					|| path(x, y, 0.36, 0.77, 0.5, 0.91, 0.64, 0.77) || path(x, y, 0.23, 0.36, 0.09, 0.5, 0.23, 0.64)
					|| path(x, y, 0.77, 0.36, 0.91, 0.5, 0.77, 0.64);
			case CLOSE -> path(x, y, 0.22, 0.22, 0.78, 0.78) || path(x, y, 0.78, 0.22, 0.22, 0.78);
			case BOLT -> path(x, y, 0.6, 0.08, 0.26, 0.54, 0.5, 0.54, 0.4, 0.92, 0.74, 0.44, 0.5, 0.44, 0.6, 0.08);
			case FOLDER -> path(x, y, 0.1, 0.22, 0.4, 0.22, 0.5, 0.34, 0.9, 0.34, 0.9, 0.8, 0.1, 0.8, 0.1, 0.22);
			case SEARCH -> circle(x, y, 0.43, 0.43, 0.28) || path(x, y, 0.65, 0.65, 0.88, 0.88);
			case SLIDERS -> path(x, y, 0.22, 0.1, 0.22, 0.9) || path(x, y, 0.5, 0.1, 0.5, 0.9) || path(x, y, 0.78, 0.1, 0.78, 0.9)
					|| box(x, y, 0.1, 0.62, 0.34, 0.76) || box(x, y, 0.38, 0.26, 0.62, 0.4) || box(x, y, 0.66, 0.52, 0.9, 0.66);
			case SHIELD -> path(x, y, 0.5, 0.08, 0.84, 0.22, 0.8, 0.6, 0.5, 0.92, 0.2, 0.6, 0.16, 0.22, 0.5, 0.08);
			case CALENDAR -> path(x, y, 0.12, 0.2, 0.88, 0.2, 0.88, 0.88, 0.12, 0.88, 0.12, 0.2) || path(x, y, 0.12, 0.42, 0.88, 0.42)
					|| path(x, y, 0.32, 0.08, 0.32, 0.26) || path(x, y, 0.68, 0.08, 0.68, 0.26);
			case KEYS -> path(x, y, 0.08, 0.22, 0.92, 0.22, 0.92, 0.78, 0.08, 0.78, 0.08, 0.22) || path(x, y, 0.3, 0.62, 0.7, 0.62)
					|| path(x, y, 0.27, 0.42, 0.3, 0.42) || path(x, y, 0.49, 0.42, 0.51, 0.42) || path(x, y, 0.7, 0.42, 0.73, 0.42);
			case SPARK -> Math.sqrt(Math.abs(x - 0.42)) + Math.sqrt(Math.abs(y - 0.56)) < 0.64
					|| Math.sqrt(Math.abs(x - 0.76)) + Math.sqrt(Math.abs(y - 0.24)) < 0.46;
			case WIND -> path(x, y, 0.1, 0.34, 0.62, 0.34, 0.72, 0.24, 0.64, 0.14) || path(x, y, 0.1, 0.54, 0.84, 0.54, 0.9, 0.62, 0.82, 0.7)
					|| path(x, y, 0.1, 0.74, 0.5, 0.74, 0.58, 0.84);
			case CHART -> path(x, y, 0.12, 0.12, 0.12, 0.88, 0.9, 0.88) || path(x, y, 0.28, 0.66, 0.46, 0.44, 0.62, 0.56, 0.86, 0.24);
			case TAG -> path(x, y, 0.08, 0.24, 0.92, 0.24, 0.92, 0.76, 0.08, 0.76, 0.08, 0.24) || Math.hypot(x - 0.3, y - 0.5) < 0.1
					|| path(x, y, 0.52, 0.42, 0.76, 0.42) || path(x, y, 0.52, 0.6, 0.76, 0.6);
			case PULSE -> path(x, y, 0.06, 0.52, 0.28, 0.52, 0.42, 0.18, 0.58, 0.84, 0.72, 0.52, 0.94, 0.52);
			case CLOCK -> circle(x, y, 0.5, 0.5, 0.39) || path(x, y, 0.5, 0.27, 0.5, 0.5, 0.68, 0.6);
			case CAMERA -> path(x, y, 0.08, 0.32, 0.3, 0.32, 0.38, 0.18, 0.62, 0.18, 0.7, 0.32, 0.92, 0.32, 0.92, 0.82, 0.08, 0.82, 0.08, 0.32)
					|| circle(x, y, 0.5, 0.56, 0.15);
			case CLOUD -> path(x, y, 0.2, 0.66, 0.1, 0.52, 0.18, 0.4, 0.32, 0.4, 0.44, 0.2, 0.66, 0.2, 0.74, 0.4, 0.86, 0.44, 0.9, 0.56,
					0.8, 0.66, 0.2, 0.66) || path(x, y, 0.24, 0.82, 0.76, 0.82);
			case ZOOM -> circle(x, y, 0.43, 0.43, 0.3) || path(x, y, 0.66, 0.66, 0.88, 0.88) || path(x, y, 0.3, 0.43, 0.56, 0.43)
					|| path(x, y, 0.43, 0.3, 0.43, 0.56);
			case AXES -> path(x, y, 0.22, 0.1, 0.22, 0.78, 0.9, 0.78) || path(x, y, 0.1, 0.24, 0.22, 0.1, 0.34, 0.24)
					|| path(x, y, 0.76, 0.66, 0.9, 0.78, 0.76, 0.9);
			case SUN -> circle(x, y, 0.5, 0.5, 0.17) || r > 0.32 && r < 0.47 && Math.cos(Math.atan2(y - 0.5, x - 0.5) * 8) > 0.75;
			case BARS -> box(x, y, 0.14, 0.64, 0.28, 0.86) || box(x, y, 0.43, 0.42, 0.57, 0.86) || box(x, y, 0.72, 0.16, 0.86, 0.86);
			case CROSSHAIR -> circle(x, y, 0.5, 0.5, 0.3) || path(x, y, 0.5, 0.06, 0.5, 0.34) || path(x, y, 0.5, 0.66, 0.5, 0.94)
					|| path(x, y, 0.06, 0.5, 0.34, 0.5) || path(x, y, 0.66, 0.5, 0.94, 0.5);
			case SWORD -> line(x, y, 0.86, 0.14, 0.36, 0.64, 0.15) || path(x, y, 0.22, 0.52, 0.48, 0.78) || path(x, y, 0.32, 0.68, 0.14, 0.86);
			case EYE -> path(x, y, 0.06, 0.5, 0.28, 0.28, 0.5, 0.22, 0.72, 0.28, 0.94, 0.5, 0.72, 0.72, 0.5, 0.78, 0.28, 0.72, 0.06, 0.5)
					|| r < 0.14;
			case HEART -> path(x, y, 0.5, 0.86, 0.12, 0.48, 0.12, 0.28, 0.28, 0.18, 0.5, 0.32, 0.72, 0.18, 0.88, 0.28, 0.88, 0.48, 0.5, 0.86);
			case GLOBE -> circle(x, y, 0.5, 0.5, 0.4) || Math.abs(Math.hypot((x - 0.5) / 0.45, y - 0.5) - 0.4) < 0.07
					|| path(x, y, 0.12, 0.5, 0.88, 0.5) || path(x, y, 0.5, 0.1, 0.5, 0.9);
			case CHAT -> path(x, y, 0.1, 0.18, 0.9, 0.18, 0.9, 0.68, 0.46, 0.68, 0.26, 0.86, 0.26, 0.68, 0.1, 0.68, 0.1, 0.18);
		};
	}

	private Icons() {
	}
}
