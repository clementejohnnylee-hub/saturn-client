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

	public static void load() {
		if (!Files.exists(FILE)) return;
		try {
			JsonObject root = JsonParser.parseString(Files.readString(FILE)).getAsJsonObject();
			if (root.has("debugLineAdded")) debugLineAdded = root.get("debugLineAdded").getAsBoolean();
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
		root.addProperty("cape", Cosmetics.selected());
		root.add("modules", modules);
		try {
			Files.writeString(FILE, new GsonBuilder().setPrettyPrinting().create().toJson(root));
		} catch (Exception e) {
			System.err.println("Saturn Client could not save settings: " + e);
		}
	}

	private static double clamp(double v, double min, double max) {
		return Math.max(min, Math.min(max, v));
	}
}
