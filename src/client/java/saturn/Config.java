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

	static void load() {
		if (!Files.exists(FILE)) return;
		Properties p = new Properties();
		try (Reader in = Files.newBufferedReader(FILE)) {
			p.load(in);
		} catch (IOException e) {
			return;
		}
		for (Feature f : Feature.values()) {
			f.enabled = Boolean.parseBoolean(p.getProperty(f.name(), String.valueOf(f.enabled)));
		}
	}

	static void save() {
		Properties p = new Properties();
		for (Feature f : Feature.values()) p.setProperty(f.name(), String.valueOf(f.enabled));
		try (Writer out = Files.newBufferedWriter(FILE)) {
			p.store(out, "Saturn Client");
		} catch (IOException e) {
			System.err.println("Saturn Client could not save settings: " + e.getMessage());
		}
	}
}
