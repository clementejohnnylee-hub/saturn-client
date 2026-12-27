package saturn.cosmetics;

import static saturn.cosmetics.Mesh.shade;
import static saturn.cosmetics.Mesh.v;

/** The original Saturn cosmetic models. t is time in seconds, c the chosen colour. */
final class Shapes {
	// ---- wings ----

	/** One feather hanging from a point, pointing along angle (radians, 0 = straight out). */
	private static void feather(Mesh m, double x, double y, double z, double angle, double length, double width, int color) {
		m.push().move(x, y, z).turnZ(angle);
		double w = width / 2;
		m.fan(0, color, 0, w * 0.6, length * 0.55, w, length * 0.86, w * 0.7, length, 0, length * 0.86, -w * 0.6, length * 0.45, -w, 0, -w * 0.6);
		m.fan(0.06, shade(color, 0.78), 0, 0.12, length * 0.85, 0.12, length * 0.85, -0.12, 0, -0.12);
		m.pop();
	}

	private static void shoulder(Mesh m, int side, double t, double speed, double reach) {
		m.mirror(side).move(1.2, -3, 2.4).turnY(-0.42 - Math.sin(t * speed) * reach);
	}

	static void seraph(Mesh m, double t, int c) {
		for (int side = -1; side <= 1; side += 2) {
			m.push();
			shoulder(m, side, t, 2.2, 0.28);
			double lift = Math.sin(t * 2.2 - 0.7) * 0.08;
			for (int i = 0; i < 9; i++) {
				double f = i / 8.0;
				double x = 2 + f * 13, y = 1 + Math.sin(f * 2.6) * 6;
				feather(m, x, y, 0.3 + i * 0.02, -1.55 + f * 1.25 + lift, 8 + f * 8, 3, shade(c, 0.86 + 0.02 * i));
			}
			for (int i = 0; i < 8; i++) {
				double f = i / 7.0;
				feather(m, 1.5 + f * 11, 1.6 + Math.sin(f * 2.6) * 5.8, -0.1 - i * 0.02, -1.4 + f * 0.9 + lift, 5 + f * 3.5, 2.8, c);
			}
			double[] last = v(0, 0, -0.3);
			for (int i = 1; i <= 6; i++) {
				double f = i / 6.0;
				double[] next = v(f * 15, 1.4 + Math.sin(f * 2.6) * 6.2, -0.3);
				m.limb(last, next, 2.2 - f, 2 - f, shade(c, 1.05));
				last = next;
			}
			m.pop();
		}
	}

	private static void membrane(Mesh m, double[] elbow, double[][] tips, int skin) {
		for (int i = 0; i + 1 < tips.length; i++) {
			double[] a = tips[i], b = tips[i + 1];
			// A dip between two fingers gives the scalloped edge.
			double[] mid = v((a[0] + b[0]) / 2 * 0.82 + elbow[0] * 0.18, (a[1] + b[1]) / 2 * 0.82 + elbow[1] * 0.18, (a[2] + b[2]) / 2);
			m.tri(elbow, a, mid, shade(skin, 1 - i * 0.07));
			m.tri(elbow, mid, b, shade(skin, 0.88 - i * 0.07));
		}
	}

	static void demon(Mesh m, double t, int c) {
		int bone = 0xFF2A1418;
		for (int side = -1; side <= 1; side += 2) {
			m.push();
			shoulder(m, side, t, 2.6, 0.34);
			double[] root = v(0, 0, 0), elbow = v(6, 7, 0.4);
			double[][] tips = {v(14, 11, 0.8), v(15, 0, 0.6), v(10, -7, 0.4), v(4, -9, 0.2), v(0, -5, 0)};
			membrane(m, elbow, tips, c);
			m.tri(root, elbow, tips[4], shade(c, 0.6));
			m.limb(root, elbow, 1.8, 1.4, bone);
			for (int i = 0; i < 4; i++) m.limb(elbow, tips[i], 1.1, 0.25, bone);
			m.limb(elbow, v(6.5, 11, 0.2), 0.9, 0, 0xFFE8D9C0);
			m.pop();
		}
	}

	static void dragon(Mesh m, double t, int c) {
		for (int side = -1; side <= 1; side += 2) {
			m.push();
			shoulder(m, side, t, 1.7, 0.36);
			double sway = Math.sin(t * 1.7 - 0.8) * 1.6;
			double[] root = v(0, 0, 0), elbow = v(7, 8, 0.6), wrist = v(13, 11 + sway * 0.4, 0.8);
			double[][] tips = {v(23, 12 + sway, 1.2), v(21, 1 + sway, 1), v(16, -6 + sway * 0.6, 0.8), v(9, -8, 0.5), v(1, -7, 0.2)};
			membrane(m, wrist, new double[][] {tips[0], tips[1], tips[2], tips[3]}, shade(c, 0.75));
			m.tri(wrist, tips[3], elbow, shade(c, 0.55));
			m.tri(elbow, tips[3], tips[4], shade(c, 0.62));
			m.tri(elbow, tips[4], root, shade(c, 0.5));
			m.limb(root, elbow, 2.8, 2.2, c).limb(elbow, wrist, 2.2, 1.7, c);
			for (int i = 0; i < 3; i++) m.limb(wrist, tips[i], 1.3, 0.3, shade(c, 1.15));
			m.limb(wrist, v(13.5, 16 + sway * 0.4, 0.4), 1.1, 0, 0xFFF0E6D2);
			for (int i = 1; i < 4; i++) {
				double f = i / 4.0;
				m.limb(v(7 * f, 8 * f + 1, 0.6 * f), v(7 * f - 0.8, 8 * f + 3.4, 0.6 * f), 0.9, 0, 0xFFF0E6D2);
			}
			m.pop();
		}
	}

