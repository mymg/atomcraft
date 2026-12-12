---
navigation:
  parent: multiblocks/multiblocks-index.md
  title: Fusion Reactor
  icon: fusion_reactor
  position: 10
categories:
- multiblocks
- energy
item_ids:
- atomcraft:fusion_reactor
- atomcraft:reactor_casing
- atomcraft:reactor_glass
- atomcraft:magnetic_coil
- atomcraft:central_solenoid
- atomcraft:reactor_port
- atomcraft:containment_module_1
- atomcraft:containment_module_2
- atomcraft:containment_module_3
- atomcraft:injector_module_1
- atomcraft:injector_module_2
- atomcraft:injector_module_3
- atomcraft:recycler_module_1
- atomcraft:recycler_module_2
- atomcraft:recycler_module_3
- atomcraft:ignition_module_1
- atomcraft:ignition_module_2
- atomcraft:ignition_module_3
---

# Fusion Reactor

A 7×7×5 tokamak that fuses **4 H → 1 He** every cycle (10 ticks by default) and produces **2,000 FE/t**, up to
**25,000 FE/t** with tier III modules. It starts cold and heats up to 100% in 5 minutes; the helium goes back to the
network (its owner discovers the element when it is first produced).

<GameScene zoom="2" interactive={true}>
  <Block x="1" y="0" z="0" id="atomcraft:reactor_casing" />
  <Block x="2" y="0" z="0" id="atomcraft:reactor_casing" />
  <Block x="3" y="0" z="0" id="atomcraft:reactor_casing" />
  <Block x="4" y="0" z="0" id="atomcraft:reactor_casing" />
  <Block x="5" y="0" z="0" id="atomcraft:reactor_casing" />
  <Block x="0" y="0" z="1" id="atomcraft:reactor_casing" />
  <Block x="1" y="0" z="1" id="atomcraft:reactor_casing" />
  <Block x="2" y="0" z="1" id="atomcraft:reactor_casing" />
  <Block x="3" y="0" z="1" id="atomcraft:reactor_casing" />
  <Block x="4" y="0" z="1" id="atomcraft:reactor_casing" />
  <Block x="5" y="0" z="1" id="atomcraft:reactor_casing" />
  <Block x="6" y="0" z="1" id="atomcraft:reactor_casing" />
  <Block x="0" y="0" z="2" id="atomcraft:reactor_casing" />
  <Block x="1" y="0" z="2" id="atomcraft:reactor_casing" />
  <Block x="2" y="0" z="2" id="atomcraft:reactor_casing" />
  <Block x="3" y="0" z="2" id="atomcraft:reactor_casing" />
  <Block x="4" y="0" z="2" id="atomcraft:reactor_casing" />
  <Block x="5" y="0" z="2" id="atomcraft:reactor_casing" />
  <Block x="6" y="0" z="2" id="atomcraft:reactor_casing" />
  <Block x="0" y="0" z="3" id="atomcraft:reactor_casing" />
  <Block x="1" y="0" z="3" id="atomcraft:reactor_casing" />
  <Block x="2" y="0" z="3" id="atomcraft:reactor_casing" />
  <Block x="3" y="0" z="3" id="atomcraft:central_solenoid" />
  <Block x="4" y="0" z="3" id="atomcraft:reactor_casing" />
  <Block x="5" y="0" z="3" id="atomcraft:reactor_casing" />
  <Block x="6" y="0" z="3" id="atomcraft:reactor_casing" />
  <Block x="0" y="0" z="4" id="atomcraft:reactor_casing" />
  <Block x="1" y="0" z="4" id="atomcraft:reactor_casing" />
  <Block x="2" y="0" z="4" id="atomcraft:reactor_casing" />
  <Block x="3" y="0" z="4" id="atomcraft:reactor_casing" />
  <Block x="4" y="0" z="4" id="atomcraft:reactor_casing" />
  <Block x="5" y="0" z="4" id="atomcraft:reactor_casing" />
  <Block x="6" y="0" z="4" id="atomcraft:reactor_casing" />
  <Block x="0" y="0" z="5" id="atomcraft:reactor_casing" />
  <Block x="1" y="0" z="5" id="atomcraft:reactor_casing" />
  <Block x="2" y="0" z="5" id="atomcraft:reactor_casing" />
  <Block x="3" y="0" z="5" id="atomcraft:reactor_casing" />
  <Block x="4" y="0" z="5" id="atomcraft:reactor_casing" />
  <Block x="5" y="0" z="5" id="atomcraft:reactor_casing" />
  <Block x="6" y="0" z="5" id="atomcraft:reactor_casing" />
  <Block x="1" y="0" z="6" id="atomcraft:reactor_casing" />
  <Block x="2" y="0" z="6" id="atomcraft:reactor_casing" />
  <Block x="3" y="0" z="6" id="atomcraft:reactor_casing" />
  <Block x="4" y="0" z="6" id="atomcraft:reactor_casing" />
  <Block x="5" y="0" z="6" id="atomcraft:reactor_casing" />
  <Block x="1" y="1" z="0" id="atomcraft:reactor_casing" />
  <Block x="2" y="1" z="0" id="atomcraft:reactor_casing" />
  <Block x="3" y="1" z="0" id="atomcraft:reactor_casing" />
  <Block x="4" y="1" z="0" id="atomcraft:reactor_casing" />
  <Block x="5" y="1" z="0" id="atomcraft:reactor_casing" />
  <Block x="0" y="1" z="1" id="atomcraft:reactor_casing" />
  <Block x="6" y="1" z="1" id="atomcraft:reactor_casing" />
  <Block x="0" y="1" z="2" id="atomcraft:reactor_casing" />
  <Block x="2" y="1" z="2" id="atomcraft:magnetic_coil" />
  <Block x="3" y="1" z="2" id="atomcraft:magnetic_coil" />
  <Block x="4" y="1" z="2" id="atomcraft:magnetic_coil" />
  <Block x="6" y="1" z="2" id="atomcraft:reactor_casing" />
  <Block x="0" y="1" z="3" id="atomcraft:reactor_casing" />
  <Block x="2" y="1" z="3" id="atomcraft:magnetic_coil" />
  <Block x="3" y="1" z="3" id="atomcraft:central_solenoid" />
  <Block x="4" y="1" z="3" id="atomcraft:magnetic_coil" />
  <Block x="6" y="1" z="3" id="atomcraft:reactor_casing" />
  <Block x="0" y="1" z="4" id="atomcraft:reactor_casing" />
  <Block x="2" y="1" z="4" id="atomcraft:magnetic_coil" />
  <Block x="3" y="1" z="4" id="atomcraft:magnetic_coil" />
  <Block x="4" y="1" z="4" id="atomcraft:magnetic_coil" />
  <Block x="6" y="1" z="4" id="atomcraft:reactor_casing" />
  <Block x="0" y="1" z="5" id="atomcraft:reactor_casing" />
  <Block x="6" y="1" z="5" id="atomcraft:reactor_casing" />
  <Block x="1" y="1" z="6" id="atomcraft:reactor_casing" />
  <Block x="2" y="1" z="6" id="atomcraft:reactor_casing" />
  <Block x="3" y="1" z="6" id="atomcraft:reactor_casing" />
  <Block x="4" y="1" z="6" id="atomcraft:reactor_casing" />
  <Block x="5" y="1" z="6" id="atomcraft:reactor_casing" />
  <Block x="1" y="2" z="0" id="atomcraft:reactor_casing" />
  <Block x="2" y="2" z="0" id="atomcraft:reactor_glass" />
  <Block x="3" y="2" z="0" id="atomcraft:fusion_reactor" p:facing="north" />
  <Block x="4" y="2" z="0" id="atomcraft:reactor_glass" />
  <Block x="5" y="2" z="0" id="atomcraft:reactor_casing" />
  <Block x="0" y="2" z="1" id="atomcraft:reactor_casing" />
  <Block x="6" y="2" z="1" id="atomcraft:reactor_casing" />
  <Block x="0" y="2" z="2" id="atomcraft:reactor_glass" />
  <Block x="2" y="2" z="2" id="atomcraft:magnetic_coil" />
  <Block x="3" y="2" z="2" id="atomcraft:magnetic_coil" />
  <Block x="4" y="2" z="2" id="atomcraft:magnetic_coil" />
  <Block x="6" y="2" z="2" id="atomcraft:reactor_glass" />
  <Block x="0" y="2" z="3" id="atomcraft:reactor_casing" />
  <Block x="2" y="2" z="3" id="atomcraft:magnetic_coil" />
  <Block x="3" y="2" z="3" id="atomcraft:central_solenoid" />
  <Block x="4" y="2" z="3" id="atomcraft:magnetic_coil" />
  <Block x="6" y="2" z="3" id="atomcraft:reactor_casing" />
  <Block x="0" y="2" z="4" id="atomcraft:reactor_glass" />
  <Block x="2" y="2" z="4" id="atomcraft:magnetic_coil" />
  <Block x="3" y="2" z="4" id="atomcraft:magnetic_coil" />
  <Block x="4" y="2" z="4" id="atomcraft:magnetic_coil" />
  <Block x="6" y="2" z="4" id="atomcraft:reactor_glass" />
  <Block x="0" y="2" z="5" id="atomcraft:reactor_casing" />
  <Block x="6" y="2" z="5" id="atomcraft:reactor_casing" />
  <Block x="1" y="2" z="6" id="atomcraft:reactor_casing" />
  <Block x="2" y="2" z="6" id="atomcraft:reactor_glass" />
  <Block x="3" y="2" z="6" id="atomcraft:reactor_casing" />
  <Block x="4" y="2" z="6" id="atomcraft:reactor_glass" />
  <Block x="5" y="2" z="6" id="atomcraft:reactor_casing" />
  <Block x="1" y="3" z="0" id="atomcraft:reactor_casing" />
  <Block x="2" y="3" z="0" id="atomcraft:reactor_casing" />
  <Block x="3" y="3" z="0" id="atomcraft:reactor_casing" />
  <Block x="4" y="3" z="0" id="atomcraft:reactor_casing" />
  <Block x="5" y="3" z="0" id="atomcraft:reactor_casing" />
  <Block x="0" y="3" z="1" id="atomcraft:reactor_casing" />
  <Block x="6" y="3" z="1" id="atomcraft:reactor_casing" />
  <Block x="0" y="3" z="2" id="atomcraft:reactor_casing" />
  <Block x="2" y="3" z="2" id="atomcraft:magnetic_coil" />
  <Block x="3" y="3" z="2" id="atomcraft:magnetic_coil" />
  <Block x="4" y="3" z="2" id="atomcraft:magnetic_coil" />
  <Block x="6" y="3" z="2" id="atomcraft:reactor_casing" />
  <Block x="0" y="3" z="3" id="atomcraft:reactor_casing" />
  <Block x="2" y="3" z="3" id="atomcraft:magnetic_coil" />
  <Block x="3" y="3" z="3" id="atomcraft:central_solenoid" />
  <Block x="4" y="3" z="3" id="atomcraft:magnetic_coil" />
  <Block x="6" y="3" z="3" id="atomcraft:reactor_casing" />
  <Block x="0" y="3" z="4" id="atomcraft:reactor_casing" />
  <Block x="2" y="3" z="4" id="atomcraft:magnetic_coil" />
  <Block x="3" y="3" z="4" id="atomcraft:magnetic_coil" />
  <Block x="4" y="3" z="4" id="atomcraft:magnetic_coil" />
  <Block x="6" y="3" z="4" id="atomcraft:reactor_casing" />
  <Block x="0" y="3" z="5" id="atomcraft:reactor_casing" />
  <Block x="6" y="3" z="5" id="atomcraft:reactor_casing" />
  <Block x="1" y="3" z="6" id="atomcraft:reactor_casing" />
  <Block x="2" y="3" z="6" id="atomcraft:reactor_casing" />
  <Block x="3" y="3" z="6" id="atomcraft:reactor_casing" />
  <Block x="4" y="3" z="6" id="atomcraft:reactor_casing" />
  <Block x="5" y="3" z="6" id="atomcraft:reactor_casing" />
  <Block x="1" y="4" z="0" id="atomcraft:reactor_casing" />
  <Block x="2" y="4" z="0" id="atomcraft:reactor_casing" />
  <Block x="3" y="4" z="0" id="atomcraft:reactor_casing" />
  <Block x="4" y="4" z="0" id="atomcraft:reactor_casing" />
  <Block x="5" y="4" z="0" id="atomcraft:reactor_casing" />
  <Block x="0" y="4" z="1" id="atomcraft:reactor_casing" />
  <Block x="1" y="4" z="1" id="atomcraft:reactor_casing" />
  <Block x="2" y="4" z="1" id="atomcraft:reactor_casing" />
  <Block x="3" y="4" z="1" id="atomcraft:reactor_casing" />
  <Block x="4" y="4" z="1" id="atomcraft:reactor_casing" />
  <Block x="5" y="4" z="1" id="atomcraft:reactor_casing" />
  <Block x="6" y="4" z="1" id="atomcraft:reactor_casing" />
  <Block x="0" y="4" z="2" id="atomcraft:reactor_casing" />
  <Block x="1" y="4" z="2" id="atomcraft:reactor_casing" />
  <Block x="2" y="4" z="2" id="atomcraft:reactor_casing" />
  <Block x="3" y="4" z="2" id="atomcraft:reactor_casing" />
  <Block x="4" y="4" z="2" id="atomcraft:reactor_casing" />
  <Block x="5" y="4" z="2" id="atomcraft:reactor_casing" />
  <Block x="6" y="4" z="2" id="atomcraft:reactor_casing" />
  <Block x="0" y="4" z="3" id="atomcraft:reactor_casing" />
  <Block x="1" y="4" z="3" id="atomcraft:reactor_casing" />
  <Block x="2" y="4" z="3" id="atomcraft:reactor_casing" />
  <Block x="3" y="4" z="3" id="atomcraft:central_solenoid" />
  <Block x="4" y="4" z="3" id="atomcraft:reactor_casing" />
  <Block x="5" y="4" z="3" id="atomcraft:reactor_casing" />
  <Block x="6" y="4" z="3" id="atomcraft:reactor_casing" />
  <Block x="0" y="4" z="4" id="atomcraft:reactor_casing" />
  <Block x="1" y="4" z="4" id="atomcraft:reactor_casing" />
  <Block x="2" y="4" z="4" id="atomcraft:reactor_casing" />
  <Block x="3" y="4" z="4" id="atomcraft:reactor_casing" />
  <Block x="4" y="4" z="4" id="atomcraft:reactor_casing" />
  <Block x="5" y="4" z="4" id="atomcraft:reactor_casing" />
  <Block x="6" y="4" z="4" id="atomcraft:reactor_casing" />
  <Block x="0" y="4" z="5" id="atomcraft:reactor_casing" />
  <Block x="1" y="4" z="5" id="atomcraft:reactor_casing" />
  <Block x="2" y="4" z="5" id="atomcraft:reactor_casing" />
  <Block x="3" y="4" z="5" id="atomcraft:reactor_casing" />
  <Block x="4" y="4" z="5" id="atomcraft:reactor_casing" />
  <Block x="5" y="4" z="5" id="atomcraft:reactor_casing" />
  <Block x="6" y="4" z="5" id="atomcraft:reactor_casing" />
  <Block x="1" y="4" z="6" id="atomcraft:reactor_casing" />
  <Block x="2" y="4" z="6" id="atomcraft:reactor_casing" />
  <Block x="3" y="4" z="6" id="atomcraft:reactor_casing" />
  <Block x="4" y="4" z="6" id="atomcraft:reactor_casing" />
  <Block x="5" y="4" z="6" id="atomcraft:reactor_casing" />
  <IsometricCamera yaw="195" pitch="30" />
