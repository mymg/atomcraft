# ⚛️ AtomCraft

Mod para **Minecraft 26.2 (NeoForge)** em que todo item tem uma **composição química**.
Você **atomiza** itens e guarda os elementos em **discos**, **pesquisa** os itens que quer
copiar e usa o **Replicador Atômico** para criá-los de novo a partir dos elementos, gastando energia (FE).

## Como funciona

1. **Monte a rede.** Coloque um **Drive de Elementos** com pelo menos um **Disco de Elementos** dentro.
   Máquinas, Drives e **Cabos Atômicos** que se encostam formam uma única rede, como no Applied Energistics.
2. **Atomize.** O **Atomizador** tem um buffer de 21 slots. Coloque itens à mão ou por hopper, pipe ou esteira.
   Cada item é decomposto e seus elementos vão para os discos, gastando um pouco de energia FE.
   Itens danificados rendem proporcionalmente à durabilidade. Atomizar um item com um elemento que você ainda
   não conhece **descobre** esse elemento (como no Analisador), então dá para chegar ao aço sem consultar nada.
3. **Pesquise.** O **Analisador** pesquisa itens para quem colocou a máquina, como no modo Journey do Terraria.
   Cada unidade analisada é **consumida**. A quantidade exigida depende da raridade do item, e o Analisador
   só aceita a quantidade que ainda falta (se faltam 23 pedras, entram no máximo 23).
4. **Replique.** No **Replicador Atômico**, escolha um item da sua biblioteca, defina a quantidade
   (botões ±10/100/1000, ou ±16/32/64 segurando Shift) e clique em *Replicar*.
   A máquina consome os elementos da rede e energia FE, de qualquer cabo de energia compatível com NeoForge.
   Os itens prontos vão para um buffer de saída de 9 slots, de onde hoppers e pipes podem retirá-los.

A pesquisa é **por jogador**: cada um tem a própria biblioteca. O armazenamento de elementos é **da rede** (discos no Drive).

### Descoberta dos elementos

No começo todos os elementos são **desconhecidos**: o carvão aparece como `??₂₄` e o Terminal mostra `?` no lugar
dos símbolos. Analisar **uma unidade** de um item no Analisador já revela os elementos que ele contém
(analisar um carvão descobre o Carbono). O hélio, que não existe em nenhum item, é descoberto pelo dono do
Reator de Fusão quando ele começa a produzi-lo. A descoberta é por jogador.

## Abas laterais e upgrades

As máquinas têm abas do lado direito da interface, como no Mekanism:

- **Ligar/desligar**: verde ligada, vermelho desligada. Útil principalmente nos geradores que consomem elementos da rede.
  Desligado, o gerador para de queimar mas continua entregando a energia guardada.
- **Informações**: mostra o dono da máquina (no futuro, permissões).
- **Upgrades**: 2 slots para **chips**, até 8 de cada tipo por máquina.
  - **Velocidade**: o tempo de cada operação cai para 1/(1+n), e o custo de energia sobe 25% por chip.
    Nos geradores, a geração por tick sobe 50% por chip.
  - **Eficiência**: o custo de energia cai 20% por chip (acumulativo).
    Nos geradores, cada chip rende +25% de energia por combustível.
  - **Criogenia**: resfria a máquina com hélio da rede; cada chip vale meio chip de velocidade (+50%) **sem** o custo
    extra de energia. Enquanto trabalha, gasta 1 He por chip a cada 10 s (`cryoHeliumPerChip`, `cryoPeriodTicks`);
    sem hélio, não faz efeito. Geradores e a Bomba não aceitam. Receita: chip de Eficiência, 4 Fios Supercondutores,
    gelo azul e placa de circuito.

## Sintetizador e schematics

Os chips são uma **tecnologia perdida**: só o **Sintetizador** sabe fabricá-los, e só enquanto a **schematic**
correspondente estiver na biblioteca dele (6 slots). Qualquer jogador pode usar o Sintetizador, e as schematics
podem ser retiradas e emprestadas. Escolha o item clicando nele; a máquina fabrica sem parar enquanto houver
elementos, energia e espaço na saída (use o botão de desligar para parar). O custo é pago em elementos da rede e FE:

| Chip | Elementos | Energia |
|---|---|---|
| Velocidade | Si₃₂ Au₈ Rs₂₄ Cu₈ | 30.000 FE |
| Eficiência | Si₃₂ Au₈ Lm₁₆ Cu₈ | 30.000 FE |

As schematics aparecem em baús de **vilas** (ferreiro, armeiro, cartógrafo, pedreiro, templo), de **fortalezas do Nether**
e **bastiões**, e das **cidades do End**.

## Interfaces

Todas as máquinas usam um tema tecnológico em pixel art, desenhado no próprio código: moldura metálica,
painéis de vidro verde-azulado, barras segmentadas de energia (vermelha), progresso (roxa) e armazenamento (verde).
Os elementos químicos aparecem como badges circulares coloridas com o símbolo; passe o mouse para ver o nome e a quantidade.

## Valor atômico

Cada item tem um valor atômico, que é a composição em átomos mais um nível de raridade.

- **Tamanho e quantidade**: pepita de ferro = Fe×1, barra = Fe×9, bloco = Fe×81.
- **Raridade**: carvão = C×8, mas diamante = C×512 (o equivalente a 64 carvões).

| Raridade | Unidades a pesquisar | Energia | Tempo |
|---|---|---|---|
| Comum | 50 | ×1 | ×1 |
| Incomum | 20 | ×2 | ×1,5 |
| Raro | 5 | ×4 | ×2 |
| Épico | 2 | ×8 | ×3 |
| Lendário | 1 | ×16 | ×4 |

Itens que não empilham (ferramentas, armaduras) precisam de apenas 1 unidade de pesquisa.

**Energia por unidade** = Σ(átomos × massa atômica) × 2 FE × multiplicador da raridade.
Exemplos: barra de ferro ≈ 1.000 FE, diamante ≈ 49.000 FE, estrela do Nether ≈ 819.000 FE.

### Base manual + derivação pelas receitas

Só os itens básicos (minérios, madeira, terra, comida, materiais de mobs) têm valor definido em JSON.
Os demais são **calculados automaticamente pelas receitas** do jogo e de outros mods. O valor de um item
é a soma dos ingredientes dividida pela quantidade produzida, arredondando para baixo. Assim, atomizar nunca rende mais do
que os ingredientes usados. Itens devolvidos na receita (como os baldes do bolo) são descontados, e, havendo
várias receitas, vale a mais barata.

Para adicionar ou ajustar valores, crie arquivos num data pack:

```
data/<namespace>/atomcraft/compositions/<nome>.json
```

```json
{
  "item": "minecraft:diamond",
  "elements": { "C": 512 },
  "rarity": "rare"
}
```

Use `"tag": "minecraft:logs"` no lugar de `"item"` para definir um grupo inteiro. Se `rarity` for omitido,
vale a raridade vanilla do item. Os elementos disponíveis estão em
[`ChemicalElement.java`](src/main/java/com/atomcraft/chemistry/ChemicalElement.java), incluindo elementos
fictícios para materiais mágicos: Redstônio (Rs), Lumínio (Lm), Endério (En), Netherio (Nt), Sculkio (Sk) e Estelário (Sx).

## Compatibilidade com outros mods

Itens de outros mods ganham composição pelas **tags comuns `c:`** do NeoForge, que mods como All The Ores,
Mekanism, Thermal, Create e Applied Energistics usam. Cada material tem a composição de uma barra (9 átomos),
e as outras formas derivam dela:

| Forma (tag) | Composição |
|---|---|
| `c:ingots/*`, `c:raw_materials/*`, `c:dusts/*`, `c:plates/*` | 1 barra |
| `c:nuggets/*` | 1/9 da barra |
| `c:rods/*`, `c:wires/*` | 1/2 barra |
| `c:gears/*` | 4 barras |
| `c:storage_blocks/*`, `c:storage_blocks/raw_*` | 9 barras |
| `c:ores/*` | 1 barra + SiO₂ |

- **Metais:** estanho (Sn), chumbo (Pb), níquel (Ni), zinco (Zn), alumínio (Al), prata (Ag), ósmio (Os),
  platina (Pt), irídio (Ir) e urânio (U).
