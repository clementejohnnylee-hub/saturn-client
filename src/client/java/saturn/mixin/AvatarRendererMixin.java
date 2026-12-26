package saturn.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.core.ClientAsset;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.player.PlayerSkin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import saturn.Cosmetics;

@Mixin(AvatarRenderer.class)
public class AvatarRendererMixin {
	@Inject(method = "extractRenderState(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V", at = @At("TAIL"))
	private void saturn$cape(Avatar avatar, AvatarRenderState state, float partialTick, CallbackInfo ci) {
		if (avatar != Minecraft.getInstance().player) return;
		ClientAsset.ResourceTexture cape = Cosmetics.cape();
		if (cape == null) return;
		PlayerSkin skin = state.skin;
		state.skin = new PlayerSkin(skin.body(), cape, cape, skin.model(), skin.secure());
		state.showCape = true;
	}
}
