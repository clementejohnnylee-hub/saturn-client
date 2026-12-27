package saturn.mixin;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import saturn.Modules;

@Mixin(LivingEntity.class)
public class SwingMixin {
	@Inject(method = "getCurrentSwingDuration", at = @At("RETURN"), cancellable = true)
	private void saturn$speed(CallbackInfoReturnable<Integer> cir) {
		if (Modules.SWING.enabled && (Object) this instanceof LocalPlayer) {
			cir.setReturnValue(Math.max(2, (int) Math.round(cir.getReturnValue() / Modules.SWING.get("speed").get())));
		}
	}
}
