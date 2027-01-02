package swift.client;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

/** What the mod menu shows about a module. */
record ModuleInfo(String category, Item icon, String description) {
	static final String[] CATEGORIES = {"All", "HUD", "PvP", "Visual", "Utility", "Client"};

	static ModuleInfo of(String id) {
		return switch (id) {
			case "fpsboost" -> new ModuleInfo("Client", Items.SUGAR, "Lowers heavy video settings for more frames.");
			case "motionblur" -> new ModuleInfo("Visual", Items.FEATHER, "Blends frames for smooth camera turns.");
			case "saturation" -> new ModuleInfo("Visual", Items.PAINTING, "Boost color, contrast and brightness.");
			case "crosshair" -> new ModuleInfo("PvP", Items.SPYGLASS, "Your own crosshair shape, size and color.");
			case "keys" -> new ModuleInfo("HUD", Items.REPEATER, "Shows the movement keys and mouse buttons.");
			case "fps" -> new ModuleInfo("HUD", Items.CLOCK, "Frames per second on screen.");
			case "ping" -> new ModuleInfo("HUD", Items.REDSTONE, "Your latency to the server.");
			case "cps" -> new ModuleInfo("HUD", Items.LEVER, "Left and right clicks per second.");
			case "armor" -> new ModuleInfo("HUD", Items.DIAMOND_CHESTPLATE, "Worn armor and its durability.");
			case "potions" -> new ModuleInfo("HUD", Items.POTION, "Active effects and time left.");
			case "shield" -> new ModuleInfo("HUD", Items.SHIELD, "Shield state written as text.");
			case "coords" -> new ModuleInfo("HUD", Items.COMPASS, "Position, facing and biome.");
			case "combo" -> new ModuleInfo("PvP", Items.DIAMOND_SWORD, "Counts hits landed in a row.");
			case "reach" -> new ModuleInfo("PvP", Items.STICK, "Distance of your last hit.");
			case "pvpinfo" -> new ModuleInfo("PvP", Items.PLAYER_HEAD, "Health and distance of your target.");
			case "items" -> new ModuleInfo("HUD", Items.CHEST, "Counts totems, apples, pearls and arrows.");
			case "waypoints" -> new ModuleInfo("Utility", Items.FILLED_MAP, "Save places and find your way back.");
			case "zoom" -> new ModuleInfo("Utility", Items.ENDER_EYE, "Hold a key to zoom in.");
			case "freelook" -> new ModuleInfo("Utility", Items.OBSERVER, "Look around without turning your body.");
			case "snaplook" -> new ModuleInfo("Utility", Items.ITEM_FRAME, "Hold a key to look back at yourself.");
			case "sprint" -> new ModuleInfo("Utility", Items.LEATHER_BOOTS, "Keeps sprint switched on.");
			case "sneak" -> new ModuleInfo("Utility", Items.IRON_BOOTS, "Sneak key toggles instead of holding.");
			case "fov" -> new ModuleInfo("Visual", Items.GLASS, "Set a fixed field of view.");
			case "time" -> new ModuleInfo("Visual", Items.SUNFLOWER, "Choose the time of day you see.");
			case "weather" -> new ModuleInfo("Visual", Items.WATER_BUCKET, "Choose the weather you see.");
			case "hitbox" -> new ModuleInfo("PvP", Items.BOW, "Shows entity hitboxes in your color.");
			case "hitcolor" -> new ModuleInfo("PvP", Items.REDSTONE_TORCH, "Color of the damage flash, armor too.");
			case "nick" -> new ModuleInfo("Utility", Items.NAME_TAG, "Hides your name on your screen.");
			case "copychat" -> new ModuleInfo("Utility", Items.PAPER, "Right-click a chat line to copy it.");
			case "fullbright" -> new ModuleInfo("Visual", Items.TORCH, "Sets brightness to 1500.");
			case "old17" -> new ModuleInfo("PvP", Items.IRON_SWORD, "Old style swing and held item.");
			case "fire" -> new ModuleInfo("Visual", Items.CAMPFIRE, "Lowers the fire on your screen.");
			case "smartdc" -> new ModuleInfo("Utility", Items.OAK_DOOR, "Asks before you disconnect.");
			case "afk" -> new ModuleInfo("HUD", Items.RED_BED, "Timer and alert while you are away.");
			case "bedwars" -> new ModuleInfo("HUD", Items.EMERALD, "Counts iron, gold, diamonds and emeralds.");
			case "media" -> new ModuleInfo("Utility", Items.NOTE_BLOCK, "Play, pause and skip your music.");
			case "cosmetics" -> new ModuleInfo("Visual", Items.ELYTRA, "Wings, pets and auras that only you see.");
			case "shieldcolor" -> new ModuleInfo("PvP", Items.SHIELD, "Colors the shield while blocking or disabled.");
			case "stretch" -> new ModuleInfo("PvP", Items.BLAZE_POWDER, "Stretches the world, not your hand or HUD.");
			case "blockoutline" -> new ModuleInfo("Visual", Items.LANTERN, "Outline and fill for the block you aim at.");
			case "scoreboard" -> new ModuleInfo("HUD", Items.OAK_SIGN, "A movable, restyled sidebar scoreboard.");
			case "mainmenu" -> new ModuleInfo("Client", Items.BOOK, "Swift menus and buttons.");
			case "loading" -> new ModuleInfo("Client", Items.GLOWSTONE, "Swift loading screen.");
			case "font" -> new ModuleInfo("Client", Items.WRITABLE_BOOK, "Smooth font in Swift menus and HUD.");
			case "guiblur" -> new ModuleInfo("Client", Items.GLASS, "Blurs the game behind the menu.");
			case "vanilla" -> new ModuleInfo("Client", Items.BARRIER, "Switches back to the plain Minecraft look.");
			default -> new ModuleInfo("Utility", Items.PAPER, "");
		};
	}
}
