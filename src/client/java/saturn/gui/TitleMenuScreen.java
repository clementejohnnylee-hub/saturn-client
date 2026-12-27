package saturn.gui;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import saturn.Ui;

public final class TitleMenuScreen extends Screen {
	private static final String[] ITEMS = {"Singleplayer", "Multiplayer", "Quit"};
	private static final Icons.Icon[] ITEM_ICONS = {Icons.Icon.PERSON, Icons.Icon.PEOPLE, Icons.Icon.DOOR};
	private static final Icons.Icon[] SMALL = {Icons.Icon.GEAR, Icons.Icon.SHIRT, Icons.Icon.GRID};
	private static final String[] SMALL_NAMES = {"Options", "Wardrobe", "Saturn Mods"};

	public TitleMenuScreen() {
		super(Component.literal("Saturn Client"));
	}

	private int buttonWidth() {
		return Math.min(200, width - 40);
	}

	private int top() {
		return Math.max(106, (int) (height * 0.44));
	}

	private int smallX(int i) {
		return width / 2 - 40 + i * 29;
	}

	private int smallY() {
		return height - 34;
	}

	@Override
	public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
		Ui.sky(g, width, height);
		Ui.orbits(g, width, height, width * 0.5f, top() * 0.34f, Math.max(120, width * 0.34f));
	}

	@Override
	public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
		super.render(g, mouseX, mouseY, partialTick);
		// The planet, then the name in smooth strokes.
		float bob = (float) Math.sin(System.currentTimeMillis() / 1100.0) * 1.5f;
		float wordTop = top() - 38;
		Ui.planet(g, width / 2f, (wordTop - 4) / 2f + bob, Math.min(30, (wordTop - 8) / 3f));
		float glow = (float) (0.5 + 0.5 * Math.sin(System.currentTimeMillis() / 900.0));
		Ui.wordmark(g, width / 2f, wordTop, 16, Ui.mix(0xFFF2CE7E, 0xFFFFE9BC, glow));
		String client = "C L I E N T";
		Ui.text(g, client, width / 2 - Ui.width(client) / 2, top() - 17, 0xFFC9B4FF, false);
		int side = Ui.width(client) / 2 + 8;
		Ui.round(g, width / 2f - side - 26, top() - 13, 26, 1, 0.5f, 0x909D7BFF);
		Ui.round(g, width / 2f + side, top() - 13, 26, 1, 0.5f, 0x909D7BFF);

		int w = buttonWidth();
		for (int i = 0; i < ITEMS.length; i++) {
			int x = width / 2 - w / 2;
			int y = top() + i * 27;
			float lit = Ui.toward("title" + i, mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + 23 ? 1 : 0);
			boolean quit = i == 2;
			float grow = lit * 4;
			Ui.round(g, x - grow, y, w + grow * 2, 23, 11.5f, Ui.mix(quit ? 0xD8240C20 : 0xD8140E30, quit ? 0xF0501C34 : 0xF02C2058, lit));
			Ui.ring(g, x - grow, y, w + grow * 2, 23, 11.5f, Ui.mix(quit ? 0x70FF7C96 : 0x709D7BFF, quit ? 0xFFFF9AAE : 0xFFF2CE7E, lit));
			// A small moon slides in beside the chosen button.
			Ui.dot(g, x - grow + 12, y + 11.5f, 2.5f * lit, 0xFFF2CE7E);
			int text = Ui.width(ITEMS[i]);
			int start = width / 2 - (text + 16) / 2;
			Icons.draw(g, ITEM_ICONS[i], start + 5, y + 11, 10, Ui.mix(0xFFC9B4FF, 0xFFF2CE7E, lit));
			Ui.text(g, ITEMS[i], start + 16, y + 7, 0xFFF4F1FF, false);
		}

		for (int i = 0; i < SMALL.length; i++) {
			int x = smallX(i), y = smallY();
			boolean hover = mouseX >= x && mouseX < x + 23 && mouseY >= y && mouseY < y + 23;
			float lit = Ui.toward("small" + i, hover ? 1 : 0);
			Ui.round(g, x, y - lit * 2, 23, 23, 11.5f, Ui.mix(0xD8140E30, 0xF02C2058, lit));
			Ui.ring(g, x, y - lit * 2, 23, 23, 11.5f, Ui.mix(0x709D7BFF, 0xFFF2CE7E, lit));
			Icons.draw(g, SMALL[i], x + 12, y + 11 - Math.round(lit * 2), 12, Ui.mix(0xFFE4DCFF, 0xFFF2CE7E, lit));
			if (hover) Ui.center(g, SMALL_NAMES[i], width / 2, y - 13, 0xFFF2CE7E);
		}

		String version = FabricLoader.getInstance().getModContainer("saturn").map(m -> m.getMetadata().getVersion().getFriendlyString()).orElse("");
		Ui.text(g, "Saturn Client 1.21.11 (v" + version + ")", 6, height - 12, 0x80FFFFFF, false);
		if (saturn.Updates.newer() != null) Ui.text(g, "Update available: " + saturn.Updates.newer(), 6, height - 23, 0xFFF2CE7E, false);
		String note = "Not affiliated with Mojang or Microsoft.";
		// Kept off narrow screens, where it would run into the buttons.
		if (width / 2 + 50 < width - 6 - Ui.width(note)) Ui.text(g, note, width - 6 - Ui.width(note), height - 12, 0x80FFFFFF, false);
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		if (event.button() != 0) return super.mouseClicked(event, doubleClick);
		int w = buttonWidth();
		for (int i = 0; i < ITEMS.length; i++) {
			int y = top() + i * 27;
			if (event.x() < width / 2 - w / 2 || event.x() >= width / 2 + w / 2 || event.y() < y || event.y() >= y + 23) continue;
			switch (i) {
				case 0 -> minecraft.setScreen(new SelectWorldScreen(this));
				case 1 -> minecraft.setScreen(new JoinMultiplayerScreen(this));
				default -> minecraft.stop();
			}
			return true;
		}
		for (int i = 0; i < SMALL.length; i++) {
			if (event.x() < smallX(i) || event.x() >= smallX(i) + 23 || event.y() < smallY() || event.y() >= smallY() + 23) continue;
			switch (i) {
				case 0 -> minecraft.setScreen(new OptionsScreen(this, minecraft.options));
				case 1 -> minecraft.setScreen(new WardrobeScreen(this));
				default -> minecraft.setScreen(new MenuScreen(this));
			}
			return true;
		}
		return super.mouseClicked(event, doubleClick);
	}

	@Override
	public boolean shouldCloseOnEsc() {
		return false;
	}
}
