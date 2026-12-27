package saturn.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.controls.KeyBindsScreen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import org.lwjgl.glfw.GLFW;
import saturn.Config;
import saturn.Module;
import saturn.Modules;
import saturn.Performance;
import saturn.Profiles;
import saturn.Updates;
import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import saturn.Waypoints;
import saturn.SaturnClient;
import saturn.Ui;

import java.util.List;
import java.util.Locale;

/** Tabs across the top, category chips and search below, then a grid of mod cards. */
public final class MenuScreen extends SaturnScreen {
	private static final String[] TABS = {"Mods", "Boost", "Style", "Manage", "Wardrobe"};
	private static final String[] FILTERS = {"All", "HUD", "PvP", "Visual"};
	private static final int LEFT = 8, LIST = W - 16, TOP = 52, BOTTOM = H - 18;
	private static final int COLUMNS = 4, CARD_W = (LIST - 8 - (COLUMNS - 1) * 4) / COLUMNS, CARD_H = 74;
	private static String section = "Mods";
	private static String filter = "All";
	private String search = "";
	private Performance applied;
	private String hint = "";
	private boolean confirmReset;

	public MenuScreen(Screen parent) {
		super("Saturn Client", parent);
		section = "Mods";
		filter = "All";
	}

	@Override
	void draw(GuiGraphics g, int mouseX, int mouseY) {
		Ui.round(g, 5, 4, W - 10, 22, 9, 0x70000000);
		Ui.planet(g, 18, 15, 6);
		Ui.wordmark(g, 52, 11, 7, Ui.accent());
		for (int i = 0; i < TABS.length; i++) {
			String name = TABS[i];
			int x = 80 + i * 50;
			float on = Ui.toward("tabs" + name, name.equals(section) ? 1 : inside(mouseX, mouseY, x, 7, 48, 16) ? 0.35f : 0);
			Ui.round(g, x, 7, 48, 16, 7, Ui.alpha(Ui.accent(), (int) (on * 210)));
			Ui.center(g, name, x + 24, 11, WHITE);
			zone(name, x, 7, 48, 16, () -> {
				if (name.equals("Wardrobe")) {
					minecraft.setScreen(new WardrobeScreen(this));
					return;
				}
				section = name;
				search = "";
				scroll = scrollTarget = 0;
			});
		}
		button(g, "Close", W - 48, 7, 40, CARD, mouseX, mouseY, this::onClose);

		boolean mods = section.equals("Mods") || !search.isEmpty();
		if (mods) {
			for (int i = 0; i < FILTERS.length; i++) {
				String name = FILTERS[i];
				int x = LEFT + i * 40;
				button(g, name, x, 31, 37, name.equals(filter) ? Ui.alpha(Ui.accent(), 0xD0) : CARD, mouseX, mouseY, () -> {
					filter = name;
					search = "";
					scroll = scrollTarget = 0;
				});
			}
		}
		int searchX = mods ? LEFT + 164 : LEFT;
		int searchW = LEFT + LIST - 100 - searchX;
		Ui.round(g, searchX, 31, searchW, 16, 7, 0x80000000);
		String title = switch (section) {
			case "Boost" -> "FPS Boost - FPS now: " + minecraft.getFps();
			case "Style" -> "Style";
			case "Manage" -> "Waypoints, profiles and presets";
			default -> "Type to search..";
		};
		Ui.text(g, Ui.trim(search.isEmpty() ? title : "Search: " + search + "_", searchW - 10), searchX + 7, 35, search.isEmpty() ? GREY : WHITE, false);
		button(g, "Edit HUD", W - 104, 31, 62, CARD, mouseX, mouseY, () -> minecraft.setScreen(new HudEditorScreen(this)));
		button(g, "F3", W - 38, 31, 30, CARD, mouseX, mouseY, () -> {
			if (minecraft.level == null) return;
			minecraft.setScreen(null);
			minecraft.debugEntries.setOverlayVisible(!minecraft.debugEntries.isOverlayVisible());
		});

		hint = "";
		int offset = Math.round(scroll);
		clip(g, LEFT, TOP, LIST, BOTTOM);
		int height;
		if (mods) height = mods(g, TOP - offset, mouseX, mouseY);
		else if (section.equals("Boost")) height = boost(g, TOP - offset, mouseX, mouseY);
		else if (section.equals("Manage")) height = manage(g, TOP - offset, mouseX, mouseY);
		else height = style(g, TOP - offset, mouseX, mouseY);
		unclip(g);

		maxScroll = Math.max(0, height - (BOTTOM - TOP));
		if (maxScroll > 0) {
			float track = BOTTOM - TOP;
			float thumb = Math.max(18, track * track / (track + maxScroll));
			Ui.round(g, W - 6, TOP + (track - thumb) * Math.min(1, scroll / maxScroll), 3, thumb, 1.5f, Ui.accent());
		}
		Ui.center(g, hint.isEmpty() ? "Drag the list to scroll" : hint, LEFT + LIST / 2, H - 13, GREY);
	}

