package swift.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.BiConsumer;
import net.minecraft.client.gui.GuiGraphics;

/** Flat pictures of the cosmetic models for the menu tiles, drawn one pixel row at a time. */
class Preview {
	private record Quad(float[] x, float[] y, float depth, int color) {}

	private static final class Collector implements VertexConsumer {
		final List<float[]> points = new ArrayList<>();
		final List<Integer> colors = new ArrayList<>();

		@Override public VertexConsumer addVertex(float x, float y, float z) {
			points.add(new float[] {x, y, z});
			colors.add(0xFFFFFFFF);
			return this;
		}
		@Override public VertexConsumer setColor(int r, int g, int b, int a) {
			return setColor(a << 24 | r << 16 | g << 8 | b);
		}
		@Override public VertexConsumer setColor(int argb) {
			colors.set(colors.size() - 1, argb);
			return this;
		}
		@Override public VertexConsumer setUv(float u, float v) { return this; }
		@Override public VertexConsumer setUv1(int u, int v) { return this; }
		@Override public VertexConsumer setUv2(int u, int v) { return this; }
		@Override public VertexConsumer setNormal(float x, float y, float z) { return this; }
		@Override public VertexConsumer setLineWidth(float width) { return this; }
	}

	/** Draws the model so that it fills the box. */
	static void draw(GuiGraphics g, int x, int y, int w, int h, float turn, BiConsumer<VertexConsumer, PoseStack.Pose> model) {
		Collector c = new Collector();
		model.accept(c, new PoseStack().last());
		float cos = (float) Math.cos(turn), sin = (float) Math.sin(turn);
		List<Quad> quads = new ArrayList<>();
		float minX = 1e9F, maxX = -1e9F, minY = 1e9F, maxY = -1e9F;
		for (int i = 0; i + 3 < c.points.size(); i += 4) {
			float[] qx = new float[4], qy = new float[4];
			float depth = 0;
			for (int k = 0; k < 4; k++) {
				float[] v = c.points.get(i + k);
				float z = v[0] * sin + v[2] * cos;
				qx[k] = v[0] * cos - v[2] * sin;
				// Looking slightly down
				qy[k] = v[1] - z * 0.18F;
				depth += z;
				minX = Math.min(minX, qx[k]);
				maxX = Math.max(maxX, qx[k]);
				minY = Math.min(minY, qy[k]);
				maxY = Math.max(maxY, qy[k]);
			}
			quads.add(new Quad(qx, qy, depth, c.colors.get(i)));
		}
		if (quads.isEmpty()) return;
		quads.sort(Comparator.comparingDouble((Quad q) -> q.depth).reversed());
		// Work at twice the GUI resolution for smoother edges
		float k = Math.min(w * 2 / Math.max(0.01F, maxX - minX), h * 2 / Math.max(0.01F, maxY - minY));
		float ox = (x + w / 2F) * 2 - (minX + maxX) / 2 * k, oy = (y + h / 2F) * 2 - (minY + maxY) / 2 * k;
		g.pose().pushMatrix();
		g.pose().scale(0.5F, 0.5F);
		for (Quad q : quads) {
			float top = 1e9F, bottom = -1e9F;
			for (float v : q.y) {
				top = Math.min(top, v * k + oy);
				bottom = Math.max(bottom, v * k + oy);
			}
			for (int row = (int) Math.floor(top); row < Math.ceil(bottom); row++) {
				float centre = Math.max(top, Math.min(bottom, row + 0.5F));
				float from = 1e9F, to = -1e9F;
				for (int e = 0; e < 4; e++) {
					float ay = q.y[e] * k + oy, by = q.y[(e + 1) % 4] * k + oy;
					if (centre < Math.min(ay, by) || centre > Math.max(ay, by) || ay == by) continue;
					float ax = q.x[e] * k + ox, bx = q.x[(e + 1) % 4] * k + ox;
					float at = ax + (bx - ax) * (centre - ay) / (by - ay);
					from = Math.min(from, at);
					to = Math.max(to, at);
				}
				if (to >= from) g.fill(Math.round(from), row, Math.max(Math.round(to), Math.round(from) + 1), row + 1, q.color);
			}
		}
		g.pose().popMatrix();
	}
}
