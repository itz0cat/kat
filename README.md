# Kat

**Kat** is a pure-Java, client-side quality-of-life (QoL) Fabric mod for **Minecraft 1.21.11**, built for both **Windows** and **PojavLauncher (Android/iOS)** with zero native libraries, no cheats, and touch-friendly vanilla screens.

## Features

- **70 working QoL modules** across HUD, Movement, Inventory, Combat QoL, Chat, World, and Utility — see [MODULES.md](MODULES.md) for the full list and verification steps.
- **Touch & keyboard friendly UI**: Large buttons (`20px+` tall), drag-to-scroll lists, draggable HUD editor with grid snap and scale controls, and tap alternatives for keyboard actions.
- **Built-in Minecraft toasts**: Uses native `ToastManager` / `SystemToast` and a custom Emerald `PaymentToast` (enabled by default).
- **Per-server profiles & autosave**: Safely persists settings in `config/kat/kat.json` and profiles in `config/kat/profiles/`.
- **Error-isolated modules**: If a module ever throws, only that module disables itself safely without crashing the game.

## Installation

### Windows (Fabric)
1. Install **Fabric Loader** for Minecraft **1.21.11**.
2. Download **Fabric API** for Minecraft **1.21.11** and place it in your `.minecraft/mods/` folder.
3. Download `kat-<version>-mc1.21.11.jar` from [Releases](../../releases) and place it in `.minecraft/mods/`.
4. Launch Minecraft 1.21.11 with the Fabric profile.

### PojavLauncher (Android / iOS)
1. In PojavLauncher, install/create a **Fabric 1.21.11** profile and select **Java 21** as the runtime.
2. Download **Fabric API** for **1.21.11** and `kat-<version>-mc1.21.11.jar` from [Releases](../../releases).
3. Copy both `.jar` files into PojavLauncher's `mods/` folder (`Android/data/net.kdt.pojavlaunch/files/.minecraft/mods/` on Android, or via Pojav's Files app on iOS).
4. Launch the Fabric 1.21.11 profile.

## Opening Kat

You can open Kat in three ways (keyboard optional):
1. **Menu Button**: Tap/click the **Kat** button in the top-right corner of the Title Screen or Pause Menu.
2. **Chat Command**: Type `/kat` in chat (`/kat hud` opens the HUD Editor directly; `/kat testpayment 2000 Steve` previews Payment Toast).
3. **Keybind**: Press **Right Shift** (configurable in Controls or Kat settings).

## Building from Source

Requires **Java 21**:

```bash
./gradlew build
```

The single remapped mod jar is output to:

```text
build/libs/kat-<version>-mc1.21.11.jar
```

## License

MIT — see [LICENSE](LICENSE).
