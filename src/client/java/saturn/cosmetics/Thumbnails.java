package saturn.cosmetics;

import net.minecraft.resources.Identifier;
import saturn.Ui;

import java.util.HashMap;
import java.util.Map;

/** Pictures of the models for the menu, drawn once by a small software renderer. */
public final class Thumbnails {
	private static final Map<String, Identifier> CACHE = new HashMap<>();

	public static Identifier of(Cosmetic c, int size) {
		int tint = Math.min(Wardrobe.tintIndex(c), Wardrobe.COLOR_NAMES.length - 2);
		String key = "thumb-" + c.id + "-" + tint + "-" + size;
		Identifier cached = CACHE.get(key);
		if (cached != null) return cached;
		int color = Wardrobe.tintIndex(c) == Wardrobe.COLOR_NAMES.length - 1 ? c.color : Wardrobe.color(c);
		int[] pixels = c.isCape() ? cape(c, color, size) : model(c, color, size);
		Identifier id = Ui.image(key, size, size, 1, (x, y) -> pixels[(int) x + (int) y * size]);
		CACHE.put(key, id);
		return id;
	}

	private static int[] cape(Cosmetic c, int color, int size) {
		int[] out = new int[size * size];
		double h = size * 0.92, w = h * 10 / 16, left = (size - w) / 2, top = (size - h) / 2;
		for (int x = 0; x < size; x++) {
			for (int y = 0; y < size; y++) {
				double u = (x + 0.5 - left) / w, v = (y + 0.5 - top) / h;
				if (u >= 0 && u < 1 && v >= 0 && v < 1) out[x + y * size] = CapeArt.pixel(c.id, color, 1 + u * 10, 1 + v * 16, 0.3);
			}
		}
		return out;
	}

	private static int[] model(Cosmetic c, int color, int size) {
		Mesh mesh = new Mesh();
		// A grey mannequin part shows where the item sits.
		int grey = 0xFF4A4763;
		if (c.anchor == Cosmetic.Anchor.HEAD) mesh.box(-4, 0, -4, 8, 8, 8, grey);
		int own = mesh.quads().size();
		c.build(mesh, 0.55, color);

		// Back items are viewed from behind, everything else from the front.
		boolean behind = c.slot == Cosmetic.Slot.WINGS || c.slot == Cosmetic.Slot.BACK;
		double yaw = (behind ? Math.PI : 0) + 0.45, pitch = c.slot == Cosmetic.Slot.AURA ? 0.75 : 0.28;
		double cy = Math.cos(yaw), sy = Math.sin(yaw), cp = Math.cos(pitch), sp = Math.sin(pitch);
		int count = mesh.quads().size();
		double[][] pts = new double[count][12];
		double minX = 1e9, maxX = -1e9, minY = 1e9, maxY = -1e9;
		for (int i = 0; i < count; i++) {
			float[] p = mesh.quads().get(i).p;
			for (int k = 0; k < 4; k++) {
				double x = p[k * 3], y = p[k * 3 + 1], z = p[k * 3 + 2];
				double rx = x * cy + z * sy, rz = -x * sy + z * cy;
				double ry = y * cp + rz * sp, depth = rz * cp - y * sp;
				pts[i][k * 3] = -rx;
				pts[i][k * 3 + 1] = -ry;
				pts[i][k * 3 + 2] = depth;
				minX = Math.min(minX, -rx);
				maxX = Math.max(maxX, -rx);
				minY = Math.min(minY, -ry);
				maxY = Math.max(maxY, -ry);
			}
		}
		int s = size * 2;
		double scale = s * 0.92 / Math.max(1, Math.max(maxX - minX, maxY - minY));
		double ox = s / 2.0 - (minX + maxX) / 2 * scale, oy = s / 2.0 - (minY + maxY) / 2 * scale;
		int[] big = new int[s * s];
		double[] depth = new double[s * s];
		java.util.Arrays.fill(depth, 1e18);
		for (int i = 0; i < count; i++) {
			Mesh.Quad q = mesh.quads().get(i);
			double[] p = pts[i];
			double ax = p[6] - p[0], ay = p[7] - p[1], az = p[8] - p[2], bx = p[9] - p[3], by = p[10] - p[4], bz = p[11] - p[5];
			double nx = ay * bz - az * by, ny = az * bx - ax * bz, nz = ax * by - ay * bx;
			double len = Math.sqrt(nx * nx + ny * ny + nz * nz);
			double lit = q.glow || len < 1e-9 ? 1.05 : 0.62 + 0.38 * Math.abs((nx * 0.35 + ny * 0.55 + nz * 0.75) / len);
			int shaded = i < own ? Mesh.shade(q.color, lit * 0.95) : Mesh.shade(q.color, lit);
			for (int half = 0; half < 2; half++) {
				int b = half == 0 ? 1 : 2, d = half == 0 ? 2 : 3;
				triangle(big, depth, s, ox + p[0] * scale, oy + p[1] * scale, p[2], ox + p[b * 3] * scale, oy + p[b * 3 + 1] * scale, p[b * 3 + 2],
						ox + p[d * 3] * scale, oy + p[d * 3 + 1] * scale, p[d * 3 + 2], shaded);
			}
		}
		int[] out = new int[size * size];
		for (int x = 0; x < size; x++) {
			for (int y = 0; y < size; y++) {
				int a = 0, r = 0, g = 0, bl = 0;
				for (int k = 0; k < 4; k++) {
					int v = big[(x * 2 + k % 2) + (y * 2 + k / 2) * s];
					if (v == 0) continue;
					a++;
					r += v >> 16 & 255;
					g += v >> 8 & 255;
					bl += v & 255;
				}
				if (a > 0) out[x + y * size] = a * 255 / 4 << 24 | r / a << 16 | g / a << 8 | bl / a;
			}
		}
		return out;
	}

	private static void triangle(int[] color, double[] depth, int s, double x0, double y0, double z0, double x1, double y1, double z1,
			double x2, double y2, double z2, int argb) {
		double area = (x1 - x0) * (y2 - y0) - (x2 - x0) * (y1 - y0);
		if (Math.abs(area) < 1e-9) return;
		int minX = Math.max(0, (int) Math.min(x0, Math.min(x1, x2))), maxX = Math.min(s - 1, (int) Math.max(x0, Math.max(x1, x2)));
		int minY = Math.max(0, (int) Math.min(y0, Math.min(y1, y2))), maxY = Math.min(s - 1, (int) Math.max(y0, Math.max(y1, y2)));
		for (int x = minX; x <= maxX; x++) {
			for (int y = minY; y <= maxY; y++) {
				double px = x + 0.5, py = y + 0.5;
				double a = ((x1 - px) * (y2 - py) - (x2 - px) * (y1 - py)) / area;
				double b = ((x2 - px) * (y0 - py) - (x0 - px) * (y2 - py)) / area;
				double c = 1 - a - b;
				if (a < 0 || b < 0 || c < 0) continue;
				double z = a * z0 + b * z1 + c * z2;
				if (z < depth[x + y * s]) {
					depth[x + y * s] = z;
					color[x + y * s] = argb;
				}
			}
		}
	}
}
