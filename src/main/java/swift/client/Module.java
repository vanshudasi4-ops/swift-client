package swift.client;

import java.util.ArrayList;
import java.util.List;

public class Module {
	public final String id, name;
	public final boolean hud, colored, defaultOn;
	public final List<Setting> settings = new ArrayList<>();
	/** Default HUD position. */
	int x, y;
	/** Size of the HUD element at scale 1, as last drawn. */
	int width, height;

	private Module(String id, String name, boolean hud, boolean colored, boolean defaultOn) {
		this.id = id;
		this.name = name;
		this.hud = hud;
		this.colored = colored;
		this.defaultOn = defaultOn;
	}

	Module with(Setting... extra) {
		settings.addAll(List.of(extra));
		return this;
	}

	public boolean on() {
		return SwiftClient.config.enabled.getOrDefault(id, defaultOn);
	}

	public float get(String key) {
		Float stored = SwiftClient.config.values.computeIfAbsent(id, k -> new java.util.HashMap<>()).get(key);
		if (stored != null) return stored;
		for (Setting s : settings) if (s.key().equals(key)) return s.def();
		return 0;
	}

	public boolean flag(String key) {
		return get(key) > 0.5F;
	}

	public void set(String key, float value) {
		SwiftClient.config.values.computeIfAbsent(id, k -> new java.util.HashMap<>()).put(key, value);
	}

	/** The chosen color as 0xRRGGBB, cycling through the rainbow in chroma mode. */
	public int color(float offset) {
		float hue = flag("chroma") ? (System.currentTimeMillis() % 4000) / 4000F + offset : get("hue");
		return java.awt.Color.HSBtoRGB(hue, get("sat"), get("val")) & 0xFFFFFF;
	}

	private static Setting[] colorSettings(float hue, float sat) {
		return new Setting[] {Setting.slider("hue", "Hue", 0, 1, 0.01F, hue), Setting.slider("sat", "Color strength", 0, 1, 0.01F, sat),
				Setting.slider("val", "Color brightness", 0, 1, 0.01F, 1), Setting.toggle("chroma", "Chroma wave", false)};
	}

	static Module plain(String id, String name, boolean on) {
		return new Module(id, name, false, false, on);
	}

	static Module colored(String id, String name, boolean on, float hue, float sat) {
		return new Module(id, name, false, true, on).with(colorSettings(hue, sat));
	}

	static Module hud(String id, String name, boolean on, int x, int y) {
		Module m = new Module(id, name, true, true, on).with(colorSettings(0.73F, 0));
		m.with(Setting.slider("opacity", "Background opacity", 0, 1, 0.05F, 0.55F), Setting.slider("radius", "Corner radius", 0, 8, 1, 4),
				Setting.toggle("border", "Glow border", true), Setting.slider("scale", "Size", 0.5F, 2, 0.05F, 1),
				Setting.toggle("shadow", "Text shadow", true));
		m.x = x;
		m.y = y;
		return m;
	}
}
