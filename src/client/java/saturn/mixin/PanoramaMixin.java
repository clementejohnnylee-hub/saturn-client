package saturn.mixin;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import saturn.Splash;
import saturn.gui.TitleMenuScreen;

/** Replaces the vanilla menu background with the Saturn sky. */
@Mixin(Screen.class)
public class PanoramaMixin {
	@Inject(method = "renderPanorama", at = @At("HEAD"), cancellable = true, require = 0)
	private void saturn$sky(GuiGraphics g, float partialTick, CallbackInfo ci) {
		// The main menu keeps the game's own world view, which it blurs.
		if ((Object) this instanceof TitleMenuScreen) return;
		Splash.background(g);
		ci.cancel();
	}
}
