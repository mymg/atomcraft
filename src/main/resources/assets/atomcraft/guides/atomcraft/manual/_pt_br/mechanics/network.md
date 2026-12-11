---
navigation:
  parent: mechanics/mechanics-index.md
  title: A Rede de Elementos
  icon: drive
  position: 20
item_ids:
- atomcraft:atomic_cable
---

# A Rede de Elementos

Máquinas, <ItemLink id="drive" />s e <ItemLink id="atomic_cable" />s que se encostam formam uma **rede**, como no
Applied Energistics. Toda máquina da rede pode guardar e tirar elementos de qualquer disco em qualquer drive.

<GameScene zoom="4" interactive={true}>
  <Block id="atomcraft:drive" />
  <Block x="1" id="atomcraft:atomic_cable" />
  <Block x="2" id="atomcraft:atomic_cable" />
  <Block x="3" id="atomcraft:atomizer" />
  <Block x="2" z="1" id="atomcraft:terminal" />
  <IsometricCamera yaw="195" pitch="30" />
</GameScene>

## Cabo Atômico

* Liga máquinas e drives numa rede só.
* Leva energia: os geradores alimentam todas as máquinas da rede, e as células de energia carregam e abastecem a rede.
* Também se liga a cabos FE de outros mods.

<RecipeFor id="atomic_cable" />

## Discos

Os elementos ficam guardados **no próprio item do disco**, então dá para tirar um disco do drive e levar para outra base.
Os níveis maiores guardam mais átomos:

<Row>
  <ItemImage id="element_disk_16k" scale="2" />
  <ItemImage id="element_disk_64k" scale="2" />
  <ItemImage id="element_disk_256k" scale="2" />
  <ItemImage id="element_disk_1m" scale="2" />
</Row>

### Partição

Clique com o botão direito segurando um disco para abrir a **partição**: escolha quais elementos (já descobertos) o
disco aceita e um limite opcional para cada um. Sem nada marcado, o disco aceita tudo. Na hora de guardar, os elementos
vão primeiro para os discos particionados para eles, depois para discos que já têm aquele elemento e por fim para
qualquer disco livre.

## Controlando a rede

O <ItemLink id="terminal" /> define uma **reserva mínima** para cada elemento e uma **prioridade** para cada máquina.
