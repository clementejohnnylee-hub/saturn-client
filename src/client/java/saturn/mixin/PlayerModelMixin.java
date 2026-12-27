package saturn.mixin;

import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import saturn.Emotes;
import saturn.cosmetics.CosmeticLayer;

@Mixin(PlayerModel.class)
public class PlayerModelMixin {
	@Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;)V", at = @At("TAIL"))
	private void saturn$emote(AvatarRenderState state, CallbackInfo ci) {
		// Only your own player carries an outfit, so only it moves.
		if (state.getData(CosmeticLayer.OUTFIT) != null) Emotes.apply((PlayerModel) (Object) this);
	}
}