	static void butterfly(Mesh m, double t, int c) {
		int edge = 0xFF14101C;
		for (int side = -1; side <= 1; side += 2) {
			m.push();
			m.mirror(side).move(0.6, -4, 2.6).turnY(-0.55 - Math.sin(t * 4.2) * 0.5);
			// Dark rims in the middle, colour on both faces so it shows from behind and in front.
			m.fan(0, edge, 0, 0, 2, 7, 7, 13, 13.5, 14, 16, 10, 14, 4, 8, 0.5, 0, 0);
			m.fan(0, edge, 0, -0.5, 9, -1, 12, -5, 10.5, -10.5, 6, -12, 2, -7, 0, -0.5);
			for (int face = -1; face <= 1; face += 2) {
				m.fan(face * 0.12, c, 0.8, 0.8, 3, 6.5, 7.4, 11.8, 12.8, 12.8, 14.8, 9.8, 13, 4.8, 8, 1.6);
				m.fan(face * 0.22, shade(c, 1.45), 1.2, 1.2, 4, 6, 8, 9, 11.5, 8, 10, 4, 6, 2);
				m.fan(face * 0.12, shade(c, 0.8), 0.8, -1.2, 8.4, -2, 10.6, -5.4, 9.4, -9.6, 6.2, -10.6, 2.8, -6.6);
				m.limb(v(0, 0, face * 0.25), v(12, 11, face * 0.25), 0.45, 0.15, edge).limb(v(0, 0, face * 0.25), v(9, -7, face * 0.25), 0.45, 0.15, edge);
			}
			double[][] dots = {{12.6, 11.4, 0.8}, {13.6, 7.8, 0.6}, {10.4, 12.6, 0.55}, {8.6, -7.6, 1.2}, {6, -9, 0.6}};
			for (double[] d : dots) m.sphere(d[0], d[1], 0, d[2], 0xFFFFF6E0);
			m.pop();
		}
	}

	static void clockwork(Mesh m, double t, int c) {
		int steel = 0xFF8C93A6, dark = 0xFF454B5C;
		for (int side = -1; side <= 1; side += 2) {
			m.push();
			shoulder(m, side, t, 1.9, 0.22);
			double[] a = v(0, 0, 0), b = v(6, 6, 0), d = v(14, 8, 0);
			m.limb(a, b, 1.8, 1.5, dark).limb(b, d, 1.5, 1, dark);
			for (int i = 0; i < 6; i++) {
				double f = i / 5.0;
				double x = 4 + f * 10, y = 4.5 + f * 3.4;
				double open = -1.5 + f * 1.05 + Math.sin(t * 1.9 - i * 0.25) * 0.07;
				m.push().move(x, y, 0.3 + i * 0.05).turnZ(open);
				m.fan(0, steel, 0, 0.9, 7 + i * 1.4, 0.7, 10 + i * 1.4, 0, 7 + i * 1.4, -1.1, 0, -0.9);
				m.glow(true).fan(-0.08, c, 1, 0.22, 7 + i * 1.3, 0.1, 7 + i * 1.3, -0.3, 1, -0.3).fan(0.08, c, 1, 0.22, 7 + i * 1.3, 0.1, 7 + i * 1.3, -0.3, 1, -0.3).glow(false);
				m.pop();
			}
			for (double[] gear : new double[][] {{0.6, 0.4, 2.4, 1}, {6, 6, 1.9, -1.4}, {14, 8, 1.2, 2}}) {
				m.push().move(gear[0], gear[1], -0.8).turnZ(t * gear[3]).turnX(Math.PI / 2);
				m.torus(gear[2] * 0.75, gear[2] * 0.4, 10, 0xFFC9A465);
				for (int i = 0; i < 8; i++) m.push().turnY(i * Math.PI / 4).box(gear[2] * 0.9, -0.3, -0.3, 0.8, 0.6, 0.6, 0xFFC9A465).pop();
				m.glow(true).sphere(0, 0, 0, gear[2] * 0.3, c).glow(false);
				m.pop();
			}
			m.pop();
		}
	}

	static void aurora(Mesh m, double t, int c) {
		m.glow(true);
		for (int side = -1; side <= 1; side += 2) {
			m.push();
			shoulder(m, side, t, 1.4, 0.18);
			for (int i = 0; i < 7; i++) {
				double f = i / 6.0;
				double bob = Math.sin(t * 2 - i * 0.6) * 0.7;
				m.push().move(3 + f * 13, 2 + Math.sin(f * 2.4) * 7 + bob, 0.5).turnZ(-0.15 - f * 1.0);
				m.gem(0, -3 - f * 2, 0, 1.1 + f * 0.3, 8 + f * 5, shade(c, 0.8 + 0.3 * ((i & 1))));
				m.pop();
				m.gem(2 + f * 11, 4 + Math.sin(f * 2.4) * 8 + bob, 0, 0.45, 2, 0xFFFFFFFF);
			}
			m.pop();
		}
		m.glow(false);
	}

