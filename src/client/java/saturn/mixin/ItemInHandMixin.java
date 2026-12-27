package saturn.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.player.AbstractClientPlayer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.tags.ItemTags;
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
		// While the sword is shown blocking, the shield itself is left out.
		boolean oldBlock = Modules.BLOCK_STYLE.enabled && player.isBlocking() && player.getMainHandItem().is(ItemTags.SWORDS);
		pose.pushPose();
		if (stack.isEmpty()) return;
		if (oldBlock && stack.is(Items.SHIELD)) pose.translate(0f, -5f, 0f);
		if (oldBlock && hand == InteractionHand.MAIN_HAND) {
			boolean right = player.getMainArm() == HumanoidArm.RIGHT;
			pose.translate(right ? 0.56f : -0.56f, -0.52f, -0.72f);
			pose.mulPose(Axis.YP.rotationDegrees(right ? 45 : -45));
			pose.mulPose(Axis.XP.rotationDegrees(-30));
			pose.translate(right ? -0.56f : 0.56f, 0.52f, 0.72f);
			pose.translate(right ? -0.15f : 0.15f, 0.1f, 0f);
		}
		if (Modules.LOW_BOW.enabled && player.isUsingItem() && player.getUsedItemHand() == hand && (stack.is(Items.BOW) || stack.is(Items.CROSSBOW))) {
			pose.translate(0f, (float) -Modules.LOW_BOW.get("amount").get(), 0f);
		}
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

	@Inject(method = "applyEatTransform", at = @At("HEAD"), cancellable = true)
	private void saturn$calm(CallbackInfo ci) {
		if (Modules.CALM_EATING.enabled) ci.cancel();
	}
}
