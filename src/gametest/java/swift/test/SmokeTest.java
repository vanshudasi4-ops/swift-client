package swift.test;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.nio.file.Path;
import java.util.Base64;
import javax.imageio.ImageIO;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import swift.client.HudEditScreen;
import swift.client.ModsScreen;
import swift.client.SwiftClient;

public class SmokeTest implements FabricClientGameTest {
	private static final String[] ALL = {"motionblur", "fps", "cps", "keys", "armor", "potions", "coords", "combo", "reach", "pvpinfo",
			"items", "waypoints", "zoom", "freelook", "snaplook", "sprint", "sneak", "fov", "time", "weather", "hitbox", "hitcolor", "nick", "copychat", "fullbright"};

	private static void shot(ClientGameTestContext context, String name) {
		try {
			Path path = context.takeScreenshot(name);
			BufferedImage in = ImageIO.read(path.toFile());
			BufferedImage out = new BufferedImage(640, 640 * in.getHeight() / in.getWidth(), BufferedImage.TYPE_INT_RGB);
			Graphics2D g = out.createGraphics();
			g.drawImage(in, 0, 0, out.getWidth(), out.getHeight(), null);
			g.dispose();
			ByteArrayOutputStream bytes = new ByteArrayOutputStream();
			ImageIO.write(out, "jpg", bytes);
			System.out.println("SHOT " + name + " " + Base64.getEncoder().encodeToString(bytes.toByteArray()));
		} catch (Exception e) {
			throw new RuntimeException(e);
		}
	}

	@Override
	public void runTest(ClientGameTestContext context) {
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			context.waitTicks(40);
			world.getServer().runCommand("give @a diamond_helmet");
			world.getServer().runCommand("item replace entity @a armor.head with diamond_helmet");
			world.getServer().runCommand("give @a totem_of_undying");
			world.getServer().runCommand("effect give @a speed 60");
			world.getServer().runCommand("execute at @p run summon zombie ~ ~ ~3 {NoAI:1b}");
			context.runOnClient(mc -> {
				for (String id : ALL) SwiftClient.config.enabled.put(id, true);
				mc.gui.getChat().addMessage(net.minecraft.network.chat.Component.literal("hello from swift"));
			});
			context.waitTicks(40);
			shot(context, "world");
			context.setScreen(HudEditScreen::new);
			context.waitTicks(5);
			shot(context, "editor");
			context.setScreen(ModsScreen::new);
			context.waitTicks(5);
			shot(context, "mods");
			context.setScreen(() -> new ChatScreen("", false));
			context.waitTicks(5);
			context.runOnClient(mc -> {
				double y = mc.getWindow().getGuiScaledHeight() - 44;
				boolean used = mc.screen.mouseClicked(new MouseButtonEvent(10, y, new MouseButtonInfo(1, 0)), false);
				System.out.println("COPY " + used + " [" + mc.keyboardHandler.getClipboard() + "]");
			});
			context.setScreen(() -> null);
			context.waitTicks(20);
		}
	}
}
