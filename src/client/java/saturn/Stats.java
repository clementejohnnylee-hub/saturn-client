package saturn;

import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayDeque;

/** Values that have to be tracked over time. */
public final class Stats {
	@SuppressWarnings("unchecked")
	private static final ArrayDeque<Long>[] CLICKS = new ArrayDeque[] {new ArrayDeque<Long>(), new ArrayDeque<Long>()};
	private static Vec3 lastPos;
	private static double speed;
	private static double reach = -1;
	private static int combo;
	private static Entity target;
	private static int pendingTicks;
	private static int idleTicks;
	private static int lastHurtTime;

	/** 0 is attack, 1 is use. */
	public static void click(int button) {
		CLICKS[button].add(System.currentTimeMillis());
		trim(CLICKS[button]);
	}

	public static int cps(int button) {
		trim(CLICKS[button]);
		return CLICKS[button].size();
	}

	private static void trim(ArrayDeque<Long> times) {
		long now = System.currentTimeMillis();
		while (!times.isEmpty() && now - times.peek() > 1000) times.poll();
	}

	private static long lastHit;
	private static String lastDeath = "-";

	static String lastDeath() {
		return lastDeath;
	}

	static long sinceHit() {
		return System.currentTimeMillis() - lastHit;
	}

	static void attack(Entity entity) {
		var player = Minecraft.getInstance().player;
		if (player == null || !(entity instanceof LivingEntity)) return;
		Vec3 eye = player.getEyePosition();
		var box = entity.getBoundingBox();
		double dx = Math.max(Math.max(box.minX - eye.x, 0), eye.x - box.maxX);
		double dy = Math.max(Math.max(box.minY - eye.y, 0), eye.y - box.maxY);
		double dz = Math.max(Math.max(box.minZ - eye.z, 0), eye.z - box.maxZ);
		reach = Math.sqrt(dx * dx + dy * dy + dz * dz);
		target = entity;
		pendingTicks = 10;
		lastHit = System.currentTimeMillis();
		if (Modules.SPARKS.enabled && Minecraft.getInstance().level != null) {
			for (int i = 0; i < 8; i++) {
				Minecraft.getInstance().level.addParticle(ParticleTypes.ENCHANTED_HIT, entity.getX(), entity.getY(0.6), entity.getZ(),
						(Math.random() - 0.5) * 0.8, Math.random() * 0.4, (Math.random() - 0.5) * 0.8);
			}
		}
	}

	static void tick(Minecraft mc) {
		var player = mc.player;
		if (player == null) {
			lastPos = null;
			target = null;
			combo = 0;
			reach = -1;
			return;
		}
		Vec3 pos = player.position();
		if (player.isDeadOrDying()) lastDeath = player.getBlockX() + " " + player.getBlockY() + " " + player.getBlockZ();
		if (Modules.TRAIL.enabled && mc.level != null && player.tickCount % 3 == 0 && lastPos != null && lastPos.distanceToSqr(pos) > 0.001) {
			mc.level.addParticle(ParticleTypes.END_ROD, pos.x, pos.y + 0.1, pos.z, 0, 0.01, 0);
		}
		if (lastPos != null) speed = Math.hypot(pos.x - lastPos.x, pos.z - lastPos.z) * 20;
		lastPos = pos;
		// A hit counts once the target actually shows damage.
		if (target != null) {
			if (target instanceof LivingEntity living && living.hurtTime > 0) {
				combo++;
				idleTicks = 0;
				target = null;
			} else if (--pendingTicks <= 0) {
				target = null;
			}
		}
		if ((player.hurtTime > 0 && lastHurtTime == 0) || ++idleTicks > 60) combo = 0;
		lastHurtTime = player.hurtTime;
	}

	static double speed() {
		return speed;
	}

	static double reach() {
		return reach;
	}

	static int combo() {
		return combo;
	}
}
