package swift.client.mixin;

import net.minecraft.client.Options;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import swift.client.Fullbright;

@Mixin(Options.class)
public class OptionsMixin {
	@Inject(method = "save", at = @At("TAIL"))
	private void swift$keepGamma(CallbackInfo ci) {
		Fullbright.writeOption();
	}
}
