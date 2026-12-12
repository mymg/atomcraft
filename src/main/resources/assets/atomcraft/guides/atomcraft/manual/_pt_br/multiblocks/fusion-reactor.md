---
navigation:
  parent: multiblocks/multiblocks-index.md
  title: Reator de Fusão
  icon: fusion_reactor
  position: 10
categories:
- multiblocks
- energy
item_ids:
- atomcraft:fusion_reactor
- atomcraft:reactor_casing
- atomcraft:reactor_glass
- atomcraft:magnetic_coil
- atomcraft:central_solenoid
- atomcraft:reactor_port
- atomcraft:containment_module_1
- atomcraft:containment_module_2
- atomcraft:containment_module_3
- atomcraft:injector_module_1
- atomcraft:injector_module_2
- atomcraft:injector_module_3
- atomcraft:recycler_module_1
- atomcraft:recycler_module_2
- atomcraft:recycler_module_3
- atomcraft:ignition_module_1
- atomcraft:ignition_module_2
- atomcraft:ignition_module_3
---

# Reator de Fusão

Um tokamak 7×7×5 que funde **4 H → 1 He** a cada ciclo (10 ticks por padrão) e gera **2.000 FE/t**, até
**25.000 FE/t** com módulos III. Começa frio e aquece até 100% em 5 minutos; o hélio volta para a rede (o dono descobre
o elemento quando ele é produzido pela primeira vez).

