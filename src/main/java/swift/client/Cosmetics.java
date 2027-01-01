package swift.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;

/** Wings, pet and aura on your own player, built from colored quads. Only you can see them. */
public class Cosmetics extends RenderLayer<AvatarRenderState, PlayerModel> {
	public Cosmetics(RenderLayerParent<AvatarRenderState, PlayerModel> parent) {
		super(parent);
	}

	@Override
	public void submit(PoseStack pose, SubmitNodeCollector out, int light, AvatarRenderState state, float yRot, float xRot) {
		var player = Minecraft.getInstance().player;
		if (player == null || state.id != player.getId() || state.isInvisible || Modules.on("vanilla")) return;
		float age = state.ageInTicks;
		if (Modules.on("wings")) wings(pose, out, age, Modules.of("wings").color(0));
		if (Modules.on("pet")) pet(pose, out, age, Modules.of("pet").color(0));
		if (Modules.on("aura")) aura(pose, out, age, Modules.of("aura").color(0));
	}

	// In model space y points down, +z is behind the player and the origin is the neck.

	private void wings(PoseStack pose, SubmitNodeCollector out, float age, int color) {
		float flap = 28 + (float) Math.sin(age * 0.13F) * 20;
		for (int side = -1; side <= 1; side += 2) {
			pose.pushPose();
			getParentModel().body.translateAndRotate(pose);
			pose.translate(side * 0.08F, 0.18F, 0.15F);
			pose.mulPose(Axis.YP.rotationDegrees(-side * flap));
			int s = side;
			out.submitCustomGeometry(pose, RenderTypes.debugQuads(), (p, buffer) -> {
				// Arched bone from the shoulder to the tip
				float[][] bone = {{0, 0}, {0.35F, -0.35F}, {0.75F, -0.48F}, {1.15F, -0.3F}};
				for (int i = 0; i < 3; i++) {
					quad(buffer, p, mix(color, 0x000000, 0.45F), 255,
							s * bone[i][0], bone[i][1], 0, s * bone[i + 1][0], bone[i + 1][1], 0,
							s * bone[i + 1][0], bone[i + 1][1] + 0.08F, 0, s * bone[i][0], bone[i][1] + 0.08F, 0);
				}
				// Feathers hang from the bone, longest in the middle, fading to white
				for (int i = 0; i < 11; i++) {
					float t = i / 10F * 3;
					int seg = Math.min(2, (int) t);
					float x = bone[seg][0] + (bone[seg + 1][0] - bone[seg][0]) * (t - seg);
					float y = bone[seg][1] + (bone[seg + 1][1] - bone[seg][1]) * (t - seg) + 0.05F;
					float length = 0.38F + (float) Math.sin(i / 10F * Math.PI) * 0.42F;
					float lean = 0.04F + i * 0.028F, z = 0.004F * (i + 1);
					int tip = mix(color, 0xFFFFFF, 0.65F);
					gradient(buffer, p, color, tip, s * (x - 0.07F), y, z, s * (x + 0.08F), y, z,
							s * (x + lean + 0.05F), y + length * 0.82F, z, s * (x + lean - 0.02F), y + length, z);
				}
			});
			pose.popPose();
		}
	}

	/** A small round dragon floating by the right shoulder. */
	private void pet(PoseStack pose, SubmitNodeCollector out, float age, int color) {
		pose.pushPose();
		pose.translate(-0.72F, -0.22F + (float) Math.sin(age * 0.09F) * 0.07F, 0.05F);
		out.submitCustomGeometry(pose, RenderTypes.debugQuads(), (p, buffer) -> {
			int dark = mix(color, 0x000000, 0.35F), belly = mix(color, 0xFFFFFF, 0.6F);
			box(buffer, p, -0.09F, 0.04F, -0.08F, 0.18F, 0.16F, 0.18F, color, 255);
			box(buffer, p, -0.06F, 0.08F, -0.095F, 0.12F, 0.11F, 0.02F, belly, 255);
			box(buffer, p, -0.12F, -0.17F, -0.13F, 0.24F, 0.21F, 0.22F, color, 255);
			for (int side = -1; side <= 1; side += 2) {
				box(buffer, p, side * 0.06F - 0.03F, -0.095F, -0.14F, 0.06F, 0.075F, 0.012F, 0xFFFFFF, 255);
				box(buffer, p, side * 0.06F - 0.015F, -0.07F, -0.147F, 0.03F, 0.045F, 0.008F, 0x140A28, 255);
				box(buffer, p, side * 0.08F - 0.025F, -0.25F, -0.02F, 0.05F, 0.09F, 0.05F, belly, 255);
				box(buffer, p, side * 0.06F - 0.03F, 0.19F, -0.06F, 0.06F, 0.05F, 0.08F, dark, 255);
				float lift = (float) Math.sin(age * 0.5F) * 0.09F;
				quad(buffer, p, dark, 235, side * 0.09F, 0.05F, 0.08F, side * 0.3F, -0.07F - lift, 0.14F,
						side * 0.27F, 0.06F - lift * 0.5F, 0.14F, side * 0.09F, 0.13F, 0.08F);
			}
			for (int i = 0; i < 3; i++) {
				float size = 0.08F - i * 0.018F, wag = (float) Math.sin(age * 0.2F - i) * 0.025F * i;
				box(buffer, p, wag - size / 2, 0.13F - i * 0.02F, 0.1F + i * 0.07F, size, size, 0.08F, i == 2 ? belly : color, 255);
			}
		});
		pose.popPose();
	}

