---
navigation:
  parent: multiblocks/multiblocks-index.md
  title: Quantum Replicator
  icon: quantum_replicator
  position: 20
categories:
- multiblocks
- machines
item_ids:
- atomcraft:quantum_replicator
- atomcraft:quantum_casing
- atomcraft:quantum_glass
- atomcraft:quantum_core
---

# Quantum Replicator

A 3×3×3 replicator with **no complexity limit**: it builds any researched item, exotic elements included.

<GameScene zoom="4" interactive={true}>
  <Block x="0" y="0" z="0" id="atomcraft:quantum_casing" />
  <Block x="1" y="0" z="0" id="atomcraft:quantum_replicator" p:facing="north" />
  <Block x="2" y="0" z="0" id="atomcraft:quantum_casing" />
  <Block x="0" y="0" z="1" id="atomcraft:quantum_casing" />
  <Block x="1" y="0" z="1" id="atomcraft:quantum_casing" />
  <Block x="2" y="0" z="1" id="atomcraft:quantum_casing" />
  <Block x="0" y="0" z="2" id="atomcraft:quantum_casing" />
  <Block x="1" y="0" z="2" id="atomcraft:quantum_casing" />
  <Block x="2" y="0" z="2" id="atomcraft:quantum_casing" />
  <Block x="0" y="1" z="0" id="atomcraft:quantum_casing" />
  <Block x="1" y="1" z="0" id="atomcraft:quantum_glass" />
  <Block x="2" y="1" z="0" id="atomcraft:quantum_casing" />
  <Block x="0" y="1" z="1" id="atomcraft:quantum_glass" />
  <Block x="1" y="1" z="1" id="atomcraft:quantum_core" />
  <Block x="2" y="1" z="1" id="atomcraft:quantum_glass" />
  <Block x="0" y="1" z="2" id="atomcraft:quantum_casing" />
  <Block x="1" y="1" z="2" id="atomcraft:quantum_glass" />
  <Block x="2" y="1" z="2" id="atomcraft:quantum_casing" />
  <Block x="0" y="2" z="0" id="atomcraft:quantum_casing" />
  <Block x="1" y="2" z="0" id="atomcraft:quantum_casing" />
  <Block x="2" y="2" z="0" id="atomcraft:quantum_casing" />
  <Block x="0" y="2" z="1" id="atomcraft:quantum_casing" />
  <Block x="1" y="2" z="1" id="atomcraft:quantum_casing" />
  <Block x="2" y="2" z="1" id="atomcraft:quantum_casing" />
  <Block x="0" y="2" z="2" id="atomcraft:quantum_casing" />
  <Block x="1" y="2" z="2" id="atomcraft:quantum_casing" />
  <Block x="2" y="2" z="2" id="atomcraft:quantum_casing" />
  <IsometricCamera yaw="195" pitch="30" />
</GameScene>

## Structure

The <ItemLink id="quantum_replicator" /> controller goes in the middle of the front face of the **bottom layer**; the
structure goes behind it.

* Bottom layer: <ItemLink id="quantum_casing" />. The casings in the middle of the other three faces are the
  **connection points**.
* Middle layer: casings in the 4 corners, <ItemLink id="quantum_glass" /> in the middle of the faces (or casings) and the
  <ItemLink id="quantum_core" /> in the center.
* Top layer: 9 casings.

Cables only connect to the controller and the 3 connection points. An <ItemLink id="atomic_cable" /> on a connection
point puts the replicator on the network (elements and energy), and item pipes can pull the replicated items out
through it. Once formed, the blocks are replaced by the replicator model, animated while it works.

<RecipeFor id="quantum_replicator" />
