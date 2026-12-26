package saturn.mixin;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import saturn.SaturnClient;
import saturn.Stats;

/** Counts every press, including taps shorter than a frame. */
@Mixin(KeyMapping.class)
public class KeyMappingMixin {
	@Inject(method = "click", at = @At("HEAD"))
	private static void saturn$count(InputConstants.Key key, CallbackInfo ci) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.options == null) return;
		if (SaturnClient.isBound(mc.options.keyAttack, key)) Stats.click(0);
		if (SaturnClient.isBound(mc.options.keyUse, key)) Stats.click(1);
	}
}
