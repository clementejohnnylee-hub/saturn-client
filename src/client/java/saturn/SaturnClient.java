package saturn;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import org.lwjgl.glfw.GLFW;

public class SaturnClient implements ClientModInitializer {
	private static KeyMapping menuKey;
	private static KeyMapping zoomKey;
	private static MobEffectInstance fullbright;
	static String lastDeath;

	@Override
	public void onInitializeClient() {
		Config.load();
		Combat.register();

		KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("saturn", "main"));
		menuKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
				"key.saturn.menu", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, category));
		zoomKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
				"key.saturn.zoom", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_C, category));

		HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("saturn", "hud"), (graphics, delta) -> Hud.render(graphics));
		HudElementRegistry.replaceElement(VanillaHudElements.CROSSHAIR, vanilla -> (graphics, delta) -> {
			if (Feature.CROSSHAIR.enabled && Minecraft.getInstance().options.getCameraType().isFirstPerson()) {
				Hud.crosshair(graphics);
			} else {
				vanilla.render(graphics, delta);
			}
		});

		// A button in the pause menu, so touch players do not need a keyboard key.
		ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
			if (screen instanceof PauseScreen) {
				Screens.getButtons(screen).add(Button.builder(Component.literal("Saturn Mods"),
						button -> client.setScreen(new MenuScreen(screen))).bounds(4, 4, 90, 20).build());
			}
		});

		ClientTickEvents.END_CLIENT_TICK.register(SaturnClient::tick);
	}

	private static void tick(Minecraft mc) {
		if (Config.customTitle && mc.screen != null && mc.screen.getClass() == TitleScreen.class) mc.setScreen(new TitleMenuScreen());
		while (menuKey.consumeClick()) {
			if (mc.screen == null) mc.setScreen(new MenuScreen(null));
		}
		if (mc.player == null) return;
		Combat.tick(mc);
		if (mc.player.isDeadOrDying()) {
			lastDeath = mc.player.getBlockX() + " " + mc.player.getBlockY() + " " + mc.player.getBlockZ();
		}
		// Client-side night vision; never replaces a real night vision effect.
		MobEffectInstance current = mc.player.getEffect(MobEffects.NIGHT_VISION);
		if (Feature.FULLBRIGHT.enabled) {
			if (current == null) {
				fullbright = new MobEffectInstance(MobEffects.NIGHT_VISION, MobEffectInstance.INFINITE_DURATION, 0, false, false, false);
				mc.player.addEffect(fullbright);
			}
		} else if (current != null && current == fullbright) {
			mc.player.removeEffect(MobEffects.NIGHT_VISION);
			fullbright = null;
		}
	}

	/** Applies features that map onto a vanilla setting. */
	static void apply(Feature feature) {
		Minecraft mc = Minecraft.getInstance();
		if (feature == Feature.TOGGLE_SPRINT) mc.options.toggleSprint().set(feature.enabled);
		if (feature == Feature.TOGGLE_SNEAK) mc.options.toggleCrouch().set(feature.enabled);
	}

	static boolean isFullbrightEffect(MobEffectInstance effect) {
		return effect == fullbright;
	}

	/** 1 when not zooming, gliding up to 4 while the zoom key is held. */
	public static float zoomFactor() {
		boolean zooming = Feature.ZOOM.enabled && zoomKey != null && zoomKey.isDown();
		return 1 + 3 * Smooth.toward("zoom", zooming ? 1 : 0);
	}
}
