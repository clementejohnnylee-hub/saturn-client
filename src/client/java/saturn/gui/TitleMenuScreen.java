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
		return (int) (height * 0.36);
	}

	private int smallX(int i) {
		return width / 2 - 38 + i * 27;
	}

	private int smallY() {
		return height - 36;
	}

	@Override
	public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
		g.fillGradient(0, 0, width, height, 0xFF5B27A0, 0xFF2C1260);
		// Soft clouds of light.
		long now = System.currentTimeMillis();
		for (int i = 0; i < 4; i++) {
			float cx = width * (0.12f + 0.27f * i) + (float) Math.sin(now / 4000.0 + i * 2) * 14;
			float cy = height * (i % 2 == 0 ? 0.7f : 0.25f) + (float) Math.cos(now / 5000.0 + i) * 10;
			for (int ring = 6; ring >= 1; ring--) Ui.dot(g, cx, cy, ring * height * 0.055f, i % 2 == 0 ? 0x09C58BFF : 0x0A1A0840);
		}
		for (int x = width / 2 % 16; x < width; x += 16) g.fill(x, 0, x + 1, height, 0x0CFFFFFF);
		for (int y = 8; y < height; y += 16) g.fill(0, y, width, y + 1, 0x0CFFFFFF);
		// Drifting square stars.
		for (int i = 0; i < 26; i++) {
			int x = Math.floorMod(i * 97 + (int) (now / (90 + i * 7)), width + 8) - 4;
			int y = Math.floorMod(i * 61 + i * i * 13, height);
			int size = 1 + i % 3 / 2;
			g.fill(x, y, x + size, y + size, Ui.alpha(i % 2 == 0 ? 0xF0C8FF : 0xD77BFF, 90 + i * 5));
		}
		corner(g, 6, 6, 1, 1);
		corner(g, width - 7, 6, -1, 1);
		corner(g, 6, height - 7, 1, -1);
		corner(g, width - 7, height - 7, -1, -1);
	}

	private static void corner(GuiGraphics g, int x, int y, int dx, int dy) {
		g.fill(Math.min(x, x + dx * 16), y, Math.max(x, x + dx * 16) + 1, y + 1, 0x90D9A8FF);
		g.fill(x, Math.min(y, y + dy * 16), x + 1, Math.max(y, y + dy * 16) + 1, 0x90D9A8FF);
	}

	@Override
	public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
		super.render(g, mouseX, mouseY, partialTick);
		welcome(g);

		int w = buttonWidth();
		for (int i = 0; i < ITEMS.length; i++) {
			int x = width / 2 - w / 2;
			int y = top() + i * 27;
			float lit = Ui.toward("title" + i, mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + 23 ? 1 : 0);
			boolean quit = i == 2;
			float grow = lit * 3;
			Ui.round(g, x - grow, y, w + grow * 2, 23, 5, Ui.mix(quit ? 0xEE2A0C14 : 0xEE0A0E1D, quit ? 0xFF4A1220 : 0xFF171D36, lit));
			Ui.ring(g, x - grow, y, w + grow * 2, 23, 5, Ui.mix(0x18FFFFFF, quit ? 0xFFFF6B81 : 0xFFD77BFF, lit));
			int text = Ui.width(ITEMS[i]);
			int start = width / 2 - (text + 16) / 2;
			Icons.draw(g, ITEM_ICONS[i], start + 5, y + 11, 10, 0xFFB9BCD0);
			Ui.text(g, ITEMS[i], start + 16, y + 7, 0xFFE6E6F0, false);
		}

		for (int i = 0; i < SMALL.length; i++) {
			int x = smallX(i), y = smallY();
			boolean hover = mouseX >= x && mouseX < x + 23 && mouseY >= y && mouseY < y + 23;
			float lit = Ui.toward("small" + i, hover ? 1 : 0);
			Ui.round(g, x, y - lit * 2, 23, 23, 5, Ui.mix(0xEE0A0E1D, 0xFF171D36, lit));
			Ui.ring(g, x, y - lit * 2, 23, 23, 5, Ui.mix(0x18FFFFFF, 0xFFD77BFF, lit));
			Icons.draw(g, SMALL[i], x + 12, y + 11 - Math.round(lit * 2), 12, 0xFFD5D7E6);
			if (hover) Ui.center(g, SMALL_NAMES[i], width / 2, y - 13, 0xFFF0D8FF);
		}

		String version = FabricLoader.getInstance().getModContainer("saturn").map(m -> m.getMetadata().getVersion().getFriendlyString()).orElse("");
		Ui.text(g, "Saturn Client 1.21.11 (v" + version + ")", 9, height - 17, 0x90FFFFFF, false);
		String note = "Not affiliated with Mojang or Microsoft.";
		// Kept off narrow screens, where it would run into the buttons.
		if (width / 2 + 50 < width - 9 - Ui.width(note)) Ui.text(g, note, width - 9 - Ui.width(note), height - 17, 0x90FFFFFF, false);
	}

	/** The glowing greeting with its underline. */
	private void welcome(GuiGraphics g) {
		String title = "Welcome to Saturn Client!";
		int y = (int) (height * 0.15);
		float scale = Math.min(1.7f, (width - 30f) / Ui.width(title));
		float pulse = (float) (0.5 + 0.5 * Math.sin(System.currentTimeMillis() / 700.0));
		g.pose().pushMatrix();
		g.pose().translate(width / 2f, (float) y);
		g.pose().scale(scale, scale);
		int x = -Ui.width(title) / 2;
		for (int ox = -2; ox <= 2; ox++) {
			for (int oy = -2; oy <= 2; oy++) {
				if (ox != 0 || oy != 0) Ui.text(g, title, x + ox, oy, Ui.alpha(0xE070FF, 34 + (int) (pulse * 22)), false);
			}
		}
		Ui.text(g, title, x, 0, 0xFFFDEBFF, false);
		g.pose().popMatrix();

		float half = Ui.width(title) * scale / 2;
		float line = y + 11 * scale + 2;
		Ui.round(g, width / 2f - half, line - 1.5f, half * 2, 4, 2, 0x30E070FF);
		Ui.round(g, width / 2f - half, line, half * 2, 1, 0.5f, 0xFFE58BFF);
		Ui.round(g, width / 2f - half - 18, line, 12, 1, 0.5f, 0x80E58BFF);
		Ui.round(g, width / 2f + half + 6, line, 12, 1, 0.5f, 0x80E58BFF);
		for (int side = -1; side <= 1; side++) {
			float size = side == 0 ? 4 : 3;
			Ui.round(g, width / 2f + side * half - size / 2, line + 0.5f - size / 2, size, size, 0.5f, side == 0 ? 0xFFFFFFFF : 0xFFE58BFF);
		}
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
