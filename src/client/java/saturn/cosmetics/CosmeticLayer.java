package saturn.cosmetics;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Items;
import saturn.Ui;

import java.util.Map;

/** Draws the worn models on a player. */
public final class CosmeticLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
	/** What this player render should wear; unset for other players. */
	public static final RenderStateDataKey<Map<Cosmetic.Slot, Cosmetic>> OUTFIT = RenderStateDataKey.create(() -> "Saturn outfit");

	public CosmeticLayer(RenderLayerParent<AvatarRenderState, PlayerModel> parent) {
		super(parent);
	}

	@Override
	public void submit(PoseStack poses, SubmitNodeCollector collector, int light, AvatarRenderState state, float yRot, float xRot) {
		Map<Cosmetic.Slot, Cosmetic> outfit = state.getData(OUTFIT);
		if (outfit == null || outfit.isEmpty() || state.isInvisible) return;
		Identifier white = Ui.image("white", 4, 4, 1, (x, y) -> 0xFFFFFFFF);
		double time = Wardrobe.time();
		for (Cosmetic cosmetic : outfit.values()) {
			if (cosmetic.isCape()) continue;
			// An elytra takes the same place as wings and back items.
			if ((cosmetic.slot == Cosmetic.Slot.WINGS || cosmetic.slot == Cosmetic.Slot.BACK) && state.chestEquipment.is(Items.ELYTRA)) continue;
			Mesh mesh = new Mesh();
			cosmetic.build(mesh, time, Wardrobe.color(cosmetic));
			poses.pushPose();
			if (cosmetic.anchor == Cosmetic.Anchor.HEAD) getParentModel().head.translateAndRotate(poses);
			else if (cosmetic.anchor == Cosmetic.Anchor.BODY) getParentModel().body.translateAndRotate(poses);
			collector.submitCustomGeometry(poses, RenderTypes.entityCutoutNoCull(white), (pose, buffer) -> write(mesh, pose, buffer, light));
			poses.popPose();
		}
	}

	private static void write(Mesh mesh, PoseStack.Pose pose, VertexConsumer buffer, int light) {
		for (Mesh.Quad q : mesh.quads()) {
			float[] p = q.p;
			// Models use y up; the player model uses y down and sixteenths of a block.
			float ax = p[6] - p[0], ay = p[1] - p[7], az = p[8] - p[2];
			float bx = p[9] - p[3], by = p[4] - p[10], bz = p[11] - p[5];
			float nx = ay * bz - az * by, ny = az * bx - ax * bz, nz = ax * by - ay * bx;
			float length = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
			if (length < 1.0e-6f) {
				nx = 0;
				ny = -1;
				nz = 0;
				length = 1;
			}
			// Flat shapes are seen from both sides, so keep the normal facing up to stay evenly lit.
			float flip = q.glow || ny > 0 ? -1 : 1;
			for (int i = 0; i < 4; i++) {
				buffer.addVertex(pose, p[i * 3] / 16f, -p[i * 3 + 1] / 16f, p[i * 3 + 2] / 16f)
						.setColor(q.color)
						.setUv(0.5f, 0.5f)
						.setOverlay(OverlayTexture.NO_OVERLAY)
						.setLight(q.glow ? 0x00F000F0 : light)
						.setNormal(pose, q.glow ? 0 : nx * flip / length, q.glow ? -1 : ny * flip / length, q.glow ? 0 : nz * flip / length);
			}
		}
	}
}
