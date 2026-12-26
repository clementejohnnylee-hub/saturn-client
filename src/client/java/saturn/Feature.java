package saturn;

public enum Feature {
	KEYSTROKES("Keystrokes", "Keys and CPS", Category.HUD, true),
	INFO("FPS and ping", "Speed of your game", Category.HUD, true),
	COORDS("Coordinates", "Your position", Category.HUD, true),
	COMPASS("Compass bar", "Which way you face", Category.HUD, true),
	ARMOR("Armor HUD", "Durability left", Category.HUD, true),
	POTIONS("Potion HUD", "Effect timers", Category.HUD, true),
	MEMORY("Memory use", "RAM in use", Category.HUD, false),
	CLOCK("Clock", "Real time", Category.HUD, false),
	SESSION("Session time", "Time played", Category.HUD, false),
	SERVER("Server address", "Where you are", Category.HUD, false),
	DAY("Day counter", "World day", Category.HUD, false),
	SPEED("Speed", "Blocks per second", Category.HUD, false),
	BIOME("Biome", "Where you stand", Category.HUD, false),
	LIGHT("Light level", "For mob spawns", Category.HUD, false),
	ANGLE("View angle", "Yaw and pitch", Category.HUD, false),
	ENTITIES("Entity count", "Mobs and more loaded", Category.HUD, false),
	HELD("Held item", "Name and amount", Category.HUD, false),
	TARGET("Target HUD", "Health of your aim", Category.PVP, true),
	COMBO("Combo counter", "Hits in a row", Category.PVP, true),
	ITEMS("Item counter", "Totems, pearls, more", Category.PVP, true),
	LOW_HEALTH("Low health glow", "Red edges warning", Category.PVP, true),
	REACH("Reach display", "Distance of last hit", Category.PVP, true),
	HIT_MARKER("Hit marker", "Flash when you attack", Category.PVP, true),
	DURABILITY("Low tool warning", "Before it breaks", Category.PVP, true),
	DEATH("Death coords", "Find your items", Category.PVP, false),
	TOGGLE_SPRINT("Toggle sprint", "Tap to keep running", Category.PVP, false),
	TOGGLE_SNEAK("Toggle sneak", "Tap to stay low", Category.PVP, false),
	HIT_SPARKS("Hit sparks", "Extra hit particles", Category.VISUAL, false),
	TRAIL("Saturn trail", "Stars behind you", Category.VISUAL, false),
	ZOOM("Zoom", "Hold C", Category.VISUAL, true),
	FULLBRIGHT("Fullbright", "See in the dark", Category.VISUAL, false),
	CROSSHAIR("Saturn crosshair", "Ringed crosshair", Category.VISUAL, false);

	public enum Category { HUD, PVP, VISUAL }

	public final String label;
	public final String about;
	public final Category category;
	public boolean enabled;

	Feature(String label, String about, Category category, boolean enabled) {
		this.label = label;
		this.about = about;
		this.category = category;
		this.enabled = enabled;
	}
}
