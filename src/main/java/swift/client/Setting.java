package swift.client;

/** One adjustable value of a module. Toggles are 0/1 and choices are an index. */
public record Setting(String key, String label, float min, float max, float step, float def, String[] choices) {
	static Setting slider(String key, String label, float min, float max, float step, float def) {
		return new Setting(key, label, min, max, step, def, null);
	}

	static Setting toggle(String key, String label, boolean def) {
		return new Setting(key, label, 0, 1, 1, def ? 1 : 0, new String[] {"Off", "On"});
	}

	static Setting choice(String key, String label, String... choices) {
		return new Setting(key, label, 0, choices.length - 1, 1, 0, choices);
	}

	/** A color picked on a rainbow bar. */
	static Setting hue(String key, String label, float def) {
		return new Setting(key, label, 0, 1, 0.01F, def, null);
	}

	/** A section title inside a settings panel. */
	static Setting header(String label) {
		return new Setting("header", label, 0, 0, 0, 0, null);
	}

	boolean isHeader() {
		return key.equals("header");
	}

	boolean isHue() {
		return key.endsWith("Hue");
	}
}
