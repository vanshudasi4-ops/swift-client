package swift.client;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

/** Tracks hits for the combo counter and reach display. */
public class Combat {
	static double reach;
	private static int combo;
	private static long lastHit;
	/** When the shield of a player we hit with an axe comes back. The server does not send this, so it is an estimate. */
	private static final Map<UUID, Long> DISABLED = new HashMap<>();

	static float disabledSeconds(Player player) {
		return Math.max(0, (DISABLED.getOrDefault(player.getUUID(), 0L) - System.currentTimeMillis()) / 1000F);
	}

	static void attack(Entity target) {
		Minecraft mc = Minecraft.getInstance();
		reach = Math.sqrt(target.getBoundingBox().distanceToSqr(mc.player.getEyePosition()));
		if (target instanceof Player other && other.isBlocking() && mc.player.getMainHandItem().is(ItemTags.AXES)) {
			DISABLED.put(other.getUUID(), System.currentTimeMillis() + 5000);
		}
		if (target instanceof LivingEntity living && living.hurtTime == 0) {
			combo = combo() + 1;
			lastHit = System.currentTimeMillis();
		}
	}

	static int combo() {
		if (System.currentTimeMillis() - lastHit > Modules.of("combo").get("reset") * 1000) combo = 0;
		return combo;
	}

	static void reset() {
		combo = 0;
	}
}
