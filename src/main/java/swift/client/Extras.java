package swift.client;

import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.HitResult;
import swift.client.mixin.PauseScreenAccessor;

/** AFK timer, 1.7 block-hit swing, Smart Disconnect and media keys. */
public class Extras {
	private static long lastActive = System.currentTimeMillis();
	private static double lastPose;
	private static boolean alerted;

	static long idleSeconds() {
		return (System.currentTimeMillis() - lastActive) / 1000;
	}

	static void tick(Minecraft mc) {
		var player = mc.player;
		double pose = player.getX() * 31 + player.getY() * 17 + player.getZ() * 13 + player.getYRot() * 7 + player.getXRot();
		if (pose != lastPose || mc.options.keyAttack.isDown() || mc.options.keyUse.isDown()) {
			lastPose = pose;
			lastActive = System.currentTimeMillis();
			alerted = false;
		}
		if (Modules.on("afk") && !alerted && idleSeconds() >= Modules.of("afk").get("alert") * 60) {
			alerted = true;
			player.playSound(SoundEvents.NOTE_BLOCK_PLING.value(), 1, 1);
			player.displayClientMessage(Component.literal("You have been AFK for " + idleSeconds() / 60 + " min"), false);
		}
		// Vanilla ignores attacks while using an item; 1.7 still showed the swing
		if (Modules.on("old17") && player.isUsingItem() && mc.options.keyAttack.isDown()
				&& mc.hitResult != null && mc.hitResult.getType() == HitResult.Type.BLOCK
				&& (!player.swinging || player.swingTime >= 3)) {
			// Set the fields instead of calling swing(), which would tell the server
			player.swinging = true;
			player.swingTime = -1;
			player.swingingArm = InteractionHand.MAIN_HAND;
		}
	}

	/** The first click on Disconnect only asks; a second one within 3 seconds leaves. */
	static void smartDisconnect(PauseScreen screen) {
		Button button = ((PauseScreenAccessor) screen).swift$disconnectButton();
		if (button == null) return;
		long[] asked = {0};
		ScreenMouseEvents.allowMouseClick(screen).register((s, event) -> {
			if (!Modules.on("smartdc") || !button.isMouseOver(event.x(), event.y())) return true;
			if (System.currentTimeMillis() - asked[0] < 3000) return true;
			asked[0] = System.currentTimeMillis();
			button.setMessage(Component.literal("Click again to leave"));
			return false;
		});
	}

	/** Windows virtual media keys: 176 next, 177 previous, 179 play/pause. */
	static void media(int key) {
		if (!System.getProperty("os.name").startsWith("Windows")) return;
		try {
			new ProcessBuilder("powershell", "-NoProfile", "-WindowStyle", "Hidden", "-Command",
					"(New-Object -ComObject WScript.Shell).SendKeys([char]" + key + ")").start();
		} catch (Exception e) {
			System.err.println("[Swift] Media key failed: " + e);
		}
	}
}
