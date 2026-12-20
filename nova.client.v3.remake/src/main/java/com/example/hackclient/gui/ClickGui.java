package com.example.hackclient.gui;

import com.example.hackclient.HackClient;
import com.example.hackclient.config.Config;
import com.example.hackclient.module.Category;
import com.example.hackclient.module.Module;
import com.example.hackclient.module.ModuleManager;
import com.example.hackclient.setting.Setting;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.*;

/**
 * Left click: toggle module | Right click: expand settings | Middle click: set keybind
 * (Esc/Backspace clears it). Drag headers to move panels, right click a header to collapse.
 * Right Shift closes the GUI.
 */
public class ClickGui extends Screen {
	private static final int W = 112, HH = 16, MH = 14, SH = 12;
	private static final Map<Category, int[]> POS = new EnumMap<>(Category.class);
	private static final Set<Category> CLOSED = EnumSet.noneOf(Category.class);

	private enum Kind { HEADER, MODULE, SETTING }

	private record Row(int x, int y, int w, int h, Kind kind, Category cat, Module m, Setting s) {}

	private final List<Row> rows = new ArrayList<>();
	private Category dragPanel;
	private int dragDX, dragDY;
	private Row dragSlider;
	private Module binding;

	public ClickGui() { super(Text.literal("ClickGUI")); }

	@Override public boolean shouldPause() { return false; }

	private static boolean in(Row r, double mx, double my) {
		return mx >= r.x && mx < r.x + r.w && my >= r.y && my < r.y + r.h;
	}

	@Override
	public void render(DrawContext ctx, int mx, int my, float delta) {
		rows.clear();
		TextRenderer tr = textRenderer;
		double op = Theme.opacity.value;
		int amethyst = Theme.accent(0);

		ctx.fill(0, 0, width, height, 0x88000000);
		ctx.drawTextWithShadow(tr, "nova.client.v3.remake", 6, 3, amethyst);

		for (Category cat : Category.values()) {
			if (!HackClient.hackMode && !cat.visual) continue;
			int[] p = POS.computeIfAbsent(cat, c -> new int[]{12 + c.ordinal() * (W + 8), 20});
			int x = p[0], y = p[1];

			Row head = new Row(x, y, W, HH, Kind.HEADER, cat, null, null);
			rows.add(head);
			ctx.fill(x, y, x + W, y + HH, Theme.darker(amethyst, 0.75f));
			ctx.fill(x, y + HH - 1, x + W, y + HH, amethyst);
			ctx.drawTextWithShadow(tr, cat.label, x + 5, y + 4, 0xFFFFFFFF);
			ctx.drawTextWithShadow(tr, CLOSED.contains(cat) ? "+" : "-", x + W - 10, y + 4, 0xFFFFFFFF);
			y += HH;
			if (CLOSED.contains(cat)) continue;

			int idx = 0;
			for (Module m : ModuleManager.byCategory(cat)) {
				Row r = new Row(x, y, W, MH, Kind.MODULE, cat, m, null);
				rows.add(r);
				boolean hov = in(r, mx, my);
				int bg;
				if (m.enabled) bg = Theme.withAlpha(Theme.accent(idx++), Math.min(1.0, op + 0.1)); // amethyst when enabled
				else bg = Theme.withAlpha(hov ? 0x2A2A2A : 0x141414, op);
				ctx.fill(x, y, x + W, y + MH, bg);
				if (m.enabled) ctx.fill(x, y, x + 2, y + MH, 0xFFFFFFFF);
				ctx.drawTextWithShadow(tr, m.name, x + 5, y + 3, m.enabled ? 0xFFFFFFFF : 0xFFB8B8B8);

				String bind = binding == m ? "..." : m.key > 0 ? "[" + keyName(m.key) + "]" : "";
				if (!bind.isEmpty()) ctx.drawTextWithShadow(tr, bind, x + W - 4 - tr.getWidth(bind), y + 3, 0xFF9A9A9A);
				y += MH;

				if (m.expanded) {
					for (Setting s : m.settings) {
						Row sr = new Row(x, y, W, SH, Kind.SETTING, cat, m, s);
						rows.add(sr);
						drawSetting(ctx, tr, sr, op, amethyst);
						y += SH;
					}
				}
			}
		}

		// tooltip + hint
		for (Row r : rows) {
			if (r.kind == Kind.MODULE && in(r, mx, my)) {
				int tw = tr.getWidth(r.m.description);
				ctx.fill(mx + 6, my + 6, mx + 12 + tw, my + 18, 0xEE000000);
				ctx.drawTextWithShadow(tr, r.m.description, mx + 9, my + 8, 0xFFFFFFFF);
				break;
			}
		}
		String hint = "LMB toggle  |  RMB settings  |  MMB keybind  |  \"=\" Visual/Hack mode  |  RShift close";
		ctx.drawCenteredTextWithShadow(tr, hint, width / 2, height - 12, 0xFFAAAAAA);
	}

