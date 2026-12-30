package saturn;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.LightLayer;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import static saturn.Module.Category.HUD;
import static saturn.Module.Category.PVP;
import static saturn.Module.Category.VISUAL;

public final class Modules {
	public static final List<Module> ALL = new ArrayList<>();
	private static final long STARTED = System.currentTimeMillis();

	public static final Module KEYSTROKES = hud("keystrokes", "Keystrokes", "Shows movement keys and mouse buttons", true, 0, 0.52, Modules::keystrokes)
			.with(Setting.toggle("mouse", "Mouse buttons", true), Setting.toggle("space", "Space bar", true), Setting.color("pressed", "Pressed colour", 0));
	public static final Module FPS = text("fps", "FPS", "Frames per second", true, 0, 0, m -> List.of(Minecraft.getInstance().getFps() + " FPS"));
	public static final Module CPS = text("cps", "CPS", "Clicks per second", true, 0, 0.075, m -> List.of(Stats.cps(0) + " | " + Stats.cps(1) + " CPS"));
	public static final Module PING = text("ping", "Ping", "Delay to the server", true, 0, 0.15, Modules::ping);
	public static final Module COORDS = text("coords", "Coordinates", "Position, facing and biome", true, 0, 0.225, Modules::coords)
			.with(Setting.toggle("facing", "Show facing", true), Setting.toggle("biome", "Show biome", false), Setting.toggle("chunk", "Show chunk", false));
	public static final Module ARMOR = hud("armor", "Armor Status", "Armor and held item durability", true, 1, 0.58, Modules::armor)
			.with(Setting.choice("layout", "Layout", 0, "Vertical", "Horizontal"), Setting.choice("durability", "Durability", 0, "Number", "Percent", "Off"), Setting.toggle("held", "Held item", true));
	public static final Module POTIONS = hud("potions", "Potion Effects", "Active effects with icons and time", true, 1, 0.08, Modules::potions);
	public static final Module DIRECTION = hud("direction", "Direction HUD", "Compass bar", true, 0.5, 0, Modules::compass);
	public static final Module CLOCK = text("clock", "Clock", "Real world time", false, 1, 0, m -> List.of(LocalTime.now().format(DateTimeFormatter.ofPattern(m.get("12h").on() ? "h:mm a" : "HH:mm", Locale.ROOT))))
			.with(Setting.toggle("12h", "12 hour clock", true));
	public static final Module SPEED = text("speed", "Speed", "Blocks per second", false, 0, 0.88, m -> List.of(String.format(Locale.ROOT, "%.2f m/s", Stats.speed())));
	public static final Module MEMORY = text("memory", "Memory", "Java memory in use", false, 0, 0.96, m -> {
		Runtime r = Runtime.getRuntime();
		return List.of("Mem " + (r.totalMemory() - r.freeMemory()) * 100 / r.maxMemory() + "%");
	});
	public static final Module REACH = text("reach", "Reach Display", "Distance of your last hit", false, 0.5, 0.19, m -> List.of(Stats.reach() < 0 ? "No hit yet" : String.format(Locale.ROOT, "%.2f blocks", Stats.reach())));
	public static final Module COMBO = text("combo", "Combo Counter", "Hits in a row without being hit", false, 0.5, 0.27, m -> List.of(Stats.combo() + " combo"));
	public static final Module SERVER = text("server", "Server Address", "Server you are on", false, 0.5, 0.09, m -> {
		var server = Minecraft.getInstance().getCurrentServer();
		return List.of(server == null ? "Singleplayer" : server.ip);
	});
	public static final Module SATURATION = text("saturation", "Saturation", "Hidden food saturation", false, 1, 0.9, m -> {
		LocalPlayer p = Minecraft.getInstance().player;
		return List.of(String.format(Locale.ROOT, "Saturation %.1f", p == null ? 0f : p.getFoodData().getSaturationLevel()));
	});
	public static final Module ITEMS = text("items", "Item Counter", "Totems, arrows, apples and pearls", false, 0.84, 0.55, Modules::items);
	public static final Module DAY = text("day", "Day Counter", "In-game day", false, 0.77, 0, m -> {
		var level = Minecraft.getInstance().level;
		return List.of("Day " + (level == null ? 0 : level.getDayTime() / 24000));
	});
	public static final Module LIGHT = text("light", "Light Level", "Block light where you stand", false, 0.23, 0, m -> {
		Minecraft mc = Minecraft.getInstance();
		return List.of("Light " + (mc.level == null || mc.player == null ? 0 : mc.level.getBrightness(LightLayer.BLOCK, mc.player.blockPosition())));
	});

