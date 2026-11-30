# MASTER PROMPT: build "Kat", a Fabric QoL client for Minecraft 1.21.11

You are building a complete, working Minecraft client mod called **Kat**. You have about 6 hours. Work autonomously, do not stop to ask questions unless a hard blocker (like GitHub auth) appears. Follow this document literally.

---

## 0. NON-NEGOTIABLE RULES

1. **No dummy modules.** Every module must really work in-game. No empty `onTick()`, no `// TODO`, no toggles that do nothing, no modules that only print "enabled". If a module truly cannot be done safely, REMOVE it from the list and say so in `MODULES.md`. Do not fake it.
2. **QoL only. No cheats.** No killaura, fly, xray, reach, speed, scaffold, ESP through walls, auto-clicker, or anything that gives an unfair advantage. Servers must not ban this client. (Fullbright, Zoom, Freelook, Waypoints, HUDs are fine.)
3. **Client-side only.** Mod environment is `client`. Nothing may require the mod on the server.
4. **Works on Windows AND PojavLauncher (Android/iOS).**
   - Pure Java. No native libraries, no Swing/AWT/JavaFX, no ImGui, no extra LWJGL bindings.
   - GUI uses ONLY vanilla `Screen`, `ClickableWidget`, `DrawContext` and the vanilla text renderer.
   - Every action must be usable by touch: large buttons (min 20px tall at GUI scale 2), no hover-only or right-click-only features. A right-click/hover shortcut may exist but must have a tap equivalent.
   - Do not rely on a physical keyboard. Every module must be toggleable from the GUI.
5. **Never guess APIs.** Minecraft 1.21.11 and Fabric API change names often. Before writing code that touches an API, check the real names:
   - Fabric versions: https://fabricmc.net/develop (use the exact values shown there for 1.21.11)
   - Fabric API docs/source: https://github.com/FabricMC/fabric
   - If something fails to compile, read the compiler error, look at the actual Minecraft source (`./gradlew genSources`) and fix it properly.
6. **The build must be green at the end of every phase.** `./gradlew build` must succeed before you move to the next phase. Commit after each phase.
7. **Be honest.** Keep `MODULES.md` with a real status for each module (`DONE`, `DONE-untested-in-game`, `REMOVED:<reason>`). Never mark something DONE if it does not compile or is only partly implemented.

---

## 1. PROJECT IDENTITY

| Item | Value |
|---|---|
| Display name | `Kat` (just "Kat". Never "Kat Client", no suffix anywhere in UI, window title, jar, or README) |
| Mod id | `kat` |
| Package | `com.itz0cat.kat` |
| Author | `Itz0Cat` |
| Minecraft | **1.21.11** |
| Loader | Fabric Loader (latest stable that supports 1.21.11) |
| Fabric API | latest build for 1.21.11 |
| Build plugin | Fabric Loom (use the Loom version recommended on fabricmc.net/develop for 1.21.11, plugin id `fabric-loom`) |
| Mappings | Yarn for 1.21.11 (latest build). Use the same mapping set for the entire project |
| Java | 21 |
| Gradle | the wrapper version required by that Loom version |
| License | MIT |

Do not invent version numbers. Read them from fabricmc.net/develop or from the Fabric maven metadata, then pin them in `gradle.properties`.

### Jar naming (important)

The output must be **one single jar**:

```
build/libs/kat-<mod_version>-mc1.21.11.jar
```

Example: `kat-1.0.0-mc1.21.11.jar`

Setup in `build.gradle`:
- `base { archivesName = "kat" }`
- `version = "${project.mod_version}-mc${project.minecraft_version}"`
- Do NOT call `withSourcesJar()` (no `-sources.jar` should be produced)
- Delete/disable the extra `-dev` / `-sources` outputs so `build/libs/` contains only the one remapped jar
- `fabric.mod.json` version uses `${version}` expansion in `processResources`, and must show the version without the `-mc...` suffix issue (it is fine to use the full string)

---

## 2. REPOSITORY STRUCTURE

