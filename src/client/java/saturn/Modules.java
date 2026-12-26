package saturn;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.effect.MobEffectInstance;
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

	public static final Module KEYSTROKES = hud("keystrokes", "Keystrokes", "Shows movement keys and mouse buttons", true, 0, 0.32, Modules::keystrokes)
			.with(Setting.toggle("mouse", "Mouse buttons", true), Setting.toggle("space", "Space bar", true), Setting.color("pressed", "Pressed colour", 1));
	public static final Module FPS = text("fps", "FPS", "Frames per second", true, 0, 0, m -> List.of(Minecraft.getInstance().getFps() + " FPS"));
	public static final Module CPS = text("cps", "CPS", "Clicks per second", true, 0, 0.07, m -> List.of(Stats.cps(0) + " | " + Stats.cps(1) + " CPS"));
	public static final Module PING = text("ping", "Ping", "Delay to the server", true, 0, 0.14, Modules::ping);
	public static final Module COORDS = text("coords", "Coordinates", "Position, facing and biome", true, 0, 0.8, Modules::coords)
			.with(Setting.toggle("facing", "Show facing", true), Setting.toggle("biome", "Show biome", false), Setting.toggle("chunk", "Show chunk", false));
	public static final Module ARMOR = hud("armor", "Armor Status", "Armor and held item durability", true, 1, 0.3, Modules::armor)
			.with(Setting.choice("layout", "Layout", 0, "Vertical", "Horizontal"), Setting.choice("durability", "Durability", 0, "Number", "Percent", "Off"), Setting.toggle("held", "Held item", true));
	public static final Module POTIONS = text("potions", "Potion Effects", "Active effects and time left", true, 1, 0.1, Modules::potions);
	public static final Module DIRECTION = hud("direction", "Direction HUD", "Compass bar", true, 0.5, 0, Modules::compass);
	public static final Module CLOCK = text("clock", "Clock", "Real world time", false, 1, 0, m -> List.of(LocalTime.now().format(DateTimeFormatter.ofPattern(m.get("12h").on() ? "h:mm a" : "HH:mm", Locale.ROOT))))
			.with(Setting.toggle("12h", "12 hour clock", true));
	public static final Module SPEED = text("speed", "Speed", "Blocks per second", false, 0, 0.88, m -> List.of(String.format(Locale.ROOT, "%.2f m/s", Stats.speed())));
	public static final Module MEMORY = text("memory", "Memory", "Java memory in use", false, 0, 0.96, m -> {
		Runtime r = Runtime.getRuntime();
		return List.of("Mem " + (r.totalMemory() - r.freeMemory()) * 100 / r.maxMemory() + "%");
	});
	public static final Module REACH = text("reach", "Reach Display", "Distance of your last hit", false, 0.5, 0.1, m -> List.of(Stats.reach() < 0 ? "No hit yet" : String.format(Locale.ROOT, "%.2f blocks", Stats.reach())));
	public static final Module COMBO = text("combo", "Combo Counter", "Hits in a row without being hit", false, 0.5, 0.16, m -> List.of(Stats.combo() + " combo"));
	public static final Module SERVER = text("server", "Server Address", "Server you are on", false, 0.5, 0.09, m -> {
		var server = Minecraft.getInstance().getCurrentServer();
		return List.of(server == null ? "Singleplayer" : server.ip);
	});
	public static final Module SATURATION = text("saturation", "Saturation", "Hidden food saturation", false, 1, 0.9, m -> {
		LocalPlayer p = Minecraft.getInstance().player;
		return List.of(String.format(Locale.ROOT, "Saturation %.1f", p == null ? 0f : p.getFoodData().getSaturationLevel()));
	});
	public static final Module ITEMS = text("items", "Item Counter", "Totems, arrows, apples and pearls", false, 1, 0.72, Modules::items);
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
	public static final Module TARGET = hud("target", "Target HUD", "Health of what you aim at", true, 0.5, 0.33, Modules::target);

	public static final Module HIT_MARKER = plain("hitmarker", "Hit Marker", "Flash when you attack", PVP, true);
	public static final Module LOW_HEALTH = plain("lowhealth", "Low Health Glow", "Red edges at low health", PVP, true);
	public static final Module TOOL_WARNING = plain("toolwarning", "Low Tool Warning", "Warns before it breaks", PVP, true);
	public static final Module SPARKS = plain("sparks", "Hit Sparks", "Extra hit particles", VISUAL, false);
	public static final Module TRAIL = plain("trail", "Saturn Trail", "Stars behind you", VISUAL, false);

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
		return add(new Module(id, name, description, HUD, enabled, x, y, painter));
	}

	private static Module text(String id, String name, String description, boolean enabled, double x, double y, Lines lines) {
		return hud(id, name, description, enabled, x, y, (m, g, preview) -> {
			List<String> out = lines.get(m);
			if (out.isEmpty()) {
				if (!preview) return null;
				out = List.of(m.name);
			}
			return drawLines(m, g, out);
		}).with(Setting.color("color", "Text colour", 0), Setting.toggle("background", "Background", true),
				Setting.slider("opacity", "Background opacity", 110, 0, 255, 5), Setting.toggle("shadow", "Text shadow", true), Setting.toggle("brackets", "Brackets", false));
	}

	private static int[] drawLines(Module m, GuiGraphics g, List<String> lines) {
		boolean brackets = m.get("brackets").on();
		int width = 40;
		for (String s : lines) width = Math.max(width, Ui.width(brackets ? "[" + s + "]" : s));
		width += 8;
		int height = lines.size() * 10 + 4;
		if (m.get("background").on()) Ui.round(g, 0, 0, width, height, 4, m.get("opacity").index() << 24 | 0x0B0A18);
		int y = 3;
		for (String s : lines) {
			String shown = brackets ? "[" + s + "]" : s;
			Ui.text(g, shown, (width - Ui.width(shown)) / 2, y, m.get("color").argb(), m.get("shadow").on());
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

	private static List<String> potions(Module m) {
		LocalPlayer player = Minecraft.getInstance().player;
		List<String> out = new ArrayList<>();
		if (player == null) return out;
		for (MobEffectInstance effect : player.getActiveEffects()) {
			if (SaturnClient.isFullbrightEffect(effect)) continue;
			String time = effect.isInfiniteDuration() ? "--"
					: String.format(Locale.ROOT, "%d:%02d", effect.getDuration() / 1200, effect.getDuration() / 20 % 60);
			out.add(effect.getEffect().value().getDisplayName().getString() + " " + (effect.getAmplifier() + 1) + "  " + time);
		}
		return out;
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
		int pressed = 0xC0000000 | (m.get("pressed").argb() & 0xFFFFFF);
		key(g, o.keyUp.isDown(), "W", 22, 0, 20, pressed);
		key(g, o.keyLeft.isDown(), "A", 0, 22, 20, pressed);
		key(g, o.keyDown.isDown(), "S", 22, 22, 20, pressed);
		key(g, o.keyRight.isDown(), "D", 44, 22, 20, pressed);
		int y = 44;
		if (m.get("mouse").on()) {
			key(g, o.keyAttack.isDown(), "LMB " + Stats.cps(0), 0, y, 31, pressed);
			key(g, o.keyUse.isDown(), "RMB " + Stats.cps(1), 33, y, 31, pressed);
			y += 22;
		}
		if (m.get("space").on()) {
			key(g, o.keyJump.isDown(), "", 0, y, 64, pressed);
			y += 22;
		}
		return new int[] {64, y - 2};
	}

	private static void key(GuiGraphics g, boolean down, String label, int x, int y, int width, int pressed) {
		float press = Ui.toward("key" + x + "," + y, down ? 1 : 0);
		Ui.round(g, x, y, width, 20, 5, Ui.mix(0x900B0A18, pressed, press));
		if (label.isEmpty()) Ui.round(g, x + 18, y + 9, width - 36, 2, 1, 0xFFFFFFFF);
		else Ui.center(g, label, x + width / 2, y + 6, 0xFFFFFFFF);
	}

	private static final EquipmentSlot[] ARMOR_SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.MAINHAND};

	private static int[] armor(Module m, GuiGraphics g, boolean preview) {
		Minecraft mc = Minecraft.getInstance();
		boolean horizontal = m.get("layout").index() == 1;
		int mode = m.get("durability").index();
		int count = 0;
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
			if (stack.isEmpty()) continue;
			int x = horizontal ? count * 34 : 0;
			int y = horizontal ? 0 : count * 18;
			g.renderItem(stack, horizontal ? x + 9 : 0, y);
			g.renderItemDecorations(mc.font, stack, horizontal ? x + 9 : 0, y);
			if (mode != 2 && stack.isDamageableItem()) {
				int left = stack.getMaxDamage() - stack.getDamageValue();
				int percent = left * 100 / stack.getMaxDamage();
				String text = mode == 0 ? String.valueOf(left) : percent + "%";
				int color = percent > 50 ? 0xFFFFFFFF : percent > 20 ? 0xFFFFFF55 : 0xFFFF5555;
				if (horizontal) Ui.center(g, text, x + 17, 18, color);
				else Ui.text(g, text, 20, y + 4, color, true);
			}
			count++;
		}
		if (count == 0) return null;
		return horizontal ? new int[] {count * 34, 27} : new int[] {48, count * 18};
	}

	private static int[] compass(Module m, GuiGraphics g, boolean preview) {
		Minecraft mc = Minecraft.getInstance();
		float yaw = mc.player == null ? 0 : mc.player.getYRot();
		Ui.round(g, 0, 0, 122, 18, 6, 0x900B0A18);
		String[] names = {"S", "SW", "W", "NW", "N", "NE", "E", "SE"};
		for (int i = 0; i < 8; i++) {
			float delta = ((i * 45 - yaw) % 360 + 540) % 360 - 180;
			if (Math.abs(delta) > 75) continue;
			Ui.center(g, names[i], 61 + Math.round(delta * 0.7f), 6, i % 2 == 0 ? 0xFFFFFFFF : 0xFFAAAAAA);
		}
		Ui.round(g, 60, 1.5f, 2, 4, 1, Ui.accent());
		return new int[] {122, 18};
	}

	private static int[] target(Module m, GuiGraphics g, boolean preview) {
		Minecraft mc = Minecraft.getInstance();
		LivingEntity entity = mc.crosshairPickEntity instanceof LivingEntity living && !living.isInvisible() ? living : null;
		if (entity == null && !preview) return null;
		String name = entity == null ? "Target" : entity.getName().getString();
		float health = entity == null ? 20 : entity.getHealth();
		float part = entity == null ? 0.7f : Math.max(0, Math.min(1, health / entity.getMaxHealth()));
		float shown = Ui.toward("target", part);
		Ui.round(g, 0, 0, 120, 28, 7, 0xB00B0A18);
		Ui.text(g, Ui.trim(name, 82), 7, 6, 0xFFFFFFFF, true);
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
