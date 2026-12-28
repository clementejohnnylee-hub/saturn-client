package saturn.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.input.KeyEvent;
import org.lwjgl.glfw.GLFW;
import saturn.Ui;

/** What Right Shift opens in a world: the logo, the mods button, and shortcuts either side of it. */
public final class HubScreen extends SaturnScreen {
	public HubScreen() {
		super("Saturn Client", null);
	}

	/** No panel, the world stays in view. */
	@Override
	void frame(GuiGraphics g) {
	}

	@Override
	public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
		g.fill(0, 0, width, height, 0x50000000);
	}

	@Override
	void draw(GuiGraphics g, int mouseX, int mouseY) {
		Icons.draw(g, Icons.Icon.PLANET, W / 2, 70, 56, WHITE);
		String name = "S A T U R N   C L I E N T";
		Ui.text(g, name, W / 2 - Ui.width(name) / 2, 102, WHITE, true);
		tile(g, "Edit HUD", Icons.Icon.MOVE, W / 2 - 72, 118, 24, mouseX, mouseY, () -> minecraft.setScreen(new HudEditorScreen(this)));
		tile(g, "Mods", null, W / 2 - 44, 118, 88, mouseX, mouseY, () -> minecraft.setScreen(new MenuScreen(this)));
		tile(g, "Wardrobe", Icons.Icon.SHIRT, W / 2 + 48, 118, 24, mouseX, mouseY, () -> minecraft.setScreen(new WardrobeScreen(this)));
	}

	private void tile(GuiGraphics g, String id, Icons.Icon icon, int x, int y, int w, int mouseX, int mouseY, Runnable action) {
		float lit = Ui.toward("hub" + id, inside(mouseX, mouseY, x, y, w, 24) ? 1 : 0);
		Ui.round(g, x, y, w, 24, 8, Ui.mix(0x50FFFFFF, 0xF0FFFFFF, lit));
		Ui.round(g, x + 1, y + 1, w - 2, 22, 7, Ui.mix(0xD0101115, 0xF0303139, lit));
		if (icon == null) Ui.center(g, id, x + w / 2, y + 8, WHITE);
		else Icons.draw(g, icon, x + w / 2, y + 12, 12, WHITE);
		zone(id, x, y, w, 24, action);
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		// The key that opened it closes it again.
		if (event.key() == GLFW.GLFW_KEY_RIGHT_SHIFT) {
			onClose();
			return true;
		}
		return super.keyPressed(event);
	}
}
