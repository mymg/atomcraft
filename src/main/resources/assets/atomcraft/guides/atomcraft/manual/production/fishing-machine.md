---
navigation:
  parent: production/production-index.md
  title: Fishing Machine
  icon: fishing_machine
  position: 10
categories:
- machines
item_ids:
- atomcraft:fishing_machine
---

# Fishing Machine

<BlockImage id="fishing_machine" scale="4" />

Fishes by itself, like a player using the rod in its slot. The machine sits **above the water** (touching the surface or
with up to 2 blocks of air in between) and the "bobber" is the water source right below it.

## Open water

If the bobber is in **open water**, treasure can come out; otherwise only fish and junk. Open water means a 5×5 area
around the bobber, 2 blocks deep (water sources), with the layer right above the water free (air or lily pads). The
machine's own column doesn't count, so cables and pipes on top of it don't get in the way.

## Rod and bait

* The rod counts in full: Luck of the Sea, Lure, Unbreaking and **Mending** (the XP from each catch repairs it). Each catch
  costs 1 durability. Any rod works, from any mod.
* **Bait** (optional, tag `atomcraft:fishing_bait`: rotten flesh, spider eye, glow berries and Aquaculture's worm if
  installed): +1 luck and 5 s less waiting; uses 1 per catch.
* Waiting works like vanilla (100–600 ticks plus the bite): bait shortens it, rain speeds it up, no sky slows it down.

## Details

* Uses the `minecraft:gameplay/fishing` loot table, global loot modifiers and NeoForge's fishing event, so mods that
  change fishing also apply.
* Uses 20 FE/t while waiting. Accepts **Speed** and **Efficiency** chips.
* Rod and bait go in from the top/sides; the catch comes out of the same face (3×3 output).

<RecipeFor id="fishing_machine" />
