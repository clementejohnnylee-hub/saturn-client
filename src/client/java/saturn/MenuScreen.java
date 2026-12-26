package saturn;

import net.minecraft.client.CloudStatus;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ParticleStatus;

import java.util.ArrayList;
import java.util.List;

/** A side rail picks the section; the rest of the panel shows it. */
final class MenuScreen extends Screen {
	private static final int RAIL = 66;

	private record Box(int x, int y, int w, int h, Runnable action) {
		boolean has(double mx, double my) {
			return mx >= x && mx < x + w && my >= y && my < y + h;
		}
	}

	private final Screen parent;
	private final List<Box> boxes = new ArrayList<>();
	private String section = "Mods";
	private Feature.Category category;
	private int page;
	private boolean boosted;
	private final long opened = System.currentTimeMillis();

	MenuScreen(Screen parent) {
		super(Component.literal("Saturn Client"));
		this.parent = parent;
	}

	private int panelWidth() {
		return Math.min(width - 8, 400);
	}

	private int panelHeight() {
		return Math.min(height - 8, 220);
	}

	@Override
	public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
		if (minecraft.level == null) Theme.background(g, width, height);
		else g.fill(0, 0, width, height, 0x90070716);
	}

	@Override
	public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
		super.render(g, mouseX, mouseY, partialTick);
		boxes.clear();
		int left = (width - panelWidth()) / 2;
		float open = Math.min(1F, (System.currentTimeMillis() - opened) / 220F);
		int top = (height - panelHeight()) / 2 + Math.round((1 - open) * (1 - open) * 14);
		Smooth.round(g, left, top, panelWidth(), panelHeight(), 8, Theme.PANEL);
		g.fill(left + RAIL, top + 6, left + RAIL + 1, top + panelHeight() - 6, Theme.accent.color);
		Theme.saturn(g, left + RAIL / 2, top + 20, 9);

		String[] sections = {"Mods", "Capes", "Settings"};
		for (int i = 0; i < sections.length; i++) {
			String name = sections[i];
			button(g, name, left + 5, top + 42 + i * 22, RAIL - 10, 18, name.equals(section), mouseX, mouseY, () -> section = name);
		}
		button(g, "Edit HUD", left + 5, top + panelHeight() - 44, RAIL - 10, 18, false, mouseX, mouseY, () -> {
			if (minecraft.level != null) minecraft.setScreen(new HudEditorScreen(this));
		});
		button(g, "Done", left + 5, top + panelHeight() - 22, RAIL - 10, 18, false, mouseX, mouseY, this::onClose);

		int x = left + RAIL + 7;
		int w = panelWidth() - RAIL - 13;
		int bottom = top + panelHeight() - 6;
		switch (section) {
			case "Mods" -> mods(g, x, top + 6, w, bottom, mouseX, mouseY);
			case "Capes" -> capes(g, x, top + 6, w, mouseX, mouseY);
			default -> settings(g, x, top + 6, w, mouseX, mouseY);
		}
	}

	private void mods(GuiGraphics g, int x, int y, int w, int bottom, int mouseX, int mouseY) {
		Feature.Category[] categories = {null, Feature.Category.HUD, Feature.Category.PVP, Feature.Category.VISUAL};
		String[] names = {"All", "HUD", "PvP", "Visual"};
		for (int i = 0; i < 4; i++) {
			Feature.Category c = categories[i];
			button(g, names[i], x + i * (w / 4), y, w / 4 - 3, 16, c == category, mouseX, mouseY, () -> {
				category = c;
				page = 0;
			});
		}
		List<Feature> shown = new ArrayList<>();
		for (Feature f : Feature.values()) if (category == null || f.category == category) shown.add(f);
		int pages = Math.max(1, (shown.size() + 8) / 9);
		page = Math.floorMod(page, pages);
		int cardWidth = (w - 8) / 3;
		int cardHeight = (bottom - y - 40) / 3;
		for (int i = page * 9; i < Math.min(shown.size(), page * 9 + 9); i++) {
			Feature f = shown.get(i);
			int n = i - page * 9;
			int cx = x + (n % 3) * (cardWidth + 4);
			int cy = y + 20 + (n / 3) * cardHeight;
			int ch = cardHeight - 4;
			card(g, cx, cy, cardWidth, ch, font.plainSubstrByWidth(f.label, cardWidth - 4),
					f.enabled ? "ON" : "OFF", f.enabled, mouseX, mouseY, () -> {
						f.enabled = !f.enabled;
						SaturnClient.apply(f);
						Config.save();
					});
		}
		if (pages > 1) {
			button(g, "<", x, bottom - 16, 30, 16, false, mouseX, mouseY, () -> page--);
			button(g, ">", x + w - 30, bottom - 16, 30, 16, false, mouseX, mouseY, () -> page++);
			g.drawCenteredString(font, (page + 1) + " / " + pages, x + w / 2, bottom - 12, Theme.MUTED);
		}
	}

	private void capes(GuiGraphics g, int x, int y, int w, int mouseX, int mouseY) {
		g.drawString(font, "Saturn capes (only you see them)", x, y + 4, Theme.MUTED, false);
		Cape[] capes = Cape.values();
		int cardWidth = (w - 8) / 3;
		for (int i = 0; i < capes.length; i++) {
			Cape cape = capes[i];
			int cx = x + (i % 3) * (cardWidth + 4);
			int cy = y + 18 + (i / 3) * 84;
			boolean on = cape == Cape.selected;
			card(g, cx, cy, cardWidth, 80, "", on ? "WEARING" : cape.label, on, mouseX, mouseY, () -> {
				Cape.selected = cape;
				Config.save();
			});
			if (cape == Cape.NONE) {
				g.drawCenteredString(font, "None", cx + cardWidth / 2, cy + 28, Theme.MUTED);
			} else {
				g.blit(RenderPipelines.GUI_TEXTURED, cape.texture(), cx + cardWidth / 2 - 20, cy + 1,
						1.0F, 1.0F, 40, 64, 10, 16, 64, 32);
			}
		}
	}

	private void settings(GuiGraphics g, int x, int y, int w, int mouseX, int mouseY) {
		button(g, "Theme: " + Theme.accent.label, x, y, w, 20, false, mouseX, mouseY, () -> {
			Theme.accent = Theme.Accent.values()[(Theme.accent.ordinal() + 1) % Theme.Accent.values().length];
			Config.save();
		});
		button(g, "Saturn main menu: " + (Config.customTitle ? "ON" : "OFF"), x, y + 24, w, 20, false, mouseX, mouseY, () -> {
			Config.customTitle = !Config.customTitle;
			Config.save();
		});
		button(g, "HUD backgrounds: " + (Config.hudBackground ? "ON" : "OFF"), x, y + 48, w, 20, false, mouseX, mouseY, () -> {
			Config.hudBackground = !Config.hudBackground;
			Config.save();
		});
		button(g, boosted ? "FPS Boost applied" : "Apply FPS Boost", x, y + 72, w, 20, boosted, mouseX, mouseY, this::boost);
	}

	/** Lowers the heavier video settings. They can be raised again in Video Settings. */
	private void boost() {
		var o = minecraft.options;
		o.renderDistance().set(6);
		o.simulationDistance().set(5);
		o.particles().set(ParticleStatus.MINIMAL);
		o.cloudStatus().set(CloudStatus.OFF);
		o.entityShadows().set(false);
		o.enableVsync().set(false);
		o.save();
		boosted = true;
	}

	private void card(GuiGraphics g, int x, int y, int w, int h, String title, String status, boolean on,
			int mouseX, int mouseY, Runnable action) {
		Box box = new Box(x, y, w, h, action);
		boxes.add(box);
		String key = section + ":" + (title.isEmpty() ? status + x + "," + y : title);
		float hover = Smooth.toward(key + ":hover", box.has(mouseX, mouseY) ? 1 : 0);
		float active = Smooth.toward(key + ":on", on ? 1 : 0);
		Smooth.round(g, x, y, w, h, 5, Smooth.mix(Theme.CARD, Theme.CARD_HOVER, hover));
		Smooth.round(g, x + 3, y + h - 13, w - 6, 11, 5, Smooth.mix(Theme.OFF, Theme.accent.color, active));
		g.drawCenteredString(font, title, x + w / 2, y + Math.max(1, (h - 21) / 2), Theme.WHITE);
		g.drawCenteredString(font, status, x + w / 2, y + h - 11, Theme.WHITE);
	}

	private void button(GuiGraphics g, String label, int x, int y, int w, int h, boolean selected,
			int mouseX, int mouseY, Runnable action) {
		Box box = new Box(x, y, w, h, action);
		boxes.add(box);
		String key = "button:" + x + "," + y + "," + w;
		float hover = Smooth.toward(key + ":hover", box.has(mouseX, mouseY) ? 1 : 0);
		float active = Smooth.toward(key + ":on", selected ? 1 : 0);
		int base = Smooth.mix(Theme.CARD, Theme.OFF, active);
		Smooth.round(g, x, y, w, h, 5, Smooth.mix(base, Theme.CARD_HOVER, hover));
		int line = Math.round((w - 12) * active);
		if (line > 0) g.fill(x + (w - line) / 2, y + h - 2, x + (w + line) / 2, y + h - 1, Theme.accent.color);
		g.drawCenteredString(font, label, x + w / 2, y + (h - 8) / 2, Theme.WHITE);
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		if (event.button() == 0) {
			for (Box box : boxes) {
				if (box.has(event.x(), event.y())) {
					box.action().run();
					return true;
				}
			}
		}
		return super.mouseClicked(event, doubleClick);
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
		page -= (int) Math.signum(scrollY);
		return true;
	}

	@Override
	public void onClose() {
		minecraft.setScreen(parent);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
