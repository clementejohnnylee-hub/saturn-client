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

	/** Profiles after the default one. */
	public static final int SLOTS = 5;

	public static boolean exists(int slot) {
		return slot == 0 || slot == Config.profile || Files.exists(file("saturn-profile-" + slot + ".json"));
	}

	public static String name(int slot) {
		return slot == 0 ? "Default" : "Profile " + slot;
	}

	/** Keeps the settings in use under the current profile. */
	private static boolean store() {
		Config.save();
		return copy(file("saturn.json"), file("saturn-profile-" + Config.profile + ".json"));
	}

	/** Saves the profile in use, then brings in the chosen one. */
	public static void switchTo(int slot) {
		if (slot == Config.profile || !exists(slot) || !store()) return;
		Path saved = file("saturn-profile-" + slot + ".json");
		if (Files.exists(saved)) {
			if (!copy(saved, file("saturn.json"))) return;
			Config.load();
		}
		Config.profile = slot;
		Config.save();
		Modules.ALL.forEach(SaturnClient::apply);
	}

	/** Makes a copy of the current settings as a new profile and switches to it. */
	public static void create() {
		for (int slot = 1; slot <= SLOTS; slot++) {
			if (exists(slot)) continue;
			if (!store()) return;
			Config.profile = slot;
			store();
			return;
		}
	}

	public static void delete(int slot) {
		if (slot == 0 || slot == Config.profile) return;
		try {
			Files.deleteIfExists(file("saturn-profile-" + slot + ".json"));
		} catch (Exception e) {
			System.err.println("Saturn Client could not delete a profile: " + e);
		}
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
