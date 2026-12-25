package saturn;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

final class Config {
	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("saturn.properties");
	static boolean customTitle = true;
	static boolean hudBackground = true;

	static void load() {
		if (!Files.exists(FILE)) return;
		Properties p = new Properties();
		try (Reader in = Files.newBufferedReader(FILE)) {
			p.load(in);
			for (Feature f : Feature.values()) f.enabled = flag(p, f.name(), f.enabled);
			for (Widget w : Widget.values()) {
				w.x = Integer.parseInt(p.getProperty(w.name() + ".x", String.valueOf(w.x)));
				w.y = Integer.parseInt(p.getProperty(w.name() + ".y", String.valueOf(w.y)));
			}
			customTitle = flag(p, "customTitle", customTitle);
			hudBackground = flag(p, "hudBackground", hudBackground);
			Cape.selected = Cape.valueOf(p.getProperty("cape", Cape.NONE.name()));
			Theme.accent = Theme.Accent.valueOf(p.getProperty("accent", Theme.Accent.GOLD.name()));
		} catch (IOException | IllegalArgumentException e) {
			System.err.println("Saturn Client could not read settings: " + e.getMessage());
		}
	}

	private static boolean flag(Properties p, String key, boolean fallback) {
		return Boolean.parseBoolean(p.getProperty(key, String.valueOf(fallback)));
	}

	static void save() {
		Properties p = new Properties();
		for (Feature f : Feature.values()) p.setProperty(f.name(), String.valueOf(f.enabled));
		for (Widget w : Widget.values()) {
			p.setProperty(w.name() + ".x", String.valueOf(w.x));
			p.setProperty(w.name() + ".y", String.valueOf(w.y));
		}
		p.setProperty("customTitle", String.valueOf(customTitle));
		p.setProperty("hudBackground", String.valueOf(hudBackground));
		p.setProperty("cape", Cape.selected.name());
		p.setProperty("accent", Theme.accent.name());
		try (Writer out = Files.newBufferedWriter(FILE)) {
			p.store(out, "Saturn Client");
		} catch (IOException e) {
			System.err.println("Saturn Client could not save settings: " + e.getMessage());
		}
	}
}
