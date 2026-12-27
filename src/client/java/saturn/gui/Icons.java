package saturn.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import saturn.Ui;

/** Small white icons painted in code, on a 0 to 1 grid. */
public final class Icons {
	public enum Icon { PERSON, PEOPLE, DOOR, GEAR, SHIRT, GRID, HEART, FOOD, SHIELD, BUBBLE }

	public static void draw(GuiGraphics g, Icon icon, int cx, int cy, int size, int color) {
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
			case HEART -> Math.hypot(x - 0.29, y - 0.34) < 0.25 || Math.hypot(x - 0.71, y - 0.34) < 0.25
					|| y >= 0.4 && y < 0.94 && Math.abs(x - 0.5) < 0.455 * (0.94 - y) / 0.52;
			// A drumstick: round meat, a bone and two knobs.
			case FOOD -> Math.hypot(x - 0.62, y - 0.38) < 0.33 || Math.abs(x + y - 1) < 0.1 && x > 0.16 && x < 0.5
					|| Math.hypot(x - 0.13, y - 0.76) < 0.11 || Math.hypot(x - 0.25, y - 0.88) < 0.11;
			case SHIELD -> y > 0.08 && y < 0.5 && Math.abs(x - 0.5) < 0.4 || y >= 0.5 && Math.hypot((x - 0.5) / 0.4, (y - 0.5) / 0.46) < 1;
			case BUBBLE -> r < 0.46 && r > 0.33 || Math.hypot(x - 0.37, y - 0.36) < 0.1;
		};
	}

	private Icons() {
	}
}
