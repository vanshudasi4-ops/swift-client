package swift.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.BlockOutlineRenderState;

/** Custom color, thickness and fill for the block you are looking at. */
public class BlockOverlay {
	private static boolean active() {
		return Modules.on("blockoutline") && !Modules.on("vanilla");
	}

	public static int color(int original) {
		if (!active()) return original;
		Module m = Modules.of("blockoutline");
		return (int) (m.get("alpha") * 255) << 24 | m.color(0);
	}

	public static float width(float original) {
		return active() ? Modules.of("blockoutline").get("width") : original;
	}

	public static void fill(PoseStack pose, double camX, double camY, double camZ, BlockOutlineRenderState state) {
		// With high contrast on, the outline buffer is reused, so leave the buffers alone
		if (!active() || state.highContrast()) return;
		Module m = Modules.of("blockoutline");
		if (m.get("fill") <= 0) return;
		int argb = (int) (m.get("fill") * 255) << 24 | m.color(0);
		VertexConsumer buffer = Minecraft.getInstance().renderBuffers().bufferSource().getBuffer(RenderTypes.debugQuads());
		PoseStack.Pose p = pose.last();
		double ox = state.pos().getX() - camX, oy = state.pos().getY() - camY, oz = state.pos().getZ() - camZ;
		state.shape().forAllBoxes((x0, y0, z0, x1, y1, z1) -> {
			float a = (float) (ox + x0 - 0.002), b = (float) (oy + y0 - 0.002), c = (float) (oz + z0 - 0.002);
			float d = (float) (ox + x1 + 0.002), e = (float) (oy + y1 + 0.002), f = (float) (oz + z1 + 0.002);
			float[][] faces = {
					{a, b, c, d, b, c, d, b, f, a, b, f}, {a, e, c, a, e, f, d, e, f, d, e, c},
					{a, b, c, a, e, c, d, e, c, d, b, c}, {a, b, f, d, b, f, d, e, f, a, e, f},
					{a, b, c, a, b, f, a, e, f, a, e, c}, {d, b, c, d, e, c, d, e, f, d, b, f}};
			for (float[] q : faces) {
				for (int i = 0; i < 12; i += 3) buffer.addVertex(p, q[i], q[i + 1], q[i + 2]).setColor(argb);
			}
		});
	}
}
