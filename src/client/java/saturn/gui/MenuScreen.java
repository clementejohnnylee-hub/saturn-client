package saturn.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.renderer.RenderPipelines;
import org.lwjgl.glfw.GLFW;
import saturn.Config;
import saturn.Cosmetics;
import saturn.Module;
import saturn.Modules;
import saturn.Performance;
import saturn.SaturnClient;
import saturn.Ui;

import java.util.Locale;

/** A side rail picks the section; the list beside it scrolls by dragging or the wheel. */
public final class MenuScreen extends SaturnScreen {
	private static final String[] SECTIONS = {"All", "HUD", "PvP", "Visual", "Boost", "Capes", "Style"};
	private static final int RAIL = 76, LEFT = RAIL + 8, LIST = W - LEFT - 8, TOP = 52, BOTTOM = H - 18;
	private static String section = "All";
	private String search = "";
	private Performance applied;
	private String hint = "";

	public MenuScreen(Screen parent) {
		super("Saturn Client", parent);
		section = "All";
	}

	@Override
	void draw(GuiGraphics g, int mouseX, int mouseY) {
		Ui.round(g, 5, 5, RAIL - 6, H - 10, 9, 0x70000000);
		Ui.planet(g, RAIL / 2f + 2, 20, 7);
		Ui.wordmark(g, RAIL / 2f + 2, 33, 7, Ui.accent());
		for (int i = 0; i < SECTIONS.length; i++) {
			String name = SECTIONS[i];
			int y = 48 + i * 24;
			float on = Ui.toward("rail" + name, name.equals(section) ? 1 : inside(mouseX, mouseY, 10, y, RAIL - 16, 20) ? 0.35f : 0);
			Ui.round(g, 10, y, RAIL - 16, 20, 7, Ui.alpha(Ui.accent(), (int) (on * 210)));
			Ui.center(g, name, RAIL / 2 + 2, y + 6, WHITE);
			zone(name, 10, y, RAIL - 16, 20, () -> {
				section = name;
				search = "";
				scroll = scrollTarget = 0;
			});
		}

		button(g, "Edit HUD", LEFT, 7, 62, CARD, mouseX, mouseY, () -> minecraft.setScreen(new HudEditorScreen(this)));
		button(g, "F3", LEFT + 66, 7, 28, CARD, mouseX, mouseY, () -> {
			if (minecraft.level == null) return;
			minecraft.setScreen(null);
			minecraft.debugEntries.setOverlayVisible(!minecraft.debugEntries.isOverlayVisible());
		});
		button(g, "Close", W - 54, 7, 46, CARD, mouseX, mouseY, this::onClose);

		boolean mods = section.equals("All") || section.equals("HUD") || section.equals("PvP") || section.equals("Visual") || !search.isEmpty();
		Ui.round(g, LEFT, 29, LIST, 18, 8, 0x80000000);
		String title = switch (section) {
			case "Boost" -> "FPS Boost - FPS now: " + minecraft.getFps();
			case "Capes" -> "Capes - only you can see them";
			case "Style" -> "Style";
			default -> "Type to search " + section.toLowerCase(Locale.ROOT).replace("all", "all") + " mods..";
		};
		Ui.text(g, search.isEmpty() ? title : "Search: " + search + "_", LEFT + 8, 34, search.isEmpty() ? GREY : WHITE, false);

		hint = "";
		int offset = Math.round(scroll);
		clip(g, LEFT, TOP, LIST, BOTTOM);
		int height;
		if (mods) height = mods(g, TOP - offset, mouseX, mouseY);
		else if (section.equals("Boost")) height = boost(g, TOP - offset, mouseX, mouseY);
		else if (section.equals("Capes")) height = capes(g, TOP - offset, mouseX, mouseY);
		else height = style(g, TOP - offset, mouseX, mouseY);
		unclip(g);

		maxScroll = Math.max(0, height - (BOTTOM - TOP));
		if (maxScroll > 0) {
			float track = BOTTOM - TOP;
			float thumb = Math.max(18, track * track / (track + maxScroll));
			Ui.round(g, W - 6, TOP + (track - thumb) * Math.min(1, scroll / maxScroll), 3, thumb, 1.5f, Ui.accent());
		}
		Ui.center(g, hint.isEmpty() ? "Drag the list to scroll" : hint, LEFT + LIST / 2, H - 13, GREY);
	}

