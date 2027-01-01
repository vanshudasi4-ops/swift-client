package swift.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import org.lwjgl.glfw.GLFW;
import swift.client.mixin.OverlayTextureAccessor;

public class SwiftClient implements ClientModInitializer {
	public static Config config;
	static KeyMapping menuKey, zoomKey, freelookKey, snaplookKey, waypointKey;
	static final Identifier LOGO = Identifier.fromNamespaceAndPath("swiftclient", "icon.png");

	public static boolean freelooking;
	public static float freeYaw, freePitch;
	private static CameraType before;
	private static boolean gaveNightVision;
	private static int appliedHitColor = 0xFF0000;

	public static boolean isZooming() {
		return config != null && config.on("zoom") && zoomKey.isDown();
	}

	/** Multiplier applied to the camera's field of view. */
	public static float fovScale() {
		if (config == null) return 1;
		float scale = 1;
		if (config.on("fov")) scale = Mods.FOV[config.choice("fov") % Mods.FOV.length] / (float) Minecraft.getInstance().options.fov().get();
		return isZooming() ? scale / 4 : scale;
	}

	/** The time of day to show, or -1 to keep the server's. */
	public static long fixedTime() {
		return config != null && config.on("time") ? Mods.TIME_TICKS[config.choice("time") % Mods.TIME.length] : -1;
	}

	/** Post effect for motion blur, or null when it is off. */
	public static Identifier blurEffect() {
		if (config == null || !config.on("motionblur")) return null;
		return Identifier.fromNamespaceAndPath("swiftclient", "motion_blur_" + config.choice("motionblur") % Mods.BLUR.length);
	}

	private static KeyMapping bind(String name, int key, KeyMapping.Category category) {
		return KeyBindingHelper.registerKeyBinding(new KeyMapping("key.swiftclient." + name, InputConstants.Type.KEYSYM, key, category));
	}

	@Override
	public void onInitializeClient() {
		config = Config.load();
		KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("swiftclient", "main"));
		menuKey = bind("menu", GLFW.GLFW_KEY_RIGHT_SHIFT, category);
		zoomKey = bind("zoom", GLFW.GLFW_KEY_C, category);
		freelookKey = bind("freelook", GLFW.GLFW_KEY_LEFT_ALT, category);
		snaplookKey = bind("snaplook", GLFW.GLFW_KEY_V, category);
		waypointKey = bind("waypoint", GLFW.GLFW_KEY_B, category);

		ClientTickEvents.END_CLIENT_TICK.register(this::tick);
		HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("swiftclient", "hud"), (graphics, delta) -> Hud.render(graphics, false));
		AttackEntityCallback.EVENT.register((player, level, hand, entity, hit) -> {
			if (level.isClientSide()) Combat.attack(entity);
			return InteractionResult.PASS;
		});

		ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
			if (screen instanceof InventoryScreen || screen instanceof PauseScreen) {
				ScreenEvents.afterRender(screen).register((s, graphics, mouseX, mouseY, delta) -> {
					if (!config.on("vanilla")) {
						graphics.blit(RenderPipelines.GUI_TEXTURED, LOGO, 8, height - 40, 0.0F, 0.0F, 32, 32, 32, 32);
						graphics.drawString(client.font, "Swift Client", 46, height - 28, 0xFFC9A7FF, true);
					}
				});
			}
		});
	}

	private void tick(Minecraft mc) {
		while (menuKey.consumeClick()) {
			if (mc.screen == null) mc.setScreen(new HudEditScreen());
		}
		if (mc.player == null || mc.level == null) {
			gaveNightVision = false;
			freelooking = false;
			before = null;
			return;
		}
		while (waypointKey.consumeClick()) {
			if (config.on("waypoints")) addWaypoint(mc);
		}
		look(mc);

		if (mc.player.hurtTime > 0) Combat.reset();
		if (config.on("sprint")) {
			mc.options.toggleSprint().set(false);
			mc.options.keySprint.setDown(true);
		}
		if (config.on("time")) mc.level.setTimeFromServer(mc.level.getGameTime(), fixedTime(), false);
		if (config.on("weather")) {
			mc.level.setRainLevel(config.choice("weather") % 2);
			mc.level.setThunderLevel(0);
		}
		hitColor(mc);
		fullbright(mc);
	}

	/** Freelook and snaplook both borrow the third-person camera while their key is held. */
	private static void look(Minecraft mc) {
		boolean free = config.on("freelook") && freelookKey.isDown() && mc.screen == null;
		boolean snap = !free && config.on("snaplook") && snaplookKey.isDown() && mc.screen == null;
		if ((free || snap) && before == null) before = mc.options.getCameraType();
		if (free && !freelooking) {
			freeYaw = mc.player.getYRot();
			freePitch = mc.player.getXRot();
		}
		freelooking = free;
		if (free) mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
		else if (snap) mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
		else if (before != null) {
			mc.options.setCameraType(before);
			before = null;
		}
	}

	private static void addWaypoint(Minecraft mc) {
		Config.Waypoint w = new Config.Waypoint();
		var pos = mc.player.blockPosition();
		w.name = "Point " + (config.waypoints.size() + 1);
		w.dimension = mc.level.dimension().identifier().toString();
		w.x = pos.getX();
		w.y = pos.getY();
		w.z = pos.getZ();
		config.waypoints.add(w);
		config.save();
		mc.player.displayClientMessage(net.minecraft.network.chat.Component.literal("Saved " + w.name), true);
	}

	private static void hitColor(Minecraft mc) {
		int wanted = config.on("hitcolor") ? Mods.color("hitcolor") : 0xFF0000;
		if (wanted == appliedHitColor) return;
		var texture = ((OverlayTextureAccessor) mc.gameRenderer.overlayTexture()).swift$texture();
		var pixels = texture.getPixels();
		if (pixels == null) return;
		for (int y = 0; y < 8; y++) {
			for (int x = 0; x < 16; x++) pixels.setPixel(x, y, 0xB2000000 | wanted);
		}
		texture.upload();
		appliedHitColor = wanted;
	}

	/** Fullbright is a night vision effect that only this client sees. */
	private static void fullbright(Minecraft mc) {
		if (config.on("fullbright")) {
			if (!mc.player.hasEffect(MobEffects.NIGHT_VISION)) {
				mc.player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, -1, 0, false, false, false));
				gaveNightVision = true;
			}
		} else if (gaveNightVision) {
			mc.player.removeEffect(MobEffects.NIGHT_VISION);
			gaveNightVision = false;
		}
	}
}