- **Ligas:** bronze, latão, aço, invar, constantan e electrum.
- **All the Mods:** Allthemodium, Vibranium e Unobtainium viram os elementos exóticos Ad, Vb e Ub.
- **Gemas e pós:** rubi, safira, peridoto, certus quartz, fluix, enxofre, salitre e pós de carvão, diamante e afins.

Itens de outros mods que não estão em nenhuma dessas tags recebem valor pelas próprias receitas (derivação
normal), desde que os ingredientes tenham valor. Um modpack pode adicionar ou corrigir valores com um datapack
em `data/<namespace>/atomcraft/compositions/`, usando `"item"` ou `"tag"`.

## Blocos e itens

O começo usa só itens do vanilla (Atomizador, Drive, Terminal, Cabo, Gerador de Combustão, Disco 16K e Forja de Ligas).
O resto pede ligas e circuitos, numa progressão aço → inox/invar → liga de titânio/carbeto de tungstênio → superliga.

| | Receita |
|---|---|
| **Atomizador** | ferro, Lente Atômica, redstone |
| **Drive de Elementos** | ferro, baú, redstone, Lente Atômica |
| **Cabo Atômico** (×8) | pepitas de ferro, redstone, Lente Atômica |
| **Terminal de Elementos** | ferro, vidro, Lente Atômica, redstone |
| **Gerador de Combustão** | ferro, fornalha, cobre, redstone |
| **Forja de Ligas** | ferro, Lente Atômica, cobre, alto-forno, redstone |
| **Analisador** | chapas de aço, placa de circuito, Lente Atômica, redstone |
| **Replicador Atômico** | chapas de aço, placa de circuito, pérolas do Ender, bloco de redstone, diamante |
| **Replicador Avançado** | chapas de aço inox, placas de circuito, diamantes, Replicador Atômico |
| **Replicador Quântico** (controlador) | chapas de superliga, placas de circuito, fragmentos de eco, Replicador Avançado |
| **Carcaça Quântica** ×8 | chapas de liga de titânio, chapas de duralumínio, redstone |
| **Vidro Quântico** ×4 | carcaça quântica, vidro, Lente Atômica |
| **Núcleo Quântico** | chapas de carbeto de tungstênio, placas de circuito, fragmentos de eco, estrela do Nether |
| **Sintetizador** | ouro, placas de circuito, redstone, mesa de trabalho, chapas de latão |
| **Gerador de Carbono** | chapas de aço, Lente Atômica, Gerador de Combustão, alto-forno |
| **Reator de Fusão** (controlador) | chapas de superliga, placas de circuito, cristais do End, estrela do Nether |
| **Carcaça do Reator** ×8 | chapas de aço inox, chapas de chumbo, redstone |
| **Vidro de Contenção** ×4 | carcaça, vidro |
| **Bobina Magnética** ×2 | fio de cobre, chapas de invar, bloco de ferro |
| **Solenoide Central** | bobinas, chapas de carbeto de tungstênio, olho do Ender |
| **Porta do Reator** ×2 | carcaça, Cabo Atômico, funil |
| **Discos** 16K / 64K / 256K / 1M átomos | 16K: ferro, Lente Atômica, redstone · 64K: aço · 256K: inox + diamante · 1M: liga de titânio + olho do Ender (os três com circuito) |
| **Lente Atômica** | 1 fragmento de ametista (entra no lugar da ametista em todas as receitas do mod) |
| **Fio de Cobre** ×6 | 3 lingotes de cobre |
| **Placa de Circuito** ×2 | fio de cobre, redstone, pepitas de ouro, wafer de silício (feito na Forja) |

Os discos guardam os elementos no próprio item, então você pode tirá-los do Drive e levá-los para outra base.
O Drive tem 10 slots, e os discos inseridos aparecem no bloco, cada um com a cor do seu nível.

### Partição de discos

Clique com o botão direito segurando um disco para abrir a **partição**: uma tabela periódica onde você escolhe quais
elementos aquele disco aceita (só elementos já descobertos) e, para cada um, um limite opcional de átomos.
Sem nenhum elemento marcado, o disco aceita tudo. Na hora de guardar, os elementos vão primeiro para os discos
particionados para eles, depois para discos que já têm aquele elemento e por fim para qualquer disco livre.

## Complexidade e níveis de replicador

Cada replicador só faz itens até certa **complexidade**: quantos elementos diferentes a composição tem e se há
elementos exóticos (Rs, Lm, En...).

| Replicador | Elementos diferentes | Exóticos |
|---|---|---|
| Atômico | até 4 | não |
| Avançado | até 6 | sim |
| Quântico (multibloco) | sem limite | sim |

Na biblioteca do replicador, os itens que ele não consegue fazer aparecem escurecidos com um cadeado, e o motivo
aparece no tooltip e nos detalhes ("Complexo demais: 6 elementos (máx. 4 aqui)"). A aba lateral **Complexidade**
mostra os limites daquele replicador e quantos dos seus itens pesquisados ele consegue fazer.

Os limites ficam na configuração (`config/atomcraft-common.toml`), seções `replicator`, `advancedReplicator` e
`quantumReplicator`: `maxElements` (-1 = sem limite) e `allowExotics`.

### Replicador Quântico (multibloco 3×3×3)

O controlador fica no meio da face da frente da **camada de baixo**; a estrutura fica atrás dele:

- camada de baixo: **Carcaças Quânticas** (as do meio das outras três faces são os pontos de conexão);
- camada do meio: carcaças nos 4 cantos, **Vidro Quântico** no meio das faces (ou carcaça) e o **Núcleo Quântico**
  no centro;
- camada de cima: 9 carcaças.

Cabos só ligam no controlador e nos 3 pontos de conexão (as carcaças do meio das faces da camada de baixo, onde o
modelo tem os conectores), que já vêm com a estrutura formada. Um Cabo Atômico ligado a
um ponto põe o replicador na rede (elementos e energia), e canos de itens retiram os itens replicados por ela. Com a
estrutura incompleta, a interface lista as peças que faltam e o botão **Mostrar estrutura** mostra um holograma de
cada peça no lugar onde ela vai. Formado, os blocos somem e aparece o modelo do replicador (com os conectores dos
pontos de conexão), animado enquanto replica.

## JEI (opcional)

Com o JEI instalado, o AtomCraft ganha abas próprias:

- **Forja de Ligas** e **Sintetizador**: "R" numa liga ou num item do Sintetizador mostra os elementos, a energia e o
  tempo (o Sintetizador precisa da schematic na biblioteca);
- **Combustível**: "U" num item mostra quanto FE ele rende no Gerador de Combustão;
- **Atomizador**: "U" num item mostra quais elementos ele dá ao ser atomizado.

Os elementos aparecem com os mesmos ícones redondos do Terminal de Elementos, seguidos da quantidade (passe o mouse
para ver o nome); elementos ainda não descobertos aparecem como "?".

Os elementos também são **ingredientes do JEI**: os já descobertos aparecem na lista de itens (pesquise pelo nome,
como "hidrogênio", ou use `@atomcraft`). **R** num elemento mostra tudo o que o dá no Atomizador (itens e fluidos);
**U** mostra as ligas e sínteses que o usam. O mesmo vale ao passar o mouse num elemento dentro de uma receita.
Elementos que você ainda não descobriu ficam fora da lista e continuam como "?" nas receitas.

## Âncora Quântica (antigo Carregador de Chunks)

Mantém chunks carregadas enquanto tiver energia (o id continua `atomcraft:chunk_loader`, então blocos já postos
continuam funcionando). A interface mostra uma grade 5×5 centrada na chunk do bloco
(como no Mekanism): clique numa célula para carregar ou soltar aquela chunk; a do meio fica sempre ligada.
Cada chunk escolhida custa 25 FE/t; sem energia, desligado ou sem permissão da redstone, todas as chunks são soltas.

**Bloqueio de spawn:** o botão embaixo da grade troca entre desligado, só **hostis**, só **passivos** e **todos**.
Ligado, impede o spawn natural (inclusive patrulhas e reforços) de mobs daquele tipo nas chunks carregadas, por
+15 FE/t por chunk. Spawners, ovos, criação e o Reconstrutor Orgânico continuam funcionando.

