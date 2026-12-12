---
navigation:
  parent: energy/energy-index.md
  title: Energy Cells
  icon: basic_energy_cell
  position: 20
categories:
- energy
item_ids:
- atomcraft:basic_energy_cell
- atomcraft:advanced_energy_cell
- atomcraft:elite_energy_cell
- atomcraft:creative_energy_cell
---

# Energy Cells

<Row>
  <BlockImage id="basic_energy_cell" scale="2" />
  <BlockImage id="advanced_energy_cell" scale="2" />
  <BlockImage id="elite_energy_cell" scale="2" />
</Row>

| Cell | Capacity | FE/t |
|---|---|---|
| <ItemLink id="basic_energy_cell" /> | 1M FE | 2,000 |
| <ItemLink id="advanced_energy_cell" /> | 8M FE | 8,000 |
| <ItemLink id="elite_energy_cell" /> | 64M FE | 32,000 |

## Configurable sides

The cell's screen shows its 6 sides as an unfolded cube (front, back, left, right, top and bottom, relative to the
block's front). Click a side to cycle **input → output → both → off** (right-click goes back). By default the front
sends and the other sides receive.

## On the network

* Connected to the <ItemLink id="atomic_cable" />, cells charge from the network's generators (machines are served
  first) and feed the network's machines.
* A cell doesn't send energy to another cell through the network (only through its sides, if you set them up).
* The on/off button cuts the output.
* A broken cell keeps its energy in the item (bar and tooltip).

<RecipeFor id="basic_energy_cell" />
<RecipeFor id="advanced_energy_cell" />
<RecipeFor id="elite_energy_cell" />
