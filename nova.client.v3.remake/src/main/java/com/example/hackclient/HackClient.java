package com.example.hackclient;

import com.example.hackclient.config.Config;
import com.example.hackclient.gui.ClickGui;
import com.example.hackclient.gui.Hud;
import com.example.hackclient.module.Module;
import com.example.hackclient.module.ModuleManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class HackClient implements ClientModInitializer {
	public static final String NAME = "nova.client.v3.remake";

	/** false = Visual mode (HUD/Render only), true = Hack mode (everything). */
	public static boolean hackMode = false;

	public static KeyBinding modeKey;   // "="
	public static KeyBinding guiKey;    // Right Shift

	@Override
	public void onInitializeClient() {
		modeKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
			"key.nova.mode", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_EQUAL, "category.nova"));
		guiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
			"key.nova.gui", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "category.nova"));

		ModuleManager.init();
		Config.load();

		ClientTickEvents.END_CLIENT_TICK.register(HackClient::tick);
		HudRenderCallback.EVENT.register(Hud::render);
		ClientLifecycleEvents.CLIENT_STOPPING.register(c -> Config.save());
	}

	private static void tick(MinecraftClient mc) {
		while (modeKey.wasPressed()) {
			if (mc.player != null) setMode(mc, !hackMode);
		}
		while (guiKey.wasPressed()) {
			if (mc.currentScreen == null) mc.setScreen(new ClickGui());
		}

		if (mc.player == null || mc.world == null) return;
		if (mc.currentScreen == null) handleBinds(mc);
		ModuleManager.tick();
	}

	private static void setMode(MinecraftClient mc, boolean hack) {
		ModuleManager.setHackMode(hack);
		mc.player.sendMessage(Text.literal("\u00a7b[" + NAME + "] \u00a7fMode: "
			+ (hack ? "\u00a7cHACK" : "\u00a7aVISUAL")), true);
		Config.save();
	}

	private static void handleBinds(MinecraftClient mc) {
		long window = mc.getWindow().getHandle();
		for (Module m : ModuleManager.modules) {
			if (m.key <= 0) continue;
			boolean down = InputUtil.isKeyPressed(window, m.key);
			if (down && !m.keyDown && (hackMode || m.category.visual)) m.toggle();
			m.keyDown = down;
		}
	}
}
