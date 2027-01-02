package swift.client;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;

/** Purple and black pieces shared by the mod menu and the cosmetics screen. */
class Theme {
	static final int BLACK = 0x0A0710, SIDE = 0x120C1A, CARD = 0x18111F, CARD_ON = 0x2B1148, ACCENT = 0x8B3DFF, DIM = 0x8F84A6;

	static void box(GuiGraphics g, int x, int y, int w, int h, int r, int color, float alpha) {
		Ui.round(g, x, y, w, h, r, Ui.argb(alpha, color));
	}

	/** A box with a thin rim, glowing when highlighted. */
	static void card(GuiGraphics g, int x, int y, int w, int h, boolean on, boolean hover, float alpha) {
		if (hover) box(g, x - 3, y - 3, w + 6, h + 6, 9, ACCENT, alpha * 0.22F);
		if (on) box(g, x - 1, y - 1, w + 2, h + 2, 7, ACCENT, alpha * (hover ? 1 : 0.7F));
		else box(g, x - 1, y - 1, w + 2, h + 2, 7, hover ? 0x6B5A8A : 0x2A2136, alpha);
		box(g, x, y, w, h, 6, on ? CARD_ON : CARD, alpha);
	}

	static void toggle(GuiGraphics g, int x, int y, boolean on, float alpha) {
		if (on) box(g, x - 2, y - 2, 22, 13, 6, ACCENT, alpha * 0.28F);
		box(g, x, y, 18, 9, 4, on ? ACCENT : 0x3A3248, alpha);
		box(g, on ? x + 10 : x + 1, y + 1, 7, 7, 3, Ui.WHITE, alpha);
	}

	/** A module's icon in its rounded badge, glowing when the module is on. */
	static void badge(GuiGraphics g, String icon, int x, int y, int size, boolean on, boolean hover, float alpha) {
		Icons.badge(g, x, y, size, Ui.argb(alpha, on ? (hover ? 0xA05CFF : ACCENT) : (hover ? 0x3A2D4E : 0x251C33)),
				on ? (hover ? 1 : 0.65F) : 0);
		float inner = size * 0.68F;
		Icons.draw(g, icon, x + (size - inner) / 2, y + (size - inner) / 2, inner, Ui.argb(alpha, on ? Ui.WHITE : 0xB7AACB));
	}

	static void sideButton(GuiGraphics g, String icon, int x, int y, boolean active, boolean hover, float alpha) {
		if (active) Icons.badge(g, x + 1, y + 1, 20, Ui.argb(alpha, ACCENT), 0.8F);
		else if (hover) Icons.badge(g, x + 1, y + 1, 20, Ui.argb(alpha, 0x2A2136), 0);
		Icons.draw(g, icon, x + 4, y + 4, 14, Ui.argb(alpha, active || hover ? Ui.WHITE : DIM));
	}

	static void button(GuiGraphics g, int x, int y, int w, String label, boolean filled, boolean hover, float alpha) {
		box(g, x, y, w, 16, 5, filled ? (hover ? 0xA05CFF : ACCENT) : (hover ? 0x3A2D4E : 0x251C33), alpha);
		Ui.center(g, label, x + w / 2, y + 4, Ui.argb(alpha, Ui.WHITE));
	}

	static void search(GuiGraphics g, int x, int y, int w, String text, float alpha) {
		box(g, x, y, w, 14, 5, 0x1D1528, alpha);
		boolean empty = text.isEmpty();
		Icons.draw(g, "search", x + 5, y + 3, 8, Ui.argb(alpha, DIM));
		Ui.draw(g, empty ? "Search" : text + "_", x + 17, y + 3, Ui.argb(alpha, empty ? DIM : Ui.WHITE), false);
	}

	static String fit(String s, int width) {
		if (Ui.width(s) <= width) return s;
		while (s.length() > 1 && Ui.width(s + "..") > width) s = s.substring(0, s.length() - 1);
		return s + "..";
	}

	static List<String> wrap(String s, int width, int max) {
		List<String> lines = new ArrayList<>();
		String line = "";
		for (String word : s.split(" ")) {
			String next = line.isEmpty() ? word : line + " " + word;
			if (Ui.width(next) > width && !line.isEmpty()) {
				lines.add(line);
				line = word;
			} else {
				line = next;
			}
		}
		if (!line.isEmpty()) lines.add(line);
		return lines.size() > max ? lines.subList(0, max) : lines;
	}

	static boolean over(double mx, double my, int x, int y, int w, int h) {
		return mx >= x && mx < x + w && my >= y && my < y + h;
	}
}
