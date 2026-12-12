---
navigation:
  parent: machines/machines-index.md
  title: Replicador Atômico
  icon: replicator
  position: 30
categories:
- machines
item_ids:
- atomcraft:replicator
---

# Replicador Atômico

<BlockImage id="replicator" scale="4" />

O Replicador reconstrói itens pesquisados com os elementos e a energia (FE) da rede.

1. Escolha um item da sua biblioteca.
2. Defina a quantidade: ±10/100/1000, ou ±16/32/64 segurando Shift.
3. Clique em **Replicar**.

Os itens prontos vão para um buffer de saída de 9 slots, de onde hoppers e canos podem retirá-los.

## Complexidade

Cada replicador só faz itens até certa **complexidade**: quantos elementos diferentes a fórmula tem e se há elementos
exóticos. Os itens que ele não consegue fazer aparecem escurecidos, com um cadeado.

| Replicador | Elementos diferentes | Exóticos |
|---|---|---|
| Atômico | até 4 | não |
| [Avançado](advanced-replicator.md) | até 6 | sim |
| [Quântico (multibloco)](../multiblocks/quantum-replicator.md) | sem limite | sim |

<RecipeFor id="replicator" />
