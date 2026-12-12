---
navigation:
  title: Getting Started
  icon: combustion_generator
  position: 10
---

# Getting Started

Your first machines only need vanilla items and the <ItemLink id="atomic_lens" />, which takes the place of amethyst in
every AtomCraft recipe (1 amethyst shard → 1 lens). Build them in this order:

1. <ItemLink id="combustion_generator" />: burns anything that contains carbon (coal, logs, planks...) for energy.
2. <ItemLink id="drive" /> and an <ItemLink id="element_disk_16k" />: where the elements are stored.
3. <ItemLink id="atomizer" />: breaks items into elements.
4. <ItemLink id="atomic_cable" />: links everything into one network and carries energy between machines.
5. <ItemLink id="terminal" />: shows everything stored in the network as a periodic table.

<GameScene zoom="4" interactive={true}>
  <Block id="atomcraft:combustion_generator" />
  <Block x="1" id="atomcraft:atomic_cable" />
  <Block x="2" id="atomcraft:atomic_cable" />
  <Block x="3" id="atomcraft:drive" />
  <Block x="2" z="1" id="atomcraft:atomizer" />
  <Block x="3" z="1" id="atomcraft:terminal" />
  <IsometricCamera yaw="195" pitch="30" />
</GameScene>

## Discovering elements

At the start every element is **unknown**: coal shows up as `??₂₄` and the Terminal shows `?` instead of the symbols.
Atomizing or analyzing a single item reveals the elements it contains. Discovery is per player.

## What comes next

* Make **steel** in the <ItemLink id="alloy_forge" /> from iron and carbon taken straight from the network.
* Steel plates and circuit boards unlock the <ItemLink id="analyzer" /> and the <ItemLink id="replicator" />.
* Later tiers follow the alloys: steel → stainless steel and invar → titanium alloy and tungsten carbide → superalloy.

<RecipeFor id="atomic_lens" />
<RecipeFor id="combustion_generator" />
<RecipeFor id="drive" />
<RecipeFor id="element_disk_16k" />
<RecipeFor id="atomizer" />
<RecipeFor id="atomic_cable" />
<RecipeFor id="terminal" />