	private int mods(GuiGraphics g, int y, int mouseX, int mouseY) {
		int n = 0;
		for (Module m : Modules.ALL) {
			boolean inFilter = filter.equals("All") || m.category.name().equalsIgnoreCase(filter);
			if (search.isEmpty() ? !inFilter : !m.name.toLowerCase(Locale.ROOT).contains(search.toLowerCase(Locale.ROOT))) continue;
			int x = LEFT + (n % COLUMNS) * (CARD_W + 4);
			int cy = y + (n / COLUMNS) * (CARD_H + 4);
			n++;
			if (cy > BOTTOM || cy + CARD_H < TOP) continue;
			boolean hover = inside(mouseX, mouseY, x, cy, CARD_W, CARD_H) && mouseY >= TOP && mouseY < BOTTOM;
			if (hover) hint = m.description;
			Ui.round(g, x, cy, CARD_W, CARD_H, 8, Ui.mix(Ui.CARD, Ui.CARD_HOVER, Ui.toward("card" + m.id, hover ? 1 : 0)));
			Ui.dot(g, x + CARD_W / 2f, cy + 15, 10, Ui.alpha(Ui.accent(), m.enabled ? 210 : 70));
			Ui.center(g, initials(m.name), x + CARD_W / 2, cy + 11, WHITE);
			Ui.center(g, Ui.trim(m.name, CARD_W - 6), x + CARD_W / 2, cy + 29, WHITE);

			boolean options = !m.settings.isEmpty();
			Ui.round(g, x + 4, cy + 42, CARD_W - 8, 12, 5, Ui.alpha(0xFFFFFF, options ? 30 : 10));
			Ui.center(g, "Options", x + CARD_W / 2, cy + 44, options ? WHITE : GREY);
			if (options) zone("set:" + m.id, x + 4, cy + 42, CARD_W - 8, 12, () -> minecraft.setScreen(new SettingsScreen(this, m)));

			float on = Ui.toward("on" + m.id, m.enabled ? 1 : 0);
			Ui.round(g, x + 4, cy + 57, CARD_W - 8, 13, 5, Ui.mix(OFF, ON, on));
			Ui.center(g, m.enabled ? "Enabled" : "Disabled", x + CARD_W / 2, cy + 60, WHITE);
			zone("mod:" + m.id, x + 4, cy + 56, CARD_W - 8, 16, () -> {
				m.enabled = !m.enabled;
				SaturnClient.apply(m);
				Config.save();
			});
		}
		if (n == 0) Ui.center(g, "No mods match", LEFT + LIST / 2, TOP + 50, GREY);
		return (n + COLUMNS - 1) / COLUMNS * (CARD_H + 4);
	}

	private static String initials(String name) {
		String[] words = name.split("[ -]");
		if (words.length > 1) return "" + words[0].charAt(0) + words[1].charAt(0);
		return name.substring(0, Math.min(2, name.length()));
	}