	private int mods(GuiGraphics g, int y, int mouseX, int mouseY) {
		int cw = (LIST - 10) / 2;
		int n = 0;
		for (Module m : Modules.ALL) {
			boolean inSection = section.equals("All") || m.category.name().equalsIgnoreCase(section);
			if (search.isEmpty() ? !inSection : !m.name.toLowerCase(Locale.ROOT).contains(search.toLowerCase(Locale.ROOT))) continue;
			int x = LEFT + (n % 2) * (cw + 4);
			int cy = y + (n / 2) * 38;
			n++;
			if (cy > BOTTOM || cy + 34 < TOP) continue;
			boolean hover = inside(mouseX, mouseY, x, cy, cw, 34) && mouseY >= TOP && mouseY < BOTTOM;
			if (hover) hint = m.description;
			Ui.round(g, x, cy, cw, 34, 8, Ui.mix(Ui.CARD, Ui.CARD_HOVER, Ui.toward("card" + m.id, hover ? 1 : 0)));
			Ui.text(g, Ui.trim(m.name, cw - 38), x + 8, cy + 7, WHITE, false);
			Ui.text(g, Ui.trim(m.description, cw - 38), x + 8, cy + 20, GREY, false);
			Ui.toggle(g, x + cw - 28, cy + 5, Ui.toward("on" + m.id, m.enabled ? 1 : 0));
			zone("mod:" + m.id, x, cy, cw, 34, () -> {
				m.enabled = !m.enabled;
				SaturnClient.apply(m);
				Config.save();
			});
			if (!m.settings.isEmpty()) {
				Ui.round(g, x + cw - 28, cy + 21, 22, 9, 4.5f, Ui.OFF);
				for (int i = -1; i <= 1; i++) Ui.dot(g, x + cw - 17 + i * 5, cy + 25.5f, 1.3f, WHITE);
				zone("set:" + m.id, x + cw - 32, cy + 19, 30, 15, () -> minecraft.setScreen(new SettingsScreen(this, m)));
			}
		}
		if (n == 0) Ui.center(g, "No mods match", LEFT + LIST / 2, TOP + 50, GREY);
		return (n + 1) / 2 * 38;
	}

	private int boost(GuiGraphics g, int y, int mouseX, int mouseY) {
		int start = y;
		for (Performance p : Performance.values()) {
			boolean on = p == applied;
			float lit = Ui.toward("boost" + p, on || inside(mouseX, mouseY, LEFT, y, LIST - 8, 34) ? 1 : 0);
			Ui.round(g, LEFT, y, LIST - 8, 34, 8, Ui.mix(Ui.CARD, Ui.CARD_HOVER, lit));
			Ui.round(g, LEFT + 6, y + 8, 3, 18, 1.5f, on ? Ui.accent() : Ui.OFF);
			Ui.text(g, p.label + (on ? "  - applied" : ""), LEFT + 15, y + 7, WHITE, false);
			Ui.text(g, p.about, LEFT + 15, y + 20, GREY, false);
			zone("boost:" + p.label, LEFT, y, LIST - 8, 34, () -> {
				p.apply();
				applied = p;
			});
			y += 38;
		}
		return y - start;
	}

	private int capes(GuiGraphics g, int y, int mouseX, int mouseY) {
		int cw = (LIST - 16) / 4;
		int detail = Cosmetics.DETAIL;
		for (int i = 0; i < Cosmetics.NAMES.length; i++) {
			int index = i;
			int x = LEFT + (i % 4) * (cw + 4);
			int cy = y + (i / 4) * 82;
			boolean on = Cosmetics.selected() == i;
			float lit = Ui.toward("cape" + i, on ? 1 : inside(mouseX, mouseY, x, cy, cw, 78) ? 0.4f : 0);
			Ui.round(g, x, cy, cw, 78, 9, Ui.mix(Ui.CARD, Ui.alpha(Ui.accent(), 0x90), lit));
			if (i == 0) {
				Ui.center(g, "-", x + cw / 2, cy + 28, GREY);
			} else {
				g.blit(RenderPipelines.GUI_TEXTURED, Cosmetics.texture(i), x + cw / 2 - 17, cy + 7, (float) detail, (float) detail,
						34, 54, 10 * detail, 16 * detail, 64 * detail, 32 * detail);
			}
			Ui.center(g, Cosmetics.NAMES[i], x + cw / 2, cy + 66, WHITE);
			zone("cape:" + Cosmetics.NAMES[i], x, cy, cw, 78, () -> {
				Cosmetics.select(index);
				Config.save();
			});
		}
		return (Cosmetics.NAMES.length + 3) / 4 * 82;
	}

	private int style(GuiGraphics g, int y, int mouseX, int mouseY) {
		int w = LIST - 8;
		button(g, "Theme: " + Ui.ACCENT_NAMES[Math.floorMod(Ui.accent, Ui.ACCENT_NAMES.length)], LEFT, y + 2, w, Ui.alpha(Ui.accent(), 0xC0), mouseX, mouseY, () -> {
			Ui.accent = (Ui.accent + 1) % Ui.ACCENT_NAMES.length;
			Config.save();
		});
		button(g, "Smooth font: " + (Ui.smoothFont ? "ON" : "OFF"), LEFT, y + 24, w, CARD, mouseX, mouseY, () -> {
			Ui.smoothFont = !Ui.smoothFont;
			Config.save();
		});
		button(g, "Saturn main menu: " + (Config.customTitle ? "ON" : "OFF"), LEFT, y + 46, w, CARD, mouseX, mouseY, () -> {
			Config.customTitle = !Config.customTitle;
			Config.save();
		});
		return 66;
	}

	@Override
	public boolean charTyped(CharacterEvent event) {
		if (search.length() < 20) {
			search += Character.toString(event.codepoint());
			scroll = scrollTarget = 0;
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
}
