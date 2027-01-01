package swift.client;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;

public class MenuScreen extends Screen {
	private record Card(String tab, String name, BooleanSupplier on, Runnable toggle) {}

	private static final String[] TABS = {"HUD", "Game", "Boost"};
	private static final int W = 336, H = 190;
	private static final int PANEL = 0xF5140C26, SIDE = 0xFF1D1138, CARD = 0xFF2A1A4F, HOVER = 0xFF372363;
	private static final int PURPLE = 0xFF7C3AED, WHITE = 0xFFFFFFFF, MUTED = 0xFFB9A8DD;

	private static String tab = "HUD";
	private final List<Card> cards = new ArrayList<>();

	public MenuScreen() {
		super(Component.literal("Swift Client"));
		Config c = SwiftClient.config;
		cards.add(new Card("HUD", "FPS", () -> c.fps, () -> c.fps = !c.fps));
		cards.add(new Card("HUD", "CPS", () -> c.cps, () -> c.cps = !c.cps));
		cards.add(new Card("HUD", "Keystrokes", () -> c.keys, () -> c.keys = !c.keys));
		cards.add(new Card("HUD", "Armor", () -> c.armor, () -> c.armor = !c.armor));
		cards.add(new Card("HUD", "Potions", () -> c.potions, () -> c.potions = !c.potions));
		cards.add(new Card("Game", "Zoom (C)", () -> c.zoom, () -> c.zoom = !c.zoom));
		cards.add(new Card("Game", "Toggle Sprint", () -> c.sprint, () -> {
			c.sprint = !c.sprint;
			if (!c.sprint) minecraft.options.keySprint.setDown(false);
		}));
		cards.add(new Card("Game", "Fullbright", () -> c.fullbright, () -> c.fullbright = !c.fullbright));
		cards.add(new Card("Game", "Vanilla UI", () -> c.vanillaUi, () -> c.vanillaUi = !c.vanillaUi));
		cards.add(new Card("Boost", "FPS Boost", () -> c.fpsBoost, () -> Boost.set(!c.fpsBoost)));
	}

	private int left() { return (width - W) / 2; }
	private int top() { return (height - H) / 2; }

	private static boolean over(double mx, double my, int x, int y, int w, int h) {
		return mx >= x && mx < x + w && my >= y && my < y + h;
	}

	@Override
	public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
		// Plain dim instead of blur, which is cheaper
		g.fill(0, 0, width, height, 0x80000000);
	}

	@Override
	public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
		int x = left(), y = top();
		g.fill(x, y, x + W, y + H, PANEL);
		g.fill(x, y, x + 84, y + H, SIDE);
		g.fill(x, y, x + W, y + 2, PURPLE);
		g.blit(RenderPipelines.GUI_TEXTURED, SwiftClient.LOGO, x + 26, y + 10, 0.0F, 0.0F, 32, 32, 32, 32);
		g.drawString(font, "Swift Client", x + (84 - font.width("Swift Client")) / 2, y + 46, WHITE, false);

		for (int i = 0; i < TABS.length; i++) {
			int ty = y + 66 + i * 22;
			boolean selected = TABS[i].equals(tab);
			if (selected || over(mouseX, mouseY, x + 8, ty, 68, 18)) g.fill(x + 8, ty, x + 76, ty + 18, selected ? PURPLE : HOVER);
			g.drawString(font, TABS[i], x + 16, ty + 5, selected ? WHITE : MUTED, false);
		}

		int i = 0;
		for (Card card : cards) {
			if (!card.tab().equals(tab)) continue;
			int cx = x + 94 + (i % 2) * 118, cy = y + 12 + (i / 2) * 44;
			boolean on = card.on().getAsBoolean();
			g.fill(cx, cy, cx + 112, cy + 38, over(mouseX, mouseY, cx, cy, 112, 38) ? HOVER : CARD);
			g.drawString(font, card.name(), cx + 8, cy + 8, WHITE, false);
			g.fill(cx + 8, cy + 22, cx + 32, cy + 32, on ? PURPLE : 0xFF55496F);
			int knob = on ? cx + 23 : cx + 9;
			g.fill(knob, cy + 23, knob + 8, cy + 31, WHITE);
			g.drawString(font, on ? "On" : "Off", cx + 38, cy + 23, MUTED, false);
			i++;
		}

		int by = y + H - 26;
		g.fill(x + 94, by, x + W - 10, by + 18, over(mouseX, mouseY, x + 94, by, W - 104, 18) ? HOVER : CARD);
		g.drawCenteredString(font, "Edit HUD layout", x + 94 + (W - 104) / 2, by + 5, WHITE);
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		if (event.button() != 0) return false;
		double mx = event.x(), my = event.y();
		int x = left(), y = top();

		for (int i = 0; i < TABS.length; i++) {
			if (over(mx, my, x + 8, y + 66 + i * 22, 68, 18)) {
				tab = TABS[i];
				return true;
			}
		}
		int i = 0;
		for (Card card : cards) {
			if (!card.tab().equals(tab)) continue;
			if (over(mx, my, x + 94 + (i % 2) * 118, y + 12 + (i / 2) * 44, 112, 38)) {
				card.toggle().run();
				SwiftClient.config.save();
				return true;
			}
			i++;
		}
		if (over(mx, my, x + 94, y + H - 26, W - 104, 18)) {
			minecraft.setScreen(new HudEditScreen());
			return true;
		}
		return false;
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
