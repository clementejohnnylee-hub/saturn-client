package saturn;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.AttackIndicatorStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import saturn.gui.Icons;

import java.util.function.BooleanSupplier;

/**
 * A smooth Saturn hotbar, health, hunger, armor, air and experience bar in place of the pixel art.
 * The hotbar keeps the game's own size and slot positions, so touch launchers still hit the slots.
 */
final class SaturnBars {
	private static final int GOLD = 0xFFF2CE7E, PURPLE = 0xFF9D7BFF, SPACE = 0xE0130B2B;

	static void register() {
		replace(VanillaHudElements.HOTBAR, SaturnBars::hotbar, () -> !player().isSpectator());
		replace(VanillaHudElements.HEALTH_BAR, SaturnBars::health, () -> true);
		replace(VanillaHudElements.FOOD_BAR, SaturnBars::food, () -> true);
		replace(VanillaHudElements.ARMOR_BAR, SaturnBars::armor, () -> true);
		replace(VanillaHudElements.AIR_BAR, SaturnBars::air, () -> true);
		// The jump bar and the locator bar stay as the game draws them.
		replace(VanillaHudElements.INFO_BAR, SaturnBars::experience,
				() -> player().jumpableVehicle() == null && !player().connection.getWaypointManager().hasWaypoints());
		replace(VanillaHudElements.EXPERIENCE_LEVEL, SaturnBars::level, () -> true);
	}

	private interface Bar {
		void draw(GuiGraphics g, LocalPlayer player);
	}

	private static void replace(Identifier id, Bar bar, BooleanSupplier when) {
		HudElementRegistry.replaceElement(id, vanilla -> (graphics, delta) -> {
			Minecraft mc = Minecraft.getInstance();
			if (Modules.BARS.enabled && mc.player != null && mc.gameMode != null && when.getAsBoolean()) bar.draw(graphics, mc.player);
			else vanilla.render(graphics, delta);
		});
	}

	private static LocalPlayer player() {
		return Minecraft.getInstance().player;
	}

	private static boolean survival() {
		return Minecraft.getInstance().gameMode.canHurtPlayer();
	}

	private static void hotbar(GuiGraphics g, LocalPlayer player) {
		int left = g.guiWidth() / 2 - 91, top = g.guiHeight() - 23;
		Ui.round(g, left, top, 182, 22, 7, SPACE);
		Ui.ring(g, left, top, 182, 22, 7, 0x909D7BFF);
		Ui.round(g, left + 56, top, 70, 1, 0.5f, GOLD);
		var inventory = player.getInventory();
		for (int i = 0; i < 9; i++) Ui.round(g, left + 2 + i * 20, top + 2, 18, 18, 5, 0x22FFFFFF);
		// The gold frame glides to the chosen slot.
		float at = Ui.toward("slot", inventory.getSelectedSlot());
		float x = left + 1 + at * 20;
		Ui.round(g, x, top + 1, 20, 20, 6, 0x50F2CE7E);
		Ui.ring(g, x, top + 1, 20, 20, 6, GOLD);
		Ui.dot(g, x + 10, top - 0.5f, 1.6f, GOLD);
		for (int i = 0; i < 9; i++) slot(g, player, inventory.getItem(i), left + 3 + i * 20, top + 3);

		ItemStack off = player.getOffhandItem();
		boolean leftHanded = player.getMainArm() == HumanoidArm.LEFT;
		if (!off.isEmpty()) {
			int ox = leftHanded ? left + 188 : left - 28;
			Ui.round(g, ox, top, 22, 22, 7, SPACE);
			Ui.ring(g, ox, top, 22, 22, 7, 0x909D7BFF);
			slot(g, player, off, ox + 3, top + 3);
		}
		float strength = player.getAttackStrengthScale(0);
		if (strength < 1 && Minecraft.getInstance().options.attackIndicator().get() == AttackIndicatorStatus.HOTBAR) {
			int ax = leftHanded ? left - 8 : left + 186;
			Ui.round(g, ax, top + 2, 4, 18, 2, SPACE);
			Ui.round(g, ax, top + 20 - 18 * strength, 4, 18 * strength, 2, GOLD);
		}
	}

	private static void slot(GuiGraphics g, LocalPlayer player, ItemStack stack, int x, int y) {
		if (stack.isEmpty()) return;
		g.renderItem(stack, x, y);
		if (stack.isDamageableItem() && stack.isDamaged()) {
			float left = 1 - stack.getDamageValue() / (float) stack.getMaxDamage();
			Ui.round(g, x + 1, y + 14, 14, 2, 1, 0xE0000000);
			Ui.round(g, x + 1, y + 14, Math.max(2, 14 * left), 2, 1, Ui.mix(0xFFFF5C6C, 0xFF6BE69A, left));
		}
		float cooldown = player.getCooldowns().getCooldownPercent(stack, 0);
		if (cooldown > 0) Ui.round(g, x, y + 16 * (1 - cooldown), 16, 16 * cooldown, 3, 0x80FFFFFF);
		if (stack.getCount() > 1) {
			String count = String.valueOf(stack.getCount());
			small(g, count, x + 17 - Ui.width(count) * 0.8f, y + 9, 0.8f, 0xFFFFFFFF);
		}
	}

