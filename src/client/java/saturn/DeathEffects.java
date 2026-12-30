package saturn;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

/** Other ways for mobs and players to die, on your screen only. */
public final class DeathEffects {
	/** The game removes a body after this many ticks. */
	private static final float TICKS = 20;

	/** Moves the body for the chosen style. Called before the game turns it to face the right way. */
	public static void pose(PoseStack pose, float deathTime) {
		float t = Math.min(1, deathTime / TICKS);
		switch (Modules.DEATH_ANIMATION.get("style").index()) {
			case 0 -> {
				// Rises and turns, shrinking as it goes.
				pose.translate(0, t * t * 2.2f, 0);
				pose.mulPose(Axis.YP.rotationDegrees(t * 360));
				shrink(pose, 1 - t * 0.6f);
			}
			case 1 -> {
				pose.mulPose(Axis.YP.rotationDegrees(t * t * 1080));
				shrink(pose, 1 - t * 0.95f);
			}
			case 2 -> {
				// Sinks into the ground.
				pose.translate(0, -t * 2.2f, 0);
				pose.mulPose(Axis.ZP.rotationDegrees((float) Math.sin(deathTime * 1.4f) * 6));
			}
			default -> {
				// Thrown into a backwards flip.
				pose.translate(0, (float) Math.sin(t * Math.PI) * 1.2f + 0.6f * t, 0);
				pose.mulPose(Axis.XP.rotationDegrees(-450 * t));
				pose.translate(0, -0.6f * t, 0);
			}
		}
	}

	private static void shrink(PoseStack pose, float size) {
		pose.scale(size, size, size);
	}

	/** Adds the burst of particles on the tick something dies. */
	public static void tick(Minecraft mc) {
		if (mc.level == null || !Modules.DEATH_ANIMATION.enabled || !Modules.DEATH_ANIMATION.get("particles").on()) return;
		for (Entity entity : mc.level.entitiesForRendering()) {
			if (!(entity instanceof LivingEntity living) || living.deathTime != 1) continue;
			// Your own burst only makes sense when the camera is watching you.
			if (living == mc.player && !Modules.DEATH_ANIMATION.get("own").on()) continue;
			for (int i = 0; i < 16; i++) {
				mc.level.addParticle(i % 2 == 0 ? ParticleTypes.SOUL : ParticleTypes.END_ROD,
						living.getRandomX(0.8), living.getRandomY(), living.getRandomZ(0.8), 0, 0.05 + i * 0.004, 0);
			}
		}
	}
}
