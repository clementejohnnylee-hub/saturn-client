package saturn.mixin;

import net.minecraft.client.Options;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import saturn.Badge;
import saturn.Config;

@Mixin(Options.class)
public class OptionsMixin {
	/** Argument 4 is the set of visible skin layers. */
	@ModifyArg(method = "buildPlayerInformation", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ClientInformation;<init>"), index = 4)
	private int saturn$mark(int layers) {
		return Config.badge ? layers | Badge.MARK : layers;
	}
}
