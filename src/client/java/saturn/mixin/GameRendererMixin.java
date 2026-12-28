package saturn.mixin;

import com.mojang.blaze3d.resource.CrossFrameResourcePool;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import saturn.MotionBlur;
import saturn.SaturnClient;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
	@Shadow @Final private CrossFrameResourcePool resourcePool;

	/** Runs after the world is drawn and before the HUD, so text stays sharp. */
	@Inject(method = "render(Lnet/minecraft/client/DeltaTracker;Z)V",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/LevelRenderer;doEntityOutline()V"))
	private void saturn$motionBlur(DeltaTracker delta, boolean tick, CallbackInfo ci) {
		PostChain chain = MotionBlur.chain();
		if (chain != null) chain.process(Minecraft.getInstance().getMainRenderTarget(), resourcePool);
	}

	@Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
	private void saturn$zoom(Camera camera, float partialTick, boolean useFovSetting, CallbackInfoReturnable<Float> cir) {
		// The other call, without the FOV setting, is for the held item.
		if (useFovSetting) {
			float divisor = SaturnClient.zoomDivisor();
			if (divisor > 1.001F) cir.setReturnValue(cir.getReturnValue() / divisor);
		}
	}
}
