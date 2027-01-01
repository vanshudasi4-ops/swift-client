package swift.client;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

/** Tracks hits for the combo counter and reach display. */
public class Combat {
	static double reach;
	private static int combo;
	private static long lastHit;

	static void attack(Entity target) {
		Minecraft mc = Minecraft.getInstance();
		reach = Math.sqrt(target.getBoundingBox().distanceToSqr(mc.player.getEyePosition()));
		if (target instanceof LivingEntity living && living.hurtTime == 0) {
			combo = combo() + 1;
			lastHit = System.currentTimeMillis();
		}
	}

	static int combo() {
		if (System.currentTimeMillis() - lastHit > 3000) combo = 0;
		return combo;
	}

	static void reset() {
		combo = 0;
	}
}
