package swift.client.mixin;

import net.minecraft.client.renderer.debug.EntityHitboxDebugRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import swift.client.Modules;

@Mixin(EntityHitboxDebugRenderer.class)
public class HitboxMixin {
	@ModifyArg(method = "showHitboxes", at = @At(value = "INVOKE", target = "Lnet/minecraft/gizmos/GizmoStyle;stroke(I)Lnet/minecraft/gizmos/GizmoStyle;"))
	private int swift$color(int color) {
		return 0xFF000000 | Modules.of("hitbox").color(0);
	}
}
