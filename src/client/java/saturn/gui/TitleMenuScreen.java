package saturn.gui;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.LanguageSelectScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.options.SkinCustomizationScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import saturn.Ui;

/** A quiet main menu: the logo and two buttons over a blurred world, with small shortcuts round the edges. */
public final class TitleMenuScreen extends Screen {
	private static final String[] ITEMS = {"SINGLEPLAYER", "MULTIPLAYER"};
	private static final Icons.Icon[] DOCK = {Icons.Icon.SHIRT, Icons.Icon.GEAR, Icons.Icon.GLOBE, Icons.Icon.PLANET};
	private static final String[] DOCK_NAMES = {"Wardrobe", "Options", "Language", "Saturn Mods"};
	private static final int SQUARE = 18;

	public TitleMenuScreen() {
		super(Component.literal("Saturn Client"));
	}

	private int buttonWidth() {
		return Math.min(200, width - 40);
	}

	private int top() {
		return height / 2;
	}

	private int dockX(int i) {
		return width / 2 - (DOCK.length * (SQUARE + 6) - 6) / 2 + i * (SQUARE + 6);
	}

	private int dockY() {
		return height - 27;
	}

	@Override
	public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
		renderPanorama(g, partialTick);
		renderBlurredBackground(g);
		g.fill(0, 0, width, height, 0x38000000);
	}

	@Override
	public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
		super.render(g, mouseX, mouseY, partialTick);
		int logo = Math.max(28, Math.min(64, top() - 34));
		Icons.draw(g, Icons.Icon.PLANET, width / 2, top() - 24 - logo / 2, logo, 0xFFFFFFFF);
		Ui.caps(g, "SATURN CLIENT", width / 2f, top() - 23, 1.15f, 0xFFFFFFFF);

		int w = buttonWidth();
		for (int i = 0; i < ITEMS.length; i++) {
			int x = width / 2 - w / 2, y = top() + i * 22;
			box(g, "title" + i, x, y, w, 17, mouseX, mouseY);
			Ui.caps(g, ITEMS[i], width / 2f, y + 5, 0.85f, 0xFFE6E7EA);
		}

		for (int i = 0; i < DOCK.length; i++) {
			int x = dockX(i), y = dockY();
			if (box(g, "dock" + i, x, y, SQUARE, SQUARE, mouseX, mouseY)) Ui.center(g, DOCK_NAMES[i], width / 2, y - 12, 0xFFFFFFFF);
			Icons.draw(g, DOCK[i], x + SQUARE / 2, y + SQUARE / 2, 10, 0xFFE6E7EA);
		}

		// Your skin in one corner, quit in the other.
		box(g, "skin", 8, 8, SQUARE, SQUARE, mouseX, mouseY);
		Icons.draw(g, Icons.Icon.PERSON, 8 + SQUARE / 2, 8 + SQUARE / 2, 10, 0xFFE6E7EA);
		box(g, "quit", width - 8 - SQUARE, 8, SQUARE, SQUARE, mouseX, mouseY);
		Icons.draw(g, Icons.Icon.CLOSE, width - 8 - SQUARE / 2, 8 + SQUARE / 2, 10, 0xFFE6E7EA);

		String version = FabricLoader.getInstance().getModContainer("saturn").map(m -> m.getMetadata().getVersion().getFriendlyString()).orElse("");
		Ui.text(g, "Saturn Client 1.21.11 (v" + version + ")", 6, height - 12, 0x90FFFFFF, false);
		if (saturn.Updates.newer() != null) Ui.text(g, "Update available: " + saturn.Updates.newer(), 6, height - 23, 0xFFFFFFFF, false);
		String note = "Not affiliated with Mojang or Microsoft.";
		// Kept off narrow screens, where it would run into the buttons.
		if (dockX(DOCK.length) < width - 6 - Ui.width(note)) Ui.text(g, note, width - 6 - Ui.width(note), height - 12, 0x90FFFFFF, false);
	}

	/** A see-through button that brightens under the pointer. Returns whether it is under it. */
	private boolean box(GuiGraphics g, String key, int x, int y, int w, int h, int mouseX, int mouseY) {
		boolean hover = over(mouseX, mouseY, x, y, w, h);
		float lit = Ui.toward(key, hover ? 1 : 0);
		Ui.round(g, x, y, w, h, 3, Ui.mix(0x30FFFFFF, 0x66FFFFFF, lit));
		Ui.ring(g, x, y, w, h, 3, Ui.mix(0x40FFFFFF, 0xD0FFFFFF, lit));
		return hover;
	}

	private static boolean over(double mx, double my, int x, int y, int w, int h) {
		return mx >= x && my >= y && mx < x + w && my < y + h;
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		if (event.button() != 0) return super.mouseClicked(event, doubleClick);
		double mx = event.x(), my = event.y();
		int w = buttonWidth();
		for (int i = 0; i < ITEMS.length; i++) {
			if (!over(mx, my, width / 2 - w / 2, top() + i * 22, w, 17)) continue;
			minecraft.setScreen(i == 0 ? new SelectWorldScreen(this) : new JoinMultiplayerScreen(this));
			return true;
		}
		for (int i = 0; i < DOCK.length; i++) {
			if (!over(mx, my, dockX(i), dockY(), SQUARE, SQUARE)) continue;
			switch (i) {
				case 0 -> minecraft.setScreen(new WardrobeScreen(this));
				case 1 -> minecraft.setScreen(new OptionsScreen(this, minecraft.options));
				case 2 -> minecraft.setScreen(new LanguageSelectScreen(this, minecraft.options, minecraft.getLanguageManager()));
				default -> minecraft.setScreen(new MenuScreen(this));
			}
			return true;
		}
		if (over(mx, my, 8, 8, SQUARE, SQUARE)) {
			minecraft.setScreen(new SkinCustomizationScreen(this, minecraft.options));
			return true;
		}
		if (over(mx, my, width - 8 - SQUARE, 8, SQUARE, SQUARE)) {
			minecraft.stop();
			return true;
		}
		return super.mouseClicked(event, doubleClick);
	}

	@Override
	public boolean shouldCloseOnEsc() {
		return false;
	}
}
