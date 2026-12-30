package saturn.gui;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.controls.KeyBindsScreen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;
import saturn.Config;
import saturn.Module;
import saturn.Modules;
import saturn.Performance;
import saturn.Profiles;
import saturn.SaturnClient;
import saturn.Ui;
import saturn.Updates;
import saturn.Waypoints;

import java.util.List;
import java.util.Locale;

/** Mods, settings and waypoints behind tabs, with profiles down the left side. */
public final class MenuScreen extends SaturnScreen {
	private static final String[] TABS = {"Mods", "Settings", "Waypoints"};
	private static final String[] FILTERS = {"All", "HUD", "PvP", "Visual", "On"};
	private static final String[] PAGES = {"General", "Performance", "Controls"};
	private static final int SIDE = 80, LEFT = SIDE + 4, LIST = W - LEFT - 4, TOP = 52, BOTTOM = H - 5;
	private static final int COLUMNS = 3, CARD_W = (LIST - 8 - (COLUMNS - 1) * 4) / COLUMNS, CARD_H = 76;
	private static final int HALF = (LIST - 8) / 2;
	private static String section = "Mods";
	private static String filter = "All";
	private static String page = "General";
	private String search = "";
	private Performance applied;
	private boolean confirmReset;
	/** How many switches the settings row being filled already holds. */
	private int column;

	public MenuScreen(Screen parent) {
		super("Saturn Client", parent);
		section = "Mods";
		filter = "All";
		page = "General";
	}

	@Override
	void draw(GuiGraphics g, int mouseX, int mouseY) {
		header(g, mouseX, mouseY);
		sidebar(g, mouseX, mouseY);

		if (section.equals("Mods")) {
			chips(g, FILTERS, filter, mouseX, mouseY, name -> {
				filter = name;
				search = "";
			});
			int x = W - 82;
			Ui.round(g, x, 32, 76, 15, 4, 0x26FFFFFF);
			Icons.draw(g, Icons.Icon.SEARCH, x + 9, 39, 7, GREY);
			Ui.text(g, Ui.trim(search.isEmpty() ? "search..." : search + "_", 58), x + 16, 35, search.isEmpty() ? GREY : WHITE, false);
		} else if (section.equals("Settings")) {
			chips(g, PAGES, page, mouseX, mouseY, name -> page = name);
		}

		int offset = Math.round(scroll);
		clip(g, LEFT, TOP, LIST, BOTTOM);
		int height;
		if (section.equals("Mods")) height = mods(g, TOP - offset, mouseX, mouseY);
		else if (section.equals("Waypoints")) height = waypoints(g, TOP - offset, mouseX, mouseY);
		else height = settings(g, TOP - offset, mouseX, mouseY);
		unclip(g);

		maxScroll = Math.max(0, height - (BOTTOM - TOP));
		if (maxScroll > 0) {
			float track = BOTTOM - TOP;
			float thumb = Math.max(18, track * track / (track + maxScroll));
			Ui.round(g, W - 6, TOP + (track - thumb) * Math.min(1, scroll / maxScroll), 3, thumb, 1, 0x70FFFFFF);
		}
	}

	private void header(GuiGraphics g, int mouseX, int mouseY) {
		Ui.round(g, 0, 27, W, 1, 0, 0x22FFFFFF);
		Icons.draw(g, Icons.Icon.PLANET, 17, 14, 18, WHITE);
		Ui.text(g, "SATURN", 30, 10, WHITE, false);
		Ui.text(g, "CLIENT", 31 + Ui.width("SATURN "), 10, GREY, false);
		int x = 130;
		for (String name : TABS) {
			int w = name.length() * 6 + 18;
			boolean on = name.equals(section);
			framed(g, x, 6, w, 16, on ? 0x2CFFFFFF : inside(mouseX, mouseY, x, 6, w, 16) ? 0x18FFFFFF : 0);
			Ui.caps(g, name.toUpperCase(Locale.ROOT), x + w / 2f, 11, 0.75f, on ? WHITE : GREY);
			zone(name, x, 6, w, 16, () -> {
				section = name;
				search = "";
				scroll = scrollTarget = 0;
			});
			x += w + 6;
		}
		square(g, "Wardrobe", Icons.Icon.SHIRT, W - 44, mouseX, mouseY, () -> minecraft.setScreen(new WardrobeScreen(this)));
		square(g, "Close", Icons.Icon.CLOSE, W - 23, mouseX, mouseY, this::onClose);
	}

