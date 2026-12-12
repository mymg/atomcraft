---
navigation:
  parent: world/world-index.md
  title: Teleporter
  icon: teleporter
  position: 15
categories:
- machines
item_ids:
- atomcraft:teleporter
---

# Teleporter

<BlockImage id="teleporter" scale="3" />

Leva você até outro Teleporter, em qualquer dimensão, gastando energia e hélio.

## Como usar

1. Dê um **nome** a ele no topo da interface (Enter ou **Salvar**).
2. Escolha **Público** (todos os jogadores veem) ou **Privado** (só você).
3. Escolha um destino na lista (os seus primeiro, depois os públicos) e clique em **Teleportar**, ou dê um clique duplo.

Você chega em cima do Teleporter de destino, que precisa de **2 blocos livres** acima dele.

## Custo

Pago pelo Teleporter de onde você sai: energia da bateria dele (1M FE, carregada pelo <ItemLink id="atomic_cable" /> ou por
cabos de qualquer mod) e hélio da rede dele, que resfria o núcleo quântico.

| Viagem | Energia | Hélio |
|---|---|---|
| Mesma dimensão | 10.000 FE + 50 FE por bloco (até 250.000) | 1 a cada 256 blocos (mín. 1, máx. 16) |
| Outra dimensão | 250.000 FE | 16 |

A lista mostra o custo de cada destino; em vermelho, falta energia. Os valores são configuráveis (`teleporter*` na
configuração). Há uma espera de 2 segundos entre teleportes.

<RecipeFor id="teleporter" />
