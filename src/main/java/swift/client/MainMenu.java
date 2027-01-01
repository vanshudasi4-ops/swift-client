package swift.client;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.ServerList;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.network.chat.Component;

public class MainMenu extends Screen {
	private record Button(String label, Runnable action) {}

	private final List<Button> buttons = new ArrayList<>();
	private final float[] hover = new float[8];
	private final long openedAt = System.currentTimeMillis();
	private ServerData quick;

	public MainMenu() {
		super(Component.literal("Swift Client"));
	}

	@Override
	protected void init() {
		buttons.clear();
		buttons.add(new Button("Singleplayer", () -> minecraft.setScreen(new SelectWorldScreen(this))));
		buttons.add(new Button("Multiplayer", () -> minecraft.setScreen(new JoinMultiplayerScreen(this))));
		buttons.add(new Button("Mods", () -> minecraft.setScreen(new ClickGui(this))));
		buttons.add(new Button("Options", () -> minecraft.setScreen(new OptionsScreen(this, minecraft.options))));
		buttons.add(new Button("Quit", () -> minecraft.stop()));
		ServerList servers = new ServerList(minecraft);
		servers.load();
		quick = servers.size() > 0 ? servers.get(0) : null;
	}

	private int buttonY(int i) {
		return height / 2 - 30 + i * 22;
	}

	/** Gradient with slowly rising particles, shared with the loading screen. */
	public static void background(GuiGraphics g, int width, int height, float alpha) {
		g.fillGradient(0, 0, width, height, Ui.argb(alpha, 0x1B0F36), Ui.argb(alpha, 0x07040F));
		long time = System.currentTimeMillis();
		for (int i = 0; i < 45; i++) {
			int speed = 18 + i % 7 * 5;
			int x = (int) ((i * 97 + Math.sin(time / 1500.0 + i) * 8) % width);
			int y = height - (int) ((time * speed / 1000 + i * 53) % (height + 10));
			int size = 1 + i % 3 / 2;
			g.fill(x, y, x + size, y + size, Ui.argb(alpha * (0.25F + i % 4 * 0.12F), Ui.LILAC));
		}
	}

	@Override
	public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
		background(g, width, height, 1);
	}

	@Override
	public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
		float in = Ui.easeOutExpo(Math.min(1, (System.currentTimeMillis() - openedAt) / 500F));
		Ui.logo(g, width / 2 - 22, height / 2 - 98 + (int) (8 * (1 - in)), 44, in);
		Ui.center(g, "Swift Client", width / 2, height / 2 - 48, Ui.argb(in, Ui.WHITE));
		for (int i = 0; i < buttons.size(); i++) {
			boolean over = mouseX >= width / 2 - 70 && mouseX < width / 2 + 70 && mouseY >= buttonY(i) && mouseY < buttonY(i) + 18;
			hover[i] += ((over ? 1 : 0) - hover[i]) * 0.25F;
			int grow = Math.round(hover[i] * 4);
			Ui.panel(g, width / 2 - 70 - grow, buttonY(i), 140 + grow * 2, 18, 7, in * (0.55F + 0.35F * hover[i]),
					over ? Ui.PURPLE : 0x2A1A4F, over, Ui.PURPLE);
			Ui.center(g, buttons.get(i).label(), width / 2, buttonY(i) + 5, Ui.argb(in, Ui.WHITE));
		}
		Ui.draw(g, minecraft.getUser().getName(), 8, 8, Ui.argb(in, Ui.MUTED), false);
		if (quick != null) {
			String label = "Join " + quick.name;
			int w = Ui.width(label) + 16;
			Ui.panel(g, width - w - 6, height - 24, w, 18, 7, 0.75F * in, 0x2A1A4F, true, Ui.PURPLE);
			Ui.draw(g, label, width - w + 2, height - 19, Ui.argb(in, Ui.WHITE), false);
		}
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		if (event.button() != 0) return false;
		for (int i = 0; i < buttons.size(); i++) {
			if (event.x() >= width / 2 - 70 && event.x() < width / 2 + 70 && event.y() >= buttonY(i) && event.y() < buttonY(i) + 18) {
				buttons.get(i).action().run();
				return true;
			}
		}
		if (quick != null && event.x() >= width - Ui.width("Join " + quick.name) - 22 && event.y() >= height - 24) {
			ConnectScreen.startConnecting(this, minecraft, ServerAddress.parseString(quick.ip), quick, false, null);
			return true;
		}
		return false;
	}

	@Override
	public boolean shouldCloseOnEsc() {
		return false;
	}
}
