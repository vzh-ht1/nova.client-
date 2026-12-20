package com.example.hackclient.gui;

import com.example.hackclient.HackClient;
import com.example.hackclient.module.Category;
import com.example.hackclient.module.Module;
import com.example.hackclient.module.ModuleManager;
import com.example.hackclient.setting.Setting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class Hud extends Module {
	static Hud I;
	Setting.Bool watermark = bool("Watermark", true);
	Setting.Bool arrayList = bool("ArrayList", true);
	Setting.Bool coords = bool("Coordinates", true);
	Setting.Bool fps = bool("FPS", true);
	Setting.Bool speed = bool("Speed", true);
	Setting.Bool ping = bool("Ping", true);
	Setting.Bool direction = bool("Direction", true);
	Setting.Mode side = mode("List Side", "Right", "Left");

	public Hud() {
		super("HUD", "Watermark, module list and info", Category.HUD);
		enabled = true;
		I = this;
	}

	public static void render(DrawContext ctx, RenderTickCounter tc) {
		MinecraftClient mc = MinecraftClient.getInstance();
		if (I == null || !I.isActive() || mc.options.hudHidden || mc.player == null) return;
		TextRenderer tr = mc.textRenderer;

		int y = 4;
		if (I.watermark.value) {
			ctx.drawTextWithShadow(tr, "nova.client.v3.remake" + (HackClient.hackMode ? " \u00a7c[HACK]" : " \u00a7a[VISUAL]"),
				4, y, Theme.accent(0));
			y += 11;
		}
		if (I.coords.value) {
			ctx.drawTextWithShadow(tr, String.format("XYZ: %d %d %d", (int) mc.player.getX(), (int) mc.player.getY(), (int) mc.player.getZ()),
				4, y, 0xFFFFFFFF);
			y += 11;
		}
		if (I.fps.value) {
			ctx.drawTextWithShadow(tr, "FPS: " + mc.getCurrentFps(), 4, y, 0xFFFFFFFF);
			y += 11;
		}
		if (I.speed.value) {
			double bps = Math.hypot(mc.player.getX() - mc.player.prevX, mc.player.getZ() - mc.player.prevZ) * 20;
			ctx.drawTextWithShadow(tr, String.format("Speed: %.1f b/s", bps), 4, y, 0xFFFFFFFF);
			y += 11;
		}
		if (I.ping.value && mc.getNetworkHandler() != null) {
			var e = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
			if (e != null) {
				ctx.drawTextWithShadow(tr, "Ping: " + e.getLatency() + "ms", 4, y, 0xFFFFFFFF);
				y += 11;
			}
		}
		if (I.direction.value) {
			ctx.drawTextWithShadow(tr, "Facing: " + mc.player.getHorizontalFacing().asString(), 4, y, 0xFFFFFFFF);
			y += 11;
		}

		if (!I.arrayList.value) return;
		boolean right = I.side.is("Right");
		List<Module> act = new ArrayList<>();
		for (Module m : ModuleManager.modules) if (m.isActive() && m.category != Category.HUD) act.add(m);
		act.sort(Comparator.comparingInt((Module m) -> -tr.getWidth(label(m))));

		int ly = right ? 4 : Math.max(48, y + 4);
		int i = 0;
		for (Module m : act) {
			String t = label(m);
			int w = tr.getWidth(t);
			int x = right ? mc.getWindow().getScaledWidth() - w - 6 : 4;
			int acc = Theme.accent(i++);
			ctx.fill(right ? x - 2 : x - 2, ly - 1, right ? x + w + 2 : x + w + 2, ly + 10, 0x66000000);
			ctx.fill(right ? x + w + 2 : x - 4, ly - 1, right ? x + w + 4 : x - 2, ly + 10, acc);
			ctx.drawTextWithShadow(tr, t, x, ly + 1, acc);
			ly += 11;
		}
	}

	private static String label(Module m) {
		String info = m.info();
		return info == null ? m.name : m.name + " \u00a77" + info;
	}
}
