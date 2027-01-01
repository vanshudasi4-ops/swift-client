package swift.client.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.state.BlockOutlineRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import swift.client.BlockOverlay;

@Mixin(LevelRenderer.class)
public class BlockOutlineMixin {
	@ModifyVariable(method = "renderHitOutline", at = @At("HEAD"), argsOnly = true)
	private int swift$color(int color) {
		return BlockOverlay.color(color);
	}

	@ModifyVariable(method = "renderHitOutline", at = @At("HEAD"), argsOnly = true)
	private float swift$width(float width) {
		return BlockOverlay.width(width);
	}

	@Inject(method = "renderHitOutline", at = @At("TAIL"))
	private void swift$fill(PoseStack pose, VertexConsumer lines, double x, double y, double z, BlockOutlineRenderState state,
			int color, float width, CallbackInfo ci) {
		BlockOverlay.fill(pose, x, y, z, state);
	}
}
