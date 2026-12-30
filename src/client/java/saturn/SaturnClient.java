package saturn;

import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.minecraft.client.gui.screens.DeathScreen;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.KeyMapping;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.debug.DebugScreenEntries;
import net.minecraft.client.gui.components.debug.DebugScreenEntry;
import net.minecraft.client.gui.components.debug.DebugScreenEntryStatus;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.renderer.fog.FogRenderer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import saturn.cosmetics.CosmeticLayer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import org.lwjgl.glfw.GLFW;
import saturn.gui.MenuScreen;
import saturn.gui.TitleMenuScreen;

public class SaturnClient implements ClientModInitializer {
	private static KeyMapping menuKey;
	private static KeyMapping zoomKey;
	private static KeyMapping stopwatchKey;
	private static KeyMapping copyKey;
	private static KeyMapping waypointKey;
	private static KeyMapping removeWaypointKey;
	private static MobEffectInstance fullbright;
	private static double zoomLevel = 4;
	private static float zoomNow = 1;
	private static long lastFrame;
	private static boolean cinematicApplied;
	private static boolean cinematicBefore;

	@Override
	public void onInitializeClient() {
		Modules.init();
		Config.load();
		zoomLevel = Modules.ZOOM.get("amount").get();

		KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("saturn", "main"));
		menuKey = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.saturn.menu", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, category));
		zoomKey = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.saturn.zoom", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_C, category));
		stopwatchKey = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.saturn.stopwatch", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_J, category));
		copyKey = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.saturn.copycoords", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_K, category));
		waypointKey = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.saturn.waypoint", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_B, category));
		removeWaypointKey = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.saturn.removewaypoint", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_N, category));

		// Under the Tab list, so names stay readable.
		HudElementRegistry.attachElementBefore(VanillaHudElements.PLAYER_LIST, Identifier.fromNamespaceAndPath("saturn", "hud"), (graphics, delta) -> Hud.render(graphics));
		HudElementRegistry.replaceElement(VanillaHudElements.CROSSHAIR, vanilla -> (graphics, delta) -> {
			Minecraft mc = Minecraft.getInstance();
			if (Modules.CROSSHAIR.enabled && mc.options.getCameraType().isFirstPerson() && !mc.debugEntries.isOverlayVisible()) {
				Hud.crosshair(graphics);
			} else {
				vanilla.render(graphics, delta);
			}
		});

