package swift.client;

import java.util.List;
import java.util.Set;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.debug.DebugScreenEntries;
import net.minecraft.client.gui.components.debug.DebugScreenEntryStatus;

/** Every mod in one list, with its optional extra setting. */
public class Mods {
	public record Mod(String id, String name) {}

	public static final List<Mod> ALL = List.of(
			new Mod("fpsboost", "FPS Boost"), new Mod("motionblur", "Motion Blur"), new Mod("fps", "FPS"),
			new Mod("cps", "CPS"), new Mod("keys", "Keystrokes"), new Mod("armor", "Armor Status"),
			new Mod("potions", "Potion Effects"), new Mod("coords", "Coordinates"), new Mod("combo", "Combo Counter"),
			new Mod("reach", "Reach Display"), new Mod("pvpinfo", "PvP Info"), new Mod("items", "Item Tracker"),
			new Mod("waypoints", "Waypoints"), new Mod("zoom", "Zoom"), new Mod("freelook", "Freelook"),
			new Mod("snaplook", "Snaplook"), new Mod("sprint", "Toggle Sprint"), new Mod("sneak", "Toggle Sneak"),
			new Mod("fov", "FOV Changer"), new Mod("time", "Time Changer"), new Mod("weather", "Weather Changer"),
			new Mod("hitbox", "Hitboxes"), new Mod("hitcolor", "Hit Color"), new Mod("nick", "Nick Hider"),
			new Mod("copychat", "Copy Chat"), new Mod("fullbright", "Fullbright"), new Mod("vanilla", "Vanilla UI"));

	private static final Set<String> ON_BY_DEFAULT = Set.of("fps", "cps", "keys", "armor", "potions", "coords", "zoom", "copychat");

	static final String[] BLUR = {"Low", "Medium", "High"};
	static final int[] FOV = {90, 100, 110, 120, 130};
	static final String[] TIME = {"Day", "Noon", "Sunset", "Night"};
	static final long[] TIME_TICKS = {1000, 6000, 12500, 18000};
	static final String[] WEATHER = {"Clear", "Rain"};
	static final String[] COLORS = {"Purple", "White", "Red", "Green", "Blue"};
	static final int[] RGB = {0xA77BFF, 0xFFFFFF, 0xFF3030, 0x30FF60, 0x3090FF};

	static boolean defaultOn(String id) {
		return ON_BY_DEFAULT.contains(id);
	}

	/** The key binding a card lets the player change, or null. */
	static KeyMapping key(String id) {
		return switch (id) {
			case "zoom" -> SwiftClient.zoomKey;
			case "freelook" -> SwiftClient.freelookKey;
			case "snaplook" -> SwiftClient.snaplookKey;
			case "waypoints" -> SwiftClient.waypointKey;
			default -> null;
		};
	}

	/** Label of the card's setting button, or null if it has none. */
	static String option(String id) {
		int c = SwiftClient.config.choice(id);
		return switch (id) {
			case "motionblur" -> BLUR[c % BLUR.length];
			case "fov" -> String.valueOf(FOV[c % FOV.length]);
			case "time" -> TIME[c % TIME.length];
			case "weather" -> WEATHER[c % WEATHER.length];
			case "hitbox", "hitcolor" -> COLORS[c % COLORS.length];
			default -> null;
		};
	}

	public static int color(String id) {
		return RGB[SwiftClient.config.choice(id) % RGB.length];
	}

	static void toggle(String id) {
		Config c = SwiftClient.config;
		Minecraft mc = Minecraft.getInstance();
		boolean on = !c.on(id);
		if (id.equals("fpsboost")) Boost.set(on);
		c.enabled.put(id, on);
		if (id.equals("sprint") && !on) mc.options.keySprint.setDown(false);
		if (id.equals("sneak")) {
			mc.options.toggleCrouch().set(on);
			if (!on) mc.options.keyShift.setDown(false);
		}
		if (id.equals("hitbox")) {
			mc.debugEntries.setStatus(DebugScreenEntries.ENTITY_HITBOXES,
					on ? DebugScreenEntryStatus.ALWAYS_ON : DebugScreenEntryStatus.NEVER);
		}
		c.save();
	}
}
