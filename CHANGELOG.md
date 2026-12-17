# Changelog

## 0.2.2 - 2026-12-16

**Tiny Redstone Legacy 0.2.2 (PREVIEW)** — Logic Gate cells are real 3D Project Red gates.

- Every Logic Gate cell is drawn like a Project Red gate: base plate, raised border, wires that light up, redstone torches, chips and pointers. Timer, sequencer, counter and state cells animate; levers, light and rain sensors, array cells and bus cables are drawn too. All 34 gate types were checked on and off against real Project Red gates.
- Gate inputs now resync to the client.
- A missed look ray no longer crashes a panel.
- Line breaks in the panel crash screen and item tooltips work again.

PREVIEW — expect bugs, please report them in Issues (attach `logs/latest.log`).

**Credits:** Tiny Redstone by dannydjdk (GPL-3.0). Project Red gate models, textures and wire masks by MrTJP and the Project Red team (MIT). Made with AI (Claude Opus 5.5), directed by Josie.

### Screenshots
![logic gate cell 3d](https://raw.githubusercontent.com/crunkazcanbe/TinyRedstone-1.12.2/main/docs/images/logic_gate_cell_3d.png)
![logic gate cells all](https://raw.githubusercontent.com/crunkazcanbe/TinyRedstone-1.12.2/main/docs/images/logic_gate_cells_all.png)

## 0.2.1 - 2026-12-09

**Tiny Redstone (1.12.2 port) 0.2.1 (PREVIEW)** — unofficial port of Tiny Redstone by dannydjdk.

- Low-angle clicks now hit the cell you aim at.
- Panels in creative drop properly (upstream #153).
- A missed look ray no longer crashes the panel.

PREVIEW — expect bugs, please report them in Issues. Made with AI (Claude Opus 5.5), directed by Josie.

## 0.2.0 - 2026-12-03

**Tiny Redstone Legacy 0.2.0 — PREVIEW.** Replaces the 0.1.0 jar (same mod id, worlds carry over — remove the old jar).

**Fixes vs 0.1.0**
- Panel edits were never **saved** (the panel sync lacked markDirty) — circuits now survive a restart.
- Tiny torches, levers, pistons and dust segments rendered **magenta** (1.12 rejects non-square textures) — fixed.
- **No recipes loaded** at all (1.16 `data/` folder) — 1.12 recipes, ore dict `itemSilicon`, silicon smelting.
- Crash when a neighbouring panel is broken — fixed. Camouflage covers no longer tinted grey.

**New:** Block Chopper (tiny blocks / covers from almost any block), `made_from` textures on tiny blocks, blueprint reset recipe.

**Known issues:** some cells not yet tested in game (OR/XOR/RS latch/edge detector, blueprints, observer/piston); no TOP per-cell overlay.

**Please report bugs** in the Issues tab (attach `logs/latest.log`).

**Credits:** Tiny Redstone by dannydjdk (GPL-3.0-or-later). Made with AI (Claude Opus 5.5), directed by Josie.

