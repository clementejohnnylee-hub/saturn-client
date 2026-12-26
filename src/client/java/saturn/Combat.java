package saturn;

import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;

/** Counts attacks on living things until you are hurt or stop for three seconds. */
final class Combat {
	private static int hits;
	private static long lastHit;
	private static double reach;

	static void register() {
		AttackEntityCallback.EVENT.register((player, level, hand, entity, hit) -> {
			if (level.isClientSide() && player == Minecraft.getInstance().player && entity instanceof LivingEntity) {
				long now = System.currentTimeMillis();
				hits = now - lastHit > 3000 ? 1 : hits + 1;
				lastHit = now;
				reach = player.getEyePosition().distanceTo(hit == null
						? entity.getBoundingBox().getCenter() : hit.getLocation());
				if (Feature.HIT_SPARKS.enabled) {
					for (int i = 0; i < 8; i++) {
						level.addParticle(ParticleTypes.ENCHANTED_HIT, entity.getX(), entity.getY(0.6), entity.getZ(),
								(Math.random() - 0.5) * 0.8, Math.random() * 0.4, (Math.random() - 0.5) * 0.8);
					}
				}
			}
			return InteractionResult.PASS;
		});
	}

	static void tick(Minecraft mc) {
		if (mc.player == null || mc.level == null) return;
		if (mc.player.hurtTime > 0) hits = 0;
		boolean moving = mc.player.getX() != mc.player.xo || mc.player.getZ() != mc.player.zo;
		if (Feature.TRAIL.enabled && moving && mc.player.tickCount % 3 == 0) {
			mc.level.addParticle(ParticleTypes.END_ROD, mc.player.getX(), mc.player.getY() + 0.1, mc.player.getZ(), 0, 0.01, 0);
		}
	}

	static double reach() {
		return System.currentTimeMillis() - lastHit > 3000 ? 0 : reach;
	}

	static long sinceHit() {
		return System.currentTimeMillis() - lastHit;
	}

	static int combo() {
		return System.currentTimeMillis() - lastHit > 3000 ? 0 : hits;
	}
}