```
kat/
├─ .github/workflows/build.yml
├─ .github/workflows/release.yml
├─ gradle/wrapper/...
├─ src/main/java/com/itz0cat/kat/
│  ├─ KatClient.java                 (ClientModInitializer)
│  ├─ core/        Module, ModuleManager, Category, ModuleRegistry
│  ├─ setting/     Setting, BoolSetting, NumberSetting, EnumSetting, KeybindSetting, ColorSetting, StringSetting
│  ├─ config/      ConfigManager (Gson, JSON in config/kat/)
│  ├─ gui/         KatScreen (main), ModulePanel, widgets, HudEditorScreen, theme
│  ├─ hud/         HudElement, HudManager
│  ├─ event/       small internal EventBus (optional) or direct Fabric callbacks
│  ├─ module/<category>/*.java       one class per module
│  ├─ util/        ColorUtil, RenderUtil, InventoryUtil, ChatUtil, MathUtil
│  └─ mixin/       only where Fabric API has no event
├─ src/main/resources/
│  ├─ fabric.mod.json
│  ├─ kat.mixins.json
│  ├─ assets/kat/icon.png, lang/en_us.json
├─ build.gradle
├─ gradle.properties
├─ settings.gradle
├─ bump.sh
├─ MODULES.md
├─ README.md
├─ LICENSE
└─ .gitignore  (build/, .gradle/, run/, .idea/, *.iml, .vscode/)
```

`fabric.mod.json`: `"environment": "client"`, entrypoint under `"client"`, depends on `fabricloader`, `fabric-api`, `minecraft: "~1.21.11"`, `java: ">=21"`. Mixin config must be `"client"` only.

---

## 3. CORE ARCHITECTURE

### Module system
```java
public abstract class Module {
    String name, description; Category category;
    boolean enabled; KeybindSetting keybind;
    List<Setting<?>> settings;
    void onEnable(); void onDisable();
    void onTick();                 // called from ClientTickEvents.END_CLIENT_TICK when enabled
    void onHudRender(DrawContext, RenderTickCounter) // for HUD modules
    void onWorldRender(...)        // for world modules
    void toggle();
}
```
- `ModuleManager` holds all modules, handles keybind polling, tick dispatch, enable/disable, and save/load.
- Settings are typed and automatically generate GUI controls. Adding a setting to a module must automatically show it in the GUI.
- Categories: `HUD`, `MOVEMENT`, `INVENTORY`, `COMBAT_QOL`, `CHAT`, `WORLD`, `UTILITY`.

### Event approach
Use Fabric API events where they exist (`ClientTickEvents`, `HudElementRegistry`/HUD layer API as in the Fabric API version you pinned, `WorldRenderEvents`, `ClientReceiveMessageEvents`, `ScreenEvents`, `ClientPlayConnectionEvents`, `ClientCommandRegistrationCallback`, `KeyBindingHelper`). Use Mixins only when no event exists, keep them minimal, and add `@Unique`/injection safety. Every mixin must be listed in `kat.mixins.json` under `"client"`.

### Config
- `config/kat/kat.json`: every module's `enabled` flag, keybind, all setting values, HUD positions/scales.
- Autosave on change (debounced) and on game close. Safe load: if a key is missing or invalid, use the default instead of crashing.
- Per-server profiles: `config/kat/profiles/<name>.json` (see module 62).

### GUI (vanilla screens only)
- **KatScreen**: category tabs on the left or top, scrollable module list, tap a module to toggle, tap the gear/expand arrow to show its settings, search bar at the top, a "Favorites" tab.
- Scroll with mouse wheel AND touch drag.
- Sliders, toggles, enum cycle buttons, color picker (simple RGB sliders), keybind button (click then press key, or "None").
- **HudEditorScreen**: drag HUD elements with mouse/touch, +/- scale buttons, snap to grid, reset button.
- **How to open the GUI** (must work without a keyboard):
  1. A "Kat" button added to the title screen and pause screen (use `ScreenEvents.AFTER_INIT` + `Screens.getButtons`).
  2. Keybind (default `RIGHT_SHIFT`).
  3. Client command `/kat`.
- Theme: dark, rounded-look panels (draw with `fill`), accent color configurable, smooth open animation kept very light. Title text is just "Kat".

### Safety
- Wrap each module's tick/render in try/catch. If a module throws, disable ONLY that module, log the error with the module name, and show a one-time chat message. The game must never crash because of Kat.
- Null-check `client.player` and `client.world` everywhere.

---

## 4. THE 64 MODULES (all must really work)

Implementation notes are what "working" means. Follow them.

