package swift.test;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.nio.file.Path;
import java.nio.file.Files;
import java.util.Base64;
import javax.imageio.ImageIO;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import org.lwjgl.glfw.GLFW;
import swift.client.EditHudScreen;
import swift.client.LoadingArt;
import swift.client.MainMenu;
import swift.client.Modules;
import swift.client.Shaders;
import swift.client.SwiftClient;

public class SmokeTest implements FabricClientGameTest {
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

	/** Clicks a point given in the mod menu's own 340x214 coordinates. */
	private static void click(ClientGameTestContext context, int dx, int dy, int button) {
		context.runOnClient(mc -> {
			int w = mc.screen.width, h = mc.screen.height;
			float scale = Math.min(1, Math.min((w - 8F) / 340, (h - 8F) / 214));
			double x = w / 2.0 + (dx - 170) * scale, y = h / 2.0 + (dy - 107) * scale;
			mc.screen.mouseClicked(new MouseButtonEvent(x, y, new MouseButtonInfo(button, 0)), false);
			mc.screen.mouseReleased(new MouseButtonEvent(x, y, new MouseButtonInfo(button, 0)));
		});
		context.waitTicks(8);
	}

	private static void gamma(Minecraft mc, String label) {
		try {
			String line = Files.readAllLines(mc.gameDirectory.toPath().resolve("options.txt")).stream()
					.filter(l -> l.startsWith("gamma:")).findFirst().orElse("missing");
			System.out.println("CHECK " + label + " value=" + mc.options.gamma().get() + " file=" + line);
		} catch (Exception e) {
			throw new RuntimeException(e);
		}
	}

	@Override
	public void runTest(ClientGameTestContext context) {
		context.setScreen(() -> new Screen(Component.literal("splash")) {
			@Override
			public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
				LoadingArt.draw(g, 0.73F, -1);
			}
		});
		context.waitTicks(10);
		shot(context, "splash");
		context.setScreen(MainMenu::new);
		context.waitTicks(20);
		shot(context, "menu");
		context.setScreen(() -> new SelectWorldScreen(new TitleScreen()));
		context.waitTicks(10);
		shot(context, "worlds");
		context.setScreen(() -> new JoinMultiplayerScreen(new TitleScreen()));
		context.waitTicks(10);
		shot(context, "servers");
		context.setScreen(TitleScreen::new);
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			context.waitTicks(40);
			world.getServer().runCommand("item replace entity @a armor.head with diamond_helmet");
			world.getServer().runCommand("item replace entity @a weapon.offhand with shield");
			world.getServer().runCommand("effect give @a speed 60");
			world.getServer().runCommand("execute at @p run summon zombie ~ ~ ~3 {NoAI:1b}");
			context.runOnClient(mc -> {
				for (String id : Modules.ALL.keySet()) {
					if (!id.equals("fpsboost") && !id.equals("vanilla")) SwiftClient.config.enabled.put(id, true);
				}
			});
			context.waitTicks(40);
			shot(context, "world");
			context.runOnClient(mc -> System.out.println("CHECK shaderError=" + Shaders.lastError));
			context.getInput().pressKey(GLFW.GLFW_KEY_RIGHT_SHIFT);
			context.waitTicks(10);
			context.runOnClient(mc -> System.out.println("CHECK rshift=" + mc.screen.getClass().getSimpleName()));
			shot(context, "gui");
			// Right-click the crosshair card (second row, first column)
			click(context, 50, 100, 1);
			shot(context, "settings");
			context.getInput().pressKey(GLFW.GLFW_KEY_ESCAPE);
			context.getInput().pressKey(GLFW.GLFW_KEY_ESCAPE);
			context.waitTicks(20);
			context.runOnClient(mc -> System.out.println("CHECK closed=" + (mc.screen == null)));
			context.setScreen(() -> new EditHudScreen(null));
			context.waitTicks(10);
			shot(context, "edit");
			context.setScreen(() -> null);
			context.runOnClient(mc -> Modules.of("saturation").set("saturation", 0));
			context.waitTicks(10);
			shot(context, "grey");
			context.runOnClient(mc -> System.out.println("CHECK shaderError=" + Shaders.lastError));

			// Cosmetics from behind and in front
			world.getServer().runCommand("kill @e[type=zombie]");
			world.getServer().runCommand("give @a iron_ingot 12");
			context.runOnClient(mc -> {
				for (String id : new String[] {"saturation", "motionblur", "time", "weather", "fov", "waypoints", "items", "keys", "pvpinfo"}) {
					SwiftClient.config.enabled.put(id, false);
				}
				mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
			});
			context.waitTicks(30);
			shot(context, "back");
			context.runOnClient(mc -> mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT));
			context.waitTicks(10);
			shot(context, "front");

			// Fullbright at midnight, off and then on
			world.getServer().runCommand("time set midnight");
			context.runOnClient(mc -> {
				mc.options.setCameraType(CameraType.FIRST_PERSON);
				SwiftClient.config.enabled.put("fullbright", false);
			});
			context.waitTicks(30);
			shot(context, "dark");
			context.runOnClient(mc -> SwiftClient.config.enabled.put("fullbright", true));
			context.waitTicks(30);
			shot(context, "bright");
			context.runOnClient(mc -> gamma(mc, "on"));
			context.runOnClient(mc -> SwiftClient.config.enabled.put("fullbright", false));
			context.waitTicks(5);
			context.runOnClient(mc -> gamma(mc, "off"));

			// Scoreboard, block overlay and the shield colors
			world.getServer().runCommand("time set noon");
			world.getServer().runCommand("scoreboard objectives add test dummy \"Bed Wars\"");
			world.getServer().runCommand("scoreboard objectives setdisplay sidebar test");
			world.getServer().runCommand("scoreboard players set Red test 3");
			world.getServer().runCommand("scoreboard players set Blue test 2");
			context.runOnClient(mc -> {
				SwiftClient.config.enabled.put("blockoutline", true);
				mc.player.setXRot(35);
				mc.options.keyUse.setDown(true);
			});
			context.waitTicks(30);
			shot(context, "blocking");
			context.runOnClient(mc -> {
				mc.options.keyUse.setDown(false);
				mc.player.getCooldowns().addCooldown(mc.player.getOffhandItem(), 200);
				mc.player.setXRot(0);
			});
			context.waitTicks(20);
			shot(context, "disabled");

			// Stretch: same view without and with it
			world.getServer().runCommand("execute at @p run summon armor_stand ~-2 ~ ~4");
			context.runOnClient(mc -> SwiftClient.config.enabled.put("stretch", false));
			context.waitTicks(20);
			shot(context, "normal");
			context.runOnClient(mc -> SwiftClient.config.enabled.put("stretch", true));
			context.waitTicks(10);
			shot(context, "stretched");

			// Hit color on armor
			world.getServer().runCommand("item replace entity @a armor.chest with iron_chestplate");
			world.getServer().runCommand("item replace entity @a armor.legs with iron_leggings");
			context.runOnClient(mc -> mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT));
			context.waitTicks(20);
			world.getServer().runCommand("damage @p 1");
			context.waitTicks(3);
			shot(context, "hurt");
			context.runOnClient(mc -> mc.setScreen(new PauseScreen(true)));
			context.waitTicks(10);
			shot(context, "pause");
			context.setScreen(() -> null);
		}
	}
}
