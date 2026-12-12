---
navigation:
  parent: logistics/logistics-index.md
  title: Applied Energistics 2
  icon: me_atomic_interface
  position: 40
item_ids:
- atomcraft:me_atomic_interface
---

# Applied Energistics 2

<BlockImage id="me_atomic_interface" scale="3" />

With AE2 installed, the **ME Atomic Interface** appears. Touch an AE2 cable to one side and an
<ItemLink id="atomic_cable" /> (or a drive or machine of the atomic network) to another. It uses 1 channel.

## Elements in the terminals

The atomic network's elements show up in AE2 terminals as their own resource ("Elements", with each element's badge),
counted in atoms. You can take them out and put them in from there. If they don't show up, check the terminal's key-type
button (items, fluids, elements) on its side.

## Autocrafting without patterns

The interface tells AE2 what the atomic network's machines can make, with elements as ingredients:

* items **researched** by the interface's owner → a free **Replicator** on the network (within its tier);
* **alloys** → a free **Alloy Forge**;
* whatever is in the library of a free **Synthesizer**.

AE2 calculates, requests, the machine makes it and the item goes back into ME by itself. The list updates every 5 s.

## Processing patterns with elements

In the Pattern Encoding Terminal, the JEI "+" button (Alloy Forge, Synthesizer...) puts the elements with their amounts in
the pattern slots; you can also drag an element from JEI into a slot.

Right-click the interface to see whether it is connected to AE2 and to storage, how many recipes it offers and how many
requests are in progress.
