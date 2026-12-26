package saturn;

/** A HUD block the player can drag. A position of -1 means "use the default". */
enum Widget {
	INFO("Info", 4, 4),
	KEYS("Keys", 4, 98),
	POTIONS("Potions", 80, 4),
	ARMOR("Armor", -1, -1),
	COMPASS("Compass", -2, 4),
	TARGET("Target", -2, 30),
	ITEMS("Items", -1, 100),
	COMBO("Combo", -2, 62);

	final String label;
	final int defaultX;
	final int defaultY;
	int x;
	int y;

	Widget(String label, int x, int y) {
		this.label = label;
		this.defaultX = x;
		this.defaultY = y;
		this.x = x;
		this.y = y;
	}

	int width() {
		return switch (this) {
			case INFO -> 130;
			case KEYS -> 64;
			case POTIONS -> 110;
			case ARMOR -> 46;
			case COMPASS -> 120;
			case TARGET -> 110;
			case ITEMS -> 40;
			case COMBO -> 60;
		};
	}

	int height() {
		return switch (this) {
			case INFO -> 90;
			case KEYS -> 86;
			case POTIONS -> 40;
			case ARMOR -> 90;
			case COMPASS -> 16;
			case TARGET -> 26;
			case ITEMS -> 72;
			case COMBO -> 14;
		};
	}

	int left(int screenWidth) {
		int value = x == -2 ? (screenWidth - width()) / 2 : x < 0 ? screenWidth - width() - 2 : x;
		return Math.max(0, Math.min(value, screenWidth - width()));
	}

	int top(int screenHeight) {
		int value = y < 0 ? (screenHeight - height()) / 2 : y;
		return Math.max(0, Math.min(value, screenHeight - height()));
	}
}
