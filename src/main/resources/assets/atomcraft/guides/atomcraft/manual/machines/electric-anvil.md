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

**Element Repair** builds the missing repair material (diamonds for a diamond sword, iron for iron tools…) straight
from the elements stored in the anvil's network, respecting the Terminal's reserves. It needs a network connected by
an <ItemLink id="atomic_cable" /> or a <ItemLink id="drive" /> next to it.

Energy and levels are configurable (`anvil*` in the config).

<RecipeFor id="electric_anvil" />

<RecipeFor id="xp_saver_anvil_module_1" />

<RecipeFor id="xp_saver_anvil_module_2" />

<RecipeFor id="xp_saver_anvil_module_3" />

<RecipeFor id="no_limit_anvil_module" />

<RecipeFor id="no_penalty_anvil_module" />

<RecipeFor id="element_repair_anvil_module" />