	// ---- hats (attached to the head, y 8 is the top) ----

	static void crown(Mesh m, double t, int c) {
		m.tube(7.6, 9.6, 4.9, 4.9, 16, c).ring(9.6, 4.3, 4.9, 16, shade(c, 1.2)).tube(7.6, 9.6, 4.3, 4.3, 16, shade(c, 0.7));
		m.tube(7.5, 8, 5.1, 5.1, 16, shade(c, 1.25));
		for (int i = 0; i < 8; i++) {
			m.push().turnY(i * Math.PI / 4 + Math.PI / 8);
			m.fan(-4.65, c, -1.5, 9.5, 1.5, 9.5, 0, 12.8 - (i % 2) * 1.2);
			m.glow(true).gem(0, 8.7, -5, 0.6, 1.4, i % 2 == 0 ? 0xFFFF4D6D : 0xFF4DD7FF).glow(false);
			m.sphere(0, 13 - (i % 2) * 1.2, -4.65, 0.55, shade(c, 1.3));
			m.pop();
		}
	}

	static void beanie(Mesh m, double t, int c) {
		m.box(-4.6, 6, -4.6, 9.2, 1.8, 9.2, shade(c, 0.72));
		for (int i = 0; i < 9; i++) m.box(-4.7 + i * 1.05, 6.1, -4.75, 0.45, 1.6, 9.5, shade(c, 0.86));
		m.box(-4.4, 7.8, -4.4, 8.8, 1.4, 8.8, c).box(-3.7, 9.2, -3.7, 7.4, 1.1, 7.4, shade(c, 1.06)).box(-2.6, 10.3, -2.6, 5.2, 0.8, 5.2, shade(c, 1.1));
		m.sphere(0, 12.4, 0.6, 1.8, 0xFFF4F1EA);
	}

	static void topHat(Mesh m, double t, int c) {
		m.push().move(0, 0, 0.3).turnZ(-0.08);
		m.tube(8, 8.5, 6.8, 6.8, 18, c).ring(8.5, 0, 6.8, 18, shade(c, 1.15)).ring(8, 0, 6.8, 18, shade(c, 0.7));
		m.tube(8.5, 15.5, 4.2, 4.5, 18, c).ring(15.5, 0, 4.5, 18, shade(c, 1.25));
		m.tube(8.6, 10.2, 4.4, 4.45, 18, 0xFFB0303C);
		m.glow(true).gem(0, 9.4, -4.55, 0.7, 1.3, 0xFFF2CE7E).glow(false);
		m.pop();
	}

	static void headphones(Mesh m, double t, int c) {
		int dark = 0xFF1C1B24;
		double[] last = v(-5.2, 3.5, 0);
		for (int i = 1; i <= 10; i++) {
			double a = Math.PI - Math.PI * i / 10;
			double[] next = v(Math.cos(a) * 5.2, 3.5 + Math.sin(a) * 5.8, 0);
			m.limb(last, next, 1.3, 1.3, dark);
			last = next;
		}
		double beat = 0.75 + 0.25 * Math.max(0, Math.sin(t * 6));
		for (int side = -1; side <= 1; side += 2) {
			m.push().mirror(side).move(5, 3.5, 0).turnZ(Math.PI / 2);
			m.tube(-1.4, 0.4, 2.6, 2.6, 14, c).ring(-1.4, 0, 2.6, 14, shade(c, 0.85));
			m.tube(0.4, 1, 2.6, 1.8, 14, dark).ring(1, 0, 1.8, 14, dark);
			m.glow(true).ring(-1.46, 1, 1.7, 14, shade(0xFFFFFFFF, beat)).glow(false);
			m.pop();
		}
	}

	static void catEars(Mesh m, double t, int c) {
		double twitch = Math.sin(t * 1.3) > 0.93 ? Math.sin(t * 30) * 0.12 : 0;
		for (int side = -1; side <= 1; side += 2) {
			m.push().mirror(side).move(2.6, 7.8, -0.6).turnZ(-0.18 + twitch);
			double[] tip = v(0.4, 4.4, -0.2);
			double[] a = v(-1.9, 0, -0.9), b = v(1.9, 0, -0.9), d = v(1.9, 0, 0.9), e = v(-1.9, 0, 0.9);
			m.tri(a, b, tip, c).tri(b, d, tip, shade(c, 0.85)).tri(d, e, tip, shade(c, 0.75)).tri(e, a, tip, shade(c, 0.85));
			m.tri(v(-1.1, 0.3, -1), v(1.1, 0.3, -1), v(0.3, 3, -0.6), 0xFFFF9DB8);
			m.pop();
		}
	}

	static void bunnyEars(Mesh m, double t, int c) {
		for (int side = -1; side <= 1; side += 2) {
			m.push().mirror(side).move(2, 7.8, 0).turnZ(-0.14 - Math.sin(t * 2 + side) * 0.05);
			m.fan(-0.6, c, -1.3, 0, 1.3, 0, 1.7, 4, 1.4, 8, 0, 9.4, -1.4, 8, -1.6, 4);
			m.fan(0.4, shade(c, 0.85), -1.3, 0, 1.3, 0, 1.7, 4, 1.4, 8, 0, 9.4, -1.4, 8, -1.6, 4);
			m.fan(-0.7, 0xFFFFA8C2, -0.5, 1, 0.5, 1, 0.8, 4.5, 0, 8, -0.8, 4.5);
			m.pop();
		}
	}