### HUD (all draggable, each has scale, color, background toggle, shadow toggle)
1. **Coordinates**: x/y/z (1 decimal), optional chunk coords and nether/overworld converted coords.
2. **FPS**: reads `client.getCurrentFps()`; optional min/avg over 5s.
3. **Ping**: reads own entry from `networkHandler.getPlayerListEntry(uuid).getLatency()`; color by value.
4. **Armor Status**: draws each armor piece icon + durability number or bar; includes main hand/offhand option.
5. **Potion Effects**: icon, name, amplifier, remaining time; blink when under 10s.
6. **Keystrokes**: W/A/S/D/Space/Sneak/LMB/RMB boxes lit when pressed, reading real key states. On touch, shows the same states from the movement input.
7. **CPS**: counts real attack/use presses in a 1s sliding window (just display, do NOT automate).
8. **Compass/Direction**: yaw to N/NE/E... plus axis (+X/-Z).
9. **Clock**: real time (12/24h) and in-game time from `world.getTimeOfDay()`.
10. **Biome**: current biome name from the world registry.
11. **Speed**: blocks/second from tick position delta, smoothed.
12. **Item Counter**: total count of the held item across inventory.
13. **Memory/CPU**: JVM used/max memory from `Runtime`; CPU optional via `OperatingSystemMXBean` (guard for failure on Android).
14. **Day Counter**: `timeOfDay / 24000`.
15. **Server Info**: IP, player count, TPS-estimate-free (just show IP and online count from tab list).

### MOVEMENT
16. **Toggle Sprint**: when enabled, keeps sprint on while moving forward (set sprint when `forwardSpeed > 0` and not blocked). HUD text "Sprinting (Toggled)".
17. **Toggle Sneak**: sneak key toggles instead of hold (via a mixin or `KeyBinding` state handling on input).
18. **Auto Walk**: toggles forward movement; any manual movement key cancels it.
19. **Zoom**: while the zoom key is held (or GUI button toggled) FOV is reduced; scroll changes zoom level; smooth transition; optional cinematic camera. Implement via a `GameRenderer#getFov` mixin or Fabric FOV hook.
20. **Freelook**: while held, camera yaw/pitch rotate independently from the player body (mixin on camera/entity rotation); on release, snaps back. Tap-toggle mode for touch.
21. **Perspective Lock**: skips the front-facing camera when cycling F5.
22. **Fullbright**: raises effective brightness (lightmap gamma override via mixin on the lightmap/gamma option) without changing the saved option; restore on disable.
23. **No Hurt Cam**: cancels the hurt camera tilt.
24. **No View Bob**: disables view bobbing without touching the user's saved option.

### INVENTORY
25. **Auto Refill**: when the held stack is nearly empty/used up, move the same item from inventory into that hotbar slot using proper `clickSlot` calls (client sends valid packets, one action per tick).
26. **Inventory Sort**: button in inventory/chest screens (added via `ScreenEvents`) sorts by item id then count, stacks merged using real slot clicks.
27. **Quick Stack**: button moves items into the open container that already contains matching item types.
28. **Hotbar Swap**: key swaps the hotbar with the first inventory row via slot clicks.
29. **Tool Swap**: when starting to break a block, selects the fastest tool in the hotbar (uses `getMiningSpeedMultiplier`); option to swap back.
30. **Armor Swap**: key equips the best armor from the inventory by armor value + enchant protection.
31. **Totem Refill**: when the offhand totem is gone, moves a totem into the offhand.
32. **Shulker Preview**: tooltip of a shulker item shows a 9x3 grid of its real contents (read `ContainerComponent`/data component, not old NBT).
33. **Durability Warning**: toast/chat + sound when held or worn item goes under X percent, once per threshold.
34. **Hotbar Item Names**: shows the full name of the selected item for longer.

### COMBAT QOL (information only)
35. **Hit Color**: customizable overlay color on damaged entities (mixin on the entity overlay).
36. **Damage Indicators**: floating text above an entity showing damage dealt, computed from health deltas; fades and rises.
37. **Combo Counter**: consecutive hits you landed without taking damage; resets on being hurt or after 2s.
38. **Reach Display**: distance to the last entity you hit (display only).
39. **Low Health Alert**: red vignette pulse + optional sound under X hearts.
40. **Target HUD**: name, health bar, armor of the last entity you attacked or are looking at.
41. **Low Fire / Shield Tweak**: lowers the fire overlay and moves the shield position by a configurable amount.
42. **Attack Cooldown Ring**: shows the attack-strength ring near the crosshair in a configurable style.

### CHAT
43. **Chat Timestamps**: prepends `[HH:mm]` to each message (via `ClientReceiveMessageEvents` modify or a mixin on the chat hud add-message).
44. **Chat Filter**: hides messages matching user words/regex from a list editable in the GUI.
45. **Mention Highlight**: highlights messages containing your name or custom words and plays a sound.
46. **Message Copy**: tapping/clicking a chat line copies it to the clipboard; shows a small "Copied" toast.
47. **Chat History Keep**: keeps the chat history across disconnects/reconnects (store in memory, restore on join).
48. **Chat Macros**: user-defined messages/commands bound to keys and to GUI buttons, with cooldown to avoid spam kicks.
49. **Longer Chat**: raises the stored history limit (default 100) to 1000 via mixin.
50. **Compact Chat**: merges identical consecutive messages into one with `(x3)`.

