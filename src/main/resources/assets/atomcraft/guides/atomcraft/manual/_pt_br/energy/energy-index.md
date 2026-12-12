---
navigation:
  title: Energia
  icon: basic_energy_cell
  position: 28
---

# Energia

O AtomCraft gera a própria energia (FE) e não depende de outro mod. Os geradores mandam energia para as máquinas
encostadas, para cabos FE de outros mods e para todas as máquinas da rede pelo <ItemLink id="atomic_cable" />.

| Gerador | Combustível | Geração (padrão) |
|---|---|---|
| <ItemLink id="combustion_generator" /> | qualquer item com carbono | 60 FE/t |
| <ItemLink id="carbon_generator" /> | carbono (C) guardado na rede, 2.000 FE por átomo | 200 FE/t |
| <ItemLink id="fusion_reactor" /> (multibloco) | 4 H → 1 He a cada 10 ticks | 2.000 FE/t, até 25.000 FE/t com módulos III |

A <ItemLink id="creative_energy_cell" /> (só no modo criativo, sem receita) está sempre cheia e envia até 100 milhões
FE/t, para testes.

<SubPages icons={true} />
