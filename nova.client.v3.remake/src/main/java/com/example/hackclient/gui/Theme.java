package com.example.hackclient.gui;

import com.example.hackclient.module.Category;
import com.example.hackclient.module.Module;
import com.example.hackclient.setting.Setting;

import java.awt.Color;

/** Holds the GUI theme settings (shown as the "ClickGUI" module). Default accent: amethyst #9966CC. */
public class Theme extends Module {
	public static Setting.Num red, green, blue, opacity;
	public static Setting.Bool rainbow;

	public Theme() {
		super("ClickGUI", "Theme colors for the GUI and HUD", Category.HUD);
		enabled = true;
		red = num("Red", 153, 0, 255, 1);       // amethyst
		green = num("Green", 102, 0, 255, 1);
		blue = num("Blue", 204, 0, 255, 1);
		rainbow = bool("Rainbow", false);
		opacity = num("Opacity", 0.85, 0.3, 1, 0.05);
	}

	/** Accent color (used for enabled modules, slider fills, headers, HUD list). */
	public static int accent(int offset) {
		if (rainbow.value) {
			float h = ((System.currentTimeMillis() / 20 + offset * 12L) % 360) / 360f;
			return Color.HSBtoRGB(h, 0.55f, 1f) | 0xFF000000;
		}
		return 0xFF000000 | (red.i() << 16) | (green.i() << 8) | blue.i();
	}

	public static int darker(int argb, float f) {
		int r = (int) (((argb >> 16) & 0xFF) * f), g = (int) (((argb >> 8) & 0xFF) * f), b = (int) ((argb & 0xFF) * f);
		return 0xFF000000 | (r << 16) | (g << 8) | b;
	}

	public static int withAlpha(int rgb, double a) {
		return ((int) (a * 255) << 24) | (rgb & 0xFFFFFF);
	}
}
