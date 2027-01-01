package swift.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Colors the shield itself: one color while blocking, another while disabled. */
public class ShieldTint {
	/** Entity id of the player whose held item is being drawn in third person. */
	public static int holder = -1;

	public static void draw(ItemDisplayContext context, PoseStack pose, SubmitNodeCollector out) {
		Minecraft mc = Minecraft.getInstance();
		if (!Modules.on("shieldcolor") || Modules.on("vanilla") || mc.player == null) return;
		Player player;
		if (context.firstPerson()) player = mc.player;
		else if (holder >= 0 && mc.level.getEntity(holder) instanceof Player other) player = other;
		else return;

		Module m = Modules.of("shieldcolor");
		boolean disabled;
		if (player == mc.player) {
			ItemStack shield = player.getOffhandItem().is(Items.SHIELD) ? player.getOffhandItem() : player.getMainHandItem();
			disabled = mc.player.getCooldowns().isOnCooldown(shield);
		} else {
			disabled = Combat.disabledSeconds(player) > 0;
		}
		int color;
		if (disabled) color = java.awt.Color.HSBtoRGB(m.get("disabledhue"), 1, 1);
		else if (player.isBlocking()) color = java.awt.Color.HSBtoRGB(m.get("activehue"), 1, 1);
		else if (m.flag("idle")) color = m.color(0);
		else return;

		int argb = (int) (m.get("strength") * 255) << 24 | color & 0xFFFFFF;
		pose.pushPose();
		pose.scale(1, -1, -1);
		// Just outside the shield plate, which spans -6..6, -11..11, -2..-1 in sixteenths
		float x = 6.1F / 16, y = 11.1F / 16, front = -2.1F / 16, back = -0.9F / 16;
		out.submitCustomGeometry(pose, RenderTypes.debugQuads(), (p, buffer) -> {
			for (float z : new float[] {front, back}) {
				buffer.addVertex(p, -x, -y, z).setColor(argb);
				buffer.addVertex(p, x, -y, z).setColor(argb);
				buffer.addVertex(p, x, y, z).setColor(argb);
				buffer.addVertex(p, -x, y, z).setColor(argb);
			}
		});
		pose.popPose();
	}
}
