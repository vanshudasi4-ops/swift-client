package swift.client;

import java.util.ArrayDeque;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.glfw.GLFW;

public class Hud {
	private static final int BG = 0x901A0F33, ACTIVE = 0xE07C3AED, WHITE = 0xFFFFFFFF;
	private static final ArrayDeque<Long> LEFT = new ArrayDeque<>(), RIGHT = new ArrayDeque<>();
	private static boolean leftWas, rightWas;
	private static final EquipmentSlot[] ARMOR = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

	static void render(GuiGraphics g, boolean editing) {
		Minecraft mc = Minecraft.getInstance();
		Config c = SwiftClient.config;
		if (mc.player == null || c.vanillaUi || mc.options.hideGui) return;
		// The HUD editor draws its own copy
		if (!editing && mc.screen instanceof HudEditScreen) return;
		countClicks(mc);

		if (c.fps) box(g, mc, c.fpsPos, mc.getFps() + " FPS");
		if (c.cps) box(g, mc, c.cpsPos, LEFT.size() + " | " + RIGHT.size() + " CPS");
		if (c.keys) keys(g, mc, c.keysPos[0], c.keysPos[1]);

		if (c.armor) {
			int y = c.armorPos[1];
			for (EquipmentSlot slot : ARMOR) {
				ItemStack stack = mc.player.getItemBySlot(slot);
				if (stack.isEmpty()) continue;
				g.renderItem(stack, c.armorPos[0], y);
				if (stack.isDamageableItem()) {
					g.drawString(mc.font, String.valueOf(stack.getMaxDamage() - stack.getDamageValue()), c.armorPos[0] + 20, y + 4, WHITE, true);
				}
				y += 18;
			}
			if (editing && y == c.armorPos[1]) box(g, mc, c.armorPos, "Armor");
		}

		if (c.potions) {
			int y = c.potionPos[1];
			for (MobEffectInstance effect : mc.player.getActiveEffects()) {
				if (!effect.isVisible() && !effect.showIcon()) continue;
				String time = effect.isInfiniteDuration() ? "**" : String.format("%d:%02d", effect.getDuration() / 1200, effect.getDuration() / 20 % 60);
				String name = effect.getEffect().value().getDisplayName().getString();
				if (effect.getAmplifier() > 0) name += " " + (effect.getAmplifier() + 1);
				box(g, mc, new int[] {c.potionPos[0], y}, name + "  " + time);
				y += 15;
			}
			if (editing && y == c.potionPos[1]) box(g, mc, c.potionPos, "Potions");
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

	private static void box(GuiGraphics g, Minecraft mc, int[] pos, String text) {
		g.fill(pos[0], pos[1], pos[0] + mc.font.width(text) + 8, pos[1] + 13, BG);
		g.drawString(mc.font, text, pos[0] + 4, pos[1] + 3, WHITE, true);
	}

	private static void keys(GuiGraphics g, Minecraft mc, int x, int y) {
		Options o = mc.options;
		key(g, mc, "W", x + 22, y, 20, o.keyUp.isDown());
		key(g, mc, "A", x, y + 22, 20, o.keyLeft.isDown());
		key(g, mc, "S", x + 22, y + 22, 20, o.keyDown.isDown());
		key(g, mc, "D", x + 44, y + 22, 20, o.keyRight.isDown());
		key(g, mc, "LMB", x, y + 44, 31, o.keyAttack.isDown());
		key(g, mc, "RMB", x + 33, y + 44, 31, o.keyUse.isDown());
	}

	private static void key(GuiGraphics g, Minecraft mc, String label, int x, int y, int width, boolean down) {
		g.fill(x, y, x + width, y + 20, down ? ACTIVE : BG);
		g.drawString(mc.font, label, x + (width - mc.font.width(label)) / 2, y + 6, WHITE, false);
	}
}