	private void square(GuiGraphics g, String id, Icons.Icon icon, int x, int mouseX, int mouseY, Runnable action) {
		framed(g, x, 6, 17, 16, inside(mouseX, mouseY, x, 6, 17, 16) ? 0x40FFFFFF : 0x20FFFFFF);
		Icons.draw(g, icon, x + 8, 14, 9, WHITE);
		zone(id, x, 6, 17, 16, action);
	}

	/** A box with a hairline edge. */
	private void framed(GuiGraphics g, int x, int y, int w, int h, int fill) {
		Ui.round(g, x, y, w, h, 3, fill);
		Ui.ring(g, x, y, w, h, 3, 0x2AFFFFFF);
	}

	private void sidebar(GuiGraphics g, int mouseX, int mouseY) {
		Ui.round(g, SIDE - 1, 28, 1, H - 28, 0, 0x22FFFFFF);
		int y = 32;
		for (int slot = 0; slot <= Profiles.SLOTS; slot++) {
			if (!Profiles.exists(slot)) continue;
			int n = slot;
			boolean on = n == Config.profile;
			framed(g, 4, y, SIDE - 9, 15, on ? 0x34FFFFFF : inside(mouseX, mouseY, 4, y, SIDE - 9, 15) ? 0x22FFFFFF : 0x10FFFFFF);
			Ui.text(g, Profiles.name(n), 9, y + 3, on ? WHITE : GREY, false);
			zone("profile:" + n, 4, y, SIDE - 9, 15, () -> Profiles.switchTo(n));
			if (n != 0 && !on) {
				Icons.draw(g, Icons.Icon.CLOSE, SIDE - 13, y + 8, 6, GREY);
				zone("delete:" + n, SIDE - 20, y, 15, 15, () -> Profiles.delete(n));
			}
			y += 17;
		}

		framed(g, 4, H - 40, SIDE - 9, 15, inside(mouseX, mouseY, 4, H - 40, SIDE - 9, 15) ? 0x30FFFFFF : 0x10FFFFFF);
		Ui.caps(g, "NEW PROFILE", SIDE / 2f - 1, H - 35, 0.65f, GREY);
		zone("New profile", 4, H - 40, SIDE - 9, 15, Profiles::create);
		Ui.round(g, 4, H - 21, SIDE - 9, 16, 4, Ui.mix(Ui.accent(), 0xFF000000, inside(mouseX, mouseY, 4, H - 21, SIDE - 9, 16) ? 0.05f : 0.3f));
		Ui.ring(g, 4, H - 21, SIDE - 9, 16, 4, Ui.accent());
		Ui.caps(g, "EDIT HUD LAYOUT", SIDE / 2f - 1, H - 15.5f, 0.6f, WHITE);
		zone("Edit HUD", 4, H - 21, SIDE - 9, 16, () -> minecraft.setScreen(new HudEditorScreen(this)));
	}

	/** The row of filled buttons under the header. */
	private void chips(GuiGraphics g, String[] names, String chosen, int mouseX, int mouseY, java.util.function.Consumer<String> pick) {
		int x = LEFT;
		for (String name : names) {
			String label = name.toUpperCase(Locale.ROOT);
			int w = label.length() * 5 + 14;
			int color = name.equals(chosen) ? Ui.mix(Ui.accent(), 0xFF000000, 0.2f) : Ui.mix(0xFF2A2B33, Ui.accent(), 0.22f);
			Ui.round(g, x, 32, w, 15, 3, Ui.mix(color, WHITE, inside(mouseX, mouseY, x, 32, w, 15) ? 0.12f : 0));
			Ui.caps(g, label, x + w / 2f, 36.5f, 0.7f, WHITE);
			zone(name, x, 32, w, 15, () -> {
				pick.accept(name);
				scroll = scrollTarget = 0;
			});
			x += w + 3;
		}
	}

