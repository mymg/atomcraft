---
navigation:
  parent: logistics/logistics-index.md
  title: Fluids
  icon: pump
  position: 20
item_ids:
- atomcraft:pump
- atomcraft:basic_fluid_tank
- atomcraft:advanced_fluid_tank
- atomcraft:elite_fluid_tank
- atomcraft:ultimate_fluid_tank
- atomcraft:basic_fluid_pipe
- atomcraft:advanced_fluid_pipe
- atomcraft:elite_fluid_pipe
- atomcraft:ultimate_fluid_pipe
---

# Fluids

## Fluid Tank

<Row>
  <BlockImage id="basic_fluid_tank" scale="2" />
  <BlockImage id="advanced_fluid_tank" scale="2" />
  <BlockImage id="elite_fluid_tank" scale="2" />
  <BlockImage id="ultimate_fluid_tank" scale="2" />
</Row>

| Tier | Capacity |
|---|---|
| Basic | 32,000 mB |
| Advanced | 64,000 mB |
| Elite | 128,000 mB |
| Ultimate | 256,000 mB |

* Holds one fluid. Right-click it with a bucket to fill or empty it; with an empty hand it shows the contents.
* A tank on top of another drains into it. A broken tank keeps its fluid in the item.
* Sneak + right-click in the air switches the item between **Block** mode (places the tank) and **Bucket** mode (picks
  up and places fluid sources, 1 bucket per click, and fills or empties fluid blocks).

## Pump

<BlockImage id="pump" scale="3" />

Pulls the fluid sources below it (the whole lake, up to 32 blocks away) for 200 FE per bucket, and pushes the fluid into
the pipes, tanks and machines around it. Energy and element cables only connect to its **left and right sides**.

* It collects the **lowest** sources first and, at the same height, the **farthest** ones, so the block right below it is
  the last to dry out.
* **Infinite sources**: water is never removed (like a well), and lakes of other fluids with **1,000 sources or more**
  also count as infinite. The screen shows "Infinite source".
* **Clear area** button: removes everything, water and big lakes included, to dry an area for building.
* Accepts **Speed** chips.

## Fluid Pipes

| Tier | Flow |
|---|---|
| Basic | 250 mB/t |
| Advanced | 1,000 mB/t |
| Elite | 4,000 mB/t |
| Ultimate | 16,000 mB/t |

* Pipes connect to pipes of the same tier and to any block with fluid (from any mod).
* Each side touching a block **delivers** fluid to it. To **pull** fluid out of a block, sneak + right-click that side
  with an empty hand (an orange ring appears). Repeat to turn the side off, and again to go back to normal.
* Pipes don't store fluid: every tick they move up to their flow straight from the source to the targets.

<RecipeFor id="pump" />
<RecipeFor id="basic_fluid_tank" />
<RecipeFor id="basic_fluid_pipe" />
