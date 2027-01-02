package swift.client;

import static swift.client.Shapes.hsv;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.lwjgl.glfw.GLFW;

/** Pick wings, pets and auras from tiles, with your player on the right. */
public class CosmeticsScreen extends Screen {
	private static final int W = 420, H = 232, TILE_W = 48, TILE_H = 52, COLUMNS = 5;
	private static final String[] TABS = {"Wings", "Pets", "Auras"};
	private static final String[] SWITCH = {"wings", "pet", "aura"};
	private static final String[] CHOICE = {"wingStyle", "petType", "auraStyle"};
	private static final Item[] ICONS = {Items.ELYTRA, Items.BONE, Items.NETHER_STAR};

	private final Screen parent;
	private int tab;
	private String query = "";
	/** How far the preview player is turned; 180 faces you. */
	private float turn = 25;
	private boolean turning;
	private Setting dragging;

	public CosmeticsScreen(Screen parent) {
		super(Component.literal("Cosmetics"));
		this.parent = parent;
	}

	public void tab(int index) {
		tab = index;
		query = "";
	}

	private static Module module() {
		return Modules.of("cosmetics");
	}

	private float scale() { return Math.min(1.35F, Math.min((width - 8F) / W, (height - 8F) / H)); }
	private int left() { return (width - W) / 2; }
	private int top() { return (height - H) / 2; }
	private double local(double v, int size) { return (v - size / 2.0) / scale() + size / 2.0; }
	private int screen(int v, int size) { return (int) ((v - size / 2F) * scale() + size / 2F); }

	private static Setting setting(String key) {
		for (Setting s : module().settings) if (s.key().equals(key)) return s;
		return null;
	}

	/** Tile indexes that match the search. */
	private List<Integer> shown() {
		String[] names = setting(CHOICE[tab]).choices();
		List<Integer> out = new ArrayList<>();
		for (int i = 0; i < names.length; i++) if (names[i].toLowerCase().contains(query.toLowerCase())) out.add(i);
		return out;
	}

	/** The sliders under the tiles. */
	private List<Setting> options() {
		List<String> keys = new ArrayList<>();
		int type = (int) module().get("petType");
		if (tab == 0) keys.addAll(List.of("wingHue", "wingSat", "wingScale"));
		else if (tab == 2) keys.addAll(List.of("auraHue", "auraDensity", "auraRadius"));
		else {
			if (type == 2 || type == 3) keys.add("collarHue");
			if (type == 8 || type == 9) keys.add("petHue");
			keys.add("petScale");
			if (module().get("petPlace") == 0) keys.add("petDistance");
		}
		return keys.stream().map(CosmeticsScreen::setting).toList();
	}

	/** Buttons for the pet's variant and where it stays. */
	private List<Setting> chips() {
		if (tab != 1) return List.of();
		List<Setting> out = new ArrayList<>();
		Setting variant = setting("var_" + (int) module().get("petType"));
		if (variant != null) out.add(variant);
		out.add(setting("petPlace"));
		return out;
	}