Na configuração (`chunkLoader`) dá para desativar o bloco por completo (útil em modpacks com FTB Chunks e afins),
limitar o raio (0–2), o número máximo de chunks por bloco, o custo por chunk e a capacidade de energia.

## Teleporter

Leva o jogador até outro Teleporter, em qualquer dimensão. No topo da interface ficam o **nome** (Enter ou Salvar) e
o botão **Público/Privado** (públicos aparecem para todos; privados, só para o dono). A lista mostra os seus
Teleporters e os públicos, com o custo de cada viagem; escolha um e clique em **Teleportar** (ou clique duplo). O
jogador chega na frente do Teleporter de destino, que precisa de 2 blocos livres ali. O Teleporter tem 2 blocos de
altura, como o Analisador e o Atomizador: cabos e tubos só conectam no bloco de baixo.

O custo sai do Teleporter de origem: energia da bateria dele (1.000.000 FE) e **hélio** da rede dele.

| Viagem | Energia | Hélio |
|---|---|---|
| Mesma dimensão | 10.000 FE + 50 FE por bloco (até 250.000) | 1 a cada 256 blocos (mín. 1, máx. 16) |
| Outra dimensão | 250.000 FE | 16 |

Espera de 2 s entre teleportes. Tudo configurável em `teleporter*`. Receita: Fios Supercondutores, olho do Ender,
Lentes Atômicas, placa de circuito, chapas de liga de titânio e um Transmissor Sem Fio.

## Bigorna Elétrica

Funciona como a bigorna vanilla (consertar, juntar encantamentos, renomear, pagando níveis), mas **nunca quebra** e
cada operação gasta energia da bateria dela (500.000 FE): **2.000 FE + 1.000 FE por nível** do custo. O painel à
direita tem 6 slots de módulos (só o maior nível de cada um vale):

| Módulo | Efeito |
|---|---|
| Economia de XP I / II / III | Custo em níveis −25% / −50% / −75% (mínimo 1) |
| Sem Limite | Sem o "Caro demais!" dos 40 níveis |
| Sem Penalidade | O item não fica mais caro a cada uso |
| Reparo com Elementos | Com o slot da direita vazio, conserta com os elementos do material de reparo tirados da rede |
| Sobrecarga | Juntar dois encantamentos no máximo passa 1 nível do máximo vanilla (custo dobrado nesse nível) |
| Extração | Item encantado + livro: o primeiro encantamento vai para o livro e o item continua |
| Encantamentos Únicos | Aplica os Núcleos Únicos (item à esquerda, núcleo à direita, 10 níveis) |

Encantamentos únicos (só pela bigorna, nunca na mesa, em baús ou trocas): **Desintegração** (blocos viram elementos na
rede), **Ímã Atômico** (drops direto no inventário), **Fusão** (minérios saem fundidos), **Sifão de Energia**
(dano recarrega a armadura), **Estabilidade Quântica** (−25% de dano e empurrão de explosão por peça) e **Autorreparo
Elétrico** (conserta com energia). Configurável em `siphon*` e `selfRepair*`.

Configurável em `anvil*`.

## Conduítes e tubos de itens

Conduítes levam energia; tubos de itens, itens. Mesmos níveis e modos dos canos de fluido (agachado + mão vazia no lado: normal → puxar → desligado).
Ligam só no mesmo tipo e nível. O que entra no tubo (empurrado por um gerador, funil etc.) ou é puxado
de um bloco em modo "puxar" vai para os blocos em modo normal, em rodízio.

| Nível | Conduíte | Tubo de itens |
|---|---|---|
| Básico | 1.000 FE/t | 8 itens/s |
| Avançado | 4.000 FE/t | 32 itens/s |
| Elite | 16.000 FE/t | 64 itens/s |
| Supremo | 64.000 FE/t | 128 itens/s |
| Supercondutor | 256.000 FE/t | — |

O **Conduíte Supercondutor** é só de energia: 8 Conduítes Supremos em volta de um **Fio Supercondutor** → 8 (usa o
modelo do Conduíte Supremo com textura própria, `block/superconducting_energy_pipe.png`). O **Fio Supercondutor**
(filamentos de V₃Si numa matriz de cobre, resfriados com hélio líquido) é feito na Forja de Ligas com V₃ Si Cu₄ He₂.

Receitas: 2 placas + redstone (conduíte) ou funil (tubo de itens) → 8; cada nível seguinte: 8 do anterior + 1 placa.
Modelos e texturas próprios (`<nível>_energy_pipe_*` = conduíte, `<nível>_item_pipe_*`); a colisão segue a
espessura de cada um (conduíte 4 px, tubo de itens 6 px).

## Máquina de Pesca

Pesca sozinha, como um jogador com a vara que estiver no slot. A máquina fica **em cima da água** (encostada na
superfície ou com até 2 blocos de ar entre elas) e a "boia" fica na água-fonte logo abaixo dela. Se ali for **águas
abertas**, saem tesouros; senão só peixes e lixo. Águas abertas: 5×5 em volta da boia com 2 de fundo (água-fonte) e
a camada logo acima da água livre (ar ou vitória-régia). A coluna da própria máquina não conta, então cabos e canos
em cima dela não atrapalham; o resto acima da água sim (inclusive cabos passando a 1 bloco da água).
- Espera igual à do vanilla (100–600 ticks + a mordida); **Isca** encurta, chuva acelera, sem céu atrasa.
- A vara conta inteira: Sorte do Mar, Isca, Inquebrável e **Remendo** (a experiência da fisgada conserta a vara).
  Cada fisgada gasta 1 de durabilidade. Aceita qualquer vara (também de outros mods).
- **Isca** (opcional, tag `atomcraft:fishing_bait`: carne podre, olho de aranha, bagas brilhantes e a minhoca do
  Aquaculture se estiver instalado): +1 de sorte e 5 s a menos de espera; gasta 1 por fisgada.
- Usa a tabela de loot `minecraft:gameplay/fishing`, os modificadores globais de loot e o evento de pesca do
  NeoForge, então mods que mudam a pesca também valem para a máquina.
- Gasta 20 FE/t enquanto espera (`fishing` na configuração); chips de velocidade e eficiência.
- Automação: vara e isca entram por cima/lados; o pescado sai pela mesma face (3×3 de saída).
- Receita: placas de aço, vara de pescar, 2 circuitos, barril e balde de água.

## Máquina de Poções

Monta poções direto dos elementos da rede, em levas de **3**, gastando 3 garrafas de vidro e energia. Escolha a poção
na grade (roda do mouse rola; clique de novo para parar).
- **Desbloqueio:** analisar no Analisador qualquer coisa com o efeito (poção, de arremesso, persistente, flecha com
  efeito) libera aquele efeito; daí todas as poções com ele (normal, estendida, forte, de arremesso e persistente)
  aparecem. As sem efeito (estranha, mundana, espessa) já vêm liberadas. Uma unidade basta.
- **Custo:** a água das 3 garrafas + os elementos de cada ingrediente do caminho da alquimia (verruga, o ingrediente
  do efeito, redstone/pó de glowstone, pólvora, bafo do dragão...), como no suporte de poções, onde 1 ingrediente vale
  para 3 garrafas. O caminho é tirado da alquimia do jogo, então receitas de outros mods também entram.
- **Tempo/energia:** 5 s e 2.000 FE por etapa do caminho; chips de velocidade e eficiência.
- Automação: garrafas entram, poções saem. Receita: placas de aço, vidro, 2 circuitos, suporte de poções e Cabo Atômico.

## Reconstrutor Orgânico

Recria mobs (passivos e agressivos) a partir dos elementos da rede.
- **Scanner Biológico:** clique direito num mob para aprender a composição dele (aparece no chat). Basta uma vez por
  tipo de mob. Ficam de fora os chefes: Ender Dragon, Wither, Guardião Ancião e Warden (tag
  `atomcraft:reconstructor_blacklist`, dá para mudar por datapack).
- **Composição:** uma base orgânica (C, H, O, N, Ca, P, S, Na, K) proporcional ao tamanho do mob + o máximo que os
  drops dele renderiam com Pilhagem III. Assim recriar um mob sempre custa mais do que os drops devolvem no
  Atomizador. Energia e tempo crescem com a vida do mob (10.000 FE + 2.000 por ponto de vida).
