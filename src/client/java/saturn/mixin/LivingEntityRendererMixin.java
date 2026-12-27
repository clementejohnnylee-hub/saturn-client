package saturn.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import saturn.Config;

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
}
