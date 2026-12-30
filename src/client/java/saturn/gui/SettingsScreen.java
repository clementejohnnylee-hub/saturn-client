package saturn.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import saturn.Ui;
import saturn.Hud;
import saturn.Module;
import saturn.Modules;
import saturn.Setting;

public final class SettingsScreen extends SaturnScreen {
	private static final int TOP = 34, BOTTOM = H - 6, ROW = 21;
	private final Module module;
	private Setting dragging;

	public SettingsScreen(Screen parent, Module module) {
		super(module.name, parent);
		this.module = module;
	}

	@Override
	void draw(GuiGraphics g, int mouseX, int mouseY) {
		Icons.draw(g, Icons.Icon.PLANET, 17, 14, 18, WHITE);
		Ui.text(g, module.name, 30, 5, WHITE, false);
		Ui.text(g, Ui.trim(module.description, W - 150), 30, 16, GREY, false);
		Ui.round(g, 0, 28, W, 1, 0, 0x22FFFFFF);
		button(g, "Reset", W - 104, 6, 46, CARD, mouseX, mouseY, module::reset);
		button(g, "Back", W - 54, 6, 46, CARD, mouseX, mouseY, this::onClose);
		boolean crosshair = module == Modules.CROSSHAIR;
		int rowWidth = crosshair ? 266 : W - 16;
		int offset = Math.round(scroll);
		clip(g, 8, TOP, rowWidth, BOTTOM);
		for (int i = 0; i < module.settings.size(); i++) {
			Setting s = module.settings.get(i);
			int y = TOP + i * ROW - offset;
			if (y > BOTTOM || y + ROW < TOP) continue;
			Ui.round(g, 8, y, rowWidth, ROW - 2, 4, 0x14FFFFFF);
			Ui.text(g, s.label, 50, y + 5, WHITE, false);
			int right = 8 + rowWidth;
			switch (s.kind) {
				case TOGGLE -> {
					Ui.onOff(g, 14, y + 4, Ui.toward(module.id + s.id, s.on() ? 1 : 0));
					zone(s.id, 8, y, rowWidth, ROW - 2, () -> s.set(s.on() ? 0 : 1));
				}
				case SLIDER -> {
					int x = right - 124;
					float knob = x + (float) ((s.get() - s.min) / (s.max - s.min) * 80);
					Ui.round(g, x, y + 8, 80, 3, 1.5f, Ui.OFF);
					Ui.round(g, x, y + 8, knob - x, 3, 1.5f, Ui.accent());
					Ui.dot(g, knob, y + 9.5f, 4.5f, WHITE);
					Ui.text(g, s.text(), x + 88, y + 5, Ui.accent(), false);
					press(s.id, x - 4, y, 88, ROW - 2, mx -> {
						dragging = s;
						slide(mx, x);
					});
				}
				default -> {
					int color = s.kind == Setting.Kind.COLOR ? s.argb() : WHITE;
					button(g, "<", right - 122, y + 2, 16, Ui.OFF, mouseX, mouseY, () -> s.cycle(-1));
					Ui.center(g, s.text(), right - 63, y + 5, color);
					button(g, ">", right - 20, y + 2, 16, Ui.OFF, mouseX, mouseY, () -> s.cycle(1));
				}
			}
		}
		unclip(g);
		maxScroll = Math.max(0, module.settings.size() * ROW - (BOTTOM - TOP));
		if (crosshair) {
			Ui.round(g, 282, TOP, 90, 70, 6, 0xFF5A7A9A);
			g.pose().pushMatrix();
			g.pose().translate(327, TOP + 35);
			Hud.shape(g, module, 0, 0, module.get("color").argb());
			g.pose().popMatrix();
			Ui.center(g, module.enabled ? "Enabled" : "Disabled", 327, TOP + 76, module.enabled ? ON : OFF);
		}
	}

	private void slide(double mouseX, int x) {
		dragging.set(dragging.min + (mouseX - x) / 80.0 * (dragging.max - dragging.min));
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
		if (dragging == null) return super.mouseDragged(event, dx, dy);
		int rowWidth = module == Modules.CROSSHAIR ? 266 : W - 16;
		slide(localX(event.x()), 8 + rowWidth - 124);
		return true;
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent event) {
		dragging = null;
		return super.mouseReleased(event);
	}
}
