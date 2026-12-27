package saturn.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.player.AbstractClientPlayer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.Items;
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

	@Inject(method = "renderArmWithItem", at = @At("HEAD"))
	private void saturn$view(AbstractClientPlayer player, float partialTick, float pitch, InteractionHand hand, float swing, ItemStack stack, float equip, PoseStack pose, SubmitNodeCollector collector, int light, CallbackInfo ci) {
		pose.pushPose();
		if (stack.isEmpty()) return;
		if (Modules.LOW_SHIELD.enabled && stack.is(Items.SHIELD)) pose.translate(0f, (float) -Modules.LOW_SHIELD.get("amount").get(), 0f);
		if (Modules.ITEM_VIEW.enabled) {
			boolean right = (hand == InteractionHand.MAIN_HAND) == (player.getMainArm() == HumanoidArm.RIGHT);
			// Roughly where the item sits, so resizing keeps it in place.
			float x = right ? 0.56f : -0.56f, y = -0.52f, z = -0.72f;
			float size = (float) Modules.ITEM_VIEW.get("size").get();
			float side = (float) Modules.ITEM_VIEW.get("side").get();
			pose.translate(x + (right ? side : -side), y + (float) Modules.ITEM_VIEW.get("height").get(), z);
			pose.scale(size, size, size);
			pose.translate(-x, -y, -z);
		}
	}

	@Inject(method = "renderArmWithItem", at = @At("RETURN"))
	private void saturn$viewEnd(AbstractClientPlayer player, float partialTick, float pitch, InteractionHand hand, float swing, ItemStack stack, float equip, PoseStack pose, SubmitNodeCollector collector, int light, CallbackInfo ci) {
		pose.popPose();
	}
}