### WORLD / VISUAL
51. **Waypoints**: add by name with a color at the current position (GUI + `/kat waypoint add <name>`); draws a beacon-style marker with name and distance in world render; per-world/server storage.
52. **Death Point**: automatically creates a waypoint on death with the dimension; auto-removes when you return within 5 blocks.
53. **Block Highlight**: custom outline color, thickness and optional fill for the targeted block.
54. **Chunk Borders**: renders chunk boundary lines around the player, toggled, with configurable radius and Y-range.
55. **Light Level Overlay**: colors the top face of nearby blocks by block light (red where mobs can spawn) using real light data within a small radius, throttled.
56. **Entity Culler**: option to skip rendering item frames/signs/armor stands beyond a distance to gain FPS.
57. **Particle Limiter**: caps particle count and/or filters chosen types.
58. **Clear Weather/Time Lock Visual**: client-only visual lock of rain or time-of-day appearance (does not change server time).

### UTILITY
59. **Screenshot Helper**: after a screenshot, also copies it to the clipboard when supported; option to blur the player's own name (keep it safe: if the platform has no clipboard image support, skip and log).
60. **Auto Reconnect**: after a disconnect, shows a countdown and retries the same server N times.
61. **Server List Ping+**: refreshes ping and player counts of the server list automatically with a timer.
62. **Config Profiles**: save/load/delete named setting profiles, with an option to auto-load a profile by server address.
63. **Module Search + Favorites**: GUI search that filters modules by name/description; star a module to pin it in the Favorites tab.
64. **Notifications**: a small toast system used by other modules (enable/disable toasts, warnings, "Copied"); anchored in a configurable corner.

If you finish early, add (all must be real): **Armor Hotswap HUD**, **Fast Chest Look (shows chest content counts)**, **Night Vision Toggle Messages**, **Hurt Direction Indicator**.

---

## 5. PHASE PLAN (time budget about 6h)

| Phase | Time | Goal | Exit check |
|---|---|---|---|
| 1 | 0:00-0:30 | Create project, pin versions, empty mod loads, repo + workflows + bump.sh | `./gradlew build` OK, repo pushed, Actions green |
| 2 | 0:30-1:30 | Core: Module, settings, ModuleManager, config, events, safety wrapper, notifications | build OK, module toggles persist |
| 3 | 1:30-2:30 | GUI: KatScreen, widgets, title/pause buttons, `/kat`, HUD editor, HUD manager | GUI opens 3 ways, HUD draggable |
| 4 | 2:30-3:30 | HUD (1-15) + MOVEMENT (16-24) | build OK |
| 5 | 3:30-4:30 | INVENTORY + COMBAT QOL + CHAT (25-50) | build OK |
| 6 | 4:30-5:30 | WORLD + UTILITY (51-64) | build OK |
| 7 | 5:30-6:00 | Audit every module against rule 1, write MODULES.md and README, bump to 1.0.0, release | Release published with the single jar |

At the end of each phase: `./gradlew build`, then `git add -A && git commit -m "phase N: ..." && git push`.

If you are running late: cut modules from the end of the list (not the core) and mark them `REMOVED:time` in `MODULES.md`. Never ship fake ones.

---

## 6. REPO CREATION (do this first, in phase 1)

1. Check tools: `git --version`, `gh --version`, `java -version` (must be 21).
2. Check auth: `gh auth status`. If not logged in, stop and tell the user to run `gh auth login` (or provide a token in `GH_TOKEN`), then continue. This is the only allowed pause.
3. Detect the GitHub username automatically: `OWNER=$(gh api user --jq .login)`. Do not hardcode one.
4. Create the project folder, generate the Fabric project (use the template values from fabricmc.net/develop, or write the files by hand), then:
```bash
git init -b main
git add -A && git commit -m "init: Kat project"
gh repo create "$OWNER/kat" --public --source=. --remote=origin --push \
  --description "Kat: QoL Minecraft client for Fabric 1.21.11 (Windows + PojavLauncher)"
```
5. Confirm with `gh repo view --web=false` and `git remote -v`.
6. The repo must be PUBLIC (free unlimited Actions minutes).

---

## 7. GITHUB ACTIONS

### `.github/workflows/build.yml`: runs on every push/PR to `main`
```yaml
name: build
on:
  push:
    branches: [main]
  pull_request:
jobs:
  build:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-java@v4
        with:
          distribution: temurin
          java-version: 21
      - uses: gradle/actions/setup-gradle@v4
      - run: chmod +x gradlew
      - run: ./gradlew build --no-daemon
      - uses: actions/upload-artifact@v4
        with:
          name: kat-jar
          path: build/libs/kat-*.jar
          if-no-files-found: error
```

