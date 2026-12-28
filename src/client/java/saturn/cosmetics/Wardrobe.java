package saturn.cosmetics;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static saturn.cosmetics.Cosmetic.Anchor.BODY;
import static saturn.cosmetics.Cosmetic.Anchor.HEAD;
import static saturn.cosmetics.Cosmetic.Anchor.ROOT;
import static saturn.cosmetics.Cosmetic.Rarity.COMMON;
import static saturn.cosmetics.Cosmetic.Rarity.EPIC;
import static saturn.cosmetics.Cosmetic.Rarity.LEGENDARY;
import static saturn.cosmetics.Cosmetic.Rarity.RARE;
import static saturn.cosmetics.Cosmetic.Slot.*;

/** The catalogue, what is equipped and the chosen colours. */
public final class Wardrobe {
	public static final List<Cosmetic> ALL = new ArrayList<>();
	public static final String[] COLOR_NAMES = {"Original", "Red", "Orange", "Gold", "Green", "Aqua", "Blue", "Purple", "Pink", "White", "Shadow", "Rainbow"};
	private static final int[] COLORS = {0, 0xFFE0445A, 0xFFF27C2E, 0xFFF2C14E, 0xFF3FBF6A, 0xFF39D3D3, 0xFF4F8DF7, 0xFF9D6BFF, 0xFFFF7EC0, 0xFFF2F0F7, 0xFF33303F};
	private static final Map<Cosmetic.Slot, Cosmetic> EQUIPPED = new EnumMap<>(Cosmetic.Slot.class);
	private static final Map<String, Integer> TINTS = new HashMap<>();

