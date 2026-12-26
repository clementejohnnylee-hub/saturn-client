package saturn.test;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.CameraType;
import saturn.Config;
import saturn.Cosmetics;
import saturn.Modules;
import saturn.gui.HudEditorScreen;
import saturn.gui.MenuScreen;
import saturn.gui.TitleMenuScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import saturn.gui.SettingsScreen;

/** Starts the real game, turns everything on and screenshots each screen. */
public class SaturnGameTest implements FabricClientGameTest {
	@Override
	public void runTest(ClientGameTestContext context) {
		// The Saturn title screen replaces the normal one; photograph it, then restore vanilla for the test tool.
		context.waitTicks(40);
		context.takeScreenshot("title");
		context.runOnClient(mc -> Config.customTitle = false);
		context.setScreen(TitleScreen::new);
		context.waitTicks(5);
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			world.getClientWorld().waitForChunksRender();
			context.runOnClient(mc -> {
				Modules.ALL.forEach(m -> m.enabled = true);
				Cosmetics.select(1);
			});
			context.waitTicks(40);
			context.takeScreenshot("hud-all-mods");
			context.runOnClient(mc -> mc.options.setCameraType(CameraType.THIRD_PERSON_BACK));
			context.waitTicks(20);
			context.takeScreenshot("cape");
			context.runOnClient(mc -> {
				mc.options.setCameraType(CameraType.FIRST_PERSON);
				mc.debugEntries.setOverlayVisible(true);
			});
			context.waitTicks(10);
			context.takeScreenshot("f3");
			context.runOnClient(mc -> mc.debugEntries.setOverlayVisible(false));

			context.setScreen(() -> new MenuScreen(null));
			context.waitTicks(10);
			context.takeScreenshot("mod-menu");
			context.setScreen(() -> new SettingsScreen(null, Modules.CROSSHAIR));
			context.waitTicks(10);
			context.takeScreenshot("crosshair-settings");
			for (String section : new String[] {"Capes", "Boost", "Style"}) {
				context.setScreen(() -> new MenuScreen(null));
				context.waitTicks(10);
				Interactions.click(context, section);
				context.waitTicks(20);
				context.takeScreenshot("menu-" + section.toLowerCase(java.util.Locale.ROOT));
			}
			context.setScreen(() -> new HudEditorScreen(null));
			context.waitTicks(10);
			context.takeScreenshot("hud-editor");
			context.setScreen(() -> null);
			context.runOnClient(mc -> Config.save());
			new Interactions(context, world).run();
		}
	}
}
