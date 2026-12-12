---
navigation:
  parent: world/world-index.md
  title: Restoration Pod
  icon: restoration_pod
  position: 20
categories:
- machines
item_ids:
- atomcraft:restoration_pod
---

# Restoration Pod

<BlockImage id="restoration_pod" scale="2" />

A 3×3×3 machine (the placed block is the middle of the base; it needs the space free). It works like a bed: the linked
player (whoever placed it, or whoever clicks **Link** on its screen) respawns in front of it.

It also keeps a **body backup**, kept up to date by the [Wireless Transmitter](../equipment/wireless.md): when you die,
your inventory and experience stay in the pod (nothing drops) and come back in the same slots when you respawn.

The backup only happens if, at the moment of death:

* the pod is on and has **250,000 FE** stored (the yellow mark on the bar);
* its network has the **body's elements**: `C64 H128 O96 N16 Ca16 P8` (roughly 6 pieces of meat, 3 bones and water);
* a **Wireless Transmitter on the same network** reaches you (with your Network Card).

Otherwise it's a normal death and the message tells you what was missing. Items with Curse of Vanishing vanish as
always, and Curios slots follow Curios' own rules. If the pod is broken with a backup inside, the items drop.

<RecipeFor id="restoration_pod" />
