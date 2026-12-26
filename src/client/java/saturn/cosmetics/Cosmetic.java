package saturn.cosmetics;

/** One item that can be worn. */
public final class Cosmetic {
	public enum Slot { WINGS, HAT, CAPE, PARTICLES, PET, BACK, FACE, HALO, AURA }

	/** Which body part the model follows. */
	public enum Anchor { HEAD, BODY, ROOT }

	public enum Rarity {
		COMMON("Common", 0xFFAEB4C2), RARE("Rare", 0xFF4F9DF7), EPIC("Epic", 0xFFB06CFF), LEGENDARY("Legendary", 0xFFF2B33D);

		public final String label;
		public final int color;

		Rarity(String label, int color) {
			this.label = label;
			this.color = color;
		}
	}

	interface Model {
		void build(Mesh mesh, double time, int color);
	}

	public final String id, name, description;
	public final Slot slot;
	public final Rarity rarity;
	public final int color;
	public final Anchor anchor;
	public final boolean animated;
	final Model model;

	Cosmetic(String id, String name, String description, Slot slot, Rarity rarity, int color, Anchor anchor, boolean animated, Model model) {
		this.id = id;
		this.name = name;
		this.description = description;
		this.slot = slot;
		this.rarity = rarity;
		this.color = color;
		this.anchor = anchor;
		this.animated = animated;
		this.model = model;
	}

	public boolean isCape() {
		return slot == Slot.CAPE;
	}

	public void build(Mesh mesh, double time, int tint) {
		if (model != null) model.build(mesh, time, tint);
	}
}