	public static final Module SPRINT = plain("sprint", "Toggle Sprint", "Press sprint once to keep sprinting", PVP, false);
	public static final Module SNEAK = plain("sneak", "Toggle Sneak", "Press sneak once to keep sneaking", PVP, false);
	public static final Module SPRINT_STATUS = text("sprintstatus", "Sprint Status", "Shows sprint and sneak state", false, 0, 0.65, Modules::sprintStatus);
	public static final Module ZOOM = plain("zoom", "Zoom", "Hold the zoom key, scroll to adjust", VISUAL, true)
			.with(Setting.slider("amount", "Zoom amount", 4, 1.5, 10, 0.5), Setting.toggle("smooth", "Smooth zoom", true), Setting.toggle("scroll", "Scroll to adjust", true), Setting.toggle("cinematic", "Smooth camera", false));
	public static final Module FULLBRIGHT = plain("fullbright", "Fullbright", "See in the dark (check server rules)", VISUAL, false);
	public static final Module CROSSHAIR = plain("crosshair", "Crosshair", "Custom crosshair", VISUAL, false)
			.with(Setting.choice("style", "Style", 0, "Cross", "Dot", "Circle", "Saturn", "Square"), Setting.color("color", "Colour", 0),
					Setting.slider("size", "Size", 4, 1, 12, 1), Setting.slider("gap", "Gap", 2, 0, 8, 1), Setting.slider("thickness", "Thickness", 1, 1, 4, 1),
					Setting.toggle("dot", "Centre dot", false), Setting.toggle("outline", "Outline", true));

	public static final Module SESSION = text("session", "Session Time", "Time since the game started", false, 0.75, 0.08, m -> {
		long s = (System.currentTimeMillis() - STARTED) / 1000;
		return List.of(String.format(Locale.ROOT, "%d:%02d:%02d", s / 3600, s / 60 % 60, s % 60));
	});
	public static final Module ANGLE = text("angle", "View Angle", "Yaw and pitch", false, 0.3, 0.72, m -> {
		LocalPlayer p = Minecraft.getInstance().player;
		return List.of(String.format(Locale.ROOT, "Yaw %.1f  Pitch %.1f", p == null ? 0 : Mth.wrapDegrees(p.getYRot()), p == null ? 0 : p.getXRot()));
	});
	public static final Module ENTITIES = text("entities", "Entity Count", "Entities loaded around you", false, 0.7, 0.72, m -> {
		var level = Minecraft.getInstance().level;
		int count = 0;
		if (level != null) for (var ignored : level.entitiesForRendering()) count++;
		return List.of("Entities " + count);
	});
	public static final Module HELD = text("held", "Held Item", "Name and amount", false, 0.5, 0.78, m -> {
		LocalPlayer p = Minecraft.getInstance().player;
		ItemStack held = p == null ? ItemStack.EMPTY : p.getMainHandItem();
		return held.isEmpty() ? List.of() : List.of(held.getHoverName().getString() + " x" + held.getCount());
	});
	public static final Module DEATH = text("death", "Death Coords", "Where you last died", false, 0.3, 0.8, m -> List.of("Died at " + Stats.lastDeath()));
	public static final Module TARGET = hud("target", "Target HUD", "Health of what you aim at", true, 0.5, 0.39, Modules::target);

	public static final Module HIT_MARKER = plain("hitmarker", "Hit Marker", "Flash when you attack", PVP, true);
	public static final Module LOW_HEALTH = plain("lowhealth", "Low Health Glow", "Red edges at low health", PVP, true);
	public static final Module TOOL_WARNING = plain("toolwarning", "Low Tool Warning", "Warns before it breaks", PVP, true);
	public static final Module SPARKS = plain("sparks", "Hit Sparks", "Extra hit particles", VISUAL, false)
			.with(Setting.choice("kind", "Particle", 0, "Magic", "Critical", "Hearts", "Flames"));
	public static final Module TRAIL = plain("trail", "Saturn Trail", "Stars behind you", VISUAL, false);

