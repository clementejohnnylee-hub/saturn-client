package saturn.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import saturn.Config;
import saturn.Ui;
import saturn.Hud;
import saturn.Module;
import saturn.Modules;

import java.util.LinkedHashMap;
import java.util.Map;

/** Drag a module to move it, drag its corner handle to resize it. */
public final class HudEditorScreen extends Screen {
	private final Screen parent;
	private final Map<Module, int[]> boxes = new LinkedHashMap<>();
	private Module selected;
	private boolean moving, resizing;
	private double grabX, grabY;
	/** Lines shown while a module is lined up with another, or -1 for none. */
	private int guideX = -1, guideY = -1;
	private static final String[] ACTIONS = {"Smaller", "Bigger", "Options", "Reset", "Disable"};

	public HudEditorScreen(Screen parent) {
		super(Component.literal("Edit HUD"));
		this.parent = parent;
	}

	private int barY() {
		return height / 2 - 18;
	}

	private boolean over(double x, double y, int left, int top, int w) {
		return x >= left && x < left + w && y >= top && y < top + 16;
	}

	private void button(GuiGraphics g, String label, int x, int y, int w, int color, int mouseX, int mouseY) {
		Ui.round(g, x, y, w, 16, 4, Ui.mix(color, 0xFFFFFFFF, over(mouseX, mouseY, x, y, w) ? 0.15f : 0));
		Ui.ring(g, x, y, w, 16, 4, 0x40FFFFFF);
		Ui.center(g, label, x + w / 2, y + 4, 0xFFFFFFFF);
	}

	@Override
	public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
		boxes.clear();
		for (Module m : Modules.ALL) {
			if (!m.enabled || !m.isHud()) continue;
			int[] b = Hud.draw(g, m, true);
			if (b == null) continue;
			boxes.put(m, b);
			float lit = Ui.toward("edit-" + m.id, m == selected ? 1 : 0);
			Ui.ring(g, b[0] - 2, b[1] - 2, b[2] + 4, b[3] + 4, 2, Ui.mix(0x80FFFFFF, Ui.accent(), lit));
			if (m == selected) Ui.round(g, b[0] + b[2] - 2, b[1] + b[3] - 2, 7, 7, 1, Ui.accent());
		}
		if (moving) {
			g.fill(width / 2, 0, width / 2 + 1, height, 0x30FFFFFF);
			g.fill(0, height / 2, width, height / 2 + 1, 0x30FFFFFF);
			if (guideX >= 0) g.fill(guideX, 0, guideX + 1, height, Ui.accent());
			if (guideY >= 0) g.fill(0, guideY, width, guideY + 1, Ui.accent());
			return;
		}
		Ui.center(g, selected == null ? "Drag to move. Tap a mod to select it." : selected.name, width / 2, barY() - 12, 0xFFFFFFFF);
		button(g, "Mods", width / 2 - 62, barY(), 60, 0xF01D1E23, mouseX, mouseY);
		button(g, "Done", width / 2 + 2, barY(), 60, Ui.mix(Ui.accent(), 0xFF000000, 0.3f), mouseX, mouseY);
		if (selected == null) return;
		for (int i = 0; i < ACTIONS.length; i++) {
			button(g, ACTIONS[i], width / 2 - 123 + i * 50, barY() + 20, 46, ACTIONS[i].equals("Disable") ? 0xF0A82D4B : 0xF01D1E23, mouseX, mouseY);
		}
	}

	private void act(String action) {
		switch (action) {
			case "Smaller" -> resize(selected.scale - 0.1);
			case "Bigger" -> resize(selected.scale + 0.1);
			case "Options" -> minecraft.setScreen(new SettingsScreen(this, selected));
			case "Reset" -> {
				selected.reset();
				selected.enabled = true;
			}
			default -> {
				selected.enabled = false;
				selected = null;
			}
		}
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		double x = event.x(), y = event.y();
		// The resize handle of the selected module wins over anything under it.
		int[] current = selected == null ? null : boxes.get(selected);
		if (current != null && x >= current[0] + current[2] - 4 && x < current[0] + current[2] + 6
				&& y >= current[1] + current[3] - 4 && y < current[1] + current[3] + 6) {
			resizing = true;
			return true;
		}
		if (over(x, y, width / 2 + 2, barY(), 60)) {
			onClose();
			return true;
		}
		if (over(x, y, width / 2 - 62, barY(), 60)) {
			Config.save();
			minecraft.setScreen(new MenuScreen(null));
			return true;
		}
		if (selected != null) {
			for (int i = 0; i < ACTIONS.length; i++) {
				if (!over(x, y, width / 2 - 123 + i * 50, barY() + 20, 46)) continue;
				act(ACTIONS[i]);
				return true;
			}
		}
		Module hit = null;
		for (var e : boxes.entrySet()) {
			int[] b = e.getValue();
			if (x >= b[0] && y >= b[1] && x < b[0] + b[2] && y < b[1] + b[3]) hit = e.getKey();
		}
		selected = hit;
		if (hit != null) {
			moving = true;
			grabX = x - boxes.get(hit)[0];
			grabY = y - boxes.get(hit)[1];
		}
		return true;
	}

	private void resize(double scale) {
		selected.scale = Math.max(0.5, Math.min(3, scale));
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
		int[] b = selected == null ? null : boxes.get(selected);
		if (b == null) return false;
		if (resizing) {
			double base = b[2] / selected.scale;
			resize((event.x() - b[0]) / base);
		} else if (moving) {
			int freeX = width - b[2] - Hud.MARGIN * 2, freeY = height - b[3] - Hud.MARGIN * 2;
			double left = event.x() - grabX, top = event.y() - grabY;
			guideX = guideY = -1;
			// Lines up with the edges of the other modules when close to them.
			for (var e : boxes.entrySet()) {
				if (e.getKey() == selected) continue;
				int[] o = e.getValue();
				if (guideX < 0 && Math.abs(left - o[0]) < 4) left = guideX = o[0];
				if (guideX < 0 && Math.abs(left + b[2] - o[0] - o[2]) < 4) {
					guideX = o[0] + o[2];
					left = guideX - b[2];
				}
				if (guideY < 0 && Math.abs(top - o[1]) < 4) top = guideY = o[1];
				if (guideY < 0 && Math.abs(top + b[3] - o[1] - o[3]) < 4) {
					guideY = o[1] + o[3];
					top = guideY - b[3];
				}
			}
			selected.x = place(left - Hud.MARGIN, freeX);
			selected.y = place(top - Hud.MARGIN, freeY);
		}
		return true;
	}

	/** Position as a fraction of the free space, snapping to both edges and the middle. */
	private static double place(double pixels, int free) {
		if (free <= 0) return 0;
		double v = Math.max(0, Math.min(free, pixels));
		if (v < 5) v = 0;
		if (v > free - 5) v = free;
		if (Math.abs(v - free / 2.0) < 5) v = free / 2.0;
		return v / free;
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent event) {
		moving = false;
		resizing = false;
		guideX = guideY = -1;
		return true;
	}

	@Override
	public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
		if (selected != null) resize(selected.scale + Math.signum(scrollY) * 0.1);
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