<GameScene zoom="2" interactive={true}>
  <Block x="1" y="0" z="0" id="atomcraft:reactor_casing" />
  <Block x="2" y="0" z="0" id="atomcraft:reactor_casing" />
  <Block x="3" y="0" z="0" id="atomcraft:reactor_casing" />
  <Block x="4" y="0" z="0" id="atomcraft:reactor_casing" />
  <Block x="5" y="0" z="0" id="atomcraft:reactor_casing" />
  <Block x="0" y="0" z="1" id="atomcraft:reactor_casing" />
  <Block x="1" y="0" z="1" id="atomcraft:reactor_casing" />
  <Block x="2" y="0" z="1" id="atomcraft:reactor_casing" />
  <Block x="3" y="0" z="1" id="atomcraft:reactor_casing" />
  <Block x="4" y="0" z="1" id="atomcraft:reactor_casing" />
  <Block x="5" y="0" z="1" id="atomcraft:reactor_casing" />
  <Block x="6" y="0" z="1" id="atomcraft:reactor_casing" />
  <Block x="0" y="0" z="2" id="atomcraft:reactor_casing" />
  <Block x="1" y="0" z="2" id="atomcraft:reactor_casing" />
  <Block x="2" y="0" z="2" id="atomcraft:reactor_casing" />
  <Block x="3" y="0" z="2" id="atomcraft:reactor_casing" />
  <Block x="4" y="0" z="2" id="atomcraft:reactor_casing" />
  <Block x="5" y="0" z="2" id="atomcraft:reactor_casing" />
  <Block x="6" y="0" z="2" id="atomcraft:reactor_casing" />
  <Block x="0" y="0" z="3" id="atomcraft:reactor_casing" />
  <Block x="1" y="0" z="3" id="atomcraft:reactor_casing" />
  <Block x="2" y="0" z="3" id="atomcraft:reactor_casing" />
  <Block x="3" y="0" z="3" id="atomcraft:central_solenoid" />
  <Block x="4" y="0" z="3" id="atomcraft:reactor_casing" />
  <Block x="5" y="0" z="3" id="atomcraft:reactor_casing" />
  <Block x="6" y="0" z="3" id="atomcraft:reactor_casing" />
  <Block x="0" y="0" z="4" id="atomcraft:reactor_casing" />
  <Block x="1" y="0" z="4" id="atomcraft:reactor_casing" />
  <Block x="2" y="0" z="4" id="atomcraft:reactor_casing" />
  <Block x="3" y="0" z="4" id="atomcraft:reactor_casing" />
  <Block x="4" y="0" z="4" id="atomcraft:reactor_casing" />
  <Block x="5" y="0" z="4" id="atomcraft:reactor_casing" />
  <Block x="6" y="0" z="4" id="atomcraft:reactor_casing" />
  <Block x="0" y="0" z="5" id="atomcraft:reactor_casing" />
  <Block x="1" y="0" z="5" id="atomcraft:reactor_casing" />
  <Block x="2" y="0" z="5" id="atomcraft:reactor_casing" />
  <Block x="3" y="0" z="5" id="atomcraft:reactor_casing" />
  <Block x="4" y="0" z="5" id="atomcraft:reactor_casing" />
  <Block x="5" y="0" z="5" id="atomcraft:reactor_casing" />
  <Block x="6" y="0" z="5" id="atomcraft:reactor_casing" />
  <Block x="1" y="0" z="6" id="atomcraft:reactor_casing" />
  <Block x="2" y="0" z="6" id="atomcraft:reactor_casing" />
  <Block x="3" y="0" z="6" id="atomcraft:reactor_casing" />
  <Block x="4" y="0" z="6" id="atomcraft:reactor_casing" />
  <Block x="5" y="0" z="6" id="atomcraft:reactor_casing" />
  <Block x="1" y="1" z="0" id="atomcraft:reactor_casing" />
  <Block x="2" y="1" z="0" id="atomcraft:reactor_casing" />
  <Block x="3" y="1" z="0" id="atomcraft:reactor_casing" />
  <Block x="4" y="1" z="0" id="atomcraft:reactor_casing" />
  <Block x="5" y="1" z="0" id="atomcraft:reactor_casing" />
  <Block x="0" y="1" z="1" id="atomcraft:reactor_casing" />
  <Block x="6" y="1" z="1" id="atomcraft:reactor_casing" />
  <Block x="0" y="1" z="2" id="atomcraft:reactor_casing" />
  <Block x="2" y="1" z="2" id="atomcraft:magnetic_coil" />
  <Block x="3" y="1" z="2" id="atomcraft:magnetic_coil" />
  <Block x="4" y="1" z="2" id="atomcraft:magnetic_coil" />
  <Block x="6" y="1" z="2" id="atomcraft:reactor_casing" />
  <Block x="0" y="1" z="3" id="atomcraft:reactor_casing" />
  <Block x="2" y="1" z="3" id="atomcraft:magnetic_coil" />
  <Block x="3" y="1" z="3" id="atomcraft:central_solenoid" />
  <Block x="4" y="1" z="3" id="atomcraft:magnetic_coil" />
  <Block x="6" y="1" z="3" id="atomcraft:reactor_casing" />
  <Block x="0" y="1" z="4" id="atomcraft:reactor_casing" />
  <Block x="2" y="1" z="4" id="atomcraft:magnetic_coil" />
  <Block x="3" y="1" z="4" id="atomcraft:magnetic_coil" />
  <Block x="4" y="1" z="4" id="atomcraft:magnetic_coil" />
  <Block x="6" y="1" z="4" id="atomcraft:reactor_casing" />
  <Block x="0" y="1" z="5" id="atomcraft:reactor_casing" />
  <Block x="6" y="1" z="5" id="atomcraft:reactor_casing" />
  <Block x="1" y="1" z="6" id="atomcraft:reactor_casing" />
  <Block x="2" y="1" z="6" id="atomcraft:reactor_casing" />
  <Block x="3" y="1" z="6" id="atomcraft:reactor_casing" />
  <Block x="4" y="1" z="6" id="atomcraft:reactor_casing" />
  <Block x="5" y="1" z="6" id="atomcraft:reactor_casing" />
  <Block x="1" y="2" z="0" id="atomcraft:reactor_casing" />
  <Block x="2" y="2" z="0" id="atomcraft:reactor_glass" />
  <Block x="3" y="2" z="0" id="atomcraft:fusion_reactor" p:facing="north" />
  <Block x="4" y="2" z="0" id="atomcraft:reactor_glass" />
  <Block x="5" y="2" z="0" id="atomcraft:reactor_casing" />
  <Block x="0" y="2" z="1" id="atomcraft:reactor_casing" />
  <Block x="6" y="2" z="1" id="atomcraft:reactor_casing" />
  <Block x="0" y="2" z="2" id="atomcraft:reactor_glass" />
  <Block x="2" y="2" z="2" id="atomcraft:magnetic_coil" />
  <Block x="3" y="2" z="2" id="atomcraft:magnetic_coil" />
  <Block x="4" y="2" z="2" id="atomcraft:magnetic_coil" />
  <Block x="6" y="2" z="2" id="atomcraft:reactor_glass" />
  <Block x="0" y="2" z="3" id="atomcraft:reactor_casing" />
  <Block x="2" y="2" z="3" id="atomcraft:magnetic_coil" />
  <Block x="3" y="2" z="3" id="atomcraft:central_solenoid" />
  <Block x="4" y="2" z="3" id="atomcraft:magnetic_coil" />
  <Block x="6" y="2" z="3" id="atomcraft:reactor_casing" />
  <Block x="0" y="2" z="4" id="atomcraft:reactor_glass" />
  <Block x="2" y="2" z="4" id="atomcraft:magnetic_coil" />
  <Block x="3" y="2" z="4" id="atomcraft:magnetic_coil" />
  <Block x="4" y="2" z="4" id="atomcraft:magnetic_coil" />
  <Block x="6" y="2" z="4" id="atomcraft:reactor_glass" />
  <Block x="0" y="2" z="5" id="atomcraft:reactor_casing" />
  <Block x="6" y="2" z="5" id="atomcraft:reactor_casing" />
  <Block x="1" y="2" z="6" id="atomcraft:reactor_casing" />
  <Block x="2" y="2" z="6" id="atomcraft:reactor_glass" />
  <Block x="3" y="2" z="6" id="atomcraft:reactor_casing" />
  <Block x="4" y="2" z="6" id="atomcraft:reactor_glass" />
  <Block x="5" y="2" z="6" id="atomcraft:reactor_casing" />
  <Block x="1" y="3" z="0" id="atomcraft:reactor_casing" />
  <Block x="2" y="3" z="0" id="atomcraft:reactor_casing" />
  <Block x="3" y="3" z="0" id="atomcraft:reactor_casing" />
  <Block x="4" y="3" z="0" id="atomcraft:reactor_casing" />
  <Block x="5" y="3" z="0" id="atomcraft:reactor_casing" />
  <Block x="0" y="3" z="1" id="atomcraft:reactor_casing" />
  <Block x="6" y="3" z="1" id="atomcraft:reactor_casing" />
  <Block x="0" y="3" z="2" id="atomcraft:reactor_casing" />
  <Block x="2" y="3" z="2" id="atomcraft:magnetic_coil" />
  <Block x="3" y="3" z="2" id="atomcraft:magnetic_coil" />
  <Block x="4" y="3" z="2" id="atomcraft:magnetic_coil" />
  <Block x="6" y="3" z="2" id="atomcraft:reactor_casing" />
  <Block x="0" y="3" z="3" id="atomcraft:reactor_casing" />
  <Block x="2" y="3" z="3" id="atomcraft:magnetic_coil" />
  <Block x="3" y="3" z="3" id="atomcraft:central_solenoid" />
  <Block x="4" y="3" z="3" id="atomcraft:magnetic_coil" />
  <Block x="6" y="3" z="3" id="atomcraft:reactor_casing" />
  <Block x="0" y="3" z="4" id="atomcraft:reactor_casing" />
  <Block x="2" y="3" z="4" id="atomcraft:magnetic_coil" />
  <Block x="3" y="3" z="4" id="atomcraft:magnetic_coil" />
  <Block x="4" y="3" z="4" id="atomcraft:magnetic_coil" />
  <Block x="6" y="3" z="4" id="atomcraft:reactor_casing" />
  <Block x="0" y="3" z="5" id="atomcraft:reactor_casing" />
  <Block x="6" y="3" z="5" id="atomcraft:reactor_casing" />
  <Block x="1" y="3" z="6" id="atomcraft:reactor_casing" />
  <Block x="2" y="3" z="6" id="atomcraft:reactor_casing" />
  <Block x="3" y="3" z="6" id="atomcraft:reactor_casing" />
  <Block x="4" y="3" z="6" id="atomcraft:reactor_casing" />
  <Block x="5" y="3" z="6" id="atomcraft:reactor_casing" />
  <Block x="1" y="4" z="0" id="atomcraft:reactor_casing" />
  <Block x="2" y="4" z="0" id="atomcraft:reactor_casing" />
  <Block x="3" y="4" z="0" id="atomcraft:reactor_casing" />
  <Block x="4" y="4" z="0" id="atomcraft:reactor_casing" />
  <Block x="5" y="4" z="0" id="atomcraft:reactor_casing" />
  <Block x="0" y="4" z="1" id="atomcraft:reactor_casing" />
  <Block x="1" y="4" z="1" id="atomcraft:reactor_casing" />
  <Block x="2" y="4" z="1" id="atomcraft:reactor_casing" />
  <Block x="3" y="4" z="1" id="atomcraft:reactor_casing" />
  <Block x="4" y="4" z="1" id="atomcraft:reactor_casing" />
  <Block x="5" y="4" z="1" id="atomcraft:reactor_casing" />
  <Block x="6" y="4" z="1" id="atomcraft:reactor_casing" />
  <Block x="0" y="4" z="2" id="atomcraft:reactor_casing" />
  <Block x="1" y="4" z="2" id="atomcraft:reactor_casing" />
  <Block x="2" y="4" z="2" id="atomcraft:reactor_casing" />
  <Block x="3" y="4" z="2" id="atomcraft:reactor_casing" />
  <Block x="4" y="4" z="2" id="atomcraft:reactor_casing" />
  <Block x="5" y="4" z="2" id="atomcraft:reactor_casing" />
  <Block x="6" y="4" z="2" id="atomcraft:reactor_casing" />
  <Block x="0" y="4" z="3" id="atomcraft:reactor_casing" />
  <Block x="1" y="4" z="3" id="atomcraft:reactor_casing" />
  <Block x="2" y="4" z="3" id="atomcraft:reactor_casing" />
  <Block x="3" y="4" z="3" id="atomcraft:central_solenoid" />
  <Block x="4" y="4" z="3" id="atomcraft:reactor_casing" />
  <Block x="5" y="4" z="3" id="atomcraft:reactor_casing" />
  <Block x="6" y="4" z="3" id="atomcraft:reactor_casing" />
  <Block x="0" y="4" z="4" id="atomcraft:reactor_casing" />
  <Block x="1" y="4" z="4" id="atomcraft:reactor_casing" />
  <Block x="2" y="4" z="4" id="atomcraft:reactor_casing" />
  <Block x="3" y="4" z="4" id="atomcraft:reactor_casing" />
  <Block x="4" y="4" z="4" id="atomcraft:reactor_casing" />
  <Block x="5" y="4" z="4" id="atomcraft:reactor_casing" />
  <Block x="6" y="4" z="4" id="atomcraft:reactor_casing" />
  <Block x="0" y="4" z="5" id="atomcraft:reactor_casing" />
  <Block x="1" y="4" z="5" id="atomcraft:reactor_casing" />
  <Block x="2" y="4" z="5" id="atomcraft:reactor_casing" />
  <Block x="3" y="4" z="5" id="atomcraft:reactor_casing" />
  <Block x="4" y="4" z="5" id="atomcraft:reactor_casing" />
  <Block x="5" y="4" z="5" id="atomcraft:reactor_casing" />
  <Block x="6" y="4" z="5" id="atomcraft:reactor_casing" />
  <Block x="1" y="4" z="6" id="atomcraft:reactor_casing" />
  <Block x="2" y="4" z="6" id="atomcraft:reactor_casing" />
  <Block x="3" y="4" z="6" id="atomcraft:reactor_casing" />
  <Block x="4" y="4" z="6" id="atomcraft:reactor_casing" />
  <Block x="5" y="4" z="6" id="atomcraft:reactor_casing" />
  <IsometricCamera yaw="195" pitch="30" />
