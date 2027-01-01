package swift.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Drag HUD modules (snapping to a grid) and resize them with the mouse wheel. */
public class EditHudScreen extends Screen {
	private static final int GRID = 4;
	private final Screen parent;
	private Module dragging;
	private int offsetX, offsetY;

	public EditHudScreen(Screen parent) {
		super(Component.literal("Edit HUD"));
		this.parent = parent;
	}

	@Override
	public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
		g.fill(0, 0, width, height, 0x60000000);
	}

	@Override
	public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
		if (dragging != null) {
			for (int x = 0; x < width; x += GRID * 5) g.fill(x, 0, x + 1, height, 0x18FFFFFF);
			for (int y = 0; y < height; y += GRID * 5) g.fill(0, y, width, y + 1, 0x18FFFFFF);
		}
		Hud.render(g, true);
		Module hover = at(mouseX, mouseY);
		if (hover != null) {
			int[] p = Hud.position(hover);
			float s = hover.get("scale");
			int x0 = p[0] - 2, y0 = p[1] - 2, x1 = p[0] + (int) (hover.width * s) + 2, y1 = p[1] + (int) (hover.height * s) + 2;
			g.fill(x0, y0, x1, y0 + 1, 0xFFC9A7FF);
			g.fill(x0, y1 - 1, x1, y1, 0xFFC9A7FF);
			g.fill(x0, y0, x0 + 1, y1, 0xFFC9A7FF);
			g.fill(x1 - 1, y0, x1, y1, 0xFFC9A7FF);
		}
		Ui.center(g, "Drag to move, scroll to resize, Esc to save", width / 2, height - 62, 0xFFC9A7FF);
	}

	private Module at(double x, double y) {
		for (Module m : Modules.ALL.values()) {
			if (!m.hud || !m.on()) continue;
			int[] p = Hud.position(m);
			float s = m.get("scale");
			if (x >= p[0] && x < p[0] + m.width * s && y >= p[1] && y < p[1] + m.height * s) return m;
		}
		return null;
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		dragging = event.button() == 0 ? at(event.x(), event.y()) : null;
		if (dragging == null) return false;
		int[] p = Hud.position(dragging);
		offsetX = (int) event.x() - p[0];
		offsetY = (int) event.y() - p[1];
		return true;
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
		if (dragging == null) return false;
		int[] p = Hud.position(dragging);
		SwiftClient.config.positions.put(dragging.id, p);
		p[0] = Math.max(0, Math.min(width - 20, Math.round(((float) event.x() - offsetX) / GRID) * GRID));
		p[1] = Math.max(0, Math.min(height - 12, Math.round(((float) event.y() - offsetY) / GRID) * GRID));
		return true;
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent event) {
		dragging = null;
		SwiftClient.config.save();
		return true;
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
		Module m = at(mouseX, mouseY);
		if (m != null) m.set("scale", Math.max(0.5F, Math.min(2, m.get("scale") + (float) Math.signum(vertical) * 0.05F)));
		return true;
	}

	@Override
	public void onClose() {
		SwiftClient.config.save();
		minecraft.setScreen(parent);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
