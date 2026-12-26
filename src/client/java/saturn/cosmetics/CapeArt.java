package saturn.cosmetics;

import net.minecraft.resources.Identifier;
import saturn.Ui;

/** Cape textures painted in code. Animated capes are a short loop of frames made as they are needed. */
public final class CapeArt {
	/** Texture pixels per cape pixel for still and animated capes. */
	private static final int STILL = 8, MOVING = 4, FRAMES = 16;

	public static Identifier texture(Cosmetic cape, int color, double time) {
		boolean moving = cape.animated;
		int frame = moving ? (int) Math.floorMod((long) (time * 10), (long) FRAMES) : 0;
		int detail = moving ? MOVING : STILL;
		double phase = frame / (double) FRAMES;
		return Ui.image("cape-" + cape.id + "-" + color + "-" + frame, 64 * detail, 32 * detail, moving ? 1 : 2,
				(x, y) -> pixel(cape.id, color, x / detail, y / detail, phase));
	}

	/** Colour at a point of a 64 by 32 cape; the visible back is x 1 to 11, y 1 to 17. */
	static int pixel(String id, int c, double x, double y, double phase) {
		double lx = x >= 12 && x < 22 ? x - 12 : x - 1;
		double ly = y - 1;
		double dx = lx - 5, dy = ly - 7;
		double d = Math.hypot(dx, dy);
		double turn = phase * Math.PI * 2;
		switch (id) {
			case "cape_saturn" -> {
				double tilted = Math.hypot(dx * 0.94 - dy * 0.342, (dx * 0.342 + dy * 0.94) * 3.2);
				if (tilted > 3.6 && tilted < 4.9 && (d > 2.6 || dx * 0.342 + dy * 0.94 > 0)) return c;
				if (d < 2.6) return Ui.mix(0xFFF8E3AE, 0xFFB08652, (float) (0.5 + 0.5 * Math.sin(dy * 2.4)));
				return Ui.mix(0xFF0B0B1E, 0xFF241A4A, (float) (ly / 16));
			}
			case "cape_nebula" -> {
				if (speck(x, y, 13)) return 0xFFFFFFFF;
				double cloud = Math.sin(x * 0.7 + Math.sin(y * 0.5) * 2) * 0.5 + 0.5;
				return Ui.mix(Ui.mix(0xFF2B1055, c, (float) (y / 24)), 0xFFB0559E, (float) (cloud * 0.5));
			}
			case "cape_sunset" -> {
				if (Math.hypot(dx, ly - 11) < 3 && ly < 11) return 0xFFFFD98A;
				return Ui.mix(c, 0xFF5B247A, (float) (ly / 16));
			}
			case "cape_emerald" -> {
				return Math.floorMod((int) Math.floor((lx + ly) / 3), 2) == 0 ? c : Mesh.shade(c, 0.7);
			}
			case "cape_midnight" -> {
				return Math.min(Math.min(lx, 10 - lx), Math.min(ly, 16 - ly)) < 1 ? c : 0xFF0B0B14;
			}
			case "cape_eclipse" -> {
				if (Math.hypot(dx - 1, dy - 0.6) < 2.8) return 0xFF07070F;
				if (d < 3.4) return c;
				return Ui.mix(0xFF3A1E10, 0xFF07070F, (float) Math.min(1, (d - 3.4) / 4));
			}
			case "cape_titan" -> {
				double ridge = 11 + Math.sin(lx * 1.3) + Math.sin(lx * 0.6 + 2);
				if (d < 1.6) return 0xFFFFF1D0;
				return ly > ridge ? 0xFF6B3A1C : Ui.mix(c, 0xFFF0C070, (float) (ly / 12));
			}
			case "cape_galaxy" -> {
				double a = Math.atan2(dy, dx) + d * 0.55 - turn;
				double arm = Math.pow(0.5 + 0.5 * Math.cos(a * 2), 3) * Math.max(0, 1 - d / 9);
				if (speck(x, y, 11) && Math.sin(turn * 2 + x * 3 + y) > 0) return 0xFFFFFFFF;
				int sky = Ui.mix(0xFF080820, c, (float) arm);
				return Ui.mix(sky, 0xFFFFF4D8, (float) Math.max(0, 1 - d / 2.4));
			}
			case "cape_lava" -> {
				double n = Math.sin(x * 0.9 + Math.sin(y * 0.6 + turn) * 1.6) + Math.sin(y * 0.8 - turn + Math.cos(x * 0.5) * 2);
				float heat = (float) Math.max(0, 1 - Math.abs(n) * 1.2);
				return heat > 0.6 ? Ui.mix(c, 0xFFFFE27A, (heat - 0.6f) * 2.5f) : Ui.mix(0xFF1C0907, c, heat / 0.6f);
			}
			case "cape_aurora" -> {
				int out = Ui.mix(0xFF050B1A, 0xFF102040, (float) (ly / 16));
				for (int i = 0; i < 2; i++) {
					double wave = 5 + i * 4 + Math.sin(lx * 0.7 + turn + i * 2) * 2;
					double band = Math.max(0, 1 - Math.abs(ly - wave) / 3);
					out = Ui.mix(out, i == 0 ? c : 0xFF9D7BFF, (float) (band * (0.7 + 0.3 * Math.sin(lx * 3 + turn))));
				}
				return speck(x, y, 17) ? 0xFFFFFFFF : out;
			}
			default -> {
				// Digital rain.
				int column = (int) Math.floor(lx + 40);
				double head = ((phase + column * 0.37) % 1) * 24 - 4;
				double behind = head - ly;
				boolean cell = x % 1 > 0.18 && x % 1 < 0.82 && y % 1 > 0.18 && y % 1 < 0.82;
				if (!cell || behind < 0 || behind > 7) return 0xFF03100A;
				return behind < 1 ? 0xFFE8FFF0 : Ui.mix(0xFF03100A, c, (float) (1 - behind / 7));
			}
		}
	}

	private static boolean speck(double x, double y, int rarity) {
		return Math.floorMod((int) x * 31 + (int) y * 17, rarity) == 0 && Math.hypot(x % 1 - 0.5, y % 1 - 0.5) < 0.24;
	}
}
