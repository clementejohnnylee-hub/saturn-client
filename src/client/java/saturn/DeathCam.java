package saturn;

import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;

/** When you die, steps the camera back to watch your body before the death screen shows. */
public final class DeathCam {
	private static final long WATCH_MILLIS = 2000;
	private static long died;
	/** The view to go back to after respawning, or null when the camera was left alone. */
	private static CameraType before;

	private static boolean wanted(Minecraft mc) {
		return Modules.DEATH_ANIMATION.enabled && Modules.DEATH_ANIMATION.get("own").on()
				&& mc.player != null && mc.player.isDeadOrDying();
	}

	/** True while the death screen should stay out of the way. */
	public static boolean watching() {
		if (!wanted(Minecraft.getInstance())) return false;
		return died == 0 || System.currentTimeMillis() - died < WATCH_MILLIS;
	}

	public static void tick(Minecraft mc) {
		if (wanted(mc)) {
			if (died == 0) {
				died = System.currentTimeMillis();
				before = mc.options.getCameraType();
				mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
			}
		} else if (died != 0) {
			died = 0;
			if (before != null) mc.options.setCameraType(before);
			before = null;
		}
	}
}
