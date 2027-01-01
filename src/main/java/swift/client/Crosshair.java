package swift.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.LivingEntity;

public class Crosshair {
	private static float spread;

	static void draw(GuiGraphics g) {
		Minecraft mc = Minecraft.getInstance();
		Module m = Modules.of("crosshair");
		boolean busy = mc.player.getDeltaMovement().horizontalDistance() > 0.05 || mc.options.keyAttack.isDown();
		spread += ((m.flag("spread") && busy ? 3 : 0) - spread) * 0.2F;

		int color = 0xFF000000 | (m.flag("target") && mc.crosshairPickEntity instanceof LivingEntity ? 0xFF4040 : m.color(0));
		int size = (int) m.get("size"), t = (int) m.get("thickness"), outline = (int) m.get("outline");
		int gap = (int) m.get("gap") + Math.round(spread);
		int cx = g.guiWidth() / 2, cy = g.guiHeight() / 2, h = t / 2;

		switch ((int) m.get("preset")) {
			case 1 -> bar(g, cx - h, cy - h, t + 1, t + 1, outline, color);
			case 2 -> {
				int radius = size + gap;
				for (int a = 0; a < 360; a += 8) {
					int x = cx + (int) Math.round(Math.cos(Math.toRadians(a)) * radius), y = cy + (int) Math.round(Math.sin(Math.toRadians(a)) * radius);
					bar(g, x, y, t, t, outline, color);
				}
			}
			case 3 -> {
				for (int i = 0; i < size; i++) {
					bar(g, cx - i - h, cy + gap + i, t, t, outline, color);
					bar(g, cx + i - h, cy + gap + i, t, t, outline, color);
				}
			}
			default -> {
				// Cross, or T-shape without the top arm
				if ((int) m.get("preset") != 4) bar(g, cx - h, cy - gap - size, t, size, outline, color);
				bar(g, cx - h, cy + gap + 1, t, size, outline, color);
				bar(g, cx - gap - size, cy - h, size, t, outline, color);
				bar(g, cx + gap + 1, cy - h, size, t, outline, color);
			}
		}
	}

	private static void bar(GuiGraphics g, int x, int y, int w, int h, int outline, int color) {
		if (outline > 0) g.fill(x - outline, y - outline, x + w + outline, y + h + outline, 0x90000000);
		g.fill(x, y, x + w, y + h, color);
	}
}
