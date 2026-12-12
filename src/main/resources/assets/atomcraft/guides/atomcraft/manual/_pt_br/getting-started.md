---
navigation:
  title: Primeiros Passos
  icon: combustion_generator
  position: 10
---

# Primeiros Passos

As primeiras máquinas só pedem itens do vanilla e a <ItemLink id="atomic_lens" />, que entra no lugar da ametista em
todas as receitas do AtomCraft (1 fragmento de ametista → 1 lente). Faça nesta ordem:

1. <ItemLink id="combustion_generator" />: queima qualquer coisa com carbono (carvão, troncos, tábuas...) para gerar energia.
2. <ItemLink id="drive" /> e um <ItemLink id="element_disk_16k" />: onde os elementos ficam guardados.
3. <ItemLink id="atomizer" />: decompõe itens em elementos.
4. <ItemLink id="atomic_cable" />: liga tudo numa rede só e leva a energia entre as máquinas.
5. <ItemLink id="terminal" />: mostra tudo o que está guardado na rede como uma tabela periódica.

<GameScene zoom="4" interactive={true}>
  <Block id="atomcraft:combustion_generator" />
  <Block x="1" id="atomcraft:atomic_cable" />
  <Block x="2" id="atomcraft:atomic_cable" />
  <Block x="3" id="atomcraft:drive" />
  <Block x="2" z="1" id="atomcraft:atomizer" />
  <Block x="3" z="1" id="atomcraft:terminal" />
  <IsometricCamera yaw="195" pitch="30" />
</GameScene>

## Descobrindo os elementos

No começo todos os elementos são **desconhecidos**: o carvão aparece como `??₂₄` e o Terminal mostra `?` no lugar
dos símbolos. Atomizar ou analisar um único item revela os elementos que ele contém. A descoberta é por jogador.

## Próximos passos

* Faça **aço** na <ItemLink id="alloy_forge" /> com ferro e carbono tirados direto da rede.
* Chapas de aço e placas de circuito liberam o <ItemLink id="analyzer" /> e o <ItemLink id="replicator" />.
* Os níveis seguintes acompanham as ligas: aço → aço inox e invar → liga de titânio e carbeto de tungstênio → superliga.

<RecipeFor id="atomic_lens" />
<RecipeFor id="combustion_generator" />
<RecipeFor id="drive" />
<RecipeFor id="element_disk_16k" />
<RecipeFor id="atomizer" />
<RecipeFor id="atomic_cable" />
<RecipeFor id="terminal" />
