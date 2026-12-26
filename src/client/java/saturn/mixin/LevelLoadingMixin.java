package saturn.mixin;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.LevelLoadingScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import saturn.Splash;

/** Replaces the vanilla menu background with the Saturn sky. */
@Mixin(LevelLoadingScreen.class)
public class LevelLoadingMixin {
	@Inject(method = "renderBackground", at = @At("HEAD"), cancellable = true, require = 0)
	private void saturn$sky(GuiGraphics g, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
		Splash.background(g);
		ci.cancel();
	}
}
