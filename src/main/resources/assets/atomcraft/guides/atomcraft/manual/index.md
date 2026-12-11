---
navigation:
  title: Welcome
  icon: atomizer
  position: 0
---

# AtomCraft

In AtomCraft **every item has a chemical composition**. You break items down into elements, store those
elements on disks, research the items you want and rebuild them from the stored atoms.

<GameScene zoom="4" interactive={true}>
  <Block id="atomcraft:combustion_generator" />
  <Block x="1" id="atomcraft:atomic_cable" />
  <Block x="2" id="atomcraft:drive" />
  <Block x="2" z="1" id="atomcraft:atomizer" />
  <Block x="3" id="atomcraft:terminal" />
  <IsometricCamera yaw="195" pitch="30" />
</GameScene>

## How it works

1. **Build a network.** An <ItemLink id="drive" /> with at least one disk stores the elements. Machines, drives and
   <ItemLink id="atomic_cable" /> that touch each other form a single network.
2. **Atomize.** The <ItemLink id="atomizer" /> breaks items into elements and sends them to the disks.
3. **Research.** The <ItemLink id="analyzer" /> consumes samples of an item to add it to your personal library.
4. **Replicate.** The <ItemLink id="replicator" /> rebuilds researched items from the network's elements and energy.

## Using this guide

* The sidebar on the left lists every page.
* Hold **[G]** over any AtomCraft item (in your inventory, JEI or a recipe) to jump to its page.
* Scenes can be rotated with left-click and drag, and moved with right-click and drag.

<SubPages />
