package swift.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import org.lwjgl.glfw.GLFW;

public class SwiftClient implements ClientModInitializer {
	public static Config config;
	private static KeyMapping menuKey, zoomKey;
	private static boolean gaveNightVision;
	static final Identifier LOGO = Identifier.fromNamespaceAndPath("swiftclient", "icon.png");

	public static boolean isZooming() {
		return config != null && config.zoom && zoomKey != null && zoomKey.isDown();
	}

	@Override
	public void onInitializeClient() {
		config = Config.load();
		KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("swiftclient", "main"));
		menuKey = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.swiftclient.menu", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, category));
		zoomKey = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.swiftclient.zoom", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_C, category));

		ClientTickEvents.END_CLIENT_TICK.register(this::tick);
		HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("swiftclient", "hud"), (graphics, delta) -> Hud.render(graphics, false));

		ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
			if (screen instanceof InventoryScreen || screen instanceof PauseScreen) {
				ScreenEvents.afterRender(screen).register((s, graphics, mouseX, mouseY, delta) -> {
					if (!config.vanillaUi) {
						graphics.blit(RenderPipelines.GUI_TEXTURED, LOGO, 8, height - 40, 0.0F, 0.0F, 32, 32, 32, 32);
						graphics.drawString(client.font, "Swift Client", 46, height - 28, 0xFFC9A7FF, true);
					}
				});
			}
		});
	}

	private void tick(Minecraft client) {
		while (menuKey.consumeClick()) {
			if (client.screen == null) client.setScreen(new MenuScreen());
		}
		if (client.player == null) {
			gaveNightVision = false;
			return;
		}
		if (config.sprint) {
			client.options.toggleSprint().set(false);
			client.options.keySprint.setDown(true);
		}
		// Fullbright uses a client-side night vision effect
		if (config.fullbright) {
			if (!client.player.hasEffect(MobEffects.NIGHT_VISION)) {
				client.player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, -1, 0, false, false, false));
				gaveNightVision = true;
			}
		} else if (gaveNightVision) {
			client.player.removeEffect(MobEffects.NIGHT_VISION);
			gaveNightVision = false;
		}
	}
}
