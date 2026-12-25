package saturn;

public enum Feature {
	KEYSTROKES("Keystrokes and CPS", true),
	INFO("FPS, ping, coordinates", true),
	ARMOR("Armor HUD", true),
	POTIONS("Potion HUD", true),
	TOGGLE_SPRINT("Toggle sprint", false),
	TOGGLE_SNEAK("Toggle sneak", false),
	ZOOM("Zoom", true),
	FULLBRIGHT("Fullbright", false),
	CROSSHAIR("Saturn crosshair", false);

	public final String label;
	public boolean enabled;

	Feature(String label, boolean enabled) {
		this.label = label;
		this.enabled = enabled;
	}
}