- **Máquina:** escolha o mob na grade; ele nasce **vivo** num lugar livre da **área de spawn** (dá XP e drops normais
  ao matar). A área começa no bloco acima da máquina; na aba "Área de spawn" você muda o tamanho (1–9 em cada eixo,
  padrão 3×2×3) e o deslocamento (−8 a 8; padrão −1, 0, −1, centrada em cima da máquina) — Shift muda de 4 em 4 — e
  liga um **holograma** com o contorno da área. Mobs largos (aranha) podem passar um pouco da área, desde que não batam
  em blocos. Para quando não há lugar livre ou já há 16 mobs daquele tipo na área e em volta (configurável).
- **Chip de Simulação** (upgrade, 1 basta): em vez de criar o mob, simula a morte dele e põe os drops na saída
  (9 slots, sai por cano/funil). Feito no Sintetizador com Estelário, Enderium, Sculkio, ouro e silício; o esquema
  aparece nos Caches dos Laboratórios de Pesquisa do Fim (4% em cada, 30% no Cache raro).
- Também aceita chips de velocidade e eficiência.
- Receitas: Scanner (vidro, placas de aço, circuito, redstone); Reconstrutor (placas de aço, Scanner, 2 circuitos,
  ovo e Replicador).

## Applied Energistics 2 (opcional)

Com o AE2 instalado aparece a **Interface ME Atômica**: encoste um cabo do AE2 em um lado e um Cabo Atômico (ou um
Drive/máquina da rede atômica) em outro. Ela usa 1 canal.
- **Elementos nos terminais:** os elementos da rede atômica aparecem nos terminais do AE2 como um recurso próprio
  ("Elementos", com o selo de cada elemento), com a quantidade em átomos. Dá para tirar e pôr por lá.
- **Autocrafting sem pattern:** a interface anuncia ao AE2 o que as máquinas da rede atômica sabem fazer, com os
  elementos como ingredientes:
  - itens **pesquisados** pelo dono da interface → um **Replicador** livre da rede (respeitando o nível dele);
  - **ligas** → uma **Forja de Ligas** livre;
  - o que estiver na biblioteca de um **Sintetizador** livre.
  O AE2 calcula, pede, a máquina faz e o item volta para o ME sozinho. A lista atualiza a cada 5 s (pesquisas novas,
  máquinas novas).
- **Padrões de processamento com elementos:** no Terminal de Codificação de Padrões, o "+" das receitas do JEI (Forja
  de Ligas, Sintetizador...) põe os elementos com a quantidade nos slots do padrão; também dá para arrastar um elemento
  do JEI para um slot. Se os elementos não aparecerem na lista de um terminal, confira o botão de tipos (itens,
  fluidos, elementos) na lateral dele.
- Clique na interface: mostra se está ligada ao AE2 e ao armazenamento, quantas receitas anuncia e quantos pedidos
  estão em andamento.
- Receita: placas de aço, cristal de fluix, 2 Cabos Atômicos, Interface do AE2 e circuito.
- Refined Storage: ainda sem versão oficial para NeoForge 26.2; fica para quando sair.

## Façades

Cobrem tubos e cabos com a aparência de outro bloco (e colisão de bloco inteiro), sem mudar o funcionamento.
- Receita: 2 placas de aço + 2 painéis de vidro → 8 Façades vazias.
- Agachado + clique num bloco inteiro (sem inventário): a pilha copia a aparência dele. O JEI mostra só a Façade
  vazia; as prontas ficam na aba criativa de Façades.
- Clique num tubo ou cabo: aplica (gasta uma). Agachado + mão vazia: tira de volta. Quebrar o tubo solta a Façade.

## Moldura Ender Antiga (portal para o Fim)

Encontrada nas estruturas do Fim; pode ser quebrada com picareta e levada para a base (solta o olho junto, se tiver).
Fica virada para quem coloca (como um ejetor), então serve para portais em pé ou deitados. Monte um retângulo de
molduras (cantos opcionais) e coloque um Olho do Ender em cada uma: a **Fenda do Fim** abre e leva ao Fim (no Fim,
volta ao ponto de renascimento), igual ao portal original.
- Em pé (como o portal do Nether): moldura mínima 4×5 (por dentro 2×3), até 21×21 por dentro.
- Deitado: por dentro de 2×2 até 21×21.
- Quebrar uma moldura fecha a fenda. Os modelos herdam os do portal do Fim original
  (`models/block/ancient_ender_frame*.json`: troque as texturas lá para usar arte própria).

As **Façades** prontas de cada bloco aparecem na aba "Façades do AtomCraft" e no JEI.

## Cápsula de Restauração

Máquina de 3×3×3 (o bloco colocado é o meio da base; precisa do espaço livre). Funciona como uma cama: o jogador
vinculado (quem colocou, ou quem clicar em **Vincular** na tela) renasce na frente dela. Ela também guarda um
**backup do corpo**, atualizado o tempo todo pelo Transmissor Sem Fio: ao morrer, o inventário e a experiência
ficam na cápsula (nada cai) e voltam no mesmo espaço quando o jogador renasce.

O backup só é feito se, na hora da morte:
- a cápsula estiver ligada e com **250.000 FE** guardados (a marca amarela na barra);
- a rede dela tiver os **elementos do corpo**: `C64 H128 O96 N16 Ca16 P8` (mais ou menos 6 carnes, 3 ossos e água);
- um **Transmissor Sem Fio da mesma rede** alcançar o jogador (com o Cartão de Rede dele).

Senão, a morte é normal e a mensagem diz o que faltou. Itens com Maldição do Desaparecimento somem como sempre, e
os slots do Curios seguem as regras do próprio Curios. Quebrada com um backup guardado, os itens caem no chão.
Receita: placas de aço inoxidável, vidro, circuitos, um Transmissor Sem Fio e uma cama branca.
Configuração (`restorationPod`): `energyPerRestore`, `capacity`, `bodyElements`, `requireTransmitter`.

Modelo: `geckolib/models/block/restoration_pod.geo.json` (origem no centro da base do bloco do meio, 48×48×48 px),
animação `idle` e textura `textures/block/restoration_pod.png` (o atual é provisório).

## Blocos de estruturas

- **Ladrilho de Laboratório**: 4 concretos brancos → 4. Também em **laje** e **escada** (bancada ou cortador de pedras).
- **Bloco de Estrutura de Laboratório**: 1 lingote de aço cercado por 8 ladrilhos → 8.
- **Ladrilho de Laboratório Iluminado**: 8 ladrilhos + 1 glowstone → 8. Emite luz 15, brilha no escuro e tem
  **textura conectada** com os ladrilhos iluminados vizinhos.

- **Cache de Laboratório**: o "baú" das estruturas (27 espaços, como um barril). Não tem receita; aparece nos
  laboratórios com loot sorteado na primeira vez que é aberto.

### Loot nas estruturas

Antes de salvar a estrutura com o Structure Block, aponte cada Cache para uma tabela de loot:

```
/data merge block X Y Z {LootTable:"atomcraft:chests/laboratory"}
```

A tabela de exemplo fica em `data/atomcraft/loot_table/chests/laboratory.json` (aço, fios, wafers, circuitos,
chips de melhoria e às vezes um esquema). Não abra o Cache depois do comando, senão o loot é sorteado e a tag some.

### Laboratório de Pesquisa do Nether

Estrutura subterrânea do Overworld (y −40 a 0, onde há mais cavernas), cerca de uma a cada ~32 chunks
(`worldgen/structure_set/research_lab_nether.json`). Tem 10 Caches com `chests/research_lab_nether`:
loot comum (aço, fios, wafers, circuitos, redstone, chips de melhoria) e os esquemas do Nether (Fortaleza e Bastião),
cada um com a mesma chance que tem nos baús do Nether. Um dos 10 Caches, sorteado em cada laboratório
pelo processador `atomcraft:rare_cache`, usa `chests/research_lab_nether_rare`, que tem 25% de chance de uma peça
Nano Desgastada (elmo, peitoral, calças, botas ou katana): no máximo uma peça por laboratório.

