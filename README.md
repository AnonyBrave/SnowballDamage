# SnowballDamage

A small **Paper-only** plugin that makes thrown snowballs deal damage, plus
optional knockback and Slowness, to the living entities they hit.

**Download:** [latest release](https://github.com/AnonyBrave/SnowballDamage/releases/latest) → under *Assets*, grab `snowball-damage-*.jar` and put it in your server's `plugins/` folder.

> [!WARNING]
> **This project is vibe-coded.** It was written by an AI coding assistant, not a
> maintained team. Read this before you use it:
> - No security review, profiling, or long-running soak test behind the code.
> - Built against one Paper version (`26.2`); a Minecraft/Paper update can break
>   it without warning, and updates to this repo are best-effort only.
> - It touches live combat paths (damage attribution, knockback, potion effects):
>   **test on a staging server first**, keep backups, use at your own risk.
> - MIT licensed with **no warranty of any kind** (`LICENSE`), and no support SLA.

## Only Paper is supported

SnowballDamage runs on **Paper servers only**. It needs `paper-api` 26.2: damage
attribution through `DamageSource` + `minecraft:thrown`, the Slowness effect, and
the `api-version: '26.2'` check in `plugin.yml` are Paper features. Plain
Spigot/Bukkit servers refuse the plugin at startup; Paper forks usually work, as
long as they expose a Paper 26.2 API. It is not built for Sponge, Fabric, Neo, or
Forge. Newer Minecraft versions may need a rebuild against their `paper-api`.
Folia — Paper's regionalised fork — is explicitly covered: see [Folia](#folia).

## Folia

Folia is supported: `plugin.yml` declares `folia-supported: true`, and the
plugin was functionally tested on **Folia 26.2-7 (Minecraft 26.2)** using an
instrumented build that logged every `ProjectileHitEvent` and every handler
step. Verified on that build:

- Loads, enables, reloads and disables cleanly; `/snowball` commands and
  `config.yml` persistence work.
- `ProjectileHitEvent` fires for snowball hits on entities *and* on blocks, and
  the handler runs on a *Folia Region Scheduler Thread* — the plugin never
  assumes the global main thread.
- A snowball hit on a cow applied the configured damage, applied knockback as
  a constant-length vector (length exactly `knockback`, minimal vertical
  component) and applied Slowness (verified on the target).
- A lethal hit (damage set to 30) killed the target; a hit on a snow golem was
  fully skipped (exempt list honoured).
- Zero plugin exceptions in any tested scenario.

Caveats from the test rig (server quirks, not plugin behaviour):

- Headless (console-only, no players) functional testing requires the test
  chunks to be force-loaded (`forceload add ...`): entities in unloaded chunks
  are inert and invisible to selectors, on Folia and Paper alike.
- A few console commands differ from Paper (`execute if entity` from console
  silently matches nothing, `execute if block` throws, `data get entity` is
  unavailable). In-game behaviour is unaffected.
- Snowballs crossing a **region boundary** mid-flight were not explicitly
  tested; the handler only touches the hit entity from the event's own thread,
  so no cross-thread access is introduced.

## Install (prebuilt jar)

1. Download the jar from the [releases page](https://github.com/AnonyBrave/SnowballDamage/releases).
2. Copy it into your server's `plugins/` folder, start Paper 26.2 (or a fork that
   exposes 26.2), and look for this console line:
   `[SnowballDamage] SnowballDamage enabled. Damage per hit: 2.0`
3. A config appears at `plugins/SnowballDamage/config.yml`. Edit it, then run
   `/snowball reload`, or change damage with `/snowball damage <amount>`.

## Build it yourself (step by step)

You need Git and any JDK 17+; the first build also needs internet access. The
wrapper downloads Gradle 9.5.1 itself, and the Foojay resolver fetches a Java 25
toolchain if your machine has none. No other install is needed.

1. **Clone**

   ```bash
   git clone https://github.com/AnonyBrave/SnowballDamage.git
   cd SnowballDamage
   ```

2. **Build** (Linux/macOS `./gradlew`, Windows PowerShell `.\gradlew.bat`):

   ```bash
   ./gradlew clean build          # Windows: .\gradlew.bat clean build
   ```

    A working build ends with `BUILD SUCCESSFUL` and writes the plugin jar to
    `build/libs/snowball-damage-<version>.jar` (currently `snowball-damage-1.0.1.jar`).
    The version written into `plugin.yml` comes from the project version, so
    nothing is edited by hand.

3. **Install on a test server.** Copy that jar into `plugins/`, start Paper 26.2,
   check the enable line above, then throw a snowball at a mob: it loses one
   heart (default damage) and gets Slowness I for 3 seconds. Hit an iron golem:
   nothing happens (`IRON_GOLEM` is exempt by default). Kill a mob with a
   snowball: the death message credits you, "X was snowballed by Y".

4. **If Gradle fails,** run `./gradlew build --stacktrace` and open
    `build/reports/problems/problems-report.html` for the problem report. The
    `run/` folder is Git-ignored, so a scratch server can live there.

Pushes to `main` and tags matching `v*` are built by GitHub Actions
(`.github/workflows/build.yml`); pushing a tag also publishes the release with
the jar attached automatically.

## Commands

All `/snowball` subcommands need permission `snowballdamage.admin` (default: op).
The command also answers to `/snow`.

| Command | Effect |
| --- | --- |
| `/snowball damage <amount>` | Set snowball damage; saved into `config.yml`. |
| `/snowball reload` | Re-read `config.yml` from disk. |
| `/snowball` | Print current settings and usage. |

Tab completion offers subcommands, and after `damage` it suggests the current value.

## Settings (`plugins/SnowballDamage/config.yml`)

| Key | Default | Meaning |
| --- | --- | --- |
| `damage` | `2.0` | Damage per hit (2.0 = one heart). `0` disables damage; knockback and Slowness still apply. |
| `knockback` | `0.0` | Extra push along the snowball's direction. `0` = vanilla push only. |
| `exempt-entities` | `[SNOW_GOLEM, IRON_GOLEM]` | Types fully ignored by hits (no damage, knockback, slowness). Unknown names are skipped with a log warning. |
| `slowness.enabled` | `true` | Apply Slowness on hit. |
| `slowness.amplifier` | `0` | `0` = Slowness I, `1` = Slowness II, and so on. |
| `slowness.duration` | `3` | Seconds (at least 1). |

A snowball never damages the entity that threw it. Hits on blocks do nothing.

## Contributing & support expectations

Because this is a vibe-coded project, treat it as a starting point: fork it, patch
what you need, and open small focused pull requests that name the exact behaviour
they change. Bug reports with server version, config values, and console logs are
far more useful than descriptions alone. Support happens in free time only.

## License & authorship

MIT — see `LICENSE`, copyright (c) 2026 anonybrave, no warranty as stated above.
The repository stores the public GitHub handle only: package name
`com.anonybrave`, commit author `AnonyBrave <AnonyBrave@users.noreply.github.com>`.
No private e-mail address, machine path, or contact detail is inside it.
