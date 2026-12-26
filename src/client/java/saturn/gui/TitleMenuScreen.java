package saturn.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import saturn.Ui;

public final class TitleMenuScreen extends Screen {
	private static final String[] ITEMS = {"Singleplayer", "Multiplayer", "Options", "Saturn Mods", "Quit"};

	public TitleMenuScreen() {
		super(Component.literal("Saturn Client"));
	}

	private int top() {
		return height - ITEMS.length * 23 - 10;
	}

	@Override
	public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
		Ui.sky(g, width, height);
	}

	@Override
	public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
		super.render(g, mouseX, mouseY, partialTick);
		int radius = Math.max(8, Math.min(28, (top() - 36) / 3));
		Ui.planet(g, width / 2f, (top() - 24) / 2f, radius);
		Ui.wordmark(g, width / 2f, top() - 22, 14, Ui.mix(0xFFF2CE7E, 0xFF9D7BFF,
				(float) (0.5 + 0.5 * Math.sin(System.currentTimeMillis() / 900.0))));
		for (int i = 0; i < ITEMS.length; i++) {
			int x = width / 2 - 90;
			int y = top() + i * 23;
			float glow = Ui.toward("title" + i, mouseX >= x && mouseX < x + 180 && mouseY >= y && mouseY < y + 20 ? 1 : 0);
			Ui.round(g, x - glow * 4, y, 180 + glow * 8, 20, 9, Ui.mix(Ui.CARD, Ui.CARD_HOVER, glow));
			Ui.round(g, x - glow * 4 + 6, y + 5, 3, 10, 1.5f, Ui.mix(0xFF9D7BFF, 0xFFF2CE7E, glow));
			Ui.center(g, ITEMS[i], width / 2, y + 6, Ui.WHITE);
		}
		Ui.text(g, "1.21.11", 4, height - 11, Ui.MUTED, false);
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		if (event.button() == 0 && event.x() >= width / 2 - 90 && event.x() < width / 2 + 90) {
			for (int i = 0; i < ITEMS.length; i++) {
				int y = top() + i * 23;
				if (event.y() < y || event.y() >= y + 20) continue;
				switch (i) {
					case 0 -> minecraft.setScreen(new SelectWorldScreen(this));
					case 1 -> minecraft.setScreen(new JoinMultiplayerScreen(this));
					case 2 -> minecraft.setScreen(new OptionsScreen(this, minecraft.options));
					case 3 -> minecraft.setScreen(new MenuScreen(this));
					default -> minecraft.stop();
				}
				return true;
			}
		}
		return super.mouseClicked(event, doubleClick);
	}

	@Override
	public boolean shouldCloseOnEsc() {
		return false;
	}
}
