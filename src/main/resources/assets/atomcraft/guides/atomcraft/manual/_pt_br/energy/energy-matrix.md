---
navigation:
  parent: energy/energy-index.md
  title: Matriz de Energia
  icon: energy_matrix
  position: 30
categories:
- energy
- multiblocks
item_ids:
- atomcraft:energy_matrix
- atomcraft:matrix_casing
- atomcraft:matrix_glass
- atomcraft:matrix_core
- atomcraft:matrix_port
---

# Matriz de Energia

Um multibloco 3×5×3 que guarda **480M FE** (3 núcleos × 160M) e movimenta até **256.000 FE/t por interface**.

<GameScene zoom="3" interactive={true}>
  <Block x="0" y="0" z="0" id="atomcraft:matrix_casing" />
  <Block x="1" y="0" z="0" id="atomcraft:energy_matrix" p:facing="north" />
  <Block x="2" y="0" z="0" id="atomcraft:matrix_casing" />
  <Block x="0" y="0" z="1" id="atomcraft:matrix_port" />
  <Block x="1" y="0" z="1" id="atomcraft:matrix_casing" />
  <Block x="2" y="0" z="1" id="atomcraft:matrix_port" />
  <Block x="0" y="0" z="2" id="atomcraft:matrix_casing" />
  <Block x="1" y="0" z="2" id="atomcraft:matrix_port" />
  <Block x="2" y="0" z="2" id="atomcraft:matrix_casing" />
  <Block x="0" y="1" z="0" id="atomcraft:matrix_glass" />
  <Block x="0" y="1" z="1" id="atomcraft:matrix_glass" />
  <Block x="0" y="1" z="2" id="atomcraft:matrix_glass" />
  <Block x="1" y="1" z="0" id="atomcraft:matrix_glass" />
  <Block x="1" y="1" z="1" id="atomcraft:matrix_core" />
  <Block x="1" y="1" z="2" id="atomcraft:matrix_glass" />
  <Block x="2" y="1" z="0" id="atomcraft:matrix_glass" />
  <Block x="2" y="1" z="1" id="atomcraft:matrix_glass" />
  <Block x="2" y="1" z="2" id="atomcraft:matrix_glass" />
  <Block x="0" y="2" z="0" id="atomcraft:matrix_glass" />
  <Block x="0" y="2" z="1" id="atomcraft:matrix_glass" />
  <Block x="0" y="2" z="2" id="atomcraft:matrix_glass" />
  <Block x="1" y="2" z="0" id="atomcraft:matrix_glass" />
  <Block x="1" y="2" z="1" id="atomcraft:matrix_core" />
  <Block x="1" y="2" z="2" id="atomcraft:matrix_glass" />
  <Block x="2" y="2" z="0" id="atomcraft:matrix_glass" />
  <Block x="2" y="2" z="1" id="atomcraft:matrix_glass" />
  <Block x="2" y="2" z="2" id="atomcraft:matrix_glass" />
  <Block x="0" y="3" z="0" id="atomcraft:matrix_glass" />
  <Block x="0" y="3" z="1" id="atomcraft:matrix_glass" />
  <Block x="0" y="3" z="2" id="atomcraft:matrix_glass" />
  <Block x="1" y="3" z="0" id="atomcraft:matrix_glass" />
  <Block x="1" y="3" z="1" id="atomcraft:matrix_core" />
  <Block x="1" y="3" z="2" id="atomcraft:matrix_glass" />
  <Block x="2" y="3" z="0" id="atomcraft:matrix_glass" />
  <Block x="2" y="3" z="1" id="atomcraft:matrix_glass" />
  <Block x="2" y="3" z="2" id="atomcraft:matrix_glass" />
  <Block x="0" y="4" z="0" id="atomcraft:matrix_casing" />
  <Block x="0" y="4" z="1" id="atomcraft:matrix_casing" />
  <Block x="0" y="4" z="2" id="atomcraft:matrix_casing" />
  <Block x="1" y="4" z="0" id="atomcraft:matrix_casing" />
  <Block x="1" y="4" z="1" id="atomcraft:matrix_casing" />
  <Block x="1" y="4" z="2" id="atomcraft:matrix_casing" />
  <Block x="2" y="4" z="0" id="atomcraft:matrix_casing" />
  <Block x="2" y="4" z="1" id="atomcraft:matrix_casing" />
  <Block x="2" y="4" z="2" id="atomcraft:matrix_casing" />
  <IsometricCamera yaw="195" pitch="30" />
</GameScene>

## Estrutura

O controlador <ItemLink id="energy_matrix" /> fica no meio da face da frente da **camada de baixo**; a estrutura fica
atrás dele.

* Base e topo: <ItemLink id="matrix_casing" />. No meio de cada face (3 na base, 4 no topo) pode ir uma
  <ItemLink id="matrix_port" /> no lugar.
* As 3 camadas do meio: <ItemLink id="matrix_glass" /> em volta (8 por camada) e um <ItemLink id="matrix_core" /> no
  centro (3 núcleos empilhados).

Com a estrutura incompleta, a interface lista o que falta e o botão **Mostrar estrutura** projeta um holograma de cada
peça. Formada, os blocos somem e aparece o modelo da matriz; as interfaces continuam visíveis, e a bobina do centro
apaga quando a matriz está vazia.

## Interfaces

Cabos só ligam nas interfaces. Cada uma é de **entrada** (azul), **saída** (laranja, empurra energia para os vizinhos)
ou **entrada/saída** (vermelha, padrão): agachado + clique com a mão vazia troca. Clique normal abre a matriz.

<RecipeFor id="energy_matrix" />
