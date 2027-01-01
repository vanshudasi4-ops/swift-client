package swift.client.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.util.StringDecomposer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import swift.client.SwiftClient;

@Mixin(StringDecomposer.class)
public class NickMixin {
	// Swaps your own name for the nickname in everything drawn on your screen
	@ModifyVariable(method = "iterateFormatted(Ljava/lang/String;ILnet/minecraft/network/chat/Style;Lnet/minecraft/network/chat/Style;Lnet/minecraft/util/FormattedCharSink;)Z",
			at = @At("HEAD"), argsOnly = true, ordinal = 0)
	private static String swift$nick(String text) {
		Minecraft mc = Minecraft.getInstance();
		if (SwiftClient.config == null || mc == null || !swift.client.Modules.on("nick")) return text;
		String name = mc.getUser().getName();
		return name.isEmpty() ? text : text.replace(name, SwiftClient.config.nick);
	}
}
