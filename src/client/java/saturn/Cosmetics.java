package saturn;

import net.minecraft.core.ClientAsset;
import net.minecraft.resources.Identifier;

/** High resolution capes drawn in code. Only you can see them. */
public final class Cosmetics {
	public static final String[] NAMES = {"None", "Saturn", "Nebula", "Sunset", "Emerald", "Midnight", "Eclipse", "Titan"};
	/** Texture pixels per cape pixel. */
	public static final int DETAIL = 8;
	private static int selected;

	public static int selected() {
		return selected;
	}

	public static void select(int i) {
		selected = Math.floorMod(i, NAMES.length);
	}

	public static Identifier texture(int cape) {
		return Ui.image("cape" + cape, 64 * DETAIL, 32 * DETAIL, 2, (x, y) -> pixel(cape, x / DETAIL, y / DETAIL));
	}

	public static ClientAsset.ResourceTexture cape() {
		if (selected == 0) return null;
		Identifier id = texture(selected);
		return new ClientAsset.ResourceTexture(id, id);
	}

	/** Colour at a point of a 64 by 32 cape; the visible back is x 1 to 11, y 1 to 17. */
	private static int pixel(int cape, double x, double y) {
		double lx = x >= 12 && x < 22 ? x - 12 : x - 1;
		double ly = y - 1;
		double dx = lx - 5, dy = ly - 7;
		double d = Math.hypot(dx, dy);
		switch (cape) {
			case 1 -> {
				double tilted = Math.hypot(dx * 0.94 - dy * 0.342, (dx * 0.342 + dy * 0.94) * 3.2);
				if (tilted > 3.6 && tilted < 4.9 && (d > 2.6 || dx * 0.342 + dy * 0.94 > 0)) return 0xFFF7E7B8;
				if (d < 2.6) return Ui.mix(0xFFF8E3AE, 0xFFB08652, (float) (0.5 + 0.5 * Math.sin(dy * 2.4)));
				return Ui.mix(0xFF0B0B1E, 0xFF241A4A, (float) (ly / 16));
			}
			case 2 -> {
				int star = Math.floorMod((int) x * 31 + (int) y * 17, 13);
				if (star == 0 && Math.hypot(x % 1 - 0.5, y % 1 - 0.5) < 0.22) return 0xFFFFFFFF;
				double cloud = Math.sin(x * 0.7 + Math.sin(y * 0.5) * 2) * 0.5 + 0.5;
				return Ui.mix(Ui.mix(0xFF2B1055, 0xFF7597DE, (float) (y / 24)), 0xFFB0559E, (float) (cloud * 0.5));
			}
			case 3 -> {
				if (Math.hypot(dx, ly - 11) < 3 && ly < 11) return 0xFFFFD98A;
				return Ui.mix(0xFFFF512F, 0xFF5B247A, (float) (ly / 16));
			}
			case 4 -> {
				return Math.floorMod((int) Math.floor((lx + ly) / 3), 2) == 0 ? 0xFF0F9B6C : 0xFF0B6E4F;
			}
			case 5 -> {
				return Math.min(Math.min(lx, 10 - lx), Math.min(ly, 16 - ly)) < 1 ? 0xFF5599FF : 0xFF0B0B14;
			}
			case 6 -> {
				if (Math.hypot(dx - 1, dy - 0.6) < 2.8) return 0xFF07070F;
				if (d < 3.4) return 0xFFFFC46B;
				return Ui.mix(0x00000000 | 0xFF3A1E10, 0xFF07070F, (float) Math.min(1, (d - 3.4) / 4));
			}
			default -> {
				double ridge = 11 + Math.sin(lx * 1.3) + Math.sin(lx * 0.6 + 2);
				if (d < 1.6) return 0xFFFFF1D0;
				return ly > ridge ? 0xFF6B3A1C : Ui.mix(0xFFD9923F, 0xFFF0C070, (float) (ly / 12));
			}
		}
	}
}
