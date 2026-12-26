package saturn.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.core.ClientAsset;
import net.minecraft.world.entity.player.PlayerSkin;
import net.minecraft.world.item.ItemStack;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import saturn.Config;
import saturn.Ui;
import saturn.cosmetics.CapeArt;
import saturn.cosmetics.Cosmetic;
import saturn.cosmetics.CosmeticLayer;
import saturn.cosmetics.Thumbnails;
import saturn.cosmetics.Wardrobe;

import java.util.List;
import java.util.Map;

/** Browse, try on and equip cosmetics, with a live 3D preview. */
public final class WardrobeScreen extends SaturnScreen {
	private static final String[] TABS = {"Wings", "Hats", "Capes", "Particles", "Pets", "Accessories"};
	private static final int PREVIEW_X = 8, PREVIEW_Y = 46, PREVIEW_W = 118, PREVIEW_H = 156;
	private static final int GRID_X = 132, GRID_Y = 46, GRID_W = 240, GRID_BOTTOM = 178, CARD_W = 57, CARD_H = 63;
	private static int tab;
	private Cosmetic selected;
	/** What the preview wears: the equipped items plus anything being tried on. */
	private Map<Cosmetic.Slot, Cosmetic> trying = Wardrobe.outfit();
	private float spin = 25, spinSpeed;
	private float zoom = 1, zoomShown = 1;
	private boolean spinning;
	private boolean touched;
	private final long shownAt = System.currentTimeMillis();
	private long changed = System.currentTimeMillis();

	public WardrobeScreen(Screen parent) {
		super("Wardrobe", parent);
		select(tab);
	}

	private List<Cosmetic> items() {
		return Wardrobe.ALL.stream().filter(c -> switch (tab) {
			case 0 -> c.slot == Cosmetic.Slot.WINGS;
			case 1 -> c.slot == Cosmetic.Slot.HAT;
			case 2 -> c.slot == Cosmetic.Slot.CAPE;
			case 3 -> c.slot == Cosmetic.Slot.PARTICLES;
			case 4 -> c.slot == Cosmetic.Slot.PET;
			default -> c.slot.ordinal() >= Cosmetic.Slot.BACK.ordinal();
		}).toList();
	}

	private void select(int newTab) {
		tab = newTab;
		scroll = scrollTarget = 0;
		changed = System.currentTimeMillis();
		selected = items().stream().filter(Wardrobe::isEquipped).findFirst().orElse(items().get(0));
		// Turn towards the side the items are on.
		if (!touched) spin = tab == 0 || tab == 2 || tab == 5 ? 205 : 20;
	}

	@Override
	void draw(GuiGraphics g, int mouseX, int mouseY) {
		Ui.planet(g, 17, 14, 6);
		Ui.text(g, "Wardrobe", 34, 10, Ui.accent(), false);
		button(g, "Unequip all", W - 122, 7, 64, CARD, mouseX, mouseY, () -> {
			Wardrobe.clear();
			trying.clear();
			Config.save();
		});
		button(g, "Back", W - 54, 7, 46, CARD, mouseX, mouseY, this::onClose);

		float x = 8;
		for (int i = 0; i < TABS.length; i++) {
			int index = i;
			int w = Ui.width(TABS[i]) + 16;
			float on = Ui.toward("tab" + i, i == tab ? 1 : inside(mouseX, mouseY, (int) x, 27, w, 15) ? 0.35f : 0);
			Ui.round(g, x, 27, w, 15, 7, Ui.mix(0x60000000, Ui.alpha(Ui.accent(), 0xD0), on));
			Ui.center(g, TABS[i], (int) x + w / 2, 30, WHITE);
			zone("tab:" + TABS[i], (int) x, 27, w, 15, () -> select(index));
			x += w + 3;
		}

		preview(g, mouseX, mouseY);
		grid(g, mouseX, mouseY);
		details(g, mouseX, mouseY);
	}

