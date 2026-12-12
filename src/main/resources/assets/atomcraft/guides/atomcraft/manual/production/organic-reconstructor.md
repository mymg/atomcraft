---
navigation:
  parent: production/production-index.md
  title: Organic Reconstructor
  icon: organic_reconstructor
  position: 30
categories:
- machines
item_ids:
- atomcraft:organic_reconstructor
- atomcraft:bio_scanner
- atomcraft:simulation_upgrade
- atomcraft:simulation_upgrade_schematic
---

# Organic Reconstructor

<BlockImage id="organic_reconstructor" scale="4" />

Recreates mobs (passive and hostile) from the network's elements.

## Bio Scanner

<ItemImage id="bio_scanner" scale="2" />

Right-click a mob with the <ItemLink id="bio_scanner" /> to learn its composition (shown in chat). Once per mob type is
enough. Bosses are left out: Ender Dragon, Wither, Elder Guardian and Warden (tag `atomcraft:reconstructor_blacklist`,
changeable by datapack).

## Cost

* An organic base (C, H, O, N, Ca, P, S, Na, K) proportional to the mob's size, plus the most its drops could yield with
  Looting III. Recreating a mob always costs more than its drops give back in the Atomizer.
* Energy and time grow with the mob's health (10,000 FE + 2,000 per health point).

## Spawn area

Pick the mob in the grid; it spawns **alive** in a free spot of the **spawn area** (normal XP and drops when killed).

* The area starts at the block above the machine. In the "Spawn area" tab you change its size (1–9 on each axis, default
  3×2×3) and offset (−8 to 8; Shift changes by 4), and turn on a **hologram** outlining it.
* Wide mobs (spiders) may stick out of the area a little, as long as they don't hit blocks.
* It stops when there is no free spot or there are already 16 mobs of that type in and around the area (configurable).

## Simulation Chip

<ItemImage id="simulation_upgrade" scale="2" />

With a <ItemLink id="simulation_upgrade" /> installed (1 is enough), instead of spawning the mob the machine simulates its
death and puts the drops in the output (9 slots, pipe or hopper friendly). It's made in the <ItemLink id="synthesizer" />
with Stellarium, Enderium, Sculkium, gold and silicon; the schematic is found in the End Research Lab caches (4% each, 30%
in the rare cache). The machine also accepts **Speed** and **Efficiency** chips.

<RecipeFor id="bio_scanner" />
<RecipeFor id="organic_reconstructor" />
