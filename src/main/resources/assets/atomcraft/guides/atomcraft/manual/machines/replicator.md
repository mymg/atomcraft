---
navigation:
  parent: machines/machines-index.md
  title: Atomic Replicator
  icon: replicator
  position: 30
categories:
- machines
item_ids:
- atomcraft:replicator
---

# Atomic Replicator

<BlockImage id="replicator" scale="4" />

The Replicator rebuilds researched items from the network's elements and energy (FE).

1. Pick an item from your library.
2. Set the amount: ±10/100/1000, or ±16/32/64 while holding Shift.
3. Click **Replicate**.

Finished items go to a 9-slot output buffer that hoppers and pipes can empty.

## Complexity

Each replicator only builds items up to a certain **complexity**: how many different elements the formula has, and
whether it contains exotic elements. Items it can't build show up darkened with a padlock.

| Replicator | Different elements | Exotics |
|---|---|---|
| Atomic | up to 4 | no |
| [Advanced](advanced-replicator.md) | up to 6 | yes |
| [Quantum (multiblock)](../multiblocks/quantum-replicator.md) | no limit | yes |

<RecipeFor id="replicator" />
