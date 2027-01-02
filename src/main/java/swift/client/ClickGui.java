package swift.client;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

/** Right Shift menu: sidebar, category tabs, module cards and a details panel. */
public class ClickGui extends Screen {
	private static final int W = 420, H = 232, HEADER = 24, PANE = W - 34, CARD_W = 82, CARD_H = 52, GAP = 5, GRID_TOP = 56;
	private final Screen parent;
	private final long openedAt = System.currentTimeMillis();
	private long closedAt;
	/** The module whose full settings are open, or null for the card grid. */
	private Module selected;
	/** The module shown in the details panel. */
	private Module focused;
	private int scroll, category;
	private boolean onlyOn;
	private String query = "";
	private Setting dragging;
	private boolean draggingPicker, draggingHue;
	/** "toggle" or "hold" while waiting for a key press. */
	private String binding;

	public ClickGui(Screen parent) {
		super(Component.literal("Swift Client"));
		this.parent = parent;
	}

	private float progress() {
		float t = closedAt == 0 ? (System.currentTimeMillis() - openedAt) / 260F : 1 - (System.currentTimeMillis() - closedAt) / 180F;
		return Math.max(0, Math.min(1, t));
	}

	private float scale() { return Math.min(1.35F, Math.min((width - 8F) / W, (height - 8F) / H)); }
	private int left() { return (width - W) / 2; }
	private int top() { return (height - H) / 2; }

	/** Converts a screen coordinate into the panel's unscaled space. */
	private double local(double v, int size) {
		return (v - size / 2.0) / scale() + size / 2.0;
	}

	private static boolean over(double mx, double my, int x, int y, int w, int h) {
		return Theme.over(mx, my, x, y, w, h);
	}

