package saturn;

/** One option of a module. Every kind is stored as a double so saving stays simple. */
public final class Setting {
	public enum Kind { TOGGLE, SLIDER, CHOICE, COLOR }

	public static final int[] COLORS = {0xFFFFFF, 0xE8C476, 0xFF5555, 0xFFAA00, 0xFFFF55, 0x55FF55, 0x55FFFF, 0x5599FF, 0xAA77FF, 0xFF77CC, 0x222222};
	public static final String[] COLOR_NAMES = {"White", "Saturn gold", "Red", "Orange", "Yellow", "Green", "Aqua", "Blue", "Purple", "Pink", "Black", "Rainbow"};

	public final String id;
	public final String label;
	public final Kind kind;
	public final double min, max, step, initial;
	public final String[] choices;
	private double value;

	private Setting(String id, String label, Kind kind, double initial, double min, double max, double step, String[] choices) {
		this.id = id;
		this.label = label;
		this.kind = kind;
		this.initial = initial;
		this.value = initial;
		this.min = min;
		this.max = max;
		this.step = step;
		this.choices = choices;
	}

	static Setting toggle(String id, String label, boolean on) {
		return new Setting(id, label, Kind.TOGGLE, on ? 1 : 0, 0, 1, 1, null);
	}

	static Setting slider(String id, String label, double initial, double min, double max, double step) {
		return new Setting(id, label, Kind.SLIDER, initial, min, max, step, null);
	}

	static Setting choice(String id, String label, int initial, String... choices) {
		return new Setting(id, label, Kind.CHOICE, initial, 0, choices.length - 1, 1, choices);
	}

	static Setting color(String id, String label, int initial) {
		return new Setting(id, label, Kind.COLOR, initial, 0, COLOR_NAMES.length - 1, 1, COLOR_NAMES);
	}

	public double get() {
		return value;
	}

	public void set(double v) {
		if (Double.isNaN(v)) return;
		v = Math.round((v - min) / step) * step + min;
		value = Math.max(min, Math.min(max, v));
	}

	public boolean on() {
		return value != 0;
	}

	public int index() {
		return (int) Math.round(value);
	}

	/** Moves to the next or previous choice, wrapping around. */
	public void cycle(int direction) {
		int count = (int) max + 1;
		value = Math.floorMod(index() + direction, count);
	}

	/** Opaque ARGB for a colour setting. */
	public int argb() {
		int i = index();
		if (i >= COLORS.length) {
			float hue = (System.currentTimeMillis() % 4000) / 4000f;
			return 0xFF000000 | net.minecraft.util.Mth.hsvToRgb(hue, 0.7f, 1f);
		}
		return 0xFF000000 | COLORS[i];
	}

	public String text() {
		if (kind == Kind.TOGGLE) return on() ? "ON" : "OFF";
		if (kind == Kind.SLIDER) return step >= 1 ? String.valueOf(index()) : String.format(java.util.Locale.ROOT, "%.2f", value);
		return choices[index()];
	}
}