Para trocar o prédio, salve outro `research_lab_nether.nbt` em `data/atomcraft/structure/`.

### Laboratório de Pesquisa da Deep Dark

Mesmo esquema, com o tema da Deep Dark (sculk, sensores e gritadores), um pouco mais fundo no Overworld (y −56 a −24)
e com outro sorteio de posição. Os 10 Caches usam `chests/research_lab_deepdark`: o loot comum e os esquemas que
aparecem nas Cidades Ancestrais, com a mesma chance de lá; o Cache raro (`_rare`) tem 25% de peça Nano Desgastada.

### Laboratório de Pesquisa do Fim

O mesmo tipo de estrutura, com o tema do Fim (anel de molduras ancestrais, cristais e shulkers), também subterrânea no
Overworld (`worldgen/structure_set/research_lab_end.json`, com outro sorteio de posição). Os 10 Caches usam
`chests/research_lab_end`: o mesmo loot comum e os esquemas encontrados nas Cidades do Fim, com a mesma chance de lá.
Um Cache sorteado usa `chests/research_lab_end_rare`, com 25% de chance de uma peça Nano Desgastada.

### Como fazer uma textura conectada

Uma folha com 4×4 quadros de 16×16 (64×64 no total). O jogo escolhe, em cada face, o quadro pela presença de
blocos iguais à esquerda/direita (coluna) e acima/abaixo (linha) daquela face:

| | coluna 0: nenhum | coluna 1: só à direita | coluna 2: dos dois lados | coluna 3: só à esquerda |
|---|---|---|---|---|
| **linha 0: nenhum** | bloco sozinho | ponta esquerda da faixa | meio da faixa | ponta direita da faixa |
| **linha 1: só abaixo** | topo da coluna | canto sup. esquerdo | borda de cima | canto sup. direito |
| **linha 2: acima e abaixo** | meio da coluna | borda esquerda | centro | borda direita |
| **linha 3: só acima** | base da coluna | canto inf. esquerdo | borda de baixo | canto inf. direito |

Ou seja: o quadro (0,0) é o bloco sozinho, a linha de cima é a faixa horizontal, a coluna da esquerda é a faixa
vertical e o quadrado 3×3 é o painel. Para brilhar, faça uma segunda folha igual (`_glowmask`) só com as partes que
acendem e o resto transparente: ela é desenhada por cima com luz máxima. Os modelos (64 combinações) são gerados por
`connected_block(...)` em `tools/gen_resources.py`.

## Fluidos

### Tanque de Fluidos

| Nível | Capacidade |
|---|---|
| Básico | 32.000 mB |
| Avançado | 64.000 mB |
| Elite | 128.000 mB |
| Supremo | 256.000 mB |

Guarda um fluido. Clique no bloco com um balde (ou outro tanque em modo balde) para encher ou esvaziar; sem nada na
mão, mostra o conteúdo. Um tanque em cima de outro despeja nele. Quebrado, o fluido fica no item.
Cada lado com um cano ligado mostra um conector (`tank_connector`).

O item tem dois modos, trocados com **agachado + clique no ar**:
- **Bloco**: coloca o tanque no mundo (com o fluido dentro);
- **Balde**: pega fontes de fluido do mundo e coloca de volta, 1 balde por clique, e enche/esvazia blocos com fluido
  (outros tanques, o Atomizador, máquinas de outros mods).

### Bomba

Puxa as fontes de fluido de baixo dela (o lago inteiro, até 32 blocos de distância) gastando 200 FE por balde, e
empurra o fluido para os canos, tanques e máquinas em volta. O fluido guardado aparece dentro dela, pelo vidro.
Aceita chips de velocidade. Cabos de energia/elementos só conectam nas **laterais** (esquerda e direita).

- Coleta primeiro as fontes **mais baixas** e, na mesma altura, as **mais distantes** (X/Z): o bloco logo abaixo
  dela é o último a secar, então ela não fica "ilhada" no meio do lago.
- **Fontes infinitas**: a água não é removida (como um poço), e lagos de outros fluidos com **1.000 fontes ou mais**
  (ex.: um lago de lava) também contam como infinitos, como no Create. A tela mostra "Fonte infinita".
- Botão **Limpar área** (remover fontes): ligado, ela remove tudo, inclusive água e lagos grandes, para secar uma
  área para construir. Fontes de água que se regeneram nos blocos já secos são apagadas de novo.

Configuração (`pump`): `infiniteWater`, `infinitePoolSize` (0 desliga), `range`, `energyPerBucket`, `ticksPerBucket`.

### Canos de Fluido

| Nível | Vazão |
|---|---|
| Básico | 250 mB/t |
| Avançado | 1.000 mB/t |
| Elite | 4.000 mB/t |
| Supremo | 16.000 mB/t |

Os canos se ligam a canos do mesmo nível e a qualquer bloco com fluido (de qualquer mod). Cada lado ligado a um bloco
**entrega** fluido a ele. Para **tirar** fluido de um bloco (um tanque, por exemplo), use **agachado + mão vazia** no
lado do cano encostado nele: o lado vira "puxar" (aparece um aro laranja). Repetindo, o lado fica "desligado" e depois
volta ao normal. Clique sem agachar para ver o modo do lado. A Bomba empurra sozinha, então não precisa de "puxar".

Os canos não guardam fluido: a cada tick movem até a vazão do nível direto da origem para os destinos, em rodízio.
Nada se perde ao quebrar canos ou salvar o mundo.

### Atomizar fluidos

O Atomizador tem um tanque de 8.000 mB (barra "Fluido" na interface) que aceita canos, a Bomba, tanques e baldes.
Cada 1.000 mB vira os elementos de um balde cheio menos os do balde vazio (água: H16 O8). Fluidos de outros mods
funcionam se o balde deles tiver composição. O JEI mostra os fluidos na aba do Atomizador.

## Controle por redstone

Toda máquina com interface tem a aba de redstone (ícone de tocha, abaixo do botão de ligar): **sempre ligada**,
**com sinal** (só trabalha com redstone), **sem sinal** (redstone desliga) ou **pulso** (cada pulso liga ou desliga).

## Ferramentas, armaduras e acesso sem fio

### Ferramentas e armaduras de liga

Receitas iguais às do vanilla, trocando o lingote:

| Material | Nível | Durabilidade | Velocidade | Armadura |
|---|---|---|---|---|
| Aço | ferro | 500 | 7 | sim (um pouco melhor que ferro) |
| Liga de Titânio | diamante | 1.800 | 8,5 | sim (entre diamante e netherite) |
| Carbeto de Tungstênio | netherite | 2.400 | 11 | não (pesado demais) |

### Transmissor Sem Fio e Cartão de Rede

O **Transmissor Sem Fio** é um bloco da rede (ligue-o ao Cabo Atômico) que guarda energia dos geradores e células.
Agachado + clique direito com um **Cartão de Rede** na mão vincula o cartão a você; depois coloque o cartão num dos 4
slots do transmissor. A partir daí os seus equipamentos atômicos usam a rede onde você estiver, dentro do alcance do
cartão: energia do transmissor e elementos dos Drives. Não precisa carregar o cartão.

| Cartão | Alcance | Receita |
|---|---|---|
| Cartão de Rede | 64 blocos | ouro, placa de circuito, fio de cobre, redstone |
| Cartão de Rede Avançado | 512 blocos | cartão + ouro + pérolas do Ender |
| Cartão de Rede Infinito | sem limite, mesma dimensão | cartão avançado + diamantes + olhos do Ender |
| Cartão de Rede Dimensional | sem limite, qualquer dimensão | cartão infinito + obsidiana chorona + olhos do Ender + estrelas do Nether |

Os alcances dos dois primeiros ficam na seção `wireless` da configuração.

### Desintegrador Atômico

Quebra rápido qualquer bloco de picareta, machado, pá ou enxada (até nível de netherite), gastando 200 FE por bloco
da bateria interna (100.000 FE). Com o cartão vinculado, a bateria recarrega sozinha pelo transmissor e os blocos
quebrados viram elementos direto nos Drives (o que não couber cai normalmente). Agachado + clique alterna entre
**desintegrar** e **itens normais**.

