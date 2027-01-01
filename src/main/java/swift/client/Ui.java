package swift.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.resources.Identifier;

/** Shared drawing: custom font, rounded panels and easing. */
public class Ui {
	public public static final int PURPLE = 0x7C3AED, LILAC = 0xC9A7FF, WHITE = 0xFFFFFF, MUTED = 0xB9A8DD, DARK = 0x140C26;
	private static final FontDescription FONT = new FontDescription.Resource(Identifier.fromNamespaceAndPath("swiftclient", "ui"));

	static int argb(float alpha, int rgb) {
		return (Math.max(0, Math.min(255, (int) (alpha * 255))) << 24) | (rgb & 0xFFFFFF);
	}

	static Component text(String s) {
		var c = Component.literal(s);
		return Modules.on("font") ? c.withStyle(style -> style.withFont(FONT)) : c;
	}

	static int width(String s) {
		return Minecraft.getInstance().font.width(text(s));
	}

	static void draw(GuiGraphics g, String s, int x, int y, int argb, boolean shadow) {
		// Text with almost no alpha is drawn opaque by the game, so skip it
		if ((argb >>> 24) > 8) g.drawString(Minecraft.getInstance().font, text(s), x, y, argb, shadow);
	}

	static void center(GuiGraphics g, String s, int cx, int y, int argb) {
		draw(g, s, cx - width(s) / 2, y, argb, false);
	}

	/** Rounded rectangle, drawn at half-pixel detail with soft edges. */
	static void round(GuiGraphics g, int x, int y, int w, int h, int radius, int argb) {
		if (w <= 0 || h <= 0 || (argb >>> 24) == 0) return;
		int r = Math.min(radius, Math.min(w, h) / 2) * 2;
		if (r <= 0) {
			g.fill(x, y, x + w, y + h, argb);
			return;
		}
		g.pose().pushMatrix();
		g.pose().translate(x, y);
		g.pose().scale(0.5F, 0.5F);
		int W = w * 2, H = h * 2;
		g.fill(0, r, W, H - r, argb);
		for (int i = 0; i < r; i++) {
			double dy = r - i - 0.5;
			double inset = r - Math.sqrt(r * r - dy * dy);
			int whole = (int) Math.ceil(inset);
			int soft = argb((argb >>> 24) / 255F * (float) (whole - inset), argb);
			for (int row : new int[] {i, H - 1 - i}) {
				g.fill(whole, row, W - whole, row + 1, argb);
				if (whole > 0) {
					g.fill(whole - 1, row, whole, row + 1, soft);
					g.fill(W - whole, row, W - whole + 1, row + 1, soft);
				}
			}
		}
		g.pose().popMatrix();
	}

	/** Glass panel: translucent fill, top sheen and a thin glowing edge. */
	public static void panel(GuiGraphics g, int x, int y, int w, int h, int radius, float alpha, int fill, boolean glow, int edge) {
		if (glow) {
			round(g, x - 2, y - 2, w + 4, h + 4, radius + 2, argb(alpha * 0.12F, edge));
			round(g, x - 1, y - 1, w + 2, h + 2, radius + 1, argb(alpha * 0.45F, edge));
		}
		round(g, x, y, w, h, radius, argb(alpha, fill));
		if (h > radius * 2) g.fillGradient(x + radius, y + 1, x + w - radius, y + h / 2, argb(alpha * 0.10F, LILAC), 0);
	}

	static float easeOutExpo(float t) {
		return t >= 1 ? 1 : 1 - (float) Math.pow(2, -10 * t);
	}

	static float easeOutBack(float t) {
		float u = t - 1;
		return 1 + 2.2F * u * u * u + 1.2F * u * u;
	}

	/** The S logo from rectangles, usable before any textures are loaded. */
	static void logo(GuiGraphics g, int x, int y, int size, float alpha) {
		round(g, x, y, size, size, size / 5, argb(alpha, 0x2A1650));
		for (int row = 0; row < size / 3; row++) {
			float t = row / (size / 3F);
			int shift = (int) ((1 - t) * size * 0.12F);
			boolean bar = t < 0.34F;
			int left = x + size / 5 + (bar ? shift : 0), top = y + size / 6 + row;
			g.fill(left, top, left + (int) (size * (bar ? 0.52F : 0.2F)), top + 1, argb(alpha, WHITE));
			int bottom = y + size - size / 6 - row - 1;
			int right = x + size - size / 5 - (bar ? shift : 0);
			g.fill(right - (int) (size * (bar ? 0.52F : 0.2F)), bottom, right, bottom + 1, argb(alpha, 0xA77BFF));
		}
		g.fill(x + size / 4, y + size / 2 - size / 14, x + size - size / 4, y + size / 2 + size / 14, argb(alpha, LILAC));
	}
}
