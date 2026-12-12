---
navigation:
  parent: world/world-index.md
  title: Quantum Anchor
  icon: chunk_loader
  position: 10
categories:
- machines
item_ids:
- atomcraft:chunk_loader
---

# Quantum Anchor

<BlockImage id="chunk_loader" scale="3" />

Keeps chunks loaded while it has energy. Its screen shows a 5×5 grid centered on the block's chunk: click a cell to load
or release that chunk; the center one is always loaded.

* Each chosen chunk costs 25 FE/t. Without energy, switched off or without redstone permission, every chunk is released.
* **Spawn blocking**: the button below the grid cycles between off, **hostile** only, **passive** only and **all**. While
  on, it stops natural spawns (patrols and reinforcements included) of that kind of mob in the loaded chunks, for +15 FE/t
  per chunk. Spawners, eggs, breeding and the <ItemLink id="organic_reconstructor" /> keep working.
* The config (`chunkLoader`) can disable the block entirely (handy in modpacks with FTB Chunks and the like), limit the
  radius and the number of chunks per block, and change costs.

<RecipeFor id="chunk_loader" />