| | Receita |
|---|---|
| **Transmissor Sem Fio** | pérolas do Ender, Lente Atômica, circuitos, Cabo Atômico, chapas de aço, bloco de redstone |
| **Cartão de Rede** | ouro, placa de circuito, fio de cobre, redstone |
| **Desintegrador Atômico** | chapas de carbeto de tungstênio, diamante, placa de circuito, lingote de liga de titânio |

### Bancada de Aprimoramentos

Coloque um equipamento no slot da esquerda: os aprimoramentos instalados aparecem à direita. Ponha ou tire aprimoramentos e eles
são gravados na hora no equipamento; tirar o equipamento leva os aprimoramentos junto. Aprimoramentos com níveis (II, III) são
empilhados no mesmo slot. Todo aprimoramento é feito com um **Aprimoramento Vazio** mais os ingredientes do efeito.

A bancada guarda energia própria (500.000 FE; ligue ao Cabo Atômico ou a cabos de energia de qualquer mod) e
recarrega, com a interface aberta, o equipamento da bancada e a armadura vestida. A coluna à esquerda mostra a
armadura vestida: troque peças sem sair da bancada.

| Equipamento | Slots | Aprimoramentos |
|---|---|---|
| Capacete do Exoesqueleto | 2 | Visão Noturna, Respirador, Analisador |
| Peitoral do Exoesqueleto | 3 | Blindagem (I–III), Escudo de Energia |
| Calças do Exoesqueleto | 2 | Blindagem (I–III), Velocidade (I–III), Subida de Degraus |
| Botas do Exoesqueleto | 2 | Salto (I–III), Amortecedor (I–III) |
| Jetpack a Hidrogênio | 2 | Propulsor (I–III), Voo |
| Desintegrador Atômico | 3 | Eficiência (I–III), Área (3×3; agachado quebra um bloco), Toque Suave ou Fortuna (I–III) |

### Exoesqueleto

Armadura de liga de titânio com bateria de 250.000 FE em cada peça. As peças recarregam pelo Transmissor Sem Fio
(com o seu cartão num slot dele) ou na Bancada de Aprimoramentos. Sem energia, os aprimoramentos ativos param (Blindagem e Amortecedor são passivos).
O Escudo de Energia absorve o dano gastando 1.000 FE por ponto.
Calças e botas só gastam energia enquanto o jogador anda: parado, os aprimoramentos continuam ativos sem consumir nada.

### Jetpack a Hidrogênio

Vista no peito (ou nas costas, com o Curios) e segure **pular** para subir. O tanque (16.000 H) enche sozinho com o
hidrogênio dos Drives, pelo Transmissor Sem Fio. Subir com o jetpack nunca freia (o pulo continua com a força dele).
Com o aprimoramento de **Voo**, você voa como no modo criativo (dois toques no pulo) enquanto houver hidrogênio; a tecla
**H** liga/desliga o voo.

### Acessórios

- **Anel Magnético**: puxa itens e orbes de experiência num raio de 8 blocos. Agachado + clique liga/desliga;
  agachar pausa.
- **Óculos Analisadores**: mostram a composição química do bloco ou item que você mira, numa linha acima da barra
  de vida (fora do meio da tela). Com o **Jade** instalado, a fórmula aparece no próprio tooltip do Jade.

- **Alimentador Nutritivo**: quando você fica com fome, monta a comida escolhida na hora com os elementos da rede
  (pelo Transmissor Sem Fio com o seu Cartão de Rede, no alcance do cartão) e 500 FE do transmissor. Come só quando
  a comida cabe inteira na barra de fome, ou com a fome em 6 ou menos. Agachado + clique com uma comida **pesquisada**
  na outra mão escolhe a comida; sem comida na outra mão, liga/desliga. Avisa (a cada 30 s no máximo) se faltar
  sinal, energia ou elementos. Configurável em `feederEnergyPerMeal` e `feederEmergencyLevel`.

Funcionam no inventário, na cabeça (os óculos) ou nos slots do **Curios** (opcional): anel (ímã), cabeça (óculos),
costas (jetpack) e cinto (alimentador).

### Armadura Nano Desgastada

O conjunto de fim de jogo. Não tem receita: cada baú de **Cidade Ancestral** tem uma pequena chance de guardar uma
peça (já gasta pelo tempo) ou a Katana. Conserta com superliga numa bigorna.

Cada peça tem bateria 8× maior que a do Exoesqueleto (2.000.000 FE), recarrega na Bancada de Aprimoramentos ou pelo
Transmissor Sem Fio, aceita os **mesmos aprimoramentos** da peça equivalente do Exoesqueleto e, enquanto tem energia,
dá um bônus próprio:

| Peça | Proteção | Bônus |
|---|---|---|
| Elmo | 5 | Visão noturna |
| Peitoral | 10 | +5 corações |
| Calças | 8 | Mais rápido andando, nadando e voando |
| Botas | 5 | Sem dano de queda e de ambiente (magma, cacto, arbusto de frutas, estalagmite, congelamento) |

**Katana Nano Desgastada**: 12 de dano e 1,8 de velocidade de ataque enquanto tem energia (cada golpe gasta 500 FE);
sem energia, o dano cai para 1. Aprimoramentos: **Afiação** (+2 de dano por nível, até III) e o de Encantamento.

### Aprimoramento de Encantamento

Encante-o com qualquer encantamento (mesa de encantamento ou bigorna com livros) e instale num equipamento: os níveis
dele **somam** aos do equipamento, e o tooltip mostra o total (ex.: "Proteção V (+III)"). Um por equipamento. O quanto
ele pode somar depende do equipamento: até **II** no Exoesqueleto, Jetpack e Desintegrador; até **III** na Armadura e
na Katana Nano.

## Metais, ligas e minérios

### Forja de Ligas

Escolha uma receita na grade e a forja tira os elementos da rede (mais energia) e produz o lingote, repetindo enquanto
houver elementos, energia e espaço na saída. Aceita chips de velocidade e eficiência. Cada receita gasta exatamente a
composição do lingote (o aço é Fe₈C₁), então atomizar uma liga devolve o que ela custou.

| Liga | Composição | Tier |
|---|---|---|
| Aço | Fe₈ C₁ | 1 |
| Bronze | Cu₇ Sn₂ | 1 |
| Latão | Cu₆ Zn₃ | 1 |
| Aço Inoxidável | Fe₆ Cr₂ Ni₁ | 2 |
| Duralumínio | Al₇ Cu₁ Mg₁ | 2 |
| Invar | Fe₆ Ni₃ | 2 |
| Liga de Titânio | Ti₇ Al₁ V₁ | 3 |
| Carbeto de Tungstênio | W₅ C₄ | 3 |
| Superliga | Ni₅ Cr₂ Co₁ Ti₁ | 4 |

A forja também produz os metais puros (estanho, zinco, chumbo, níquel, cobalto, titânio e tungstênio) a partir dos
elementos e o wafer de silício (Si₉). As receitas ficam em `data/<namespace>/atomcraft/alloys/*.json`, então um
datapack pode adicionar, trocar ou remover receitas:

```json
{ "result": "atomcraft:steel_ingot", "count": 1, "elements": { "Fe": 8, "C": 1 }, "energy": 4000, "ticks": 100, "order": 10 }
```

Todo metal e liga tem lingote, chapa (2 lingotes → 2 chapas) e um conjunto de construção: bloco, laje, escada e muro
(também no cortador de pedras). Todos entram nas tags comuns (`c:ingots/steel`, `c:plates/steel`...), então servem nas
receitas de outros mods e vice-versa.

### Minérios

| Minério | Minério bruto dá | Ferramenta | Altura (y) | Funde em |
|---|---|---|---|---|
| Estanho | Sn₉ | pedra | -16 a 112 | lingote de estanho |
| Zinco | Zn₉ | pedra | -16 a 80 | lingote de zinco |
| Chumbo | Pb₉ | pedra | -32 a 64 | lingote de chumbo |
| Lítio | Li₆ Al₁ Si₂ | pedra | -16 a 64 | — (atomize) |
| Níquel | Ni₉ | ferro | -48 a 48 | lingote de níquel |
| Cromo | Cr₆ Fe₃ | ferro | -48 a 32 | — (atomize) |
| Cobalto | Co₉ | ferro | -64 a 24 | lingote de cobalto |
| Titânio | Ti₈ V₁ | ferro | -64 a 16 | lingote de titânio |
| Tungstênio | W₉ | diamante | -64 a -8 | lingote de tungstênio |

