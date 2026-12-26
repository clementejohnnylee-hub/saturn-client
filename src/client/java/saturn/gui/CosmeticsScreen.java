package saturn.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import saturn.Cosmetics;
import saturn.Draw;

public final class CosmeticsScreen extends SaturnScreen {
	public CosmeticsScreen(Screen parent) {
		super("Cosmetics", parent);
	}

	@Override
	void draw(GuiGraphics g, int mouseX, int mouseY) {
		button(g, "Back", W - 54, 5, 46, CARD, mouseX, mouseY, this::onClose);
		for (int i = 0; i < Cosmetics.NAMES.length; i++) {
			int index = i;
			int x = 14 + (i % 3) * 114;
			int y = 32 + (i / 3) * 88;
			boolean chosen = Cosmetics.selected() == i;
			if (chosen) Draw.round(g, x - 2, y - 2, 108, 84, GOLD);
			Draw.round(g, x, y, 104, 80, inside(mouseX, mouseY, x, y, 104, 80) ? HOVER : CARD);
			if (i > 0) {
				// The back of the cape, three pixels per texel.
				for (int px = 0; px < 10; px++) {
					for (int py = 0; py < 16; py++) {
						g.fill(x + 37 + px * 3, y + 8 + py * 3, x + 40 + px * 3, y + 11 + py * 3, Cosmetics.pixel(i, px + 1, py + 1));
					}
				}
			}
			g.drawCenteredString(font, Cosmetics.NAMES[i], x + 52, y + 66, chosen ? GOLD : WHITE);
			zone(x, y, 104, 80, (mx, my, b) -> {
				Cosmetics.select(index);
				saturn.Config.save();
			});
		}
		g.drawCenteredString(font, "Capes are visible only to you", W / 2, 208, GREY);
	}
}
