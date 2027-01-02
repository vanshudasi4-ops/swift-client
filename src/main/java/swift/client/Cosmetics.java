package swift.client;

import static swift.client.Shapes.*;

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

/** Wings, auras and pets on your own player. Only you can see them. */
public class Cosmetics extends RenderLayer<AvatarRenderState, PlayerModel> {
	public Cosmetics(RenderLayerParent<AvatarRenderState, PlayerModel> parent) {
		super(parent);
	}

	@Override
	public void submit(PoseStack pose, SubmitNodeCollector out, int light, AvatarRenderState state, float yRot, float xRot) {
		var player = Minecraft.getInstance().player;
		if (player == null || state.id != player.getId() || state.isInvisible) return;
		if (!Modules.on("cosmetics") || Modules.on("vanilla")) return;
		Module m = Modules.of("cosmetics");
		float age = state.ageInTicks;
		if (m.flag("wings")) wings(pose, out, age, m);
		if (m.flag("aura")) aura(pose, out, age, m);
		if (m.flag("pet")) Pets.submit(pose, out, light, state, m);
	}

	// In model space y points down, +z is behind the player and the origin is the neck.

	private void wings(PoseStack pose, SubmitNodeCollector out, float age, Module m) {
		int style = (int) m.get("wingStyle");
		int color = hsv(m.get("wingHue"), m.get("wingSat"));
		float scale = m.get("wingScale");
		// Butterflies beat faster and wider
		float flap = style == 3 ? 30 + (float) Math.sin(age * 0.28F) * 30 : 28 + (float) Math.sin(age * 0.13F) * 20;
		for (int side = -1; side <= 1; side += 2) {
			pose.pushPose();
			getParentModel().body.translateAndRotate(pose);
			pose.translate(side * 0.08F, 0.18F, 0.15F);
			pose.mulPose(Axis.YP.rotationDegrees(-side * flap));
			pose.scale(scale, scale, scale);
			int s = side;
			out.submitCustomGeometry(pose, RenderTypes.debugQuads(), (p, buffer) -> wing(buffer, p, style, s, color, age));
			pose.popPose();
		}
	}

	static void wing(VertexConsumer buffer, PoseStack.Pose p, int style, int s, int color, float age) {
		switch (style) {
			case 1 -> membrane(buffer, p, s, color, 1.25F, false);
			case 2 -> membrane(buffer, p, s, color, 0.8F, true);
			case 3 -> butterfly(buffer, p, s, color);
			case 4 -> cyber(buffer, p, s, color, age);
			default -> feathers(buffer, p, s, color);
		}
	}

	private static void feathers(VertexConsumer buffer, PoseStack.Pose p, int s, int color) {
		float[][] bone = {{0, 0}, {0.35F, -0.35F}, {0.75F, -0.48F}, {1.15F, -0.3F}};
		for (int i = 0; i < 3; i++) {
			quad(buffer, p, mix(color, 0, 0.45F), 255, s * bone[i][0], bone[i][1], 0, s * bone[i + 1][0], bone[i + 1][1], 0,
					s * bone[i + 1][0], bone[i + 1][1] + 0.08F, 0, s * bone[i][0], bone[i][1] + 0.08F, 0);
		}
		for (int i = 0; i < 11; i++) {
			float t = i / 10F * 3;
			int seg = Math.min(2, (int) t);
			float x = bone[seg][0] + (bone[seg + 1][0] - bone[seg][0]) * (t - seg);
			float y = bone[seg][1] + (bone[seg + 1][1] - bone[seg][1]) * (t - seg) + 0.05F;
			float length = 0.38F + (float) Math.sin(i / 10F * Math.PI) * 0.42F;
			float lean = 0.04F + i * 0.028F, z = 0.004F * (i + 1);
			gradient(buffer, p, color, mix(color, 0xFFFFFF, 0.65F), 240, s * (x - 0.07F), y, z, s * (x + 0.08F), y, z,
					s * (x + lean + 0.05F), y + length * 0.82F, z, s * (x + lean - 0.02F), y + length, z);
		}
	}

