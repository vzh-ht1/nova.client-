package com.example.hackclient.module;

import com.example.hackclient.HackClient;
import com.example.hackclient.setting.Setting;
import net.minecraft.client.MinecraftClient;

import java.util.ArrayList;
import java.util.List;

public abstract class Module {
	protected final MinecraftClient mc = MinecraftClient.getInstance();

	public final String name, description;
	public final Category category;
	public final List<Setting> settings = new ArrayList<>();

	public boolean enabled;
	public int key = -1;
	public boolean keyDown;      // edge detection for keybinds
	public boolean expanded;     // GUI state

	protected Module(String name, String description, Category category) {
		this.name = name;
		this.description = description;
		this.category = category;
	}

	/** Enabled AND allowed in the current mode (Visual mode only runs visual categories). */
	public boolean isActive() {
		return enabled && (HackClient.hackMode || category.visual);
	}

	public void toggle() { setEnabled(!enabled); }

	public void setEnabled(boolean v) {
		if (enabled == v) return;
		boolean was = isActive();
		enabled = v;
		boolean now = isActive();
		if (!was && now) onEnable();
		else if (was && !now) onDisable();
	}

	public void onEnable() {}
	public void onDisable() {}
	public void onTick() {}
	public String info() { return null; }

	protected Setting.Bool bool(String n, boolean def) {
		Setting.Bool s = new Setting.Bool(n, def);
		settings.add(s);
		return s;
	}

	protected Setting.Num num(String n, double def, double min, double max, double step) {
		Setting.Num s = new Setting.Num(n, def, min, max, step);
		settings.add(s);
		return s;
	}

	/** First entry is the default. */
	protected Setting.Mode mode(String n, String... modes) {
		Setting.Mode s = new Setting.Mode(n, modes);
		settings.add(s);
		return s;
	}
}
