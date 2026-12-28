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
		renderPanorama(g, partialTick);
		g.fillGradient(0, 0, width, height, 0x60000000, 0xA0000000);
	}

	@Override
	public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
		super.render(g, mouseX, mouseY, partialTick);
		float bob = (float) Math.sin(System.currentTimeMillis() / 1100.0) * 1.5f;
		int logo = Math.max(30, Math.min(64, top() - 42));
		Icons.draw(g, Icons.Icon.PLANET, width / 2, top() - 28 - logo / 2 + Math.round(bob), logo, 0xFFFFFFFF);
		String name = "S A T U R N   C L I E N T";
		Ui.text(g, name, width / 2 - Ui.width(name) / 2, top() - 20, 0xFFFFFFFF, true);

		int w = buttonWidth();
		for (int i = 0; i < ITEMS.length; i++) {
			int x = width / 2 - w / 2;
			int y = top() + i * 27;
			float lit = Ui.toward("title" + i, mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + 23 ? 1 : 0);
			Ui.round(g, x, y, w, 23, 8, Ui.mix(0x50FFFFFF, 0xF0FFFFFF, lit));
			Ui.round(g, x + 1, y + 1, w - 2, 21, 7, Ui.mix(0xC8101115, 0xF0303139, lit));
			int text = Ui.width(ITEMS[i]);
			int start = width / 2 - (text + 16) / 2;
			Icons.draw(g, ITEM_ICONS[i], start + 5, y + 11, 10, 0xFFFFFFFF);
			Ui.text(g, ITEMS[i], start + 16, y + 7, 0xFFFFFFFF, false);
		}

		Ui.round(g, smallX(0) - 6, smallY() - 4, 29 * SMALL.length + 6, 31, 10, 0xB0101115);
		for (int i = 0; i < SMALL.length; i++) {
			int x = smallX(i), y = smallY();
			boolean hover = mouseX >= x && mouseX < x + 23 && mouseY >= y && mouseY < y + 23;
			float lit = Ui.toward("small" + i, hover ? 1 : 0);
			Ui.round(g, x, y - lit * 2, 23, 23, 7, Ui.mix(0x1AFFFFFF, 0xFFF2F2F5, lit));
			Icons.draw(g, SMALL[i], x + 12, y + 11 - Math.round(lit * 2), 12, Ui.mix(0xFFFFFFFF, 0xFF15161A, lit));
			if (hover) Ui.center(g, SMALL_NAMES[i], width / 2, y - 15, 0xFFFFFFFF);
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
