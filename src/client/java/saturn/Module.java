package saturn;

import net.minecraft.client.gui.GuiGraphics;

import java.util.ArrayList;
import java.util.List;

/** A feature that can be switched on and off. HUD modules also have a size and a position. */
public class Module {
	public enum Category { HUD, PVP, VISUAL }

	public final String id;
	public final String name;
	public final String description;
	public final Category category;
	public final boolean initiallyEnabled;
	public boolean enabled;
	public final List<Setting> settings = new ArrayList<>();

	/** Position as a fraction of the free space, so it survives resolution and GUI scale changes. */
	public double x, y;
	public double scale = 1;
	private final double initialX, initialY;
	private final Painter painter;

	/** Draws a HUD module at 0,0 and returns its width and height, or null when there is nothing to show. */
	public interface Painter {
		int[] paint(Module module, GuiGraphics graphics, boolean preview);
	}

	Module(String id, String name, String description, Category category, boolean enabled, double x, double y, Painter painter) {
		this.id = id;
		this.name = name;
		this.description = description;
		this.category = category;
		this.initiallyEnabled = enabled;
		this.enabled = enabled;
		this.x = this.initialX = x;
		this.y = this.initialY = y;
		this.painter = painter;
	}

	Module with(Setting... more) {
		settings.addAll(List.of(more));
		return this;
	}

	public boolean isHud() {
		return painter != null;
	}

	public Setting get(String key) {
		for (Setting s : settings) if (s.id.equals(key)) return s;
		throw new IllegalArgumentException(id + " has no setting " + key);
	}

	public int[] paint(GuiGraphics graphics, boolean preview) {
		return painter.paint(this, graphics, preview);
	}

	public void reset() {
		enabled = initiallyEnabled;
		x = initialX;
		y = initialY;
		scale = 1;
		for (Setting s : settings) s.set(s.initial);
	}
}
