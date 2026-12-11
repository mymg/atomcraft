---
navigation:
  parent: mechanics/mechanics-index.md
  title: The Element Network
  icon: drive
  position: 20
item_ids:
- atomcraft:atomic_cable
---

# The Element Network

Machines, <ItemLink id="drive" />s and <ItemLink id="atomic_cable" />s that touch each other form a **network**, like in
Applied Energistics. Every machine on the network can store elements on, and take elements from, any disk in any drive.

<GameScene zoom="4" interactive={true}>
  <Block id="atomcraft:drive" />
  <Block x="1" id="atomcraft:atomic_cable" />
  <Block x="2" id="atomcraft:atomic_cable" />
  <Block x="3" id="atomcraft:atomizer" />
  <Block x="2" z="1" id="atomcraft:terminal" />
  <IsometricCamera yaw="195" pitch="30" />
</GameScene>

## Atomic Cable

* Links machines and drives into one network.
* Carries energy: generators power every machine on the network, and energy cells charge from and feed the network.
* Connects to FE cables from other mods too.

<RecipeFor id="atomic_cable" />

## Disks

Elements are stored **on the disk item itself**, so you can pull a disk out of the drive and take it to another base.
Higher tiers hold more atoms:

<Row>
  <ItemImage id="element_disk_16k" scale="2" />
  <ItemImage id="element_disk_64k" scale="2" />
  <ItemImage id="element_disk_256k" scale="2" />
  <ItemImage id="element_disk_1m" scale="2" />
</Row>

### Partitioning

Right-click while holding a disk to open its **partition**: pick which (discovered) elements the disk accepts and an
optional limit for each one. With nothing selected, the disk accepts everything. When storing, elements go first to
disks partitioned for them, then to disks that already hold that element, then to any free disk.

## Controlling the network

The <ItemLink id="terminal" /> sets a **minimum reserve** for each element and a **priority** for each machine.
