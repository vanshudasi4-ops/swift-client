package swift.client;

import com.mojang.blaze3d.platform.NativeImage;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;

/**
 * Line icons and glowing badges drawn from shapes. Each is rendered once at the exact number of
 * screen pixels it covers, so it stays sharp at every GUI scale.
 */
class Icons {
	private static final Map<String, Identifier> CACHE = new HashMap<>();

	/** Screen pixels per menu unit, set by the menu before it draws. */
	static float pixels = 2;

	private static String shapes(String name) {
		return switch (name) {
			case "modules" -> "R 3 3 7 7 2;R 14 3 7 7 2;R 3 14 7 7 2;R 14 14 7 7 2";
			case "hud" -> "L 12 3 12 21;L 3 12 21 12;L 9 6 12 3 15 6;L 9 18 12 21 15 18;L 6 9 3 12 6 15;L 18 9 21 12 18 15";
			case "close" -> "L 6 6 18 18;L 18 6 6 18";
			case "back" -> "L 20 12 4 12;L 10 6 4 12 10 18";
			case "power" -> "L 12 3 12 12;L 8 5.5 5 8.5 4 12 5 16 8 19.5 12 20.5 16 19.5 19 16 20 12 19 8.5 16 5.5";
			case "search" -> "C 10.5 10.5 6.5;L 15.5 15.5 21 21";
			case "fpsboost" -> "P 13 2 5 13 11 13 10 22 19 10 13 10";
			case "motionblur" -> "C 16 12 5;L 2 8 9 8;L 3 12 8 12;L 2 16 9 16";
			case "saturation" -> "P 12 3 18 12 18.5 15 17 18.5 14.5 20.5 12 21 9.5 20.5 7 18.5 5.5 15 6 12;L 12 8 12 21";
			case "crosshair" -> "C 12 12 7;L 12 2 12 8;L 12 16 12 22;L 2 12 8 12;L 16 12 22 12";
			case "keys" -> "R 9 3 6 6 1.5;R 2 13 6 6 1.5;R 9 13 6 6 1.5;R 16 13 6 6 1.5";
			case "fps" -> "L 3 18 3 13 5 8.5 8.5 6 12 5 15.5 6 19 8.5 21 13 21 18;L 12 15 16 10;D 12 16 2";
			case "ping" -> "L 2.5 9 7 5.5 12 4 17 5.5 21.5 9;L 6 13 9 10.5 12 10 15 10.5 18 13;L 9.5 16.5 12 15 14.5 16.5;D 12 19.5 1.8";
			case "cps" -> "R 6 2 12 20 6;L 12 6 12 10";
			case "armor" -> "P 8 3 3 7 5 11 7 10 7 21 17 21 17 10 19 11 21 7 16 3 14 5 10 5";
			case "potions" -> "L 9 3 15 3;L 10 3 10 9 5 18 6 21 18 21 19 18 14 9 14 3;L 8 15 16 15";
			case "shield" -> "P 12 3 20 6 19 14 12 21 5 14 4 6;L 9 12 11 14 15 9";
			case "coords" -> "C 12 12 9;P 16 8 14 14 8 16 10 10";
			case "combo" -> "L 5 12 12 6 19 12;L 5 19 12 13 19 19";
			case "reach" -> "P 2 15 15 2 22 9 9 22;L 7 10 10 13;L 11 6 13 8;L 15 10 17 8";
			case "pvpinfo" -> "C 12 8 4.5;L 4 21 5 17 8 15 16 15 19 17 20 21";
			case "items" -> "P 12 3 21 7.5 21 16.5 12 21 3 16.5 3 7.5;L 3 7.5 12 12 21 7.5;L 12 12 12 21";
			case "waypoints" -> "P 12 22 6 14 5 10 7 5 12 3 17 5 19 10 18 14;C 12 10 2.5";
			case "zoom" -> "C 10.5 10.5 6.5;L 15.5 15.5 21 21;L 10.5 8 10.5 13;L 8 10.5 13 10.5";
			case "freelook" -> "P 2 12 7 6.5 12 5 17 6.5 22 12 17 17.5 12 19 7 17.5;C 12 12 3";
			case "snaplook" -> "R 2 7 20 13 3;L 8 7 10 4 14 4 16 7;C 12 13.5 3.5";
			case "sprint" -> "C 14 4.5 2;L 7 11 10 8 13 8 15 12 19 13;L 13 8 10 15 14 17 14 22;L 10 15 7 19 3 19";
			case "sneak" -> "L 6 9 12 15 18 9;L 5 20 19 20;L 12 3 12 15";
			case "fov" -> "L 3 5 12 20 21 5;L 6 10 9 8 12 7.5 15 8 18 10";
			case "time" -> "C 12 12 9;L 12 7 12 12 16 14";
			case "weather" -> "L 7 16 4 14 4 11 7 9 8 6 12 4 16 6 17 9 20 11 20 14 17 16 7 16;L 8 19 7 22;L 12 19 11 22;L 16 19 15 22";
			case "hitbox" -> "L 3 8 3 3 8 3;L 16 3 21 3 21 8;L 21 16 21 21 16 21;L 8 21 3 21 3 16;R 8 8 8 8 1";
			case "hitcolor" -> "P 12 2 14 9 21 7 16 12 21 17 14 15 12 22 10 15 3 17 8 12 3 7 10 9";
			case "nick" -> "P 3 3 12 3 21 12 12 21 3 12;C 8 8 1.5";
			case "copychat" -> "R 8 8 13 13 2;L 16 4 16 3 3 3 3 16 4 16";
			case "fullbright" -> "C 12 12 4.5;L 12 2 12 4;L 12 20 12 22;L 2 12 4 12;L 20 12 22 12;L 5 5 6.5 6.5;L 17.5 17.5 19 19;L 19 5 17.5 6.5;L 6.5 17.5 5 19";
			case "old17" -> "L 20 4 9 15;L 20 4 20 8;L 20 4 16 4;L 6 12 12 18;L 8 16 3 21";
			case "fire" -> "P 12 2 15 7 19 11 19.5 15 17 20 12 22 7 20 4.5 15 5 11 8 8 9 11";
			case "smartdc" -> "L 14 4 5 4 5 20 14 20;L 10 12 21 12;L 17 8 21 12 17 16";
			case "afk" -> "L 4 6 11 6 4 14 11 14;L 13 11 19 11 13 19 19 19";
			case "bedwars" -> "P 7 4 17 4 22 10 12 21 2 10;L 2 10 22 10;L 7 4 12 21 17 4";
			case "media" -> "C 7 18 3;C 18 16 3;L 10 18 10 5 21 3 21 16;L 10 9 21 7";
			case "cosmetics" -> "P 8 3 2 7 4.5 11.5 7 10.5 7 21 17 21 17 10.5 19.5 11.5 22 7 16 3 14 5 12 5.5 10 5";
			case "shieldcolor" -> "P 12 3 20 6 19 14 12 21 5 14 4 6;D 12 11 3";
			case "stretch" -> "L 2 12 22 12;L 6 8 2 12 6 16;L 18 8 22 12 18 16;L 2 4 22 4;L 2 20 22 20";
			case "blockoutline" -> "P 12 3 20 7.5 20 16.5 12 21 4 16.5 4 7.5;D 12 12 2.5";
			case "scoreboard" -> "R 4 3 16 18 2;L 8 8 12 8;L 8 12 12 12;L 8 16 12 16;D 16 8 1.2;D 16 12 1.2;D 16 16 1.2";
			case "mainmenu" -> "L 3 11 12 3 21 11;L 5 10 5 21 19 21 19 10;L 10 21 10 15 14 15 14 21";
			case "loading" -> "L 12 2 12 6;L 12 18 12 22;L 5 5 8 8;L 16 16 19 19;L 2 12 6 12;L 18 12 22 12;L 5 19 8 16";
			case "font" -> "L 4 7 4 4 20 4 20 7;L 12 4 12 20;L 9 20 15 20";
			case "guiblur" -> "C 9 9 6;C 15 15 6";
			case "vanilla" -> "R 3 3 18 18 3;L 3 10 21 10;L 10 10 10 21";
			case "wings" -> "P 11 13 7 6 2 5 3 10 5 11 4 14 7 14 7 17;P 13 13 17 6 22 5 21 10 19 11 20 14 17 14 17 17";
			case "paw" -> "D 6 10 2.2;D 10 5.5 2.2;D 14 5.5 2.2;D 18 10 2.2;P 12 11 17 16 16.5 19.5 14 20 12 18.5 10 20 7.5 19.5 7 16";
			case "aura" -> "P 11 3 13 9 19 11 13 13 11 19 9 13 3 11 9 9;D 19 4 1.5;D 18 19 2";
			case "sliders" -> "L 4 6 20 6;L 4 12 20 12;L 4 18 20 18;D 15 6 2.6;D 8 12 2.6;D 16 18 2.6";
			default -> "C 12 12 8";
		};
	}

