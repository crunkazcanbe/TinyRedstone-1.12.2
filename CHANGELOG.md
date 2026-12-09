# Changelog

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

