package saturn.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import org.lwjgl.glfw.GLFW;
import saturn.Draw;
import saturn.Module;
import saturn.Modules;
import saturn.SaturnClient;

import java.util.List;
import java.util.Locale;

public final class ModMenuScreen extends SaturnScreen {
	private static final String[] TABS = {"All", "HUD", "PvP", "Visual"};
	private int tab;
	private int page;
	private String search = "";

	public ModMenuScreen(Screen parent) {
		super("Saturn Client", parent);
	}

	private List<Module> shown() {
		return Modules.ALL.stream()
				.filter(m -> tab == 0 || m.category.ordinal() == tab - 1)
				.filter(m -> m.name.toLowerCase(Locale.ROOT).contains(search.toLowerCase(Locale.ROOT)))
				.toList();
	}

	@Override
	void draw(GuiGraphics g, int mouseX, int mouseY) {
		button(g, "Edit HUD", 110, 5, 60, CARD, mouseX, mouseY, () -> minecraft.setScreen(new HudEditorScreen(this)));
		button(g, "Cosmetics", 174, 5, 64, CARD, mouseX, mouseY, () -> minecraft.setScreen(new CosmeticsScreen(this)));
		button(g, "F3", 242, 5, 30, CARD, mouseX, mouseY, () -> {
			if (minecraft.level == null) return;
			minecraft.setScreen(null);
			minecraft.debugEntries.setOverlayVisible(!minecraft.debugEntries.isOverlayVisible());
		});
		button(g, "Close", W - 54, 5, 46, CARD, mouseX, mouseY, this::onClose);

		for (int i = 0; i < TABS.length; i++) {
			int index = i;
			button(g, TABS[i], 8 + i * 46, 30, 42, tab == i ? 0xFF8A713C : CARD, mouseX, mouseY, () -> {
				tab = index;
				page = 0;
			});
		}
		Draw.round(g, 200, 30, 152, 16, CARD);
		g.drawString(font, search.isEmpty() ? "Type to search..." : search + "_", 205, 34, search.isEmpty() ? GREY : WHITE, false);

		List<Module> list = shown();
		int pages = Math.max(1, (list.size() + 8) / 9);
		page = Math.min(page, pages - 1);
		for (int i = 0; i < 9 && page * 9 + i < list.size(); i++) {
			Module m = list.get(page * 9 + i);
			int x = 8 + (i % 3) * 116;
			int y = 50 + (i / 3) * 49;
			boolean hover = inside(mouseX, mouseY, x, y, 112, 46);
			Draw.round(g, x, y, 112, 46, hover ? HOVER : CARD);
			g.drawCenteredString(font, m.name, x + 56, y + 8, WHITE);
			boolean options = !m.settings.isEmpty();
			button(g, m.enabled ? "ENABLED" : "DISABLED", x + 4, y + 26, options ? 68 : 104, m.enabled ? ON : OFF, mouseX, mouseY, () -> {
				m.enabled = !m.enabled;
				SaturnClient.apply(m);
				saturn.Config.save();
			});
			if (options) button(g, "Set", x + 76, y + 26, 32, 0xFF44445C, mouseX, mouseY, () -> minecraft.setScreen(new SettingsScreen(this, m)));
			if (hover) g.drawCenteredString(font, m.description, W / 2, 200, GREY);
		}
		if (list.isEmpty()) g.drawCenteredString(font, "No mods match", W / 2, 110, GREY);

		if (pages > 1) {
			button(g, "<", 8, 199, 20, CARD, mouseX, mouseY, () -> page = Math.floorMod(page - 1, pages));
			button(g, ">", W - 28, 199, 20, CARD, mouseX, mouseY, () -> page = (page + 1) % pages);
			g.drawString(font, (page + 1) + "/" + pages, 32, 203, GREY, false);
		}
	}

	@Override
	public boolean charTyped(CharacterEvent event) {
		if (search.length() < 20) {
			search += Character.toString(event.codepoint());
			page = 0;
		}
		return true;
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (event.key() == GLFW.GLFW_KEY_BACKSPACE && !search.isEmpty()) {
			search = search.substring(0, search.length() - 1);
			return true;
		}
		return super.keyPressed(event);
	}

	@Override
	public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
		int pages = Math.max(1, (shown().size() + 8) / 9);
		page = Math.max(0, Math.min(pages - 1, page - (int) Math.signum(scrollY)));
		return true;
	}
}
