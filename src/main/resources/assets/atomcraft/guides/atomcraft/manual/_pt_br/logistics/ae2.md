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

Com o AE2 instalado aparece a **Interface ME Atômica**. Encoste um cabo do AE2 em um lado e um
<ItemLink id="atomic_cable" /> (ou um drive ou máquina da rede atômica) em outro. Ela usa 1 canal.

## Elementos nos terminais

Os elementos da rede atômica aparecem nos terminais do AE2 como um recurso próprio ("Elementos", com o selo de cada
elemento), contados em átomos. Dá para tirar e pôr por lá. Se eles não aparecerem, confira o botão de tipos (itens,
fluidos, elementos) na lateral do terminal.

## Autocrafting sem padrão

A interface anuncia ao AE2 o que as máquinas da rede atômica sabem fazer, com os elementos como ingredientes:

* itens **pesquisados** pelo dono da interface → um **Replicador** livre da rede (respeitando o nível dele);
* **ligas** → uma **Forja de Ligas** livre;
* o que estiver na biblioteca de um **Sintetizador** livre.

O AE2 calcula, pede, a máquina faz e o item volta para o ME sozinho. A lista atualiza a cada 5 s.

## Padrões de processamento com elementos

No Terminal de Codificação de Padrões, o "+" das receitas do JEI (Forja de Ligas, Sintetizador...) põe os elementos com
a quantidade nos slots do padrão; também dá para arrastar um elemento do JEI para um slot.

Clique na interface para ver se ela está ligada ao AE2 e ao armazenamento, quantas receitas anuncia e quantos pedidos
estão em andamento.
