package saturn;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

final class MenuScreen extends Screen {
	MenuScreen() {
		super(Component.literal("Saturn Client"));
	}

	@Override
	protected void init() {
		Feature[] features = Feature.values();
		for (int i = 0; i < features.length; i++) {
			Feature feature = features[i];
			int x = width / 2 - 155 + (i % 2) * 160;
			int y = 40 + (i / 2) * 24;
			addRenderableWidget(Button.builder(text(feature), button -> {
				feature.enabled = !feature.enabled;
				button.setMessage(text(feature));
				SaturnClient.apply(feature);
				Config.save();
			}).bounds(x, y, 150, 20).build());
		}
		addRenderableWidget(Button.builder(Component.literal("Done"), button -> onClose())
				.bounds(width / 2 - 75, 40 + ((features.length + 1) / 2) * 24 + 8, 150, 20).build());
	}

	private static Component text(Feature feature) {
		return Component.literal(feature.label + ": " + (feature.enabled ? "ON" : "OFF"));
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		super.render(graphics, mouseX, mouseY, partialTick);
		graphics.drawCenteredString(font, title, width / 2, 18, 0xFFE8C476);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
