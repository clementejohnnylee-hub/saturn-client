package saturn;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/** Saved spots, kept separately for each world or server and dimension. */
public final class Waypoints {
	private record Point(String world, int number, int x, int y, int z) {
	}

	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("saturn-waypoints.json");
	private static final List<Point> ALL = new ArrayList<>();
	private static boolean loaded;

	private static void load() {
		if (loaded) return;
		loaded = true;
		if (!Files.exists(FILE)) return;
		try {
			List<Point> saved = new Gson().fromJson(Files.readString(FILE), new TypeToken<List<Point>>() { }.getType());
			if (saved != null) ALL.addAll(saved);
		} catch (Exception e) {
			System.err.println("Saturn Client could not read waypoints: " + e);
		}
	}

	private static void save() {
		try {
			Files.writeString(FILE, new Gson().toJson(ALL));
		} catch (Exception e) {
			System.err.println("Saturn Client could not save waypoints: " + e);
		}
	}

	private static String world(Minecraft mc) {
		var server = mc.getCurrentServer();
		var local = mc.getSingleplayerServer();
		String name = server != null ? server.ip : local != null ? local.getWorldData().getLevelName() : "?";
		return name + "|" + mc.level.dimension().identifier();
	}

	private static List<Point> here(Minecraft mc) {
		load();
		String world = world(mc);
		BlockPos at = mc.player.blockPosition();
		List<Point> out = new ArrayList<>();
		for (Point p : ALL) if (p.world().equals(world)) out.add(p);
		out.sort(Comparator.comparingDouble(p -> at.distToCenterSqr(p.x() + 0.5, p.y() + 0.5, p.z() + 0.5)));
		return out;
	}

	/** Every waypoint of this world and dimension, nearest first, as text. */
	public static List<String> describe() {
		Minecraft mc = Minecraft.getInstance();
		List<String> out = new ArrayList<>();
		if (mc.player == null || mc.level == null) return out;
		for (Point p : here(mc)) out.add("#" + p.number() + "   " + p.x() + " " + p.y() + " " + p.z());
		return out;
	}

	/** Removes the entry at this position of {@link #describe()}. */
	public static void remove(int index) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null || mc.level == null) return;
		List<Point> points = here(mc);
		if (index < 0 || index >= points.size()) return;
		ALL.remove(points.get(index));
		save();
	}

	/** Posts the entry at this position of {@link #describe()} in chat for others to read. */
	public static void share(int index) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null || mc.level == null) return;
		List<Point> points = here(mc);
		if (index < 0 || index >= points.size()) return;
		Point p = points.get(index);
		mc.player.connection.sendChat("Waypoint at " + p.x() + " " + p.y() + " " + p.z());
	}

	public static void addHere() {
		add(Minecraft.getInstance());
	}

	static void add(Minecraft mc) {
		if (mc.player == null || mc.level == null) return;
		int number = 1;
		for (Point p : here(mc)) number = Math.max(number, p.number() + 1);
		BlockPos at = mc.player.blockPosition();
		ALL.add(new Point(world(mc), number, at.getX(), at.getY(), at.getZ()));
		save();
		mc.player.displayClientMessage(Component.literal("Saved waypoint " + number), true);
	}

	static void removeNearest(Minecraft mc) {
		if (mc.player == null || mc.level == null) return;
		List<Point> points = here(mc);
		if (points.isEmpty()) return;
		ALL.remove(points.get(0));
		save();
		mc.player.displayClientMessage(Component.literal("Removed waypoint " + points.get(0).number()), true);
	}

	/** The nearest five, with distance and which way to turn. */
	static List<String> lines() {
		Minecraft mc = Minecraft.getInstance();
		List<String> out = new ArrayList<>();
		if (mc.player == null || mc.level == null) return out;
		for (Point p : here(mc)) {
			double dx = p.x() + 0.5 - mc.player.getX(), dz = p.z() + 0.5 - mc.player.getZ();
			float turn = Mth.wrapDegrees((float) Math.toDegrees(Math.atan2(-dx, dz)) - mc.player.getYRot());
			String way = Math.abs(turn) < 30 ? "ahead" : Math.abs(turn) > 150 ? "behind" : turn > 0 ? "right" : "left";
			out.add(String.format(Locale.ROOT, "#%d  %.0f m %s", p.number(), Math.hypot(dx, dz), way));
			if (out.size() == 5) break;
		}
		return out;
	}

	private Waypoints() {
	}
}