	public static final Module HEALTH = text("health", "Health", "Health and absorption as numbers", false, 0, 0.3, m -> {
		LocalPlayer p = Minecraft.getInstance().player;
		float health = p == null ? 20 : p.getHealth(), extra = p == null ? 0 : p.getAbsorptionAmount();
		return List.of(String.format(Locale.ROOT, "HP %.1f", health) + (extra > 0 ? String.format(Locale.ROOT, " +%.1f", extra) : ""));
	});
	public static final Module HUNGER = text("hunger", "Hunger", "Food level out of 20", false, 0, 0.36, m -> {
		LocalPlayer p = Minecraft.getInstance().player;
		return List.of("Food " + (p == null ? 20 : p.getFoodData().getFoodLevel()) + "/20");
	});
	public static final Module AIR = text("air", "Breath", "Air left while underwater", false, 0.5, 0.7, m -> {
		LocalPlayer p = Minecraft.getInstance().player;
		if (p == null || p.getAirSupply() >= p.getMaxAirSupply()) return List.of();
		return List.of("Air " + Math.max(0, p.getAirSupply()) * 100 / p.getMaxAirSupply() + "%");
	});
	public static final Module BIOME = text("biome", "Biome", "Biome you are in", false, 0, 0.42, m -> {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null || mc.level == null) return List.of();
		return mc.level.getBiome(mc.player.blockPosition()).unwrapKey().map(k -> List.of(words(k.identifier().getPath()))).orElse(List.of());
	});
	public static final Module WORLD_TIME = text("worldtime", "World Time", "In-game time of day", false, 0.62, 0, m -> {
		var level = Minecraft.getInstance().level;
		// Tick 0 is six in the morning.
		long t = level == null ? 0 : (level.getDayTime() + 6000) % 24000;
		return List.of(String.format(Locale.ROOT, "%02d:%02d", t / 1000, t % 1000 * 60 / 1000));
	});
	public static final Module WORLD_INFO = text("worldinfo", "World Info", "Dimension, weather and difficulty", false, 1, 0.3, m -> {
		var level = Minecraft.getInstance().level;
		if (level == null) return List.of();
		return List.of(words(level.dimension().identifier().getPath()), level.isThundering() ? "Thunder" : level.isRaining() ? "Rain" : "Clear",
				level.getDifficulty().getDisplayName().getString());
	});
	public static final Module TOTEMS = text("totems", "Totem Counter", "Totems you carry", false, 0.68, 0.9, m -> List.of("Totems " + count(Items.TOTEM_OF_UNDYING)));
	public static final Module ARROWS = text("arrows", "Arrow Counter", "Arrows of every kind", false, 0.82, 0.9,
			m -> List.of("Arrows " + (count(Items.ARROW) + count(Items.SPECTRAL_ARROW) + count(Items.TIPPED_ARROW))));
	public static final Module STOPWATCH = text("stopwatch", "Stopwatch", "Stopwatch key starts, stops, then clears", false, 0.5, 0.14, m -> {
		long ms = Stats.stopwatch();
		return List.of(String.format(Locale.ROOT, "%d:%02d.%d", ms / 60000, ms / 1000 % 60, ms / 100 % 10));
	});
	public static final Module HITS = text("hits", "Hit Counter", "Hits that did damage", false, 0.35, 0.27, m -> List.of(Stats.hits() + " hits"));
	public static final Module DEATHS = text("deaths", "Death Counter", "Deaths since the game started", false, 0.65, 0.27, m -> List.of("Deaths " + Stats.deaths()));
	public static final Module WTAPS = text("wtaps", "W-Tap Counter", "Quick sprint resets after a hit", false, 0.65, 0.35, m -> List.of("W-taps " + Stats.wtaps()));
	public static final Module FPS_GRAPH = graph("fpsgraph", "FPS Graph", 0, 0.2, 0.62);
	public static final Module PING_GRAPH = graph("pinggraph", "Ping Graph", 1, 0.4, 0.62);
	public static final Module MEMORY_GRAPH = graph("memorygraph", "Memory Graph", 2, 0.6, 0.62);
	public static final Module INVENTORY = hud("inventory", "Inventory HUD", "Your backpack rows on screen", false, 0.5, 0.82, Modules::inventory);
	public static final Module DAMAGE_TINT = plain("damagetint", "Damage Tint", "Red flash when you are hurt", VISUAL, false);

	public static final Module TIMESTAMPS = plain("timestamps", "Chat Timestamps", "Time before each chat message", VISUAL, false);
	public static final Module MENTIONS = plain("mentions", "Mention Alerts", "Marks and pings messages with your name", VISUAL, false)
			.with(Setting.toggle("sound", "Play a sound", true));
	public static final Module REPEATS = plain("repeats", "Hide Repeats", "Hides a chat message repeated in a row", VISUAL, false);
	public static final Module TIME = plain("customtime", "Custom Time", "Changes the sky time on your screen only", VISUAL, false)
			.with(Setting.choice("time", "Time", 1, "Sunrise", "Noon", "Sunset", "Midnight"));
	public static final Module WEATHER = plain("customweather", "Custom Weather", "Changes the weather on your screen only", VISUAL, false)
			.with(Setting.choice("weather", "Weather", 0, "Clear", "Rain", "Thunder"));
	public static final Module WAYPOINTS = text("waypoints", "Waypoints", "B saves a spot, N removes the nearest", false, 1, 0.42, m -> Waypoints.lines());

	public static final Module SCOREBOARD = plain("scoreboard", "Scoreboard", "Resize or hide the sidebar", VISUAL, false)
			.with(Setting.slider("size", "Size", 0.8, 0.5, 1.5, 0.1), Setting.toggle("hide", "Hide it", false));
	public static final Module BOSS_BAR = plain("bossbar", "Boss Bar", "Resize or hide boss bars", VISUAL, false)
			.with(Setting.slider("size", "Size", 0.8, 0.5, 1.5, 0.1), Setting.toggle("hide", "Hide it", false));
	public static final Module SWING = plain("swingspeed", "Swing Speed", "Faster or slower arm swing on your screen", VISUAL, false)
			.with(Setting.slider("speed", "Speed", 1.5, 0.5, 2, 0.1));
	public static final Module NO_SWAP = plain("noswap", "No Swap Animation", "Items appear at once when you switch", VISUAL, false);
	public static final Module TIMER = text("timer", "Countdown Timer", "Type /timer 5 for five minutes", false, 0.5, 0.21, m -> {
		long left = Tools.timerLeft();
		if (left < 0) return List.of();
		long s = (left + 999) / 1000;
		return List.of(s == 0 ? "Time is up!" : String.format(Locale.ROOT, "Timer %d:%02d", s / 60, s % 60));
	});

	public static final Module NO_FOG = plain("nofog", "No Fog", "Clear air, water and lava (check server rules)", VISUAL, false);
	public static final Module LOW_FIRE = plain("lowfire", "Low Fire", "Fire covers less of the screen", VISUAL, false)
			.with(Setting.slider("amount", "How much lower", 0.3, 0.1, 0.5, 0.05));
	public static final Module CLEAR_WATER = plain("clearwater", "No Water Overlay", "Hides the underwater screen texture", VISUAL, false);
	public static final Module LOW_SHIELD = plain("lowshield", "Low Shield", "Shield sits lower on your screen", VISUAL, false)
			.with(Setting.slider("amount", "How much lower", 0.2, 0.05, 0.5, 0.05));
	public static final Module ITEM_VIEW = plain("itemview", "Item View", "Size and position of items in your hand", VISUAL, false)
			.with(Setting.slider("size", "Size", 0.8, 0.4, 1.4, 0.05), Setting.slider("side", "Sideways", 0, -0.4, 0.4, 0.05),
					Setting.slider("height", "Up and down", 0, -0.4, 0.4, 0.05));

	public static final Module TOOLTIPS = plain("tooltips", "Tooltip Info", "Durability and food values on items", VISUAL, false);

	public static final Module BLOCK_STYLE = plain("blockstyle", "Old Sword Block", "Sword tilts like 1.7 while your shield blocks", VISUAL, false);
	public static final Module CALM_EATING = plain("calmeating", "Calm Eating", "Food stays still while you eat or drink", VISUAL, false);
	public static final Module LOW_BOW = plain("lowbow", "Low Bow", "Bows and crossbows sit lower while drawn", VISUAL, false)
			.with(Setting.slider("amount", "How much lower", 0.15, 0.05, 0.4, 0.05));

	public static final Module HIT_COLOR = plain("hitcolor", "Hit Color", "Colour mobs and players flash when hurt", PVP, false)
			.with(Setting.color("color", "Colour", 6));
	public static final Module HIT_SOUND = plain("hitsound", "Hit Sounds", "A sound when your hit lands", PVP, false)
			.with(Setting.choice("sound", "Sound", 0, "Ding", "Arrow", "Pling", "Click"), Setting.slider("pitch", "Pitch", 1, 0.5, 2, 0.1));
	public static final Module DAMAGE_NUMBERS = plain("damagenumbers", "Damage Numbers", "Shows how much your hit took off", PVP, false);

	public static final Module KILLS = text("kills", "Kill Counter", "Mobs and players you finished off", false, 0.35, 0.35, m -> List.of("Kills " + Stats.kills()));
	public static final Module WINS = text("wins", "Win Counter", "Type /win after each win", false, 0.35, 0.43, m -> List.of("Wins " + Stats.wins()));
	public static final Module TAB_PING = plain("tabping", "Tab List Ping", "Delay in milliseconds beside each name", VISUAL, false);
	public static final Module HOTBAR = plain("hotbar", "Saturn Hotbar", "Themed frame around the hotbar", VISUAL, false);

	public static final Module MOTION_BLUR = plain("motionblur", "Motion Blur", "A soft trail when you look around", VISUAL, false)
			.with(Setting.choice("strength", "Strength", 1, "Low", "Medium", "High"));
	public static final Module DEATH_ANIMATION = plain("deathanim", "Death Animations", "Your death and others, with new styles", VISUAL, false)
			.with(Setting.choice("style", "Style", 0, "Ascend", "Vortex", "Sink", "Backflip"), Setting.toggle("particles", "Soul burst", true),
					Setting.toggle("own", "Watch your own death", true));

	private static String words(String id) {
		StringBuilder out = new StringBuilder();
		for (String word : id.split("_")) {
			if (!word.isEmpty()) out.append(out.isEmpty() ? "" : " ").append(Character.toUpperCase(word.charAt(0))).append(word.substring(1));
		}
		return out.toString();
	}

	private static int count(net.minecraft.world.item.Item item) {
		LocalPlayer player = Minecraft.getInstance().player;
		int total = 0;
		if (player != null) {
			var inv = player.getInventory();
			for (int i = 0; i < inv.getContainerSize(); i++) if (inv.getItem(i).is(item)) total += inv.getItem(i).getCount();
		}
		return total;
	}

	private static Module graph(String id, String name, int series, double x, double y) {
		return hud(id, name, "Recent history as bars", false, x, y, (m, g, preview) -> {
			panel(m, g, 0, 0, 68, 34);
			int[] values = Stats.history(series);
			int top = 1;
			for (int v : values) top = Math.max(top, v);
			// Memory is a percentage, so its scale stays fixed.
			if (series == 2) top = 100;
			for (int i = 0; i < values.length; i++) {
				int bar = values[i] * 19 / top;
				if (bar > 0) g.fill(4 + i, 31 - bar, 5 + i, 31, Ui.accent());
			}
			int now = values[values.length - 1];
			label(m, g, series == 0 ? now + " FPS" : series == 1 ? now + " ms" : "Mem " + now + "%", 4, 2);
			return new int[] {68, 34};
		});
	}

	private static int[] inventory(Module m, GuiGraphics g, boolean preview) {
		LocalPlayer player = Minecraft.getInstance().player;
		if (player == null && !preview) return null;
		panel(m, g, 0, 0, 166, 58);
		if (player != null) {
			// Slots 0 to 8 are the hotbar, which is already on screen.
			for (int i = 9; i < 36; i++) {
				int x = 3 + (i - 9) % 9 * 18, y = 3 + (i - 9) / 9 * 18;
				ItemStack stack = player.getInventory().getItem(i);
				g.renderItem(stack, x, y);
				g.renderItemDecorations(Minecraft.getInstance().font, stack, x, y);
			}
		}
		return new int[] {166, 58};
	}

	private interface Lines {
		List<String> get(Module module);
	}

	private static Module add(Module m) {
		ALL.add(m);
		return m;
	}

	private static Module plain(String id, String name, String description, Module.Category category, boolean enabled) {
		return add(new Module(id, name, description, category, enabled, 0, 0, null));
	}

	private static Module hud(String id, String name, String description, boolean enabled, double x, double y, Module.Painter painter) {
		return add(new Module(id, name, description, HUD, enabled, x, y, painter)).with(Setting.color("color", "Text colour", 0),
				Setting.toggle("background", "Background", true), Setting.slider("opacity", "Background opacity", 185, 0, 255, 5),
				Setting.toggle("border", "Thin border", false), Setting.slider("radius", "Corner radius", 4, 0, 10, 1), Setting.toggle("shadow", "Text shadow", true));
	}

	/** The shared Saturn panel: dark glass, rounded corners and a hairline border. */
	private static void panel(Module m, GuiGraphics g, float x, float y, float w, float h) {
		if (m.get("background").on()) Ui.round(g, x, y, w, h, m.get("radius").index(), m.get("opacity").index() << 24 | (Config.lightHud ? 0xEDEBF5 : 0x0A0E1D));
		if (m.get("border").on()) Ui.ring(g, x, y, w, h, m.get("radius").index(), 0x30FFFFFF);
	}

	private static void label(Module m, GuiGraphics g, String text, int x, int y) {
		// On light panels, white text turns dark so it can be read.
		boolean dark = Config.lightHud && m.get("background").on() && m.get("color").index() == 0;
		Ui.text(g, text, x, y, dark ? 0xFF14121C : m.get("color").argb(), !dark && m.get("shadow").on());
	}

	private static Module text(String id, String name, String description, boolean enabled, double x, double y, Lines lines) {
		return hud(id, name, description, enabled, x, y, (m, g, preview) -> {
			List<String> out = lines.get(m);
			if (out.isEmpty()) {
				if (!preview) return null;
				out = List.of(m.name);
			}
			return drawLines(m, g, out);
		}).with(Setting.toggle("brackets", "Brackets", false));
	}

	private static int[] drawLines(Module m, GuiGraphics g, List<String> lines) {
		boolean brackets = m.get("brackets").on();
		boolean single = lines.size() == 1;
		int width = single ? 56 : 40;
		for (String s : lines) width = Math.max(width, Ui.width(brackets ? "[" + s + "]" : s) + 10);
		int height = lines.size() * 10 + 5;
		panel(m, g, 0, 0, width, height);
		int y = 3;
		for (String s : lines) {
			String shown = brackets ? "[" + s + "]" : s;
			label(m, g, shown, single ? (width - Ui.width(shown)) / 2 : 5, y);
			y += 10;
		}
		return new int[] {width, height};
	}

	private static List<String> ping(Module m) {
		Minecraft mc = Minecraft.getInstance();
		PlayerInfo info = mc.getConnection() == null || mc.player == null ? null : mc.getConnection().getPlayerInfo(mc.player.getUUID());
		return List.of((info == null ? 0 : info.getLatency()) + " ms");
	}

	private static List<String> coords(Module m) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null || mc.level == null) return List.of("XYZ: 0 64 0");
		BlockPos pos = mc.player.blockPosition();
		List<String> out = new ArrayList<>();
		out.add("XYZ: " + pos.getX() + " " + pos.getY() + " " + pos.getZ());
		if (m.get("facing").on()) out.add("Facing: " + mc.player.getDirection().getName());
		if (m.get("biome").on()) mc.level.getBiome(pos).unwrapKey().ifPresent(k -> out.add("Biome: " + k.identifier().getPath()));
		if (m.get("chunk").on()) out.add("Chunk: " + (pos.getX() >> 4) + " " + (pos.getZ() >> 4));
		return out;
	}

	private static int[] potions(Module m, GuiGraphics g, boolean preview) {
		LocalPlayer player = Minecraft.getInstance().player;
		List<MobEffectInstance> effects = new ArrayList<>();
		if (player != null) {
			for (MobEffectInstance effect : player.getActiveEffects()) {
				if (!SaturnClient.isFullbrightEffect(effect)) effects.add(effect);
			}
		}
		if (effects.isEmpty()) {
			if (!preview) return null;
			effects.add(new MobEffectInstance(MobEffects.SPEED, 1800, 1));
			effects.add(new MobEffectInstance(MobEffects.STRENGTH, 900, 0));
		}
		String[] names = new String[effects.size()], times = new String[effects.size()];
		int width = 76;
		for (int i = 0; i < names.length; i++) {
			MobEffectInstance e = effects.get(i);
			names[i] = e.getEffect().value().getDisplayName().getString() + (e.getAmplifier() > 0 ? " " + (e.getAmplifier() + 1) : "");
			times[i] = e.isInfiniteDuration() ? "--" : String.format(Locale.ROOT, "%d:%02d", e.getDuration() / 1200, e.getDuration() / 20 % 60);
			width = Math.max(width, Ui.width(names[i]) + 33);
		}
		int height = names.length * 24 + 4;
		panel(m, g, 0, 0, width, height);
		for (int i = 0; i < names.length; i++) {
			int y = 3 + i * 24;
			g.blitSprite(RenderPipelines.GUI_TEXTURED, Gui.getMobEffectSprite(effects.get(i).getEffect()), 5, y + 2, 18, 18);
			label(m, g, names[i], 27, y + 2);
			// The time turns red in the last ten seconds.
			boolean ending = !effects.get(i).isInfiniteDuration() && effects.get(i).getDuration() < 200;
			Ui.text(g, times[i], 27, y + 12, ending ? 0xFFFF6B6B : 0xFFB9B7C8, m.get("shadow").on());
		}
		return new int[] {width, height};
	}

	private static List<String> items(Module m) {
		LocalPlayer player = Minecraft.getInstance().player;
		int totems = 0, arrows = 0, apples = 0, pearls = 0;
		if (player != null) {
			var inv = player.getInventory();
			for (int i = 0; i < inv.getContainerSize(); i++) {
				ItemStack s = inv.getItem(i);
				if (s.is(Items.TOTEM_OF_UNDYING)) totems += s.getCount();
				else if (s.is(Items.ARROW) || s.is(Items.SPECTRAL_ARROW) || s.is(Items.TIPPED_ARROW)) arrows += s.getCount();
				else if (s.is(Items.GOLDEN_APPLE) || s.is(Items.ENCHANTED_GOLDEN_APPLE)) apples += s.getCount();
				else if (s.is(Items.ENDER_PEARL)) pearls += s.getCount();
			}
		}
		return List.of("Totems " + totems, "Arrows " + arrows, "Gapples " + apples, "Pearls " + pearls);
	}

	private static List<String> sprintStatus(Module m) {
		Minecraft mc = Minecraft.getInstance();
		List<String> out = new ArrayList<>();
		if (mc.options.keySprint.isDown()) out.add(mc.options.toggleSprint().get() ? "Sprinting (Toggled)" : "Sprinting (Held)");
		if (mc.options.keyShift.isDown()) out.add(mc.options.toggleCrouch().get() ? "Sneaking (Toggled)" : "Sneaking (Held)");
		return out;
	}

	private static int[] keystrokes(Module m, GuiGraphics g, boolean preview) {
		var o = Minecraft.getInstance().options;
		key(m, g, "w", o.keyUp.isDown(), "W", null, 24, 0, 22, 22);
		key(m, g, "a", o.keyLeft.isDown(), "A", null, 0, 24, 22, 22);
		key(m, g, "s", o.keyDown.isDown(), "S", null, 24, 24, 22, 22);
		key(m, g, "d", o.keyRight.isDown(), "D", null, 48, 24, 22, 22);
		int y = 48;
		if (m.get("mouse").on()) {
			key(m, g, "lmb", o.keyAttack.isDown(), "LMB", Stats.cps(0) + " CPS", 0, y, 34, 22);
			key(m, g, "rmb", o.keyUse.isDown(), "RMB", Stats.cps(1) + " CPS", 36, y, 34, 22);
			y += 24;
		}
		if (m.get("space").on()) {
			key(m, g, "space", o.keyJump.isDown(), "", null, 0, y, 70, 14);
			y += 16;
		}
		return new int[] {70, y - 2};
	}

	private static void key(Module m, GuiGraphics g, String id, boolean down, String name, String small, int x, int y, int w, int h) {
		float press = Ui.toward("key-" + id, down ? 1 : 0);
		int pressed = 0xD8000000 | m.get("pressed").argb() & 0xFFFFFF;
		int idle = m.get("background").on() ? m.get("opacity").index() << 24 | 0x0A0E1D : 0;
		int radius = m.get("radius").index();
		Ui.round(g, x, y, w, h, radius, Ui.mix(idle, pressed, press));
		if (m.get("border").on()) Ui.ring(g, x, y, w, h, radius, Ui.mix(0x30FFFFFF, 0x90FFFFFF, press));
		// Text turns dark on a light pressed key so it stays readable.
		int light = m.get("pressed").argb();
		boolean bright = (light >> 16 & 255) * 3 + (light >> 8 & 255) * 6 + (light & 255) > 1300;
		int color = bright ? Ui.mix(m.get("color").argb(), 0xFF101014, press) : m.get("color").argb();
		boolean shadow = m.get("shadow").on() && press < 0.5f;
		if (name.isEmpty()) {
			Ui.round(g, x + 20, y + h / 2f - 1, w - 40, 2, 1, color);
		} else if (small == null) {
			Ui.text(g, name, x + (w - Ui.width(name)) / 2, y + 7, color, shadow);
		} else {
			Ui.text(g, name, x + (w - Ui.width(name)) / 2, y + 3, color, shadow);
			g.pose().pushMatrix();
			g.pose().translate(x + w / 2f, y + 13f);
			g.pose().scale(0.7f, 0.7f);
			Ui.text(g, small, -Ui.width(small) / 2, 0, color, false);
			g.pose().popMatrix();
		}
	}

	private static final EquipmentSlot[] ARMOR_SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.MAINHAND};

	private static int[] armor(Module m, GuiGraphics g, boolean preview) {
		Minecraft mc = Minecraft.getInstance();
		boolean horizontal = m.get("layout").index() == 1;
		int mode = m.get("durability").index();
		int count = 0;
		List<ItemStack> worn = new ArrayList<>();
		for (EquipmentSlot slot : ARMOR_SLOTS) {
			if (slot == EquipmentSlot.MAINHAND && !m.get("held").on()) continue;
			ItemStack stack = mc.player == null ? ItemStack.EMPTY : mc.player.getItemBySlot(slot);
			if (stack.isEmpty() && preview) stack = new ItemStack(switch (slot) {
				case HEAD -> Items.DIAMOND_HELMET;
				case CHEST -> Items.DIAMOND_CHESTPLATE;
				case LEGS -> Items.DIAMOND_LEGGINGS;
				case FEET -> Items.DIAMOND_BOOTS;
				default -> Items.DIAMOND_SWORD;
			});
			if (!stack.isEmpty()) worn.add(stack);
		}
		count = worn.size();
		if (count == 0) return null;
		int width = horizontal ? count * 34 + 4 : mode == 2 ? 24 : 52;
		int height = horizontal ? (mode == 2 ? 22 : 33) : count * 19 + 4;
		panel(m, g, 0, 0, width, height);
		for (int i = 0; i < count; i++) {
			ItemStack stack = worn.get(i);
			int x = horizontal ? i * 34 + 11 : 4;
			int y = horizontal ? 3 : 3 + i * 19;
			g.renderItem(stack, x, y);
			g.renderItemDecorations(mc.font, stack, x, y);
			if (mode != 2 && stack.isDamageableItem()) {
				int left = stack.getMaxDamage() - stack.getDamageValue();
				int percent = left * 100 / stack.getMaxDamage();
				String text = mode == 0 ? String.valueOf(left) : percent + "%";
				int color = percent > 50 ? m.get("color").argb() : percent > 20 ? 0xFFFFFF55 : 0xFFFF5555;
				if (horizontal) Ui.text(g, text, x + 8 - Ui.width(text) / 2, 21, color, m.get("shadow").on());
				else Ui.text(g, text, 24, y + 4, color, m.get("shadow").on());
			}
		}
		return new int[] {width, height};
	}

	private static int[] compass(Module m, GuiGraphics g, boolean preview) {
		Minecraft mc = Minecraft.getInstance();
		float yaw = mc.player == null ? 0 : mc.player.getYRot();
		panel(m, g, 0, 0, 150, 24);
		String[] names = {"S", "SW", "W", "NW", "N", "NE", "E", "SE"};
		for (int i = 0; i < 24; i++) {
			float delta = ((i * 15 - yaw) % 360 + 540) % 360 - 180;
			if (Math.abs(delta) > 82) continue;
			float x = 75 + delta * 0.82f;
			int fade = (int) (255 * Math.min(1, (82 - Math.abs(delta)) / 30));
			if (fade < 8) continue;
			if (i % 3 == 0) {
				Ui.center(g, names[i / 3], Math.round(x), 6, Ui.alpha(i % 6 == 0 ? m.get("color").argb() : 0xFFAAAAAA, fade));
				Ui.round(g, x - 0.5f, 17, 1, 4, 0, Ui.alpha(0xFFFFFFFF, fade));
			} else {
				Ui.round(g, x - 0.25f, 18, 0.5f, 3, 0, Ui.alpha(0xFFAAAAAA, fade));
			}
		}
		Ui.round(g, 74.25f, 1, 1.5f, 4, 0.75f, Ui.accent());
		return new int[] {150, 24};
	}

	private static int[] target(Module m, GuiGraphics g, boolean preview) {
		Minecraft mc = Minecraft.getInstance();
		LivingEntity entity = mc.crosshairPickEntity instanceof LivingEntity living && !living.isInvisible() ? living : null;
		if (entity == null && !preview) return null;
		String name = entity == null ? "Target" : entity.getName().getString();
		float health = entity == null ? 20 : entity.getHealth();
		float part = entity == null ? 0.7f : Math.max(0, Math.min(1, health / entity.getMaxHealth()));
		float shown = Ui.toward("target", part);
		panel(m, g, 0, 0, 120, 28);
		label(m, g, Ui.trim(name, 82), 7, 6);
		String hp = String.format(Locale.ROOT, "%.1f", health);
		Ui.text(g, hp, 113 - Ui.width(hp), 6, 0xFFF2CE7E, true);
		Ui.round(g, 7, 19, 106, 4, 2, Ui.OFF);
		Ui.round(g, 7, 19, Math.max(4, 106 * shown), 4, 2, Ui.mix(0xFFE0405A, 0xFF5CD68A, shown));
		return new int[] {120, 28};
	}

	private Modules() {
	}

	/** Loads the class so every module is registered. */
	static void init() {
	}
}
