---
navigation:
  parent: energy/energy-index.md
  title: Células de Energia
  icon: basic_energy_cell
  position: 20
categories:
- energy
item_ids:
- atomcraft:basic_energy_cell
- atomcraft:advanced_energy_cell
- atomcraft:elite_energy_cell
- atomcraft:creative_energy_cell
---

# Células de Energia

<Row>
  <BlockImage id="basic_energy_cell" scale="2" />
  <BlockImage id="advanced_energy_cell" scale="2" />
  <BlockImage id="elite_energy_cell" scale="2" />
</Row>

| Célula | Capacidade | FE/t |
|---|---|---|
| <ItemLink id="basic_energy_cell" /> | 1M FE | 2.000 |
| <ItemLink id="advanced_energy_cell" /> | 8M FE | 8.000 |
| <ItemLink id="elite_energy_cell" /> | 64M FE | 32.000 |

## Lados configuráveis

Na interface da célula, os 6 lados aparecem como um cubo planificado (frente, trás, esquerda, direita, topo e base,
relativos à frente do bloco). Clique num lado para alternar **entrada → saída → ambos → desligado** (botão direito
volta). Por padrão a frente envia e os outros lados recebem.

## Na rede

* Ligadas ao <ItemLink id="atomic_cable" />, as células recebem dos geradores da rede (as máquinas são abastecidas
  primeiro) e alimentam as máquinas da rede.
* Uma célula não manda energia para outra pela rede (só pelos lados, se você configurar).
* O botão de ligar/desligar corta a saída.
* Ao quebrar, a célula guarda a energia no item (barra e tooltip).

<RecipeFor id="basic_energy_cell" />
<RecipeFor id="advanced_energy_cell" />
<RecipeFor id="elite_energy_cell" />
