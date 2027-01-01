package swift.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Right Shift screen: drag the HUD, or press MODS in the middle. */
public class HudEditScreen extends Screen {
	private int[] dragging;
	private int offsetX, offsetY;

	public HudEditScreen() {
		super(Component.literal("Swift Client"));
	}

	@Override
	public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
		g.fill(0, 0, width, height, 0x60000000);
	}

	private boolean overButton(double x, double y) {
		return x >= width / 2 - 50 && x < width / 2 + 50 && y >= height / 2 - 12 && y < height / 2 + 12;
	}

	@Override
	public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
		Hud.render(g, true);
		g.fill(width / 2 - 50, height / 2 - 12, width / 2 + 50, height / 2 + 12, overButton(mouseX, mouseY) ? 0xFF9461F5 : 0xFF7C3AED);
		g.drawCenteredString(font, "MODS", width / 2, height / 2 - 4, 0xFFFFFFFF);
		g.drawCenteredString(font, "Drag to move the HUD", width / 2, height / 2 + 18, 0xFFC9A7FF);
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		if (event.button() != 0) return false;
		if (overButton(event.x(), event.y())) {
			SwiftClient.config.save();
			minecraft.setScreen(new ModsScreen());
			return true;
		}
		for (int i = 0; i < Hud.ELEMENTS.length; i++) {
			if (!SwiftClient.config.on(Hud.ELEMENTS[i])) continue;
			int[] p = Hud.position(i);
			if (event.x() >= p[0] && event.x() < p[0] + Hud.SIZES[i][0] && event.y() >= p[1] && event.y() < p[1] + Hud.SIZES[i][1]) {
				dragging = p;
				offsetX = (int) event.x() - p[0];
				offsetY = (int) event.y() - p[1];
				return true;
			}
		}
		return false;
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
		if (dragging == null) return false;
		dragging[0] = Math.max(0, Math.min(width - 20, (int) event.x() - offsetX));
		dragging[1] = Math.max(0, Math.min(height - 13, (int) event.y() - offsetY));
		return true;
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent event) {
		dragging = null;
		return true;
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (SwiftClient.menuKey.matches(event)) {
			onClose();
			return true;
		}
		return super.keyPressed(event);
	}

	@Override
	public void onClose() {
		SwiftClient.config.save();
		super.onClose();
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
