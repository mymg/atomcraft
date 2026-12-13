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
- atomcraft:overload_anvil_module
- atomcraft:extraction_anvil_module
- atomcraft:unique_anvil_module
- atomcraft:disintegration_core
- atomcraft:atomic_magnet_core
- atomcraft:transmutation_core
- atomcraft:energy_siphon_core
- atomcraft:quantum_stability_core
- atomcraft:electric_self_repair_core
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
| <ItemLink id="overload_anvil_module" /> | Juntar dois encantamentos no nível máximo passa **1 nível do máximo vanilla** (ex.: Afiação VI); esse nível custa o dobro |
| <ItemLink id="extraction_anvil_module" /> | Item encantado à esquerda + **livro** à direita: passa o primeiro encantamento do item para o livro e o item continua (repita para os próximos) |
| <ItemLink id="unique_anvil_module" /> | Aplica os **Núcleos Únicos** (abaixo) |

O **Reparo com Elementos** monta o material de reparo que falta (diamantes para uma espada de diamante, ferro para
ferramentas de ferro…) direto dos elementos guardados na rede da bigorna, respeitando as reservas do Terminal. Precisa
de uma rede ligada por um <ItemLink id="atomic_cable" /> ou um <ItemLink id="drive" /> encostado.

## Encantamentos únicos

Esses encantamentos só existem pela Bigorna Elétrica: não saem na mesa de encantamento, em baús nem em trocas. Faça o
**Núcleo Único**, coloque o item à esquerda e o núcleo à direita, com o módulo de Encantamentos Únicos instalado
(10 níveis). A Extração devolve um encantamento único como Núcleo.

| Núcleo | Vai em | Efeito |
|---|---|---|
| <ItemLink id="disintegration_core" /> | Ferramentas de mineração | Os blocos quebrados viram elementos na sua rede (precisa de um <ItemLink id="wireless_transmitter" /> com o seu cartão) |
| <ItemLink id="atomic_magnet_core" /> | Ferramentas de mineração | Os drops vão direto para o inventário |
| <ItemLink id="transmutation_core" /> | Ferramentas de mineração | Minérios e minérios brutos já saem fundidos (não junto com Toque Suave) |
| <ItemLink id="energy_siphon_core" /> | Armas | O dano causado recarrega as baterias da armadura vestida (500 FE por ponto de dano) |
| <ItemLink id="quantum_stability_core" /> | Armadura | −25% de dano e empurrão de explosões por peça (4 peças = imune) |
| <ItemLink id="electric_self_repair_core" /> | Qualquer item com durabilidade | Conserta 2 pontos por segundo, gastando 200 FE por ponto das suas baterias ou do Transmissor Sem Fio (não junto com Remendo) |

Com Desintegração e Ímã Atômico na mesma ferramenta, o que vira elemento não chega ao inventário; a Transmutação vem
antes.

Energia e níveis são configuráveis (`anvil*` na config).

<RecipeFor id="electric_anvil" />

<RecipeFor id="xp_saver_anvil_module_1" />

<RecipeFor id="xp_saver_anvil_module_2" />

<RecipeFor id="xp_saver_anvil_module_3" />

<RecipeFor id="no_limit_anvil_module" />

<RecipeFor id="no_penalty_anvil_module" />

<RecipeFor id="element_repair_anvil_module" />

<RecipeFor id="overload_anvil_module" />

<RecipeFor id="extraction_anvil_module" />

<RecipeFor id="unique_anvil_module" />

<RecipeFor id="disintegration_core" />

<RecipeFor id="atomic_magnet_core" />

<RecipeFor id="transmutation_core" />

<RecipeFor id="energy_siphon_core" />

<RecipeFor id="quantum_stability_core" />

<RecipeFor id="electric_self_repair_core" />
