package swift.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

/** Colored quads and boxes that cosmetics are built from. */
class Shapes {
	static int mix(int a, int b, float t) {
		int result = 0;
		for (int shift = 0; shift <= 16; shift += 8) {
			int x = a >> shift & 255, y = b >> shift & 255;
			result |= (int) (x + (y - x) * t) << shift;
		}
		return result;
	}

	static int hsv(float hue, float sat) {
		return java.awt.Color.HSBtoRGB(hue, sat, 1) & 0xFFFFFF;
	}

	static void vertex(VertexConsumer buffer, PoseStack.Pose pose, int color, int alpha, float x, float y, float z) {
		buffer.addVertex(pose, x, y, z).setColor(color >> 16 & 255, color >> 8 & 255, color & 255, alpha);
	}

	static void quad(VertexConsumer buffer, PoseStack.Pose pose, int color, int alpha, float... v) {
		for (int i = 0; i < 12; i += 3) vertex(buffer, pose, color, alpha, v[i], v[i + 1], v[i + 2]);
	}

	/** A quad whose first two corners have one color and the last two another. */
	static void gradient(VertexConsumer buffer, PoseStack.Pose pose, int from, int to, int alpha, float... v) {
		for (int i = 0; i < 12; i += 3) vertex(buffer, pose, i < 6 ? from : to, alpha, v[i], v[i + 1], v[i + 2]);
	}

	/** x, y, z is the corner with the lowest values; each face gets its own shade. */
	static void box(VertexConsumer b, PoseStack.Pose p, float x, float y, float z, float w, float h, float d, int color, int alpha) {
		float X = x + w, Y = y + h, Z = z + d;
		quad(b, p, color, alpha, x, y, z, X, y, z, X, y, Z, x, y, Z);
		quad(b, p, mix(color, 0, 0.4F), alpha, x, Y, z, x, Y, Z, X, Y, Z, X, Y, z);
		quad(b, p, mix(color, 0, 0.08F), alpha, x, y, z, x, Y, z, X, Y, z, X, y, z);
		quad(b, p, mix(color, 0, 0.16F), alpha, x, y, Z, X, y, Z, X, Y, Z, x, Y, Z);
		quad(b, p, mix(color, 0, 0.25F), alpha, x, y, z, x, y, Z, x, Y, Z, x, Y, z);
		quad(b, p, mix(color, 0, 0.25F), alpha, X, y, z, X, Y, z, X, Y, Z, X, y, Z);
	}
}
