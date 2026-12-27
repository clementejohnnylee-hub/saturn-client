package saturn.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import saturn.Modules;

@Mixin(ItemInHandRenderer.class)
public class ItemInHandMixin {
	@Shadow private ItemStack mainHandItem;
	@Shadow private ItemStack offHandItem;
	@Shadow private float mainHandHeight;
	@Shadow private float oMainHandHeight;
	@Shadow private float offHandHeight;
	@Shadow private float oOffHandHeight;

	@Inject(method = "tick", at = @At("TAIL"))
	private void saturn$noSwap(CallbackInfo ci) {
		var player = Minecraft.getInstance().player;
		if (!Modules.NO_SWAP.enabled || player == null || player.isHandsBusy()) return;
		mainHandItem = player.getMainHandItem();
		offHandItem = player.getOffhandItem();
		mainHandHeight = oMainHandHeight = 1;
		offHandHeight = oOffHandHeight = 1;
	}
}
