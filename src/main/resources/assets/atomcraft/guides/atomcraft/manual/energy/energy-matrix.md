---
navigation:
  parent: energy/energy-index.md
  title: Energy Matrix
  icon: energy_matrix
  position: 30
categories:
- energy
- multiblocks
item_ids:
- atomcraft:energy_matrix
- atomcraft:matrix_casing
- atomcraft:matrix_glass
- atomcraft:matrix_core
- atomcraft:matrix_port
---

# Energy Matrix

A 3×5×3 multiblock that stores **480M FE** (3 cores × 160M) and moves up to **256,000 FE/t per interface**.

<GameScene zoom="3" interactive={true}>
  <Block x="0" y="0" z="0" id="atomcraft:matrix_casing" />
  <Block x="1" y="0" z="0" id="atomcraft:energy_matrix" p:facing="north" />
  <Block x="2" y="0" z="0" id="atomcraft:matrix_casing" />
  <Block x="0" y="0" z="1" id="atomcraft:matrix_port" />
  <Block x="1" y="0" z="1" id="atomcraft:matrix_casing" />
  <Block x="2" y="0" z="1" id="atomcraft:matrix_port" />
  <Block x="0" y="0" z="2" id="atomcraft:matrix_casing" />
  <Block x="1" y="0" z="2" id="atomcraft:matrix_port" />
  <Block x="2" y="0" z="2" id="atomcraft:matrix_casing" />
  <Block x="0" y="1" z="0" id="atomcraft:matrix_glass" />
  <Block x="0" y="1" z="1" id="atomcraft:matrix_glass" />
  <Block x="0" y="1" z="2" id="atomcraft:matrix_glass" />
  <Block x="1" y="1" z="0" id="atomcraft:matrix_glass" />
  <Block x="1" y="1" z="1" id="atomcraft:matrix_core" />
  <Block x="1" y="1" z="2" id="atomcraft:matrix_glass" />
  <Block x="2" y="1" z="0" id="atomcraft:matrix_glass" />
  <Block x="2" y="1" z="1" id="atomcraft:matrix_glass" />
  <Block x="2" y="1" z="2" id="atomcraft:matrix_glass" />
  <Block x="0" y="2" z="0" id="atomcraft:matrix_glass" />
  <Block x="0" y="2" z="1" id="atomcraft:matrix_glass" />
  <Block x="0" y="2" z="2" id="atomcraft:matrix_glass" />
  <Block x="1" y="2" z="0" id="atomcraft:matrix_glass" />
  <Block x="1" y="2" z="1" id="atomcraft:matrix_core" />
  <Block x="1" y="2" z="2" id="atomcraft:matrix_glass" />
  <Block x="2" y="2" z="0" id="atomcraft:matrix_glass" />
  <Block x="2" y="2" z="1" id="atomcraft:matrix_glass" />
  <Block x="2" y="2" z="2" id="atomcraft:matrix_glass" />
  <Block x="0" y="3" z="0" id="atomcraft:matrix_glass" />
  <Block x="0" y="3" z="1" id="atomcraft:matrix_glass" />
  <Block x="0" y="3" z="2" id="atomcraft:matrix_glass" />
  <Block x="1" y="3" z="0" id="atomcraft:matrix_glass" />
  <Block x="1" y="3" z="1" id="atomcraft:matrix_core" />
  <Block x="1" y="3" z="2" id="atomcraft:matrix_glass" />
  <Block x="2" y="3" z="0" id="atomcraft:matrix_glass" />
  <Block x="2" y="3" z="1" id="atomcraft:matrix_glass" />
  <Block x="2" y="3" z="2" id="atomcraft:matrix_glass" />
  <Block x="0" y="4" z="0" id="atomcraft:matrix_casing" />
  <Block x="0" y="4" z="1" id="atomcraft:matrix_casing" />
  <Block x="0" y="4" z="2" id="atomcraft:matrix_casing" />
  <Block x="1" y="4" z="0" id="atomcraft:matrix_casing" />
  <Block x="1" y="4" z="1" id="atomcraft:matrix_casing" />
  <Block x="1" y="4" z="2" id="atomcraft:matrix_casing" />
  <Block x="2" y="4" z="0" id="atomcraft:matrix_casing" />
  <Block x="2" y="4" z="1" id="atomcraft:matrix_casing" />
  <Block x="2" y="4" z="2" id="atomcraft:matrix_casing" />
  <IsometricCamera yaw="195" pitch="30" />
</GameScene>

## Structure

The <ItemLink id="energy_matrix" /> controller goes in the middle of the front face of the **bottom layer**; the
structure goes behind it.

* Bottom and top: <ItemLink id="matrix_casing" />. The middle of each face (3 on the bottom, 4 on top) can take a
  <ItemLink id="matrix_port" /> instead.
* The 3 middle layers: <ItemLink id="matrix_glass" /> around the edge (8 per layer) and a <ItemLink id="matrix_core" />
  in the center (3 cores stacked).

With the structure incomplete, the screen lists what is missing and the **Show structure** button projects a hologram
of every piece. Once formed, the blocks are replaced by the matrix model; interfaces stay visible, and the central coil
goes dark when the matrix is empty.

## Interfaces

Cables only connect to interfaces. Each one is **input** (blue), **output** (orange, pushes energy to its neighbors) or
**input/output** (red, default): sneak + right-click with an empty hand to switch. A normal right-click opens the matrix.

<RecipeFor id="energy_matrix" />