Todos têm variante de deepslate e são gerados em todo o Overworld. Tamanho e frequência ficam em
`data/atomcraft/worldgen/`, e cada um entra no mundo por um arquivo em `data/atomcraft/neoforge/biome_modifier/`
(um datapack pode substituí-lo para desligar um minério, por exemplo quando outro mod já gera estanho).

## Energia

A **Célula de Energia Criativa** (só no modo criativo, sem receita) está sempre cheia e envia até 100 milhões FE/t,
para testes.

O mod gera a própria energia (FE), sem depender de outro mod. Os geradores mandam energia para as máquinas
encostadas, para qualquer cabo FE de outros mods e para todas as máquinas da rede pelo **Cabo Atômico**.

| Gerador | Combustível | Geração (padrão) |
|---|---|---|
| **Combustão** (inicial) | qualquer item com carbono. Rende `C + H/4 − O` unidades × 1.600 FE: carvão 38.400 FE, tronco 22.400 FE | 60 FE/t |
| **Carbono** | carbono (C) guardado na rede, 2.000 FE por átomo | 200 FE/t |
| **Fusão** (multibloco) | 4 H → 1 He a cada ciclo de 10 ticks. Começa frio e aquece até 100% em 5 min; o hélio volta para a rede | 2.000 FE/t sem módulos, até 25.000 FE/t com módulos III |

### Armazenamento: Células de Energia e Matriz

| | Capacidade | FE/t | Receita |
|---|---|---|---|
| **Célula de Energia Básica** | 1M FE | 2.000 | chapas de chumbo, fio de cobre, redstone, bloco de redstone |
| **Célula de Energia Avançada** | 8M FE | 8.000 | chapas de cobalto, lítio bruto, circuitos, Célula Básica |
| **Célula de Energia Elite** | 64M FE | 32.000 | chapas de inox, blocos de carvão (carbono/grafeno), circuitos, Célula Avançada |
| **Matriz de Energia** (multibloco 3×5×3) | 3 × 160M = 480M FE | 256.000 por porta | controlador: superliga, circuitos, Células Elite, cristal do End |

**Lados configuráveis.** Na interface da célula, os 6 lados aparecem como um cubo planificado (frente, trás, esquerda,
direita, topo e base, relativos à frente do bloco). Clique num lado para alternar **entrada → saída → ambos →
desligado** (botão direito volta). Por padrão a frente envia e os outros lados recebem.

**Na rede.** Ligadas ao Cabo Atômico, as células recebem dos geradores da rede (as máquinas são abastecidas primeiro)
e alimentam as máquinas da rede; uma célula não manda energia para outra pela rede (só pelos lados, se você configurar).
O botão de ligar/desligar corta a saída. Ao quebrar, a célula guarda a energia no item (barra e tooltip).

**Matriz de Energia.** O controlador fica no meio da face da frente da **camada de baixo**; a estrutura fica atrás dele:

- base e topo: **Carcaças da Matriz**; no meio de cada face (3 na base, 4 no topo) pode ir uma **Interface da Matriz
  de Energia**;
- nas 3 camadas do meio: **Vidro da Matriz** em volta (8 por camada) e um **Núcleo da Matriz** no centro (3 núcleos
  empilhados).

Cabos só ligam nas Interfaces. Cada interface é de **entrada** (azul), **saída** (laranja, empurra energia para os
vizinhos) ou **entrada/saída** (vermelha, padrão): agachado + clique com a mão vazia troca. Clique normal abre a matriz.
Formada, os blocos somem e aparece o modelo da matriz; as interfaces continuam visíveis, e a bobina do centro apaga
quando a matriz está vazia. Com a estrutura incompleta, a interface lista o que falta e o botão **Mostrar estrutura**
mostra um holograma de cada peça.

Capacidades e taxas ficam na seção `energyCells` da configuração.

### Reator de Fusão (multibloco 7×7×5)

Um tokamak de formato fixo. Camadas de baixo e de cima: 7×7 com os cantos recortados, de **Carcaça do Reator**,
com o **Solenoide Central** no meio. As três camadas do meio:

```
 . C V C V C .      C = Carcaça do Reator (ou Porta do Reator)
 C . . . . . C      V = Vidro de Contenção (só na camada central; pode ser carcaça)
 V . B B B . V      B = Bobina Magnética
 C . B S B . C      S = Solenoide Central
 V . B B B . V      . = vazio (canal de plasma)
 C . . . . . C      K = Controlador (o bloco "Reator de Fusão"), no centro da frente
 . C V K V C .          da camada central, virado para fora
```

- **Portas do Reator** podem ficar no lugar de qualquer carcaça. Elas ligam o reator à rede de elementos (hidrogênio
  entra, hélio sai) e entregam energia a cabos de qualquer mod. Continuam visíveis com o reator formado.
- O botão **Mostrar estrutura** na interface do controlador mostra um holograma (bloco fantasma) de cada peça que
  falta, no lugar certo; lugares que precisam ficar vazios aparecem com contorno vermelho.
- Formado, os blocos somem e aparece o modelo grande do reator (GeckoLib), com o plasma animado.
- **Módulos** (aba lateral, 4 slots; só o maior nível de cada tipo vale):

| Módulo | I | II | III |
|---|---|---|---|
| Confinamento Magnético (energia por fusão) | +100% | +200% | +400% |
| Injetor de Combustível (duração do ciclo) | 8 ticks | 6 ticks | 4 ticks |
| Reciclador de Hidrogênio (chance de devolver 1 H) | 25% | 50% | 75% |
| Ignição a Plasma (aquecimento; padrão 5 min) | 2 min | 1 min | 30 s |

As schematics dos módulos são fabricadas no Sintetizador e aparecem em baús: nível I em fortalezas do Nether e bastiões,
nível II em bastiões e cidades do End, nível III em cidades do End e **cidades ancestrais**.

### Modelo do reator no Blockbench

O modelo grande usa o **GeckoLib** (dependência obrigatória). No Blockbench, instale o plugin *GeckoLib Animation Utils*
e crie um projeto **GeckoLib Animated Model** (tipo "Block/Item"). Esse formato não tem o limite de 3×3×3 dos modelos
comuns. Arquivos:

- `assets/atomcraft/geckolib/models/block/fusion_reactor_formed.geo.json`
- `assets/atomcraft/geckolib/animations/block/fusion_reactor_formed.animation.json` (animação `plasma`, em loop
  enquanto o reator está aceso)
- `assets/atomcraft/textures/block/fusion_reactor_formed.png` e `fusion_reactor_formed_glowmask.png` (partes que brilham)

O ponto (0, 0, 0) do modelo é o centro da base da estrutura (7×5×7 blocos = 112×80×112 pixels) e a frente, onde fica o
controlador, aponta para o norte (−Z).

## Terminal de Elementos

O **Terminal de Elementos** é o painel de controle da rede. Os botões embaixo, à esquerda, trocam entre duas abas:

- **Elementos**: todo o estoque da rede organizado como uma tabela periódica. Clique num elemento para definir a
  **reserva mínima** dele (botões −1k … +1k; Shift ×10; 0 zera). Máquinas (e o AE2) não usam o que estiver abaixo da
  reserva, então dá para guardar, por exemplo, hidrogênio para o jetpack ou carbono para o Alimentador. Elementos com
  reserva ganham um canto laranja (vermelho se o estoque já está abaixo dela). Com vários terminais na mesma rede,
  vale a maior reserva de cada elemento.
- **Máquinas**: lista das máquinas conectadas à rede, com posição, status e **prioridade** (−9 a +9; Shift ±5).
  Quando uma máquina de prioridade maior fica sem um elemento, as de prioridade menor esperam (por até 2 s depois do
  último pedido dela) até que ela consiga o que precisa. Máquinas de mesma prioridade não se bloqueiam.

## Manual Atômico (GuideME, opcional)