	static {
		add("wings_seraph", "Seraph Wings", "Layered white feathers that beat slowly.", WINGS, LEGENDARY, 0xFFF3F2FF, BODY, Shapes::seraph);
		add("wings_demon", "Nether Wings", "Torn crimson skin on black bone.", WINGS, EPIC, 0xFFA3202F, BODY, Shapes::demon);
		add("wings_dragon", "Elder Dragon", "Huge spined wings with three long fingers.", WINGS, LEGENDARY, 0xFF5B3A9E, BODY, Shapes::dragon);
		add("wings_monarch", "Monarch", "Quick butterfly wings with pearl spots.", WINGS, RARE, 0xFFF28C28, BODY, Shapes::butterfly);
		add("wings_clockwork", "Clockwork", "Steel blades driven by turning gears.", WINGS, EPIC, 0xFF39D3D3, BODY, Shapes::clockwork);
		add("wings_aurora", "Aurora Shards", "Floating crystals that glow in the dark.", WINGS, LEGENDARY, 0xFF5FE3C0, BODY, Shapes::aurora);

		add("hat_crown", "Ring Crown", "A jewelled crown for the outer planets.", HAT, LEGENDARY, 0xFFF2C14E, HEAD, Shapes::crown);
		add("hat_beanie", "Cozy Beanie", "Ribbed wool with a soft pompom.", HAT, COMMON, 0xFFC4455A, HEAD, Shapes::beanie);
		add("hat_tophat", "Top Hat", "Tilted, banded and very proper.", HAT, RARE, 0xFF23212E, HEAD, Shapes::topHat);
		add("hat_headphones", "Beat Phones", "Headphones with rings that pulse.", HAT, RARE, 0xFF9D6BFF, HEAD, Shapes::headphones);
		add("hat_cat", "Cat Ears", "Ears that twitch now and then.", HAT, COMMON, 0xFF2E2A36, HEAD, Shapes::catEars);
		add("hat_bunny", "Bunny Ears", "Tall floppy ears.", HAT, COMMON, 0xFFF4F1F6, HEAD, Shapes::bunnyEars);
		add("hat_knight", "Knight Helm", "Open steel helm with a waving plume.", HAT, EPIC, 0xFFA8AFC0, HEAD, Shapes::knightHelm);
		add("hat_witch", "Witch Hat", "A crooked hat with a lucky charm.", HAT, EPIC, 0xFF2C2440, HEAD, Shapes::witchHat);
		add("hat_santa", "Holiday Hat", "Warm red with a bouncing tip.", HAT, RARE, 0xFFD0303F, HEAD, Shapes::santaHat);

		cape("cape_saturn", "Saturn", "The ringed planet on deep space.", COMMON, 0xFFF7E7B8, false);
		cape("cape_nebula", "Nebula", "Violet clouds and pinprick stars.", COMMON, 0xFF7597DE, false);
		cape("cape_sunset", "Sunset", "A sun sinking into dusk.", COMMON, 0xFFFF512F, false);
		cape("cape_emerald", "Emerald", "Bold diagonal stripes.", COMMON, 0xFF0F9B6C, false);
		cape("cape_midnight", "Midnight", "Black with a bright trim.", COMMON, 0xFF5599FF, false);
		cape("cape_eclipse", "Eclipse", "A moon across a burning sun.", RARE, 0xFFFFC46B, false);
		cape("cape_titan", "Titan", "Orange hills under a pale sun.", RARE, 0xFFD9923F, false);
		cape("cape_galaxy", "Galaxy Flow", "A spiral galaxy that keeps turning.", LEGENDARY, 0xFF8B5CF6, true);
		cape("cape_lava", "Magma", "Molten cracks that flow.", EPIC, 0xFFF2561D, true);
		cape("cape_aurora", "Northern Lights", "Ribbons of light in motion.", EPIC, 0xFF3CE8A0, true);
		cape("cape_rain", "Code Rain", "Falling green symbols.", EPIC, 0xFF35E06B, true);
		cape("cape_hole_white", "Black Hole White", "A white-hot disc round a dark centre.", EPIC, 0xFFECEAF5, false);
		cape("cape_hole_ember", "Black Hole Ember", "The same pull, burning orange.", EPIC, 0xFFFF5A24, false);
		cape("cape_frame", "Crimson Frame", "A red border and diamond on black.", RARE, 0xFFE0242F, false);
		cape("cape_glitch", "Glitch", "Torn slices of colour that jump about.", EPIC, 0xFFFF4FD0, true);
		cape("cape_void", "Void Stars", "Specks of light in the dark.", RARE, 0xFF9C6BE0, false);
		cape("cape_burgundy", "Cross of Burgundy", "A ragged red cross on white.", COMMON, 0xFFC4202C, false);
		cape("cape_spain", "Spain", "Red and gold stripes.", COMMON, 0xFFC60B1E, false);

		add("fx_hearts", "Hearts", "Hearts drifting up around you.", PARTICLES, RARE, 0xFFFF5C8A, ROOT, Shapes::hearts);
		add("fx_stars", "Stardust", "Little five-pointed stars.", PARTICLES, RARE, 0xFFF2CE7E, ROOT, Shapes::stars);
		add("fx_flames", "Embers", "Rising sparks of fire.", PARTICLES, EPIC, 0xFFFF7A1F, ROOT, Shapes::flames);
		add("fx_sparkles", "Sparkles", "Bright four-point glints.", PARTICLES, COMMON, 0xFF8FE6FF, ROOT, Shapes::sparkles);
		add("fx_magic", "Arcane Spiral", "Two trails of magic circling you.", PARTICLES, LEGENDARY, 0xFFB06CFF, ROOT, Shapes::magic);
		add("fx_snow", "Snowfall", "Your own gentle snow.", PARTICLES, COMMON, 0xFFEAF6FF, ROOT, Shapes::snow);

		add("pet_saturn", "Mini Saturn", "A tiny ringed friend.", PET, LEGENDARY, 0xFFDDB97A, ROOT, Shapes::petSaturn);
		add("pet_slime", "Bouncy Slime", "Hops along beside you.", PET, COMMON, 0xFF6FD35A, ROOT, Shapes::petSlime);
		add("pet_ghost", "Boo", "A friendly floating ghost.", PET, RARE, 0xFFEDEBFA, ROOT, Shapes::petGhost);
		add("pet_bee", "Buzz", "A very busy bee.", PET, RARE, 0xFFF5C23B, ROOT, Shapes::petBee);
		add("pet_fox", "Fox Kit", "Wags its tail as it floats.", PET, EPIC, 0xFFE8772E, ROOT, Shapes::petFox);
		add("pet_dragon", "Baby Dragon", "Small wings, big attitude.", PET, LEGENDARY, 0xFF7A4FD0, ROOT, Shapes::petDragon);
		add("pet_bird", "Shoulder Chirp", "Perches on your shoulder and hops.", PET, RARE, 0xFF3FA9E8, BODY, Shapes::shoulderBird);
		add("pet_shoulderfox", "Shoulder Fox", "A pocket fox riding along.", PET, EPIC, 0xFFE8772E, BODY, Shapes::shoulderFox);

		add("back_swords", "Twin Blades", "Crossed swords with glowing cores.", BACK, EPIC, 0xFF5FD8FF, BODY, Shapes::swords);
		add("back_pack", "Explorer Pack", "Backpack with a bedroll.", BACK, COMMON, 0xFF9A6236, BODY, Shapes::backpack);
		add("back_shield", "Saturn Guard", "A shield bearing the ringed crest.", BACK, RARE, 0xFF31407A, BODY, Shapes::shield);
		add("back_jetpack", "Jetpack", "Twin boosters with live flames.", BACK, EPIC, 0xFFD0453C, BODY, Shapes::jetpack);
		add("back_crystals", "Orbit Crystals", "Gems that hover behind you.", BACK, LEGENDARY, 0xFFB06CFF, BODY, Shapes::crystals);
		add("face_kitsune", "Kitsune Mask", "Painted fox spirit mask.", FACE, EPIC, 0xFFD6303F, HEAD, Shapes::kitsune);
		add("face_visor", "Neon Visor", "A scanning light bar.", FACE, RARE, 0xFF39E8FF, HEAD, Shapes::visor);
		add("face_bandana", "Face Bandana", "Tied over nose and mouth.", FACE, COMMON, 0xFFB0303C, HEAD, Shapes::bandana);
		add("hat_headband", "Tail Bandana", "A headband with two loose ends.", HAT, RARE, 0xFF2D6CDF, HEAD, Shapes::headband);
		add("face_glasses", "Round Specs", "Thin round glasses.", FACE, COMMON, 0xFFC9A465, HEAD, Shapes::glasses);
		add("halo_angel", "Halo", "A floating ring of light.", HALO, RARE, 0xFFFFE08A, HEAD, Shapes::angelHalo);
		add("halo_saturn", "Saturn Ring", "Rings and a moon around your head.", HALO, LEGENDARY, 0xFFF2CE7E, HEAD, Shapes::saturnRing);
		add("halo_stars", "Star Circlet", "Six stars that circle above.", HALO, EPIC, 0xFFFFE680, HEAD, Shapes::starCrown);
		add("aura_flame", "Inferno Aura", "Flames circling your feet.", AURA, EPIC, 0xFFFF6A1F, ROOT, Shapes::flameAura);
		add("aura_runes", "Rune Circle", "An ancient seal under you.", AURA, LEGENDARY, 0xFF7FB8FF, ROOT, Shapes::runeCircle);
		add("aura_storm", "Storm Orbs", "Orbs trailing lightning.", AURA, EPIC, 0xFF8CD8FF, ROOT, Shapes::lightning);
	}

