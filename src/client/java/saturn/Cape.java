package saturn;

import net.minecraft.resources.Identifier;

public enum Cape {
	NONE("No cape", null),
	RINGS("Rings", "rings"),
	NEBULA("Nebula", "nebula"),
	ECLIPSE("Eclipse", "eclipse"),
	TITAN("Titan", "titan");

	public static Cape selected = NONE;

	public final String label;
	public final String file;

	Cape(String label, String file) {
		this.label = label;
		this.file = file;
	}

	public Identifier asset() {
		return Identifier.fromNamespaceAndPath("saturn", "capes/" + file);
	}

	public Identifier texture() {
		return Identifier.fromNamespaceAndPath("saturn", "textures/capes/" + file + ".png");
	}
}