### `.github/workflows/release.yml`: runs when a tag `v*` is pushed
```yaml
name: release
on:
  push:
    tags: ["v*"]
permissions:
  contents: write
jobs:
  release:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-java@v4
        with: { distribution: temurin, java-version: 21 }
      - uses: gradle/actions/setup-gradle@v4
      - run: chmod +x gradlew
      - run: ./gradlew build --no-daemon
      - name: Verify exactly one jar
        run: |
          test "$(ls build/libs/*.jar | wc -l)" -eq 1
          ls -l build/libs
      - uses: softprops/action-gh-release@v2
        with:
          files: build/libs/kat-*.jar
          generate_release_notes: true
```
Check the pinned action versions still exist; if an action major version has moved on, use the latest stable major. After each push, verify with `gh run list --limit 3` and `gh run watch`. If a run fails, read `gh run view --log-failed`, fix, push again. Do not leave a red build.

---

## 8. `bump.sh`

Purpose: bump the version, commit, tag, push. The tag triggers the release workflow, which publishes the jar on GitHub Releases.

Usage: `./bump.sh patch|minor|major` (default `patch`) or `./bump.sh 1.2.3` for an exact version.

Behavior:
1. `set -euo pipefail`. Must run from the repo root.
2. Refuse to run if `git status --porcelain` is not empty (clean tree required), or if not on `main`.
3. Read `mod_version=` from `gradle.properties`, compute the new SemVer.
4. Rewrite that one line with `sed` (must work on Linux/Termux and macOS: use a temp file, not `sed -i ''` guesses).
5. Run `./gradlew build --no-daemon` locally and abort if it fails. (Skip with `--no-build` flag if Gradle is too heavy on the phone; then Actions does the build.)
6. `git add gradle.properties && git commit -m "bump: v$NEW"`.
7. `git tag -a "v$NEW" -m "Kat v$NEW"`.
8. `git push origin main && git push origin "v$NEW"`.
9. Print the release URL: `https://github.com/$OWNER/kat/releases/tag/v$NEW` (OWNER from `gh api user --jq .login` or the origin URL) and the expected jar name `kat-$NEW-mc1.21.11.jar`.
10. Make it executable: `chmod +x bump.sh` and commit the mode bit (`git update-index --chmod=+x bump.sh`).

Final release for this prompt: after everything is audited, run `./bump.sh 1.0.0` (or patch/minor from whatever the starting version is; the starting `mod_version` is `0.1.0`).

---

## 9. QUALITY AUDIT (phase 7, mandatory)

For every module, in `MODULES.md`, write a table row: `# | name | category | status | how it works (1 line) | how to verify in-game (1 line)`.

Then audit:
- [ ] Every module class has real logic in `onEnable/onTick/onHudRender/onWorldRender` or a mixin that it controls.
- [ ] Every module has a settings list that actually changes behavior (no dead settings).
- [ ] Toggling a module off restores vanilla behavior fully (FOV, gamma, camera, bobbing, sprint, etc.).
- [ ] No module spams packets or the chat; inventory actions are rate limited (max 1 click per tick, and respect the screen handler sync id).
- [ ] No use of `java.awt`, `javax.swing`, `javafx`, or native libs: `grep -R "java.awt\|javax.swing\|javafx" src/` must be empty (exception: guard `java.awt` clipboard use behind try/catch and a platform check, and prefer `MinecraftClient#keyboard.setClipboard` for text).
- [ ] Config survives a corrupted/missing file.
- [ ] A fresh `build/libs` has exactly ONE jar named `kat-<version>-mc1.21.11.jar`.
- [ ] `README.md` has: what Kat is, install steps for Windows (Fabric + Fabric API + the jar in `mods/`) and for PojavLauncher (install the Fabric profile of 1.21.11 in Pojav, put the jar and Fabric API in the mods folder), how to open the GUI (button, `/kat`, Right Shift), the module list link, and how to build.
- [ ] Release `v1.0.0` exists on GitHub with the jar attached: `gh release view v1.0.0`.

---

## 10. FINAL REPORT (print when done)

1. Repo URL and release URL.
2. Exact versions used (Minecraft, Fabric Loader, Fabric API, Loom, Yarn, Gradle, Java).
3. The jar file name.
4. Count of modules `DONE` vs `REMOVED` and the reasons for any removed.
5. A short list of things that could only be checked by compiling and not by running the game, so the user knows what to test first in-game.