	private static void add(String id, String name, String description, Cosmetic.Slot slot, Cosmetic.Rarity rarity, int color,
			Cosmetic.Anchor anchor, Cosmetic.Model model) {
		ALL.add(new Cosmetic(id, name, description, slot, rarity, color, anchor, true, model));
	}

	private static void cape(String id, String name, String description, Cosmetic.Rarity rarity, int color, boolean animated) {
		ALL.add(new Cosmetic(id, name, description, CAPE, rarity, color, BODY, animated, null));
	}

	public static Cosmetic byId(String id) {
		for (Cosmetic c : ALL) if (c.id.equals(id)) return c;
		return null;
	}

	public static Cosmetic equipped(Cosmetic.Slot slot) {
		return EQUIPPED.get(slot);
	}

	public static boolean isEquipped(Cosmetic c) {
		return EQUIPPED.get(c.slot) == c;
	}

	public static void equip(Cosmetic c) {
		EQUIPPED.put(c.slot, c);
	}

	public static void unequip(Cosmetic.Slot slot) {
		EQUIPPED.remove(slot);
	}

	public static void clear() {
		EQUIPPED.clear();
	}

	/** A copy of what is worn now. */
	public static Map<Cosmetic.Slot, Cosmetic> outfit() {
		Map<Cosmetic.Slot, Cosmetic> copy = new EnumMap<>(Cosmetic.Slot.class);
		copy.putAll(EQUIPPED);
		return copy;
	}

	public static int tintIndex(Cosmetic c) {
		return TINTS.getOrDefault(c.id, 0);
	}

	public static void setTint(String id, int index) {
		TINTS.put(id, Math.floorMod(index, COLOR_NAMES.length));
	}

	public static Map<String, Integer> tints() {
		return TINTS;
	}

	/** The colour a cosmetic is drawn with right now. */
	public static int color(Cosmetic c) {
		int i = tintIndex(c);
		if (i == 0) return c.color;
		if (i < COLORS.length) return COLORS[i];
		return 0xFF000000 | net.minecraft.util.Mth.hsvToRgb((System.currentTimeMillis() % 4000) / 4000f, 0.65f, 1f);
	}

	/** Rainbow capes change colour in steps, so only a few textures are made. */
	public static int capeColor(Cosmetic c) {
		if (tintIndex(c) < COLORS.length) return color(c);
		return 0xFF000000 | net.minecraft.util.Mth.hsvToRgb((int) (System.currentTimeMillis() % 4800 / 600) / 8f, 0.65f, 1f);
	}

	public static double time() {
		return (System.nanoTime() / 1_000_000L % 3_600_000L) / 1000.0;
	}
}
