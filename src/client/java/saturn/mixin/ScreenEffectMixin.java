package saturn.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import saturn.Modules;

@Mixin(ScreenEffectRenderer.class)
public class ScreenEffectMixin {
	@Inject(method = "renderFire", at = @At("HEAD"))
	private static void saturn$lower(PoseStack pose, MultiBufferSource buffers, TextureAtlasSprite sprite, CallbackInfo ci) {
		pose.pushPose();
		if (Modules.LOW_FIRE.enabled) pose.translate(0f, (float) -Modules.LOW_FIRE.get("amount").get(), 0f);
	}

	@Inject(method = "renderFire", at = @At("RETURN"))
	private static void saturn$restore(PoseStack pose, MultiBufferSource buffers, TextureAtlasSprite sprite, CallbackInfo ci) {
		pose.popPose();
	}

	@Inject(method = "renderWater", at = @At("HEAD"), cancellable = true)
	private static void saturn$water(Minecraft mc, PoseStack pose, MultiBufferSource buffers, CallbackInfo ci) {
		if (Modules.CLEAR_WATER.enabled) ci.cancel();
	}
}
