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
			context.runOnClient(mc -> {
				var hello = net.minecraft.network.chat.Component.literal("<Friend> hello " + mc.getUser().getName());
				mc.gui.getChat().addMessage(hello);
				mc.gui.getChat().addMessage(hello);
			});
			context.waitTicks(5);
			context.takeScreenshot("chat");
			context.runOnClient(mc -> {
				if (!saturn.Tools.calculate("2+3*(4-1)").equals("11")) throw new AssertionError("calculator");
				mc.player.connection.sendCommand("calc 12 x 12");
				mc.player.connection.sendCommand("timer 5");
				mc.player.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
			});
			world.getServer().runCommand("scoreboard objectives add demo dummy \"Demo\"");
			world.getServer().runCommand("scoreboard objectives setdisplay sidebar demo");
			world.getServer().runCommand("scoreboard players set Player demo 5");
			world.getServer().runCommand("bossbar add saturn:demo \"Boss\"");
			world.getServer().runCommand("bossbar set saturn:demo players @a");
			context.waitTicks(10);
			context.takeScreenshot("tools");
			world.getServer().runCommand("scoreboard objectives remove demo");
			world.getServer().runCommand("bossbar remove saturn:demo");
			world.getServer().runCommand("item replace entity @a weapon.mainhand with diamond_sword");
			world.getServer().runCommand("item replace entity @a weapon.offhand with shield");
			world.getServer().runCommand("execute at @p run setblock ~ ~ ~ fire");
			context.waitTicks(10);
			context.takeScreenshot("hand-fire");
			world.getServer().runCommand("execute at @p run setblock ~ ~ ~ air");
			world.getServer().runCommand("clear @a");
			// A clear view of the hands: no HUD modules for these shots.
			context.runOnClient(mc -> Modules.ALL.forEach(m -> m.enabled = !m.isHud()));
			world.getServer().runCommand("item replace entity @a weapon.mainhand with diamond_sword");
			world.getServer().runCommand("item replace entity @a weapon.offhand with shield");
			context.waitTicks(10);
			context.takeScreenshot("shield-low");
			context.getInput().holdKey(o -> o.keyUse);
			context.waitTicks(15);
			context.takeScreenshot("sword-block");
			context.getInput().releaseKey(o -> o.keyUse);
			world.getServer().runCommand("clear @a");
			world.getServer().runCommand("item replace entity @a weapon.mainhand with golden_apple");
			context.waitTicks(10);
			context.getInput().holdKey(o -> o.keyUse);
			context.waitTicks(12);
			context.takeScreenshot("eating");
			context.getInput().releaseKey(o -> o.keyUse);
			world.getServer().runCommand("clear @a");
			world.getServer().runCommand("item replace entity @a weapon.mainhand with diamond_sword");
			world.getServer().runCommand("execute as @p at @s run tp @s ~ ~ ~ 0 30");
			world.getServer().runCommand("execute at @p run summon pig ~ ~ ~2 {NoAI:1b}");
			context.waitTicks(20);
			context.getInput().pressKey(o -> o.keyAttack);
			context.waitTicks(4);
			context.takeScreenshot("hit");
			world.getServer().runCommand("kill @e[type=pig]");
			world.getServer().runCommand("clear @a");
			context.waitTicks(30);
			// Each death style, caught halfway, then the blur while turning.
			context.runOnClient(mc -> {
				Modules.DEATH_ANIMATION.enabled = true;
				mc.player.setXRot(20);
			});
			for (int style = 0; style < 4; style++) {
				int chosen = style;
				context.runOnClient(mc -> Modules.DEATH_ANIMATION.get("style").set(chosen));
				world.getServer().runCommand("execute at @p run summon pig ~ ~ ~3 {NoAI:1b}");
				context.waitTicks(20);
				world.getServer().runCommand("kill @e[type=pig]");
				context.waitTicks(9);
				context.takeScreenshot("death-" + style);
				context.waitTicks(30);
			}
			context.runOnClient(mc -> {
				Modules.DEATH_ANIMATION.enabled = false;
				Modules.MOTION_BLUR.enabled = true;
				Modules.MOTION_BLUR.get("strength").set(2);
			});
			context.waitTicks(10);
			for (int step = 0; step < 6; step++) {
				context.runOnClient(mc -> mc.player.setYRot(mc.player.getYRot() + 12));
				context.waitTicks(1);
			}
			context.takeScreenshot("motion-blur");
			boolean loaded = context.computeOnClient(mc -> saturn.MotionBlur.chain() != null);
			if (!loaded) throw new AssertionError("Failed: the motion blur effect loads");
			System.out.println("SATURN CHECK PASSED: the motion blur effect loads");
			context.runOnClient(mc -> {
				Modules.MOTION_BLUR.reset();
				Modules.DEATH_ANIMATION.reset();
				mc.player.setYRot(0);
			});
			// Other players: a mannequin is drawn by the same renderer they are.
			context.runOnClient(mc -> {
				Modules.DEATH_ANIMATION.enabled = true;
				Modules.DEATH_ANIMATION.get("style").set(3);
				mc.player.setXRot(10);
			});
			world.getServer().runCommand("execute at @p run summon mannequin ~ ~ ~3");
			context.waitTicks(30);
			world.getServer().runCommand("kill @e[type=mannequin]");
			context.waitTicks(8);
			context.takeScreenshot("player-death");
			context.waitTicks(30);
			context.runOnClient(mc -> Modules.DEATH_ANIMATION.reset());
			// Your own death: the camera steps back, the death screen waits, then respawning puts it all back.
			context.runOnClient(mc -> Modules.DEATH_ANIMATION.enabled = true);
			world.getServer().runCommand("kill @a");
			context.waitTicks(10);
			context.takeScreenshot("own-death");
			if (!context.computeOnClient(mc -> mc.options.getCameraType() == CameraType.THIRD_PERSON_BACK)) throw new AssertionError("Failed: dying turns the camera to you");
			context.waitTicks(60);
			context.takeScreenshot("own-death-screen");
			context.runOnClient(mc -> mc.player.respawn());
			context.waitTicks(80);
			if (!context.computeOnClient(mc -> mc.options.getCameraType() == CameraType.FIRST_PERSON)) throw new AssertionError("Failed: respawning puts the camera back");
			System.out.println("SATURN CHECK PASSED: your own death is shown, then the camera returns");
			context.runOnClient(mc -> {
				Modules.DEATH_ANIMATION.reset();
				mc.setScreen(null);
			});
			context.runOnClient(mc -> {
				Config.lightHud = true;
				Modules.ALL.forEach(m -> m.enabled = m == Modules.HOTBAR || m == Modules.FPS || m == Modules.COORDS);
				Wardrobe.clear();
				equip("face_bandana", "hat_headband");
				mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
				mc.player.connection.sendCommand("win");
				mc.player.connection.sendCommand("emote cheer");
			});
			context.waitTicks(20);
			context.takeScreenshot("emote-light");
			context.runOnClient(mc -> {
				Config.lightHud = false;
				saturn.Emotes.play("stop");
				mc.options.setCameraType(CameraType.FIRST_PERSON);
				Wardrobe.clear();
				equip("cape_galaxy", "wings_seraph", "hat_crown", "pet_dragon", "aura_runes");
				Modules.ALL.forEach(m -> m.enabled = true);
			});
			// Look straight ahead with a clean HUD and photograph outfits in the world from both sides.
			context.runOnClient(mc -> {
				mc.options.hideGui = true;
				mc.player.setXRot(8);
			});
			String[][] outfits = {
					{"cape_galaxy", "wings_seraph", "hat_crown", "pet_dragon", "aura_runes"},
					{"cape_hole_white"}, {"cape_hole_ember"}, {"cape_frame"}, {"cape_glitch"}, {"cape_void"}, {"cape_burgundy"}, {"cape_spain"},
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
			for (String section : new String[] {"General", "Performance", "Controls", "Waypoints"}) {
				context.setScreen(() -> new MenuScreen(null));
				context.waitTicks(10);
				Interactions.click(context, section.equals("Waypoints") ? "Waypoints" : "Settings");
				if (section.equals("Performance") || section.equals("Controls")) Interactions.click(context, section);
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
