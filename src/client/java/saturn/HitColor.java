package saturn;

import net.minecraft.client.Minecraft;
import saturn.mixin.OverlayAccessor;

/** Repaints the hurt half of the game's overlay texture. */
final class HitColor {
	/** The game's own red, at the strength it uses. */
	private static final int VANILLA = 0xB2FF0000;
	private static int painted = VANILLA;

	static void update(Minecraft mc) {
		int wanted = Modules.HIT_COLOR.enabled ? 0xB2000000 | Modules.HIT_COLOR.get("color").argb() & 0xFFFFFF : VANILLA;
		if (wanted == painted) return;
		var texture = ((OverlayAccessor) mc.gameRenderer.overlayTexture()).saturn$texture();
		var pixels = texture.getPixels();
		if (pixels == null) return;
		for (int y = 0; y < 8; y++) {
			for (int x = 0; x < 16; x++) pixels.setPixel(x, y, wanted);
		}
		texture.upload();
		painted = wanted;
	}

	private HitColor() {
	}
}