Com o [GuideME](https://www.curseforge.com/minecraft/mc-mods/guideme) instalado (o AE2 já traz ele), o mod ganha um
guia dentro do jogo: segure **G** sobre qualquer item do AtomCraft para abrir a página dele, ou faça o **Manual
Atômico** (livro + Lente Atômica + redstone; também fica na aba do criativo). As páginas têm receitas, cenas 3D que dá para
girar e links entre os tópicos. Sem o GuideME o mod funciona normalmente, só sem o guia.
Hoje o manual cobre: primeiros passos, elementos e pesquisa, rede, upgrades, máquinas básicas, metais e minérios,
Forja de Ligas, Sintetizador, energia (geradores, células e Matriz de Energia), multiblocos (Reator de Fusão e
Replicador Quântico), Replicador Avançado, logística (conduítes, tubos, fluidos, Façades e AE2), produção (Pesca,
Poções e Reconstrutor Orgânico), equipamentos (acesso sem fio, Desintegrador, Bancada de Aprimoramentos, Exoesqueleto,
Jetpack, acessórios, ferramentas de liga e Armadura Nano) e mundo (Âncora Quântica, Cápsula de Restauração, Moldura
Ender Antiga e Laboratórios de Pesquisa).

As páginas são arquivos Markdown em `src/main/resources/assets/atomcraft/guides/atomcraft/manual/` (inglês) e
`.../manual/_pt_br/` (português), e você pode editá-las à vontade: o gerador não mexe nelas. A sintaxe (tags como
`<ItemLink>`, `<RecipeFor>`, `<GameScene>`) está em [guideme.appliedenergistics.org](https://guideme.appliedenergistics.org/authoring/).

## Comandos

- `/atomcraft valor`: mostra fórmula, raridade, energia, tempo e pesquisa do item na mão
- `/atomcraft pesquisa desbloquear`: pesquisa o item na mão (operadores)
- `/atomcraft pesquisa tudo`: pesquisa todos os itens (operadores, útil para testes)

## Configuração

`config/atomcraft-common.toml`: FE por massa atômica (Replicador e Atomizador; 0 desliga o consumo do Atomizador),
multiplicadores de tempo, capacidade e entrada de energia das máquinas, ticks por item no Analisador e
geração, capacidade e saída de cada gerador.

## Editando modelos e texturas

A aparência fica em `src/main/resources/assets/atomcraft/`: `textures/` (PNGs 16×16), `models/` (JSON),
`blockstates/` e `items/`. Use o **Blockbench** para modelos (projeto "Java Block/Item") e qualquer editor de
pixel art para texturas. No jogo, **F3 + T** recarrega os recursos.

Os dados do mod (composições, receitas, loot, traduções) são gerados por `tools/gen_resources.py`
(`python3 tools/gen_resources.py .`, precisa do Pillow). O script **nunca sobrescreve** modelos, blockstates,
definições de itens e texturas que já existem: ele só cria os arquivos iniciais de blocos e itens novos.
`--force` recria tudo do zero.

Arquivos derivados da sua arte, que o script sempre recria:
- `models/item/element_disk_*.json` e `textures/item/disk_*.png`: todos os discos usam o modelo `models/item/disk.json`;
  as texturas de cada nível são a `disk.png` com a etiqueta verde trocada pela cor do nível.
- `models/block/drive_frame.json`: o `drive.json` sem os elementos chamados **"drive"**. Esses elementos marcam os
  slots no Blockbench; no jogo, os discos de verdade são desenhados por código nas mesmas posições.
- O **Analisador** é um modelo GeckoLib (`geckolib/models/block/analyzer.geo.json`, animações `idle` e `analyzing`);
  o item também usa o modelo animado.

### Armaduras no Blockbench (GeckoLib)

O Jetpack e a Armadura Nano Desgastada usam modelos do GeckoLib. Para criar ou editar:

1. **File > New > GeckoLib Animated Model** e escolha o tipo **Armor**. O Blockbench cria o boneco de referência
   (cubos "dontTouch", que não são exportados) e as pastas onde as peças vão.
2. Coloque os cubos dentro das pastas certas: `armorHead` (capacete), `armorBody`, `armorRightArm` e
   `armorLeftArm` (peitoral), `armorRightLeg` e `armorLeftLeg` (calças), `armorRightBoot` e `armorLeftBoot`
   (botas). No AtomCraft há mais uma, opcional: `armorWaist`, a cintura das calças (acompanha o tronco).
   Subpastas dentro delas (como os chifres do capacete) acompanham a pasta de cima.
3. **File > Export > Export GeckoLib Model** e salve como `geckolib/models/item/<nome>.geo.json`. A textura vai em
   `textures/item/armor/<nome>.png` (<nome> = `hydrogen_jetpack` ou `weathered_nano_armor`).

Um projeto "Minecraft Skin" convertido para GeckoLib também funciona, desde que as pastas tenham esses nomes.
O script `tools/bbmodel_to_geo.py` converte um `.bbmodel` direto para `.geo.json`, se preferir.
Para modelos de bloco comuns (formato Java), `tools/bbmodel_to_java.py entrada.bbmodel saida.json --texture atomcraft:block/nome`
gera o `.json` (reescala UVs de texturas 32×32, omite faces sem textura e exporta rotações em vários eixos).

### Canos e cabos no Blockbench

Canos e cabos usam o **multipart** dos blockstates do Minecraft (não precisam de GeckoLib nem de "bones"): o modelo é
dividido em peças e o blockstate liga cada peça conforme as conexões.

1. Faça o **núcleo** (o cubo do meio) num modelo, por exemplo `basic_fluid_pipe_core.json`.
2. Faça **um braço só**, apontando para o **norte** (de z 0 até o núcleo), em outro modelo: `basic_fluid_pipe_side.json`.
   O blockstate gira esse mesmo braço para os outros 5 lados (`y` 90/180/270 e `x` 90/270), então não modele os 6.
3. Peças opcionais por modo também apontam para o norte, como o aro do modo puxar (`fluid_pipe_pull.json`).
4. Para o ícone no inventário, um modelo de item (`basic_fluid_pipe_item.json`) com o núcleo e um braço reto.

Exporte cada parte como "Java Block/Item" com esses nomes e substitua os arquivos em `models/block/`; o script não
os sobrescreve. Os cabos atômicos seguem o mesmo esquema (`cable_core.json`, `cable_side.json`, `cable_item.json`).

## Desenvolvimento

Pré-requisito: **JDK 25**.

```bash
./gradlew runClient   # abre o Minecraft com o mod
./gradlew build       # gera o .jar em build/libs/
```

Cada push compila o mod no GitHub Actions e:

- liga um servidor dedicado que executa um autoteste do ciclo completo (atomizar → armazenar → pesquisar → replicar);
- abre o cliente numa tela virtual para conferir texturas e modelos;
- roda o **modo vitrine**, que monta as máquinas com dados de exemplo e publica um print de cada interface
  no branch [`ci-screenshots`](../../tree/ci-screenshots).

O `.jar` fica disponível em **Actions → Artifacts**.

## Roadmap

- [x] Interface gráfica nas máquinas (tema tecnológico)
- [x] Energia FE no Replicador
- [x] Rede de armazenamento com discos
- [x] Pesquisa por jogador
- [x] Valores derivados das receitas
- [x] Geradores próprios (combustão, carbono e fusão)
- [x] Terminal de Elementos (tabela periódica, reserva mínima, prioridade e lista de máquinas)
- [x] Descoberta dos elementos
- [x] Botão de ligar/desligar, aba de dono e upgrades (velocidade e eficiência)
- [x] Sintetizador e schematics no loot do mundo
- [x] Ligas, Forja de Ligas, minérios novos e blocos de construção
- [x] Complexidade e níveis de replicador (Avançado e Quântico)
- [x] Células de Energia e Matriz de Energia
- [x] Ferramentas/armaduras de liga, Transmissor Sem Fio, Cartão de Rede e Desintegrador Atômico
- [x] Bancada de Aprimoramentos, Exoesqueleto, Jetpack a Hidrogênio, Anel Magnético, Óculos Analisadores e Curios
- [ ] Suporte a fluidos (tanques e fluid pipes)
- [ ] Texturas e modelos definitivos
- [ ] Integração com JEI/EMI (mostrar fórmula e custo)
- [ ] Terminal para acessar a rede à distância
- [ ] Permissões por máquina

## Licença

[MIT](LICENSE)
