package saturn;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Card grid: tap a card to turn a feature on or off. */
final class MenuScreen extends Screen {
	private final Screen parent;

	MenuScreen(Screen parent) {
		super(Component.literal("Saturn Client"));
		this.parent = parent;
	}

	private int panelWidth() {
		return Math.min(width - 8, 390);
	}

	private int panelHeight() {
		return Math.min(height - 8, 210);
	}

	private int left() {
		return (width - panelWidth()) / 2;
	}

	private int top() {
		return (height - panelHeight()) / 2;
	}

	/** x, y, width, height of card i. */
	private int[] card(int i) {
		int rows = (Feature.values().length + 2) / 3;
		int w = (panelWidth() - 24) / 3;
		int h = (panelHeight() - 58) / rows;
		return new int[] {left() + 8 + (i % 3) * (w + 4), top() + 28 + (i / 3) * h, w, h - 4};
	}

	private static boolean inside(double x, double y, int[] box) {
		return x >= box[0] && x < box[0] + box[2] && y >= box[1] && y < box[1] + box[3];
	}

	private int[] done() {
		return new int[] {width / 2 - 50, top() + panelHeight() - 24, 100, 18};
	}

	@Override
	public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
		if (minecraft.level == null) Theme.background(g, width, height);
		else g.fill(0, 0, width, height, 0x90070716);
	}

	@Override
	public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
		super.render(g, mouseX, mouseY, partialTick);
		g.fill(left(), top(), left() + panelWidth(), top() + panelHeight(), Theme.PANEL);
		g.fill(left(), top(), left() + panelWidth(), top() + 2, Theme.GOLD);
		Theme.saturn(g, left() + 24, top() + 14, 6);
		g.drawCenteredString(font, "SATURN CLIENT", width / 2, top() + 10, Theme.GOLD);

		Feature[] features = Feature.values();
		for (int i = 0; i < features.length; i++) {
			int[] c = card(i);
			Feature f = features[i];
			g.fill(c[0], c[1], c[0] + c[2], c[1] + c[3], inside(mouseX, mouseY, c) ? Theme.CARD_HOVER : Theme.CARD);
			g.fill(c[0], c[1] + c[3] - 12, c[0] + c[2], c[1] + c[3], f.enabled ? Theme.ON : Theme.OFF);
			g.drawCenteredString(font, font.plainSubstrByWidth(f.label, c[2] - 4), c[0] + c[2] / 2,
					c[1] + Math.max(1, (c[3] - 20) / 2), Theme.WHITE);
			g.drawCenteredString(font, f.enabled ? "ENABLED" : "DISABLED", c[0] + c[2] / 2, c[1] + c[3] - 10, Theme.WHITE);
		}

		int[] d = done();
		g.fill(d[0], d[1], d[0] + d[2], d[1] + d[3], inside(mouseX, mouseY, d) ? Theme.CARD_HOVER : Theme.OFF);
		g.drawCenteredString(font, "Done", width / 2, d[1] + 5, Theme.WHITE);
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		if (event.button() == 0) {
			Feature[] features = Feature.values();
			for (int i = 0; i < features.length; i++) {
				if (inside(event.x(), event.y(), card(i))) {
					features[i].enabled = !features[i].enabled;
					SaturnClient.apply(features[i]);
					Config.save();
					return true;
				}
			}
			if (inside(event.x(), event.y(), done())) {
				onClose();
				return true;
			}
		}
		return super.mouseClicked(event, doubleClick);
	}

	@Override
	public void onClose() {
		minecraft.setScreen(parent);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
