---
navigation:
  parent: materials/materials-index.md
  title: Minérios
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

# Minérios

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

| Minério | Minério bruto dá | Ferramenta | Altura (y) | Funde em |
|---|---|---|---|---|
| Estanho | Sn₉ | pedra | -16 a 112 | lingote de estanho |
| Zinco | Zn₉ | pedra | -16 a 80 | lingote de zinco |
| Chumbo | Pb₉ | pedra | -32 a 64 | lingote de chumbo |
| Lítio | Li₆ Al₁ Si₂ | pedra | -16 a 64 | — (atomize) |
| Níquel | Ni₉ | ferro | -48 a 48 | lingote de níquel |
| Cromo | Cr₆ Fe₃ | ferro | -48 a 32 | — (atomize) |
| Cobalto | Co₉ | ferro | -64 a 24 | lingote de cobalto |
| Titânio | Ti₈ V₁ | ferro | -64 a 16 | lingote de titânio |
| Tungstênio | W₉ | diamante | -64 a -8 | lingote de tungstênio |

Todos têm variante de deepslate e são gerados em todo o Overworld. Tamanho e frequência ficam em
`data/atomcraft/worldgen/`, e cada um entra no mundo por um arquivo em `data/atomcraft/neoforge/biome_modifier/`
(um datapack pode substituí-lo para desligar um minério, por exemplo quando outro mod já gera estanho).
