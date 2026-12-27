package saturn.test;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.CameraType;
import saturn.Config;
import saturn.cosmetics.Wardrobe;
import saturn.gui.WardrobeScreen;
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
				equip("cape_galaxy", "wings_seraph", "hat_crown", "pet_dragon", "aura_runes");
			});
			context.waitTicks(40);
			context.takeScreenshot("hud-all-mods");
			// Look straight ahead with a clean HUD and photograph outfits in the world from both sides.
			context.runOnClient(mc -> {
				mc.options.hideGui = true;
				mc.player.setXRot(8);
			});
			String[][] outfits = {
					{"cape_galaxy", "wings_seraph", "hat_crown", "pet_dragon", "aura_runes"},
					{"wings_demon", "hat_witch", "fx_flames", "aura_flame", "pet_ghost"},
					{"cape_lava", "wings_dragon", "hat_knight", "fx_magic"},
					{"wings_monarch", "hat_cat", "face_glasses", "fx_hearts", "pet_shoulderfox"},
					{"back_swords", "hat_headphones", "face_visor", "halo_saturn", "pet_bee"},
					{"back_jetpack", "hat_tophat", "fx_stars", "pet_saturn"},
					{"wings_clockwork", "hat_beanie", "aura_storm", "pet_slime"},
					{"wings_aurora", "face_kitsune", "halo_angel", "pet_fox"},
					{"back_shield", "hat_bunny", "fx_snow", "pet_bird"},
					{"back_pack", "hat_santa", "halo_stars", "fx_sparkles", "cape_aurora"}};
			for (int i = 0; i < outfits.length; i++) {
				String[] outfit = outfits[i];
				for (CameraType camera : new CameraType[] {CameraType.THIRD_PERSON_BACK, CameraType.THIRD_PERSON_FRONT}) {
					context.runOnClient(mc -> {
						Wardrobe.clear();
						equip(outfit);
						mc.options.setCameraType(camera);
					});
					context.waitTicks(12);
					context.takeScreenshot("outfit-" + i + (camera == CameraType.THIRD_PERSON_BACK ? "-back" : "-front"));
				}
			}
			context.runOnClient(mc -> {
				mc.options.hideGui = false;
				Wardrobe.clear();
				equip(outfits[0]);
			});
			// The badge: the mark has to travel to the server and back, then show by the name and in Tab.
			context.waitTicks(20);
			boolean marked = context.computeOnClient(mc -> (mc.player.getEntityData().get(saturn.mixin.AvatarAccessor.saturn$skinLayers()) & saturn.Badge.MARK) != 0);
			if (!marked) throw new AssertionError("Failed: server passes the Saturn mark on");
			System.out.println("SATURN CHECK PASSED: server passes the Saturn mark on");
			context.runOnClient(mc -> mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT));
			context.waitTicks(20);
			context.takeScreenshot("badge-name");
			context.runOnClient(mc -> mc.options.setCameraType(CameraType.FIRST_PERSON));
			world.getServer().runCommand("scoreboard objectives add saturn dummy");
			world.getServer().runCommand("scoreboard objectives setdisplay list saturn");
			context.waitTicks(10);
			context.getInput().holdKey(o -> o.keyPlayerList);
			context.waitTicks(10);
			context.takeScreenshot("badge-tab");
			context.getInput().releaseKey(o -> o.keyPlayerList);
			world.getServer().runCommand("scoreboard objectives remove saturn");

			// The redrawn bars with real values: items, armor, damage, hunger and experience.
			context.runOnClient(mc -> Modules.ALL.forEach(saturn.Module::reset));
			world.getServer().runCommand("gamemode survival @a");
			world.getServer().runCommand("item replace entity @a hotbar.0 with diamond_sword[damage=900]");
			world.getServer().runCommand("item replace entity @a hotbar.1 with golden_apple 12");
			world.getServer().runCommand("item replace entity @a hotbar.2 with cobblestone 64");
			world.getServer().runCommand("item replace entity @a weapon.offhand with totem_of_undying");
			world.getServer().runCommand("item replace entity @a armor.chest with iron_chestplate");
			world.getServer().runCommand("xp set @a 17 levels");
			world.getServer().runCommand("xp add @a 25 points");
			world.getServer().runCommand("effect give @a hunger 3 60");
			world.getServer().runCommand("damage @a 7 minecraft:generic");
			context.waitTicks(100);
			context.takeScreenshot("saturn-bars");

			String[] tabs = {"Wings", "Hats", "Capes", "Particles", "Pets", "Accessories"};
			context.setScreen(() -> new WardrobeScreen(null));
			context.waitTicks(20);
			for (String tab : tabs) {
				Interactions.click(context, "tab:" + tab);
				context.waitTicks(20);
				context.takeScreenshot("wardrobe-" + tab.toLowerCase(java.util.Locale.ROOT));
			}
			context.setScreen(() -> null);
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
			for (String section : new String[] {"Boost", "Style"}) {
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

	private static void equip(String... ids) {
		for (String id : ids) Wardrobe.equip(Wardrobe.byId(id));
	}
}
