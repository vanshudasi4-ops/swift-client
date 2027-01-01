package swift.client;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.lwjgl.glfw.GLFW;

public class Hud {
	private static final int BG = 0x901A0F33, ACTIVE = 0xE07C3AED, WHITE = 0xFFFFFFFF;
	private static final ArrayDeque<Long> LEFT = new ArrayDeque<>(), RIGHT = new ArrayDeque<>();
	private static boolean leftWas, rightWas;
	private static final EquipmentSlot[] ARMOR = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
	private static final Item[] TRACKED = {Items.TOTEM_OF_UNDYING, Items.GOLDEN_APPLE, Items.ENCHANTED_GOLDEN_APPLE, Items.ENDER_PEARL, Items.ARROW};
	static final String[] ELEMENTS = {"fps", "cps", "keys", "armor", "potions", "coords", "combo", "reach", "pvpinfo", "items", "waypoints"};
	private static final int[][] DEFAULTS = {{6, 6}, {6, 22}, {6, 40}, {6, 108}, {180, 6}, {80, 6}, {80, 48}, {80, 64}, {80, 80}, {80, 124}, {180, 60}};
	/** Last drawn size of each element, used by the editor for dragging. */
	static final int[][] SIZES = new int[ELEMENTS.length][2];

	static int[] position(int i) {
		return SwiftClient.config.positions.computeIfAbsent(ELEMENTS[i], k -> DEFAULTS[i].clone());
	}

	static void render(GuiGraphics g, boolean editing) {
		Minecraft mc = Minecraft.getInstance();
		Config c = SwiftClient.config;
		if (mc.player == null || mc.level == null) return;
		if (!editing && (c.on("vanilla") || mc.options.hideGui || mc.screen instanceof HudEditScreen)) return;
		countClicks(mc);

		for (int i = 0; i < ELEMENTS.length; i++) {
			String id = ELEMENTS[i];
			if (!c.on(id)) continue;
			int[] p = position(i);
			switch (id) {
				case "keys" -> keys(g, mc, p[0], p[1], SIZES[i]);
				case "armor" -> armor(g, mc, p[0], p[1], SIZES[i], editing);
				default -> lines(g, mc, p[0], p[1], SIZES[i], text(mc, id, editing));
			}
		}
	}