	/** Leathery wings: finger bones with skin between them. Devil wings are smaller and horned. */
	private static void membrane(VertexConsumer buffer, PoseStack.Pose p, int s, int color, float size, boolean devil) {
		float[][] tips = {{1.05F, -0.55F}, {1.15F, 0.05F}, {0.85F, 0.45F}, {0.45F, 0.65F}, {0.08F, 0.45F}};
		float wx = 0.4F * size, wy = -0.35F * size;
		int skin = mix(color, 0, devil ? 0.55F : 0.25F), bone = mix(color, 0, devil ? 0.8F : 0.6F);
		for (int i = 0; i < tips.length - 1; i++) {
			float ax = tips[i][0] * size, ay = tips[i][1] * size, bx = tips[i + 1][0] * size, by = tips[i + 1][1] * size;
			// Pull the edge in between two fingers so it scallops
			float mx = (ax + bx) / 2 * 0.86F + wx * 0.14F, my = (ay + by) / 2 * 0.86F + wy * 0.14F;
			quad(buffer, p, skin, 225, s * wx, wy, 0, s * ax, ay, 0, s * mx, my, 0, s * bx, by, 0);
			strut(buffer, p, s, bone, wx, wy, ax, ay, 0.035F);
		}
		quad(buffer, p, skin, 225, 0, 0, 0, s * wx, wy, 0, s * 0.08F * size, 0.45F * size, 0, 0, 0.15F, 0);
		strut(buffer, p, s, bone, 0, 0, wx, wy, 0.06F);
		if (devil) strut(buffer, p, s, 0xF0E6FF, wx, wy, wx + 0.06F, wy - 0.22F, 0.03F);
	}

	private static void strut(VertexConsumer buffer, PoseStack.Pose p, int s, int color, float ax, float ay, float bx, float by, float w) {
		quad(buffer, p, color, 255, s * ax, ay, -0.006F, s * bx, by, -0.006F, s * bx, by + w * 0.4F, -0.006F, s * ax, ay + w, -0.006F);
	}

	private static void butterfly(VertexConsumer buffer, PoseStack.Pose p, int s, int color) {
		int edge = mix(color, 0, 0.75F), light = mix(color, 0xFFFFFF, 0.5F);
		lobe(buffer, p, s, edge, 0.5F, -0.3F, 0.55F, 0.4F, 0);
		lobe(buffer, p, s, color, 0.48F, -0.29F, 0.47F, 0.32F, 0.006F);
		lobe(buffer, p, s, light, 0.6F, -0.35F, 0.2F, 0.14F, 0.012F);
		lobe(buffer, p, s, edge, 0.38F, 0.32F, 0.38F, 0.32F, 0.002F);
		lobe(buffer, p, s, color, 0.37F, 0.31F, 0.31F, 0.25F, 0.008F);
		lobe(buffer, p, s, light, 0.45F, 0.37F, 0.1F, 0.08F, 0.014F);
	}

	/** An oval made of quads, center cx, cy with radii rx, ry. */
	private static void lobe(VertexConsumer buffer, PoseStack.Pose p, int s, int color, float cx, float cy, float rx, float ry, float z) {
		for (int i = 0; i < 8; i++) {
			double a = i * Math.PI / 4, b = (i + 0.5) * Math.PI / 4, c = (i + 1) * Math.PI / 4;
			quad(buffer, p, color, 225, s * cx, cy, z, s * (cx + (float) Math.cos(a) * rx), cy + (float) Math.sin(a) * ry, z,
					s * (cx + (float) Math.cos(b) * rx), cy + (float) Math.sin(b) * ry, z,
					s * (cx + (float) Math.cos(c) * rx), cy + (float) Math.sin(c) * ry, z);
		}
	}

	private static void cyber(VertexConsumer buffer, PoseStack.Pose p, int s, int color, float age) {
		for (int i = 0; i < 5; i++) {
			float pulse = 0.5F + 0.5F * (float) Math.sin(age * 0.2F - i);
			float x = 0.18F + i * 0.05F, y = -0.4F + i * 0.2F, length = 0.95F - i * 0.13F, rise = -0.4F + i * 0.17F;
			int core = mix(color, 0xFFFFFF, pulse * 0.7F);
			quad(buffer, p, core, 255, s * x, y, 0.004F * i, s * (x + length), y + rise, 0.004F * i,
					s * (x + length - 0.06F), y + rise + 0.05F, 0.004F * i, s * x, y + 0.05F, 0.004F * i);
			quad(buffer, p, color, 80, s * (x - 0.03F), y - 0.04F, 0.004F * i - 0.002F, s * (x + length + 0.05F), y + rise - 0.03F, 0.004F * i - 0.002F,
					s * (x + length - 0.06F), y + rise + 0.11F, 0.004F * i - 0.002F, s * (x - 0.03F), y + 0.1F, 0.004F * i - 0.002F);
		}
	}

	private void aura(PoseStack pose, SubmitNodeCollector out, float age, Module m) {
		int style = (int) m.get("auraStyle");
		int color = hsv(m.get("auraHue"), 0.65F);
		float density = m.get("auraDensity"), radius = m.get("auraRadius");
		out.submitCustomGeometry(pose, RenderTypes.debugQuads(), (p, buffer) -> auraShape(buffer, p, style, color, density, radius, age));
	}

