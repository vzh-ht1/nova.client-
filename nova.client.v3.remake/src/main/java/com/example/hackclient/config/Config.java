package com.example.hackclient.config;

import com.example.hackclient.HackClient;
import com.example.hackclient.module.Module;
import com.example.hackclient.module.ModuleManager;
import com.example.hackclient.setting.Setting;
import com.google.gson.*;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class Config {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

	private static Path path() {
		return FabricLoader.getInstance().getConfigDir().resolve("nova_client_v3_remake.json");
	}

	public static void save() {
		JsonObject root = new JsonObject();
		root.addProperty("hackMode", HackClient.hackMode);
		JsonObject mods = new JsonObject();
		for (Module m : ModuleManager.modules) {
			JsonObject o = new JsonObject();
			o.addProperty("enabled", m.enabled);
			o.addProperty("key", m.key);
			JsonObject s = new JsonObject();
			for (Setting st : m.settings) s.add(st.name, st.save());
			o.add("settings", s);
			mods.add(m.name, o);
		}
		root.add("modules", mods);
		try {
			Files.writeString(path(), GSON.toJson(root));
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	public static void load() {
		Path p = path();
		if (!Files.exists(p)) return;
		try {
			JsonObject root = JsonParser.parseString(Files.readString(p)).getAsJsonObject();
			if (root.has("hackMode")) HackClient.hackMode = root.get("hackMode").getAsBoolean();
			JsonObject mods = root.getAsJsonObject("modules");
			if (mods == null) return;
			for (Module m : ModuleManager.modules) {
				if (!mods.has(m.name)) continue;
				JsonObject o = mods.getAsJsonObject(m.name);
				if (o.has("enabled")) m.enabled = o.get("enabled").getAsBoolean();
				if (o.has("key")) m.key = o.get("key").getAsInt();
				JsonObject s = o.getAsJsonObject("settings");
				if (s == null) continue;
				for (Setting st : m.settings) if (s.has(st.name)) st.load(s.get(st.name));
			}
		} catch (Exception e) {
			System.err.println("[nova.client.v3.remake] Failed to read config, using defaults: " + e);
		}
	}
}
