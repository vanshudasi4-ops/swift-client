package swift.client.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import swift.client.Modules;

@Mixin(ScreenEffectRenderer.class)
public class FireMixin {
	@Inject(method = "renderFire", at = @At("HEAD"))
	private static void swift$lower(PoseStack poseStack, MultiBufferSource buffers, TextureAtlasSprite sprite, CallbackInfo ci) {
		poseStack.pushPose();
		if (Modules.on("fire")) poseStack.translate(0, -Modules.of("fire").get("lower"), 0);
	}

	@Inject(method = "renderFire", at = @At("RETURN"))
	private static void swift$restore(PoseStack poseStack, MultiBufferSource buffers, TextureAtlasSprite sprite, CallbackInfo ci) {
		poseStack.popPose();
	}
}
