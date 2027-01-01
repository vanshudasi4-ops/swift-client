package swift.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Util;

/** Splash art. Game fonts are not loaded yet, so the percentage is drawn from blocks. */
public class LoadingArt {
	// 3x5 bitmaps for 0-9 and %, one row per three bits
	private static final int[] DIGITS = {0b111101101101111, 0b010110010010111, 0b111001111100111, 0b111001111001111, 0b101101111001001,
			0b111100111001111, 0b111100111101111, 0b111001001001001, 0b111101111101111, 0b111101111001111, 0b101001010100101};

	public static void draw(GuiGraphics g, float progress, long fadeOutStart) {
		if (SwiftClient.config == null || !Modules.on("loading") || Modules.on("vanilla")) return;
		float alpha = fadeOutStart < 0 ? 1 : Math.max(0, Math.min(1, 2 - (Util.getMillis() - fadeOutStart) / 1000F));
		if (alpha <= 0) return;
		g.nextStratum();
		int w = g.guiWidth(), h = g.guiHeight();
		MainMenu.background(g, w, h, alpha);
		float pulse = (float) Math.sin(System.currentTimeMillis() / 400.0);
		int size = 56 + Math.round(pulse * 2);
		Ui.round(g, w / 2 - size / 2 - 5, h / 2 - 40 - size / 2 - 5, size + 10, size + 10, 14, Ui.argb(alpha * (0.2F + 0.1F * pulse), Ui.PURPLE));
		Ui.logo(g, w / 2 - size / 2, h / 2 - 40 - size / 2, size, alpha);
		Ui.round(g, w / 2 - 80, h / 2 + 22, 160, 6, 3, Ui.argb(alpha * 0.8F, 0x2A1A4F));
		Ui.round(g, w / 2 - 80, h / 2 + 22, Math.max(6, (int) (160 * progress)), 6, 3, Ui.argb(alpha, Ui.PURPLE));

		String percent = Math.min(100, Math.round(progress * 100)) + "%";
		int x = w / 2 - percent.length() * 4;
		for (char c : percent.toCharArray()) {
			int bits = DIGITS[c == '%' ? 10 : c - '0'];
			for (int i = 0; i < 15; i++) {
				if ((bits >> (14 - i) & 1) == 1) g.fill(x + i % 3 * 2, h / 2 + 36 + i / 3 * 2, x + i % 3 * 2 + 2, h / 2 + 38 + i / 3 * 2, Ui.argb(alpha, Ui.WHITE));
			}
			x += 8;
		}
	}
}