	private static void small(GuiGraphics g, String text, float x, float y, float scale, int color) {
		g.pose().pushMatrix();
		g.pose().translate(x, y);
		g.pose().scale(scale, scale);
		Ui.text(g, text, 0, 0, color, true);
		g.pose().popMatrix();
	}

	/** A rounded meter with an icon beside it and the number inside. */
	private static void meter(GuiGraphics g, int x, int y, float part, int from, int to, boolean rightToLeft, String text) {
		Ui.round(g, x, y, 68, 8, 4, SPACE);
		float fill = 68 * Math.max(0, Math.min(1, part));
		if (fill >= 1) {
			float start = rightToLeft ? x + 68 - fill : x;
			Ui.round(g, start, y, Math.max(8, fill) > 68 ? 68 : fill, 8, 4, from);
			Ui.round(g, start + 2, y + 1, Math.max(0, fill - 4), 2.5f, 1.25f, to);
		}
		Ui.ring(g, x, y, 68, 8, 4, 0x70FFFFFF);
		small(g, text, x + 34 - Ui.width(text) * 0.35f, y + 1, 0.7f, 0xFFFFFFFF);
	}

	private static void health(GuiGraphics g, LocalPlayer player) {
		int x = g.guiWidth() / 2 - 91, y = g.guiHeight() - 39;
		float health = player.getHealth(), max = player.getMaxHealth(), extra = player.getAbsorptionAmount();
		int from = 0xFFE63E62, shine = 0x70FFC2CF;
		if (player.hasEffect(MobEffects.WITHER)) from = 0xFF4A3B4F;
		else if (player.hasEffect(MobEffects.POISON)) from = 0xFF6FA83A;
		else if (player.isFullyFrozen()) from = 0xFF5FBFE8;
		// Flashes white when hit and pulses when low.
		if (player.hurtTime > 0) from = Ui.mix(from, 0xFFFFFFFF, player.hurtTime / 14f);
		else if (health <= 6) from = Ui.mix(from, 0xFFFF9AAE, (float) (0.5 + 0.5 * Math.sin(System.currentTimeMillis() / 150.0)));
		float shown = Ui.toward("health", health / max);
		Icons.draw(g, Icons.Icon.HEART, x + 5, y + 4, 10, from);
		String text = (int) Math.ceil(health) + (extra > 0 ? " +" + (int) Math.ceil(extra) : "");
		meter(g, x + 12, y, shown, from, shine, false, text);
		if (extra > 0) Ui.round(g, x + 14, y + 6, 64 * Math.min(1, extra / max), 1.5f, 0.75f, GOLD);
	}

	private static void food(GuiGraphics g, LocalPlayer player) {
		// A ridden animal's health takes this place.
		if (player.getVehicle() instanceof LivingEntity) return;
		int x = g.guiWidth() / 2 + 11, y = g.guiHeight() - 39;
		int food = player.getFoodData().getFoodLevel();
		int color = player.hasEffect(MobEffects.HUNGER) ? 0xFF8A9A3A : 0xFFE0913A;
		meter(g, x, y, Ui.toward("food", food / 20f), color, 0x70FFE2B0, true, String.valueOf(food));
		Icons.draw(g, Icons.Icon.FOOD, x + 75, y + 4, 10, color);
	}

	private static void armor(GuiGraphics g, LocalPlayer player) {
		int armor = player.getArmorValue();
		if (armor <= 0) return;
		int x = g.guiWidth() / 2 - 91, y = g.guiHeight() - 49;
		Icons.draw(g, Icons.Icon.SHIELD, x + 5, y + 4, 9, 0xFFC9D3EA);
		meter(g, x + 12, y, armor / 20f, 0xFF6F7FA8, 0x70E4ECFF, false, String.valueOf(armor));
	}

	private static void air(GuiGraphics g, LocalPlayer player) {
		int air = Math.max(0, player.getAirSupply());
		if (!player.isEyeInFluid(FluidTags.WATER) && air >= player.getMaxAirSupply()) return;
		int x = g.guiWidth() / 2 + 11, y = g.guiHeight() - 49;
		meter(g, x, y, air / (float) player.getMaxAirSupply(), 0xFF3FA9F5, 0x70CDEBFF, true, air / 20 + "s");
		Icons.draw(g, Icons.Icon.BUBBLE, x + 75, y + 4, 9, 0xFF8FD4FF);
	}

	private static void experience(GuiGraphics g, LocalPlayer player) {
		if (!Minecraft.getInstance().gameMode.hasExperience()) return;
		int left = g.guiWidth() / 2 - 91, y = g.guiHeight() - 28;
		float shown = Ui.toward("xp", player.experienceProgress);
		Ui.round(g, left, y, 182, 3, 1.5f, SPACE);
		if (shown > 0.01f) {
			float fill = Math.max(3, 182 * shown);
			Ui.round(g, left, y, fill, 3, 1.5f, PURPLE);
			// A little moon rides the end of the bar.
			Ui.dot(g, left + fill - 1, y + 1.5f, 2.2f, GOLD);
		}
	}

	private static void level(GuiGraphics g, LocalPlayer player) {
		if (!survival() || player.experienceLevel <= 0) return;
		String text = String.valueOf(player.experienceLevel);
		Ui.text(g, text, g.guiWidth() / 2 - Ui.width(text) / 2, g.guiHeight() - 39, GOLD, true);
	}

	private SaturnBars() {
	}
}
