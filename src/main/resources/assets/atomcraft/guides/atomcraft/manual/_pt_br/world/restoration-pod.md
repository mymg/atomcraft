---
navigation:
  parent: world/world-index.md
  title: Cápsula de Restauração
  icon: restoration_pod
  position: 20
categories:
- machines
item_ids:
- atomcraft:restoration_pod
---

# Cápsula de Restauração

<BlockImage id="restoration_pod" scale="2" />

Uma máquina 3×3×3 (o bloco colocado é o meio da base; precisa do espaço livre). Funciona como uma cama: o jogador
vinculado (quem colocou, ou quem clicar em **Vincular** na interface) renasce na frente dela.

Ela também guarda um **backup do corpo**, atualizado pelo [Transmissor Sem Fio](../equipment/wireless.md): ao morrer, o
inventário e a experiência ficam na cápsula (nada cai) e voltam nos mesmos espaços quando você renasce.

O backup só é feito se, na hora da morte:

* a cápsula estiver ligada e com **250.000 FE** guardados (a marca amarela na barra);
* a rede dela tiver os **elementos do corpo**: `C64 H128 O96 N16 Ca16 P8` (mais ou menos 6 carnes, 3 ossos e água);
* um **Transmissor Sem Fio da mesma rede** alcançar você (com o seu Cartão de Rede).

Senão, a morte é normal e a mensagem diz o que faltou. Itens com Maldição do Desaparecimento somem como sempre, e os
slots do Curios seguem as regras do próprio Curios. Quebrada com um backup guardado, os itens caem no chão.

<RecipeFor id="restoration_pod" />
