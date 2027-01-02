package swift.client;

import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.debug.DebugScreenEntries;
import net.minecraft.client.gui.components.debug.DebugScreenEntryStatus;

public class Modules {
	public static final Map<String, Module> ALL = new LinkedHashMap<>();
	static final long[] TIMES = {1000, 6000, 12500, 18000};

	private static void add(Module m) {
		ALL.put(m.id, m);
	}

	static {
		add(Module.plain("fpsboost", "FPS Boost", false));
		add(Module.plain("motionblur", "Motion Blur", false).with(Setting.slider("strength", "Strength", 0.1F, 0.8F, 0.05F, 0.4F)));
		add(Module.plain("saturation", "Color Saturation", false).with(
				Setting.slider("saturation", "Saturation", 0, 2, 0.05F, 1.3F), Setting.slider("contrast", "Contrast", 0.5F, 1.5F, 0.05F, 1.05F),
				Setting.slider("brightness", "Brightness", 0.5F, 1.5F, 0.05F, 1)));
		add(Module.colored("crosshair", "Custom Crosshair", false, 0.73F, 0.6F).with(
				Setting.choice("preset", "Preset", "Cross", "Dot", "Circle", "Arrow", "T-Shape"), Setting.slider("size", "Size", 1, 12, 1, 4),
				Setting.slider("thickness", "Thickness", 1, 4, 1, 1), Setting.slider("gap", "Gap", 0, 8, 1, 2),
				Setting.slider("outline", "Outline", 0, 2, 1, 1), Setting.toggle("spread", "Dynamic spread", true),
				Setting.toggle("target", "Red on target", true)));
		add(Module.hud("keys", "Keystrokes", true, 6, 40).with(Setting.toggle("cps", "CPS on mouse keys", true)));
		add(Module.hud("fps", "FPS", true, 6, 6));
		add(Module.hud("ping", "Ping", true, 6, 22));
		add(Module.hud("cps", "CPS", false, 80, 112));
		add(Module.hud("armor", "Armor Status", true, 6, 112).with(Setting.toggle("durability", "Show durability", true)));
		add(Module.hud("potions", "Potion Effects", true, 180, 6));
		add(Module.hud("shield", "Shield Text", false, 80, 130).with(Setting.toggle("target", "Show target", true)));
		add(Module.hud("coords", "Coordinates", true, 80, 6).with(Setting.toggle("facing", "Show facing", true), Setting.toggle("biome", "Show biome", true)));
		add(Module.hud("combo", "Combo Counter", false, 80, 48).with(Setting.slider("reset", "Reset after seconds", 1, 8, 1, 3)));
		add(Module.hud("reach", "Reach Display", false, 80, 64));
		add(Module.hud("pvpinfo", "PvP Info", false, 80, 80));
		add(Module.hud("items", "Item Tracker", false, 180, 90));
		add(Module.hud("waypoints", "Waypoints", false, 180, 60));
		add(Module.plain("zoom", "Zoom", true).with(Setting.slider("factor", "Zoom amount", 2, 10, 0.5F, 4)));
		add(Module.plain("freelook", "Freelook", false));
		add(Module.plain("snaplook", "Snaplook", false));
		add(Module.plain("sprint", "Toggle Sprint", false));
		add(Module.plain("sneak", "Toggle Sneak", false));
		add(Module.plain("fov", "FOV Changer", false).with(Setting.slider("fov", "Field of view", 70, 130, 5, 100)));
		add(Module.plain("time", "Time Changer", false).with(Setting.choice("time", "Time", "Day", "Noon", "Sunset", "Night")));
		add(Module.plain("weather", "Weather Changer", false).with(Setting.choice("weather", "Weather", "Clear", "Rain")));
		add(Module.colored("hitbox", "Hitboxes", false, 0.73F, 0.6F));
		add(Module.colored("hitcolor", "Hit Color", false, 0.73F, 0.8F).with(Setting.toggle("armor", "Color armor too", true)));
		add(Module.plain("nick", "Nick Hider", false));
		add(Module.plain("copychat", "Copy Chat", true));
		add(Module.plain("fullbright", "Fullbright", false));
		add(Module.plain("old17", "1.7 Visuals", false));
		add(Module.plain("fire", "Low Fire", false).with(Setting.slider("lower", "Lower by", 0.05F, 0.6F, 0.05F, 0.3F)));
		add(Module.plain("smartdc", "Smart Disconnect", true));
		add(Module.hud("afk", "AFK Timer", false, 180, 120).with(Setting.slider("alert", "Alert after minutes", 1, 30, 1, 5)));
		add(Module.hud("bedwars", "Bed Wars Resources", false, 180, 140));
		add(Module.plain("media", "Media Controls", false));
		add(Module.plain("cosmetics", "Cosmetics", true).with(
				Setting.header("Wings"), Setting.toggle("wings", "Show wings", false),
				Setting.choice("wingStyle", "Style", "Angel", "Dragon", "Devil", "Butterfly", "Cyber Neon"),
				Setting.hue("wingHue", "Color", 0.73F), Setting.slider("wingSat", "Color strength", 0, 1, 0.05F, 0.65F),
				Setting.slider("wingScale", "Size", 0.6F, 1.6F, 0.05F, 1),
				Setting.header("Auras"), Setting.toggle("aura", "Show aura", false),
				Setting.choice("auraStyle", "Style", "Orbiting Rings", "Ground Circle", "Flames", "Hearts", "Sakura Petals", "Sparks"),
				Setting.hue("auraHue", "Color", 0.76F), Setting.slider("auraDensity", "Particle density", 0.4F, 2, 0.1F, 1),
				Setting.slider("auraRadius", "Radius", 0.4F, 1.4F, 0.05F, 0.7F),
				Setting.header("Pets"), Setting.toggle("pet", "Show pet", false),
				Setting.choice("petType", "Pet", Pets.TYPES),
				Setting.choice("var_0", "Variant", "Red Fox", "Arctic Fox"),
				Setting.choice("var_1", "Variant", "Spirit White", "Golden"),
				Setting.choice("var_2", "Breed", "Shiba", "Husky", "Dalmatian", "Retriever"),
				Setting.choice("var_3", "Coat", "Tabby", "Calico", "Black", "Siamese"),
				Setting.choice("var_5", "Variant", "Pink", "Gold", "Blue"),
				Setting.choice("var_6", "Variant", "Brown", "Snowy"),
				Setting.choice("var_7", "Variant", "Sable", "Albino"),
				Setting.hue("collarHue", "Collar color", 0.73F), Setting.hue("petHue", "Pet color", 0.73F),
				Setting.choice("petPlace", "Position", "Follow", "Shoulder"),
				Setting.slider("petDistance", "Follow distance", 0.4F, 2.5F, 0.1F, 1),
				Setting.slider("petScale", "Size", 0.6F, 2, 0.1F, 1.2F)));
		add(Module.colored("shieldcolor", "Shield Colors", true, 0.73F, 0.7F).with(
				Setting.slider("activehue", "Blocking color", 0, 1, 0.01F, 0.33F), Setting.slider("disabledhue", "Disabled color", 0, 1, 0.01F, 0),
				Setting.slider("strength", "Color strength", 0.15F, 0.85F, 0.05F, 0.45F), Setting.toggle("idle", "Tint when idle", false)));
		add(Module.plain("stretch", "PvP Stretch", false).with(Setting.slider("amount", "Stretch", 1.05F, 1.8F, 0.05F, 1.35F)));
		add(Module.colored("blockoutline", "Block Overlay", false, 0.73F, 0.6F).with(
				Setting.slider("width", "Line thickness", 1, 10, 0.5F, 3), Setting.slider("alpha", "Line opacity", 0.1F, 1, 0.05F, 1),
				Setting.slider("fill", "Fill opacity", 0, 0.7F, 0.05F, 0.2F)));
		add(Module.hud("scoreboard", "Custom Scoreboard", true, -110, 60).with(Setting.toggle("numbers", "Show numbers", true)));
		add(Module.plain("mainmenu", "Custom Menu", true));
		add(Module.plain("loading", "Loading Screen", true));
		add(Module.plain("font", "Custom Font", true));
		add(Module.plain("guiblur", "Menu Blur", true));
		add(Module.plain("vanilla", "Vanilla UI", false));
	}

