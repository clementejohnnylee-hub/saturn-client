package saturn.test;

import net.fabricmc.fabric.api.client.gametest.v1.TestInput;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.Minecraft;
import net.minecraft.world.effect.MobEffects;
import org.lwjgl.glfw.GLFW;
import saturn.Config;
import saturn.Cosmetics;
import saturn.Hud;
import saturn.Module;
import saturn.Modules;
import saturn.Stats;
import saturn.gui.ModMenuScreen;

import java.util.function.Predicate;

/** Uses the client the way a player would and checks that each action has an effect. */
final class Interactions {
	private final ClientGameTestContext context;
	private final TestSingleplayerContext world;
	private final TestInput input;

	Interactions(ClientGameTestContext context, TestSingleplayerContext world) {
		this.context = context;
		this.world = world;
		this.input = context.getInput();
	}

	void run() {
		context.runOnClient(mc -> {
			Modules.ALL.forEach(Module::reset);
			Cosmetics.select(0);
		});
		context.waitTicks(10);
		context.takeScreenshot("hud-defaults");

		// Menu key, enable button, search.
		input.pressKey(GLFW.GLFW_KEY_RIGHT_SHIFT);
		context.waitTicks(20);
		check("Right Shift opens the menu", mc -> mc.screen instanceof ModMenuScreen);
		clickPanel(46, 84);
		check("button disables keystrokes", mc -> !Modules.KEYSTROKES.enabled);
		clickPanel(46, 84);
		check("button enables keystrokes", mc -> Modules.KEYSTROKES.enabled);
		input.typeChars("fullb");
		context.waitTicks(5);
		clickPanel(60, 84);
		check("search then enable fullbright", mc -> Modules.FULLBRIGHT.enabled);
		context.setScreen(() -> null);
		context.waitTicks(10);
		check("fullbright gives night vision", mc -> mc.player.hasEffect(MobEffects.NIGHT_VISION));
		context.runOnClient(mc -> Modules.FULLBRIGHT.enabled = false);
		context.waitTicks(5);
		check("fullbright off removes it", mc -> !mc.player.hasEffect(MobEffects.NIGHT_VISION));

		// Zoom and scrolling while zoomed.
		context.takeScreenshot("zoom-off");
		int slot = context.computeOnClient(mc -> mc.player.getInventory().getSelectedSlot());
		input.holdKey(GLFW.GLFW_KEY_C);
		context.waitTicks(20);
		input.scroll(1);
		context.waitTicks(20);
		context.takeScreenshot("zoom-on");
		check("scroll while zoomed keeps the hotbar slot", mc -> mc.player.getInventory().getSelectedSlot() == slot);
		input.releaseKey(GLFW.GLFW_KEY_C);
		context.waitTicks(10);

		// Clicks per second.
		input.pressKey(o -> o.keyUse);
		input.pressKey(o -> o.keyUse);
		check("CPS counts clicks", mc -> Stats.cps(1) >= 2);

		// Combat, armor and potion modules with real items and effects.
		world.getServer().runCommand("item replace entity @a armor.head with diamond_helmet");
		world.getServer().runCommand("item replace entity @a armor.chest with elytra");
		world.getServer().runCommand("effect give @a speed 120 1");
		world.getServer().runCommand("tp @a 0.5 -60 -4.5 0 30");
		world.getServer().runCommand("summon pig 0.5 -60 -2.5 {NoAI:1b}");
		context.runOnClient(mc -> {
			Modules.REACH.enabled = true;
			Modules.COMBO.enabled = true;
		});
		context.waitTicks(40);
		input.pressKey(o -> o.keyAttack);
		context.waitTicks(8);
		context.takeScreenshot("combat");

		// Toggle sprint changes the vanilla option.
		context.setScreen(() -> new ModMenuScreen(null));
		context.waitTicks(20);
		input.typeChars("toggle sprint");
		context.waitTicks(5);
		clickPanel(46, 84);
		check("toggle sprint sets the game option", mc -> mc.options.toggleSprint().get());
		clickPanel(46, 84);
		check("turning it off restores hold to sprint", mc -> !mc.options.toggleSprint().get());

		// HUD editor: move and resize by dragging.
		context.setScreen(() -> null);
		context.runOnClient(mc -> Modules.ALL.forEach(m -> m.enabled = m == Modules.FPS));
		context.setScreen(() -> new saturn.gui.HudEditorScreen(null));
		context.waitTicks(10);
		drag(10, 7, 200, 180);
		check("drag moves a module", mc -> Modules.FPS.x > 0.2 && Modules.FPS.y > 0.5);
		double[] corner = context.computeOnClient(mc -> {
			int[] size = Hud.size(Modules.FPS);
			int w = mc.getWindow().getGuiScaledWidth(), h = mc.getWindow().getGuiScaledHeight();
			return new double[] {Math.round(Modules.FPS.x * (w - size[0])) + size[0], Math.round(Modules.FPS.y * (h - size[1])) + size[1]};
		});
		drag(corner[0] + 1, corner[1] + 1, corner[0] + 40, corner[1] + 10);
		check("dragging the handle resizes", mc -> Modules.FPS.scale > 1.2);

		// Settings survive a save and reload.
		context.setScreen(() -> null);
		double[] saved = context.computeOnClient(mc -> {
			Config.save();
			double[] v = {Modules.FPS.x, Modules.FPS.scale};
			Modules.FPS.reset();
			Config.load();
			return v;
		});
		check("position and size are saved", mc -> Modules.FPS.x == saved[0] && Modules.FPS.scale == saved[1]);

		context.runOnClient(mc -> {
			Modules.ALL.forEach(Module::reset);
			Config.save();
		});
	}

	/** Clicks a point given in the coordinates of the menu panel. */
	private void clickPanel(int x, int y) {
		double[] point = context.computeOnClient(mc -> {
			int w = mc.getWindow().getGuiScaledWidth(), h = mc.getWindow().getGuiScaledHeight();
			float fit = Math.min(1, Math.min((w - 8f) / 360, (h - 8f) / 220));
			return new double[] {(w - 360 * fit) / 2 + x * fit, (h - 220 * fit) / 2 + y * fit};
		});
		cursor(point[0], point[1]);
		input.pressMouse(GLFW.GLFW_MOUSE_BUTTON_LEFT);
		context.waitTicks(5);
	}

	private void cursor(double guiX, double guiY) {
		double scale = context.computeOnClient(mc -> (double) mc.getWindow().getGuiScale());
		input.setCursorPos(guiX * scale, guiY * scale);
		context.waitTicks(2);
	}

	private void drag(double fromX, double fromY, double toX, double toY) {
		cursor(fromX, fromY);
		input.holdMouse(GLFW.GLFW_MOUSE_BUTTON_LEFT);
		context.waitTicks(2);
		cursor(toX, toY);
		input.releaseMouse(GLFW.GLFW_MOUSE_BUTTON_LEFT);
		context.waitTicks(5);
	}

	private void check(String what, Predicate<Minecraft> test) {
		if (!context.computeOnClient(mc -> test.test(mc))) throw new AssertionError("Failed: " + what);
		System.out.println("SATURN CHECK PASSED: " + what);
	}
}
