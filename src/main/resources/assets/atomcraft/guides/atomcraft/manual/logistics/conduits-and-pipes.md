---
navigation:
  parent: logistics/logistics-index.md
  title: Conduits and Item Pipes
  icon: basic_item_pipe
  position: 10
item_ids:
- atomcraft:basic_energy_pipe
- atomcraft:advanced_energy_pipe
- atomcraft:elite_energy_pipe
- atomcraft:ultimate_energy_pipe
- atomcraft:superconducting_energy_pipe
- atomcraft:basic_item_pipe
- atomcraft:advanced_item_pipe
- atomcraft:elite_item_pipe
- atomcraft:ultimate_item_pipe
---

# Conduits and Item Pipes

**Conduits** carry energy; **item pipes** carry items. They only connect to the same kind and tier.

<Row>
  <ItemImage id="basic_energy_pipe" scale="2" />
  <ItemImage id="advanced_energy_pipe" scale="2" />
  <ItemImage id="elite_energy_pipe" scale="2" />
  <ItemImage id="ultimate_energy_pipe" scale="2" />
</Row>
<Row>
  <ItemImage id="basic_item_pipe" scale="2" />
  <ItemImage id="advanced_item_pipe" scale="2" />
  <ItemImage id="elite_item_pipe" scale="2" />
  <ItemImage id="ultimate_item_pipe" scale="2" />
</Row>

| Tier | Conduit | Item pipe |
|---|---|---|
| Basic | 1,000 FE/t | 8 items/s |
| Advanced | 4,000 FE/t | 32 items/s |
| Elite | 16,000 FE/t | 64 items/s |
| Ultimate | 64,000 FE/t | 128 items/s |
| Superconducting | 256,000 FE/t | — |

The <ItemLink id="superconducting_energy_pipe" /> is a fifth, energy-only tier: 8 Ultimate Conduits around a
<ItemLink id="superconducting_wire" /> make 8.

## Side modes

Sneak + right-click a side with an empty hand to cycle it: **normal → pull → off**.

* Whatever enters the pipe (pushed by a generator, a hopper...) or is pulled from a block on a "pull" side goes to the
  blocks on "normal" sides, in round-robin.
* Cover pipes with a [Facade](facades.md) to hide them behind a full block.

<RecipesFor id="basic_energy_pipe" />
<RecipesFor id="basic_item_pipe" />
