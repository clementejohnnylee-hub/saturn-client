package saturn.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import saturn.Config;
import saturn.DeathEffects;
import saturn.Modules;

@Mixin(LivingEntityRenderer.class)
public class LivingEntityRendererMixin {
	/** Shows your own name and badge in third person, which the game normally hides. */
	@Inject(method = "shouldShowName(Lnet/minecraft/world/entity/LivingEntity;D)Z", at = @At("HEAD"), cancellable = true)
	private void saturn$ownName(LivingEntity entity, double distance, CallbackInfoReturnable<Boolean> cir) {
		Minecraft mc = Minecraft.getInstance();
		if (Config.badge && entity == mc.player && mc.screen == null && !mc.options.hideGui
				&& !mc.options.getCameraType().isFirstPerson() && !entity.isInvisible()) {
			cir.setReturnValue(true);
		}
	}

	/** Swaps the game's fall-over for the chosen death animation. */
	@Inject(method = "setupRotations(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;FF)V",
			at = @At("HEAD"))
	private void saturn$death(LivingEntityRenderState state, PoseStack pose, float bodyRot, float scale, CallbackInfo ci) {
		if (Modules.DEATH_ANIMATION.enabled && state.deathTime > 0) {
			DeathEffects.pose(pose, state.deathTime);
			// Stops the normal tipping over on top of it.
			state.deathTime = 0;
		}
	}
}