		Tools.register();
		Updates.check();
		ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
			if (client.getCurrentServer() == null) return;
			Config.lastServer = client.getCurrentServer().ip;
			Config.save();
		});
		HudElementRegistry.replaceElement(VanillaHudElements.HOTBAR, vanilla -> (graphics, delta) -> {
			Minecraft mc = Minecraft.getInstance();
			if (Modules.HOTBAR.enabled && mc.player != null && !mc.player.isSpectator()) {
				int x = graphics.guiWidth() / 2 - 94, y = graphics.guiHeight() - 25;
				Ui.round(graphics, x, y, 188, 25, 6, 0xB0140E30);
				Ui.ring(graphics, x, y, 188, 25, 6, Ui.accent());
			}
			vanilla.render(graphics, delta);
		});
		ItemTooltipCallback.EVENT.register((stack, context, type, lines) -> {
			if (!Modules.TOOLTIPS.enabled) return;
			if (stack.isDamageableItem()) {
				lines.add(Component.literal("Durability " + (stack.getMaxDamage() - stack.getDamageValue()) + "/" + stack.getMaxDamage()).withStyle(ChatFormatting.GRAY));
			}
			var food = stack.get(DataComponents.FOOD);
			if (food != null) {
				lines.add(Component.literal(String.format(java.util.Locale.ROOT, "Food %d, saturation %.1f", food.nutrition(), food.saturation())).withStyle(ChatFormatting.GOLD));
			}
		});
		resizable(VanillaHudElements.SCOREBOARD, Modules.SCOREBOARD, 1, 0.5f);
		resizable(VanillaHudElements.BOSS_BAR, Modules.BOSS_BAR, 0.5f, 0);

		LivingEntityFeatureRendererRegistrationCallback.EVENT.register((type, renderer, helper, context) -> {
			if (renderer instanceof AvatarRenderer<?> avatar) helper.register(new CosmeticLayer(avatar));
		});
		// The potion module replaces the vanilla effect icons.
		HudElementRegistry.replaceElement(VanillaHudElements.STATUS_EFFECTS, vanilla -> (graphics, delta) -> {
			if (!Modules.POTIONS.enabled) vanilla.render(graphics, delta);
		});

		AttackEntityCallback.EVENT.register((player, level, hand, entity, hit) -> {
			if (level.isClientSide()) Stats.attack(entity);
			return InteractionResult.PASS;
		});

		// Touch players have no Right Shift key, so the menu is also a button.
		ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
			if (screen instanceof PauseScreen || screen instanceof TitleScreen && !Config.customTitle) {
				Screens.getButtons(screen).add(Button.builder(Component.literal("Saturn"), b -> client.setScreen(new MenuScreen(screen)))
						.bounds(width - 64, 4, 60, 20).build());
			}
		});

		DebugScreenEntry entry = (lines, level, clientChunk, serverChunk) -> {
			long on = Modules.ALL.stream().filter(m -> m.enabled).count();
			lines.addLine("Saturn Client 2.18: " + on + "/" + Modules.ALL.size() + " mods on, " + Stats.cps(0) + "|" + Stats.cps(1) + " CPS");
		};
		Identifier info = Identifier.fromNamespaceAndPath("saturn", "info");
		DebugScreenEntries.register(info, entry);
		// Show the line on F3 the first time only, so a later choice in F3+F6 is kept.
		ClientLifecycleEvents.CLIENT_STARTED.register(client -> {
			if (Config.debugLineAdded) return;
			client.debugEntries.setStatus(info, DebugScreenEntryStatus.IN_OVERLAY);
			Config.debugLineAdded = true;
			Config.save();
		});

		// The hidden buttons must not be tapped by accident while you watch.
		ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
			if (screen instanceof DeathScreen) ScreenMouseEvents.allowMouseClick(screen).register((s, click) -> !DeathCam.watching());
		});
		ClientTickEvents.END_CLIENT_TICK.register(SaturnClient::tick);
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> Badge.forget());
		ClientLifecycleEvents.CLIENT_STOPPING.register(client -> Config.save());
	}

	/** Scales or hides a vanilla HUD element around the given point of the screen. */
	private static void resizable(Identifier element, Module module, float anchorX, float anchorY) {
		HudElementRegistry.replaceElement(element, vanilla -> (graphics, delta) -> {
			if (!module.enabled) {
				vanilla.render(graphics, delta);
				return;
			}
			if (module.get("hide").on()) return;
			float x = graphics.guiWidth() * anchorX, y = graphics.guiHeight() * anchorY, size = (float) module.get("size").get();
			graphics.pose().pushMatrix();
			graphics.pose().translate(x, y);
			graphics.pose().scale(size, size);
			graphics.pose().translate(-x, -y);
			vanilla.render(graphics, delta);
			graphics.pose().popMatrix();
		});
	}

	private static void tick(Minecraft mc) {
		if (Config.customTitle && mc.screen != null && mc.screen.getClass() == TitleScreen.class) mc.setScreen(new TitleMenuScreen());
		while (menuKey.consumeClick()) {
			if (mc.screen == null) mc.setScreen(new saturn.gui.HubScreen());
		}
		Stats.tick(mc);
		DeathEffects.tick(mc);
		DeathCam.tick(mc);
		HitColor.update(mc);
		// The game's own fog switch: it returns the new state after flipping.
		boolean fog = !Modules.NO_FOG.enabled;
		if (FogRenderer.toggleFog() != fog) FogRenderer.toggleFog();
		while (waypointKey.consumeClick()) Waypoints.add(mc);
		while (removeWaypointKey.consumeClick()) Waypoints.removeNearest(mc);
		while (stopwatchKey.consumeClick()) Stats.pressStopwatch();
		while (copyKey.consumeClick()) {
			if (mc.player == null) continue;
			var pos = mc.player.blockPosition();
			mc.keyboardHandler.setClipboard(pos.getX() + " " + pos.getY() + " " + pos.getZ());
			mc.player.displayClientMessage(Component.literal("Coordinates copied"), true);
		}

		boolean cinematic = isZooming() && Modules.ZOOM.get("cinematic").on();
		if (cinematic && !cinematicApplied) {
			cinematicBefore = mc.options.smoothCamera;
			mc.options.smoothCamera = true;
			cinematicApplied = true;
		} else if (!cinematic && cinematicApplied) {
			mc.options.smoothCamera = cinematicBefore;
			cinematicApplied = false;
		}
		if (!zoomKey.isDown()) zoomLevel = Modules.ZOOM.get("amount").get();

		if (mc.player == null) {
			fullbright = null;
			return;
		}
		// Client-side night vision; never replaces a real night vision effect.
		MobEffectInstance current = mc.player.getEffect(MobEffects.NIGHT_VISION);
		if (Modules.FULLBRIGHT.enabled) {
			if (current == null) {
				fullbright = new MobEffectInstance(MobEffects.NIGHT_VISION, MobEffectInstance.INFINITE_DURATION, 0, false, false, false);
				mc.player.addEffect(fullbright);
			}
		} else if (current != null && current == fullbright) {
			mc.player.removeEffect(MobEffects.NIGHT_VISION);
			fullbright = null;
		}
	}

	/** Applies mods that map onto a vanilla setting. */
	public static void apply(Module module) {
		Minecraft mc = Minecraft.getInstance();
		if (module == Modules.SPRINT) mc.options.toggleSprint().set(module.enabled);
		if (module == Modules.SNEAK) mc.options.toggleCrouch().set(module.enabled);
	}

	static boolean isFullbrightEffect(MobEffectInstance effect) {
		return effect == fullbright;
	}

	public static boolean isZooming() {
		return Modules.ZOOM.enabled && zoomKey != null && zoomKey.isDown() && Minecraft.getInstance().screen == null;
	}

	/** Called once per frame by the camera; eases toward the wanted zoom. */
	public static float zoomDivisor() {
		float wanted = isZooming() ? (float) zoomLevel : 1;
		long now = System.nanoTime();
		float seconds = Math.min(0.1f, (now - lastFrame) / 1.0e9f);
		lastFrame = now;
		if (Modules.ZOOM.get("smooth").on()) zoomNow += (wanted - zoomNow) * Math.min(1, seconds * 14);
		else zoomNow = wanted;
		return Math.max(1, zoomNow);
	}

	/** Returns true when the scroll was used for zooming and must not switch hotbar slots. */
	public static boolean scrollZoom(double amount) {
		if (amount == 0 || !isZooming() || !Modules.ZOOM.get("scroll").on()) return false;
		zoomLevel = Math.max(1.5, Math.min(30, zoomLevel * (amount > 0 ? 1.2 : 1 / 1.2)));
		return true;
	}

	public static boolean isBound(KeyMapping mapping, InputConstants.Key key) {
		return KeyBindingHelper.getBoundKeyOf(mapping).equals(key);
	}
}