	private void preview(GuiGraphics g, int mouseX, int mouseY) {
		Ui.round(g, PREVIEW_X, PREVIEW_Y, PREVIEW_W, PREVIEW_H, 9, 0xFF2A2650);
		Ui.round(g, PREVIEW_X + 1, PREVIEW_Y + 1, PREVIEW_W - 2, PREVIEW_H - 2, 8, 0xFF12102A);
		// A soft stage under the player.
		for (int i = 4; i >= 1; i--) {
			Ui.round(g, PREVIEW_X + PREVIEW_W / 2f - 10 - i * 8, PREVIEW_Y + PREVIEW_H - 22 - i * 1.5f, 20 + i * 16, 8 + i * 3, 4 + i * 1.5f,
					Ui.alpha(Ui.accent(), 14));
		}
		zoomShown += (zoom - zoomShown) * 0.25f;
		if (!spinning) {
			spin += spinSpeed;
			spinSpeed *= 0.92f;
		}
		LocalPlayer player = minecraft.player;
		if (player == null) {
			Ui.center(g, "Join a world to", PREVIEW_X + PREVIEW_W / 2, PREVIEW_Y + 62, GREY);
			Ui.center(g, "see yourself in 3D", PREVIEW_X + PREVIEW_W / 2, PREVIEW_Y + 74, GREY);
		} else {
			entity(g, player);
		}
		button(g, "-", PREVIEW_X, PREVIEW_Y + PREVIEW_H + 4, 22, CARD, mouseX, mouseY, () -> zoom = Math.max(0.6f, zoom - 0.25f));
		button(g, "+", PREVIEW_X + 24, PREVIEW_Y + PREVIEW_H + 4, 22, CARD, mouseX, mouseY, () -> zoom = Math.min(2.5f, zoom + 0.25f));
		button(g, "Turn", PREVIEW_X + 48, PREVIEW_Y + PREVIEW_H + 4, 34, CARD, mouseX, mouseY, () -> {
			touched = true;
			spinSpeed = 14.4f;
		});
		button(g, "Reset", PREVIEW_X + 84, PREVIEW_Y + PREVIEW_H + 4, 34, CARD, mouseX, mouseY, () -> {
			zoom = 1;
			spin = 205;
			spinSpeed = 0;
			trying = Wardrobe.outfit();
		});
		press("preview", PREVIEW_X, PREVIEW_Y, PREVIEW_W, PREVIEW_H, mx -> {
			spinning = true;
			touched = true;
			spinSpeed = 0;
		});
	}

	private void entity(GuiGraphics g, LocalPlayer player) {
		@SuppressWarnings("unchecked")
		EntityRenderer<LocalPlayer, ?> renderer = (EntityRenderer<LocalPlayer, ?>) (Object) minecraft.getEntityRenderDispatcher().getRenderer(player);
		EntityRenderState raw = renderer.createRenderState(player, 1.0f);
		if (!(raw instanceof AvatarRenderState state)) return;
		state.lightCoords = 0x00F000F0;
		state.shadowPieces.clear();
		state.outlineColor = 0;
		state.nameTag = null;
		state.bodyRot = 180 + spin;
		state.yRot = 0;
		state.xRot = 0;
		state.walkAnimationSpeed = 0;
		state.isCrouching = false;
		state.boundingBoxHeight /= state.scale;
		state.boundingBoxWidth /= state.scale;
		state.scale = 1;
		state.setData(CosmeticLayer.OUTFIT, trying);
		Cosmetic cape = trying.get(Cosmetic.Slot.CAPE);
		state.showCape = cape != null;
		PlayerSkin skin = state.skin;
		if (cape != null) {
			var id = CapeArt.texture(cape, Wardrobe.capeColor(cape), Wardrobe.time());
			ClientAsset.ResourceTexture texture = new ClientAsset.ResourceTexture(id, id);
			state.skin = new PlayerSkin(skin.body(), texture, texture, skin.model(), skin.secure());
			state.chestEquipment = ItemStack.EMPTY;
		}
		Quaternionf tilt = new Quaternionf().rotateX(0.12f);
		Quaternionf rotation = new Quaternionf().rotateZ((float) Math.PI).mul(tilt);
		// Screen coordinates of the preview box; this call ignores the panel transform.
		double[] a = toScreen(PREVIEW_X + 2, PREVIEW_Y + 2), b = toScreen(PREVIEW_X + PREVIEW_W - 2, PREVIEW_Y + PREVIEW_H - 2);
		float size = (float) (b[1] - a[1]) * 0.33f * zoomShown;
		Vector3f offset = new Vector3f(0, state.boundingBoxHeight / 2 + 0.12f, 0);
		g.submitEntityRenderState(state, size, offset, rotation, tilt, (int) a[0], (int) a[1], (int) b[0], (int) b[1]);
	}

