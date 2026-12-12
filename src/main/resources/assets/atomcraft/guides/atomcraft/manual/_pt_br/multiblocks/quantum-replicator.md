---
navigation:
  parent: multiblocks/multiblocks-index.md
  title: Replicador Quântico
  icon: quantum_replicator
  position: 20
categories:
- multiblocks
- machines
item_ids:
- atomcraft:quantum_replicator
- atomcraft:quantum_casing
- atomcraft:quantum_glass
- atomcraft:quantum_core
---

# Replicador Quântico

Um replicador 3×3×3 **sem limite de complexidade**: faz qualquer item pesquisado, inclusive com elementos exóticos.

<GameScene zoom="4" interactive={true}>
  <Block x="0" y="0" z="0" id="atomcraft:quantum_casing" />
  <Block x="1" y="0" z="0" id="atomcraft:quantum_replicator" p:facing="north" />
  <Block x="2" y="0" z="0" id="atomcraft:quantum_casing" />
  <Block x="0" y="0" z="1" id="atomcraft:quantum_casing" />
  <Block x="1" y="0" z="1" id="atomcraft:quantum_casing" />
  <Block x="2" y="0" z="1" id="atomcraft:quantum_casing" />
  <Block x="0" y="0" z="2" id="atomcraft:quantum_casing" />
  <Block x="1" y="0" z="2" id="atomcraft:quantum_casing" />
  <Block x="2" y="0" z="2" id="atomcraft:quantum_casing" />
  <Block x="0" y="1" z="0" id="atomcraft:quantum_casing" />
  <Block x="1" y="1" z="0" id="atomcraft:quantum_glass" />
  <Block x="2" y="1" z="0" id="atomcraft:quantum_casing" />
  <Block x="0" y="1" z="1" id="atomcraft:quantum_glass" />
  <Block x="1" y="1" z="1" id="atomcraft:quantum_core" />
  <Block x="2" y="1" z="1" id="atomcraft:quantum_glass" />
  <Block x="0" y="1" z="2" id="atomcraft:quantum_casing" />
  <Block x="1" y="1" z="2" id="atomcraft:quantum_glass" />
  <Block x="2" y="1" z="2" id="atomcraft:quantum_casing" />
  <Block x="0" y="2" z="0" id="atomcraft:quantum_casing" />
  <Block x="1" y="2" z="0" id="atomcraft:quantum_casing" />
  <Block x="2" y="2" z="0" id="atomcraft:quantum_casing" />
  <Block x="0" y="2" z="1" id="atomcraft:quantum_casing" />
  <Block x="1" y="2" z="1" id="atomcraft:quantum_casing" />
  <Block x="2" y="2" z="1" id="atomcraft:quantum_casing" />
  <Block x="0" y="2" z="2" id="atomcraft:quantum_casing" />
  <Block x="1" y="2" z="2" id="atomcraft:quantum_casing" />
  <Block x="2" y="2" z="2" id="atomcraft:quantum_casing" />
  <IsometricCamera yaw="195" pitch="30" />
</GameScene>

## Estrutura

O controlador <ItemLink id="quantum_replicator" /> fica no meio da face da frente da **camada de baixo**; a estrutura
fica atrás dele.

* Camada de baixo: <ItemLink id="quantum_casing" />. As carcaças do meio das outras três faces são os **pontos de
  conexão**.
* Camada do meio: carcaças nos 4 cantos, <ItemLink id="quantum_glass" /> no meio das faces (ou carcaça) e o
  <ItemLink id="quantum_core" /> no centro.
* Camada de cima: 9 carcaças.

Cabos só ligam no controlador e nos 3 pontos de conexão. Um <ItemLink id="atomic_cable" /> num ponto de conexão põe o
replicador na rede (elementos e energia), e canos de itens retiram os itens replicados por ele. Formado, os blocos
somem e aparece o modelo do replicador, animado enquanto replica.

<RecipeFor id="quantum_replicator" />
