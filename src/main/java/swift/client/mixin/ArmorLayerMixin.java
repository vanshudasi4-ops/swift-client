package swift.client.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import swift.client.ArmorTint;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HumanoidArmorLayer.class)
public class ArmorLayerMixin {
	@Inject(method = "renderArmorPiece", at = @At("HEAD"))
	private void swift$begin(PoseStack pose, SubmitNodeCollector out, ItemStack stack, EquipmentSlot slot, int light,
			HumanoidRenderState state, CallbackInfo ci) {
		ArmorTint.hurt = state.hasRedOverlay;
	}

	@Inject(method = "renderArmorPiece", at = @At("RETURN"))
	private void swift$end(PoseStack pose, SubmitNodeCollector out, ItemStack stack, EquipmentSlot slot, int light,
			HumanoidRenderState state, CallbackInfo ci) {
		ArmorTint.hurt = false;
	}
}
