package saturn.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import saturn.Config;
import saturn.Ui;

import java.util.ArrayList;
import java.util.List;
import java.util.function.DoubleConsumer;

/**
 * A centred panel that shrinks to fit small screens and glides in. Buttons act on release, so
 * that dragging a list with a finger does not press anything.
 */
public abstract class SaturnScreen extends Screen {
	static final int W = 380, H = 230;
	static final int CARD = Ui.CARD, ON = 0xFF2E9E62, OFF = 0xFFB0485A, WHITE = Ui.WHITE, GREY = Ui.MUTED;

	/** A clickable area, rebuilt every frame so it always matches what is drawn. */
	private record Zone(String id, int x, int y, int w, int h, Runnable click, DoubleConsumer press) {
	}

	private final List<Zone> zones = new ArrayList<>();
	final Screen parent;
	private final long opened = System.currentTimeMillis();
	private float fit = 1, originX, originY;
	private int clipTop, clipBottom = H;
	private Zone held;
	private double travelled;

	/** The scrolling list, when a screen has one. */
	float scroll;
	float scrollTarget;
	int maxScroll;
	private double fling;

	SaturnScreen(String title, Screen parent) {
		super(Component.literal(title));
		this.parent = parent;
	}

	abstract void draw(GuiGraphics g, int mouseX, int mouseY);

	@Override
	public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
		float t = Math.min(1, (System.currentTimeMillis() - opened) / 220f);
		float ease = 1 - (1 - t) * (1 - t) * (1 - t);
		fit = Math.min(1, Math.min((width - 8f) / W, (height - 8f) / H));
		originX = (width - W * fit) / 2;
		originY = (height - H * fit) / 2 + (1 - ease) * 18;
		if (held == null && Math.abs(fling) > 0.2) {
			scrollTarget += (float) fling;
			fling *= 0.9;
		}
		scrollTarget = Math.max(0, Math.min(maxScroll, scrollTarget));
		scroll += (scrollTarget - scroll) * Math.min(1, partialTick * 0.6f + 0.25f);
		zones.clear();
		g.pose().pushMatrix();
		g.pose().translate(originX, originY);
		g.pose().scale(fit, fit);
		Ui.round(g, -1, -1, W + 2, H + 2, 15, 0xA09D7BFF);
		Ui.round(g, 0, 0, W, H, 14, 0xF4100B26);
		Ui.orbits(g, W, H, W * 0.88f, H * 0.1f, 120);
		long now = System.currentTimeMillis();
		for (int i = 0; i < 28; i++) {
			int twinkle = 50 + (int) (110 * (0.5 + 0.5 * Math.sin(now / 700.0 + i * 1.7)));
			Ui.dot(g, 8 + i * 131 % (W - 16), 6 + i * 71 % (H - 12), i % 7 == 0 ? 1 : 0.5f, Ui.alpha(0xFFFFFF, twinkle));
		}
		Ui.round(g, W * 0.3f, -1, W * 0.4f, 1.5f, 0.75f, 0xFFF2CE7E);
		draw(g, (int) localX(mouseX), (int) localY(mouseY));
		g.pose().popMatrix();
	}

	double localX(double screenX) {
		return (screenX - originX) / fit;
	}

	double localY(double screenY) {
		return (screenY - originY) / fit;
	}

	double[] toScreen(double x, double y) {
		return new double[] {originX + x * fit, originY + y * fit};
	}

	float fit() {
		return fit;
	}

	/** Cuts drawing and clicking to a band of the panel. */
	void clip(GuiGraphics g, int x, int top, int w, int bottom) {
		clipTop = top;
		clipBottom = bottom;
		g.enableScissor(x, top, x + w, bottom);
	}

	void unclip(GuiGraphics g) {
		g.disableScissor();
		clipTop = 0;
		clipBottom = H;
	}

	private void add(String id, int x, int y, int w, int h, Runnable click, DoubleConsumer press) {
		int top = Math.max(y, clipTop), bottom = Math.min(y + h, clipBottom);
		if (bottom > top) zones.add(new Zone(id, x, top, w, bottom - top, click, press));
	}

	void zone(String id, int x, int y, int w, int h, Runnable click) {
		add(id, x, y, w, h, click, null);
	}

	/** Reacts as soon as it is touched, for sliders. */
	void press(String id, int x, int y, int w, int h, DoubleConsumer action) {
		add(id, x, y, w, h, null, action);
	}

	static boolean inside(double mx, double my, int x, int y, int w, int h) {
		return mx >= x && my >= y && mx < x + w && my < y + h;
	}

	void button(GuiGraphics g, String label, int x, int y, int w, int color, int mouseX, int mouseY, Runnable action) {
		String id = label.equals("<") || label.equals(">") ? label + y : label;
		float hover = Ui.toward(getClass().getSimpleName() + id + x, inside(mouseX, mouseY, x, y, w, 16) ? 1 : 0);
		Ui.round(g, x, y, w, 16, 7, Ui.mix(color, 0xFF5A52A0, hover * 0.45f));
		Ui.center(g, label, x + w / 2, y + 4, WHITE);
		zone(id, x, y, w, 16, action);
	}

	/** Centre of a clickable area in screen coordinates, or null if it is not shown. */
	public double[] centre(String id) {
		for (Zone z : zones) {
			if (z.id.equals(id)) return new double[] {originX + (z.x + z.w / 2.0) * fit, originY + (z.y + z.h / 2.0) * fit};
		}
		return null;
	}

	private Zone at(double x, double y) {
		// Later zones are drawn on top.
		for (int i = zones.size() - 1; i >= 0; i--) {
			Zone z = zones.get(i);
			if (inside(x, y, z.x, z.y, z.w, z.h)) return z;
		}
		return null;
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		held = at(localX(event.x()), localY(event.y()));
		travelled = 0;
		fling = 0;
		if (held != null && held.press != null) held.press.accept(localX(event.x()));
		return true;
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
		travelled += Math.abs(dy) / fit;
		if (maxScroll > 0 && travelled > 4) {
			fling = -dy / fit;
			scrollTarget -= (float) (dy / fit);
			scroll = Math.max(0, Math.min(maxScroll, scrollTarget));
		}
		return true;
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent event) {
		Zone up = at(localX(event.x()), localY(event.y()));
		if (held != null && held.click != null && up != null && up.id.equals(held.id) && travelled <= 4) held.click.run();
		held = null;
		return true;
	}

	@Override
	public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
		scrollTarget -= (float) scrollY * 30;
		return true;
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
