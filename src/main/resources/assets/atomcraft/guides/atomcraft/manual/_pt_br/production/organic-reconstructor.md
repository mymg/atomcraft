---
navigation:
  parent: production/production-index.md
  title: Reconstrutor Orgânico
  icon: organic_reconstructor
  position: 30
categories:
- machines
item_ids:
- atomcraft:organic_reconstructor
- atomcraft:bio_scanner
- atomcraft:simulation_upgrade
- atomcraft:simulation_upgrade_schematic
---

# Reconstrutor Orgânico

<BlockImage id="organic_reconstructor" scale="4" />

Recria mobs (passivos e agressivos) a partir dos elementos da rede.

## Scanner Biológico

<ItemImage id="bio_scanner" scale="2" />

Clique direito num mob com o <ItemLink id="bio_scanner" /> para aprender a composição dele (aparece no chat). Basta uma vez
por tipo de mob. Ficam de fora os chefes: Ender Dragon, Wither, Guardião Ancião e Warden (tag
`atomcraft:reconstructor_blacklist`, dá para mudar por datapack).

## Custo

* Uma base orgânica (C, H, O, N, Ca, P, S, Na, K) proporcional ao tamanho do mob, mais o máximo que os drops dele
  renderiam com Pilhagem III. Recriar um mob sempre custa mais do que os drops devolvem no Atomizador.
* Energia e tempo crescem com a vida do mob (10.000 FE + 2.000 por ponto de vida).

## Área de spawn

Escolha o mob na grade; ele nasce **vivo** num lugar livre da **área de spawn** (dá XP e drops normais ao morrer).

* A área começa no bloco acima da máquina. Na aba "Área de spawn" você muda o tamanho (1–9 em cada eixo, padrão 3×2×3) e
  o deslocamento (−8 a 8; Shift muda de 4 em 4), e liga um **holograma** com o contorno da área.
* Mobs largos (aranha) podem passar um pouco da área, desde que não batam em blocos.
* Para quando não há lugar livre ou já há 16 mobs daquele tipo na área e em volta (configurável).

## Chip de Simulação

<ItemImage id="simulation_upgrade" scale="2" />

Com um <ItemLink id="simulation_upgrade" /> instalado (1 basta), em vez de criar o mob a máquina simula a morte dele e põe
os drops na saída (9 slots, sai por cano ou funil). É feito no <ItemLink id="synthesizer" /> com Estelário, Enderium,
Sculkio, ouro e silício; a schematic aparece nos Caches dos Laboratórios de Pesquisa do Fim (4% em cada, 30% no Cache
raro). A máquina também aceita chips de **Velocidade** e **Eficiência**.

<RecipeFor id="bio_scanner" />
<RecipeFor id="organic_reconstructor" />