	private int boost(GuiGraphics g, int y, int mouseX, int mouseY) {
		int start = y;
		for (Performance p : Performance.values()) {
			boolean on = p == applied;
			float lit = Ui.toward("boost" + p, on || inside(mouseX, mouseY, LEFT, y, LIST - 8, 34) ? 1 : 0);
			Ui.round(g, LEFT, y, LIST - 8, 34, 8, Ui.mix(Ui.CARD, Ui.CARD_HOVER, lit));
			Ui.round(g, LEFT + 6, y + 8, 3, 18, 1.5f, on ? Ui.accent() : Ui.OFF);
			Ui.text(g, p.label + (on ? "  - applied" : ""), LEFT + 15, y + 7, WHITE, false);
			Ui.text(g, p.about, LEFT + 15, y + 20, GREY, false);
			zone("boost:" + p.label, LEFT, y, LIST - 8, 34, () -> {
				p.apply();
				applied = p;
			});
			y += 38;
		}
		return y - start;
	}

	private int style(GuiGraphics g, int y, int mouseX, int mouseY) {
		int w = LIST - 8;
		button(g, "Theme: " + Ui.ACCENT_NAMES[Math.floorMod(Ui.accent, Ui.ACCENT_NAMES.length)], LEFT, y + 2, w, Ui.alpha(Ui.accent(), 0xC0), mouseX, mouseY, () -> {
			Ui.accent = (Ui.accent + 1) % Ui.ACCENT_NAMES.length;
			Config.save();
		});
		button(g, "Smooth font: " + (Ui.smoothFont ? "ON" : "OFF"), LEFT, y + 24, w, CARD, mouseX, mouseY, () -> {
			Ui.smoothFont = !Ui.smoothFont;
			Config.save();
		});
		button(g, "Saturn main menu: " + (Config.customTitle ? "ON" : "OFF"), LEFT, y + 46, w, CARD, mouseX, mouseY, () -> {
			Config.customTitle = !Config.customTitle;
			Config.save();
		});
		button(g, "Saturn badge by your name: " + (Config.badge ? "ON" : "OFF"), LEFT, y + 68, w, CARD, mouseX, mouseY, () -> {
			Config.badge = !Config.badge;
			// Tells the server, so other Saturn players see the change.
			minecraft.options.broadcastOptions();
			Config.save();
		});
		button(g, "Light HUD panels: " + (Config.lightHud ? "ON" : "OFF"), LEFT, y + 90, w, CARD, mouseX, mouseY, () -> {
			Config.lightHud = !Config.lightHud;
			Config.save();
		});
		int scale = minecraft.options.guiScale().get();
		button(g, "Game GUI and font size: " + (scale == 0 ? "Auto" : scale), LEFT, y + 112, w, CARD, mouseX, mouseY, () -> {
			minecraft.options.guiScale().set((scale + 1) % 5);
			minecraft.options.save();
			minecraft.resizeDisplay();
		});
		return 132;
	}

