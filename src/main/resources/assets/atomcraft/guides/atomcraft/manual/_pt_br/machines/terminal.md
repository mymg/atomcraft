---
navigation:
  parent: machines/machines-index.md
  title: Terminal de Elementos
  icon: terminal
  position: 50
categories:
- machines
item_ids:
- atomcraft:terminal
---

# Terminal de Elementos

<BlockImage id="terminal" scale="4" />

O Terminal é o painel de controle da rede. Os botões embaixo, à esquerda, trocam entre duas abas.

## Elementos

Tudo o que está guardado na rede, organizado como uma tabela periódica.

* Clique num elemento para definir a **reserva mínima** dele (botões −1k … +1k; Shift ×10; 0 zera).
* Máquinas e o AE2 nunca usam o que está abaixo da reserva, então dá para guardar hidrogênio para o jetpack ou carbono
  para a comida.
* Elementos com reserva ganham um canto laranja (vermelho se o estoque já está abaixo dela).
* Com vários terminais na mesma rede, vale a maior reserva de cada elemento.

## Máquinas

Todas as máquinas conectadas à rede, com posição, status e **prioridade** (−9 a +9; Shift ±5).

* Quando uma máquina de prioridade maior fica sem um elemento, as de prioridade menor esperam até ela conseguir.
* Máquinas com a mesma prioridade não bloqueiam umas às outras.
* **Clique nas coordenadas** para destacar a máquina no mundo por 20 segundos, visível através das paredes.

<RecipeFor id="terminal" />