	private void drawSetting(DrawContext ctx, TextRenderer tr, Row r, double op, int accent) {
		int bg = Theme.withAlpha(0x0B0B0B, op);
		ctx.fill(r.x, r.y, r.x + r.w, r.y + r.h, bg);
		Setting s = r.s;
		String text;
		if (s instanceof Setting.Bool b) {
			text = s.name;
			if (b.value) ctx.fill(r.x + r.w - 10, r.y + 3, r.x + r.w - 4, r.y + 9, accent);
			else ctx.fill(r.x + r.w - 10, r.y + 3, r.x + r.w - 4, r.y + 9, 0xFF333333);
		} else if (s instanceof Setting.Num n) {
			double frac = (n.value - n.min) / (n.max - n.min);
			ctx.fill(r.x, r.y, r.x + (int) (r.w * frac), r.y + r.h, Theme.withAlpha(accent, 0.75));
			text = s.name + ": " + n.display();
		} else {
			Setting.Mode md = (Setting.Mode) s;
			text = s.name + ": " + md.get();
		}
		ctx.drawTextWithShadow(tr, text, r.x + 8, r.y + 2, 0xFFE0E0E0);
	}

	private static String keyName(int key) {
		return InputUtil.fromKeyCode(key, 0).getLocalizedText().getString();
	}

	@Override
	public boolean mouseClicked(double mx, double my, int btn) {
		binding = null;
		for (int i = rows.size() - 1; i >= 0; i--) {
			Row r = rows.get(i);
			if (!in(r, mx, my)) continue;
			switch (r.kind) {
				case HEADER -> {
					if (btn == 0) { dragPanel = r.cat; dragDX = (int) mx - r.x; dragDY = (int) my - r.y; }
					else if (btn == 1) { if (!CLOSED.remove(r.cat)) CLOSED.add(r.cat); }
				}
				case MODULE -> {
					if (btn == 0) r.m.toggle();
					else if (btn == 1) r.m.expanded = !r.m.expanded;
					else if (btn == 2) binding = r.m;
				}
				case SETTING -> {
					if (r.s instanceof Setting.Bool b) b.value = !b.value;
					else if (r.s instanceof Setting.Mode md) md.cycle(btn == 1 ? -1 : 1);
					else if (r.s instanceof Setting.Num) { dragSlider = r; slide(mx); }
				}
			}
			return true;
		}
		return super.mouseClicked(mx, my, btn);
	}

	private void slide(double mx) {
		if (dragSlider == null || !(dragSlider.s instanceof Setting.Num n)) return;
		double frac = Math.max(0, Math.min(1, (mx - dragSlider.x) / dragSlider.w));
		n.set(n.min + frac * (n.max - n.min));
	}

	@Override
	public boolean mouseDragged(double mx, double my, int btn, double dx, double dy) {
		if (dragPanel != null) {
			POS.put(dragPanel, new int[]{(int) mx - dragDX, (int) my - dragDY});
			return true;
		}
		if (dragSlider != null) { slide(mx); return true; }
		return super.mouseDragged(mx, my, btn, dx, dy);
	}

	@Override
	public boolean mouseReleased(double mx, double my, int btn) {
		dragPanel = null;
		dragSlider = null;
		return super.mouseReleased(mx, my, btn);
	}

	@Override
	public boolean keyPressed(int key, int scan, int mods) {
		if (binding != null) {
			binding.key = (key == GLFW.GLFW_KEY_ESCAPE || key == GLFW.GLFW_KEY_BACKSPACE || key == GLFW.GLFW_KEY_DELETE) ? -1 : key;
			binding = null;
			return true;
		}
		if (key == GLFW.GLFW_KEY_RIGHT_SHIFT) { close(); return true; }
		return super.keyPressed(key, scan, mods);
	}

	@Override
	public void removed() {
		Config.save();
	}
}
