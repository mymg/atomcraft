---
navigation:
  parent: mechanics/mechanics-index.md
  title: Abas Laterais e Upgrades
  icon: speed_upgrade
  position: 30
item_ids:
- atomcraft:speed_upgrade
- atomcraft:efficiency_upgrade
- atomcraft:cryo_upgrade
---

# Abas Laterais e Upgrades

As interfaces das máquinas têm abas do lado direito:

* **Ligar/desligar**: verde ligada, vermelho desligada. Um gerador desligado para de queimar, mas continua entregando a
  energia guardada.
* **Redstone**: sempre ligada, só com sinal, só sem sinal, ou pulso (cada pulso liga ou desliga).
* **Informações**: o dono da máquina.
* **Upgrades**: 2 slots para **chips**, até 8 de cada tipo por máquina.

## Chips

<Row>
  <ItemImage id="speed_upgrade" scale="2" />
  <ItemImage id="efficiency_upgrade" scale="2" />
  <ItemImage id="cryo_upgrade" scale="2" />
</Row>

* **Velocidade**: cada operação leva 1/(1+n) do tempo, e o custo de energia sobe 25% por chip. Nos geradores, a geração
  por tick sobe 50% por chip.
* **Eficiência**: o custo de energia cai 20% por chip (acumulativo). Nos geradores, cada chip rende +25% de energia por
  combustível.

* **Criogenia**: resfria a máquina com hélio da rede. Cada chip vale meio chip de Velocidade (+50% de velocidade)
  **sem** o custo extra de energia. Enquanto a máquina trabalha, gasta 1 hélio por chip a cada 10 s; sem hélio, o chip
  não faz nada. Geradores e a Bomba não aceitam.

Os chips de Velocidade e Eficiência são uma **tecnologia perdida**: só o <ItemLink id="synthesizer" /> sabe fabricá-los, e só enquanto tiver a
**schematic** correspondente. As schematics aparecem em baús de vilas, fortalezas do Nether, bastiões e cidades do End. O
Chip de Criogenia é feito na bancada: um chip de Eficiência, 4 <ItemLink id="superconducting_wire" />s, gelo azul e uma
placa de circuito.

<RecipeFor id="cryo_upgrade" />
