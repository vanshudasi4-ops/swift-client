package swift.client;

/** What the mod menu shows about a module. */
record ModuleInfo(String category, String description) {
	static final String[] CATEGORIES = {"All", "HUD", "PvP", "Visual", "Utility", "Client"};

	static ModuleInfo of(String id) {
		return switch (id) {
			case "fpsboost" -> new ModuleInfo("Client", "Lowers heavy video settings for more frames.");
			case "motionblur" -> new ModuleInfo("Visual", "Blends frames for smooth camera turns.");
			case "saturation" -> new ModuleInfo("Visual", "Boost color, contrast and brightness.");
			case "crosshair" -> new ModuleInfo("PvP", "Your own crosshair shape, size and color.");
			case "keys" -> new ModuleInfo("HUD", "Shows the movement keys and mouse buttons.");
			case "fps" -> new ModuleInfo("HUD", "Frames per second on screen.");
			case "ping" -> new ModuleInfo("HUD", "Your latency to the server.");
			case "cps" -> new ModuleInfo("HUD", "Left and right clicks per second.");
			case "armor" -> new ModuleInfo("HUD", "Worn armor and its durability.");
			case "potions" -> new ModuleInfo("HUD", "Active effects and time left.");
			case "shield" -> new ModuleInfo("HUD", "Shield state written as text.");
			case "coords" -> new ModuleInfo("HUD", "Position, facing and biome.");
			case "combo" -> new ModuleInfo("PvP", "Counts hits landed in a row.");
			case "reach" -> new ModuleInfo("PvP", "Distance of your last hit.");
			case "pvpinfo" -> new ModuleInfo("PvP", "Health and distance of your target.");
			case "items" -> new ModuleInfo("HUD", "Counts totems, apples, pearls and arrows.");
			case "waypoints" -> new ModuleInfo("Utility", "Save places and find your way back.");
			case "zoom" -> new ModuleInfo("Utility", "Hold a key to zoom in.");
			case "freelook" -> new ModuleInfo("Utility", "Look around without turning your body.");
			case "snaplook" -> new ModuleInfo("Utility", "Hold a key to look back at yourself.");
			case "sprint" -> new ModuleInfo("Utility", "Keeps sprint switched on.");
			case "sneak" -> new ModuleInfo("Utility", "Sneak key toggles instead of holding.");
			case "fov" -> new ModuleInfo("Visual", "Set a fixed field of view.");
			case "time" -> new ModuleInfo("Visual", "Choose the time of day you see.");
			case "weather" -> new ModuleInfo("Visual", "Choose the weather you see.");
			case "hitbox" -> new ModuleInfo("PvP", "Shows entity hitboxes in your color.");
			case "hitcolor" -> new ModuleInfo("PvP", "Color of the damage flash, armor too.");
			case "nick" -> new ModuleInfo("Utility", "Hides your name on your screen.");
			case "copychat" -> new ModuleInfo("Utility", "Right-click a chat line to copy it.");
			case "fullbright" -> new ModuleInfo("Visual", "Sets brightness to 1500.");
			case "old17" -> new ModuleInfo("PvP", "Old style swing and held item.");
			case "fire" -> new ModuleInfo("Visual", "Lowers the fire on your screen.");
			case "smartdc" -> new ModuleInfo("Utility", "Asks before you disconnect.");
			case "afk" -> new ModuleInfo("HUD", "Timer and alert while you are away.");
			case "bedwars" -> new ModuleInfo("HUD", "Counts iron, gold, diamonds and emeralds.");
			case "media" -> new ModuleInfo("Utility", "Play, pause and skip your music.");
			case "cosmetics" -> new ModuleInfo("Visual", "Wings, pets and auras that only you see.");
			case "shieldcolor" -> new ModuleInfo("PvP", "Colors the shield while blocking or disabled.");
			case "stretch" -> new ModuleInfo("PvP", "Stretches the world, not your hand or HUD.");
			case "blockoutline" -> new ModuleInfo("Visual", "Outline and fill for the block you aim at.");
			case "scoreboard" -> new ModuleInfo("HUD", "A movable, restyled sidebar scoreboard.");
			case "mainmenu" -> new ModuleInfo("Client", "Swift menus and buttons.");
			case "loading" -> new ModuleInfo("Client", "Swift loading screen.");
			case "font" -> new ModuleInfo("Client", "Smooth font in Swift menus and HUD.");
			case "guiblur" -> new ModuleInfo("Client", "Blurs the game behind the menu.");
			case "vanilla" -> new ModuleInfo("Client", "Switches back to the plain Minecraft look.");
			default -> new ModuleInfo("Utility", "");
		};
	}
}