	public static Module of(String id) {
		return ALL.get(id);
	}

	public static boolean on(String id) {
		return SwiftClient.config != null && ALL.get(id).on();
	}

	/** The hold or action key a module uses, or null. */
	static KeyMapping holdKey(String id) {
		return switch (id) {
			case "zoom" -> SwiftClient.zoomKey;
			case "freelook" -> SwiftClient.freelookKey;
			case "snaplook" -> SwiftClient.snaplookKey;
			case "waypoints" -> SwiftClient.waypointKey;
			default -> null;
		};
	}

	static void toggle(String id) {
		Minecraft mc = Minecraft.getInstance();
		boolean on = !ALL.get(id).on();
		if (id.equals("fpsboost")) Boost.set(on);
		SwiftClient.config.enabled.put(id, on);
		if (id.equals("sprint") && !on) mc.options.keySprint.setDown(false);
		if (id.equals("sneak")) {
			mc.options.toggleCrouch().set(on);
			if (!on) mc.options.keyShift.setDown(false);
		}
		if (id.equals("hitbox")) {
			mc.debugEntries.setStatus(DebugScreenEntries.ENTITY_HITBOXES,
					on ? DebugScreenEntryStatus.ALWAYS_ON : DebugScreenEntryStatus.NEVER);
		}
		SwiftClient.config.save();
	}
}
