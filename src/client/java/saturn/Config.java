package saturn;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;

import saturn.cosmetics.Wardrobe;

import java.nio.file.Files;
import java.nio.file.Path;

public final class Config {
	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("saturn.json");

	private static final int LAYOUT = 3;
	static boolean debugLineAdded;
	public static boolean customTitle = true;
	public static boolean badge = true;
	public static boolean lightHud;
	public static String lastServer = "";
	/** The profile in use; 0 is the default one. */
	public static int profile;

	public static void load() {
		if (!Files.exists(FILE)) {
			importOld();
			return;
		}
		try {
			JsonObject root = JsonParser.parseString(Files.readString(FILE)).getAsJsonObject();
			if (root.has("debugLineAdded")) debugLineAdded = root.get("debugLineAdded").getAsBoolean();
			if (root.has("accent")) Ui.accent = root.get("accent").getAsInt();
			if (root.has("smoothFont")) Ui.smoothFont = root.get("smoothFont").getAsBoolean();
			if (root.has("lightHud")) lightHud = root.get("lightHud").getAsBoolean();
			if (root.has("lastServer")) lastServer = root.get("lastServer").getAsString();
			if (root.has("profile")) profile = root.get("profile").getAsInt();
			if (root.has("badge")) badge = root.get("badge").getAsBoolean();
			if (root.has("customTitle")) customTitle = root.get("customTitle").getAsBoolean();
			Wardrobe.clear();
			if (root.has("cape")) equipOldCape(root.get("cape").getAsInt());
			if (root.has("outfit")) {
				for (var e : root.getAsJsonObject("outfit").entrySet()) equip(e.getValue().getAsString());
			}
			if (root.has("tints")) {
				for (var e : root.getAsJsonObject("tints").entrySet()) Wardrobe.setTint(e.getKey(), e.getValue().getAsInt());
			}
			// Positions saved by an older HUD design are dropped once, so the new layout shows.
			// 2.5 briefly restyled the in-game panels; its saved panel style is dropped once.
			boolean samePanel = !root.has("panel") || root.get("panel").getAsInt() >= 2;
			boolean sameLayout = root.has("layout") && root.get("layout").getAsInt() >= LAYOUT;
			JsonObject modules = root.getAsJsonObject("modules");
			for (Module m : Modules.ALL) {
				JsonObject o = modules.getAsJsonObject(m.id);
				if (o == null) continue;
				if (o.has("enabled")) m.enabled = o.get("enabled").getAsBoolean();
				if (sameLayout && o.has("x")) m.x = clamp(o.get("x").getAsDouble(), 0, 1);
				if (sameLayout && o.has("y")) m.y = clamp(o.get("y").getAsDouble(), 0, 1);
				if (o.has("scale")) m.scale = clamp(o.get("scale").getAsDouble(), 0.5, 3);
				for (Setting s : m.settings) {
					// The newer panel look replaces the old saved panel style too.
					boolean panelStyle = s.id.equals("opacity") || s.id.equals("border") || s.id.equals("radius");
					if (o.has(s.id) && (sameLayout && samePanel || !panelStyle)) s.set(o.get(s.id).getAsDouble());
				}
			}
		} catch (Exception e) {
			// A damaged file must never stop the game from starting.
			System.err.println("Saturn Client could not read settings: " + e);
		}
	}

