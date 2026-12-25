package saturn.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.core.ClientAsset;
import net.minecraft.world.entity.player.PlayerSkin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import saturn.Cape;

/** Shows the chosen cape on your own player only. */
@Mixin(AbstractClientPlayer.class)
public class CapeMixin {
	@Inject(method = "getSkin", at = @At("RETURN"), cancellable = true)
	private void saturn$cape(CallbackInfoReturnable<PlayerSkin> cir) {
		if (Cape.selected == Cape.NONE || (Object) this != Minecraft.getInstance().player) return;
		PlayerSkin skin = cir.getReturnValue();
		ClientAsset.Texture cape = new ClientAsset.ResourceTexture(Cape.selected.asset());
		cir.setReturnValue(new PlayerSkin(skin.body(), cape, cape, skin.model(), skin.secure()));
	}
}
