package saturn.mixin;

import net.minecraft.client.gui.components.PlayerTabOverlay;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import saturn.Badge;
import saturn.Modules;
import net.minecraft.ChatFormatting;

@Mixin(PlayerTabOverlay.class)
public class PlayerTabOverlayMixin {
	@Inject(method = "getNameForDisplay", at = @At("RETURN"), cancellable = true)
	private void saturn$badge(PlayerInfo info, CallbackInfoReturnable<Component> cir) {
		if (Badge.has(info.getProfile().id())) cir.setReturnValue(Badge.before(cir.getReturnValue()));
		if (Modules.TAB_PING.enabled) {
			cir.setReturnValue(cir.getReturnValue().copy().append(Component.literal(" " + info.getLatency() + "ms").withStyle(ChatFormatting.GRAY)));
		}
	}
}