	public static void save() {
		JsonObject modules = new JsonObject();
		for (Module m : Modules.ALL) {
			JsonObject o = new JsonObject();
			o.addProperty("enabled", m.enabled);
			o.addProperty("x", m.x);
			o.addProperty("y", m.y);
			o.addProperty("scale", m.scale);
			for (Setting s : m.settings) o.addProperty(s.id, s.get());
			modules.add(m.id, o);
		}
		JsonObject root = new JsonObject();
		root.addProperty("debugLineAdded", debugLineAdded);
		root.addProperty("accent", Ui.accent);
		root.addProperty("smoothFont", Ui.smoothFont);
		root.addProperty("customTitle", customTitle);
		root.addProperty("badge", badge);
		root.addProperty("profile", profile);
		root.addProperty("lightHud", lightHud);
		root.addProperty("lastServer", lastServer);
		JsonObject outfit = new JsonObject();
		Wardrobe.outfit().forEach((slot, c) -> outfit.addProperty(slot.name(), c.id));
		root.add("outfit", outfit);
		JsonObject tints = new JsonObject();
		Wardrobe.tints().forEach(tints::addProperty);
		root.add("tints", tints);
		root.addProperty("layout", LAYOUT);
		root.addProperty("panel", 2);
		root.add("modules", modules);
		try {
			Files.writeString(FILE, new GsonBuilder().setPrettyPrinting().create().toJson(root));
		} catch (Exception e) {
			System.err.println("Saturn Client could not save settings: " + e);
		}
	}

	/** Carries over the on/off choices, cape and theme from Saturn 2.1.1. */
	private static void importOld() {
		Path old = FILE.resolveSibling("saturn.properties");
		if (!Files.exists(old)) return;
		java.util.Properties p = new java.util.Properties();
		try (var in = Files.newBufferedReader(old)) {
			p.load(in);
		} catch (Exception e) {
			return;
		}
		String[][] names = {{"KEYSTROKES", "keystrokes"}, {"INFO", "fps"}, {"INFO", "ping"}, {"COORDS", "coords"}, {"COMPASS", "direction"},
				{"ARMOR", "armor"}, {"POTIONS", "potions"}, {"MEMORY", "memory"}, {"CLOCK", "clock"}, {"SESSION", "session"},
				{"SERVER", "server"}, {"DAY", "day"}, {"SPEED", "speed"}, {"LIGHT", "light"}, {"ANGLE", "angle"}, {"ENTITIES", "entities"},
				{"HELD", "held"}, {"TARGET", "target"}, {"COMBO", "combo"}, {"ITEMS", "items"}, {"LOW_HEALTH", "lowhealth"},
				{"REACH", "reach"}, {"HIT_MARKER", "hitmarker"}, {"DURABILITY", "toolwarning"}, {"DEATH", "death"},
				{"TOGGLE_SPRINT", "sprint"}, {"TOGGLE_SNEAK", "sneak"}, {"HIT_SPARKS", "sparks"}, {"TRAIL", "trail"},
				{"ZOOM", "zoom"}, {"FULLBRIGHT", "fullbright"}, {"CROSSHAIR", "crosshair"}};
		for (String[] pair : names) {
			String value = p.getProperty(pair[0]);
			if (value == null) continue;
			for (Module m : Modules.ALL) if (m.id.equals(pair[1])) m.enabled = Boolean.parseBoolean(value);
		}
		customTitle = Boolean.parseBoolean(p.getProperty("customTitle", "true"));
		int cape = java.util.List.of("NONE", "RINGS", "NEBULA", "ECLIPSE", "TITAN").indexOf(p.getProperty("cape", "NONE"));
		equipOldCape(new int[] {0, 1, 2, 6, 7}[Math.max(0, cape)]);
		Ui.accent = Math.max(0, java.util.List.of("GOLD", "PURPLE", "TEAL", "ROSE", "BLUE").indexOf(p.getProperty("accent", "GOLD")));
	}

	/** Saturn 2.0 to 2.2 stored the cape as a number. */
	private static void equipOldCape(int index) {
		String[] ids = {"saturn", "nebula", "sunset", "emerald", "midnight", "eclipse", "titan"};
		if (index > 0 && index <= ids.length) equip("cape_" + ids[index - 1]);
	}

	private static void equip(String id) {
		var cosmetic = Wardrobe.byId(id);
		if (cosmetic != null) Wardrobe.equip(cosmetic);
	}

	private static double clamp(double v, double min, double max) {
		return Math.max(min, Math.min(max, v));
	}
}