	static void knightHelm(Mesh m, double t, int c) {
		m.box(-4.6, 4.6, -4.6, 9.2, 4, 9.2, c).box(-4.6, -0.4, -1, 1, 5, 5.6, shade(c, 0.9)).box(3.6, -0.4, -1, 1, 5, 5.6, shade(c, 0.9));
		m.box(-4.6, -0.4, 3.6, 9.2, 5, 1, shade(c, 0.85));
		m.box(-4.7, 4.4, -4.75, 9.4, 0.8, 0.5, shade(c, 1.2)).box(-0.6, -0.2, -4.9, 1.2, 5, 0.6, shade(c, 1.2));
		m.box(-3.8, 8.6, -3.8, 7.6, 0.8, 7.6, shade(c, 1.1));
		for (int i = 0; i < 7; i++) {
			double sway = Math.sin(t * 3 - i * 0.5) * 0.35;
			m.box(-0.5 + sway * i / 6, 9.4, -2.5 + i * 1.1, 1, 3.4 - Math.abs(i - 2) * 0.4, 1.1, i % 2 == 0 ? 0xFFD8303F : 0xFFB0202E);
		}
	}

	static void witchHat(Mesh m, double t, int c) {
		m.tube(8, 8.5, 7.4, 7.4, 18, c).ring(8.5, 0, 7.4, 18, shade(c, 1.1)).ring(8, 0, 7.4, 18, shade(c, 0.7));
		m.tube(8.5, 12, 4.4, 2.9, 14, c);
		m.tube(8.6, 9.8, 4.55, 4.0, 14, 0xFF7A3BD0);
		m.box(-1, 8.5, -4.8, 2, 1.6, 0.4, 0xFFF2CE7E);
		m.push().move(0, 12, 0).turnX(0.42);
		m.tube(0, 3.4, 2.9, 1.5, 14, shade(c, 1.08));
		m.move(0, 3.4, 0).turnX(0.6 + Math.sin(t * 1.5) * 0.08).tube(0, 3, 1.5, 0, 14, shade(c, 1.16));
		m.glow(true).gem(0, 3.4, 0, 0.7, 1.6, 0xFFF2CE7E).glow(false);
		m.pop();
	}

	static void santaHat(Mesh m, double t, int c) {
		m.box(-4.7, 6.8, -4.7, 9.4, 1.9, 9.4, 0xFFF6F4EF);
		m.tube(8.7, 11.4, 4.4, 2.8, 14, c);
		m.push().move(0, 11.4, 0).turnZ(-0.9 + Math.sin(t * 2) * 0.07).tube(0, 3, 2.8, 1.4, 14, shade(c, 0.95));
		m.move(0, 3, 0).turnZ(-0.8).tube(0, 2.6, 1.4, 0.4, 12, shade(c, 0.9)).sphere(0, 3.2, 0, 1.5, 0xFFF6F4EF);
		m.pop();
	}

	// ---- face ----

	static void kitsune(Mesh m, double t, int c) {
		m.fan(-4.6, 0xFFF4EFE6, -4.3, 6.2, -1.6, 6.8, 0, 6.2, 1.6, 6.8, 4.3, 6.2, 3.4, 2.4, 0, 0.2, -3.4, 2.4);
		for (int side = -1; side <= 1; side += 2) {
			m.push().mirror(side);
			m.tri(v(1.4, 6.6, -4.6), v(4.3, 6.2, -4.6), v(4.6, 9.6, -4.2), 0xFFF4EFE6);
			m.tri(v(2.2, 6.6, -4.7), v(3.9, 6.4, -4.7), v(4.2, 8.4, -4.4), c);
			m.fan(-4.72, 0xFF1A1418, 0.9, 4.2, 3.4, 5.1, 2.9, 4.0);
			m.fan(-4.7, c, 2.2, 3, 3.6, 3.6, 3.4, 2.8);
			m.fan(-4.7, c, 0.5, 5.6, 1.9, 6, 1.4, 5.2);
			m.pop();
		}
		m.box(-0.5, 1.6, -4.85, 1, 0.8, 0.3, 0xFF1A1418);
		m.fan(-4.71, c, 0, 6, 0.6, 5.2, 0, 4.2, -0.6, 5.2);
	}

	static void visor(Mesh m, double t, int c) {
		m.box(-4.5, 3.2, -4.6, 9, 2.4, 0.5, 0xFF14121C).box(-4.6, 3.6, -4.6, 0.4, 1.6, 8, 0xFF2B2838).box(4.2, 3.6, -4.6, 0.4, 1.6, 8, 0xFF2B2838);
		m.glow(true).box(-4.2, 3.9, -4.75, 8.4, 1, 0.2, c);
		double x = Math.sin(t * 2.4) * 3.4;
		m.box(x - 0.7, 3.7, -4.85, 1.4, 1.4, 0.2, 0xFFFFFFFF).glow(false);
	}

	static void glasses(Mesh m, double t, int c) {
		for (int side = -1; side <= 1; side += 2) {
			m.push().move(side * 2.1, 4, -4.55).turnX(Math.PI / 2);
			m.torus(1.6, 0.45, 14, c);
			m.pop();
		}
		m.box(-0.5, 4.2, -4.7, 1, 0.35, 0.3, c).box(-4.5, 4.2, -4.6, 0.8, 0.35, 0.3, c).box(3.7, 4.2, -4.6, 0.8, 0.35, 0.3, c);
		m.box(-4.55, 4.2, -4.6, 0.3, 0.35, 6, c).box(4.25, 4.2, -4.6, 0.3, 0.35, 6, c);
	}

