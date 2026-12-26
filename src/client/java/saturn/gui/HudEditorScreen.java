package saturn.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import saturn.Config;
import saturn.Draw;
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

	public HudEditorScreen(Screen parent) {
		super(Component.literal("Edit HUD"));
		this.parent = parent;
	}

	private int barX() {
		return width / 2 - 110;
	}

	private int barY() {
		return height / 2 - 8;
	}

	@Override
	public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
		boxes.clear();
		for (Module m : Modules.ALL) {
			if (!m.enabled || !m.isHud()) continue;
			int[] b = Hud.draw(g, m, true);
			if (b == null) continue;
			boxes.put(m, b);
			int color = m == selected ? 0xFFE8C476 : 0x80FFFFFF;
			g.fill(b[0] - 1, b[1] - 1, b[0] + b[2] + 1, b[1], color);
			g.fill(b[0] - 1, b[1] + b[3], b[0] + b[2] + 1, b[1] + b[3] + 1, color);
			g.fill(b[0] - 1, b[1], b[0], b[1] + b[3], color);
			g.fill(b[0] + b[2], b[1], b[0] + b[2] + 1, b[1] + b[3], color);
			if (m == selected) g.fill(b[0] + b[2] - 3, b[1] + b[3] - 3, b[0] + b[2] + 5, b[1] + b[3] + 5, color);
		}
		if (moving) {
			g.fill(width / 2, 0, width / 2 + 1, height, 0x30FFFFFF);
			g.fill(0, height / 2, width, height / 2 + 1, 0x30FFFFFF);
		}
		g.drawCenteredString(font, selected == null ? "Drag to move. Tap a mod to select it." : selected.name, width / 2, barY() - 12, 0xFFFFFFFF);
		String[] labels = {"Done", "Smaller", "Bigger", "Disable"};
		for (int i = 0; i < labels.length; i++) {
			Draw.round(g, barX() + i * 56, barY(), 52, 16, 0xE0222233);
			g.drawCenteredString(font, labels[i], barX() + i * 56 + 26, barY() + 4, i > 0 && selected == null ? 0xFF666677 : 0xFFFFFFFF);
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
		if (y >= barY() && y < barY() + 16 && x >= barX() && x < barX() + 224) {
			int i = (int) (x - barX()) / 56;
			if (i == 0) onClose();
			else if (selected != null) {
				if (i == 1) resize(selected.scale - 0.1);
				if (i == 2) resize(selected.scale + 0.1);
				if (i == 3) {
					selected.enabled = false;
					selected = null;
				}
			}
			return true;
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
			selected.x = place(event.x() - grabX, width - b[2]);
			selected.y = place(event.y() - grabY, height - b[3]);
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
