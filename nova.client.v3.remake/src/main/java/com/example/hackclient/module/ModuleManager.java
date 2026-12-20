package com.example.hackclient.module;

import com.example.hackclient.HackClient;
import com.example.hackclient.gui.Hud;
import com.example.hackclient.gui.Theme;
import com.example.hackclient.modules.*;

import java.util.*;

public final class ModuleManager {
	public static final List<Module> modules = new ArrayList<>();
	private static final Map<String, Module> byName = new HashMap<>();

	private static void add(Module m) {
		modules.add(m);
		byName.put(m.name, m);
	}

	public static void init() {
		// Combat
		add(new CombatModules.KillAura());
		add(new CombatModules.TriggerBot());
		add(new CombatModules.AimAssist());
		add(new CombatModules.AutoTotem());
		add(new CombatModules.Velocity());
		add(new MoreModules.AutoClicker());
		add(new MoreModules.AutoArmor());
		// Movement
		add(new MovementModules.Sprint());
		add(new MovementModules.Fly());
		add(new MovementModules.Speed());
		add(new MovementModules.BHop());
		add(new MovementModules.Step());
		add(new MovementModules.NoFall());
		add(new MovementModules.Spider());
		add(new MovementModules.Glide());
		add(new MovementModules.AutoWalk());
		add(new MoreModules.Jesus());
		add(new MoreModules.HighJump());
		add(new MoreModules.Sneak());
		add(new MoreModules.AutoJump());
		add(new MoreModules.Jetpack());
		// Player
		add(new PlayerModules.FastPlace());
		add(new PlayerModules.FastBreak());
		add(new PlayerModules.AutoRespawn());
		add(new PlayerModules.AutoEat());
		add(new MoreModules.AutoTool());
		add(new MoreModules.ChestStealer());
		add(new MoreModules.NoJumpDelay());
		// World
		add(new WorldModules.Scaffold());
		add(new WorldModules.Nuker());
		add(new MoreModules.AutoMine());
		// Misc
		add(new MiscModules.AntiAFK());
		add(new MoreModules.AutoLog());
		add(new MoreModules.Twerk());
		add(new MoreModules.Spin());
		// Render
		add(new RenderModules.Fullbright());
		add(new RenderModules.ESP());
		add(new RenderModules.TimeChanger());
		add(new RenderModules.Zoom());
		add(new MoreModules.NoWeather());
		add(new MoreModules.NoBob());
		add(new MoreModules.FovChanger());
		// HUD
		add(new Hud());
		add(new Theme());
	}

	public static boolean ready() { return !modules.isEmpty(); }

	public static Module get(String name) { return byName.get(name); }

	public static boolean isActive(String name) {
		Module m = byName.get(name);
		return m != null && m.isActive();
	}

	public static List<Module> byCategory(Category c) {
		List<Module> out = new ArrayList<>();
		for (Module m : modules) if (m.category == c) out.add(m);
		return out;
	}

	public static void tick() {
		for (Module m : modules) if (m.isActive()) m.onTick();
	}

	/** Switching modes runs onEnable/onDisable for every enabled non-visual module so nothing leaks. */
	public static void setHackMode(boolean v) {
		if (HackClient.hackMode == v) return;
		if (!v) {
			for (Module m : modules) if (m.enabled && !m.category.visual) m.onDisable();
			HackClient.hackMode = false;
		} else {
			HackClient.hackMode = true;
			for (Module m : modules) if (m.enabled && !m.category.visual) m.onEnable();
		}
	}
}