	@Override
	public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
		if (minecraft.level == null) MainMenu.background(g, width, height, 1);
		float p = progress();
		if (Modules.on("guiblur") && p > 0.5F) g.blurBeforeThisStratum();
		g.fill(0, 0, width, height, Ui.argb(0.5F * p, 0));
	}

	@Override
	public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
		if (closedAt != 0 && progress() <= 0) {
			minecraft.setScreen(parent);
			return;
		}
		float p = progress(), alpha = Ui.easeOutExpo(p);
		float zoom = scale() * (0.85F + 0.15F * Ui.easeOutBack(p));
		// Icons are rendered for the settled size, not every step of the opening animation
		Icons.pixels = scale() * minecraft.getWindow().getGuiScale();
		double mx = local(mouseX, width), my = local(mouseY, height);
		g.pose().pushMatrix();
		g.pose().translate(width / 2F, height / 2F);
		g.pose().scale(zoom, zoom);
		g.pose().translate(-width / 2F, -height / 2F);

		int x = left(), y = top();
		Theme.box(g, x - 1, y - 1, W + 2, H + 2, 11, Theme.ACCENT, 0.45F * alpha);
		Theme.box(g, x, y, W, H, 10, Theme.BLACK, 0.96F * alpha);
		Ui.logo(g, x + 8, y + 5, 14, alpha);
		Ui.draw(g, "Swift Client", x + 26, y + 8, Ui.argb(alpha, Ui.WHITE), false);
		sidebar(g, x, y, mx, my, alpha);

		if (selected == null) {
			Theme.search(g, x + W - 124, y + 5, 116, query, alpha);
			tabs(g, x, y, mx, my, alpha);
			g.enableScissor(x + 30, y + GRID_TOP - 2, x + 298, y + H - 4);
			grid(g, y, mx, my, alpha);
			g.disableScissor();
			details(g, x + 300, y + 26, mx, my, alpha);
		} else {
			Ui.draw(g, selected.name, x + W - 90 - Ui.width(selected.name), y + 8, Ui.argb(alpha, Ui.LILAC), false);
			Theme.button(g, x + W - 78, y + 4, 70, "Back", true, over(mx, my, x + W - 78, y + 4, 70, 16), alpha);
			g.enableScissor(x + 30, y + HEADER, x + W, y + H - 6);
			settings(g, mx, my, alpha);
			g.disableScissor();
		}
		g.pose().popMatrix();
	}

	private void sidebar(GuiGraphics g, int x, int y, double mx, double my, float alpha) {
		Theme.box(g, x + 4, y + 24, 26, H - 28, 8, Theme.SIDE, alpha);
		Theme.sideButton(g, "modules", x + 6, y + 28, true, false, alpha);
		Theme.sideButton(g, "cosmetics", x + 6, y + 52, false, over(mx, my, x + 6, y + 52, 22, 22), alpha);
		Theme.sideButton(g, "hud", x + 6, y + 76, false, over(mx, my, x + 6, y + 76, 22, 22), alpha);
		Theme.sideButton(g, "close", x + 6, y + H - 28, false, over(mx, my, x + 6, y + H - 28, 22, 22), alpha);
	}

	private void button(GuiGraphics g, int x, int y, int w, String label, double mx, double my, float alpha) {
		Theme.button(g, x, y, w, label, true, over(mx, my, x, y, w, 16), alpha);
	}

	private void toggle(GuiGraphics g, int x, int y, boolean on, float alpha) {
		Theme.toggle(g, x, y, on, alpha);
	}

	private int tabX(int i) {
		int x = left() + 36;
		for (int k = 0; k < i; k++) x += Ui.width(ModuleInfo.CATEGORIES[k]) + 14;
		return x;
	}

	private void tabs(GuiGraphics g, int x, int y, double mx, double my, float alpha) {
		Ui.draw(g, "Modules", x + 36, y + 24, Ui.argb(alpha, Ui.WHITE), false);
		for (int i = 0; i < ModuleInfo.CATEGORIES.length; i++) {
			String name = ModuleInfo.CATEGORIES[i];
			int tx = tabX(i), w = Ui.width(name) + 10;
			if (i == category) Theme.box(g, tx - 1, y + 37, w + 2, 15, 7, Theme.ACCENT, alpha);
			if (i == category) Theme.box(g, tx, y + 38, w, 13, 6, Theme.CARD_ON, alpha);
			Ui.draw(g, name, tx + 5, y + 41, Ui.argb(alpha, i == category ? Ui.WHITE : Theme.DIM), false);
		}
		Theme.button(g, x + 250, y + 37, 44, "On only", onlyOn, over(mx, my, x + 250, y + 37, 44, 16), alpha);
	}

	private List<Module> shown() {
		List<Module> out = new ArrayList<>();
		for (Module m : Modules.ALL.values()) {
			if (category > 0 && !ModuleInfo.of(m.id).category().equals(ModuleInfo.CATEGORIES[category])) continue;
			if (onlyOn && !m.on()) continue;
			if (!m.name.toLowerCase().contains(query.toLowerCase())) continue;
			out.add(m);
		}
		return out;
	}

	private int cardX(int i) { return left() + 34 + (i % 3) * (CARD_W + GAP); }
	private int cardY(int i) { return top() + GRID_TOP + (i / 3) * (CARD_H + GAP) - scroll; }

	private void grid(GuiGraphics g, int y, double mx, double my, float alpha) {
		List<Module> list = shown();
		if (list.isEmpty()) Ui.draw(g, "Nothing found", left() + 40, y + 70, Ui.argb(alpha, Theme.DIM), false);
		for (int i = 0; i < list.size(); i++) {
			Module m = list.get(i);
			int cx = cardX(i), cy = cardY(i);
			if (cy > y + H || cy + CARD_H < y + GRID_TOP - 4) continue;
			ModuleInfo info = ModuleInfo.of(m.id);
			boolean hover = over(mx, my, cx, cy, CARD_W, CARD_H) && my >= y + GRID_TOP;
			Theme.card(g, cx, cy, CARD_W, CARD_H, m.on(), hover || m == focused, alpha);
			Theme.badge(g, m.id, cx + 5, cy + 5, 20, m.on(), hover, alpha);
			toggle(g, cx + CARD_W - 23, cy + 6, m.on(), alpha);
			Ui.draw(g, Theme.fit(m.name, CARD_W - 10), cx + 5, cy + 28, Ui.argb(alpha, Ui.WHITE), false);
			Theme.box(g, cx + 5, cy + 39, Ui.width(info.category()) + 8, 11, 4, 0x2E1A50, alpha);
			Ui.draw(g, info.category(), cx + 9, cy + 41, Ui.argb(alpha, Ui.LILAC), false);
		}
	}

	private static String value(Module m, Setting s) {
		float v = m.get(s.key());
		if (s.choices() != null) return s.choices()[Math.min((int) v, s.choices().length - 1)];
		return s.step() < 1 ? String.format("%.2f", v) : String.valueOf((int) v);
	}

	private void details(GuiGraphics g, int x, int y, double mx, double my, float alpha) {
		int w = 114, h = H - 32;
		Theme.box(g, x, y, w, h, 8, Theme.SIDE, alpha);
		if (focused == null) focused = Modules.of("crosshair");
		Module m = focused;
		ModuleInfo info = ModuleInfo.of(m.id);
		Theme.badge(g, m.id, x + 7, y + 9, 17, m.on(), false, alpha);
		Ui.draw(g, Theme.fit(m.name, w - 34), x + 30, y + 8, Ui.argb(alpha, Ui.WHITE), false);
		Ui.draw(g, info.category(), x + 30, y + 19, Ui.argb(alpha, Ui.LILAC), false);
		Ui.draw(g, m.on() ? "On" : "Off", x + 7, y + 34, Ui.argb(alpha, m.on() ? Ui.LILAC : Theme.DIM), false);
		toggle(g, x + w - 25, y + 33, m.on(), alpha);
		int line = y + 48;
		for (String text : Theme.wrap(info.description(), w - 14, 4)) {
			Ui.draw(g, text, x + 7, line, Ui.argb(alpha, Theme.DIM), false);
			line += 10;
		}
		line += 4;
		int count = 0;
		for (Setting s : m.settings) {
			if (s.isHeader() || s.isHue() || s.key().startsWith("var_") || s.key().equals("hue")
					|| s.key().equals("sat") || s.key().equals("val") || count >= 4 || line > y + h - 54) continue;
			String v = value(m, s);
			Ui.draw(g, Theme.fit(s.label(), w - 20 - Ui.width(v)), x + 7, line, Ui.argb(alpha, Ui.WHITE), false);
			Ui.draw(g, v, x + w - 7 - Ui.width(v), line, Ui.argb(alpha, Ui.LILAC), false);
			line += 11;
			count++;
		}
		if (m.hud) Theme.button(g, x + 6, y + h - 40, w - 12, "Place on screen", false, over(mx, my, x + 6, y + h - 40, w - 12, 16), alpha);
		Theme.button(g, x + 6, y + h - 21, w - 12, "All settings", true, over(mx, my, x + 6, y + h - 21, w - 12, 16), alpha);
	}

	private List<Setting> sliders() {
		List<Setting> out = new ArrayList<>();
		for (Setting s : selected.settings) {
			// Color settings are edited with the picker instead
			if (!applies(s)) continue;
			if (selected.colored && (s.key().equals("hue") || s.key().equals("sat") || s.key().equals("val"))) continue;
			out.add(s);
		}
		return out;
	}

	/** Hides cosmetic options that do nothing for the chosen pet. */
	private boolean applies(Setting s) {
		if (!selected.id.equals("cosmetics")) return true;
		int type = (int) selected.get("petType");
		if (s.key().startsWith("var_")) return s.key().equals("var_" + type);
		if (s.key().equals("collarHue")) return type == 2 || type == 3;
		if (s.key().equals("petHue")) return type == 8 || type == 9;
		if (s.key().equals("petDistance")) return selected.get("petPlace") == 0;
		return true;
	}

	private int rowY(int row) { return top() + HEADER + 4 + row * 18 - scroll; }
	private int pickerTop() { return rowY(2); }
	private int firstSettingRow() { return selected.colored ? 7 : 2; }
	private int originX() { return left() + 28; }

	private String keyName(String kind) {
		if (kind.equals(binding)) return "Press a key";
		if (kind.equals("hold")) return Modules.holdKey(selected.id).getTranslatedKeyMessage().getString();
		Integer code = SwiftClient.config.toggleKeys.get(selected.id);
		return code == null ? "None" : InputConstants.Type.KEYSYM.getOrCreate(code).getDisplayName().getString();
	}

	private void settings(GuiGraphics g, double mx, double my, float alpha) {
		int x = originX();
		int white = Ui.argb(alpha, Ui.WHITE);
		Ui.draw(g, "Enabled", x + 14, rowY(0) + 3, white, false);
		toggle(g, x + PANE - 34, rowY(0) + 2, selected.on(), alpha);
		Ui.draw(g, "Toggle key", x + 14, rowY(1) + 3, white, false);
		button(g, x + PANE - 94, rowY(1), 80, keyName("toggle"), mx, my, alpha);
		if (Modules.holdKey(selected.id) != null) {
			Ui.draw(g, "Action key", x + 110, rowY(0) + 3, white, false);
			button(g, x + 196, rowY(0), 70, keyName("hold"), mx, my, alpha);
		}
		if (selected.colored) {
			// Saturation and brightness square, with a hue bar beside it
			int px = x + 14, py = pickerTop();
			float hue = selected.get("hue");
			for (int i = 0; i < 60; i++) {
				int top = java.awt.Color.HSBtoRGB(hue, i / 59F, 1);
				g.fillGradient(px + i * 2, py, px + i * 2 + 2, py + 80, Ui.argb(alpha, top), Ui.argb(alpha, 0));
			}
			for (int i = 0; i < 80; i++) g.fill(px + 128, py + i, px + 140, py + i + 1, Ui.argb(alpha, java.awt.Color.HSBtoRGB(i / 79F, 1, 1)));
			int sx = px + (int) (selected.get("sat") * 118), sy = py + (int) ((1 - selected.get("val")) * 78);
			Ui.round(g, sx - 2, sy - 2, 5, 5, 2, white);
			g.fill(px + 126, py + (int) (hue * 78), px + 142, py + (int) (hue * 78) + 2, white);
			Ui.round(g, px + 156, py, 40, 24, 5, Ui.argb(alpha, selected.color(0)));
		}
		int row = firstSettingRow();
		for (Setting s : sliders()) {
			int ry = rowY(row++);
			if (!s.isHeader()) Ui.draw(g, s.label(), x + 14, ry + 3, white, false);
			float value = selected.get(s.key());
			if (s.isHeader()) {
				g.fill(x + 14 + Ui.width(s.label()) + 8, ry + 7, x + PANE - 14, ry + 8, Ui.argb(alpha * 0.6F, Ui.PURPLE));
				Ui.draw(g, s.label(), x + 14, ry + 3, Ui.argb(alpha, Ui.LILAC), false);
			} else if (s.isHue()) {
				for (int i = 0; i < 120; i++) g.fill(x + 150 + i, ry + 5, x + 151 + i, ry + 10, Ui.argb(alpha, java.awt.Color.HSBtoRGB(i / 119F, 0.85F, 1)));
				Ui.round(g, x + 147 + (int) (120 * value), ry + 3, 7, 9, 3, white);
				Ui.round(g, x + 282, ry + 2, 20, 11, 4, Ui.argb(alpha, java.awt.Color.HSBtoRGB(value, 0.85F, 1)));
			} else if (s.choices() != null) {
				button(g, x + PANE - 94, ry, 80, s.choices()[Math.min((int) value, s.choices().length - 1)], mx, my, alpha);
			} else {
				float t = (value - s.min()) / (s.max() - s.min());
				g.fill(x + 150, ry + 6, x + 270, ry + 9, Ui.argb(alpha, 0x55496F));
				g.fill(x + 150, ry + 6, x + 150 + (int) (120 * t), ry + 9, Ui.argb(alpha, Ui.PURPLE));
				Ui.round(g, x + 147 + (int) (120 * t), ry + 4, 7, 7, 3, white);
				Ui.draw(g, s.step() < 1 ? String.format("%.2f", value) : String.valueOf((int) value), x + 282, ry + 3, Ui.argb(alpha, Ui.MUTED), false);
			}
		}
		if (selected.id.equals("media")) {
			String[] labels = {"Previous", "Play / Pause", "Next"};
			for (int i = 0; i < 3; i++) button(g, x + 14 + i * 90, rowY(row), 80, labels[i], mx, my, alpha);
		}
		if (selected.id.equals("waypoints") && !SwiftClient.config.waypoints.isEmpty()) {
			button(g, x + 14, rowY(row), 120, "Clear all waypoints", mx, my, alpha);
		}
	}

	private int maxScroll() {
		int content = selected == null ? ((shown().size() + 2) / 3) * (CARD_H + GAP) + 2
				: (firstSettingRow() + sliders().size() + 1) * 18 + 8;
		return Math.max(0, content - (H - (selected == null ? GRID_TOP + 4 : HEADER + 6)));
	}

	private void slide(Setting s, double mx) {
		float t = (float) Math.max(0, Math.min(1, (mx - (originX() + 150)) / 120));
		selected.set(s.key(), Math.round((s.min() + t * (s.max() - s.min())) / s.step()) * s.step());
	}

	private void pick(double mx, double my) {
		int px = originX() + 14, py = pickerTop();
		if (draggingHue) {
			selected.set("hue", (float) Math.max(0, Math.min(1, (my - py) / 78)));
		} else {
			selected.set("sat", (float) Math.max(0, Math.min(1, (mx - px) / 118)));
			selected.set("val", (float) (1 - Math.max(0, Math.min(1, (my - py) / 78))));
		}
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		if (closedAt != 0) return false;
		double mx = local(event.x(), width), my = local(event.y(), height);
		int x = left(), y = top(), button = event.button();
		if (button == 0 && over(mx, my, x + 6, y + 28, 22, 22)) select(null);
		else if (button == 0 && over(mx, my, x + 6, y + 52, 22, 22)) minecraft.setScreen(new CosmeticsScreen(this));
		else if (button == 0 && over(mx, my, x + 6, y + 76, 22, 22)) minecraft.setScreen(new EditHudScreen(this));
		else if (button == 0 && over(mx, my, x + 6, y + H - 28, 22, 22)) onClose();
		else if (selected == null) clickGrid(mx, my, button);
		else if (button == 0) clickSettings(mx, my);
		return true;
	}

	private void clickGrid(double mx, double my, int button) {
		int x = left(), y = top();
		for (int i = 0; i < ModuleInfo.CATEGORIES.length; i++) {
			if (over(mx, my, tabX(i), y + 37, Ui.width(ModuleInfo.CATEGORIES[i]) + 10, 15)) {
				category = i;
				scroll = 0;
				return;
			}
		}
		if (over(mx, my, x + 250, y + 37, 44, 16)) {
			onlyOn = !onlyOn;
			scroll = 0;
			return;
		}
		if (over(mx, my, x + 30, y + GRID_TOP - 2, 268, H - GRID_TOP - 2)) {
			List<Module> list = shown();
			for (int i = 0; i < list.size(); i++) {
				Module m = list.get(i);
				int cx = cardX(i), cy = cardY(i);
				if (!over(mx, my, cx, cy, CARD_W, CARD_H)) continue;
				focused = m;
				if (button == 1) select(m);
				else if (over(mx, my, cx + CARD_W - 27, cy + 2, 26, 17)) Modules.toggle(m.id);
				return;
			}
		}
		int dx = x + 300, dy = y + 26, w = 114, h = H - 32;
		if (focused == null || button != 0) return;
		if (over(mx, my, dx + w - 29, dy + 30, 26, 16)) Modules.toggle(focused.id);
		else if (focused.hud && over(mx, my, dx + 6, dy + h - 40, w - 12, 16)) minecraft.setScreen(new EditHudScreen(this));
		else if (over(mx, my, dx + 6, dy + h - 21, w - 12, 16)) select(focused);
	}

	private void clickSettings(double mx, double my) {
		int x = originX(), y = top();
		if (over(mx, my, left() + W - 78, y + 4, 70, 16)) {
			select(null);
			return;
		}
		if (my < y + HEADER || my >= y + H - 6 || mx < x) return;
		if (over(mx, my, x + PANE - 38, rowY(0), 28, 14)) Modules.toggle(selected.id);
		else if (over(mx, my, x + PANE - 94, rowY(1), 80, 16)) binding = "toggle";
		else if (Modules.holdKey(selected.id) != null && over(mx, my, x + 196, rowY(0), 70, 16)) binding = "hold";
		else if (selected.colored && over(mx, my, x + 14, pickerTop(), 120, 80)) {
			draggingPicker = true;
			pick(mx, my);
		} else if (selected.colored && over(mx, my, x + 140, pickerTop(), 18, 80)) {
			draggingHue = true;
			pick(mx, my);
		} else {
			int row = firstSettingRow();
			for (Setting s : sliders()) {
				int ry = rowY(row++);
				if (s.isHeader()) continue;
				if (s.choices() != null && over(mx, my, x + PANE - 94, ry, 80, 16)) {
					selected.set(s.key(), ((int) selected.get(s.key()) + 1) % s.choices().length);
					SwiftClient.config.save();
				} else if (s.choices() == null && over(mx, my, x + 144, ry, 132, 16)) {
					dragging = s;
					slide(s, mx);
				}
			}
			if (selected.id.equals("media")) {
				int[] keys = {177, 179, 176};
				for (int i = 0; i < 3; i++) {
					if (over(mx, my, x + 14 + i * 90, rowY(row), 80, 16)) Extras.media(keys[i]);
				}
			}
			if (selected.id.equals("waypoints") && over(mx, my, x + 14, rowY(row), 120, 16)) {
				SwiftClient.config.waypoints.clear();
				SwiftClient.config.save();
			}
		}
	}


	private void select(Module m) {
		if (m != null && m.id.equals("cosmetics")) {
			minecraft.setScreen(new CosmeticsScreen(this));
			return;
		}
		selected = m;
		scroll = 0;
		binding = null;
	}

	@Override
	public boolean charTyped(CharacterEvent event) {
		if (selected != null || binding != null || query.length() >= 18) return false;
		query += event.codepointAsString();
		scroll = 0;
		return true;
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
		if (dragging != null) slide(dragging, local(event.x(), width));
		else if (draggingPicker || draggingHue) pick(local(event.x(), width), local(event.y(), height));
		return true;
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent event) {
		dragging = null;
		draggingPicker = draggingHue = false;
		SwiftClient.config.save();
		return true;
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
		scroll = Math.max(0, Math.min(maxScroll(), scroll - (int) (vertical * 18)));
		return true;
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (binding != null) {
			boolean cancel = event.key() == GLFW.GLFW_KEY_ESCAPE;
			if (binding.equals("toggle")) {
				// Esc clears the toggle key
				if (cancel) SwiftClient.config.toggleKeys.remove(selected.id);
				else SwiftClient.config.toggleKeys.put(selected.id, event.key());
				SwiftClient.config.save();
			} else if (!cancel) {
				KeyMapping key = Modules.holdKey(selected.id);
				key.setKey(InputConstants.getKey(event));
				KeyMapping.resetMapping();
				minecraft.options.save();
			}
			binding = null;
			return true;
		}
		if (event.key() == GLFW.GLFW_KEY_BACKSPACE && selected == null && !query.isEmpty()) {
			query = query.substring(0, query.length() - 1);
			return true;
		}
		if (event.key() == GLFW.GLFW_KEY_ESCAPE && selected != null) {
			select(null);
			return true;
		}
		if (event.key() == GLFW.GLFW_KEY_ESCAPE || SwiftClient.menuKey.matches(event)) {
			onClose();
			return true;
		}
		return false;
	}

	/** Starts the closing animation; the screen is removed when it ends. */
	@Override
	public void onClose() {
		SwiftClient.config.save();
		if (closedAt == 0) closedAt = System.currentTimeMillis();
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
