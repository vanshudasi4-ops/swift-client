package swift.client;

/** Carries the hit color over to armor, which vanilla leaves uncolored. */
public class ArmorTint {
	public static boolean hurt;

	public static int apply(int tint) {
		if (!hurt || !Modules.on("hitcolor") || !Modules.of("hitcolor").flag("armor")) return tint;
		int color = Modules.of("hitcolor").color(0), out = tint & 0xFF000000;
		for (int shift = 0; shift <= 16; shift += 8) {
			int wanted = 255 - (255 - (color >> shift & 255)) * 3 / 4;
			out |= (tint >> shift & 255) * wanted / 255 << shift;
		}
		return out;
	}
}
