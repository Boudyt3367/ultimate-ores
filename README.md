# Ultimate Ores (Minecraft Java 1.20.1, Forge 47.2.0, Java 17)

> **Status: source release. This code has not been compiled or played yet.** The machine it was written on could
> not reach the Forge and Mojang download servers. Build it with one of the methods below.

## Build the jar

**Option A: on GitHub (nothing to install)**
1. Create a new GitHub repository and push/upload everything in this folder, including the hidden `.github` folder.
2. Open the **Actions** tab and wait for "Build mod" (or start it with *Run workflow*).
3. Download the `ultimateores-jar` artifact and unzip it.

**Option B: on your computer**
1. Install JDK 17 (for example Eclipse Temurin 17) and make sure `java -version` shows 17.
2. In this folder run `gradlew.bat build` (Windows) or `./gradlew build` (macOS/Linux). The first run takes several minutes.
3. The jar is `build/libs/ultimateores-1.20.1-1.0.0.jar`.

If the build fails, the first lines containing `error:` show what to fix.

## Install
1. Install Forge 47.2.0 for Minecraft 1.20.1.
2. Put the jar in your `.minecraft/mods` folder (on a server: the server's `mods` folder, and every player needs it too).
3. Ores only generate in **newly generated chunks**.

## Ores

| Ore | Height (Y) | Veins per chunk | Vein size | Pickaxe needed |
|---|---|---|---|---|
| Ruby | -16 to 64 | 6 | 6 | Iron |
| Sapphire | -32 to 48 | 5 | 5 | Iron |
| Amethyst | -48 to 32 | 4 | 5 | Iron |
| Titanium | -64 to 16 | 3 | 4 | Diamond |
| Mythril | -64 to -16 | 1 | 4 | Diamond |

Ruby, Sapphire and Amethyst drop gems. Titanium and Mythril drop raw metal that you smelt or blast into ingots.
Fortune and Silk Touch work. Ore blocks can also be smelted directly.

## Armor (full set of 4 needed for the bonus)

| Set | Armor points | Toughness per piece | Bonus |
|---|---|---|---|
| Ruby | 19 | 1.0 | +3 attack damage |
| Sapphire | 18 | 1.0 | +20% movement speed |
| Amethyst | 17 | 1.5 | 20% less damage taken |
| Titanium | 20 | 3.0 | +50% knockback resistance (plus 5% per piece) |
| Mythril | 21 | 2.5 | Heals half a heart every 3 s |

## Weapons

| Weapon | Hit damage / speed | Right-click | Ability damage | Cooldown |
|---|---|---|---|---|
| Ruby Greatsword | 10 / 1.0 | Fire burst, 5 blocks, burns 4 s | 7 | 10 s |
| Sapphire Spear | 7 / 1.4 | Ice shard, Slowness II 5 s | 6 | 4 s |
| Amethyst Staff | 4 / 1.6 | Magic bolt; sneak for exploding orb | 5 / 10 | 1.5 s / 15 s |
| Titanium Hammer | 13 / 0.6 | Ground shockwave, 6 blocks | 6 | 8 s |
| Mythril Blade | 6 / 2.2 | 6-block dash attack | 6 | 5 s |

Plain swords: Ruby, Sapphire and Amethyst deal 7; Titanium and Mythril deal 8.
Abilities do not break blocks or hit teammates or your pets, and they follow the server PvP setting.
Cooldowns are saved, so relogging or dying does not reset them.

## Recipes
`M` = the gem or ingot, `S` = stick. Armor uses the vanilla shapes; swords are `M / M / S`.

| Item | Top row | Middle row | Bottom row |
|---|---|---|---|
| Ruby Greatsword | _ Ruby _ | Blaze Powder, Ruby, Blaze Powder | _ Ruby Sword _ |
| Sapphire Spear | _ Sapphire _ | Snowball, Sapphire, Snowball | _ Sapphire Sword _ |
| Amethyst Staff | _ Amethyst Crystal _ | Ender Pearl, Crystal, Ender Pearl | _ Amethyst Sword _ |
| Titanium Hammer | Ingot, Ingot, Ingot | Ingot, Titanium Sword, Ingot | _ Stick _ |
| Mythril Blade | _ Mythril _ | Feather, Mythril, Feather | _ Mythril Sword _ |

## Test checklist (after building)
- Creative tab "Ultimate Ores" lists every item with no purple/black textures.
- Each weapon: ability, particles, sound, cooldown; relog during a cooldown.
- Wear each full set and check the bonus, then remove one piece and check it stops.
- Check how held weapons and armor extras look, and adjust if something sits oddly.
- New world: find ores, for example with spectator mode.
- Start a dedicated server with two players.

## Project layout
`src/main/java` code, `src/main/resources` assets and data, `tools/generate_resources.py` regenerates textures and
JSON (needs Pillow; hand edits to generated files are overwritten), `tools/validate.py` checks resources.
Custom sounds reuse vanilla audio, so no audio files are included.
