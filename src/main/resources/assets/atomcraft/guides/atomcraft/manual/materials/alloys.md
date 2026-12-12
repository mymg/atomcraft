---
navigation:
  parent: materials/materials-index.md
  title: Alloys
  icon: steel_ingot
  position: 10
item_ids:
- atomcraft:steel_ingot
- atomcraft:stainless_steel_ingot
- atomcraft:steel_plate
- atomcraft:stainless_steel_plate
- atomcraft:silicon_wafer
---

# Alloys

Alloys are made in the <ItemLink id="alloy_forge" /> from elements stored on the network. Each recipe costs exactly the
composition of the ingot (steel is Fe₈C₁), so atomizing an alloy gives back what it cost.

| Alloy | Composition | Tier |
|---|---|---|
| Steel | Fe₈ C₁ | 1 |
| Bronze | Cu₇ Sn₂ | 1 |
| Brass | Cu₆ Zn₃ | 1 |
| Stainless Steel | Fe₆ Cr₂ Ni₁ | 2 |
| Duralumin | Al₇ Cu₁ Mg₁ | 2 |
| Invar | Fe₆ Ni₃ | 2 |
| Titanium Alloy | Ti₇ Al₁ V₁ | 3 |
| Tungsten Carbide | W₅ C₄ | 3 |
| Superalloy | Ni₅ Cr₂ Co₁ Ti₁ | 4 |

The forge also makes the pure metals (tin, zinc, lead, nickel, cobalt, titanium and tungsten) and the
<ItemLink id="silicon_wafer" /> (Si₉).

## Plates and building blocks

<Row>
  <ItemImage id="steel_ingot" scale="2" />
  <ItemImage id="steel_plate" scale="2" />
  <ItemImage id="steel_block" scale="2" />
</Row>

* 2 ingots → 2 plates.
* Every metal has a block, slab, stairs and wall (also in the stonecutter).
* All of them use the common tags (`c:ingots/steel`, `c:plates/steel`...), so they work in other mods' recipes and the other way round.

## Datapacks

Alloy forge recipes live in `data/<namespace>/atomcraft/alloys/*.json`, so a datapack can add, change or remove them:

```json
{ "result": "atomcraft:steel_ingot", "count": 1, "elements": { "Fe": 8, "C": 1 }, "energy": 4000, "ticks": 100, "order": 10 }
```
