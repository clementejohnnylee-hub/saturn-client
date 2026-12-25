package saturn;

public enum Feature {
	KEYSTROKES("Keystrokes", Category.HUD, true),
	INFO("FPS and ping", Category.HUD, true),
	COORDS("Coordinates", Category.HUD, true),
	ARMOR("Armor HUD", Category.HUD, true),
	POTIONS("Potion HUD", Category.HUD, true),
	MEMORY("Memory use", Category.HUD, false),
	CLOCK("Clock", Category.HUD, false),
	SESSION("Session time", Category.HUD, false),
	SERVER("Server address", Category.HUD, false),
	DAY("Day counter", Category.HUD, false),
	SPEED("Movement speed", Category.HUD, false),
	DEATH("Death coords", Category.PVP, false),
	TOGGLE_SPRINT("Toggle sprint", Category.PVP, false),
	TOGGLE_SNEAK("Toggle sneak", Category.PVP, false),
	ZOOM("Zoom", Category.VISUAL, true),
	FULLBRIGHT("Fullbright", Category.VISUAL, false),
	CROSSHAIR("Saturn crosshair", Category.VISUAL, false);

	public enum Category { HUD, PVP, VISUAL }

	public final String label;
	public final Category category;
	public boolean enabled;

	Feature(String label, Category category, boolean enabled) {
		this.label = label;
		this.category = category;
		this.enabled = enabled;
	}
}
