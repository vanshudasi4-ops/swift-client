package swift.client.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import swift.client.ShieldTint;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemInHandLayer.class)
public class ShieldHolderMixin {
	@Inject(method = "submitArmWithItem", at = @At("HEAD"))
	private void swift$begin(ArmedEntityRenderState state, ItemStackRenderState item, ItemStack stack, HumanoidArm arm,
			PoseStack pose, SubmitNodeCollector out, int light, CallbackInfo ci) {
		ShieldTint.holder = state instanceof AvatarRenderState avatar ? avatar.id : -1;
	}

	@Inject(method = "submitArmWithItem", at = @At("RETURN"))
	private void swift$end(ArmedEntityRenderState state, ItemStackRenderState item, ItemStack stack, HumanoidArm arm,
			PoseStack pose, SubmitNodeCollector out, int light, CallbackInfo ci) {
		ShieldTint.holder = -1;
	}
}
