package swift.client;

import java.util.Comparator;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.numbers.StyledFormat;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.PlayerScoreEntry;
import net.minecraft.world.scores.PlayerTeam;

/** The sidebar scoreboard redrawn as a movable Swift panel. */
class Scoreboard {
	private record Line(Component name, Component score) {}

	static void draw(GuiGraphics g, Module m, boolean editing) {
		Minecraft mc = Minecraft.getInstance();
		var board = mc.level.getScoreboard();
		Objective objective = null;
		PlayerTeam team = board.getPlayersTeam(mc.player.getScoreboardName());
		if (team != null) {
			DisplaySlot slot = DisplaySlot.teamColorToSlot(team.getColor());
			if (slot != null) objective = board.getDisplayObjective(slot);
		}
		if (objective == null) objective = board.getDisplayObjective(DisplaySlot.SIDEBAR);
		if (objective == null && !editing) {
			m.width = m.height = 0;
			return;
		}
		Component title = objective == null ? Component.literal("Scoreboard") : objective.getDisplayName();
		List<Line> lines = List.of();
		if (objective != null) {
			var format = objective.numberFormatOrDefault(StyledFormat.SIDEBAR_DEFAULT);
			boolean numbers = m.flag("numbers");
			lines = board.listPlayerScores(objective).stream()
					.filter(e -> !e.isHidden())
					.sorted(Comparator.comparingInt(PlayerScoreEntry::value).reversed().thenComparing(PlayerScoreEntry::owner, String.CASE_INSENSITIVE_ORDER))
					.limit(15)
					.map(e -> new Line(PlayerTeam.formatNameForTeam(board.getPlayersTeam(e.owner()), e.ownerName()),
							numbers ? e.formatValue(format) : Component.empty()))
					.toList();
		}
		int width = mc.font.width(title) + 12;
		for (Line line : lines) width = Math.max(width, mc.font.width(line.name()) + mc.font.width(line.score()) + 18);
		int height = 17 + lines.size() * 10;
		// Stay on screen however long the server's lines are
		int over = Hud.position(m)[0] + (int) (width * m.get("scale")) - (g.guiWidth() - 2);
		if (over > 0) g.pose().translate(-over / m.get("scale"), 0);
		Ui.panel(g, 0, 0, width, height, (int) m.get("radius"), m.get("opacity"), Ui.DARK, m.flag("border"), Ui.PURPLE);
		g.drawString(mc.font, title, (width - mc.font.width(title)) / 2, 4, 0xFF000000 | m.color(0), m.flag("shadow"));
		int y = 15;
		for (Line line : lines) {
			g.drawString(mc.font, line.name(), 6, y, 0xFFFFFFFF, m.flag("shadow"));
			g.drawString(mc.font, line.score(), width - 6 - mc.font.width(line.score()), y, 0xFFFFFFFF, m.flag("shadow"));
			y += 10;
		}
		m.width = width;
		m.height = height;
	}
}
