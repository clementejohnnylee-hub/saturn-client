package saturn.mixin;

import net.minecraft.client.Camera;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import saturn.SaturnClient;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
	@Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
	private void saturn$zoom(Camera camera, float partialTick, boolean useFovSetting, CallbackInfoReturnable<Float> cir) {
		// The other call, without the FOV setting, is for the held item.
		if (useFovSetting) {
			float divisor = SaturnClient.zoomDivisor();
			if (divisor > 1.001F) cir.setReturnValue(cir.getReturnValue() / divisor);
		}
	}
}
