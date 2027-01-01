package swift.client.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import swift.client.Modules;

/** 1.7 style hand: swing while eating or blocking, and no dipping on the attack cooldown. */
@Mixin(ItemInHandRenderer.class)
public abstract class OldVisualsMixin {
	@Shadow private ItemStack mainHandItem;
	@Shadow private float mainHandHeight;

	@Shadow
	private void applyItemArmAttackTransform(PoseStack poseStack, HumanoidArm arm, float swing) {}

	@Inject(method = "renderArmWithItem", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/renderer/ItemInHandRenderer;renderItem(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;I)V"))
	private void swift$swingWhileUsing(AbstractClientPlayer player, float partial, float pitch, InteractionHand hand, float swing,
			ItemStack stack, float equip, PoseStack poseStack, SubmitNodeCollector collector, int light, CallbackInfo ci) {
		if (!Modules.on("old17") || !player.isUsingItem() || player.getUsedItemHand() != hand || swing <= 0) return;
		HumanoidArm arm = hand == InteractionHand.MAIN_HAND ? player.getMainArm() : player.getMainArm().getOpposite();
		applyItemArmAttackTransform(poseStack, arm, swing);
	}

	@Inject(method = "tick", at = @At("TAIL"))
	private void swift$noCooldownDip(CallbackInfo ci) {
		var player = Minecraft.getInstance().player;
		if (Modules.on("old17") && player != null && mainHandItem == player.getMainHandItem()) mainHandHeight = 1;
	}
}
