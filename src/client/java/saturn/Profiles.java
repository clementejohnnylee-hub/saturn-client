package saturn;

import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;

/** Saved copies of all settings, and ready-made HUD layouts. */
public final class Profiles {
	private static Path file(String name) {
		return FabricLoader.getInstance().getConfigDir().resolve(name);
	}

	public static boolean exists(int slot) {
		return Files.exists(file("saturn-profile-" + slot + ".json"));
	}

	public static boolean save(int slot) {
		Config.save();
		return copy(file("saturn.json"), file("saturn-profile-" + slot + ".json"));
	}

	public static boolean load(int slot) {
		if (!exists(slot) || !copy(file("saturn-profile-" + slot + ".json"), file("saturn.json"))) return false;
		Config.load();
		Modules.ALL.forEach(SaturnClient::apply);
		return true;
	}

	private static boolean copy(Path from, Path to) {
		try {
			Files.copy(from, to, StandardCopyOption.REPLACE_EXISTING);
			return true;
		} catch (Exception e) {
			System.err.println("Saturn Client could not copy a profile: " + e);
			return false;
		}
	}

	/** Puts every mod and position back to how it started. */
	public static void resetAll() {
		for (Module m : Modules.ALL) {
			m.reset();
			SaturnClient.apply(m);
		}
		Config.save();
	}

	/** Changes HUD modules only. A null list means the starting layout. */
	public static void preset(List<String> shown) {
		for (Module m : Modules.ALL) {
			if (!m.isHud()) continue;
			if (shown == null) m.reset();
			else m.enabled = shown.contains(m.id);
		}
		Config.save();
	}

	private Profiles() {
	}
}