	static void bandana(Mesh m, double t, int c) {
		m.box(-4.35, 0.2, -4.45, 8.7, 2.6, 0.45, c).box(-4.45, 1.8, -4.35, 0.4, 1, 8.7, c).box(4.05, 1.8, -4.35, 0.4, 1, 8.7, c).box(-4.35, 1.8, 4.05, 8.7, 1, 0.4, c);
		m.fan(-4.5, shade(c, 0.85), -3, 0.3, 3, 0.3, 0, -2.4);
		for (int i = 0; i < 4; i++) m.box(-3 + i * 1.8, 1.2, -4.55, 0.6, 0.6, 0.15, 0xFFF4F1EA);
	}

	static void headband(Mesh m, double t, int c) {
		m.box(-4.4, 5.6, -4.45, 8.8, 1.5, 0.45, c).box(-4.45, 5.6, -4.4, 0.45, 1.5, 8.8, c).box(4, 5.6, -4.4, 0.45, 1.5, 8.8, c).box(-4.4, 5.6, 4, 8.8, 1.5, 0.45, c);
		double sway = Math.sin(t * 3) * 0.7;
		m.limb(Mesh.v(1, 6.3, 4.5), Mesh.v(2 + sway, 3, 7), 1, 0.7, shade(c, 0.85)).limb(Mesh.v(-1, 6.3, 4.5), Mesh.v(-2 + sway, 2, 6.5), 1, 0.7, shade(c, 0.85));
	}

	// ---- halos ----

	static void angelHalo(Mesh m, double t, int c) {
		m.push().move(0, 12 + Math.sin(t * 2) * 0.5, 0.6).turnX(-0.12);
		m.glow(true).torus(4.2, 1.1, 24, c).torus(4.2, 0.4, 24, 0xFFFFFFFF).glow(false);
		m.pop();
	}

	static void saturnRing(Mesh m, double t, int c) {
		m.push().move(0, 7.2, 0).turnZ(0.3).turnX(0.14);
		m.glow(true).ring(0, 6.2, 7.6, 32, c).ring(0, 7.9, 8.7, 32, 0xFF9D7BFF);
		double a = t * 1.6;
		m.sphere(Math.cos(a) * 8.3, 0, Math.sin(a) * 8.3, 1, 0xFFFFF1D0).glow(false);
		m.pop();
	}

	static void starCrown(Mesh m, double t, int c) {
		m.glow(true);
		for (int i = 0; i < 6; i++) {
			double a = t * 1.2 + i * Math.PI / 3;
			m.push().move(Math.cos(a) * 5.6, 11 + Math.sin(t * 2.5 + i) * 0.6, Math.sin(a) * 5.6).turnY(Math.PI / 2 - a);
			star(m, 1.5, c);
			m.pop();
		}
		m.glow(false);
	}

	private static void star(Mesh m, double r, int color) {
		for (int i = 0; i < 5; i++) {
			double a = Math.PI / 2 + i * Math.PI * 2 / 5, l = a - Math.PI / 5, n = a + Math.PI / 5;
			m.quad(v(0, 0, 0), v(Math.cos(l) * r * 0.45, Math.sin(l) * r * 0.45, 0), v(Math.cos(a) * r, Math.sin(a) * r, 0),
					v(Math.cos(n) * r * 0.45, Math.sin(n) * r * 0.45, 0), color);
		}
	}

	// ---- back (the back of the body is z 2) ----

	private static void sword(Mesh m, int c) {
		m.fan(0, 0xFFD9DEEA, -0.9, -6, 0.9, -6, 0.9, 7, 0, 9.4, -0.9, 7);
		m.glow(true).fan(0.08, c, -0.25, -6, 0.25, -6, 0.25, 6.4, -0.25, 6.4).glow(false);
		m.box(-2.6, -7, -0.5, 5.2, 1.1, 1, 0xFFC9A465).box(-0.5, -10.4, -0.4, 1, 3.4, 0.8, 0xFF3A2418);
		m.gem(0, -11, 0, 0.9, 1.6, c);
	}

	static void swords(Mesh m, double t, int c) {
		for (int side = -1; side <= 1; side += 2) {
			m.push().move(0, -5.5, 3 + (side + 1) * 0.3).turnZ(side * 0.72);
			sword(m, c);
			m.pop();
		}
	}

	static void backpack(Mesh m, double t, int c) {
		m.box(-3.6, -10.5, 2.1, 7.2, 8.5, 3.2, c).box(-3.3, -2.4, 2.3, 6.6, 1.2, 2.8, shade(c, 1.15));
		m.box(-2.6, -9.6, 5.3, 5.2, 3.8, 1, shade(c, 0.8)).box(-0.6, -6.8, 6.3, 1.2, 1.2, 0.3, 0xFFF2CE7E);
		m.box(-4.6, -9, 2.6, 1, 4.5, 2, shade(c, 0.7)).box(3.6, -9, 2.6, 1, 4.5, 2, shade(c, 0.7));
		m.push().move(0, -0.4, 3.6).turnZ(Math.PI / 2).tube(-4, 4, 1.4, 1.4, 12, 0xFF5B8C5A).ring(-4, 0, 1.4, 12, 0xFF3F6A40).ring(4, 0, 1.4, 12, 0xFF3F6A40).pop();
		for (int side = -1; side <= 1; side += 2) m.box(side * 2.2 - 0.4, -8, -2.25, 0.8, 8.2, 0.2, shade(c, 0.6));
	}