	/** An icon filling a size x size square, tinted with an ARGB color. */
	static void draw(GuiGraphics g, String name, float x, float y, float size, int color) {
		int px = Math.max(8, Math.round(size * pixels));
		blit(g, CACHE.computeIfAbsent(name + "_" + px, k -> texture(k, paint(shapes(name), px))), x, y, size, px, color);
	}

	/** A rounded square, optionally with a soft glow that reaches past its edges. */
	static void badge(GuiGraphics g, float x, float y, float size, int color, float glow) {
		float margin = size * 0.3F, full = size + margin * 2;
		int px = Math.max(8, Math.round(full * pixels));
		if (glow > 0) {
			int alpha = (int) ((color >>> 24) * glow);
			blit(g, CACHE.computeIfAbsent("glow_" + px, k -> texture(k, square(px, true))), x - margin, y - margin, full, px,
					alpha << 24 | color & 0xFFFFFF);
		}
		blit(g, CACHE.computeIfAbsent("square_" + px, k -> texture(k, square(px, false))), x - margin, y - margin, full, px, color);
	}

	private static void blit(GuiGraphics g, Identifier id, float x, float y, float size, int px, int color) {
		g.pose().pushMatrix();
		g.pose().translate(x, y);
		g.pose().scale(size / px, size / px);
		g.blit(RenderPipelines.GUI_TEXTURED, id, 0, 0, 0.0F, 0.0F, px, px, px, px, color);
		g.pose().popMatrix();
	}

