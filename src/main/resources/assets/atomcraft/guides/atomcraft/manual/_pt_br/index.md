---
navigation:
  title: Bem-vindo
  icon: atomizer
  position: 0
---

# AtomCraft

No AtomCraft **todo item tem uma composição química**. Você decompõe itens em elementos, guarda esses elementos
em discos, pesquisa os itens que quer e os reconstrói a partir dos átomos guardados.

<GameScene zoom="4" interactive={true}>
  <Block id="atomcraft:combustion_generator" />
  <Block x="1" id="atomcraft:atomic_cable" />
  <Block x="2" id="atomcraft:drive" />
  <Block x="2" z="1" id="atomcraft:atomizer" />
  <Block x="3" id="atomcraft:terminal" />
  <IsometricCamera yaw="195" pitch="30" />
</GameScene>

## Como funciona

1. **Monte a rede.** Um <ItemLink id="drive" /> com pelo menos um disco guarda os elementos. Máquinas, drives e
   <ItemLink id="atomic_cable" /> que se encostam formam uma única rede.
2. **Atomize.** O <ItemLink id="atomizer" /> decompõe itens em elementos e manda tudo para os discos.
3. **Pesquise.** O <ItemLink id="analyzer" /> consome amostras de um item para colocá-lo na sua biblioteca.
4. **Replique.** O <ItemLink id="replicator" /> reconstrói itens pesquisados com os elementos e a energia da rede.

## Como usar este guia

* A barra lateral à esquerda lista todas as páginas.
* Segure **[G]** sobre qualquer item do AtomCraft (no inventário, no JEI ou numa receita) para ir à página dele.
* As cenas giram com clique esquerdo e arrastar, e se movem com clique direito e arrastar.

<SubPages />