	private int manage(GuiGraphics g, int y, int mouseX, int mouseY) {
		int start = y;
		int w = LIST - 8;
		Ui.text(g, "Profiles", LEFT + 2, y + 2, Ui.accent(), false);
		y += 14;
		for (int slot = 1; slot <= 3; slot++) {
			int n = slot;
			Ui.text(g, "Profile " + n + (Profiles.exists(n) ? "" : "  (empty)"), LEFT + 6, y + 4, WHITE, false);
			button(g, "Save " + n, LEFT + w - 124, y, 60, CARD, mouseX, mouseY, () -> Profiles.save(n));
			button(g, "Load " + n, LEFT + w - 60, y, 60, CARD, mouseX, mouseY, () -> Profiles.load(n));
			y += 20;
		}

		Ui.text(g, "HUD presets", LEFT + 2, y + 4, Ui.accent(), false);
		y += 16;
		int third = (w - 8) / 3;
		button(g, "Default", LEFT, y, third, CARD, mouseX, mouseY, () -> Profiles.preset(null));
		button(g, "Minimal", LEFT + third + 4, y, third, CARD, mouseX, mouseY, () -> Profiles.preset(List.of("fps", "cps", "ping")));
		button(g, "PvP HUD", LEFT + (third + 4) * 2, y, third, CARD, mouseX, mouseY,
				() -> Profiles.preset(List.of("keystrokes", "fps", "cps", "ping", "armor", "potions", "target", "reach", "combo")));
		y += 20;
		button(g, "Keybinds", LEFT, y, third, CARD, mouseX, mouseY, () -> minecraft.setScreen(new KeyBindsScreen(this, minecraft.options)));
		// Two taps, so a stray one does not wipe the settings.
		button(g, confirmReset ? "Tap again" : "Reset all", LEFT + third + 4, y, third, confirmReset ? OFF : CARD, mouseX, mouseY, () -> {
			if (confirmReset) Profiles.resetAll();
			confirmReset = !confirmReset;
		});
		y += 24;

		Ui.text(g, "Waypoints", LEFT + 2, y + 4, Ui.accent(), false);
		if (minecraft.level != null) button(g, "Add here", LEFT + w - 60, y, 60, CARD, mouseX, mouseY, Waypoints::addHere);
		y += 20;
		List<String> points = Waypoints.describe();
		if (points.isEmpty()) {
			Ui.text(g, "No waypoints in this world", LEFT + 6, y + 4, GREY, false);
			y += 20;
		}
		for (int i = 0; i < points.size(); i++) {
			int index = i;
			Ui.text(g, points.get(i), LEFT + 6, y + 4, WHITE, false);
			button(g, "Share " + points.get(i).split(" ")[0], LEFT + w - 144, y, 70, CARD, mouseX, mouseY, () -> Waypoints.share(index));
			button(g, "Delete " + points.get(i).split(" ")[0], LEFT + w - 70, y, 70, CARD, mouseX, mouseY, () -> Waypoints.remove(index));
			y += 20;
		}

		if (minecraft.level == null && !Config.lastServer.isEmpty()) {
			Ui.text(g, "Quick join", LEFT + 2, y + 4, Ui.accent(), false);
			y += 16;
			button(g, Ui.trim("Join " + Config.lastServer, w - 20), LEFT, y, w, CARD, mouseX, mouseY, () -> ConnectScreen.startConnecting(this, minecraft,
					ServerAddress.parseString(Config.lastServer), new ServerData("Last server", Config.lastServer, ServerData.Type.OTHER), false, null));
			y += 22;
		}

		Ui.text(g, "About", LEFT + 2, y + 4, Ui.accent(), false);
		y += 16;
		String update = Updates.newer();
		Ui.text(g, update == null ? "Changes in this version:" : "Version " + update + " is available!", LEFT + 6, y, update == null ? GREY : Ui.accent(), false);
		y += 12;
		for (String line : new String[] {"Emotes, bandanas, kill and win counters", "Light HUD, themed hotbar, tab list ping", "Quick join and update notices"}) {
			Ui.text(g, "- " + line, LEFT + 6, y, WHITE, false);
			y += 11;
		}
		button(g, "Downloads page", LEFT, y + 2, w, CARD, mouseX, mouseY, () -> ConfirmLinkScreen.confirmLinkNow(this, Updates.PAGE));
		y += 22;
		return y - start;
	}

	@Override
	public boolean charTyped(CharacterEvent event) {
		if (search.length() < 20) {
			search += Character.toString(event.codepoint());
			scroll = scrollTarget = 0;
		}
		return true;
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (event.key() == GLFW.GLFW_KEY_BACKSPACE && !search.isEmpty()) {
			search = search.substring(0, search.length() - 1);
			return true;
		}
		return super.keyPressed(event);
	}
}
