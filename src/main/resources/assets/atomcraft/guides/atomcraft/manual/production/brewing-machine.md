---
navigation:
  parent: production/production-index.md
  title: Brewing Machine
  icon: brewing_machine
  position: 20
categories:
- machines
item_ids:
- atomcraft:brewing_machine
---

# Brewing Machine

<BlockImage id="brewing_machine" scale="4" />

Builds potions straight from the network's elements, in batches of **3**, using 3 glass bottles and energy. Pick the potion
in the grid (the mouse wheel scrolls; click again to stop).

## Unlocking potions

Analyzing anything with an effect in the <ItemLink id="analyzer" /> (a potion, splash or lingering potion, tipped arrow)
unlocks that effect. All potions with it (normal, extended, strong, splash and lingering) then show up. Potions without an
effect (awkward, mundane, thick) are unlocked from the start. One unit is enough.

## Cost

* The water in the 3 bottles plus the elements of every ingredient on the brewing path (nether wart, the effect's
  ingredient, redstone or glowstone dust, gunpowder, dragon's breath...). Like in a brewing stand, 1 ingredient covers
  3 bottles.
* The path comes from the game's brewing recipes, so recipes from other mods count too.
* 5 s and 2,000 FE per step of the path. Accepts **Speed** and **Efficiency** chips.

Bottles go in, potions come out.

<RecipeFor id="brewing_machine" />
