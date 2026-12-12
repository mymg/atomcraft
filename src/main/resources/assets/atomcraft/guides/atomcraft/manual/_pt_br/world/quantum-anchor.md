---
navigation:
  parent: world/world-index.md
  title: Âncora Quântica
  icon: chunk_loader
  position: 10
categories:
- machines
item_ids:
- atomcraft:chunk_loader
---

# Âncora Quântica

<BlockImage id="chunk_loader" scale="3" />

Mantém chunks carregadas enquanto tiver energia. A interface mostra uma grade 5×5 centrada na chunk do bloco: clique numa
célula para carregar ou soltar aquela chunk; a do meio fica sempre carregada.

* Cada chunk escolhida custa 25 FE/t. Sem energia, desligada ou sem permissão da redstone, todas as chunks são soltas.
* **Bloqueio de spawn**: o botão embaixo da grade alterna entre desligado, só **hostis**, só **passivos** e **todos**.
  Ligado, impede o spawn natural (inclusive patrulhas e reforços) daquele tipo de mob nas chunks carregadas, por +15 FE/t
  por chunk. Spawners, ovos, criação e o <ItemLink id="organic_reconstructor" /> continuam funcionando.
* A configuração (`chunkLoader`) pode desativar o bloco por completo (útil em modpacks com FTB Chunks e afins), limitar o
  raio e o número de chunks por bloco, e mudar os custos.

<RecipeFor id="chunk_loader" />
