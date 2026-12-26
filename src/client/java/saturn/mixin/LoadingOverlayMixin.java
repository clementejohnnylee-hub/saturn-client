package saturn.mixin;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.LoadingOverlay;
import net.minecraft.util.Util;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import saturn.Splash;

/** Paints the Saturn loading screen over the vanilla one. */
@Mixin(LoadingOverlay.class)
public class LoadingOverlayMixin {
	@Shadow
	private float currentProgress;
	@Shadow
	private long fadeOutStart;

	@Inject(method = "render", at = @At("TAIL"), require = 0)
	private void saturn$splash(GuiGraphics g, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
		float alpha = fadeOutStart < 0 ? 1 : 1 - (Util.getMillis() - fadeOutStart) / 1000F;
		Splash.draw(g, currentProgress, alpha);
	}
}
