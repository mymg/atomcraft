---
navigation:
  parent: logistics/logistics-index.md
  title: Fluidos
  icon: pump
  position: 20
item_ids:
- atomcraft:pump
- atomcraft:basic_fluid_tank
- atomcraft:advanced_fluid_tank
- atomcraft:elite_fluid_tank
- atomcraft:ultimate_fluid_tank
- atomcraft:basic_fluid_pipe
- atomcraft:advanced_fluid_pipe
- atomcraft:elite_fluid_pipe
- atomcraft:ultimate_fluid_pipe
---

# Fluidos

## Tanque de Fluidos

<Row>
  <BlockImage id="basic_fluid_tank" scale="2" />
  <BlockImage id="advanced_fluid_tank" scale="2" />
  <BlockImage id="elite_fluid_tank" scale="2" />
  <BlockImage id="ultimate_fluid_tank" scale="2" />
</Row>

| Nível | Capacidade |
|---|---|
| Básico | 32.000 mB |
| Avançado | 64.000 mB |
| Elite | 128.000 mB |
| Supremo | 256.000 mB |

* Guarda um fluido. Clique com um balde para encher ou esvaziar; com a mão vazia, mostra o conteúdo.
* Um tanque em cima de outro despeja nele. Quebrado, o fluido fica no item.
* Agachado + clique no ar troca o item entre o modo **Bloco** (coloca o tanque) e o modo **Balde** (pega e coloca
  fontes de fluido, 1 balde por clique, e enche ou esvazia blocos com fluido).

## Bomba

<BlockImage id="pump" scale="3" />

Puxa as fontes de fluido de baixo dela (o lago inteiro, até 32 blocos de distância) gastando 200 FE por balde, e empurra
o fluido para os canos, tanques e máquinas em volta. Cabos de energia e de elementos só conectam nas **laterais**
(esquerda e direita).

* Coleta primeiro as fontes **mais baixas** e, na mesma altura, as **mais distantes**, então o bloco logo abaixo dela é
  o último a secar.
* **Fontes infinitas**: a água não é removida (como um poço), e lagos de outros fluidos com **1.000 fontes ou mais**
  também contam como infinitos. A tela mostra "Fonte infinita".
* Botão **Limpar área**: remove tudo, inclusive água e lagos grandes, para secar uma área para construir.
* Aceita chips de **Velocidade**.

## Canos de Fluido

| Nível | Vazão |
|---|---|
| Básico | 250 mB/t |
| Avançado | 1.000 mB/t |
| Elite | 4.000 mB/t |
| Supremo | 16.000 mB/t |

* Os canos se ligam a canos do mesmo nível e a qualquer bloco com fluido (de qualquer mod).
* Cada lado encostado num bloco **entrega** fluido a ele. Para **tirar** fluido de um bloco, use agachado + mão vazia
  nesse lado (aparece um aro laranja). Repetindo, o lado fica desligado e depois volta ao normal.
* Os canos não guardam fluido: a cada tick movem até a vazão direto da origem para os destinos.

<RecipeFor id="pump" />
<RecipeFor id="basic_fluid_tank" />
<RecipeFor id="basic_fluid_pipe" />
