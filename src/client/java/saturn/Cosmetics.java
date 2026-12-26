package saturn;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.core.ClientAsset;
import net.minecraft.resources.Identifier;

/** Capes drawn in code. Only you can see them. */
public final class Cosmetics {
	public static final String[] NAMES = {"None", "Saturn", "Nebula", "Sunset", "Emerald", "Midnight"};
	private static final ClientAsset.ResourceTexture[] TEXTURES = new ClientAsset.ResourceTexture[NAMES.length];
	private static int selected;

	public static int selected() {
		return selected;
	}

	public static void select(int i) {
		selected = Math.floorMod(i, NAMES.length);
	}

	public static ClientAsset.ResourceTexture cape() {
		if (selected == 0) return null;
		if (TEXTURES[selected] == null) {
			NativeImage image = new NativeImage(64, 32, false);
			for (int x = 0; x < 64; x++) {
				for (int y = 0; y < 32; y++) image.setPixel(x, y, pixel(selected, x, y));
			}
			Identifier id = Identifier.fromNamespaceAndPath("saturn", "cape/" + selected);
			String name = NAMES[selected];
			Minecraft.getInstance().getTextureManager().register(id, new DynamicTexture(() -> "Saturn cape " + name, image));
			TEXTURES[selected] = new ClientAsset.ResourceTexture(id, id);
		}
		return TEXTURES[selected];
	}

	/** Colour of a cape texel; the visible back of the cape is x 1..10, y 1..16. */
	public static int pixel(int cape, int x, int y) {
		int lx = x >= 12 && x < 22 ? x - 12 : x - 1;
		int ly = y - 1;
		switch (cape) {
			case 1 -> {
				double dx = lx - 4.5, dy = ly - 7;
				double tilted = dy + dx * 0.4;
				if (dx * dx + dy * dy <= 8) return 0xFFE8C476;
				if (Math.abs(tilted) < 1 && Math.abs(dx) <= 5) return 0xFFF7E7B8;
				return 0xFF15152A;
			}
			case 2 -> {
				return (x * 31 + y * 17) % 23 == 0 ? 0xFFFFFFFF : blend(0xFF2B1055, 0xFF7597DE, y / 31f);
			}
			case 3 -> {
				return blend(0xFFFF512F, 0xFF5B247A, y / 17f);
			}
			case 4 -> {
				return Math.floorMod(lx + ly, 6) < 3 ? 0xFF0F9B6C : 0xFF0B6E4F;
			}
			default -> {
				return lx == 0 || lx == 9 || ly == 0 || ly == 15 ? 0xFF5599FF : 0xFF0B0B14;
			}
		}
	}

	private static int blend(int a, int b, float t) {
		t = Math.max(0, Math.min(1, t));
		int out = 0xFF000000;
		for (int shift = 0; shift <= 16; shift += 8) {
			int ca = (a >> shift) & 255, cb = (b >> shift) & 255;
			out |= (int) (ca + (cb - ca) * t) << shift;
		}
		return out;
	}
}
