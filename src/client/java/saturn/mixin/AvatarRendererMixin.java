package saturn.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.core.ClientAsset;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.PlayerSkin;
import saturn.Badge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.resources.Identifier;
import saturn.cosmetics.CapeArt;
import saturn.cosmetics.Cosmetic;
import saturn.cosmetics.CosmeticLayer;
import saturn.cosmetics.Wardrobe;

@Mixin(AvatarRenderer.class)
public class AvatarRendererMixin {
	@Inject(method = "extractRenderState(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V", at = @At("TAIL"))
	private void saturn$cape(Avatar avatar, AvatarRenderState state, float partialTick, CallbackInfo ci) {
		if (state.nameTag != null && avatar instanceof Player named && Badge.has(named)) state.nameTag = Badge.before(state.nameTag);
		if (avatar != Minecraft.getInstance().player) {
			state.setData(CosmeticLayer.OUTFIT, null);
			return;
		}
		state.setData(CosmeticLayer.OUTFIT, Wardrobe.outfit());
		Cosmetic cape = Wardrobe.equipped(Cosmetic.Slot.CAPE);
		if (cape == null) return;
		Identifier id = CapeArt.texture(cape, Wardrobe.capeColor(cape), Wardrobe.time());
		ClientAsset.ResourceTexture texture = new ClientAsset.ResourceTexture(id, id);
		PlayerSkin skin = state.skin;
		state.skin = new PlayerSkin(skin.body(), texture, texture, skin.model(), skin.secure());
		state.showCape = true;
	}
}