	private static List<String> text(Minecraft mc, String id, boolean editing) {
		List<String> out = new ArrayList<>();
		var player = mc.player;
		switch (id) {
			case "fps" -> out.add(mc.getFps() + " FPS");
			case "cps" -> out.add(LEFT.size() + " | " + RIGHT.size() + " CPS");
			case "coords" -> {
				var pos = player.blockPosition();
				out.add("XYZ " + pos.getX() + " " + pos.getY() + " " + pos.getZ());
				out.add("Facing " + player.getDirection().getName());
				mc.level.getBiome(pos).unwrapKey().ifPresent(k -> out.add(k.identifier().getPath().replace('_', ' ')));
			}
			case "potions" -> {
				for (MobEffectInstance effect : player.getActiveEffects()) {
					if (!effect.isVisible() && !effect.showIcon()) continue;
					String time = effect.isInfiniteDuration() ? "**" : String.format("%d:%02d", effect.getDuration() / 1200, effect.getDuration() / 20 % 60);
					String name = effect.getEffect().value().getDisplayName().getString();
					if (effect.getAmplifier() > 0) name += " " + (effect.getAmplifier() + 1);
					out.add(name + "  " + time);
				}
				if (editing && out.isEmpty()) out.add("Potions");
			}
			case "combo" -> out.add("Combo " + Combat.combo());
			case "reach" -> out.add(String.format("Reach %.2f", Combat.reach));
			case "pvpinfo" -> {
				PlayerInfo info = mc.getConnection() == null ? null : mc.getConnection().getPlayerInfo(player.getUUID());
				out.add("Ping " + (info == null ? 0 : info.getLatency()) + " ms");
				Entity target = mc.crosshairPickEntity;
				if (target instanceof LivingEntity living) {
					out.add(living.getName().getString());
					out.add(String.format("HP %.1f  %.1fm", living.getHealth(), player.distanceTo(living)));
				}
			}
			case "items" -> {
				for (Item item : TRACKED) {
					int count = 0;
					for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
						ItemStack stack = player.getInventory().getItem(slot);
						if (stack.is(item)) count += stack.getCount();
					}
					if (count > 0) out.add(new ItemStack(item).getHoverName().getString() + " x" + count);
				}
				if (editing && out.isEmpty()) out.add("Item Tracker");
			}
			case "waypoints" -> {
				String dimension = mc.level.dimension().identifier().toString();
				for (Config.Waypoint w : SwiftClient.config.waypoints) {
					if (!w.dimension.equals(dimension)) continue;
					double dx = w.x + 0.5 - player.getX(), dz = w.z + 0.5 - player.getZ();
					// Angle to the waypoint compared with where the player looks
					float turn = net.minecraft.util.Mth.wrapDegrees((float) Math.toDegrees(Math.atan2(-dx, dz)) - player.getYRot());
					String arrow = Math.abs(turn) < 25 ? "^" : Math.abs(turn) > 155 ? "v" : turn > 0 ? ">" : "<";
					out.add(arrow + " " + w.name + "  " + (int) Math.sqrt(dx * dx + dz * dz) + "m");
				}
				if (editing && out.isEmpty()) out.add("Waypoints (none)");
			}
			default -> {}
		}
		return out;
	}

	private static void lines(GuiGraphics g, Minecraft mc, int x, int y, int[] size, List<String> lines) {
		int width = 0;
		for (String line : lines) width = Math.max(width, mc.font.width(line) + 8);
		int row = y;
		for (String line : lines) {
			g.fill(x, row, x + width, row + 13, BG);
			g.drawString(mc.font, line, x + 4, row + 3, WHITE, true);
			row += 13;
		}
		size[0] = width;
		size[1] = row - y;
	}

	private static void armor(GuiGraphics g, Minecraft mc, int x, int y, int[] size, boolean editing) {
		int row = y;
		for (EquipmentSlot slot : ARMOR) {
			ItemStack stack = mc.player.getItemBySlot(slot);
			if (stack.isEmpty()) continue;
			g.renderItem(stack, x, row);
			if (stack.isDamageableItem()) {
				g.drawString(mc.font, String.valueOf(stack.getMaxDamage() - stack.getDamageValue()), x + 20, row + 4, WHITE, true);
			}
			row += 18;
		}
		if (row == y && editing) {
			lines(g, mc, x, y, size, List.of("Armor"));
		} else {
			size[0] = 44;
			size[1] = row - y;
		}
	}

	private static void countClicks(Minecraft mc) {
		long window = mc.getWindow().handle();
		long now = System.currentTimeMillis();
		boolean left = mc.screen == null && GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
		boolean right = mc.screen == null && GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_RIGHT) == GLFW.GLFW_PRESS;
		if (left && !leftWas) LEFT.add(now);
		if (right && !rightWas) RIGHT.add(now);
		leftWas = left;
		rightWas = right;
		while (!LEFT.isEmpty() && now - LEFT.peek() > 1000) LEFT.poll();
		while (!RIGHT.isEmpty() && now - RIGHT.peek() > 1000) RIGHT.poll();
	}

	private static void keys(GuiGraphics g, Minecraft mc, int x, int y, int[] size) {
		Options o = mc.options;
		key(g, mc, "W", x + 22, y, 20, o.keyUp.isDown());
		key(g, mc, "A", x, y + 22, 20, o.keyLeft.isDown());
		key(g, mc, "S", x + 22, y + 22, 20, o.keyDown.isDown());
		key(g, mc, "D", x + 44, y + 22, 20, o.keyRight.isDown());
		key(g, mc, "LMB", x, y + 44, 31, o.keyAttack.isDown());
		key(g, mc, "RMB", x + 33, y + 44, 31, o.keyUse.isDown());
		size[0] = 64;
		size[1] = 64;
	}

	private static void key(GuiGraphics g, Minecraft mc, String label, int x, int y, int width, boolean down) {
		g.fill(x, y, x + width, y + 20, down ? ACTIVE : BG);
		g.drawString(mc.font, label, x + (width - mc.font.width(label)) / 2, y + 6, WHITE, false);
	}
}