</GameScene>

O hélio é usado no <ItemLink id="superconducting_wire" />, pelo <ItemLink id="teleporter" /> e pelo Chip de Criogenia (veja
[Abas Laterais e Upgrades](../mechanics/upgrades.md)).

## Estrutura

* Camadas de baixo e de cima: 7×7 com os cantos recortados, de <ItemLink id="reactor_casing" />, com o
  <ItemLink id="central_solenoid" /> no meio.
* As três camadas do meio: um anel de carcaças, um canal de plasma vazio e 8 <ItemLink id="magnetic_coil" />s em volta
  do solenoide. Na camada central, o <ItemLink id="reactor_glass" /> pode ir nos lugares marcados (ou carcaças).
* O controlador <ItemLink id="fusion_reactor" /> fica no meio da parede da frente da camada central, virado para fora.
* <ItemLink id="reactor_port" />s podem ficar no lugar de qualquer carcaça. Elas ligam o reator à rede de elementos
  (hidrogênio entra, hélio sai) e entregam energia a cabos de qualquer mod.

A camada central, vista de cima:

<GameScene zoom="3" interactive={true}>
  <Block x="1" y="0" z="0" id="atomcraft:reactor_casing" />
  <Block x="2" y="0" z="0" id="atomcraft:reactor_glass" />
  <Block x="3" y="0" z="0" id="atomcraft:fusion_reactor" p:facing="north" />
  <Block x="4" y="0" z="0" id="atomcraft:reactor_glass" />
  <Block x="5" y="0" z="0" id="atomcraft:reactor_casing" />
  <Block x="0" y="0" z="1" id="atomcraft:reactor_casing" />
  <Block x="6" y="0" z="1" id="atomcraft:reactor_casing" />
  <Block x="0" y="0" z="2" id="atomcraft:reactor_glass" />
  <Block x="2" y="0" z="2" id="atomcraft:magnetic_coil" />
  <Block x="3" y="0" z="2" id="atomcraft:magnetic_coil" />
  <Block x="4" y="0" z="2" id="atomcraft:magnetic_coil" />
  <Block x="6" y="0" z="2" id="atomcraft:reactor_glass" />
  <Block x="0" y="0" z="3" id="atomcraft:reactor_casing" />
  <Block x="2" y="0" z="3" id="atomcraft:magnetic_coil" />
  <Block x="3" y="0" z="3" id="atomcraft:central_solenoid" />
  <Block x="4" y="0" z="3" id="atomcraft:magnetic_coil" />
  <Block x="6" y="0" z="3" id="atomcraft:reactor_casing" />
  <Block x="0" y="0" z="4" id="atomcraft:reactor_glass" />
  <Block x="2" y="0" z="4" id="atomcraft:magnetic_coil" />
  <Block x="3" y="0" z="4" id="atomcraft:magnetic_coil" />
  <Block x="4" y="0" z="4" id="atomcraft:magnetic_coil" />
  <Block x="6" y="0" z="4" id="atomcraft:reactor_glass" />
  <Block x="0" y="0" z="5" id="atomcraft:reactor_casing" />
  <Block x="6" y="0" z="5" id="atomcraft:reactor_casing" />
  <Block x="1" y="0" z="6" id="atomcraft:reactor_casing" />
  <Block x="2" y="0" z="6" id="atomcraft:reactor_glass" />
  <Block x="3" y="0" z="6" id="atomcraft:reactor_casing" />
  <Block x="4" y="0" z="6" id="atomcraft:reactor_glass" />
  <Block x="5" y="0" z="6" id="atomcraft:reactor_casing" />
  <IsometricCamera yaw="195" pitch="60" />
</GameScene>

O holograma do **Mostrar estrutura** marca com contorno vermelho os lugares que precisam ficar vazios.

## Módulos

A aba lateral tem 4 slots; só o maior nível de cada tipo vale.

| Módulo | I | II | III |
|---|---|---|---|
| Confinamento Magnético (energia por fusão) | +100% | +200% | +400% |
| Injetor de Combustível (duração do ciclo) | 8 ticks | 6 ticks | 4 ticks |
| Reciclador de Hidrogênio (chance de devolver 1 H) | 25% | 50% | 75% |
| Ignição a Plasma (aquecimento; padrão 5 min) | 2 min | 1 min | 30 s |

As schematics dos módulos são fabricadas no <ItemLink id="synthesizer" /> e aparecem em baús: nível I em fortalezas do
Nether e bastiões, nível II em bastiões e cidades do End, nível III em cidades do End e **cidades ancestrais**.

<RecipeFor id="fusion_reactor" />
