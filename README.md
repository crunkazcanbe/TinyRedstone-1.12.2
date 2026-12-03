# Tiny Redstone Legacy (Unofficial 1.12.2 port) — PREVIEW

**Tiny Redstone** by dannydjdk on **Minecraft 1.12.2** (Forge or Cleanroom): build whole redstone circuits
**inside one block**. Place a **Redstone Panel**, then put tiny redstone parts on its 8×8 grid. Tiny circuits act
like full-size redstone and talk to the world (and to neighbouring panels) through the panel's edges.

> **PREVIEW / beta.** Play-tested in survival, but there will be bugs. Please
> **[report them here](../../issues/new?template=bug_report.md)** — not to the original author.

![Clock, counter and hex display on one panel](docs/images/01_clock_counter_eight_segment.png)

## Features
- **Redstone Panel** on any face (floor, wall, ceiling), stackable cells, rotation lock, recolour with dye,
  dark / light / trim **covers**.
- **Tiny parts:** dust (pick its sides), torch, repeater (1–4 ticks), comparator (subtract mode), lever, wood + stone
  buttons, redstone block, lamp (lamps add up their light), piston + sticky piston, observer, note block, bridge,
  super repeater.
- **Block Chopper:** turn almost any full block into 8 tiny blocks or 2 covers with its texture — camouflage your
  circuits.
- **Blueprint** (copy + paste whole panels), **Redstone Wrench** (rotate / remove / reset), **Tiny Colour Selector**.
- **Logic Gate cell** (extra in this port): one configurable cell with all 35 Project Red gate types.
- Silicon compound → silicon (smelting, ore dict `itemSilicon`), 1.12 crafting recipes.
- Add-ons: **[Tiny Gates Legacy](https://github.com/crunkazcanbe/Tiny-Gates-Legacy)** and
  **[TinyCreate Legacy](https://github.com/crunkazcanbe/TinyCreate-Legacy)**.

## Screenshots
| | |
|---|---|
| ![3-button combo lock](docs/images/02_combo_lock_open.png) | ![LED matrix](docs/images/04_led_matrix_smiley.png) |
| ![Block Chopper](docs/images/06_block_chopper_gui.png) | ![Chopped birch tiny blocks](docs/images/07_chopped_birch_tiny_blocks.png) |
| ![Wall panel with torch and lamps](docs/images/10_wall_panel_torch_lamps.png) | ![Combo vault in the redstone showcase](docs/images/04b_vault_open_code_a_b.png) |

## Requirements
- Minecraft **1.12.2** with **Forge 14.23.5.2860+** or **[Cleanroom](https://github.com/CleanroomMC/Cleanroom)**
- Optional: [JEI](https://www.curseforge.com/minecraft/mc-mods/jei) for recipes

Same mod id `tinyredstone` as the earlier 0.1.0 port: **remove the old jar** when updating (two Tiny Redstone jars =
crash). Worlds carry over.

## Known issues
- Not yet tested in game: OR / XOR / RS latch / edge detector cells, blueprints, note block, observer / piston cells,
  colour selector, gate blocks on ceilings (logic ported 1:1).
- No The One Probe per-cell overlay; the tiny-block override data pack is not ported (the chopper uses a fixed deny
  list instead).
- Not tested on a dedicated multiplayer server.

## Please report bugs!
Found something broken? **[Open an issue](../../issues/new?template=bug_report.md)** with your log
(`logs/latest.log`) and mod list. Every report helps.

## Credits & license
- **[Tiny Redstone](https://github.com/dannydjdk/Tiny-Redstone)** by **dannydjdk** — GPL-3.0-or-later (code and
  assets). The textures, models and language strings are his (converted to 1.12 formats). The Logic Gate cell art is
  composited from **Project Red** gate textures (MrTJP & contributors).
- This port is also **GPL-3.0-or-later** — see `LICENSE` and `NOTICE.md`. Not affiliated with or endorsed by the
  original author.
- Made with AI (Claude Opus 5.5), directed by Josie. Built with Claude Code and Blockbench.
