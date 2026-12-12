---
navigation:
  parent: materials/materials-index.md
  title: Ores
  icon: titanium_ore
  position: 20
item_ids:
- atomcraft:tin_ore
- atomcraft:deepslate_tin_ore
- atomcraft:raw_tin
- atomcraft:zinc_ore
- atomcraft:deepslate_zinc_ore
- atomcraft:raw_zinc
- atomcraft:lead_ore
- atomcraft:deepslate_lead_ore
- atomcraft:raw_lead
- atomcraft:lithium_ore
- atomcraft:deepslate_lithium_ore
- atomcraft:raw_lithium
- atomcraft:nickel_ore
- atomcraft:deepslate_nickel_ore
- atomcraft:raw_nickel
- atomcraft:chromium_ore
- atomcraft:deepslate_chromium_ore
- atomcraft:raw_chromium
- atomcraft:cobalt_ore
- atomcraft:deepslate_cobalt_ore
- atomcraft:raw_cobalt
- atomcraft:titanium_ore
- atomcraft:deepslate_titanium_ore
- atomcraft:raw_titanium
- atomcraft:tungsten_ore
- atomcraft:deepslate_tungsten_ore
- atomcraft:raw_tungsten
---

# Ores

<Row>
  <ItemImage id="tin_ore" />
  <ItemImage id="zinc_ore" />
  <ItemImage id="lead_ore" />
  <ItemImage id="lithium_ore" />
  <ItemImage id="nickel_ore" />
  <ItemImage id="chromium_ore" />
  <ItemImage id="cobalt_ore" />
  <ItemImage id="titanium_ore" />
  <ItemImage id="tungsten_ore" />
</Row>

| Ore | Raw ore gives | Tool | Height (y) | Smelts into |
|---|---|---|---|---|
| Tin | Sn₉ | stone | -16 to 112 | tin ingot |
| Zinc | Zn₉ | stone | -16 to 80 | zinc ingot |
| Lead | Pb₉ | stone | -32 to 64 | lead ingot |
| Lithium | Li₆ Al₁ Si₂ | stone | -16 to 64 | — (atomize it) |
| Nickel | Ni₉ | iron | -48 to 48 | nickel ingot |
| Chromium | Cr₆ Fe₃ | iron | -48 to 32 | — (atomize it) |
| Cobalt | Co₉ | iron | -64 to 24 | cobalt ingot |
| Titanium | Ti₈ V₁ | iron | -64 to 16 | titanium ingot |
| Tungsten | W₉ | diamond | -64 to -8 | tungsten ingot |

All of them have a deepslate variant and generate across the whole Overworld. Size and frequency live in
`data/atomcraft/worldgen/`, and each ore enters the world through a file in `data/atomcraft/neoforge/biome_modifier/`
(a datapack can replace it to turn an ore off, for example when another mod already generates tin).
