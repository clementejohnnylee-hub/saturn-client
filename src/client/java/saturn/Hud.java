package saturn;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayDeque;

final class Hud {
	private static final int WHITE = 0xFFFFFFFF;
	private static final int GOLD = 0xFFE8C476;
	private static final Clicks LEFT = new Clicks();
	private static final Clicks RIGHT = new Clicks();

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

		int y = 4;
		if (Feature.INFO.enabled) {
			PlayerInfo info = mc.getConnection() == null ? null : mc.getConnection().getPlayerInfo(mc.player.getUUID());
			int ping = info == null ? 0 : info.getLatency();
			y = line(g, "FPS: " + mc.getFps() + "  Ping: " + ping + " ms", y);
			y = line(g, "XYZ: " + mc.player.getBlockX() + " " + mc.player.getBlockY() + " " + mc.player.getBlockZ(), y);
		}
		if (Feature.KEYSTROKES.enabled) {
			int top = y + 4;
			key(g, mc.options.keyUp, "W", 26, top, 20);
			key(g, mc.options.keyLeft, "A", 4, top + 22, 20);
			key(g, mc.options.keyDown, "S", 26, top + 22, 20);
			key(g, mc.options.keyRight, "D", 48, top + 22, 20);
			key(g, mc.options.keyAttack, left + " CPS", 4, top + 44, 31);
			key(g, mc.options.keyUse, right + " CPS", 37, top + 44, 31);
			key(g, mc.options.keyJump, "SPACE", 4, top + 66, 64);
			y = top + 90;
		}
		if (Feature.POTIONS.enabled) {
			for (MobEffectInstance effect : mc.player.getActiveEffects()) {
				if (SaturnClient.isFullbrightEffect(effect)) continue;
				String name = effect.getEffect().value().getDisplayName().getString();
				String time = effect.isInfiniteDuration() ? "--"
						: String.format("%d:%02d", effect.getDuration() / 1200, effect.getDuration() / 20 % 60);
				y = line(g, name + " " + (effect.getAmplifier() + 1) + "  " + time, y);
			}
		}
		if (Feature.ARMOR.enabled) {
			EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.MAINHAND};
			int x = g.guiWidth() - 20;
			int itemY = g.guiHeight() / 2 - 45;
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

	/** A dot with a tilted ring, like Saturn. */
	static void crosshair(GuiGraphics g) {
		int x = g.guiWidth() / 2;
		int y = g.guiHeight() / 2;
		g.fill(x - 1, y - 1, x + 1, y + 1, WHITE);
		for (int i = -5; i <= 4; i++) {
			int dy = Math.floorDiv(-i, 3);
			if (i < -2 || i > 1) g.fill(x + i, y + dy, x + i + 1, y + dy + 1, GOLD);
		}
	}

	private static int line(GuiGraphics g, String text, int y) {
		var font = Minecraft.getInstance().font;
		g.fill(2, y - 1, 8 + font.width(text), y + 9, 0x90141228);
		g.fill(2, y - 1, 3, y + 9, GOLD);
		g.drawString(font, text, 5, y, WHITE, true);
		return y + 10;
	}

	private static void key(GuiGraphics g, KeyMapping key, String label, int x, int y, int width) {
		g.fill(x, y, x + width, y + 20, key.isDown() ? 0xC0E8C476 : 0xA0141228);
		g.drawCenteredString(Minecraft.getInstance().font, label, x + width / 2, y + 6, WHITE);
	}
}
