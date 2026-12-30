package saturn.test;

import net.fabricmc.fabric.api.client.gametest.v1.TestInput;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.Minecraft;
import net.minecraft.world.effect.MobEffects;
import org.lwjgl.glfw.GLFW;
import saturn.Config;
import saturn.cosmetics.Cosmetic;
import saturn.cosmetics.Wardrobe;
import saturn.Hud;
import saturn.Module;
import saturn.Modules;
import saturn.Stats;
import saturn.gui.MenuScreen;
import saturn.gui.SaturnScreen;
import saturn.gui.WardrobeScreen;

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
			Wardrobe.clear();
			saturn.Ui.accent = 0;
		});
		context.waitTicks(10);
		context.takeScreenshot("hud-defaults");

		// Menu key, enable button, search.
		input.pressKey(GLFW.GLFW_KEY_RIGHT_SHIFT);
		context.waitTicks(20);
		check("Right Shift opens the hub", mc -> mc.screen instanceof saturn.gui.HubScreen);
		context.takeScreenshot("hub");
		click(context, "Mods");
		check("the hub opens the menu", mc -> mc.screen instanceof MenuScreen);
		click(context, "mod:keystrokes");
		check("card disables keystrokes", mc -> !Modules.KEYSTROKES.enabled);
		click(context, "mod:keystrokes");
		check("card enables keystrokes", mc -> Modules.KEYSTROKES.enabled);
		input.typeChars("fullb");
		context.waitTicks(5);
		click(context, "mod:fullbright");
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
		context.setScreen(() -> new MenuScreen(null));
		context.waitTicks(20);
		input.typeChars("toggle sprint");
		context.waitTicks(5);
		click(context, "mod:sprint");
		check("toggle sprint sets the game option", mc -> mc.options.toggleSprint().get());
		click(context, "mod:sprint");
		check("turning it off restores hold to sprint", mc -> !mc.options.toggleSprint().get());

		// Sections, capes, theme and settings controls.
		context.setScreen(() -> new MenuScreen(null));
		context.waitTicks(20);
		click(context, "Wardrobe");
		check("the tab opens the wardrobe", mc -> mc.screen instanceof WardrobeScreen);
		click(context, "tab:Capes");
		click(context, "item:cape_nebula");
		check("trying on does not equip", mc -> Wardrobe.equipped(Cosmetic.Slot.CAPE) == null);
		click(context, "Equip");
		check("equip wears the cape", mc -> "cape_nebula".equals(Wardrobe.equipped(Cosmetic.Slot.CAPE).id));
		click(context, "tab:Wings");
		click(context, "item:wings_demon");
		click(context, "Equip");
		check("cosmetics combine", mc -> Wardrobe.outfit().size() == 2);
		click(context, "Unequip");
		check("unequip removes only that item", mc -> Wardrobe.equipped(Cosmetic.Slot.WINGS) == null && Wardrobe.equipped(Cosmetic.Slot.CAPE) != null);
		click(context, "Colour: Original");
		check("colour button recolours", mc -> Wardrobe.tintIndex(Wardrobe.byId("wings_demon")) == 1);
		float spin = context.computeOnClient(mc -> ((WardrobeScreen) mc.screen).spin());
		double[] centre = context.computeOnClient(mc -> {
			double[] p = ((SaturnScreen) mc.screen).centre("preview");
			return new double[] {p[0], p[1]};
		});
		drag(centre[0], centre[1], centre[0] + 30, centre[1]);
		check("dragging turns the preview", mc -> ((WardrobeScreen) mc.screen).spin() != spin);
		context.runOnClient(mc -> {
			Wardrobe.equip(Wardrobe.byId("hat_crown"));
			Config.save();
			Wardrobe.clear();
			Config.load();
		});
		check("outfit is saved", mc -> Wardrobe.outfit().size() == 2);
		context.setScreen(() -> new MenuScreen(null));
		context.waitTicks(20);
		click(context, "Settings");
		int accent = saturn.Ui.accent;
		click(context, "Theme colour >");
		check("theme arrow changes colour", mc -> saturn.Ui.accent != accent);
		boolean bobbing = context.computeOnClient(mc -> mc.options.bobView().get());
		click(context, "View bobbing");
		check("settings switch changes the game option", mc -> mc.options.bobView().get() != bobbing);
		click(context, "View bobbing");
		click(context, "Performance");
		click(context, "boost:Turbo");
		check("boost preset changes render distance", mc -> mc.options.renderDistance().get() == 6);
		boolean fps = context.computeOnClient(mc -> Modules.FPS.enabled);
		click(context, "New profile");
		check("new profile is selected", mc -> Config.profile == 1);
		context.runOnClient(mc -> Modules.FPS.enabled = !fps);
		click(context, "profile:0");
		check("switching profile brings settings back", mc -> Config.profile == 0 && Modules.FPS.enabled == fps);
		click(context, "profile:1");
		check("the other profile kept its own", mc -> Modules.FPS.enabled != fps);
		click(context, "profile:0");
		click(context, "delete:1");
		check("profile is deleted", mc -> !saturn.Profiles.exists(1));
		click(context, "Mods");
		click(context, "set:keystrokes");
		click(context, "mouse");
		check("settings switch works", mc -> !Modules.KEYSTROKES.get("mouse").on());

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
			Wardrobe.clear();
			saturn.Ui.accent = 0;
			Config.save();
		});
	}

	/** Clicks a button of the open Saturn screen. */
	static void click(ClientGameTestContext context, String id) {
		context.waitTicks(3);
		double[] point = context.computeOnClient(mc -> {
			double[] p = ((SaturnScreen) mc.screen).centre(id);
			if (p == null) throw new AssertionError("Not on screen: " + id);
			double scale = mc.getWindow().getGuiScale();
			return new double[] {p[0] * scale, p[1] * scale};
		});
		context.getInput().setCursorPos(point[0], point[1]);
		context.waitTicks(2);
		context.getInput().pressMouse(GLFW.GLFW_MOUSE_BUTTON_LEFT);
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
