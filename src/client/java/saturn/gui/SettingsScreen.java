package saturn.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import saturn.Draw;
import saturn.Hud;
import saturn.Module;
import saturn.Modules;
import saturn.Setting;

public final class SettingsScreen extends SaturnScreen {
	private static final int ROWS = 8;
	private final Module module;
	private Setting dragging;
	private int first;

	public SettingsScreen(Screen parent, Module module) {
		super(module.name, parent);
		this.module = module;
	}

	@Override
	void draw(GuiGraphics g, int mouseX, int mouseY) {
		button(g, "Reset", W - 104, 5, 46, CARD, mouseX, mouseY, module::reset);
		button(g, "Back", W - 54, 5, 46, CARD, mouseX, mouseY, this::onClose);
		boolean crosshair = module == Modules.CROSSHAIR;
		int rowWidth = crosshair ? 270 : W - 16;
		for (int i = 0; i < ROWS && first + i < module.settings.size(); i++) {
			Setting s = module.settings.get(first + i);
			int y = 30 + i * 21;
			Draw.round(g, 8, y, rowWidth, 19, CARD);
			g.drawString(font, s.label, 14, y + 6, WHITE, false);
			int right = 8 + rowWidth;
			switch (s.kind) {
				case TOGGLE -> button(g, s.text(), right - 56, y + 2, 52, s.on() ? ON : OFF, mouseX, mouseY, () -> s.set(s.on() ? 0 : 1));
				case SLIDER -> {
					int x = right - 124;
					g.fill(x, y + 8, x + 80, y + 11, 0xFF55556A);
					int knob = x + (int) Math.round((s.get() - s.min) / (s.max - s.min) * 80);
					g.fill(x, y + 8, knob, y + 11, GOLD);
					g.fill(knob - 2, y + 4, knob + 3, y + 15, WHITE);
					g.drawString(font, s.text(), x + 88, y + 6, GOLD, false);
					zone(x - 4, y, 88, 19, (mx, my, b) -> {
						dragging = s;
						slide(mx, x);
					});
				}
				default -> {
					int color = s.kind == Setting.Kind.COLOR ? s.argb() : WHITE;
					button(g, "<", right - 122, y + 2, 16, 0xFF44445C, mouseX, mouseY, () -> s.cycle(-1));
					g.drawCenteredString(font, s.text(), right - 63, y + 6, color);
					button(g, ">", right - 20, y + 2, 16, 0xFF44445C, mouseX, mouseY, () -> s.cycle(1));
				}
			}
		}
		if (module.settings.size() > ROWS) {
			button(g, "Up", 8, 200, 40, CARD, mouseX, mouseY, () -> first = Math.max(0, first - 1));
			button(g, "Down", 52, 200, 40, CARD, mouseX, mouseY, () -> first = Math.min(module.settings.size() - ROWS, first + 1));
		}
		if (crosshair) {
			Draw.round(g, 282, 30, 70, 70, 0xFF5A7A9A);
			g.pose().pushMatrix();
			g.pose().translate(317, 65);
			Hud.shape(g, module, 0, 0, module.get("color").argb());
			g.pose().popMatrix();
			g.drawCenteredString(font, module.enabled ? "Enabled" : "Disabled", 317, 106, module.enabled ? ON : OFF);
		}
	}

	private void slide(double mouseX, int x) {
		dragging.set(dragging.min + (mouseX - x) / 80.0 * (dragging.max - dragging.min));
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
		if (dragging == null) return false;
		int rowWidth = module == Modules.CROSSHAIR ? 270 : W - 16;
		slide(localX(event.x()), 8 + rowWidth - 124);
		return true;
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent event) {
		dragging = null;
		return super.mouseReleased(event);
	}
}
