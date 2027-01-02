package swift.client;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

/** Right Shift menu: a grid of modules, and a settings panel for each one. */
public class ClickGui extends Screen {
	private static final int W = 340, H = 214, HEADER = 34, CARD_W = 106, CARD_H = 40, GAP = 5;
	private final Screen parent;
	private final long openedAt = System.currentTimeMillis();
	private long closedAt;
	private Module selected;
	private int scroll;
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

	private float scale() { return Math.min(1, Math.min((width - 8F) / W, (height - 8F) / H)); }
	private int left() { return (width - W) / 2; }
	private int top() { return (height - H) / 2; }

	/** Converts a screen coordinate into the panel's unscaled space. */
	private double local(double v, int size) {
		return (v - size / 2.0) / scale() + size / 2.0;
	}

	private static boolean over(double mx, double my, int x, int y, int w, int h) {
		return mx >= x && mx < x + w && my >= y && my < y + h;
	}

	@Override
	public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
		if (minecraft.level == null) MainMenu.background(g, width, height, 1);
		float p = progress();
		if (Modules.on("guiblur") && p > 0.5F) g.blurBeforeThisStratum();
		g.fill(0, 0, width, height, Ui.argb(0.4F * p, 0));
	}

	@Override
	public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
		if (closedAt != 0 && progress() <= 0) {
			minecraft.setScreen(parent);
			return;
		}
		float p = progress(), alpha = Ui.easeOutExpo(p);
		float zoom = scale() * (0.85F + 0.15F * Ui.easeOutBack(p));
		double mx = local(mouseX, width), my = local(mouseY, height);
		g.pose().pushMatrix();
		g.pose().translate(width / 2F, height / 2F);
		g.pose().scale(zoom, zoom);
		g.pose().translate(-width / 2F, -height / 2F);

		int x = left(), y = top();
		Ui.panel(g, x, y, W, H, 10, 0.88F * alpha, Ui.DARK, true, Ui.PURPLE);
		Ui.logo(g, x + 10, y + 7, 22, alpha);
		Ui.draw(g, selected == null ? "Swift Client" : selected.name, x + 38, y + 13, Ui.argb(alpha, Ui.WHITE), false);
		button(g, x + W - 78, y + 9, 68, selected == null ? "Edit HUD" : "Back", mx, my, alpha);

		g.enableScissor(x, y + HEADER, x + W, y + H - 6);
		if (selected == null) grid(g, x, y, mx, my, alpha);
		else settings(g, x, mx, my, alpha);
		g.disableScissor();
		g.pose().popMatrix();
	}

	private void button(GuiGraphics g, int x, int y, int w, String label, double mx, double my, float alpha) {
		Ui.round(g, x, y, w, 16, 5, Ui.argb(alpha, over(mx, my, x, y, w, 16) ? 0x9461F5 : Ui.PURPLE));
		Ui.center(g, label, x + w / 2, y + 4, Ui.argb(alpha, Ui.WHITE));
	}

	private void toggle(GuiGraphics g, int x, int y, boolean on, float alpha) {
		Ui.round(g, x, y, 20, 10, 5, Ui.argb(alpha, on ? Ui.PURPLE : 0x55496F));
		Ui.round(g, on ? x + 11 : x + 1, y + 1, 8, 8, 4, Ui.argb(alpha, Ui.WHITE));
	}

	private int cardX(int i) { return left() + 6 + (i % 3) * (CARD_W + GAP); }
	private int cardY(int i) { return top() + HEADER + 2 + (i / 3) * (CARD_H + GAP) - scroll; }

	private void grid(GuiGraphics g, int x, int y, double mx, double my, float alpha) {
		int i = 0;
		for (Module m : Modules.ALL.values()) {
			int cx = cardX(i), cy = cardY(i++);
			boolean hover = over(mx, my, cx, cy, CARD_W, CARD_H) && my >= y + HEADER;
			Ui.panel(g, cx, cy, CARD_W, CARD_H, 6, alpha * (hover ? 0.95F : 0.7F), 0x2A1A4F, m.on(), Ui.PURPLE);
			Ui.draw(g, m.name, cx + 7, cy + 7, Ui.argb(alpha, Ui.WHITE), false);
			toggle(g, cx + 7, cy + 24, m.on(), alpha);
			if (hover) Ui.draw(g, "Right-click", cx + CARD_W - 7 - Ui.width("Right-click"), cy + 25, Ui.argb(alpha * 0.8F, Ui.MUTED), false);
		}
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

	private String keyName(String kind) {
		if (kind.equals(binding)) return "Press a key";
		if (kind.equals("hold")) return Modules.holdKey(selected.id).getTranslatedKeyMessage().getString();
		Integer code = SwiftClient.config.toggleKeys.get(selected.id);
		return code == null ? "None" : InputConstants.Type.KEYSYM.getOrCreate(code).getDisplayName().getString();
	}

	private void settings(GuiGraphics g, int x, double mx, double my, float alpha) {
		int white = Ui.argb(alpha, Ui.WHITE);
		Ui.draw(g, "Enabled", x + 14, rowY(0) + 3, white, false);
		toggle(g, x + W - 34, rowY(0) + 2, selected.on(), alpha);
		Ui.draw(g, "Toggle key", x + 14, rowY(1) + 3, white, false);
		button(g, x + W - 94, rowY(1), 80, keyName("toggle"), mx, my, alpha);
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
				g.fill(x + 14 + Ui.width(s.label()) + 8, ry + 7, x + W - 14, ry + 8, Ui.argb(alpha * 0.6F, Ui.PURPLE));
				Ui.draw(g, s.label(), x + 14, ry + 3, Ui.argb(alpha, Ui.LILAC), false);
			} else if (s.isHue()) {
				for (int i = 0; i < 120; i++) g.fill(x + 150 + i, ry + 5, x + 151 + i, ry + 10, Ui.argb(alpha, java.awt.Color.HSBtoRGB(i / 119F, 0.85F, 1)));
				Ui.round(g, x + 147 + (int) (120 * value), ry + 3, 7, 9, 3, white);
				Ui.round(g, x + 282, ry + 2, 20, 11, 4, Ui.argb(alpha, java.awt.Color.HSBtoRGB(value, 0.85F, 1)));
			} else if (s.choices() != null) {
				button(g, x + W - 94, ry, 80, s.choices()[Math.min((int) value, s.choices().length - 1)], mx, my, alpha);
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
		int content = selected == null ? ((Modules.ALL.size() + 2) / 3) * (CARD_H + GAP) + 4
				: (firstSettingRow() + sliders().size() + 1) * 18 + 8;
		return Math.max(0, content - (H - HEADER - 6));
	}

	private void slide(Setting s, double mx) {
		float t = (float) Math.max(0, Math.min(1, (mx - (left() + 150)) / 120));
		selected.set(s.key(), Math.round((s.min() + t * (s.max() - s.min())) / s.step()) * s.step());
	}

	private void pick(double mx, double my) {
		int px = left() + 14, py = pickerTop();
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
		if (button == 0 && over(mx, my, x + W - 78, y + 9, 68, 16)) {
			if (selected == null) minecraft.setScreen(new EditHudScreen(this));
			else select(null);
			return true;
		}
		if (my < y + HEADER || my >= y + H - 6 || mx < x || mx >= x + W) return false;
		if (selected == null) {
			int i = 0;
			for (Module m : Modules.ALL.values()) {
				if (over(mx, my, cardX(i), cardY(i), CARD_W, CARD_H)) {
					if (button == 1) select(m);
					else if (button == 0) Modules.toggle(m.id);
					return true;
				}
				i++;
			}
			return false;
		}
		if (button != 0) return false;
		if (over(mx, my, x + W - 38, rowY(0), 28, 14)) Modules.toggle(selected.id);
		else if (over(mx, my, x + W - 94, rowY(1), 80, 16)) binding = "toggle";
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
				if (s.choices() != null && over(mx, my, x + W - 94, ry, 80, 16)) {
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
		return true;
	}

	private void select(Module m) {
		selected = m;
		scroll = 0;
		binding = null;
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
