---
navigation:
  parent: materials/materials-index.md
  title: Ligas
  icon: steel_ingot
  position: 10
item_ids:
- atomcraft:steel_ingot
- atomcraft:stainless_steel_ingot
- atomcraft:steel_plate
- atomcraft:stainless_steel_plate
- atomcraft:silicon_wafer
---

# Ligas

As ligas são feitas na <ItemLink id="alloy_forge" /> com os elementos guardados na rede. Cada receita gasta exatamente
a composição do lingote (o aço é Fe₈C₁), então atomizar uma liga devolve o que ela custou.

| Liga | Composição | Tier |
|---|---|---|
| Aço | Fe₈ C₁ | 1 |
| Bronze | Cu₇ Sn₂ | 1 |
| Latão | Cu₆ Zn₃ | 1 |
| Aço Inoxidável | Fe₆ Cr₂ Ni₁ | 2 |
| Duralumínio | Al₇ Cu₁ Mg₁ | 2 |
| Invar | Fe₆ Ni₃ | 2 |
| Liga de Titânio | Ti₇ Al₁ V₁ | 3 |
| Carbeto de Tungstênio | W₅ C₄ | 3 |
| Superliga | Ni₅ Cr₂ Co₁ Ti₁ | 4 |

A forja também produz os metais puros (estanho, zinco, chumbo, níquel, cobalto, titânio e tungstênio) e o
<ItemLink id="silicon_wafer" /> (Si₉).

## Chapas e blocos de construção

<Row>
  <ItemImage id="steel_ingot" scale="2" />
  <ItemImage id="steel_plate" scale="2" />
  <ItemImage id="steel_block" scale="2" />
</Row>

* 2 lingotes → 2 chapas.
* Todo metal tem bloco, laje, escada e muro (também no cortador de pedras).
* Todos entram nas tags comuns (`c:ingots/steel`, `c:plates/steel`...), então servem nas receitas de outros mods e vice-versa.

## Datapacks

As receitas da forja ficam em `data/<namespace>/atomcraft/alloys/*.json`, então um datapack pode adicionar, trocar ou
remover receitas:

```json
{ "result": "atomcraft:steel_ingot", "count": 1, "elements": { "Fe": 8, "C": 1 }, "energy": 4000, "ticks": 100, "order": 10 }
```