	@Override
	public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
		if (minecraft.level == null) MainMenu.background(g, width, height, 1);
		if (Modules.on("guiblur")) g.blurBeforeThisStratum();
		g.fill(0, 0, width, height, 0x80000000);
	}

	private int tileX(int i) { return left() + 36 + (i % COLUMNS) * (TILE_W + 5); }
	private int tileY(int i) { return top() + 26 + (i / COLUMNS) * (TILE_H + 5); }
	private int chipY() { return top() + 145; }
	private int optionY(int row) { return top() + 165 + row * 15; }

	@Override
	public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
		double mx = local(mouseX, width), my = local(mouseY, height);
		int x = left(), y = top();
		float zoom = scale();
		g.pose().pushMatrix();
		g.pose().translate(width / 2F, height / 2F);
		g.pose().scale(zoom, zoom);
		g.pose().translate(-width / 2F, -height / 2F);

		Theme.box(g, x - 1, y - 1, W + 2, H + 2, 11, Theme.ACCENT, 0.45F);
		Theme.box(g, x, y, W, H, 10, Theme.BLACK, 0.96F);
		Theme.box(g, x + 4, y + 4, 26, H - 8, 8, Theme.SIDE, 1);
		for (int i = 0; i < 3; i++) {
			int by = y + 8 + i * 25;
			Theme.sideButton(g, ICONS[i], x + 6, by, tab == i, Theme.over(mx, my, x + 6, by, 22, 22), 1);
			// A dot marks what you are wearing
			if (module().on() && module().flag(SWITCH[i])) Theme.box(g, x + 23, by, 5, 5, 2, 0xC9A7FF, 1);
		}
		Theme.sideButton(g, Items.COMPARATOR, x + 6, y + H - 52, false, Theme.over(mx, my, x + 6, y + H - 52, 22, 22), 1);
		Theme.sideButton(g, Items.ARROW, x + 6, y + H - 27, false, Theme.over(mx, my, x + 6, y + H - 27, 22, 22), 1);

		Theme.search(g, x + 36, y + 6, 260, query, 1);
		boolean wearing = module().on() && module().flag(SWITCH[tab]);
		int chosen = (int) module().get(CHOICE[tab]);
		String[] names = setting(CHOICE[tab]).choices();
		List<Integer> list = shown();
		for (int i = 0; i < list.size(); i++) {
			int item = list.get(i), tx = tileX(i), ty = tileY(i);
			boolean active = wearing && item == chosen, hover = Theme.over(mx, my, tx, ty, TILE_W, TILE_H);
			Theme.card(g, tx, ty, TILE_W, TILE_H, active, hover, 1);
			picture(g, item, tx + 4, ty + 4, TILE_W - 8, TILE_H - 18);
			String name = Theme.fit(names[item], TILE_W - 4);
			Ui.center(g, name, tx + TILE_W / 2, ty + TILE_H - 11, Ui.argb(1, active ? Ui.WHITE : Theme.DIM));
		}

		int cx = x + 36;
		for (Setting s : chips()) {
			String label = s.choices()[Math.min((int) module().get(s.key()), s.choices().length - 1)];
			int w = Ui.width(s.label() + ": " + label) + 14;
			Theme.button(g, cx, chipY(), w, s.label() + ": " + label, false, Theme.over(mx, my, cx, chipY(), w, 16), 1);
			cx += w + 5;
		}
		int row = 0;
		for (Setting s : options()) {
			int ry = optionY(row++);
			float v = module().get(s.key()), t = (v - s.min()) / (s.max() - s.min());
			Ui.draw(g, s.label(), x + 36, ry + 2, Ui.argb(1, Ui.WHITE), false);
			if (s.isHue()) {
				for (int i = 0; i < 130; i++) g.fill(x + 136 + i, ry + 4, x + 137 + i, ry + 9, Ui.argb(1, java.awt.Color.HSBtoRGB(i / 129F, 0.85F, 1)));
			} else {
				g.fill(x + 136, ry + 5, x + 266, ry + 8, 0xFF3A3248);
				g.fill(x + 136, ry + 5, x + 136 + (int) (130 * t), ry + 8, Ui.argb(1, Theme.ACCENT));
				Ui.draw(g, String.format("%.2f", v), x + 274, ry + 2, Ui.argb(1, Theme.DIM), false);
			}
			Ui.round(g, x + 133 + (int) (130 * t), ry + 2, 7, 9, 3, 0xFFFFFFFF);
		}

		Theme.box(g, x + 304, y + 6, 110, H - 12, 8, Theme.SIDE, 1);
		Ui.center(g, minecraft.player == null ? "Join a world to preview" : "Drag to turn", x + 359, y + H - 30, Ui.argb(1, Theme.DIM));
		Ui.center(g, Theme.fit(wearing ? names[chosen] : "None", 100), x + 359, y + H - 18, Ui.argb(1, Ui.WHITE));
		g.pose().popMatrix();
		player(g);
	}

	/** Drawn outside the scaled pose, in real screen coordinates. */
	private void player(GuiGraphics g) {
		if (minecraft.player == null) return;
		LivingEntity entity = minecraft.player;
		@SuppressWarnings("unchecked")
		EntityRenderer<LivingEntity, ?> renderer = (EntityRenderer<LivingEntity, ?>) minecraft.getEntityRenderDispatcher().getRenderer(entity);
		EntityRenderState state = renderer.createRenderState(entity, 1);
		state.lightCoords = 15728880;
		state.shadowPieces.clear();
		state.outlineColor = 0;
		if (state instanceof LivingEntityRenderState living) {
			living.bodyRot = turn;
			living.yRot = 0;
			living.xRot = 0;
			living.boundingBoxWidth /= living.scale;
			living.boundingBoxHeight /= living.scale;
			living.scale = 1;
		}
		int x0 = screen(left() + 306, width), x1 = screen(left() + 412, width);
		int y0 = screen(top() + 10, height), y1 = screen(top() + H - 34, height);
		g.submitEntityRenderState(state, 50 * scale(), new Vector3f(0, 0.98F, 0), new Quaternionf().rotateZ((float) Math.PI),
				null, x0, y0, x1, y1);
	}

	private void picture(GuiGraphics g, int item, int x, int y, int w, int h) {
		Module m = module();
		float age = (System.currentTimeMillis() % 1000000) / 50F;
		switch (tab) {
			case 0 -> Preview.draw(g, x, y, w, h, 0, (b, p) -> {
				int color = hsv(m.get("wingHue"), m.get("wingSat"));
				Cosmetics.wing(b, p, item, -1, color, 0);
				Cosmetics.wing(b, p, item, 1, color, 0);
			});
			case 1 -> Preview.draw(g, x, y, w, h, -0.6F,
					(b, p) -> Pets.model(b, p, item, Pets.variant(m, item), m, Pets.Mood.STAND, 1));
			default -> Preview.draw(g, x, y, w, h, 0.3F,
					(b, p) -> Cosmetics.auraShape(b, p, item, hsv(m.get("auraHue"), 0.65F), 0.8F, 0.6F, age));
		}
	}

	private void slide(Setting s, double mx) {
		float t = (float) Math.max(0, Math.min(1, (mx - (left() + 136)) / 130));
		module().set(s.key(), Math.round((s.min() + t * (s.max() - s.min())) / s.step()) * s.step());
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		if (event.button() != 0) return false;
		double mx = local(event.x(), width), my = local(event.y(), height);
		int x = left(), y = top();
		for (int i = 0; i < 3; i++) {
			if (Theme.over(mx, my, x + 6, y + 8 + i * 25, 22, 22)) {
				tab(i);
				return true;
			}
		}
		if (Theme.over(mx, my, x + 6, y + H - 27, 22, 22)) {
			onClose();
			return true;
		}
		if (Theme.over(mx, my, x + 6, y + H - 52, 22, 22)) {
			// Turn the whole module on or off
			Modules.toggle("cosmetics");
			return true;
		}
		List<Integer> list = shown();
		for (int i = 0; i < list.size(); i++) {
			if (!Theme.over(mx, my, tileX(i), tileY(i), TILE_W, TILE_H)) continue;
			int item = list.get(i);
			boolean again = module().on() && module().flag(SWITCH[tab]) && (int) module().get(CHOICE[tab]) == item;
			module().set(CHOICE[tab], item);
			module().set(SWITCH[tab], again ? 0 : 1);
			if (!again && !module().on()) Modules.toggle("cosmetics");
			SwiftClient.config.save();
			return true;
		}
		int cx = x + 36;
		for (Setting s : chips()) {
			String label = s.choices()[Math.min((int) module().get(s.key()), s.choices().length - 1)];
			int w = Ui.width(s.label() + ": " + label) + 14;
			if (Theme.over(mx, my, cx, chipY(), w, 16)) {
				module().set(s.key(), ((int) module().get(s.key()) + 1) % s.choices().length);
				SwiftClient.config.save();
				return true;
			}
			cx += w + 5;
		}
		int row = 0;
		for (Setting s : options()) {
			if (Theme.over(mx, my, x + 132, optionY(row++), 140, 13)) {
				dragging = s;
				slide(s, mx);
				return true;
			}
		}
		turning = Theme.over(mx, my, x + 304, y + 6, 110, H - 12);
		return true;
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
		if (dragging != null) slide(dragging, local(event.x(), width));
		else if (turning) turn -= (float) dragX * 3;
		return true;
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent event) {
		dragging = null;
		turning = false;
		SwiftClient.config.save();
		return true;
	}

	@Override
	public boolean charTyped(CharacterEvent event) {
		if (query.length() < 18) query += event.codepointAsString();
		return true;
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (event.key() == GLFW.GLFW_KEY_BACKSPACE && !query.isEmpty()) {
			query = query.substring(0, query.length() - 1);
			return true;
		}
		if (event.key() == GLFW.GLFW_KEY_ESCAPE || SwiftClient.menuKey.matches(event)) {
			onClose();
			return true;
		}
		return false;
	}

	@Override
	public void onClose() {
		SwiftClient.config.save();
		minecraft.setScreen(parent);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