	static void shield(Mesh m, double t, int c) {
		m.push().move(0, -6, 3).turnZ(0.06);
		m.fan(0, 0xFFC9A465, 0, 6.8, -5.6, 5.6, -5.2, -1.5, 0, -7.6, 5.2, -1.5, 5.6, 5.6, 0, 6.8);
		m.fan(0.5, c, 0, 5.8, -4.7, 4.8, -4.4, -1.2, 0, -6.4, 4.4, -1.2, 4.7, 4.8, 0, 5.8);
		m.push().move(0, 0.4, 1.1).glow(true).sphere(0, 0, 0, 1.7, 0xFFF2CE7E).turnZ(0.45).turnX(0.35).torus(3, 0.55, 20, 0xFFF7E7B8).glow(false).pop();
		m.pop();
	}

	static void jetpack(Mesh m, double t, int c) {
		m.box(-2, -10, 2.1, 4, 7, 1.4, 0xFF454B5C);
		for (int side = -1; side <= 1; side += 2) {
			m.push().move(side * 2.6, 0, 4);
			m.tube(-9.5, -2.5, 1.7, 1.7, 14, c).tube(-2.5, -0.6, 1.7, 0, 14, shade(c, 1.2)).tube(-11, -9.5, 1.3, 0.8, 14, 0xFF2B2E3A);
			m.tube(-7.6, -7, 1.8, 1.8, 14, 0xFFD9DEEA).tube(-4.4, -3.8, 1.8, 1.8, 14, 0xFFD9DEEA);
			double flick = 3.5 + Math.sin(t * 23 + side) * 0.9 + Math.sin(t * 37) * 0.5;
			m.glow(true).tube(-11 - flick, -11, 0, 1.1, 10, 0xFFFF8A2A).tube(-11 - flick * 0.6, -11, 0, 0.7, 10, 0xFFFFE27A).glow(false);
			m.pop();
		}
	}

	static void crystals(Mesh m, double t, int c) {
		m.glow(true);
		for (int i = 0; i < 5; i++) {
			double a = Math.PI * (i + 0.5) / 5;
			double y = -5 + Math.sin(a) * 8 + Math.sin(t * 2 + i * 1.3) * 0.8;
			m.push().move(Math.cos(a) * 9, y, 4.5).turnY(t * 1.5 + i);
			m.gem(0, 0, 0, 1.2, 4.6, shade(c, 0.85 + 0.15 * (i % 2)));
			m.pop();
		}
		m.glow(false);
	}

	// ---- auras ----

	static void flameAura(Mesh m, double t, int c) {
		m.glow(true);
		for (int i = 0; i < 14; i++) {
			double a = t * 1.4 + i * Math.PI * 2 / 14;
			double rise = (t * 0.9 + i * 0.37) % 1;
			double r = 9 - rise * 2, s = 1 - rise;
			m.push().move(Math.cos(a) * r, -23 + rise * 14, Math.sin(a) * r);
			m.gem(0, 0, 0, 1.3 * s, 5 * s, c);
			m.gem(0, -0.4, 0, 0.7 * s, 2.6 * s, 0xFFFFE27A);
			m.pop();
		}
		m.glow(false);
	}

	static void runeCircle(Mesh m, double t, int c) {
		m.glow(true);
		m.push().move(0, -23.6, 0).turnY(t * 0.7);
		m.ring(0, 11.2, 12, 36, c).ring(0, 8, 8.4, 36, c);
		for (int i = 0; i < 6; i++) {
			m.push().turnY(i * Math.PI / 3);
			m.limb(v(8, 0, 0), v(-4, 0, 6.9), 0.4, 0.4, c);
			m.box(9.2, -0.1, -0.9, 1.4, 0.2, 0.4, c).box(9.6, -0.1, -0.5, 0.4, 0.2, 1.4, c);
			m.pop();
		}
		m.pop();
		m.push().move(0, -23.4, 0).turnY(-t * 1.2);
		for (int i = 0; i < 8; i++) m.push().turnY(i * Math.PI / 4).gem(13.4, 1.2 + Math.sin(t * 3 + i), 0, 0.5, 2.2, c).pop();
		m.pop();
		m.glow(false);
	}

	static void lightning(Mesh m, double t, int c) {
		m.glow(true);
		for (int i = 0; i < 3; i++) {
			double a = t * 2.6 + i * Math.PI * 2 / 3;
			double y = -9 + Math.sin(t * 1.8 + i * 2) * 7;
			double[] last = v(Math.cos(a) * 9, y, Math.sin(a) * 9);
			m.sphere(last[0], last[1], last[2], 1, 0xFFFFFFFF);
			for (int j = 1; j <= 6; j++) {
				double b = a - j * 0.2;
				double[] next = v(Math.cos(b) * 9, y + ((j + (int) (t * 14)) % 2 == 0 ? 1.1 : -1.1), Math.sin(b) * 9);
				m.limb(last, next, 0.7 - j * 0.08, 0.6 - j * 0.08, c);
				last = next;
			}
		}
		m.glow(false);
	}

