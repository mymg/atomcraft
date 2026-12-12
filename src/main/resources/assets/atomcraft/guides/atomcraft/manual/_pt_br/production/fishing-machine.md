---
navigation:
  parent: production/production-index.md
  title: Máquina de Pesca
  icon: fishing_machine
  position: 10
categories:
- machines
item_ids:
- atomcraft:fishing_machine
---

# Máquina de Pesca

<BlockImage id="fishing_machine" scale="4" />

Pesca sozinha, como um jogador com a vara que estiver no slot. A máquina fica **em cima da água** (encostada na
superfície ou com até 2 blocos de ar entre elas) e a "boia" é a água-fonte logo abaixo dela.

## Águas abertas

Se a boia estiver em **águas abertas**, saem tesouros; senão, só peixes e lixo. Águas abertas: uma área 5×5 em volta da
boia, com 2 de fundo (água-fonte) e a camada logo acima da água livre (ar ou vitória-régia). A coluna da própria máquina
não conta, então cabos e canos em cima dela não atrapalham.

## Vara e isca

* A vara conta inteira: Sorte do Mar, Isca, Inquebrável e **Remendo** (a experiência de cada fisgada conserta a vara).
  Cada fisgada gasta 1 de durabilidade. Aceita qualquer vara, de qualquer mod.
* **Isca** (opcional, tag `atomcraft:fishing_bait`: carne podre, olho de aranha, bagas brilhantes e a minhoca do
  Aquaculture se estiver instalado): +1 de sorte e 5 s a menos de espera; gasta 1 por fisgada.
* A espera é igual à do vanilla (100–600 ticks mais a mordida): a isca encurta, a chuva acelera, sem céu atrasa.

## Detalhes

* Usa a tabela de loot `minecraft:gameplay/fishing`, os modificadores globais de loot e o evento de pesca do NeoForge,
  então mods que mudam a pesca também valem para a máquina.
* Gasta 20 FE/t enquanto espera. Aceita chips de **Velocidade** e **Eficiência**.
* Vara e isca entram por cima ou pelos lados; o pescado sai pela mesma face (3×3 de saída).

<RecipeFor id="fishing_machine" />