</GameScene>

Helium is used in the <ItemLink id="superconducting_wire" />, by the <ItemLink id="teleporter" /> and by the Cryogenic Chip (see
[Side Tabs and Upgrades](../mechanics/upgrades.md)).

## Structure

* Bottom and top layers: 7×7 with the corners cut, of <ItemLink id="reactor_casing" />, with the
  <ItemLink id="central_solenoid" /> in the middle.
* The three middle layers: a ring of casings, an empty plasma channel, 8 <ItemLink id="magnetic_coil" />s around the
  solenoid. In the central layer, <ItemLink id="reactor_glass" /> can go in the marked spots (or casings).
* The <ItemLink id="fusion_reactor" /> controller goes in the middle of the front wall of the central layer, facing out.
* <ItemLink id="reactor_port" />s can replace any casing. They connect the reactor to the element network (hydrogen in,
  helium out) and deliver energy to cables from any mod.

The central layer, seen from above:

<GameScene zoom="3" interactive={true}>
  <Block x="1" y="0" z="0" id="atomcraft:reactor_casing" />
  <Block x="2" y="0" z="0" id="atomcraft:reactor_glass" />
  <Block x="3" y="0" z="0" id="atomcraft:fusion_reactor" p:facing="north" />
  <Block x="4" y="0" z="0" id="atomcraft:reactor_glass" />
  <Block x="5" y="0" z="0" id="atomcraft:reactor_casing" />
  <Block x="0" y="0" z="1" id="atomcraft:reactor_casing" />
  <Block x="6" y="0" z="1" id="atomcraft:reactor_casing" />
  <Block x="0" y="0" z="2" id="atomcraft:reactor_glass" />
  <Block x="2" y="0" z="2" id="atomcraft:magnetic_coil" />
  <Block x="3" y="0" z="2" id="atomcraft:magnetic_coil" />
  <Block x="4" y="0" z="2" id="atomcraft:magnetic_coil" />
  <Block x="6" y="0" z="2" id="atomcraft:reactor_glass" />
  <Block x="0" y="0" z="3" id="atomcraft:reactor_casing" />
  <Block x="2" y="0" z="3" id="atomcraft:magnetic_coil" />
  <Block x="3" y="0" z="3" id="atomcraft:central_solenoid" />
  <Block x="4" y="0" z="3" id="atomcraft:magnetic_coil" />
  <Block x="6" y="0" z="3" id="atomcraft:reactor_casing" />
  <Block x="0" y="0" z="4" id="atomcraft:reactor_glass" />
  <Block x="2" y="0" z="4" id="atomcraft:magnetic_coil" />
  <Block x="3" y="0" z="4" id="atomcraft:magnetic_coil" />
  <Block x="4" y="0" z="4" id="atomcraft:magnetic_coil" />
  <Block x="6" y="0" z="4" id="atomcraft:reactor_glass" />
  <Block x="0" y="0" z="5" id="atomcraft:reactor_casing" />
  <Block x="6" y="0" z="5" id="atomcraft:reactor_casing" />
  <Block x="1" y="0" z="6" id="atomcraft:reactor_casing" />
  <Block x="2" y="0" z="6" id="atomcraft:reactor_glass" />
  <Block x="3" y="0" z="6" id="atomcraft:reactor_casing" />
  <Block x="4" y="0" z="6" id="atomcraft:reactor_glass" />
  <Block x="5" y="0" z="6" id="atomcraft:reactor_casing" />
  <IsometricCamera yaw="195" pitch="60" />
</GameScene>

Spots that must stay empty are outlined in red by the **Show structure** hologram.

## Modules

The side tab has 4 slots; only the highest tier of each kind counts.

| Module | I | II | III |
|---|---|---|---|
| Magnetic Containment (energy per fusion) | +100% | +200% | +400% |
| Fuel Injector (cycle length) | 8 ticks | 6 ticks | 4 ticks |
| Hydrogen Recycler (chance to return 1 H) | 25% | 50% | 75% |
| Plasma Ignition (warm-up; default 5 min) | 2 min | 1 min | 30 s |

Module schematics are made in the <ItemLink id="synthesizer" /> and found in chests: tier I in Nether fortresses and
bastions, tier II in bastions and End cities, tier III in End cities and **ancient cities**.

<RecipeFor id="fusion_reactor" />
