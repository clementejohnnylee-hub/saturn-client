package saturn.mixin;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import saturn.Modules;

/** Time and weather as drawn on this screen. The server's world is never touched. */
@Mixin(Level.class)
public class LevelMixin {
	@Inject(method = "getDayTime", at = @At("HEAD"), cancellable = true)
	private void saturn$time(CallbackInfoReturnable<Long> cir) {
		if (Modules.TIME.enabled && (Object) this instanceof ClientLevel) {
			cir.setReturnValue(new long[] {23200L, 6000L, 12500L, 18000L}[Modules.TIME.get("time").index()]);
		}
	}

	@Inject(method = "getRainLevel", at = @At("HEAD"), cancellable = true)
	private void saturn$rain(float partialTick, CallbackInfoReturnable<Float> cir) {
		if (Modules.WEATHER.enabled && (Object) this instanceof ClientLevel) {
			cir.setReturnValue(Modules.WEATHER.get("weather").index() == 0 ? 0f : 1f);
		}
	}

	@Inject(method = "getThunderLevel", at = @At("HEAD"), cancellable = true)
	private void saturn$thunder(float partialTick, CallbackInfoReturnable<Float> cir) {
		if (Modules.WEATHER.enabled && (Object) this instanceof ClientLevel) {
			cir.setReturnValue(Modules.WEATHER.get("weather").index() == 2 ? 1f : 0f);
		}
	}
}
