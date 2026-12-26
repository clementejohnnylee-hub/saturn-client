package saturn;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;

public final class Config {
	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("saturn.json");

	static boolean debugLineAdded;
	public static boolean customTitle = true;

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
			if (root.has("customTitle")) customTitle = root.get("customTitle").getAsBoolean();
			if (root.has("cape")) Cosmetics.select(root.get("cape").getAsInt());
			JsonObject modules = root.getAsJsonObject("modules");
			for (Module m : Modules.ALL) {
				JsonObject o = modules.getAsJsonObject(m.id);
				if (o == null) continue;
				if (o.has("enabled")) m.enabled = o.get("enabled").getAsBoolean();
				if (o.has("x")) m.x = clamp(o.get("x").getAsDouble(), 0, 1);
				if (o.has("y")) m.y = clamp(o.get("y").getAsDouble(), 0, 1);
				if (o.has("scale")) m.scale = clamp(o.get("scale").getAsDouble(), 0.5, 3);
				for (Setting s : m.settings) if (o.has(s.id)) s.set(o.get(s.id).getAsDouble());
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
		root.addProperty("cape", Cosmetics.selected());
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
		Cosmetics.select(new int[] {0, 1, 2, 6, 7}[Math.max(0, cape)]);
		Ui.accent = Math.max(0, java.util.List.of("GOLD", "PURPLE", "TEAL", "ROSE", "BLUE").indexOf(p.getProperty("accent", "GOLD")));
	}

	private static double clamp(double v, double min, double max) {
		return Math.max(min, Math.min(max, v));
	}
}
