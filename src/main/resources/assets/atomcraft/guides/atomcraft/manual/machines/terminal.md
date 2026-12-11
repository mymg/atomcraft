---
navigation:
  parent: machines/machines-index.md
  title: Element Terminal
  icon: terminal
  position: 50
categories:
- machines
item_ids:
- atomcraft:terminal
---

# Element Terminal

<BlockImage id="terminal" scale="4" />

The Terminal is the network's control panel. The buttons at the bottom left switch between two tabs.

## Elements

Everything stored on the network, laid out as a periodic table.

* Click an element to set its **minimum reserve** (−1k … +1k buttons; Shift ×10; 0 clears it).
* Machines and AE2 never use what is below the reserve, so you can keep hydrogen for the jetpack or carbon for food.
* Elements with a reserve get an orange corner (red when the stock is already below it).
* With several terminals on one network, the highest reserve for each element applies.

## Machines

Every machine connected to the network, with its position, status and **priority** (−9 to +9; Shift ±5).

* When a higher-priority machine runs short of an element, lower-priority machines wait until it gets what it needs.
* Machines with the same priority don't block each other.
* **Click the coordinates** to highlight the machine in the world for 20 seconds, visible through walls.

<RecipeFor id="terminal" />
