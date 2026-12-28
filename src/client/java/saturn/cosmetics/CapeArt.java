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
			case "cape_hole_white", "cape_hole_ember" -> {
				// A tilted disc of light round a dark centre, with the far side bent over the top.
				double u = dx * 0.966 + dy * 0.259, v = dy * 0.966 - dx * 0.259;
				double disc = Math.hypot(u / 4.6, v / 1.05);
				if (disc < 1 && disc > 0.42 && (v > 0 || d > 2.3)) return Ui.mix(c, 0xFFFFFFFF, (float) Math.max(0, 1 - disc));
				if (d < 1.55) return 0xFF000000;
				if (d < 2.15 || v < 0 && d > 2.7 && d < 3.05) return c;
				return speck(x, y, 29) ? 0xFF6E6E7A : 0xFF08080C;
			}
			case "cape_frame" -> {
				double edge = Math.min(Math.min(lx, 10 - lx), Math.min(ly, 16 - ly));
				if (edge > 0.8 && edge < 1.8) return c;
				double diamond = Math.abs(dx) + Math.abs(dy) * 0.7;
				if (diamond < 1.2 || diamond > 2.3 && diamond < 3.1) return c;
				return 0xFF0D0608;
			}
			case "cape_glitch" -> {
				// Torn coloured slices that jump from frame to frame.
				int row = (int) Math.floor(y * 2), jump = (int) Math.floor(phase * 8);
				int seed = Math.floorMod(row * 73 + jump * 31 + row * row * 7, 23);
				double start = Math.floorMod(row * 5 + jump * 3, 7);
				boolean slice = seed < 9 && ly > 3 && ly < 13 && lx > start && lx < start + 2 + seed % 4;
				if (!slice) return 0xFF0A0A10;
				return seed % 3 == 0 ? c : seed % 3 == 1 ? 0xFF36F2D0 : 0xFFF4F4FF;
			}
			case "cape_void" -> {
				int hash = Math.floorMod((int) (x * 2) * 374761 + (int) (y * 2) * 668265 + (int) (x * 2) * (int) (y * 2) * 97, 101);
				if (hash < 4) return c;
				if (hash < 7) return 0xFF4FBFA8;
				if (hash == 7) return 0xFFE9E2FF;
				return Ui.mix(0xFF05040A, 0xFF120B20, (float) (0.5 + 0.5 * Math.sin(x * 1.1 + y * 0.7)));
			}
			case "cape_burgundy" -> {
				// The ragged red saltire on white.
				for (int side = -1; side <= 1; side += 2) {
					double ax = lx - 5, ay = ly - 8;
					double along = (ax * 10 * side + ay * 16) / 18.87, off = (ax * 16 - ay * 10 * side) / 18.87;
					double knot = Math.floorMod((int) Math.floor(along / 1.4), 2) == 0 ? 1.25 : 0.75;
					if (Math.abs(off) < knot) return c;
				}
				return 0xFFF4F1E8;
			}
			case "cape_spain" -> {
				return lx < 2.5 || lx >= 7.5 ? c : 0xFFF5C518;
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