	// ---- particles: shapes that drift around the player ----

	private static void drift(Mesh m, double t, int count, java.util.function.IntConsumer shape) {
		m.glow(true);
		for (int i = 0; i < count; i++) {
			double life = (t * 0.35 + i * 0.618) % 1;
			double a = i * 2.4 + t * 0.5;
			double r = 8 + (i * 5 % 7);
			m.push().move(Math.cos(a) * r, -22 + life * 32, Math.sin(a) * r).turnY(t * 1.5 + i);
			m.size(Math.sin(life * Math.PI));
			shape.accept(i);
			m.pop();
		}
		m.glow(false);
	}

	static void hearts(Mesh m, double t, int c) {
		drift(m, t, 12, i -> m.fan(0, shade(c, i % 3 == 0 ? 1.25 : 1), 0, 0.6, -0.9, 1.6, -1.9, 0.8, -1.7, -0.3, 0, -1.9, 1.7, -0.3, 1.9, 0.8, 0.9, 1.6, 0, 0.6));
	}

	static void stars(Mesh m, double t, int c) {
		drift(m, t, 13, i -> star(m, 1.7, i % 3 == 0 ? 0xFFFFFFFF : c));
	}

	static void flames(Mesh m, double t, int c) {
		drift(m, t * 1.8, 16, i -> m.gem(0, 0, 0, 0.9, 3.4, i % 3 == 0 ? 0xFFFFE27A : c));
	}

	static void sparkles(Mesh m, double t, int c) {
		drift(m, t, 18, i -> {
			int color = i % 2 == 0 ? c : 0xFFFFFFFF;
			m.fan(0, color, 0, 2, 0.3, 0.3, 2, 0, 0.3, -0.3, 0, -2, -0.3, -0.3, -2, 0, -0.3, 0.3, 0, 2);
		});
	}

	static void magic(Mesh m, double t, int c) {
		m.glow(true);
		for (int s = 0; s < 2; s++) {
			for (int i = 0; i < 18; i++) {
				double a = t * 2.2 + s * Math.PI - i * 0.27;
				double y = -22 + ((t * 0.3 + s * 0.5) % 1) * 30 - i * 0.55;
				m.gem(Math.cos(a) * 9, y, Math.sin(a) * 9, 1.1 - i * 0.055, 2.2 - i * 0.1, shade(c, 1.3 - i * 0.03));
			}
		}
		m.glow(false);
	}

	static void snow(Mesh m, double t, int c) {
		drift(m, -t * 0.8 + 1000, 16, i -> {
			for (int k = 0; k < 3; k++) m.push().turnZ(k * Math.PI / 3).box(-1.4, -0.16, -0.1, 2.8, 0.32, 0.2, c).pop();
		});
	}

	// ---- pets, floating beside the right shoulder or sitting on it ----

	private static void float_(Mesh m, double t) {
		m.move(11.5, 3 + Math.sin(t * 2.2) * 1.2, 1.5).turnY(Math.sin(t * 0.8) * 0.3);
	}

	private static void eyes(Mesh m, double spread, double y, double z, double s) {
		for (int side = -1; side <= 1; side += 2) {
			m.box(side * spread - s / 2, y, z, s, s * 1.3, 0.25, 0xFF14101C);
			m.glow(true).box(side * spread - s / 2, y + s * 0.75, z - 0.06, s * 0.4, s * 0.4, 0.1, 0xFFFFFFFF).glow(false);
		}
	}

	static void petSaturn(Mesh m, double t, int c) {
		float_(m, t);
		m.sphere(0, 0, 0, 3, c).sphere(0, 0.9, 0, 2.7, shade(c, 1.12));
		eyes(m, 1.1, -0.4, -3.05, 0.8);
		m.push().turnZ(0.35).turnX(0.2).glow(true).ring(0, 4, 5.2, 24, 0xFFF7E7B8).ring(0, 5.5, 6, 24, 0xFF9D7BFF).glow(false).pop();
	}

	static void petSlime(Mesh m, double t, int c) {
		double squash = Math.abs(Math.sin(t * 3));
		m.move(11.5, -1 + squash * 3, 1.5).size(1);
		m.box(-3, 0, -3, 6, 4.4 + squash, 6, c).box(-2.4, 4.4 + squash, -2.4, 4.8, 0.7, 4.8, shade(c, 1.2));
		eyes(m, 1.3, 2.2, -3.15, 1);
		m.box(-0.7, 1.1, -3.1, 1.4, 0.5, 0.2, 0xFF14101C);
	}

	static void petGhost(Mesh m, double t, int c) {
		float_(m, t);
		m.sphere(0, 1, 0, 3, c).tube(-2.6, 1, 3, 3, 12, c);
		for (int i = 0; i < 6; i++) {
			double a = i * Math.PI / 3;
			m.push().move(Math.cos(a) * 2, -2.6, Math.sin(a) * 2).tube(-1.6 - Math.sin(t * 4 + i) * 0.6, 0, 0, 1.1, 8, shade(c, 0.93)).pop();
		}
		eyes(m, 1.1, 0.6, -3.1, 0.9);
		m.sphere(0, -0.8, -2.9, 0.5, 0xFF14101C);
	}

