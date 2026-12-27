package saturn;

import net.minecraft.client.model.player.PlayerModel;

/** Short arm and head animations, seen on your own screen in third person. */
public final class Emotes {
	public static final String[] NAMES = {"wave", "dance", "cheer"};
	private static int playing = -1;
	private static long started;

	public static boolean play(String name) {
		for (int i = 0; i < NAMES.length; i++) {
			if (!NAMES[i].equals(name)) continue;
			playing = i;
			started = System.currentTimeMillis();
			return true;
		}
		playing = -1;
		return name.equals("stop");
	}

	public static void apply(PlayerModel model) {
		if (playing < 0) return;
		long ms = System.currentTimeMillis() - started;
		if (ms > 6000) {
			playing = -1;
			return;
		}
		float t = ms / 1000f;
		float beat = (float) Math.sin(t * 9);
		switch (playing) {
			case 0 -> {
				model.rightArm.xRot = 0;
				model.rightArm.zRot = 2.5f + beat * 0.4f;
			}
			case 1 -> {
				model.rightArm.xRot = -1.4f + beat;
				model.leftArm.xRot = -1.4f - beat;
				model.head.zRot = beat * 0.2f;
				model.rightLeg.zRot = Math.max(0, beat) * 0.35f;
				model.leftLeg.zRot = Math.min(0, beat) * 0.35f;
			}
			default -> {
				model.rightArm.xRot = model.leftArm.xRot = -2.9f + beat * 0.25f;
				model.rightArm.zRot = 0.3f;
				model.leftArm.zRot = -0.3f;
			}
		}
	}

	private Emotes() {
	}
}
