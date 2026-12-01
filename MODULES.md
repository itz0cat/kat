# Kat Modules

All 70 modules are real, pure-Java client-side QoL modules with live settings and safe error isolation.
Status legend:
- `DONE-untested-in-game`: Fully implemented, compiled, and verified by JUnit 5 headless tests & CI build; awaiting live in-game visual/input playtesting.

| # | Name | Category | Status | How it works | How to verify in-game |
|---|---|---|---|---|---|
| 1 | Coordinates | HUD | DONE-untested-in-game | Reads player X/Y/Z, calculates chunk coordinates, and converts Overworld/Nether coords. | Enable in HUD, walk around, and cross dimensions to verify Nether/Overworld values. |
| 2 | FPS | HUD | DONE-untested-in-game | Reads `MinecraftClient.getCurrentFps()` and tracks a 5-second min/avg sample window. | Enable FPS and Min/Avg setting; observe live FPS updates. |
| 3 | Ping | HUD | DONE-untested-in-game | Reads own `PlayerListEntry.getLatency()` and color-codes latency ms. | Join a multiplayer server and check ms readout and color. |
| 4 | Armor Status | HUD | DONE-untested-in-game | Renders equipped armor (and optional hands) icons with durability count, %, or bar. | Equip damaged armor and switch Display modes in settings. |
| 5 | Potion Effects | HUD | DONE-untested-in-game | Renders active status effect textures, Roman amplifier, and MM:SS timer with <10s blink. | Drink a short potion (e.g. Swiftness) and watch timer blink under 10s. |
| 6 | Keystrokes | HUD | DONE-untested-in-game | Lights up W/A/S/D/Space/Sneak/LMB/RMB boxes from live key & touch movement input. | Press movement/mouse keys or touch controls and watch boxes highlight. |
| 7 | CPS | HUD | DONE-untested-in-game | Tracks real LMB/RMB press timestamps in a 1-second sliding window via `MouseMixin`. | Click LMB/RMB at varying speeds and watch CPS numbers update. |
| 8 | Compass | HUD | DONE-untested-in-game | Maps player yaw to 8-way cardinal directions (N/NE/E...) and coordinate axis (+X/-Z). | Rotate camera 360 degrees and verify direction matches F3 facing. |
| 9 | Clock | HUD | DONE-untested-in-game | Formats local system time (12h/24h) and Minecraft world time (`getTimeOfDay()`). | Toggle 24h Format and verify both real and world times. |
| 10 | Biome | HUD | DONE-untested-in-game | Reads `world.getBiome(pos)` registry key and formats the biome name. | Walk across biome borders (e.g. Plains to Forest) and check updates. |
| 11 | Speed | HUD | DONE-untested-in-game | Computes blocks/second from per-tick position deltas with exponential smoothing. | Walk, sprint, and jump to verify b/s speed changes smoothly. |
| 12 | Item Counter | HUD | DONE-untested-in-game | Counts total matching stacks of the held mainhand item across inventory and offhand. | Hold blocks/torches split across slots and verify total count. |
| 13 | Memory/CPU | HUD | DONE-untested-in-game | Reads JVM heap used/max via `Runtime` and optional CPU load safely via MXBean. | Enable module and check memory MB/% readout (CPU hides safely if unsupported). |
| 14 | Day Counter | HUD | DONE-untested-in-game | Divides `world.getTimeOfDay()` by 24000 (with optional 1-based day count). | Advance time or sleep in a bed and confirm day count increments. |
| 15 | Server Info | HUD | DONE-untested-in-game | Displays current server address (or Singleplayer) and tab-list online player count. | Join a server and verify IP and player count match tab list. |
| 16 | Toggle Sprint | MOVEMENT | DONE-untested-in-game | Sets sprinting while moving forward unblocked and renders `Sprinting (Toggled)` HUD. | Enable and walk forward without holding Ctrl; verify sprinting starts. |
| 17 | Toggle Sneak | MOVEMENT | DONE-untested-in-game | Toggles crouch on sneak press via `KeyboardInputMixin` (plus Always Sneak for touch). | Tap sneak key once to stay crouched; tap again to stand. |
| 18 | Auto Walk | MOVEMENT | DONE-untested-in-game | Applies forward movement in `KeyboardInputMixin` and cancels on manual movement input. | Enable Auto Walk, watch player walk forward, then press S/A/D to cancel. |
| 19 | Zoom | MOVEMENT | DONE-untested-in-game | Scales `GameRenderer.getFov` smoothly, adjusts level on scroll, and toggles smooth camera. | Hold `C` (or set Mode to `ALWAYS_ON` on touch) and scroll mouse wheel. |
| 20 | Freelook | MOVEMENT | DONE-untested-in-game | Decouples camera yaw/pitch via `EntityMixin` and `CameraMixin`, snapping back on release. | Hold `V` (or use `TOGGLE_KEY`/`ALWAYS_ON`), look around, and verify body stays still. |
| 21 | Perspective Lock | MOVEMENT | DONE-untested-in-game | Redirects `THIRD_PERSON_FRONT` back to `FIRST_PERSON` in `GameOptionsMixin.setPerspective`. | Press F5 repeatedly and verify front-facing view is skipped. |
| 22 | Fullbright | MOVEMENT | DONE-untested-in-game | Overrides gamma read in `LightmapTextureManagerMixin` without altering saved options. | Enter a dark cave, toggle Fullbright ON/OFF, and check vanilla brightness restores. |
| 23 | No Hurt Cam | MOVEMENT | DONE-untested-in-game | Cancels `GameRenderer.tiltViewWhenHurt` when enabled. | Take fall or mob damage and verify screen does not tilt. |
| 24 | No View Bob | MOVEMENT | DONE-untested-in-game | Cancels `GameRenderer.bobView` without changing your saved View Bobbing setting. | Walk/sprint with View Bobbing ON in vanilla options and verify hand/camera stay steady. |
| 25 | Auto Refill | INVENTORY | DONE-untested-in-game | Watches held hotbar slot and queues rate-limited `clickSlot` refills from main inventory. | Place blocks until stack runs low/empty with spares in inventory; watch hotbar refill. |
| 26 | Inventory Sort | INVENTORY | DONE-untested-in-game | Adds a `Sort` button to inventory/chest screens that merges and sorts via `clickSlot`. | Open a messy chest or inventory and tap `Sort`. |
| 27 | Quick Stack | INVENTORY | DONE-untested-in-game | Adds a `Stack` button on container screens to `QUICK_MOVE` matching items into the chest. | Open a chest containing cobblestones/torches and tap `Stack`. |
| 28 | Hotbar Swap | INVENTORY | DONE-untested-in-game | Swaps hotbar slots with a chosen inventory row via keybind or GUI button (`clickSlot`). | Press `H` or tap `Swap Row Now` in Kat GUI and verify hotbar swaps with row. |
| 29 | Tool Swap | INVENTORY | DONE-untested-in-game | Picks fastest hotbar tool via `getMiningSpeedMultiplier` on block break and can swap back. | Mine stone then dirt with pickaxe/shovel in hotbar; verify automatic selection. |
| 30 | Armor Swap | INVENTORY | DONE-untested-in-game | Scores inventory armor by `ARMOR` + `ARMOR_TOUGHNESS` + enchantments and equips best pieces. | Keep stronger armor in inventory, press `G` or tap `Equip Best Armor Now`. |
| 31 | Totem Refill | INVENTORY | DONE-untested-in-game | Queues an offhand `SWAP` click whenever offhand is empty and a Totem is in inventory. | Pop or remove offhand totem with spare in inventory; verify offhand refills. |
| 32 | Shulker Preview | INVENTORY | DONE-untested-in-game | Reads `DataComponentTypes.CONTAINER` via `ItemStackMixin` and draws a 9x3 item grid tooltip. | Hover over a filled shulker box in inventory and verify 9x3 contents render. |
| 33 | Durability Warning | INVENTORY | DONE-untested-in-game | Checks equipped gear durability % and triggers a built-in toast + sound once per threshold. | Use a nearly broken tool/armor below threshold % and observe warning toast. |
| 34 | Hotbar Item Names | INVENTORY | DONE-untested-in-game | Extends `InGameHud.heldItemTooltipFade` in `InGameHudMixin` when switching slots. | Scroll hotbar items and verify the item name stays visible longer. |
| 35 | Hit Color | COMBAT_QOL | DONE-untested-in-game | Overrides `LivingEntityRenderer.getMixColor` with a customizable color when `state.hurt`. | Hit a mob with custom Hit Color set (e.g. blue/green) and check flash tint. |
| 36 | Damage Indicators | COMBAT_QOL | DONE-untested-in-game | Tracks nearby entity health deltas and renders floating damage numbers in world space. | Attack a mob and observe `-X.X` floating upward above it. |
| 37 | Combo Counter | COMBAT_QOL | DONE-untested-in-game | Counts consecutive `AttackEntityCallback` hits and resets on hurt or inactivity timeout. | Hit a target repeatedly without getting hit and watch combo increment. |
| 38 | Reach Display | COMBAT_QOL | DONE-untested-in-game | Measures eye-to-hitbox distance on `AttackEntityCallback` and displays it on HUD. | Hit an entity and check `Reach: X.XX b` on HUD. |
| 39 | Low Health Alert | COMBAT_QOL | DONE-untested-in-game | Renders a pulsing red edge vignette and plays warning audio below X hearts. | Drop below configured heart threshold in Survival and observe red pulse. |
| 40 | Target HUD | COMBAT_QOL | DONE-untested-in-game | Shows name, HP bar, and armor of the looked-at or recently attacked `LivingEntity`. | Look at or hit a mob/player and verify Target HUD updates. |
| 41 | Low Fire/Shield | COMBAT_QOL | DONE-untested-in-game | Translates first-person fire overlay and held shield height via render mixins. | Stand in fire or hold a shield and adjust Fire/Shield Offset Y sliders. |
| 42 | Attack Cooldown | COMBAT_QOL | DONE-untested-in-game | Draws a configurable ring or bar near the crosshair from `getAttackCooldownProgress`. | Swing a sword or axe and watch the cooldown ring fill around the crosshair. |
| 43 | Chat Timestamps | CHAT | DONE-untested-in-game | Prepends `[HH:mm]` (12h/24h/seconds) to incoming messages in `ChatHudMixin`. | Receive any chat/system message and verify timestamp prefix. |
| 44 | Chat Filter | CHAT | DONE-untested-in-game | Cancels incoming messages matching user words or `/regex/` via `ClientReceiveMessageEvents`. | Add a test word to Filter Rules, send it in chat, and verify it is hidden. |
| 45 | Mention Highlight | CHAT | DONE-untested-in-game | Highlights messages containing your username or custom keywords and plays a chime. | Have someone say your name or keyword in chat; verify highlight + chime. |
| 46 | Message Copy | CHAT | DONE-untested-in-game | Copies clicked chat lines in `ChatScreenMixin` to clipboard and shows a built-in toast. | Open chat (`T`), tap/click any message line, and paste (`Ctrl+V`) to verify. |
| 47 | Chat History Keep | CHAT | DONE-untested-in-game | Saves `ChatHud.toChatState()` on disconnect and restores it on server join. | Disconnect from a server/world, rejoin, and open chat to verify old lines remain. |
| 48 | Chat Macros | CHAT | DONE-untested-in-game | Sends configured messages/commands via keybind, GUI button, or `/kat macro <slot>` with cooldown. | Add `/say hello` to Macros and tap `Send Macro Now` or press Macro Key. |
| 49 | Longer Chat | CHAT | DONE-untested-in-game | Modifies `100` line cap constants in `ChatHudMixin` up to 1000+ lines. | Spam >100 lines in chat and verify older messages are still scrollable. |
| 50 | Compact Chat | CHAT | DONE-untested-in-game | Collapses consecutive duplicate messages in `ChatHudMixin` and appends `(xN)`. | Receive the same chat message multiple times and verify `(x2)`, `(x3)` merging. |
| 51 | Waypoints | WORLD | DONE-untested-in-game | Saves named beacons per world/dimension in `waypoints.json` and draws 3D beams + labels. | Run `/kat waypoint add Base` or tap `Add Waypoint Here` and move away to see beacon. |
| 52 | Death Point | WORLD | DONE-untested-in-game | Automatically adds a red `Death` waypoint upon dying and removes it within 5 blocks. | Die in Survival, respawn, check waypoint, and walk back within 5 blocks. |
| 53 | Block Highlight | WORLD | DONE-untested-in-game | Replaces vanilla block outline in `BEFORE_BLOCK_OUTLINE` with custom color, width, and fill. | Look at any block and customize Outline Color, Thickness, and Fill Face. |
| 54 | Chunk Borders | WORLD | DONE-untested-in-game | Draws 16x16 chunk boundary and 4-block subgrid lines around the player in world render. | Enable Chunk Borders and verify alignment with F3+G. |
| 55 | Light Level Overlay | WORLD | DONE-untested-in-game | Scans nearby solid surfaces (throttled) and tints red/amber/green by `LightType.BLOCK`. | Enter a dim area and place torches to watch red squares disappear. |
| 56 | Entity Culler | WORLD | DONE-untested-in-game | Skips rendering distant item frames, armor stands, and signs past Max Distance. | Stand near signs/item frames and lower Max Distance to observe culling. |
| 57 | Particle Limiter | WORLD | DONE-untested-in-game | Caps active particle count and filters explosion/smoke/portal types in `ParticleManagerMixin`. | Trigger explosions or nether portal particles with filters enabled. |
| 58 | Weather/Time Lock | WORLD | DONE-untested-in-game | Overrides client rain/thunder gradients and `ClientWorld.Properties.getTimeOfDay()` visually. | Enable Clear Weather during rain or Lock Time to midnight (18000). |
| 59 | Screenshot Helper | UTILITY | DONE-untested-in-game | Hooks `ScreenshotRecorder`, copies image/path to clipboard safely, and can mask own name. | Press F2 and verify toast notification and clipboard contents. |
| 60 | Auto Reconnect | UTILITY | DONE-untested-in-game | Tracks last server and retries connection from `DisconnectedScreen` after a countdown. | Disconnect from a server and observe `Cancel AutoReconnect` button & retry. |
| 61 | Server List Ping+ | UTILITY | DONE-untested-in-game | Periodically invokes `MultiplayerScreen.refresh()` on a configurable timer. | Open Multiplayer screen and wait Interval seconds to watch ping refresh. |
| 62 | Config Profiles | UTILITY | DONE-untested-in-game | Saves/loads/deletes named profiles in `config/kat/profiles/` and auto-loads per server. | Save a profile via GUI or `/kat profile save pvp`, toggle modules, then load it. |
| 63 | Search & Favorites | UTILITY | DONE-untested-in-game | Configures module search behavior, descriptions, and Favorites tab startup in `KatScreen`. | Toggle `Show Descriptions` or star modules (`*`) and check Favorites tab. |
| 64 | Notifications | UTILITY | DONE-untested-in-game | Routes Kat alerts, warnings, and optional toggle notices through Minecraft's built-in `SystemToast`. | Enable `Module Toggles` and toggle any module to see native toast. |
| 65 | Payment Toast | UTILITY | DONE-untested-in-game | Enabled by default; parses chat/system payment messages and shows custom Emerald `Toast` + total. | Run `/kat testpayment 2000 Steve` in chat to trigger a test payment toast. |
| 66 | Smooth Chat | CHAT | DONE-untested-in-game | Enabled by default; smoothly animates newly arrived chat lines sliding up in `ChatHudMixin`. | Send or receive messages in chat and watch the smooth slide-in animation. |
| 67 | Armor Hotswap HUD | HUD | DONE-untested-in-game | Displays spare armor pieces currently sitting in your hotbar for quick visual tracking. | Put spare armor pieces in hotbar slots and observe the HUD strip. |
| 68 | Fast Chest Look | HUD | DONE-untested-in-game | Displays stack and total item counts when looking at client-known containers (singleplayer). | Look at a populated chest in singleplayer and check HUD count readout. |
| 69 | Night Vision Messages | UTILITY | DONE-untested-in-game | Posts built-in toast and chat alerts when Night Vision activates, drops <10s, or expires. | Drink a Potion of Night Vision and watch activation and expiration alerts. |
| 70 | Hurt Direction | COMBAT_QOL | DONE-untested-in-game | Draws a fading directional indicator around the crosshair pointing toward the attacker. | Take damage from a mob behind/beside you and observe crosshair marker. |
