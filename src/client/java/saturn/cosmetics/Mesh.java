package saturn.cosmetics;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;

/**
 * Coloured 3D geometry in player pixels: x to the side, y up from the neck, z towards the back.
 * The head fills y 0..8, the body y -12..0 (z -2..2) and the feet are at y -24.
 */
public final class Mesh {
	public static final class Quad {
		public final float[] p = new float[12];
		public int color;
		public boolean glow;
	}

	private final List<Quad> quads = new ArrayList<>(256);
	private final List<Matrix4f> stack = new ArrayList<>();
	private Matrix4f matrix = new Matrix4f();
	private boolean glow;

	public List<Quad> quads() {
		return quads;
	}

	public Mesh push() {
		stack.add(new Matrix4f(matrix));
		return this;
	}

	public Mesh pop() {
		matrix = stack.remove(stack.size() - 1);
		return this;
	}

	public Mesh move(double x, double y, double z) {
		matrix.translate((float) x, (float) y, (float) z);
		return this;
	}

	public Mesh turnX(double radians) {
		matrix.rotateX((float) radians);
		return this;
	}

	public Mesh turnY(double radians) {
		matrix.rotateY((float) radians);
		return this;
	}

	public Mesh turnZ(double radians) {
		matrix.rotateZ((float) radians);
		return this;
	}

	public Mesh size(double s) {
		matrix.scale((float) s);
		return this;
	}

	/** Mirrors everything added afterwards; used to build the second wing or ear. */
	public Mesh mirror(int side) {
		matrix.scale(side, 1, 1);
		return this;
	}

	/** Shapes added while this is on ignore darkness. */
	public Mesh glow(boolean on) {
		glow = on;
		return this;
	}

	public Mesh quad(double[] a, double[] b, double[] c, double[] d, int color) {
		Quad q = new Quad();
		q.color = color;
		q.glow = glow;
		double[][] corners = {a, b, c, d};
		Vector3f v = new Vector3f();
		for (int i = 0; i < 4; i++) {
			matrix.transformPosition(v.set((float) corners[i][0], (float) corners[i][1], (float) corners[i][2]));
			q.p[i * 3] = v.x;
			q.p[i * 3 + 1] = v.y;
			q.p[i * 3 + 2] = v.z;
		}
		quads.add(q);
		return this;
	}

	public Mesh tri(double[] a, double[] b, double[] c, int color) {
		return quad(a, b, c, c, color);
	}

	public static double[] v(double x, double y, double z) {
		return new double[] {x, y, z};
	}

	public Mesh box(double x, double y, double z, double w, double h, double d, int color) {
		double X = x + w, Y = y + h, Z = z + d;
		quad(v(x, y, z), v(X, y, z), v(X, Y, z), v(x, Y, z), color);
		quad(v(X, y, Z), v(x, y, Z), v(x, Y, Z), v(X, Y, Z), color);
		quad(v(x, y, Z), v(x, y, z), v(x, Y, z), v(x, Y, Z), color);
		quad(v(X, y, z), v(X, y, Z), v(X, Y, Z), v(X, Y, z), color);
		quad(v(x, Y, z), v(X, Y, z), v(X, Y, Z), v(x, Y, Z), color);
		quad(v(x, y, Z), v(X, y, Z), v(X, y, z), v(x, y, z), color);
		return this;
	}

	/** A tapered square beam between two points, used for bones, blades and stems. */
	public Mesh limb(double[] from, double[] to, double start, double end, int color) {
		Vector3f dir = new Vector3f((float) (to[0] - from[0]), (float) (to[1] - from[1]), (float) (to[2] - from[2]));
		if (dir.lengthSquared() < 1.0e-6f) return this;
		dir.normalize();
		Vector3f side = Math.abs(dir.y) > 0.9f ? new Vector3f(1, 0, 0) : new Vector3f(0, 1, 0);
		Vector3f a = new Vector3f(dir).cross(side).normalize();
		Vector3f b = new Vector3f(dir).cross(a).normalize();
		double[][] near = new double[4][], far = new double[4][];
		int[][] signs = {{1, 1}, {-1, 1}, {-1, -1}, {1, -1}};
		for (int i = 0; i < 4; i++) {
			float s = signs[i][0], t = signs[i][1];
			near[i] = v(from[0] + (a.x * s + b.x * t) * start / 2, from[1] + (a.y * s + b.y * t) * start / 2, from[2] + (a.z * s + b.z * t) * start / 2);
			far[i] = v(to[0] + (a.x * s + b.x * t) * end / 2, to[1] + (a.y * s + b.y * t) * end / 2, to[2] + (a.z * s + b.z * t) * end / 2);
		}
		for (int i = 0; i < 4; i++) quad(near[i], near[(i + 1) % 4], far[(i + 1) % 4], far[i], color);
		quad(near[3], near[2], near[1], near[0], color);
		quad(far[0], far[1], far[2], far[3], color);
		return this;
	}

	/** A round band standing on the y axis, with different radii at the bottom and top (0 makes a cone). */
	public Mesh tube(double y0, double y1, double r0, double r1, int sides, int color) {
		for (int i = 0; i < sides; i++) {
			double a = Math.PI * 2 * i / sides, b = Math.PI * 2 * (i + 1) / sides;
			quad(v(Math.cos(a) * r0, y0, Math.sin(a) * r0), v(Math.cos(b) * r0, y0, Math.sin(b) * r0),
					v(Math.cos(b) * r1, y1, Math.sin(b) * r1), v(Math.cos(a) * r1, y1, Math.sin(a) * r1), color);
		}
		return this;
	}

	/** A flat ring in the horizontal plane. */
	public Mesh ring(double y, double inner, double outer, int sides, int color) {
		return tube(y, y, inner, outer, sides, color);
	}

	public Mesh torus(double radius, double thickness, int sides, int color) {
		tube(-thickness / 2, 0, radius, radius + thickness / 2, sides, color);
		tube(0, thickness / 2, radius + thickness / 2, radius, sides, color);
		tube(thickness / 2, 0, radius, radius - thickness / 2, sides, color);
		return tube(0, -thickness / 2, radius - thickness / 2, radius, sides, color);
	}

	public Mesh sphere(double x, double y, double z, double r, int color) {
		push().move(x, y, z);
		int rings = 6, sides = 10;
		for (int i = 0; i < rings; i++) {
			double a = Math.PI * i / rings - Math.PI / 2, b = Math.PI * (i + 1) / rings - Math.PI / 2;
			tube(Math.sin(a) * r, Math.sin(b) * r, Math.cos(a) * r, Math.cos(b) * r, sides, color);
		}
		return pop();
	}

	/** A diamond-shaped crystal. */
	public Mesh gem(double x, double y, double z, double r, double h, int color) {
		push().move(x, y, z);
		tube(-h / 2, 0, 0, r, 4, color);
		tube(0, h / 2, r, 0, 4, color);
		return pop();
	}

	/** A flat shape in the x/y plane, filled as a fan around its first point. */
	public Mesh fan(double z, int color, double... xy) {
		for (int i = 2; i + 3 < xy.length; i += 2) {
			tri(v(xy[0], xy[1], z), v(xy[i], xy[i + 1], z), v(xy[i + 2], xy[i + 3], z), color);
		}
		return this;
	}

	public static int shade(int color, double factor) {
		int r = (int) Math.min(255, (color >> 16 & 255) * factor);
		int g = (int) Math.min(255, (color >> 8 & 255) * factor);
		int b = (int) Math.min(255, (color & 255) * factor);
		return color & 0xFF000000 | r << 16 | g << 8 | b;
	}
}
