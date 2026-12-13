---
navigation:
  parent: machines/machines-index.md
  title: Electric Anvil
  icon: electric_anvil
  position: 90
categories:
- machines
item_ids:
- atomcraft:electric_anvil
- atomcraft:xp_saver_anvil_module_1
- atomcraft:xp_saver_anvil_module_2
- atomcraft:xp_saver_anvil_module_3
- atomcraft:no_limit_anvil_module
- atomcraft:no_penalty_anvil_module
- atomcraft:element_repair_anvil_module
- atomcraft:overload_anvil_module
- atomcraft:extraction_anvil_module
- atomcraft:unique_anvil_module
- atomcraft:disintegration_core
- atomcraft:atomic_magnet_core
- atomcraft:transmutation_core
- atomcraft:energy_siphon_core
- atomcraft:quantum_stability_core
- atomcraft:electric_self_repair_core
---

# Electric Anvil

<BlockImage id="electric_anvil" scale="3" />

An anvil that **never breaks**. It works like the vanilla anvil (repairing, combining enchantments and renaming,
paying experience levels), but every operation also uses energy from its battery (500,000 FE, charged by the
<ItemLink id="atomic_cable" /> or any mod's cables):

**2,000 FE + 1,000 FE per level** of the operation's cost. The panel on the right shows the stored energy and how much
the current operation will use (red = not enough).

## Modules

The panel on the right has **6 module slots** (Shift-click moves modules in and out). Only the highest tier of each
module counts.

| Module | Effect |
|---|---|
| <ItemLink id="xp_saver_anvil_module_1" /> / II / III | Level cost −25% / −50% / −75% (minimum 1) |
| <ItemLink id="no_limit_anvil_module" /> | No "Too Expensive!" limit at 40 levels |
| <ItemLink id="no_penalty_anvil_module" /> | The item doesn't get more expensive with each use |
| <ItemLink id="element_repair_anvil_module" /> | With the right slot empty, repairs the item with the elements of its repair material, taken from the network |
| <ItemLink id="overload_anvil_module" /> | Combining two max-level enchantments goes **1 level past the vanilla max** (e.g. Sharpness VI); that level costs double |
| <ItemLink id="extraction_anvil_module" /> | Enchanted item on the left + **book** on the right: moves the item's first enchantment to the book and keeps the item (repeat for the next ones) |
| <ItemLink id="unique_anvil_module" /> | Applies **Unique Cores** (below) |

**Element Repair** builds the missing repair material (diamonds for a diamond sword, iron for iron tools…) straight
from the elements stored in the anvil's network, respecting the Terminal's reserves. It needs a network connected by
an <ItemLink id="atomic_cable" /> or a <ItemLink id="drive" /> next to it.

## Unique enchantments

These enchantments only exist through the Electric Anvil: they don't show up in the enchanting table, in chests or in
trades. Craft the **Unique Core**, put the item on the left and the core on the right, with the Unique Enchantments
module installed (10 levels). Extraction turns a unique enchantment back into its core.

| Core | Goes on | Effect |
|---|---|---|
| <ItemLink id="disintegration_core" /> | Mining tools | Broken blocks become elements in your network (needs a <ItemLink id="wireless_transmitter" /> with your card) |
| <ItemLink id="atomic_magnet_core" /> | Mining tools | Drops go straight to your inventory |
| <ItemLink id="transmutation_core" /> | Mining tools | Ores and raw ores drop already smelted (not with Silk Touch) |
| <ItemLink id="energy_siphon_core" /> | Weapons | Damage dealt recharges your worn armor's batteries (500 FE per damage point) |
| <ItemLink id="quantum_stability_core" /> | Armor | −25% explosion damage and knockback per piece (4 pieces = immune) |
| <ItemLink id="electric_self_repair_core" /> | Anything with durability | Repairs 2 points per second, using 200 FE per point from your batteries or the Wireless Transmitter (not with Mending) |

With Disintegration and Atomic Magnet on the same tool, what becomes elements doesn't reach the inventory; Transmutation
runs first.

Energy and levels are configurable (`anvil*` in the config).

<RecipeFor id="electric_anvil" />

<RecipeFor id="xp_saver_anvil_module_1" />

<RecipeFor id="xp_saver_anvil_module_2" />

<RecipeFor id="xp_saver_anvil_module_3" />

<RecipeFor id="no_limit_anvil_module" />

<RecipeFor id="no_penalty_anvil_module" />

<RecipeFor id="element_repair_anvil_module" />

<RecipeFor id="overload_anvil_module" />

<RecipeFor id="extraction_anvil_module" />

<RecipeFor id="unique_anvil_module" />

<RecipeFor id="disintegration_core" />

<RecipeFor id="atomic_magnet_core" />

<RecipeFor id="transmutation_core" />

<RecipeFor id="energy_siphon_core" />

<RecipeFor id="quantum_stability_core" />

<RecipeFor id="electric_self_repair_core" />