	/** Two rings of glowing shards circling in opposite directions. */
	private void aura(PoseStack pose, SubmitNodeCollector out, float age, int color) {
		out.submitCustomGeometry(pose, RenderTypes.debugQuads(), (p, buffer) -> {
			for (int ring = 0; ring < 2; ring++) {
				for (int i = 0; i < 10; i++) {
					double angle = i * Math.PI / 5 + age * (ring == 0 ? 0.07 : -0.05);
					float radius = ring == 0 ? 0.65F : 0.52F;
					float x = (float) Math.cos(angle) * radius, z = (float) Math.sin(angle) * radius;
					float y = (ring == 0 ? 1.35F : 0.65F) + (float) Math.sin(angle * 2 + age * 0.1) * 0.12F;
					int tone = mix(color, 0xFFFFFF, i % 2 * 0.5F);
					box(buffer, p, x - 0.025F, y - 0.06F, z - 0.025F, 0.05F, 0.12F, 0.05F, tone, 220);
					box(buffer, p, x - 0.05F, y - 0.09F, z - 0.05F, 0.1F, 0.18F, 0.1F, tone, 60);
				}
			}
		});
	}

	private static int mix(int a, int b, float t) {
		int result = 0;
		for (int shift = 0; shift <= 16; shift += 8) {
			int x = a >> shift & 255, y = b >> shift & 255;
			result |= (int) (x + (y - x) * t) << shift;
		}
		return result;
	}

	private static void vertex(VertexConsumer buffer, PoseStack.Pose pose, int color, int alpha, float x, float y, float z) {
		buffer.addVertex(pose, x, y, z).setColor(color >> 16 & 255, color >> 8 & 255, color & 255, alpha);
	}

	private static void quad(VertexConsumer buffer, PoseStack.Pose pose, int color, int alpha, float... v) {
		for (int i = 0; i < 12; i += 3) vertex(buffer, pose, color, alpha, v[i], v[i + 1], v[i + 2]);
	}

	/** A quad whose first two corners have one color and the last two another. */
	private static void gradient(VertexConsumer buffer, PoseStack.Pose pose, int from, int to, float... v) {
		for (int i = 0; i < 12; i += 3) vertex(buffer, pose, i < 6 ? from : to, 240, v[i], v[i + 1], v[i + 2]);
	}

	private static void box(VertexConsumer b, PoseStack.Pose p, float x, float y, float z, float w, float h, float d, int color, int alpha) {
		float X = x + w, Y = y + h, Z = z + d;
		// Each face gets its own shade so the shape reads without lighting
		quad(b, p, color, alpha, x, y, z, X, y, z, X, y, Z, x, y, Z);
		quad(b, p, mix(color, 0, 0.4F), alpha, x, Y, z, x, Y, Z, X, Y, Z, X, Y, z);
		quad(b, p, mix(color, 0, 0.08F), alpha, x, y, z, x, Y, z, X, Y, z, X, y, z);
		quad(b, p, mix(color, 0, 0.16F), alpha, x, y, Z, X, y, Z, X, Y, Z, x, Y, Z);
		quad(b, p, mix(color, 0, 0.25F), alpha, x, y, z, x, y, Z, x, Y, Z, x, Y, z);
		quad(b, p, mix(color, 0, 0.25F), alpha, X, y, z, X, Y, z, X, Y, Z, X, y, Z);
	}
}
