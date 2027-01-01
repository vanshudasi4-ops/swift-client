package swift.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class HudEditScreen extends Screen {
	private int[] dragging;
	private int offsetX, offsetY;

	public HudEditScreen() {
		super(Component.literal("Edit HUD"));
	}

	@Override
	public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
		g.fill(0, 0, width, height, 0x50000000);
	}

	@Override
	public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
		Hud.render(g, true);
		g.drawCenteredString(font, "Drag the HUD items. Press Esc to save.", width / 2, height / 2, 0xFFFFFFFF);
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		Config c = SwiftClient.config;
		int[][] positions = {c.fpsPos, c.cpsPos, c.keysPos, c.armorPos, c.potionPos};
		int[][] sizes = {{50, 13}, {60, 13}, {64, 64}, {50, 72}, {100, 30}};
		for (int i = 0; i < positions.length; i++) {
			int[] p = positions[i];
			if (event.x() >= p[0] && event.x() < p[0] + sizes[i][0] && event.y() >= p[1] && event.y() < p[1] + sizes[i][1]) {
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
	public void onClose() {
		SwiftClient.config.save();
		super.onClose();
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