	private int mods(GuiGraphics g, int y, int mouseX, int mouseY) {
		int n = 0;
		for (Module m : Modules.ALL) {
			boolean inFilter = filter.equals("All") || filter.equals("On") && m.enabled || m.category.name().equalsIgnoreCase(filter);
			if (search.isEmpty() ? !inFilter : !m.name.toLowerCase(Locale.ROOT).contains(search.toLowerCase(Locale.ROOT))) continue;
			int x = LEFT + (n % COLUMNS) * (CARD_W + 4);
			int cy = y + (n / COLUMNS) * (CARD_H + 5);
			n++;
			if (cy > BOTTOM || cy + CARD_H < TOP) continue;
			boolean hover = inside(mouseX, mouseY, x, cy, CARD_W, CARD_H) && mouseY >= TOP && mouseY < BOTTOM;
			Ui.round(g, x, cy, CARD_W, CARD_H, 6, Ui.mix(0x14FFFFFF, 0x26FFFFFF, Ui.toward("card" + m.id, hover ? 1 : 0)));
			Ui.ring(g, x, cy, CARD_W, CARD_H, 6, 0x24FFFFFF);
			Icons.draw(g, icon(m), x + CARD_W / 2, cy + 18, 20, 0xFFE8E8EC);
			// Long names shrink to fit instead of being cut off.
			float size = Math.min(1, (CARD_W - 6f) / Math.max(1, Ui.width(m.name)));
			g.pose().pushMatrix();
			g.pose().translate(x + CARD_W / 2f, cy + 34);
			g.pose().scale(size, size);
			Ui.center(g, m.name, 0, 0, 0xFFC4C5CC);
			g.pose().popMatrix();

			boolean options = !m.settings.isEmpty();
			int oy = cy + 47;
			Ui.round(g, x + 1, oy, CARD_W - 2, 13, 0, 0x22FFFFFF);
			Ui.round(g, x + CARD_W - 18, oy, 1, 13, 0, 0x30FFFFFF);
			Ui.caps(g, "OPTIONS", x + (CARD_W - 17) / 2f, oy + 4, 0.65f, options ? WHITE : GREY);
			Icons.draw(g, Icons.Icon.GEAR, x + CARD_W - 9, oy + 7, 8, options ? WHITE : GREY);
			if (options) zone("set:" + m.id, x + 1, oy, CARD_W - 2, 13, () -> minecraft.setScreen(new SettingsScreen(this, m)));

			float on = Ui.toward("on" + m.id, m.enabled ? 1 : 0);
			Ui.round(g, x + 1, cy + 61, CARD_W - 2, 14, 4, Ui.mix(0xFFA82D4B, 0xFF2A9459, on));
			Ui.caps(g, m.enabled ? "ENABLED" : "DISABLED", x + CARD_W / 2f, cy + 65.5f, 0.7f, WHITE);
			zone("mod:" + m.id, x + 1, cy + 61, CARD_W - 2, 14, () -> {
				m.enabled = !m.enabled;
				SaturnClient.apply(m);
				Config.save();
			});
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

	// ---- settings rows ----

	private int heading(GuiGraphics g, String name, int y) {
		y = endRow(y);
		Ui.caps(g, name, LEFT + 2 + Ui.width(name) * 0.4f + name.length() * 0.3f, y + 4, 0.75f, GREY);
		return y + 15;
	}

	private int endRow(int y) {
		if (column == 0) return y;
		column = 0;
		return y + 17;
	}

	/** An ON/OFF switch; two of them share a row. */
	private int option(GuiGraphics g, String label, boolean on, int y, Runnable flip) {
		int x = LEFT + column * HALF;
		Ui.onOff(g, x + 2, y + 2, Ui.toward("opt" + label, on ? 1 : 0));
		float size = Math.min(1, (HALF - 40f) / Math.max(1, Ui.width(label)));
		g.pose().pushMatrix();
		g.pose().translate(x + 37, y + 4);
		g.pose().scale(size, size);
		Ui.text(g, label, 0, 0, WHITE, false);
		g.pose().popMatrix();
		zone(label, x, y, HALF - 2, 16, () -> {
			flip.run();
			Config.save();
			minecraft.options.save();
		});
		if (column == 1) return endRow(y);
		column = 1;
		return y;
	}

	/** A value with arrows either side. */
	private int choice(GuiGraphics g, String label, String value, int y, Runnable back, Runnable forward) {
		y = endRow(y);
		Ui.text(g, label, LEFT + 2, y + 4, WHITE, false);
		int right = LEFT + LIST - 8;
		arrow(g, label + " <", "<", right - 90, y, back);
		Ui.center(g, value, right - 45, y + 4, WHITE);
		arrow(g, label + " >", ">", right - 14, y, forward);
		return y + 17;
	}

	private void arrow(GuiGraphics g, String id, String sign, int x, int y, Runnable action) {
		Ui.center(g, sign, x + 7, y + 4, Ui.accent());
		zone(id, x, y, 14, 16, () -> {
			action.run();
			Config.save();
		});
	}

	private static int step(int[] values, int now, int direction) {
		int i = 0;
		while (i < values.length - 1 && values[i] < now) i++;
		return values[Math.floorMod(i + direction, values.length)];
	}

	private void wide(GuiGraphics g, String label, int y, int mouseX, int mouseY, Runnable action) {
		button(g, label, LEFT, y, LIST - 8, CARD, mouseX, mouseY, action);
	}

	private int settings(GuiGraphics g, int y, int mouseX, int mouseY) {
		int start = y;
		column = 0;
		var o = minecraft.options;
		if (page.equals("Performance")) {
			y = heading(g, "PRESETS  -  " + minecraft.getFps() + " FPS NOW", y);
			for (Performance p : Performance.values()) {
				boolean on = p == applied;
				framed(g, LEFT, y, LIST - 8, 24, on ? 0x34FFFFFF : inside(mouseX, mouseY, LEFT, y, LIST - 8, 24) ? 0x22FFFFFF : 0x10FFFFFF);
				Ui.text(g, p.label + (on ? "  - applied" : ""), LEFT + 8, y + 3, WHITE, false);
				Ui.text(g, p.about, LEFT + 8, y + 13, GREY, false);
				zone("boost:" + p.label, LEFT, y, LIST - 8, 24, () -> {
					p.apply();
					applied = p;
				});
				y += 27;
			}
			y = heading(g, "VIDEO OPTIONS", y);
			y = option(g, "VSync", o.enableVsync().get(), y, () -> o.enableVsync().set(!o.enableVsync().get()));
			y = option(g, "Entity shadows", o.entityShadows().get(), y, () -> o.entityShadows().set(!o.entityShadows().get()));
			y = option(g, "Smooth lighting", o.ambientOcclusion().get(), y, () -> o.ambientOcclusion().set(!o.ambientOcclusion().get()));
			int[] distances = {2, 4, 6, 8, 10, 12};
			int distance = o.renderDistance().get();
			y = choice(g, "Render distance", distance + " chunks", y, () -> o.renderDistance().set(step(distances, distance, -1)),
					() -> o.renderDistance().set(step(distances, distance, 1)));
			int[] limits = {30, 60, 90, 120, 260};
			int limit = o.framerateLimit().get();
			y = choice(g, "Max FPS", limit >= 260 ? "No limit" : String.valueOf(limit), y, () -> o.framerateLimit().set(step(limits, limit, -1)),
					() -> o.framerateLimit().set(step(limits, limit, 1)));
		} else if (page.equals("Controls")) {
			y = heading(g, "SATURN KEYS", y);
			for (KeyMapping key : o.keyMappings) {
				if (!key.getName().contains("saturn")) continue;
				Ui.text(g, Component.translatable(key.getName()).getString(), LEFT + 2, y + 4, WHITE, false);
				String bound = key.getTranslatedKeyMessage().getString();
				Ui.text(g, bound, LEFT + LIST - 10 - Ui.width(bound), y + 4, Ui.accent(), false);
				y += 16;
			}
			wide(g, "Keybinds", y + 3, mouseX, mouseY, () -> minecraft.setScreen(new KeyBindsScreen(this, o)));
			y = heading(g, "MOVEMENT", y + 22);
			y = option(g, "Auto jump", o.autoJump().get(), y, () -> o.autoJump().set(!o.autoJump().get()));
			y = option(g, "Raw mouse input", o.rawMouseInput().get(), y, () -> o.rawMouseInput().set(!o.rawMouseInput().get()));
			y = option(g, "Toggle sprint", Modules.SPRINT.enabled, y, () -> {
				Modules.SPRINT.enabled = !Modules.SPRINT.enabled;
				SaturnClient.apply(Modules.SPRINT);
			});
			y = option(g, "Toggle sneak", Modules.SNEAK.enabled, y, () -> {
				Modules.SNEAK.enabled = !Modules.SNEAK.enabled;
				SaturnClient.apply(Modules.SNEAK);
			});
		} else {
			y = heading(g, "GENERAL OPTIONS", y);
			y = option(g, "Saturn main menu", Config.customTitle, y, () -> Config.customTitle = !Config.customTitle);
			y = option(g, "Badge by your name", Config.badge, y, () -> {
				Config.badge = !Config.badge;
				// Tells the server, so other Saturn players see the change.
				o.broadcastOptions();
			});
			y = option(g, "View bobbing", o.bobView().get(), y, () -> o.bobView().set(!o.bobView().get()));
			y = option(g, "Subtitles", o.showSubtitles().get(), y, () -> o.showSubtitles().set(!o.showSubtitles().get()));
			y = heading(g, "HUD OPTIONS", y);
			y = option(g, "Light HUD panels", Config.lightHud, y, () -> Config.lightHud = !Config.lightHud);
			y = option(g, "Smooth font", Ui.smoothFont, y, () -> Ui.smoothFont = !Ui.smoothFont);
			int accents = Ui.ACCENT_NAMES.length;
			y = choice(g, "Theme colour", Ui.ACCENT_NAMES[Math.floorMod(Ui.accent, accents)], y,
					() -> Ui.accent = Math.floorMod(Ui.accent - 1, accents), () -> Ui.accent = Math.floorMod(Ui.accent + 1, accents));
			int scale = o.guiScale().get();
			y = choice(g, "GUI scale", scale == 0 ? "Auto" : String.valueOf(scale), y, () -> rescale(Math.floorMod(scale - 1, 5)),
					() -> rescale((scale + 1) % 5));
			y = heading(g, "HUD PRESETS", y);
			int third = (LIST - 16) / 3;
			button(g, "Default", LEFT, y, third, CARD, mouseX, mouseY, () -> Profiles.preset(null));
			button(g, "Minimal", LEFT + third + 4, y, third, CARD, mouseX, mouseY, () -> Profiles.preset(List.of("fps", "cps", "ping")));
			button(g, "PvP HUD", LEFT + (third + 4) * 2, y, third, CARD, mouseX, mouseY,
					() -> Profiles.preset(List.of("keystrokes", "fps", "cps", "ping", "armor", "potions", "target", "reach", "combo")));
			y += 20;
			// Two taps, so a stray one does not wipe the settings.
			wide(g, confirmReset ? "Tap again to reset all" : "Reset all", y, mouseX, mouseY, () -> {
				if (confirmReset) Profiles.resetAll();
				confirmReset = !confirmReset;
			});
			y += 20;
			wide(g, "F3", y, mouseX, mouseY, () -> {
				if (minecraft.level == null) return;
				minecraft.setScreen(null);
				minecraft.debugEntries.setOverlayVisible(!minecraft.debugEntries.isOverlayVisible());
			});
			y = heading(g, "ABOUT", y + 20);
			String update = Updates.newer();
			Ui.text(g, update == null ? "Changes in this version:" : "Version " + update + " is available!", LEFT + 2, y, update == null ? GREY : Ui.accent(), false);
			y += 12;
			for (String line : new String[] {"New menu with profiles and card options", "ON/OFF switches and more settings", "HUD editor with snapping and options"}) {
				Ui.text(g, "- " + line, LEFT + 2, y, WHITE, false);
				y += 11;
			}
			wide(g, "Downloads page", y + 2, mouseX, mouseY, () -> ConfirmLinkScreen.confirmLinkNow(this, Updates.PAGE));
			y += 22;
		}
		return endRow(y) - start + 4;
	}

	private void rescale(int scale) {
		minecraft.options.guiScale().set(scale);
		minecraft.options.save();
		minecraft.resizeDisplay();
	}

	private int waypoints(GuiGraphics g, int y, int mouseX, int mouseY) {
		int start = y;
		column = 0;
		int w = LIST - 8;
		if (minecraft.level != null) {
			wide(g, "Add here", y, mouseX, mouseY, Waypoints::addHere);
			y += 22;
		}
		List<String> points = Waypoints.describe();
		if (points.isEmpty()) {
			Ui.text(g, "No waypoints in this world", LEFT + 4, y + 4, GREY, false);
			y += 20;
		}
		for (int i = 0; i < points.size(); i++) {
			int index = i;
			framed(g, LEFT, y, w, 20, 0x10FFFFFF);
			Ui.text(g, Ui.trim(points.get(i), w - 150), LEFT + 6, y + 6, WHITE, false);
			button(g, "Share " + points.get(i).split(" ")[0], LEFT + w - 142, y + 2, 68, CARD, mouseX, mouseY, () -> Waypoints.share(index));
			button(g, "Delete " + points.get(i).split(" ")[0], LEFT + w - 72, y + 2, 70, CARD, mouseX, mouseY, () -> Waypoints.remove(index));
			y += 23;
		}
		if (minecraft.level == null && !Config.lastServer.isEmpty()) {
			y = heading(g, "QUICK JOIN", y);
			button(g, Ui.trim("Join " + Config.lastServer, w - 20), LEFT, y, w, CARD, mouseX, mouseY, () -> ConnectScreen.startConnecting(this, minecraft,
					ServerAddress.parseString(Config.lastServer), new ServerData("Last server", Config.lastServer, ServerData.Type.OTHER), false, null));
			y += 22;
		}
		return y - start;
	}

	@Override
	public boolean charTyped(CharacterEvent event) {
		if (search.length() < 20) {
			search += Character.toString(event.codepoint());
			section = "Mods";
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
