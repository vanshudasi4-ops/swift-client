package swift.client.mixin;

import com.mojang.blaze3d.resource.CrossFrameResourcePool;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LevelTargetBundle;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import swift.client.SwiftClient;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
	@Shadow @Final private CrossFrameResourcePool resourcePool;

	@Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
	private void swift$fov(Camera camera, float tickDelta, boolean changingFov, CallbackInfoReturnable<Float> cir) {
		if (changingFov) cir.setReturnValue(cir.getReturnValueF() * SwiftClient.fovScale());
	}

	// Runs after the world is drawn and before the HUD, so text stays sharp
	@Inject(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/LevelRenderer;doEntityOutline()V"))
	private void swift$motionBlur(DeltaTracker tracker, boolean tick, CallbackInfo ci) {
		Identifier id = SwiftClient.blurEffect();
		if (id == null) return;
		Minecraft mc = Minecraft.getInstance();
		PostChain chain = mc.getShaderManager().getPostChain(id, LevelTargetBundle.MAIN_TARGETS);
		if (chain != null) chain.process(mc.getMainRenderTarget(), resourcePool);
	}
}
