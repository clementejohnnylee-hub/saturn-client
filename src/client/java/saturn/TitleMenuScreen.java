package saturn;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

final class TitleMenuScreen extends Screen {
	private static final String[] ITEMS = {"Singleplayer", "Multiplayer", "Options", "Saturn Mods", "Quit"};

	TitleMenuScreen() {
		super(Component.literal("Saturn Client"));
	}

	private int top() {
		return height - ITEMS.length * 22 - 12;
	}

	@Override
	public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
		Theme.background(g, width, height);
	}

	@Override
	public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
		super.render(g, mouseX, mouseY, partialTick);
		int radius = Math.max(8, Math.min(30, (top() - 30) / 3));
		Theme.saturn(g, width / 2, top() / 2 - 8, radius);
		g.pose().pushMatrix();
		g.pose().translate(width / 2F, top() - 20);
		g.pose().scale(1.6F, 1.6F);
		g.drawCenteredString(font, "SATURN CLIENT", 0, 0, Smooth.mix(Theme.GOLD, Theme.PURPLE,
				(float) (0.5 + 0.5 * Math.sin(System.currentTimeMillis() / 900.0))));
		g.pose().popMatrix();
		for (int i = 0; i < ITEMS.length; i++) {
			int x = width / 2 - 90;
			int y = top() + i * 22;
			boolean hover = mouseX >= x && mouseX < x + 180 && mouseY >= y && mouseY < y + 19;
			float glow = Smooth.toward("title:" + i, hover ? 1 : 0);
			int grow = Math.round(glow * 4);
			Smooth.round(g, x - grow, y, 180 + grow * 2, 19, 7, Smooth.mix(Theme.CARD, Theme.CARD_HOVER, glow));
			Smooth.round(g, x - grow + 5, y + 5, 3, 9, 1, Smooth.mix(Theme.PURPLE, Theme.GOLD, glow));
			g.drawCenteredString(font, ITEMS[i], width / 2, y + 6, Theme.WHITE);
		}
		g.drawString(font, "1.21.11", 4, height - 11, Theme.MUTED, false);
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		if (event.button() == 0 && event.x() >= width / 2 - 90 && event.x() < width / 2 + 90) {
			for (int i = 0; i < ITEMS.length; i++) {
				int y = top() + i * 22;
				if (event.y() >= y && event.y() < y + 19) {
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
		}
		return super.mouseClicked(event, doubleClick);
	}

	@Override
	public boolean shouldCloseOnEsc() {
		return false;
	}
}