	private static Identifier texture(String key, NativeImage image) {
		Identifier id = Identifier.fromNamespaceAndPath("swiftclient", "icons/" + key);
		Minecraft.getInstance().getTextureManager().register(id, new DynamicTexture(() -> "swift " + key, image));
		return id;
	}

	private static void put(NativeImage image, int x, int y, float coverage) {
		image.setPixel(x, y, (int) (Math.max(0, Math.min(1, coverage)) * 255) << 24 | 0xFFFFFF);
	}

	/** The square takes up the middle 1 / 1.6 of the image; the glow fades out around it. */
	private static NativeImage square(int px, boolean glow) {
		NativeImage image = new NativeImage(px, px, false);
		float side = px / 1.6F, radius = side * 0.28F, half = side / 2 - radius, middle = px / 2F;
		for (int y = 0; y < px; y++) {
			for (int x = 0; x < px; x++) {
				float dx = Math.max(Math.abs(x + 0.5F - middle) - half, 0), dy = Math.max(Math.abs(y + 0.5F - middle) - half, 0);
				float distance = (float) Math.sqrt(dx * dx + dy * dy) - radius;
				if (glow) {
					float fade = Math.max(0, 1 - Math.max(0, distance) / (side * 0.3F));
					put(image, x, y, fade * fade * 0.8F);
				} else {
					put(image, x, y, 0.5F - distance);
				}
			}
		}
		return image;
	}

	private static NativeImage paint(String shapes, int px) {
		NativeImage image = new NativeImage(px, px, false);
		float unit = px / 24F;
		// Never thinner than a pixel and a bit, so small icons stay readable
		float half = Math.max(0.65F, unit * 0.95F);
		float[] best = new float[px * px];
		for (String shape : shapes.split(";")) {
			String[] part = shape.split(" ");
			float[] v = new float[part.length - 1];
			for (int i = 0; i < v.length; i++) v[i] = Float.parseFloat(part[i + 1]) * unit;
			for (int y = 0; y < px; y++) {
				for (int x = 0; x < px; x++) {
					float cover = cover(part[0].charAt(0), v, x + 0.5F, y + 0.5F, half);
					best[y * px + x] = Math.max(best[y * px + x], cover);
				}
			}
		}
		for (int y = 0; y < px; y++) for (int x = 0; x < px; x++) put(image, x, y, best[y * px + x]);
		return image;
	}

	/** How much of the pixel at (x, y) the shape covers. */
	private static float cover(char kind, float[] v, float x, float y, float half) {
		float distance = Float.MAX_VALUE;
		switch (kind) {
			case 'D' -> {
				return 0.5F - ((float) Math.hypot(x - v[0], y - v[1]) - v[2]);
			}
			case 'C' -> distance = Math.abs((float) Math.hypot(x - v[0], y - v[1]) - v[2]);
			case 'R' -> {
				float hw = v[2] / 2 - v[4], hh = v[3] / 2 - v[4];
				float qx = Math.abs(x - (v[0] + v[2] / 2)) - hw, qy = Math.abs(y - (v[1] + v[3] / 2)) - hh;
				float outside = (float) Math.hypot(Math.max(qx, 0), Math.max(qy, 0));
				distance = Math.abs(outside + Math.min(Math.max(qx, qy), 0) - v[4]);
			}
			default -> {
				int points = v.length / 2, segments = kind == 'P' ? points : points - 1;
				for (int i = 0; i < segments; i++) {
					int j = (i + 1) % points;
					float ax = v[i * 2], ay = v[i * 2 + 1], bx = v[j * 2] - ax, by = v[j * 2 + 1] - ay;
					float t = Math.max(0, Math.min(1, ((x - ax) * bx + (y - ay) * by) / Math.max(1e-4F, bx * bx + by * by)));
					distance = Math.min(distance, (float) Math.hypot(x - ax - bx * t, y - ay - by * t));
				}
			}
		}
		return 0.5F - (distance - half);
	}
}
