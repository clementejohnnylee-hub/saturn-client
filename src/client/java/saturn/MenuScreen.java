package saturn;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

/** A side rail picks the section; the list beside it scrolls by dragging or the wheel. */
final class MenuScreen extends Screen {
	private static final int RAIL = 78;
	private static final String[] SECTIONS = {"HUD", "PvP", "Visual", "Boost", "Capes", "Style"};

	private record Box(int x, int y, int w, int h, Runnable action) {
		boolean has(double mx, double my) {
			return mx >= x && mx < x + w && my >= y && my < y + h;
		}
	}

	private final Screen parent;
	private final List<Box> boxes = new ArrayList<>();
	private final long opened = System.currentTimeMillis();
	private static String section = "HUD";
	private Performance applied;
	private int scroll;
	private int maxScroll;
	private double dragged;
	private Box pressed;
	private int clipTop;
	private int clipBottom;

	MenuScreen(Screen parent) {
		super(Component.literal("Saturn Client"));
		this.parent = parent;
	}

	@Override
	public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
		if (minecraft.level == null) Theme.background(g, width, height);
		else g.fillGradient(0, 0, width, height, 0x80070716, 0xC01D1240);
	}

	@Override
	public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
		super.render(g, mouseX, mouseY, partialTick);
		boxes.clear();
		clipTop = 0;
		clipBottom = height;
		int pw = Math.min(width - 8, 430);
		int ph = Math.min(height - 8, 250);
		int left = (width - pw) / 2;
		float open = Math.min(1F, (System.currentTimeMillis() - opened) / 260F);
		int top = (height - ph) / 2 + Math.round((1 - open) * (1 - open) * (1 - open) * 30);

		Smooth.round(g, left - 1, top - 1, pw + 2, ph + 2, 11, Theme.accent.color & 0x00FFFFFF | 0x70000000);
		Smooth.round(g, left, top, pw, ph, 10, Theme.PANEL);
		Smooth.round(g, left + 4, top + 4, RAIL - 6, ph - 8, 8, 0x60000000);
		Theme.saturn(g, left + RAIL / 2 + 1, top + 19, 8);
		g.drawCenteredString(font, "SATURN", left + RAIL / 2 + 1, top + 34, Theme.accent.color);

		int step = Math.min(22, (ph - 72) / SECTIONS.length);
		for (int i = 0; i < SECTIONS.length; i++) {
			String name = SECTIONS[i];
			button(g, name, left + 8, top + 46 + i * step, RAIL - 14, step - 3, name.equals(section), mouseX, mouseY, () -> {
				section = name;
				scroll = 0;
			});
		}
		button(g, "Edit HUD", left + 8, top + ph - 22, RAIL - 14, 16, false, mouseX, mouseY, () -> {
			if (minecraft.level != null) minecraft.setScreen(new HudEditorScreen(this));
		});

		int x = left + RAIL + 4;
		int w = pw - RAIL - 10;
		g.drawString(font, title(), x + 2, top + 9, Theme.WHITE, true);
		button(g, "X", left + pw - 22, top + 5, 16, 16, false, mouseX, mouseY, this::onClose);

		clipTop = top + 26;
		clipBottom = top + ph - 6;
		g.enableScissor(x, clipTop, x + w, clipBottom);
		int y = clipTop - scroll;
		int end = switch (section) {
			case "Boost" -> boost(g, x, y, w, mouseX, mouseY);
			case "Capes" -> capes(g, x, y, w, mouseX, mouseY);
			case "Style" -> style(g, x, y, w, mouseX, mouseY);
			default -> mods(g, x, y, w, mouseX, mouseY);
		};
		g.disableScissor();
		maxScroll = Math.max(0, end + scroll - clipBottom);
		scroll = Math.min(scroll, maxScroll);
		if (maxScroll > 0) {
			int track = clipBottom - clipTop;
			int thumb = Math.max(14, track * track / (track + maxScroll));
			int ty = clipTop + (track - thumb) * scroll / maxScroll;
			g.fill(left + pw - 4, ty, left + pw - 2, ty + thumb, Theme.accent.color);
		}
	}

	private String title() {
		return switch (section) {
			case "Boost" -> "FPS Boost";
			case "Capes" -> "Capes (only you see them)";
			case "Style" -> "Style";
			default -> section + " mods";
		};
	}

	private int mods(GuiGraphics g, int x, int y, int w, int mouseX, int mouseY) {
		int columns = w >= 250 ? 2 : 1;
		int cw = (w - 4 * (columns - 1)) / columns;
		int n = 0;
		for (Feature f : Feature.values()) {
			if (!f.category.name().equalsIgnoreCase(section)) continue;
			int cx = x + (n % columns) * (cw + 4);
			int cy = y + (n / columns) * 34;
			Box box = add(cx, cy, cw, 30, () -> {
				f.enabled = !f.enabled;
				SaturnClient.apply(f);
				Config.save();
			});
			float hover = Smooth.toward("mod:" + f.name() + ":hover", box.has(mouseX, mouseY) ? 1 : 0);
			float on = Smooth.toward("mod:" + f.name() + ":on", f.enabled ? 1 : 0);
			Smooth.round(g, cx, cy, cw, 30, 7, Smooth.mix(Theme.CARD, Theme.CARD_HOVER, hover));
			g.drawString(font, font.plainSubstrByWidth(f.label, cw - 36), cx + 7, cy + 5, Theme.WHITE, false);
			g.drawString(font, font.plainSubstrByWidth(f.about, cw - 36), cx + 7, cy + 17, Theme.MUTED, false);
			Smooth.round(g, cx + cw - 27, cy + 9, 22, 12, 6, Smooth.mix(Theme.OFF, Theme.accent.color, on));
			Smooth.round(g, cx + cw - 25 + Math.round(10 * on), cy + 11, 8, 8, 4, Theme.WHITE);
			n++;
		}
		return y + ((n + columns - 1) / columns) * 34;
	}

	private int boost(GuiGraphics g, int x, int y, int w, int mouseX, int mouseY) {
		g.drawString(font, "FPS now: " + minecraft.getFps(), x + 2, y, Theme.accent.color, false);
		y += 13;
		for (Performance p : Performance.values()) {
			boolean on = p == applied;
			Box box = add(x, y, w - 4, 30, () -> {
				p.apply();
				applied = p;
			});
			float hover = Smooth.toward("boost:" + p.name(), box.has(mouseX, mouseY) || on ? 1 : 0);
			Smooth.round(g, x, y, w - 4, 30, 7, Smooth.mix(Theme.CARD, Theme.CARD_HOVER, hover));
			Smooth.round(g, x + 4, y + 6, 3, 18, 1, on ? Theme.accent.color : Theme.OFF);
			g.drawString(font, p.label + (on ? "  - applied" : ""), x + 12, y + 5, Theme.WHITE, false);
			g.drawString(font, p.about, x + 12, y + 17, Theme.MUTED, false);
			y += 34;
		}
		return y;
	}

	private int capes(GuiGraphics g, int x, int y, int w, int mouseX, int mouseY) {
		Cape[] capes = Cape.values();
		int cw = (w - 12) / 3;
		for (int i = 0; i < capes.length; i++) {
			Cape cape = capes[i];
			int cx = x + (i % 3) * (cw + 4);
			int cy = y + (i / 3) * 90;
			boolean on = cape == Cape.selected;
			Box box = add(cx, cy, cw, 86, () -> {
				Cape.selected = cape;
				Config.save();
			});
			float glow = Smooth.toward("cape:" + i, on ? 1 : box.has(mouseX, mouseY) ? 0.5F : 0);
			Smooth.round(g, cx, cy, cw, 86, 7, Smooth.mix(Theme.CARD, Theme.OFF, glow));
			if (cape == Cape.NONE) {
				g.drawCenteredString(font, "-", cx + cw / 2, cy + 30, Theme.MUTED);
			} else {
				g.blit(RenderPipelines.GUI_TEXTURED, cape.texture(), cx + cw / 2 - 20, cy + 4,
						1.0F, 1.0F, 40, 64, 10, 16, 64, 32);
			}
			g.drawCenteredString(font, on ? "Wearing" : cape.label, cx + cw / 2, cy + 73, on ? Theme.accent.color : Theme.WHITE);
		}
		return y + ((capes.length + 2) / 3) * 90;
	}

	private int style(GuiGraphics g, int x, int y, int w, int mouseX, int mouseY) {
		button(g, "Theme: " + Theme.accent.label, x, y, w - 4, 22, true, mouseX, mouseY, () -> {
			Theme.accent = Theme.Accent.values()[(Theme.accent.ordinal() + 1) % Theme.Accent.values().length];
			Config.save();
		});
		button(g, "Saturn main menu: " + (Config.customTitle ? "ON" : "OFF"), x, y + 26, w - 4, 22, false, mouseX, mouseY, () -> {
			Config.customTitle = !Config.customTitle;
			Config.save();
		});
		button(g, "HUD backgrounds: " + (Config.hudBackground ? "ON" : "OFF"), x, y + 52, w - 4, 22, false, mouseX, mouseY, () -> {
			Config.hudBackground = !Config.hudBackground;
			Config.save();
		});
		return y + 76;
	}

	/** Registers a clickable area; areas scrolled out of view cannot be pressed. */
	private Box add(int x, int y, int w, int h, Runnable action) {
		Box box = new Box(x, y, w, h, action);
		int visibleTop = Math.max(y, clipTop);
		int visibleHeight = Math.min(y + h, clipBottom) - visibleTop;
		if (visibleHeight > 0) boxes.add(new Box(x, visibleTop, w, visibleHeight, action));
		return box;
	}

	private void button(GuiGraphics g, String label, int x, int y, int w, int h, boolean selected,
			int mouseX, int mouseY, Runnable action) {
		Box box = new Box(x, y, w, h, action);
		if (y >= clipBottom) return;
		boxes.add(box);
		String key = "button:" + x + "," + w + ":" + label;
		float hover = Smooth.toward(key + ":hover", box.has(mouseX, mouseY) ? 1 : 0);
		float active = Smooth.toward(key + ":on", selected ? 1 : 0);
		int base = Smooth.mix(Theme.CARD, Theme.accent.color & 0x00FFFFFF | 0x90000000, active);
		Smooth.round(g, x, y, w, h, 6, Smooth.mix(base, Theme.CARD_HOVER, hover * 0.7F));
		g.drawCenteredString(font, label, x + w / 2, y + (h - 8) / 2, Theme.WHITE);
	}

	// A press only counts on release, so that dragging the list does not toggle anything.
	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		if (event.button() != 0) return super.mouseClicked(event, doubleClick);
		dragged = 0;
		pressed = null;
		for (Box box : boxes) if (box.has(event.x(), event.y())) pressed = box;
		return true;
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
		dragged += Math.abs(dragY);
		scroll = Math.max(0, Math.min(maxScroll, scroll - (int) Math.round(dragY)));
		return true;
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent event) {
		if (pressed != null && dragged < 5 && pressed.has(event.x(), event.y())) pressed.action().run();
		pressed = null;
		return super.mouseReleased(event);
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
		scroll = Math.max(0, Math.min(maxScroll, scroll - (int) (scrollY * 20)));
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
