package saturn;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelTargetBundle;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.resources.Identifier;

/** Picks the screen effect for the chosen strength. */
public final class MotionBlur {
	private static final String[] LEVELS = {"low", "medium", "high"};

	/** The effect to run over the world this frame, or null when it is off or could not load. */
	public static PostChain chain() {
		if (!Modules.MOTION_BLUR.enabled) return null;
		String level = LEVELS[Math.floorMod(Modules.MOTION_BLUR.get("strength").index(), LEVELS.length)];
		return Minecraft.getInstance().getShaderManager()
				.getPostChain(Identifier.fromNamespaceAndPath("saturn", "motion_blur_" + level), LevelTargetBundle.MAIN_TARGETS);
	}
}
