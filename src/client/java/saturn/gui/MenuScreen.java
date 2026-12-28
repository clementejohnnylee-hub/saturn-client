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
	private static final Icons.Icon[] TAB_ICONS = {Icons.Icon.GRID, Icons.Icon.BOLT, Icons.Icon.GEAR, Icons.Icon.FOLDER, Icons.Icon.SHIRT};
	private static final String[] FILTERS = {"All", "HUD", "PvP", "Visual"};
	private static final int RAIL = 32, LEFT = RAIL + 8, LIST = W - LEFT - 4, TOP = 54, BOTTOM = H - 16;
	private static final int COLUMNS = 3, CARD_W = (LIST - 8 - (COLUMNS - 1) * 5) / COLUMNS, CARD_H = 52;
	/** The menu itself stays black and white; the theme colour is for the HUD. */
	private static final int LIT = 0xFFF2F2F5, INK = 0xFF15161A, OFF_TRACK = 0xFF55565F;
	private static String section = "Mods";
	private static String filter = "All";
	private String search = "";
	private Performance applied;
	private String hint = "";
	private String railHint = "";
	private boolean confirmReset;

	public MenuScreen(Screen parent) {
		super("Saturn Client", parent);
		section = "Mods";
		filter = "All";
	}

	@Override
	void draw(GuiGraphics g, int mouseX, int mouseY) {
		railHint = "";
		rail(g, mouseX, mouseY);
		boolean mods = section.equals("Mods") || !search.isEmpty();

		String heading = mods ? "Mods" : section.equals("Boost") ? "FPS Boost" : section;
		g.pose().pushMatrix();
		g.pose().translate(LEFT, 7);
		g.pose().scale(1.5f, 1.5f);
		Ui.text(g, heading, 0, 0, WHITE, false);
		g.pose().popMatrix();
		long on = Modules.ALL.stream().filter(m -> m.enabled).count();
		String under = mods ? on + " of " + Modules.ALL.size() + " enabled" : switch (section) {
			case "Boost" -> "FPS now: " + minecraft.getFps();
			case "Style" -> "Theme, font and menus";
			default -> "Waypoints, profiles and presets";
		};
		Ui.text(g, under, LEFT, 22, GREY, false);

		int searchX = W - 132;
		Ui.round(g, searchX, 9, 124, 17, 8, 0x1AFFFFFF);
		Icons.draw(g, Icons.Icon.SEARCH, searchX + 10, 17, 8, search.isEmpty() ? GREY : WHITE);
		Ui.text(g, Ui.trim(search.isEmpty() ? "Type to search" : search + "_", 100), searchX + 19, 14, search.isEmpty() ? GREY : WHITE, false);
		chip(g, "F3", searchX - 32, 9, 26, false, mouseX, mouseY, () -> {
			if (minecraft.level == null) return;
			minecraft.setScreen(null);
			minecraft.debugEntries.setOverlayVisible(!minecraft.debugEntries.isOverlayVisible());
		});
		if (mods) {
			int x = LEFT;
			for (String name : FILTERS) {
				int w = Ui.width(name) + 18;
				chip(g, name, x, 34, w, name.equals(filter), mouseX, mouseY, () -> {
					filter = name;
					search = "";
					scroll = scrollTarget = 0;
				});
				x += w + 5;
			}
		}

		hint = railHint;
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
			Ui.round(g, W - 6, TOP + (track - thumb) * Math.min(1, scroll / maxScroll), 3, thumb, 1.5f, 0x90FFFFFF);
		}
		Ui.center(g, Ui.trim(hint.isEmpty() ? "Drag the list to scroll" : hint, LIST), LEFT + LIST / 2, H - 12, GREY);
	}

	/** The icon bar down the left side. */
	private void rail(GuiGraphics g, int mouseX, int mouseY) {
		Ui.round(g, 4, 4, RAIL - 4, H - 8, 9, 0x14FFFFFF);
		Icons.draw(g, Icons.Icon.PLANET, 18, 18, 18, WHITE);
		for (int i = 0; i < TABS.length; i++) {
			String name = TABS[i];
			railButton(g, name, TAB_ICONS[i], 36 + i * 26, name.equals(section), mouseX, mouseY, () -> {
				if (name.equals("Wardrobe")) {
					minecraft.setScreen(new WardrobeScreen(this));
					return;
				}
				section = name;
				search = "";
				scroll = scrollTarget = 0;
			});
		}
		railButton(g, "Edit HUD", Icons.Icon.MOVE, 36 + TABS.length * 26, false, mouseX, mouseY, () -> minecraft.setScreen(new HudEditorScreen(this)));
		railButton(g, "Close", Icons.Icon.CLOSE, H - 30, false, mouseX, mouseY, this::onClose);
	}

	private void railButton(GuiGraphics g, String id, Icons.Icon icon, int y, boolean chosen, int mouseX, int mouseY, Runnable action) {
		boolean hover = inside(mouseX, mouseY, 7, y, 22, 22);
		float lit = Ui.toward("rail" + id, chosen ? 1 : 0);
		Ui.round(g, 7, y, 22, 22, 7, Ui.mix(hover ? 0x30FFFFFF : 0x00FFFFFF, LIT, lit));
		Icons.draw(g, icon, 18, y + 11, 12, Ui.mix(0xFFD6D7DD, INK, lit));
		if (hover) railHint = id;
		zone(id, 7, y, 22, 22, action);
	}

	/** A pill shaped button, filled white when chosen. */
	private void chip(GuiGraphics g, String name, int x, int y, int w, boolean chosen, int mouseX, int mouseY, Runnable action) {
		float lit = Ui.toward("chip" + name, chosen ? 1 : 0);
		Ui.round(g, x, y, w, 16, 8, Ui.mix(inside(mouseX, mouseY, x, y, w, 16) ? 0x34FFFFFF : 0x1AFFFFFF, LIT, lit));
		Ui.center(g, name, x + w / 2, y + 4, Ui.mix(WHITE, INK, lit));
		zone(name, x, y, w, 16, action);
	}

	private int mods(GuiGraphics g, int y, int mouseX, int mouseY) {
		int n = 0;
		for (Module m : Modules.ALL) {
			boolean inFilter = filter.equals("All") || m.category.name().equalsIgnoreCase(filter);
			if (search.isEmpty() ? !inFilter : !m.name.toLowerCase(Locale.ROOT).contains(search.toLowerCase(Locale.ROOT))) continue;
			int x = LEFT + (n % COLUMNS) * (CARD_W + 5);
			int cy = y + (n / COLUMNS) * (CARD_H + 5);
			n++;
			if (cy > BOTTOM || cy + CARD_H < TOP) continue;
			boolean hover = inside(mouseX, mouseY, x, cy, CARD_W, CARD_H) && mouseY >= TOP && mouseY < BOTTOM;
			if (hover) hint = m.description;
			float on = Ui.toward("on" + m.id, m.enabled ? 1 : 0);
			// Cards that are on get a bright edge.
			Ui.round(g, x, cy, CARD_W, CARD_H, 9, Ui.mix(0x14FFFFFF, 0xB0FFFFFF, on));
			Ui.round(g, x + 1, cy + 1, CARD_W - 2, CARD_H - 2, 8,
					Ui.mix(Ui.mix(Ui.CARD, 0xFF2D2E35, on), 0xFF363740, Ui.toward("card" + m.id, hover ? 0.6f : 0)));
			Ui.round(g, x + 5, cy + 5, 18, 18, 6, Ui.mix(0x1CFFFFFF, 0x50FFFFFF, on));
			Icons.draw(g, icon(m), x + 14, cy + 14, 11, WHITE);
			Ui.text(g, Ui.trim(m.name, CARD_W - 31), x + 27, cy + 10, WHITE, false);
			Ui.text(g, Ui.trim(m.description, CARD_W - 12), x + 6, cy + 26, GREY, false);
			zone("mod:" + m.id, x, cy, CARD_W, CARD_H, () -> {
				m.enabled = !m.enabled;
				SaturnClient.apply(m);
				Config.save();
			});

			if (!m.settings.isEmpty()) {
				Icons.draw(g, Icons.Icon.SLIDERS, x + 12, cy + 42, 9, hover ? WHITE : GREY);
				zone("set:" + m.id, x + 3, cy + 35, 20, 15, () -> minecraft.setScreen(new SettingsScreen(this, m)));
			}
			int sx = x + CARD_W - 27;
			Ui.round(g, sx, cy + 36, 22, 12, 6, Ui.mix(OFF_TRACK, LIT, on));
			Ui.dot(g, sx + 6 + 10 * on, cy + 42, 4.5f, Ui.mix(WHITE, INK, on));
		}
		if (n == 0) Ui.center(g, "No mods match", LEFT + LIST / 2, TOP + 50, GREY);
		return (n + COLUMNS - 1) / COLUMNS * (CARD_H + 5);
	}

	/** The picture on a mod's card. */
	private static Icons.Icon icon(Module m) {
		return switch (m.id) {
			case "armor", "lowshield", "totems" -> Icons.Icon.SHIELD;
			case "day", "worldtime", "session" -> Icons.Icon.CALENDAR;
			case "keystrokes", "cps", "wtaps" -> Icons.Icon.KEYS;
			case "potions", "deathanim", "sparks", "trail", "hitcolor", "lowfire", "lowhealth" -> Icons.Icon.SPARK;
			case "motionblur", "sprint", "sneak", "sprintstatus", "speed", "swingspeed", "noswap" -> Icons.Icon.WIND;
			case "fps", "fpsgraph", "pinggraph", "memorygraph" -> Icons.Icon.CHART;
			case "tabping", "server", "held", "items", "tooltips", "inventory", "arrows" -> Icons.Icon.TAG;
			case "memory", "tps", "entities", "reach" -> Icons.Icon.PULSE;
			case "clock", "timer", "stopwatch", "customtime" -> Icons.Icon.CLOCK;
			case "angle", "itemview" -> Icons.Icon.CAMERA;
			case "nofog", "customweather", "clearwater", "biome", "worldinfo" -> Icons.Icon.CLOUD;
			case "zoom" -> Icons.Icon.ZOOM;
			case "coords", "direction", "waypoints", "death" -> Icons.Icon.AXES;
			case "fullbright", "light" -> Icons.Icon.SUN;
			case "ping", "scoreboard", "bossbar", "hotbar" -> Icons.Icon.BARS;
			case "crosshair", "target", "hitmarker" -> Icons.Icon.CROSSHAIR;
			case "health", "hunger", "air", "saturation", "calmeating" -> Icons.Icon.HEART;
			case "timestamps", "mentions", "repeats" -> Icons.Icon.CHAT;
			default -> m.category == Module.Category.PVP ? Icons.Icon.SWORD
					: m.category == Module.Category.VISUAL ? Icons.Icon.EYE : Icons.Icon.GRID;
		};
	}

	private int boost(GuiGraphics g, int y, int mouseX, int mouseY) {
		int start = y;
		for (Performance p : Performance.values()) {
			boolean on = p == applied;
			float lit = Ui.toward("boost" + p, on || inside(mouseX, mouseY, LEFT, y, LIST - 8, 34) ? 1 : 0);
			Ui.round(g, LEFT, y, LIST - 8, 34, 8, Ui.mix(Ui.CARD, Ui.CARD_HOVER, lit));
			Ui.round(g, LEFT + 6, y + 8, 3, 18, 1.5f, on ? LIT : Ui.OFF);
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
		button(g, "Theme: " + Ui.ACCENT_NAMES[Math.floorMod(Ui.accent, Ui.ACCENT_NAMES.length)], LEFT, y + 2, w, Ui.alpha(Ui.accent(), 0x90), mouseX, mouseY, () -> {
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
		Ui.text(g, "Profiles", LEFT + 2, y + 2, WHITE, false);
		y += 14;
		for (int slot = 1; slot <= 3; slot++) {
			int n = slot;
			Ui.text(g, "Profile " + n + (Profiles.exists(n) ? "" : "  (empty)"), LEFT + 6, y + 4, WHITE, false);
			button(g, "Save " + n, LEFT + w - 124, y, 60, CARD, mouseX, mouseY, () -> Profiles.save(n));
			button(g, "Load " + n, LEFT + w - 60, y, 60, CARD, mouseX, mouseY, () -> Profiles.load(n));
			y += 20;
		}

		Ui.text(g, "HUD presets", LEFT + 2, y + 4, WHITE, false);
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

		Ui.text(g, "Waypoints", LEFT + 2, y + 4, WHITE, false);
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
			Ui.text(g, "Quick join", LEFT + 2, y + 4, WHITE, false);
			y += 16;
			button(g, Ui.trim("Join " + Config.lastServer, w - 20), LEFT, y, w, CARD, mouseX, mouseY, () -> ConnectScreen.startConnecting(this, minecraft,
					ServerAddress.parseString(Config.lastServer), new ServerData("Last server", Config.lastServer, ServerData.Type.OTHER), false, null));
			y += 22;
		}

		Ui.text(g, "About", LEFT + 2, y + 4, WHITE, false);
		y += 16;
		String update = Updates.newer();
		Ui.text(g, update == null ? "Changes in this version:" : "Version " + update + " is available!", LEFT + 6, y, update == null ? GREY : Ui.accent(), false);
		y += 12;
		for (String line : new String[] {"Motion blur with three strengths", "Four death animation styles", "Turn them on in the Visual list"}) {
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
