package swift.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;

/** All mods in one scrolling grid. */
public class ModsScreen extends Screen {
	private static final int PANEL = 0xF5140C26, CARD = 0xFF2A1A4F, HOVER = 0xFF372363, SMALL = 0xFF4A3580;
	private static final int PURPLE = 0xFF7C3AED, WHITE = 0xFFFFFFFF, MUTED = 0xFFB9A8DD;
	private static final int CARD_W = 100, CARD_H = 44, GAP = 6, HEADER = 34;

	private static int scroll;
	private KeyMapping binding;

	public ModsScreen() {
		super(Component.literal("Mods"));
	}

	private int columns() { return Math.max(2, Math.min(4, (width - 40) / (CARD_W + GAP))); }
	private int panelW() { return columns() * (CARD_W + GAP) + GAP; }
	private int left() { return (width - panelW()) / 2; }
	private int top() { return 16; }
	private int bottom() { return height - 16; }

	private int maxScroll() {
		int rows = (Mods.ALL.size() + columns() - 1) / columns();
		return Math.max(0, rows * (CARD_H + GAP) + GAP - (bottom() - top() - HEADER));
	}

	private static boolean over(double mx, double my, int x, int y, int w, int h) {
		return mx >= x && mx < x + w && my >= y && my < y + h;
	}

	@Override
	public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
		g.fill(0, 0, width, height, 0x80000000);
	}

	@Override
	public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
		scroll = Math.max(0, Math.min(scroll, maxScroll()));
		int x = left(), y = top();
		g.fill(x, y, x + panelW(), bottom(), PANEL);
		g.fill(x, y, x + panelW(), y + 2, PURPLE);
		g.blit(RenderPipelines.GUI_TEXTURED, SwiftClient.LOGO, x + GAP, y + 6, 0.0F, 0.0F, 24, 24, 24, 24);
		g.drawString(font, "Swift Client", x + GAP + 30, y + 14, WHITE, false);
		boolean waypoints = !SwiftClient.config.waypoints.isEmpty();
		if (waypoints) {
			g.fill(x + panelW() - 90, y + 10, x + panelW() - GAP, y + 26, CARD);
			g.drawCenteredString(font, "Clear points", x + panelW() - 48, y + 14, WHITE);
		}

		g.enableScissor(x, y + HEADER, x + panelW(), bottom());
		for (int i = 0; i < Mods.ALL.size(); i++) {
			Mods.Mod mod = Mods.ALL.get(i);
			int cx = x + GAP + (i % columns()) * (CARD_W + GAP);
			int cy = y + HEADER + (i / columns()) * (CARD_H + GAP) - scroll;
			boolean on = SwiftClient.config.on(mod.id());
			g.fill(cx, cy, cx + CARD_W, cy + CARD_H, over(mouseX, mouseY, cx, cy, CARD_W, CARD_H) ? HOVER : CARD);
			g.drawString(font, mod.name(), cx + 6, cy + 7, WHITE, false);
			g.fill(cx + 6, cy + 27, cx + 30, cy + 37, on ? PURPLE : 0xFF55496F);
			int knob = on ? cx + 21 : cx + 7;
			g.fill(knob, cy + 28, knob + 8, cy + 36, WHITE);

			String label = label(mod.id());
			if (label != null) {
				g.fill(cx + 38, cy + 24, cx + CARD_W - 4, cy + 40, SMALL);
				g.drawCenteredString(font, label, cx + 38 + (CARD_W - 42) / 2, cy + 28, MUTED);
			}
		}
		g.disableScissor();
	}

	private String label(String id) {
		KeyMapping key = Mods.key(id);
		if (key == null) return Mods.option(id);
		if (key == binding) return "Press key";
		String name = key.getTranslatedKeyMessage().getString();
		return font.width(name) > CARD_W - 46 ? font.plainSubstrByWidth(name, CARD_W - 46) : name;
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		if (event.button() != 0) return false;
		double mx = event.x(), my = event.y();
		int x = left(), y = top();
		if (!SwiftClient.config.waypoints.isEmpty() && over(mx, my, x + panelW() - 90, y + 10, 84, 16)) {
			SwiftClient.config.waypoints.clear();
			SwiftClient.config.save();
			return true;
		}
		if (my < y + HEADER || my >= bottom()) return false;
		for (int i = 0; i < Mods.ALL.size(); i++) {
			String id = Mods.ALL.get(i).id();
			int cx = x + GAP + (i % columns()) * (CARD_W + GAP);
			int cy = y + HEADER + (i / columns()) * (CARD_H + GAP) - scroll;
			if (!over(mx, my, cx, cy, CARD_W, CARD_H)) continue;
			if (label(id) != null && over(mx, my, cx + 38, cy + 24, CARD_W - 42, 16)) {
				if (Mods.key(id) != null) binding = Mods.key(id);
				else {
					SwiftClient.config.choices.merge(id, 1, Integer::sum);
					SwiftClient.config.save();
				}
			} else {
				Mods.toggle(id);
			}
			return true;
		}
		return false;
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
		scroll -= (int) (vertical * 20);
		return true;
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (binding != null) {
			// Esc cancels the change
			if (event.key() != org.lwjgl.glfw.GLFW.GLFW_KEY_ESCAPE) {
				binding.setKey(InputConstants.getKey(event));
				KeyMapping.resetMapping();
				minecraft.options.save();
			}
			binding = null;
			return true;
		}
		if (SwiftClient.menuKey.matches(event)) {
			onClose();
			return true;
		}
		return super.keyPressed(event);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
