---
navigation:
  parent: mechanics/mechanics-index.md
  title: Side Tabs and Upgrades
  icon: speed_upgrade
  position: 30
item_ids:
- atomcraft:speed_upgrade
- atomcraft:efficiency_upgrade
- atomcraft:cryo_upgrade
---

# Side Tabs and Upgrades

Machine screens have tabs on their right side:

* **On/Off**: green when on, red when off. A generator that is off stops burning but still delivers stored energy.
* **Redstone**: always on, only with a signal, only without a signal, or pulse (each pulse toggles on/off).
* **Information**: the machine's owner.
* **Upgrades**: 2 slots for **chips**, up to 8 of each kind per machine.

## Chips

<Row>
  <ItemImage id="speed_upgrade" scale="2" />
  <ItemImage id="efficiency_upgrade" scale="2" />
  <ItemImage id="cryo_upgrade" scale="2" />
</Row>

* **Speed**: each operation takes 1/(1+n) of the time, and energy cost rises 25% per chip. Generators produce 50% more
  per tick per chip.
* **Efficiency**: energy cost drops 20% per chip (multiplicative). Generators get 25% more energy per fuel per chip.

* **Cryogenics**: cools the machine with helium from the network. Each chip counts as half a Speed chip (+50% speed)
  **without** the extra energy cost. While the machine works it uses 1 helium per chip every 10 s; without helium the
  chip does nothing. Generators and the Pump don't accept it.

Speed and Efficiency chips are **lost technology**: only the <ItemLink id="synthesizer" /> can make them, and only while it holds the matching
**schematic**. Schematics are found in village, Nether fortress, bastion and End city chests. The Cryogenic Chip is
crafted: an Efficiency chip, 4 <ItemLink id="superconducting_wire" />s, blue ice and a circuit board.

<RecipeFor id="cryo_upgrade" />
