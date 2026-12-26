package saturn;

import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;

/** Counts attacks on living things until you are hurt or stop for three seconds. */
final class Combat {
	private static int hits;
	private static long lastHit;

	static void register() {
		AttackEntityCallback.EVENT.register((player, level, hand, entity, hit) -> {
			if (level.isClientSide() && player == Minecraft.getInstance().player && entity instanceof LivingEntity) {
				long now = System.currentTimeMillis();
				hits = now - lastHit > 3000 ? 1 : hits + 1;
				lastHit = now;
			}
			return InteractionResult.PASS;
		});
	}

	static void tick(Minecraft mc) {
		if (mc.player != null && mc.player.hurtTime > 0) hits = 0;
	}

	static int combo() {
		return System.currentTimeMillis() - lastHit > 3000 ? 0 : hits;
	}
}
