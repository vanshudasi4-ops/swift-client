package swift.client;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.lwjgl.glfw.GLFW;

public class Hud {
	private static final ArrayDeque<Long> LEFT = new ArrayDeque<>(), RIGHT = new ArrayDeque<>();
	private static boolean leftWas, rightWas;
	private static final float[] PRESS = new float[6];
	private static long lastFrame;
	private static final EquipmentSlot[] ARMOR = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
	private static final Item[] TRACKED = {Items.TOTEM_OF_UNDYING, Items.GOLDEN_APPLE, Items.ENCHANTED_GOLDEN_APPLE, Items.ENDER_PEARL, Items.ARROW};

	/** A text row with its own color (or -1 for the module's) and an optional progress bar. */
	private record Row(String text, int color, float bar) {
		Row(String text) { this(text, -1, -1); }
	}

	static int[] position(Module m) {
		// A negative default counts from the right edge, and follows it until the element is dragged
		if (m.x < 0 && !SwiftClient.config.positions.containsKey(m.id)) {
			return new int[] {Minecraft.getInstance().getWindow().getGuiScaledWidth() + m.x, m.y};
		}
		return SwiftClient.config.positions.computeIfAbsent(m.id, k -> new int[] {m.x, m.y});
	}

	static void render(GuiGraphics g, boolean editing) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null || mc.level == null) return;
		if (!editing && (Modules.on("vanilla") || mc.options.hideGui || mc.screen instanceof EditHudScreen)) return;
		countClicks(mc);
		for (Module m : Modules.ALL.values()) {
			if (!m.hud || !m.on()) continue;
			int[] p = position(m);
			float scale = m.get("scale");
			g.pose().pushMatrix();
			g.pose().translate(p[0], p[1]);
			g.pose().scale(scale, scale);
			switch (m.id) {
				case "keys" -> keys(g, mc, m);
				case "armor" -> armor(g, mc, m, editing);
				case "scoreboard" -> Scoreboard.draw(g, m, editing);
				case "logo" -> {
					Ui.logo(g, 0, 0, 24, 1);
					m.width = m.height = 24;
				}
				default -> rows(g, m, rows(mc, m, editing));
			}
			g.pose().popMatrix();
		}
	}

	private static void box(GuiGraphics g, Module m, int x, int y, int w, int h, int fill) {
		float opacity = m.get("opacity");
		Ui.panel(g, x, y, w, h, (int) m.get("radius"), opacity, fill, m.flag("border") && opacity > 0, Ui.PURPLE);
	}

	private static void rows(GuiGraphics g, Module m, List<Row> rows) {
		if (rows.isEmpty()) {
			m.width = m.height = 0;
			return;
		}
		int width = 0, height = 4;
		for (Row row : rows) {
			width = Math.max(width, Ui.width(row.text()) + 10);
			height += row.bar() >= 0 ? 14 : 11;
		}
		box(g, m, 0, 0, width, height, Ui.DARK);
		int y = 3;
		for (int i = 0; i < rows.size(); i++) {
			Row row = rows.get(i);
			int color = row.color() >= 0 ? row.color() : m.color(i * 0.06F);
			Ui.draw(g, row.text(), 5, y, 0xFF000000 | color, m.flag("shadow"));
			y += 11;
			if (row.bar() >= 0) {
				g.fill(5, y, width - 5, y + 2, 0x60FFFFFF);
				g.fill(5, y, 5 + (int) ((width - 10) * row.bar()), y + 2, 0xFF000000 | color);
				y += 3;
			}
		}
		m.width = width;
		m.height = height;
	}

	private static List<Row> rows(Minecraft mc, Module m, boolean editing) {
		List<Row> out = new ArrayList<>();
		var player = mc.player;
		switch (m.id) {
			case "fps" -> {
				out.add(new Row(mc.getFps() + " FPS"));
			}
			case "ping" -> {
				PlayerInfo info = mc.getConnection() == null ? null : mc.getConnection().getPlayerInfo(player.getUUID());
				out.add(new Row((info == null ? 0 : info.getLatency()) + " ms"));
			}
			case "cps" -> out.add(new Row(LEFT.size() + " | " + RIGHT.size() + " CPS"));
			case "coords" -> {
				var pos = player.blockPosition();
				out.add(new Row("XYZ " + pos.getX() + " " + pos.getY() + " " + pos.getZ()));
				if (m.flag("facing")) out.add(new Row("Facing " + player.getDirection().getName()));
				if (m.flag("biome")) mc.level.getBiome(pos).unwrapKey().ifPresent(k -> out.add(new Row(k.identifier().getPath().replace('_', ' '))));
			}
			case "potions" -> {
				for (MobEffectInstance effect : player.getActiveEffects()) {
					if (!effect.isVisible() && !effect.showIcon()) continue;
					String time = effect.isInfiniteDuration() ? "**" : String.format("%d:%02d", effect.getDuration() / 1200, effect.getDuration() / 20 % 60);
					String name = effect.getEffect().value().getDisplayName().getString();
					if (effect.getAmplifier() > 0) name += " " + (effect.getAmplifier() + 1);
					out.add(new Row(name + "  " + time));
				}
			}
			case "shield" -> shield(mc, m, out);
			case "combo" -> out.add(new Row("Combo " + Combat.combo()));
			case "reach" -> out.add(new Row(String.format("Reach %.2f", Combat.reach)));
			case "pvpinfo" -> {
				if (mc.crosshairPickEntity instanceof LivingEntity living) {
					out.add(new Row(living.getName().getString()));
					out.add(new Row(String.format("HP %.1f  %.1fm", living.getHealth(), player.distanceTo(living)), -1,
							Math.min(1, living.getHealth() / living.getMaxHealth())));
				}
			}
			case "items" -> {
				for (Item item : TRACKED) {
					int count = 0;
					for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
						ItemStack stack = player.getInventory().getItem(slot);
						if (stack.is(item)) count += stack.getCount();
					}
					if (count > 0) out.add(new Row(new ItemStack(item).getHoverName().getString() + " x" + count));
				}
			}
			case "afk" -> {
				long idle = Extras.idleSeconds();
				if (idle >= 30) out.add(new Row(String.format("AFK %d:%02d", idle / 60, idle % 60)));
			}
			case "bedwars" -> {
				Item[] items = {Items.IRON_INGOT, Items.GOLD_INGOT, Items.DIAMOND, Items.EMERALD};
				String[] names = {"Iron", "Gold", "Diamond", "Emerald"};
				int[] colors = {0xDDDDDD, 0xFFD040, 0x55E0FF, 0x55FF77};
				for (int i = 0; i < items.length; i++) {
					int count = 0;
					for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
						ItemStack stack = player.getInventory().getItem(slot);
						if (stack.is(items[i])) count += stack.getCount();
					}
					if (count > 0) out.add(new Row(names[i] + " " + count, colors[i], -1));
				}
			}
			case "waypoints" -> {
				String dimension = mc.level.dimension().identifier().toString();
				for (Config.Waypoint w : SwiftClient.config.waypoints) {
					if (!w.dimension.equals(dimension)) continue;
					double dx = w.x + 0.5 - player.getX(), dz = w.z + 0.5 - player.getZ();
					// Angle to the waypoint compared with where the player looks
					float turn = net.minecraft.util.Mth.wrapDegrees((float) Math.toDegrees(Math.atan2(-dx, dz)) - player.getYRot());
					String arrow = Math.abs(turn) < 25 ? "^" : Math.abs(turn) > 155 ? "v" : turn > 0 ? ">" : "<";
					out.add(new Row(arrow + " " + w.name + "  " + (int) Math.sqrt(dx * dx + dz * dz) + "m"));
				}
			}
			default -> {}
		}
		// Keep empty elements draggable in the editor
		if (editing && out.isEmpty()) out.add(new Row(m.name));
		return out;
	}

	private static void shield(Minecraft mc, Module m, List<Row> out) {
		var player = mc.player;
		ItemStack shield = player.getOffhandItem().is(Items.SHIELD) ? player.getOffhandItem() : player.getMainHandItem();
		if (shield.is(Items.SHIELD)) {
			float cooldown = player.getCooldowns().getCooldownPercent(shield, 0);
			if (cooldown > 0) out.add(new Row(String.format("You: Disabled %.1fs", cooldown * 5), 0xFF5555, cooldown));
			else if (player.isBlocking()) out.add(new Row("You: Active", 0x55FF55, -1));
			else out.add(new Row("You: Ready"));
			out.add(new Row("Durability " + (shield.getMaxDamage() - shield.getDamageValue())));
		}
		if (m.flag("target") && mc.crosshairPickEntity instanceof Player target && target.isHolding(Items.SHIELD)) {
			float left = Combat.disabledSeconds(target);
			if (left > 0) out.add(new Row(String.format("Target: Disabled %.1fs", left), 0xFF5555, left / 5));
			else if (target.isBlocking()) out.add(new Row("Target: Active", 0x55FF55, -1));
			else out.add(new Row("Target: Ready"));
		}
	}

	private static void armor(GuiGraphics g, Minecraft mc, Module m, boolean editing) {
		List<ItemStack> worn = new ArrayList<>();
		for (EquipmentSlot slot : ARMOR) {
			ItemStack stack = mc.player.getItemBySlot(slot);
			if (!stack.isEmpty()) worn.add(stack);
		}
		if (worn.isEmpty()) {
			rows(g, m, editing ? List.of(new Row(m.name)) : List.of());
			return;
		}
		m.width = m.flag("durability") ? 50 : 22;
		m.height = worn.size() * 18 + 4;
		box(g, m, 0, 0, m.width, m.height, Ui.DARK);
		int y = 3;
		for (ItemStack stack : worn) {
			g.renderItem(stack, 3, y);
			if (m.flag("durability") && stack.isDamageableItem()) {
				Ui.draw(g, String.valueOf(stack.getMaxDamage() - stack.getDamageValue()), 22, y + 4, 0xFF000000 | m.color(0), m.flag("shadow"));
			}
			y += 18;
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

	private static void keys(GuiGraphics g, Minecraft mc, Module m) {
		long now = System.currentTimeMillis();
		float step = Math.min(1, (now - lastFrame) / 90F);
		lastFrame = now;
		var o = mc.options;
		boolean cps = m.flag("cps");
		key(g, m, 0, "W", 22, 0, 20, o.keyUp, step);
		key(g, m, 1, "A", 0, 22, 20, o.keyLeft, step);
		key(g, m, 2, "S", 22, 22, 20, o.keyDown, step);
		key(g, m, 3, "D", 44, 22, 20, o.keyRight, step);
		key(g, m, 4, cps && !LEFT.isEmpty() ? LEFT.size() + " CPS" : "LMB", 0, 44, 31, o.keyAttack, step);
		key(g, m, 5, cps && !RIGHT.isEmpty() ? RIGHT.size() + " CPS" : "RMB", 33, 44, 31, o.keyUse, step);
		m.width = m.height = 64;
	}

	private static void key(GuiGraphics g, Module m, int i, String label, int x, int y, int width, KeyMapping key, float step) {
		PRESS[i] += ((key.isDown() ? 1 : 0) - PRESS[i]) * step;
		int shrink = Math.round(PRESS[i]);
		box(g, m, x + shrink, y + shrink, width - shrink * 2, 20 - shrink * 2, Ui.DARK);
		Ui.round(g, x + shrink, y + shrink, width - shrink * 2, 20 - shrink * 2, (int) m.get("radius"), Ui.argb(PRESS[i] * 0.9F, Ui.PURPLE));
		Ui.draw(g, label, x + (width - Ui.width(label)) / 2, y + 6, 0xFF000000 | m.color(i * 0.06F), m.flag("shadow"));
	}
}
