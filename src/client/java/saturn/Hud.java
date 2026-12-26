package saturn;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayDeque;

final class Hud {
	private static final int WHITE = 0xFFFFFFFF;
	private static final int GOLD = 0xFFE8C476;
	private static final int PURPLE = 0xFFB79CFF;
	private static final Clicks LEFT = new Clicks();
	private static final Clicks RIGHT = new Clicks();

	private static final long START = System.currentTimeMillis();
	private static final DateTimeFormatter CLOCK = DateTimeFormatter.ofPattern("h:mm a");

	/** Counts presses seen in the last second. */
	private static final class Clicks {
		private final ArrayDeque<Long> times = new ArrayDeque<>();
		private boolean wasDown;

		int update(boolean down) {
			long now = System.currentTimeMillis();
			if (down && !wasDown) times.add(now);
			wasDown = down;
			while (!times.isEmpty() && now - times.peek() > 1000) times.poll();
			return times.size();
		}
	}

	static void render(GuiGraphics g) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null || mc.options.hideGui) return;
		int left = LEFT.update(mc.options.keyAttack.isDown());
		int right = RIGHT.update(mc.options.keyUse.isDown());

		int sw = g.guiWidth();
		int sh = g.guiHeight();
		if (Feature.HIT_MARKER.enabled && Combat.sinceHit() < 150) {
			for (int i = 4; i < 8; i++) {
				for (int dx : new int[] {-i, i}) {
					for (int dy : new int[] {-i, i}) {
						g.fill(sw / 2 + dx, sh / 2 + dy, sw / 2 + dx + 1, sh / 2 + dy + 1, WHITE);
					}
				}
			}
		}
		ItemStack tool = mc.player.getMainHandItem();
		if (Feature.DURABILITY.enabled && tool.isDamageableItem()
				&& tool.getMaxDamage() - tool.getDamageValue() <= tool.getMaxDamage() / 10) {
			g.drawCenteredString(mc.font, "Your item is about to break!", sw / 2, sh / 2 + 20, 0xFFFF6070);
		}
		if (Feature.LOW_HEALTH.enabled) lowHealth(g, mc, sw, sh);
		if (Feature.COMPASS.enabled) compass(g, mc, Widget.COMPASS.left(sw), Widget.COMPASS.top(sh));
		if (Feature.TARGET.enabled) target(g, mc, Widget.TARGET.left(sw), Widget.TARGET.top(sh));
		if (Feature.ITEMS.enabled) items(g, mc, Widget.ITEMS.left(sw), Widget.ITEMS.top(sh));
		if (Feature.COMBO.enabled && Combat.combo() > 1) {
			String text = Combat.combo() + " combo";
			line(g, text, Widget.COMBO.left(sw) + (60 - mc.font.width(text) - 6) / 2, Widget.COMBO.top(sh));
		}
		info(g, mc, Widget.INFO.left(sw), Widget.INFO.top(sh));

		if (Feature.KEYSTROKES.enabled) {
			int x = Widget.KEYS.left(sw);
			int top = Widget.KEYS.top(sh);
			key(g, mc.options.keyUp, "W", x + 22, top, 20);
			key(g, mc.options.keyLeft, "A", x, top + 22, 20);
			key(g, mc.options.keyDown, "S", x + 22, top + 22, 20);
			key(g, mc.options.keyRight, "D", x + 44, top + 22, 20);
			key(g, mc.options.keyAttack, left + " CPS", x, top + 44, 31);
			key(g, mc.options.keyUse, right + " CPS", x + 33, top + 44, 31);
			key(g, mc.options.keyJump, "SPACE", x, top + 66, 64);
		}
		if (Feature.POTIONS.enabled) {
			int x = Widget.POTIONS.left(sw);
			int y = Widget.POTIONS.top(sh);
			for (MobEffectInstance effect : mc.player.getActiveEffects()) {
				if (SaturnClient.isFullbrightEffect(effect)) continue;
				String name = effect.getEffect().value().getDisplayName().getString();
				String time = effect.isInfiniteDuration() ? "--"
						: String.format("%d:%02d", effect.getDuration() / 1200, effect.getDuration() / 20 % 60);
				y = line(g, name + " " + (effect.getAmplifier() + 1) + "  " + time, x, y);
			}
		}
		if (Feature.ARMOR.enabled) {
			EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.MAINHAND};
			int x = Widget.ARMOR.left(sw) + 28;
			int itemY = Widget.ARMOR.top(sh);
			for (EquipmentSlot slot : slots) {
				ItemStack stack = mc.player.getItemBySlot(slot);
				if (!stack.isEmpty()) {
					g.renderItem(stack, x, itemY);
					g.renderItemDecorations(mc.font, stack, x, itemY);
					if (stack.isDamageableItem()) {
						String uses = String.valueOf(stack.getMaxDamage() - stack.getDamageValue());
						g.drawString(mc.font, uses, x - mc.font.width(uses) - 3, itemY + 4, WHITE, true);
					}
				}
				itemY += 18;
			}
		}
	}

	private static void lowHealth(GuiGraphics g, Minecraft mc, int sw, int sh) {
		if (mc.player.isCreative() || mc.player.isSpectator() || mc.player.getHealth() > 6) return;
		int alpha = 90 + (int) (50 * Math.sin(System.currentTimeMillis() / 200.0));
		int red = alpha << 24 | 0xE02040;
		int edge = sh / 5;
		g.fillGradient(0, 0, sw, edge, red, 0x00E02040);
		g.fillGradient(0, sh - edge, sw, sh, 0x00E02040, red);
	}

	private static void compass(GuiGraphics g, Minecraft mc, int x, int y) {
		if (Config.hudBackground) Smooth.round(g, x, y, 120, 16, 6, 0x90141228);
		float yaw = ((mc.player.getYRot() % 360) + 360) % 360;
		String[] names = {"S", "SW", "W", "NW", "N", "NE", "E", "SE"};
		for (int i = 0; i < 8; i++) {
			float diff = ((i * 45 - yaw + 540) % 360) - 180;
			if (Math.abs(diff) > 70) continue;
			g.drawCenteredString(mc.font, names[i], x + 60 + Math.round(diff * 0.75F), y + 4, i % 2 == 0 ? WHITE : 0xFF9D9ABF);
		}
		g.fill(x + 59, y + 13, x + 61, y + 16, Theme.accent.color);
	}

	private static void target(GuiGraphics g, Minecraft mc, int x, int y) {
		if (!(mc.crosshairPickEntity instanceof LivingEntity entity) || entity.isInvisible()) return;
		float health = Math.max(0, Math.min(1, entity.getHealth() / entity.getMaxHealth()));
		float shown = Smooth.toward("target", health);
		Smooth.round(g, x, y, 110, 26, 7, 0xB0141228);
		g.drawString(mc.font, mc.font.plainSubstrByWidth(entity.getName().getString(), 72), x + 6, y + 5, WHITE, true);
		String hp = String.format("%.1f", entity.getHealth());
		g.drawString(mc.font, hp, x + 104 - mc.font.width(hp), y + 5, GOLD, true);
		Smooth.round(g, x + 6, y + 17, 98, 4, 2, 0xFF3A3460);
		int filled = Math.round(98 * shown);
		if (filled > 0) Smooth.round(g, x + 6, y + 17, filled, 4, 2, Smooth.mix(0xFFE0405A, 0xFF5CD68A, shown));
	}

	private static void items(GuiGraphics g, Minecraft mc, int x, int y) {
		Item[] wanted = {Items.TOTEM_OF_UNDYING, Items.GOLDEN_APPLE, Items.ENDER_PEARL, Items.ARROW};
		var inventory = mc.player.getInventory();
		for (Item item : wanted) {
			int count = 0;
			for (int i = 0; i < inventory.getContainerSize(); i++) {
				ItemStack stack = inventory.getItem(i);
				if (stack.is(item)) count += stack.getCount();
			}
			if (count == 0) continue;
			g.renderItem(new ItemStack(item), x, y);
			g.drawString(mc.font, "x" + count, x + 18, y + 5, WHITE, true);
			y += 18;
		}
	}

	private static void info(GuiGraphics g, Minecraft mc, int x, int y) {
		if (Feature.INFO.enabled) {
			PlayerInfo info = mc.getConnection() == null ? null : mc.getConnection().getPlayerInfo(mc.player.getUUID());
			y = line(g, "FPS: " + mc.getFps() + "  Ping: " + (info == null ? 0 : info.getLatency()) + " ms", x, y);
		}
		if (Feature.COORDS.enabled) {
			y = line(g, "XYZ: " + mc.player.getBlockX() + " " + mc.player.getBlockY() + " " + mc.player.getBlockZ(), x, y);
		}
		if (Feature.MEMORY.enabled) {
			Runtime r = Runtime.getRuntime();
			y = line(g, "Memory: " + (r.totalMemory() - r.freeMemory()) / 1048576 + " / " + r.maxMemory() / 1048576 + " MB", x, y);
		}
		if (Feature.CLOCK.enabled) y = line(g, "Time: " + LocalTime.now().format(CLOCK), x, y);
		if (Feature.SESSION.enabled) {
			long seconds = (System.currentTimeMillis() - START) / 1000;
			y = line(g, String.format("Session: %d:%02d:%02d", seconds / 3600, seconds / 60 % 60, seconds % 60), x, y);
		}
		if (Feature.SERVER.enabled) {
			y = line(g, mc.getCurrentServer() == null ? "Singleplayer" : mc.getCurrentServer().ip, x, y);
		}
		if (Feature.DAY.enabled) y = line(g, "Day " + mc.level.getDayTime() / 24000, x, y);
		if (Feature.SPEED.enabled) {
			double speed = Math.hypot(mc.player.getX() - mc.player.xo, mc.player.getZ() - mc.player.zo) * 20;
			y = line(g, String.format("Speed: %.1f b/s", speed), x, y);
		}
		BlockPos pos = mc.player.blockPosition();
		if (Feature.BIOME.enabled) {
			y = line(g, "Biome: " + mc.level.getBiome(pos).unwrapKey()
					.map(key -> key.identifier().getPath().replace('_', ' ')).orElse("unknown"), x, y);
		}
		if (Feature.LIGHT.enabled) y = line(g, "Block light: " + mc.level.getBrightness(LightLayer.BLOCK, pos), x, y);
		if (Feature.ANGLE.enabled) {
			y = line(g, String.format("Yaw %.1f  Pitch %.1f", Mth.wrapDegrees(mc.player.getYRot()), mc.player.getXRot()), x, y);
		}
		if (Feature.ENTITIES.enabled) {
			int count = 0;
			for (var ignored : mc.level.entitiesForRendering()) count++;
			y = line(g, "Entities: " + count, x, y);
		}
		ItemStack held = mc.player.getMainHandItem();
		if (Feature.HELD.enabled && !held.isEmpty()) {
			y = line(g, held.getHoverName().getString() + " x" + held.getCount(), x, y);
		}
		if (Feature.REACH.enabled && Combat.reach() > 0) y = line(g, String.format("Reach: %.2f", Combat.reach()), x, y);
		if (Feature.DEATH.enabled && SaturnClient.lastDeath != null) line(g, "Died at " + SaturnClient.lastDeath, x, y);
	}

	/** A gap crosshair with a gold centre dot and two purple ring tips, all outlined. */
	static void crosshair(GuiGraphics g) {
		int x = g.guiWidth() / 2;
		int y = g.guiHeight() / 2;
		// left, top, width, height, colour
		int[][] parts = {
				{0, -5, 1, 3, WHITE}, {0, 3, 1, 3, WHITE}, {-5, 0, 3, 1, WHITE}, {3, 0, 3, 1, WHITE},
				{0, 0, 1, 1, GOLD},
				{3, -3, 1, 1, PURPLE}, {4, -4, 1, 1, PURPLE}, {-3, 3, 1, 1, PURPLE}, {-4, 4, 1, 1, PURPLE}
		};
		// Outlines go first so that they never cover another part.
		for (int[] p : parts) {
			g.fill(x + p[0] - 1, y + p[1] - 1, x + p[0] + p[2] + 1, y + p[1] + p[3] + 1, 0xA0000000);
		}
		for (int[] p : parts) {
			g.fill(x + p[0], y + p[1], x + p[0] + p[2], y + p[1] + p[3], p[4]);
		}
	}

	private static int line(GuiGraphics g, String text, int x, int y) {
		var font = Minecraft.getInstance().font;
		if (Config.hudBackground) {
			Smooth.round(g, x, y, 6 + font.width(text), 10, 3, 0x90141228);
			g.fill(x, y + 2, x + 1, y + 8, Theme.accent.color);
		}
		g.drawString(font, text, x + 3, y + 1, WHITE, true);
		return y + 10;
	}

	private static void key(GuiGraphics g, KeyMapping key, String label, int x, int y, int width) {
		float press = Smooth.toward("key:" + key.getName(), key.isDown() ? 1 : 0);
		Smooth.round(g, x, y, width, 20, 4, Smooth.mix(0xA0141228, Theme.accent.color & 0x00FFFFFF | 0xC0000000, press));
		g.drawCenteredString(Minecraft.getInstance().font, label, x + width / 2, y + 6, WHITE);
	}
}
