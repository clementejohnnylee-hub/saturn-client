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
	// The constructor's full signature is needed: without it the name is not remapped in the release jar.
	@ModifyArg(method = "buildPlayerInformation", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ClientInformation;<init>(Ljava/lang/String;ILnet/minecraft/world/entity/player/ChatVisiblity;ZILnet/minecraft/world/entity/HumanoidArm;ZZLnet/minecraft/server/level/ParticleStatus;)V"), index = 4)
	private int saturn$mark(int layers) {
		return Config.badge ? layers | Badge.MARK : layers;
	}
}
