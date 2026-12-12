---
navigation:
  title: Energy
  icon: basic_energy_cell
  position: 28
---

# Energy

AtomCraft makes its own energy (FE) and doesn't need another mod. Generators send energy to adjacent machines, to FE
cables from other mods and to every machine on the network through the <ItemLink id="atomic_cable" />.

| Generator | Fuel | Output (default) |
|---|---|---|
| <ItemLink id="combustion_generator" /> | any item with carbon | 60 FE/t |
| <ItemLink id="carbon_generator" /> | carbon (C) stored on the network, 2,000 FE per atom | 200 FE/t |
| <ItemLink id="fusion_reactor" /> (multiblock) | 4 H → 1 He every 10 ticks | 2,000 FE/t, up to 25,000 FE/t with tier III modules |

The <ItemLink id="creative_energy_cell" /> (creative mode only, no recipe) is always full and sends up to 100 million
FE/t, for testing.

<SubPages icons={true} />