	static void auraShape(VertexConsumer buffer, PoseStack.Pose p, int style, int color, float density, float radius, float age) {
			int n = Math.max(3, Math.round(14 * density));
			switch (style) {
				case 1 -> {
					// Ground circle: two bands of segments turning against each other
					for (int band = 0; band < 2; band++) {
						float r = radius * (band == 0 ? 1 : 0.72F), spin = age * (band == 0 ? 0.03F : -0.045F);
						int parts = Math.max(6, Math.round(20 * density));
						for (int i = 0; i < parts; i++) {
							double a = spin + i * Math.PI * 2 / parts, b = a + Math.PI * 2 / parts * 0.7;
							quad(buffer, p, mix(color, 0xFFFFFF, i % 2 * 0.4F), 190,
									cos(a) * r, 1.49F, sin(a) * r, cos(b) * r, 1.49F, sin(b) * r,
									cos(b) * (r - 0.08F), 1.49F, sin(b) * (r - 0.08F), cos(a) * (r - 0.08F), 1.49F, sin(a) * (r - 0.08F));
						}
					}
				}
				case 2 -> {
					for (int i = 0; i < n * 2; i++) {
						float life = (age * 0.05F + i * 0.618F) % 1;
						double a = i * 2.4;
						float size = 0.11F * (1 - life), r = radius * (0.7F + i % 3 * 0.15F);
						box(buffer, p, cos(a) * r - size / 2, 1.5F - life * 1.1F - size, sin(a) * r - size / 2, size, size * 1.8F, size,
								mix(color, 0xFFE070, life), (int) (230 * (1 - life)));
					}
				}
				case 3 -> {
					for (int i = 0; i < n / 2 + 2; i++) {
						float life = (age * 0.018F + i * 0.618F) % 1;
						double a = i * 2.4 + age * 0.02;
						float x = cos(a) * radius, z = sin(a) * radius, y = 1.4F - life * 1.7F;
						String[] heart = {"0110110", "1111111", "1111111", "0111110", "0011100", "0001000"};
						for (int row = 0; row < heart.length; row++) {
							for (int col = 0; col < 7; col++) {
								if (heart[row].charAt(col) == '1') {
									box(buffer, p, x + (col - 3.5F) * 0.022F, y + row * 0.022F, z, 0.022F, 0.022F, 0.012F, color, (int) (240 * (1 - life * life)));
								}
							}
						}
					}
				}
				case 4 -> {
					for (int i = 0; i < n * 2; i++) {
						float life = (age * 0.012F + i * 0.618F) % 1;
						double a = i * 2.4 + life * 3;
						float r = radius * (0.5F + i % 4 * 0.2F), x = cos(a) * r, z = sin(a) * r, y = -0.4F + life * 1.9F;
						float turn = age * 0.08F + i;
						float dx = cos(turn) * 0.05F, dy = sin(turn) * 0.03F;
						quad(buffer, p, mix(color, 0xFFFFFF, i % 3 * 0.25F), 235,
								x - dx, y, z, x, y - 0.03F - dy, z, x + dx, y, z, x, y + 0.04F + dy, z);
					}
				}
				case 5 -> {
					int bolts = Math.max(2, Math.round(7 * density));
					int frame = (int) (age / 2);
					for (int i = 0; i < bolts; i++) {
						java.util.Random random = new java.util.Random(frame * 31L + i);
						double a = random.nextDouble() * Math.PI * 2;
						float x = cos(a) * radius, z = sin(a) * radius, y = random.nextFloat() * 1.5F - 0.2F;
						for (int part = 0; part < 4; part++) {
							float nx = x + (random.nextFloat() - 0.5F) * 0.18F, ny = y + 0.1F;
							quad(buffer, p, mix(color, 0xFFFFFF, 0.6F), 240, x, y, z, nx, ny, z, nx + 0.018F, ny, z, x + 0.018F, y, z);
							x = nx;
							y = ny;
						}
					}
				}
				default -> {
					for (int ring = 0; ring < 2; ring++) {
						for (int i = 0; i < n * 3 / 4; i++) {
							double a = i * Math.PI * 2 / (n * 3 / 4) + age * (ring == 0 ? 0.07 : -0.05);
							float r = radius * (ring == 0 ? 1 : 0.8F);
							float x = cos(a) * r, z = sin(a) * r;
							float y = (ring == 0 ? 1.35F : 0.65F) + sin(a * 2 + age * 0.1) * 0.12F;
							int tone = mix(color, 0xFFFFFF, i % 2 * 0.5F);
							box(buffer, p, x - 0.025F, y - 0.06F, z - 0.025F, 0.05F, 0.12F, 0.05F, tone, 220);
							box(buffer, p, x - 0.05F, y - 0.09F, z - 0.05F, 0.1F, 0.18F, 0.1F, tone, 60);
						}
					}
				}
			}
	}

	private static float cos(double a) {
		return (float) Math.cos(a);
	}

	private static float sin(double a) {
		return (float) Math.sin(a);
	}
}