	private void grid(GuiGraphics g, int mouseX, int mouseY) {
		List<Cosmetic> items = items();
		int offset = Math.round(scroll);
		float appear = Math.min(1, (System.currentTimeMillis() - changed) / 200f);
		int slide = Math.round((1 - appear) * (1 - appear) * 14);
		int pixels = Math.max(16, Math.min(160, (int) (38 * fit() * minecraft.getWindow().getGuiScale())));
		clip(g, GRID_X, GRID_Y, GRID_W, GRID_BOTTOM);
		for (int i = 0; i < items.size(); i++) {
			Cosmetic c = items.get(i);
			int x = GRID_X + (i % 4) * (CARD_W + 4);
			int y = GRID_Y + (i / 4) * (CARD_H + 4) - offset + slide;
			if (y > GRID_BOTTOM || y + CARD_H < GRID_Y) continue;
			boolean hover = inside(mouseX, mouseY, x, y, CARD_W, CARD_H) && mouseY >= GRID_Y && mouseY < GRID_BOTTOM;
			float lit = Ui.toward("item" + c.id, c == selected ? 1 : hover ? 0.5f : 0);
			Ui.round(g, x, y, CARD_W, CARD_H, 8, Ui.mix(Ui.alpha(c.rarity.color, 0x55), c.rarity.color, lit));
			Ui.round(g, x + 1, y + 1, CARD_W - 2, CARD_H - 2, 7, Ui.mix(Ui.CARD, Ui.CARD_HOVER, lit));
			int grow = Math.round(lit * 2);
			int size = 38 + grow * 2;
			var id = Thumbnails.of(c, pixels);
			g.blit(RenderPipelines.GUI_TEXTURED, id, x + (CARD_W - size) / 2, y + 6 - grow, 0f, 0f, size, size, pixels, pixels, pixels, pixels);
			Ui.center(g, Ui.trim(c.name, CARD_W - 6), x + CARD_W / 2, y + 48, WHITE);
			Ui.round(g, x + 12, y + CARD_H - 4, CARD_W - 24, 1.5f, 0.75f, c.rarity.color);
			if (Wardrobe.isEquipped(c)) {
				Ui.dot(g, x + CARD_W - 7, y + 7, 4, ON);
				Ui.dot(g, x + CARD_W - 7, y + 7, 1.6f, WHITE);
			}
			zone("item:" + c.id, x, y, CARD_W, CARD_H, () -> {
				selected = c;
				trying.put(c.slot, c);
			});
		}
		unclip(g);
		maxScroll = Math.max(0, (items.size() + 3) / 4 * (CARD_H + 4) - 4 - (GRID_BOTTOM - GRID_Y));
		if (maxScroll > 0) {
			float track = GRID_BOTTOM - GRID_Y;
			float thumb = Math.max(18, track * track / (track + maxScroll));
			Ui.round(g, W - 5, GRID_Y + (track - thumb) * Math.min(1, scroll / maxScroll), 2.5f, thumb, 1.25f, Ui.accent());
		}
	}

	private void details(GuiGraphics g, int mouseX, int mouseY) {
		Cosmetic c = selected;
		int y = GRID_BOTTOM + 5;
		Ui.round(g, GRID_X, y, GRID_W, H - y - 7, 9, 0x70000000);
		Ui.text(g, c.name, GRID_X + 8, y + 5, WHITE, false);
		Ui.text(g, c.rarity.label, GRID_X + 14 + Ui.width(c.name), y + 5, c.rarity.color, false);
		Ui.text(g, Ui.trim(c.description, GRID_W - 16), GRID_X + 8, y + 16, GREY, false);
		boolean equipped = Wardrobe.isEquipped(c);
		boolean shown = trying.get(c.slot) == c;
		button(g, equipped ? "Unequip" : "Equip", GRID_X + 6, y + 27, 62, equipped ? OFF : ON, mouseX, mouseY, () -> {
			if (equipped) {
				Wardrobe.unequip(c.slot);
				trying.remove(c.slot);
			} else {
				Wardrobe.equip(c);
				trying.put(c.slot, c);
			}
			Config.save();
		});
		button(g, shown ? "Hide" : "Preview", GRID_X + 72, y + 27, 54, CARD, mouseX, mouseY, () -> {
			if (shown) trying.remove(c.slot);
			else trying.put(c.slot, c);
		});
		int tint = Wardrobe.tintIndex(c);
		button(g, "Colour: " + Wardrobe.COLOR_NAMES[tint], GRID_X + 130, y + 27, GRID_W - 136, CARD, mouseX, mouseY, () -> {
			Wardrobe.setTint(c.id, tint + 1);
			Config.save();
		});
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
		if (spinning) {
			spinSpeed = (float) dx * 1.6f;
			spin += (float) dx * 1.6f;
			return true;
		}
		return super.mouseDragged(event, dx, dy);
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent event) {
		spinning = false;
		return super.mouseReleased(event);
	}

	@Override
	public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
		if (inside(localX(x), localY(y), PREVIEW_X, PREVIEW_Y, PREVIEW_W, PREVIEW_H)) {
			zoom = (float) Math.max(0.6, Math.min(2.5, zoom + scrollY * 0.15));
			return true;
		}
		return super.mouseScrolled(x, y, scrollX, scrollY);
	}

	/** For the game test. */
	public float spin() {
		return spin;
	}
}