	static void petBee(Mesh m, double t, int c) {
		float_(m, t * 1.6);
		m.box(-2.4, -2, -3, 4.8, 4, 1.6, c).box(-2.4, -2, -1.4, 4.8, 4, 1.4, 0xFF2A1C10).box(-2.4, -2, 0, 4.8, 4, 1.4, c).box(-2.4, -2, 1.4, 4.8, 4, 1.4, 0xFF2A1C10);
		m.box(-0.4, -0.6, 2.8, 0.8, 0.8, 1.4, 0xFF2A1C10);
		eyes(m, 1.2, -0.4, -3.15, 1);
		for (int side = -1; side <= 1; side += 2) {
			m.push().mirror(side).move(0.6, 2, 0).turnZ(0.45 + Math.sin(t * 34) * 0.45);
			m.quad(v(0, 0, -1), v(4, 0, -1.6), v(4.4, 0, 1.2), v(0, 0, 0.8), 0xFFE6F6FF);
			m.pop();
			m.limb(v(side * 0.9, 1.8, -2.6), v(side * 1.6, 3.6, -3.6), 0.3, 0.3, 0xFF2A1C10).sphere(side * 1.6, 3.7, -3.6, 0.45, 0xFF2A1C10);
		}
	}

	private static void fox(Mesh m, double t, int c) {
		m.box(-1.9, 0, -0.8, 3.8, 3.2, 4.4, c);
		m.box(-2.3, 2.4, -3.2, 4.6, 3.6, 3.2, c).box(-1.1, 2.4, -4.6, 2.2, 1.4, 1.5, 0xFFF6F1E8).box(-0.45, 3.4, -4.75, 0.9, 0.6, 0.3, 0xFF14101C);
		for (int side = -1; side <= 1; side += 2) {
			m.tri(v(side * 2.3, 6, -2), v(side * 0.7, 6, -2), v(side * 2, 8.2, -1.8), shade(c, 0.8));
			m.box(side * 1.3 - 0.5, -1.2, -0.6, 1, 1.4, 1, 0xFF3A2418);
		}
		eyes(m, 1.2, 3.9, -3.35, 0.7);
		m.push().move(0, 1, 3.6).turnY(Math.sin(t * 3) * 0.4).turnX(-0.7);
		m.box(-1.1, -0.6, 0, 2.2, 2, 3.4, c).box(-0.9, -0.4, 3.4, 1.8, 1.6, 1.6, 0xFFF6F1E8);
		m.pop();
	}

	static void petFox(Mesh m, double t, int c) {
		float_(m, t);
		m.move(0, -2, 0).turnY(-0.2);
		fox(m, t, c);
	}

	static void petDragon(Mesh m, double t, int c) {
		float_(m, t);
		m.sphere(0, 0, 0, 2.5, c).sphere(0, 2.6, -1.8, 1.9, shade(c, 1.1)).box(-1, 1.6, -4.4, 2, 1.3, 1.6, shade(c, 1.1));
		m.sphere(0, -0.5, -0.9, 1.9, 0xFFF2E3B8);
		eyes(m, 0.8, 2.8, -3.75, 0.6);
		double flap = Math.sin(t * 7) * 0.5;
		for (int side = -1; side <= 1; side += 2) {
			m.push().mirror(side).move(1.6, 1, 0.8).turnZ(flap);
			m.fan(0, shade(c, 0.75), 0, 0, 3, 3.2, 6, 2.4, 4.6, 0.8, 4.8, -0.8, 2.6, -0.4, 1.8, -1.6);
			m.limb(v(0, 0, 0), v(6, 2.4, 0), 0.5, 0.2, c);
			m.pop();
			m.limb(v(side * 0.9, 4, -1.4), v(side * 1.6, 5.8, -0.4), 0.7, 0, 0xFFF2E3B8);
		}
		m.limb(v(0, -0.8, 2), v(Math.sin(t * 3) * 1.4, -2.4, 6), 1.6, 0.3, c);
	}

	static void shoulderFox(Mesh m, double t, int c) {
		m.move(5.6, 0, 0).size(0.62);
		fox(m, t, c);
	}

	static void shoulderBird(Mesh m, double t, int c) {
		double hop = Math.sin(t * 1.7) > 0.9 ? Math.abs(Math.sin(t * 14)) * 0.8 : 0;
		m.move(5.8, 0.4 + hop, 0).turnY(Math.sin(t * 0.9) * 0.5);
		m.sphere(0, 1.8, 0, 1.8, c).sphere(0, 4, -0.5, 1.4, shade(c, 1.15));
		m.tri(v(-0.5, 4, -1.8), v(0.5, 4, -1.8), v(0, 3.6, -3), 0xFFF2A33A);
		eyes(m, 0.75, 4.1, -1.9, 0.45);
		for (int side = -1; side <= 1; side += 2) {
			m.push().mirror(side).move(1.5, 2.3, 0.2).turnZ(-0.2 - hop * 0.5).box(0, -1.6, -0.9, 0.7, 2, 2.2, shade(c, 0.75)).pop();
			m.box(side * 0.7 - 0.2, -0.3, -0.4, 0.4, 0.8, 0.4, 0xFFF2A33A);
		}
		m.limb(v(0, 1.2, 1.4), v(0, 0.4, 3.8), 1.2, 0.5, shade(c, 0.7));
	}

	private Shapes() {
	}
}
