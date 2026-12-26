package saturn;

import net.minecraft.client.gui.GuiGraphics;

public final class Draw {
	/** A rectangle with softly cut corners. */
	public static void round(GuiGraphics g, int x, int y, int w, int h, int color) {
		if ((color >>> 24) == 0 || w < 4 || h < 4) return;
		g.fill(x + 2, y, x + w - 2, y + 1, color);
		g.fill(x + 1, y + 1, x + w - 1, y + 2, color);
		g.fill(x, y + 2, x + w, y + h - 2, color);
		g.fill(x + 1, y + h - 2, x + w - 1, y + h - 1, color);
		g.fill(x + 2, y + h - 1, x + w - 2, y + h, color);
	}
}
