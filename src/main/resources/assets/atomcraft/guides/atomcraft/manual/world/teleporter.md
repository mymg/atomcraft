---
navigation:
  parent: world/world-index.md
  title: Teleporter
  icon: teleporter
  position: 15
categories:
- machines
item_ids:
- atomcraft:teleporter
---

# Teleporter

<BlockImage id="teleporter" scale="2" />

The Teleporter is **2 blocks tall** (it needs a free block above it to be placed); cables and pipes only connect to
the **bottom block**.

Takes you to another Teleporter, in any dimension, using energy and helium.

## Using it

1. Give it a **name** at the top of its screen (Enter or **Save**).
2. Choose **Public** (every player sees it) or **Private** (only you).
3. Pick a destination in the list (yours first, then the public ones) and click **Teleport**, or double-click it.

You arrive **in front of** the destination Teleporter (the side it faced when placed), which needs **2 free blocks**
there.

## Cost

Paid by the Teleporter you leave from: energy from its own battery (1M FE, charged by the
<ItemLink id="atomic_cable" /> or any mod's cables) and helium from its network, which cools the quantum core.

| Trip | Energy | Helium |
|---|---|---|
| Same dimension | 10,000 FE + 50 FE per block (up to 250,000) | 1 per 256 blocks (min. 1, max. 16) |
| Another dimension | 250,000 FE | 16 |

The list shows the cost of every destination; red means there isn't enough energy. Values are configurable
(`teleporter*` in the config). There's a 2-second wait between teleports.

<RecipeFor id="teleporter" />
