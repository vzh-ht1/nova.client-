# nova.client.v3.remake (Fabric, Minecraft 1.21.4)

A modular client mod (44 modules) with two modes:

- **Visual mode** (default): only Render + HUD modules run.
- **Hack mode**: every module runs.

## Controls
| Key | Action |
| --- | --- |
| `=` | Toggle Visual / Hack mode |
| `Right Shift` | Open / close the module GUI |

Both are also rebindable in Minecraft's Controls menu.

### In the GUI
- Left click a module: toggle (enabled modules glow amethyst)
- Right click a module: show its settings. Sliders drag, bool settings click, mode settings click (right click cycles back)
- Middle click a module: set a keybind (Esc / Backspace / Delete clears it)
- Drag a panel header to move it. Right click a header to collapse it.
- The **ClickGUI** module (HUD panel) controls theme color (RGB, default amethyst #9966CC), rainbow and opacity.

Settings, keybinds, enabled state and mode are saved to `config/nova_client_v3_remake.json`.

## Install (get the jar into your game)
1. Install **JDK 21** (https://adoptium.net), **Fabric Loader** for 1.21.4 (https://fabricmc.net/use) and **Fabric API** (put its jar in `mods/`).
2. Double-click `build.bat` (Windows) or run `./build.sh` (Mac/Linux). First build downloads Minecraft + Fabric, takes a few minutes.
3. Copy `build/libs/nova.client.v3.remake-1.0.0.jar` (not the `-sources` one) into `.minecraft/mods/`.
4. Launch the Fabric 1.21.4 profile.

No JDK? Push this folder to a GitHub repo. The included workflow builds the jar and publishes it under the repo's **Releases** (right sidebar) as `nova.client.v3.remake-1.0.0.jar`. Download it and drop it in `.minecraft/mods`.

## Adding a module
Create a class extending `Module` (see `modules/`), add settings with `bool/num/mode`, override
`onEnable/onDisable/onTick`, then register it in `ModuleManager.init()`. The GUI, config and keybinds pick it up automatically.
