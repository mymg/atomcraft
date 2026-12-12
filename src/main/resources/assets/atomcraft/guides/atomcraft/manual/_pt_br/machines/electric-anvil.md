---
navigation:
  parent: machines/machines-index.md
  title: Bigorna Elétrica
  icon: electric_anvil
  position: 90
categories:
- machines
item_ids:
- atomcraft:electric_anvil
- atomcraft:xp_saver_anvil_module_1
- atomcraft:xp_saver_anvil_module_2
- atomcraft:xp_saver_anvil_module_3
- atomcraft:no_limit_anvil_module
- atomcraft:no_penalty_anvil_module
- atomcraft:element_repair_anvil_module
---

# Bigorna Elétrica

<BlockImage id="electric_anvil" scale="3" />

Uma bigorna que **nunca quebra**. Funciona como a bigorna vanilla (consertar, juntar encantamentos e renomear,
pagando níveis de experiência), mas cada operação também gasta energia da bateria dela (500.000 FE, carregada pelo
<ItemLink id="atomic_cable" /> ou pelos cabos de qualquer mod):

**2.000 FE + 1.000 FE por nível** do custo da operação. O painel à direita mostra a energia guardada e quanto a
operação atual vai gastar (vermelho = não tem o suficiente).

## Módulos

O painel à direita tem **6 slots de módulos** (Shift-clique coloca e tira). Só o maior nível de cada módulo vale.

| Módulo | Efeito |
|---|---|
| <ItemLink id="xp_saver_anvil_module_1" /> / II / III | Custo em níveis −25% / −50% / −75% (mínimo 1) |
| <ItemLink id="no_limit_anvil_module" /> | Sem o limite de "Caro demais!" nos 40 níveis |
| <ItemLink id="no_penalty_anvil_module" /> | O item não fica mais caro a cada uso |
| <ItemLink id="element_repair_anvil_module" /> | Com o slot da direita vazio, conserta o item com os elementos do material de reparo dele, tirados da rede |

O **Reparo com Elementos** monta o material de reparo que falta (diamantes para uma espada de diamante, ferro para
ferramentas de ferro…) direto dos elementos guardados na rede da bigorna, respeitando as reservas do Terminal. Precisa
de uma rede ligada por um <ItemLink id="atomic_cable" /> ou um <ItemLink id="drive" /> encostado.

Energia e níveis são configuráveis (`anvil*` na config).

<RecipeFor id="electric_anvil" />

<RecipeFor id="xp_saver_anvil_module_1" />

<RecipeFor id="xp_saver_anvil_module_2" />

<RecipeFor id="xp_saver_anvil_module_3" />

<RecipeFor id="no_limit_anvil_module" />

<RecipeFor id="no_penalty_anvil_module" />

<RecipeFor id="element_repair_anvil_module" />
