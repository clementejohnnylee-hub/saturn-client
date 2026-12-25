package saturn;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Drag the outlined boxes to move the HUD. */
final class HudEditorScreen extends Screen {
	private final Screen parent;
	private Widget dragging;
	private int grabX;
	private int grabY;

	HudEditorScreen(Screen parent) {
		super(Component.literal("Edit HUD"));
		this.parent = parent;
	}

	@Override
	public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
		g.fill(0, 0, width, height, 0x40000000);
	}

	@Override
	public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
		super.render(g, mouseX, mouseY, partialTick);
		for (Widget w : Widget.values()) {
			int x = w.left(width);
			int y = w.top(height);
			int color = w == dragging ? Theme.WHITE : Theme.accent.color;
			g.fill(x, y, x + w.width(), y + 1, color);
			g.fill(x, y + w.height() - 1, x + w.width(), y + w.height(), color);
			g.fill(x, y, x + 1, y + w.height(), color);
			g.fill(x + w.width() - 1, y, x + w.width(), y + w.height(), color);
			g.drawString(font, w.label, x + 3, y + w.height() - 10, color, true);
		}
		g.drawCenteredString(font, "Drag boxes to move them", width / 2, height - 62, Theme.WHITE);
		button(g, "Reset", width / 2 - 82, mouseX, mouseY);
		button(g, "Done", width / 2 + 2, mouseX, mouseY);
	}

	private void button(GuiGraphics g, String label, int x, int mouseX, int mouseY) {
		int y = height - 48;
		boolean hover = mouseX >= x && mouseX < x + 80 && mouseY >= y && mouseY < y + 18;
		g.fill(x, y, x + 80, y + 18, hover ? Theme.CARD_HOVER : Theme.CARD);
		g.drawCenteredString(font, label, x + 40, y + 5, Theme.WHITE);
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		double mx = event.x();
		double my = event.y();
		if (my >= height - 48 && my < height - 30) {
			if (mx >= width / 2 - 82 && mx < width / 2 - 2) {
				for (Widget w : Widget.values()) {
					w.x = w.defaultX;
					w.y = w.defaultY;
				}
				return true;
			}
			if (mx >= width / 2 + 2 && mx < width / 2 + 82) {
				onClose();
				return true;
			}
		}
		for (Widget w : Widget.values()) {
			int x = w.left(width);
			int y = w.top(height);
			if (mx >= x && mx < x + w.width() && my >= y && my < y + w.height()) {
				dragging = w;
				grabX = (int) mx - x;
				grabY = (int) my - y;
				return true;
			}
		}
		return super.mouseClicked(event, doubleClick);
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
		if (dragging == null) return super.mouseDragged(event, dragX, dragY);
		dragging.x = Math.max(0, Math.min((int) event.x() - grabX, width - dragging.width()));
		dragging.y = Math.max(0, Math.min((int) event.y() - grabY, height - dragging.height()));
		return true;
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent event) {
		dragging = null;
		return super.mouseReleased(event);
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
