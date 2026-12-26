package saturn.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import saturn.Config;
import saturn.Draw;

import java.util.ArrayList;
import java.util.List;

/** A centred panel that shrinks to fit small screens and pops in when opened. */
abstract class SaturnScreen extends Screen {
	static final int W = 360, H = 220;
	static final int PANEL = 0xF0141420, CARD = 0xFF222233, HOVER = 0xFF303048, GOLD = 0xFFE8C476,
			ON = 0xFF2E9E62, OFF = 0xFF9E3A44, WHITE = 0xFFFFFFFF, GREY = 0xFFAAAABB;

	/** A clickable area, rebuilt every frame so it always matches what is drawn. */
	private record Zone(int x, int y, int w, int h, Click click) {
	}

	interface Click {
		void click(double x, double y, int button);
	}

	private final List<Zone> zones = new ArrayList<>();
	final Screen parent;
	private final long opened = System.currentTimeMillis();
	private float fit = 1, originX, originY;

	SaturnScreen(String title, Screen parent) {
		super(Component.literal(title));
		this.parent = parent;
	}

	abstract void draw(GuiGraphics g, int mouseX, int mouseY);

	@Override
	public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
		float t = Math.min(1, (System.currentTimeMillis() - opened) / 160f);
		float ease = 1 - (1 - t) * (1 - t) * (1 - t);
		fit = Math.min(1, Math.min((width - 8f) / W, (height - 8f) / H)) * (0.92f + 0.08f * ease);
		originX = (width - W * fit) / 2;
		originY = (height - H * fit) / 2;
		zones.clear();
		g.pose().pushMatrix();
		g.pose().translate(originX, originY);
		g.pose().scale(fit, fit);
		Draw.round(g, 0, 0, W, H, PANEL);
		g.fill(8, 24, W - 8, 25, GOLD);
		g.drawString(font, title, 10, 9, GOLD, true);
		draw(g, (int) localX(mouseX), (int) localY(mouseY));
		g.pose().popMatrix();
	}

	double localX(double screenX) {
		return (screenX - originX) / fit;
	}

	double localY(double screenY) {
		return (screenY - originY) / fit;
	}

	void zone(int x, int y, int w, int h, Click click) {
		zones.add(new Zone(x, y, w, h, click));
	}

	static boolean inside(double mx, double my, int x, int y, int w, int h) {
		return mx >= x && my >= y && mx < x + w && my < y + h;
	}

	void button(GuiGraphics g, String label, int x, int y, int w, int color, int mouseX, int mouseY, Runnable action) {
		Draw.round(g, x, y, w, 16, inside(mouseX, mouseY, x, y, w, 16) && color == CARD ? HOVER : color);
		g.drawCenteredString(font, label, x + w / 2, y + 4, WHITE);
		zone(x, y, w, 16, (mx, my, b) -> action.run());
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		double x = localX(event.x()), y = localY(event.y());
		// Later zones are drawn on top.
		for (int i = zones.size() - 1; i >= 0; i--) {
			Zone z = zones.get(i);
			if (inside(x, y, z.x, z.y, z.w, z.h)) {
				z.click.click(x, y, event.button());
				return true;
			}
		}
		return super.mouseClicked(event, doubleClick);
	}

	@Override
	public void onClose() {
		Config.save();
		minecraft.setScreen(parent);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
