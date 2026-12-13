package com.atomcraft;

import net.neoforged.neoforge.common.ModConfigSpec;

/** Configurações do mod (config/atomcraft-common.toml). */
public final class Config {

    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    static {
        BUILDER.push("replicator");
    }

    public static final ModConfigSpec.DoubleValue FE_PER_MASS = BUILDER
            .comment("FE gasto por unidade de massa atômica ao replicar (multiplicado pela raridade)")
            .defineInRange("fePerAtomicMass", 2.0, 0.0, 1_000_000.0);

    public static final ModConfigSpec.DoubleValue REPLICATION_TIME = BUILDER
            .comment("Multiplicador do tempo de replicação")
            .defineInRange("timeMultiplier", 1.0, 0.01, 100.0);

    public static final ModConfigSpec.IntValue REPLICATOR_CAPACITY = BUILDER
            .comment("Capacidade de energia do Replicador Atômico (FE)")
            .defineInRange("energyCapacity", 2_000_000, 1_000, Integer.MAX_VALUE);

    public static final ModConfigSpec.IntValue REPLICATOR_MAX_INPUT = BUILDER
            .comment("Máximo de FE recebido por tick")
            .defineInRange("maxEnergyInput", 50_000, 1, Integer.MAX_VALUE);

    // Complexidade: quantos elementos diferentes um item pode ter para cada nível de replicador (-1 = sem limite)
    public static final ModConfigSpec.IntValue REPLICATOR_MAX_ELEMENTS = BUILDER
            .comment("Replicador Atômico: máximo de elementos diferentes no item (-1 = sem limite)")
            .defineInRange("maxElements", 4, -1, 128);

    public static final ModConfigSpec.BooleanValue REPLICATOR_EXOTICS = BUILDER
            .comment("Replicador Atômico: pode replicar itens com elementos exóticos (Rs, Lm, En...)")
            .define("allowExotics", false);

    static {
        BUILDER.pop().push("advancedReplicator");
    }

    public static final ModConfigSpec.IntValue ADVANCED_MAX_ELEMENTS = BUILDER
            .comment("Replicador Avançado: máximo de elementos diferentes no item (-1 = sem limite)")
            .defineInRange("maxElements", 6, -1, 128);

    public static final ModConfigSpec.BooleanValue ADVANCED_EXOTICS = BUILDER
            .comment("Replicador Avançado: pode replicar itens com elementos exóticos")
            .define("allowExotics", true);

    static {
        BUILDER.pop().push("quantumReplicator");
    }

    public static final ModConfigSpec.IntValue QUANTUM_MAX_ELEMENTS = BUILDER
            .comment("Replicador Quântico: máximo de elementos diferentes no item (-1 = sem limite)")
            .defineInRange("maxElements", -1, -1, 128);

    public static final ModConfigSpec.BooleanValue QUANTUM_EXOTICS = BUILDER
            .comment("Replicador Quântico: pode replicar itens com elementos exóticos")
            .define("allowExotics", true);

    static {
        BUILDER.pop().push("atomizer");
    }

    public static final ModConfigSpec.DoubleValue ATOMIZE_FE_PER_MASS = BUILDER
            .comment("FE gasto por unidade de massa atômica ao atomizar (0 desliga o consumo de energia)")
            .defineInRange("fePerAtomicMass", 0.25, 0.0, 1_000_000.0);

    public static final ModConfigSpec.IntValue ATOMIZER_CAPACITY = BUILDER
            .comment("Capacidade de energia do Atomizador (FE)")
            .defineInRange("energyCapacity", 200_000, 1_000, Integer.MAX_VALUE);

    public static final ModConfigSpec.IntValue ATOMIZER_MAX_INPUT = BUILDER
            .comment("Máximo de FE recebido por tick pelo Atomizador")
            .defineInRange("maxEnergyInput", 10_000, 1, Integer.MAX_VALUE);

    public static final ModConfigSpec.DoubleValue ATOMIZE_TIME = BUILDER
            .comment("Multiplicador do tempo de atomização")
            .defineInRange("timeMultiplier", 1.0, 0.01, 100.0);

    static {
        BUILDER.pop().push("analyzer");
    }

    public static final ModConfigSpec.IntValue ANALYZE_TICKS = BUILDER
            .comment("Ticks para analisar cada unidade de item (20 ticks = 1 segundo)")
            .defineInRange("ticksPerItem", 10, 1, 1200);

    static {
        BUILDER.pop().push("generators");
    }

    public static final ModConfigSpec.IntValue COMBUSTION_FE_PER_UNIT = BUILDER
            .comment("Gerador de Combustão: FE por unidade de combustível (C + H/4 − O). Carvão (C24) = 24 unidades")
            .defineInRange("combustionFePerUnit", 1600, 1, 1_000_000);

    public static final ModConfigSpec.IntValue COMBUSTION_RATE = BUILDER
            .comment("Gerador de Combustão: FE gerado por tick")
            .defineInRange("combustionRate", 60, 1, 1_000_000);

    public static final ModConfigSpec.IntValue CARBON_FE_PER_ATOM = BUILDER
            .comment("Gerador de Carbono: FE por átomo de carbono queimado da rede")
            .defineInRange("carbonFePerAtom", 2000, 1, 1_000_000);

    public static final ModConfigSpec.IntValue CARBON_RATE = BUILDER
            .comment("Gerador de Carbono: FE gerado por tick")
            .defineInRange("carbonRate", 200, 1, 1_000_000);

    public static final ModConfigSpec.IntValue FUSION_FE_PER_CYCLE = BUILDER
            .comment("Reator de Fusão: FE por ciclo (4 H → 1 He) na temperatura máxima. Um ciclo dura 10 ticks")
            .defineInRange("fusionFePerCycle", 20_000, 1, 100_000_000);

    public static final ModConfigSpec.IntValue FUSION_WARMUP_TICKS = BUILDER
            .comment("Reator de Fusão: ticks para o plasma ir de frio à temperatura máxima (padrão: 5 minutos)")
            .defineInRange("fusionWarmupTicks", 6000, 20, 1_000_000);

    public static final ModConfigSpec.IntValue FUSION_CAPACITY = BUILDER
            .comment("Reator de Fusão: capacidade de energia (FE)")
            .defineInRange("fusionCapacity", 10_000_000, 1_000, Integer.MAX_VALUE);

    public static final ModConfigSpec.IntValue FUSION_MAX_OUTPUT = BUILDER
            .comment("Reator de Fusão: máximo de FE enviado por tick")
            .defineInRange("fusionMaxOutput", 200_000, 1, Integer.MAX_VALUE);

    public static final ModConfigSpec.IntValue GENERATOR_CAPACITY = BUILDER
            .comment("Capacidade de energia dos geradores (FE)")
            .defineInRange("generatorCapacity", 500_000, 1_000, Integer.MAX_VALUE);

    public static final ModConfigSpec.IntValue GENERATOR_MAX_OUTPUT = BUILDER
            .comment("Máximo de FE que cada gerador envia por tick")
            .defineInRange("generatorMaxOutput", 20_000, 1, Integer.MAX_VALUE);

    static {
        BUILDER.pop().push("energyCells");
    }

    public static final ModConfigSpec.IntValue CELL_BASIC_CAPACITY = BUILDER
            .comment("Célula de Energia Básica: capacidade (FE)").defineInRange("basicCapacity", 1_000_000, 1_000, Integer.MAX_VALUE);
    public static final ModConfigSpec.IntValue CELL_BASIC_RATE = BUILDER
            .comment("Célula de Energia Básica: FE por tick (entrada e saída)").defineInRange("basicRate", 2_000, 1, Integer.MAX_VALUE);
    public static final ModConfigSpec.IntValue CELL_ADVANCED_CAPACITY = BUILDER
            .comment("Célula de Energia Avançada: capacidade (FE)").defineInRange("advancedCapacity", 8_000_000, 1_000, Integer.MAX_VALUE);
    public static final ModConfigSpec.IntValue CELL_ADVANCED_RATE = BUILDER
            .comment("Célula de Energia Avançada: FE por tick").defineInRange("advancedRate", 8_000, 1, Integer.MAX_VALUE);
    public static final ModConfigSpec.IntValue CELL_ELITE_CAPACITY = BUILDER
            .comment("Célula de Energia Elite: capacidade (FE)").defineInRange("eliteCapacity", 64_000_000, 1_000, Integer.MAX_VALUE);
    public static final ModConfigSpec.IntValue CELL_ELITE_RATE = BUILDER
            .comment("Célula de Energia Elite: FE por tick").defineInRange("eliteRate", 32_000, 1, Integer.MAX_VALUE);
    public static final ModConfigSpec.IntValue MATRIX_CORE_CAPACITY = BUILDER
            .comment("Matriz de Energia: capacidade de cada um dos 3 núcleos (FE)").defineInRange("matrixCoreCapacity", 160_000_000, 1_000, 700_000_000);
    public static final ModConfigSpec.IntValue MATRIX_RATE = BUILDER
            .comment("Matriz de Energia: FE por tick em cada porta (e pela rede)").defineInRange("matrixRate", 256_000, 1, Integer.MAX_VALUE);

    static {
        BUILDER.pop().push("wireless");
    }

    public static final ModConfigSpec.IntValue CARD_BASIC_RANGE = BUILDER
            .comment("Alcance do Cartão de Rede (básico) em blocos, do transmissor até o jogador")
            .defineInRange("basicCardRange", 64, 1, 100_000);
    public static final ModConfigSpec.IntValue CARD_ADVANCED_RANGE = BUILDER
            .comment("Alcance do Cartão de Rede Avançado em blocos (o Infinito não tem limite na mesma dimensão; o Dimensional funciona em qualquer dimensão)")
            .defineInRange("advancedCardRange", 512, 1, 1_000_000);
    public static final ModConfigSpec.IntValue TRANSMITTER_CAPACITY = BUILDER
            .comment("Transmissor Sem Fio: energia guardada para os equipamentos (FE)")
            .defineInRange("transmitterCapacity", 1_000_000, 1_000, Integer.MAX_VALUE);
    public static final ModConfigSpec.IntValue DISINTEGRATOR_ENERGY = BUILDER
            .comment("Desintegrador Atômico: FE por bloco quebrado")
            .defineInRange("disintegratorEnergyPerBlock", 200, 0, 1_000_000);

    static {
        BUILDER.pop().push("equipment");
    }

    public static final ModConfigSpec.IntValue EXO_CHARGE = BUILDER
            .comment("Exoesqueleto: FE por segundo que cada peça recebe do Transmissor Sem Fio")
            .defineInRange("exoChargePerSecond", 20_000, 0, Integer.MAX_VALUE);
    public static final ModConfigSpec.IntValue SHIELD_ENERGY = BUILDER
            .comment("Escudo de energia do Exoesqueleto: FE gastos por ponto de dano absorvido")
            .defineInRange("shieldEnergyPerDamage", 1_000, 1, 1_000_000);
    public static final ModConfigSpec.IntValue JETPACK_TANK = BUILDER
            .comment("Jetpack: capacidade do tanque (átomos de hidrogênio)")
            .defineInRange("jetpackTank", 16_000, 100, 10_000_000);
    public static final ModConfigSpec.IntValue JETPACK_USE = BUILDER
            .comment("Jetpack: hidrogênio por tick subindo (×(1 + nível do Propulsor)); flutuando gasta este valor")
            .defineInRange("jetpackUsePerTick", 1, 0, 1_000);
    public static final ModConfigSpec.IntValue JETPACK_REFUEL = BUILDER
            .comment("Jetpack: hidrogênio por segundo tirado dos Drives pelo Transmissor Sem Fio")
            .defineInRange("jetpackRefuelPerSecond", 400, 0, 1_000_000);
    public static final ModConfigSpec.IntValue BENCH_CAPACITY = BUILDER
            .comment("Bancada de Módulos: energia guardada (FE)")
            .defineInRange("benchCapacity", 500_000, 1_000, Integer.MAX_VALUE);
    public static final ModConfigSpec.IntValue BENCH_CHARGE = BUILDER
            .comment("Bancada de Módulos: FE por tick para recarregar o equipamento e a armadura vestida")
            .defineInRange("benchChargePerTick", 10_000, 1, Integer.MAX_VALUE);
    public static final ModConfigSpec.IntValue ANVIL_CAPACITY = BUILDER
            .comment("Bigorna Elétrica: energia guardada (FE)")
            .defineInRange("anvilCapacity", 500_000, 1, Integer.MAX_VALUE);
    public static final ModConfigSpec.IntValue ANVIL_ENERGY_BASE = BUILDER
            .comment("Bigorna Elétrica: FE fixos por operação")
            .defineInRange("anvilEnergyBase", 2_000, 0, Integer.MAX_VALUE);
    public static final ModConfigSpec.IntValue ANVIL_ENERGY_PER_LEVEL = BUILDER
            .comment("Bigorna Elétrica: FE a mais por nível de experiência do custo")
            .defineInRange("anvilEnergyPerLevel", 1_000, 0, 1_000_000);
    public static final ModConfigSpec.DoubleValue SIPHON_FE_PER_DAMAGE = BUILDER
            .comment("Sifão de Energia: FE por ponto de dano causado, para as baterias da armadura")
            .defineInRange("siphonFePerDamage", 500.0, 0.0, 1_000_000.0);
    public static final ModConfigSpec.IntValue SELF_REPAIR_POINTS = BUILDER
            .comment("Autorreparo Elétrico: pontos de durabilidade consertados por segundo")
            .defineInRange("selfRepairPoints", 2, 1, 1000);
    public static final ModConfigSpec.IntValue SELF_REPAIR_FE_PER_POINT = BUILDER
            .comment("Autorreparo Elétrico: FE por ponto de durabilidade")
            .defineInRange("selfRepairFePerPoint", 200, 0, 1_000_000);
    public static final ModConfigSpec.IntValue TELEPORTER_CAPACITY = BUILDER
            .comment("Teleporter: energia guardada (FE)")
            .defineInRange("teleporterCapacity", 1_000_000, 1, Integer.MAX_VALUE);
    public static final ModConfigSpec.IntValue TELEPORTER_BASE_ENERGY = BUILDER
            .comment("Teleporter: FE fixos por teleporte na mesma dimensão")
            .defineInRange("teleporterBaseEnergy", 10_000, 0, Integer.MAX_VALUE);
    public static final ModConfigSpec.IntValue TELEPORTER_ENERGY_PER_BLOCK = BUILDER
            .comment("Teleporter: FE a mais por bloco de distância (mesma dimensão; o total não passa do custo entre dimensões)")
            .defineInRange("teleporterEnergyPerBlock", 50, 0, 1_000_000);
    public static final ModConfigSpec.IntValue TELEPORTER_CROSS_DIM_ENERGY = BUILDER
            .comment("Teleporter: FE por teleporte entre dimensões")
            .defineInRange("teleporterCrossDimensionEnergy", 250_000, 0, Integer.MAX_VALUE);
    public static final ModConfigSpec.IntValue TELEPORTER_BLOCKS_PER_HELIUM = BUILDER
            .comment("Teleporter: blocos de distância por átomo de hélio (mínimo 1 He por teleporte)")
            .defineInRange("teleporterBlocksPerHelium", 256, 1, 1_000_000);
    public static final ModConfigSpec.IntValue TELEPORTER_CROSS_DIM_HELIUM = BUILDER
            .comment("Teleporter: hélio por teleporte entre dimensões (e o máximo na mesma dimensão)")
            .defineInRange("teleporterCrossDimensionHelium", 16, 0, 1_000_000);
    public static final ModConfigSpec.IntValue TELEPORTER_COOLDOWN = BUILDER
            .comment("Teleporter: espera entre teleportes de um jogador (ticks)")
            .defineInRange("teleporterCooldownTicks", 40, 0, 72_000);
    public static final ModConfigSpec.IntValue CRYO_HELIUM = BUILDER
            .comment("Chip de Criogenia: átomos de hélio por chip a cada período, enquanto a máquina trabalha")
            .defineInRange("cryoHeliumPerChip", 1, 0, 1_000_000);
    public static final ModConfigSpec.IntValue CRYO_PERIOD = BUILDER
            .comment("Chip de Criogenia: duração do período (ticks) pago por vez")
            .defineInRange("cryoPeriodTicks", 200, 1, 72_000);
    public static final ModConfigSpec.IntValue FEEDER_ENERGY = BUILDER
            .comment("Alimentador Nutritivo: FE tirados do transmissor por refeição (além dos elementos da comida)")
            .defineInRange("feederEnergyPerMeal", 500, 0, 1_000_000);
    public static final ModConfigSpec.IntValue FEEDER_EMERGENCY = BUILDER
            .comment("Alimentador Nutritivo: com a fome neste nível ou abaixo, come mesmo que desperdice parte da comida")
            .defineInRange("feederEmergencyLevel", 6, 0, 20);
    public static final ModConfigSpec.IntValue MAGNET_RANGE = BUILDER
            .comment("Anel Magnético: raio em blocos")
            .defineInRange("magnetRange", 8, 1, 32);

    static {
        BUILDER.pop().push("chunkLoader");
    }

    public static final ModConfigSpec.BooleanValue CHUNK_LOADER_ENABLED = BUILDER
            .comment("Carregador de Chunks ativo (desligue em modpacks com outro sistema, como FTB Chunks)")
            .define("enabled", true);
    public static final ModConfigSpec.IntValue CHUNK_LOADER_RADIUS = BUILDER
            .comment("Raio da grade em chunks em volta do carregador (0 = só a chunk dele; 2 = grade 5×5)")
            .defineInRange("radius", 2, 0, 2);
    public static final ModConfigSpec.IntValue CHUNK_LOADER_MAX_CHUNKS = BUILDER
            .comment("Máximo de chunks carregadas por carregador")
            .defineInRange("maxChunks", 9, 1, 25);
    public static final ModConfigSpec.IntValue CHUNK_LOADER_ENERGY = BUILDER
            .comment("FE por tick para cada chunk carregada (0 = de graça)")
            .defineInRange("energyPerChunk", 25, 0, 1_000_000);
    public static final ModConfigSpec.IntValue CHUNK_LOADER_SPAWN_ENERGY = BUILDER
            .comment("FE por tick a mais, por chunk, com o bloqueio de spawn ligado")
            .defineInRange("spawnBlockEnergyPerChunk", 15, 0, 1_000_000);
    public static final ModConfigSpec.IntValue CHUNK_LOADER_CAPACITY = BUILDER
            .comment("Energia guardada no carregador (FE)")
            .defineInRange("capacity", 500_000, 1_000, Integer.MAX_VALUE);

    static {
        BUILDER.pop().push("weatheredNano");
    }

    public static final ModConfigSpec.IntValue KATANA_ENERGY = BUILDER
            .comment("Katana Nano Desgastada: FE gastos por golpe")
            .defineInRange("katanaEnergyPerHit", 500, 0, 1_000_000);
    public static final ModConfigSpec.IntValue NANO_BONUS_ENERGY = BUILDER
            .comment("Armadura Nano Desgastada: FE por tick de cada bônus ativo (visão noturna, vida, velocidade)")
            .defineInRange("bonusEnergyPerTick", 5, 0, 100_000);
    public static final ModConfigSpec.IntValue NANO_BOOTS_ENERGY = BUILDER
            .comment("Botas Nano Desgastadas: FE gastos a cada dano de queda/ambiente anulado")
            .defineInRange("bootsEnergyPerHit", 200, 0, 1_000_000);

    static {
        BUILDER.pop().push("restorationPod");
    }
    public static final ModConfigSpec.IntValue POD_ENERGY = BUILDER
            .comment("Cápsula de Restauração: FE gastos para reconstruir o corpo (o backup só funciona com essa energia guardada)")
            .defineInRange("energyPerRestore", 250_000, 0, Integer.MAX_VALUE);
    public static final ModConfigSpec.IntValue POD_CAPACITY = BUILDER
            .comment("Cápsula de Restauração: energia máxima guardada")
            .defineInRange("capacity", 500_000, 1, Integer.MAX_VALUE);
    public static final ModConfigSpec.ConfigValue<String> POD_BODY = BUILDER
            .comment("Cápsula de Restauração: elementos tirados da rede para reconstruir o corpo (fórmula, ex.: \"C64 H128 O96\")")
            .define("bodyElements", "C64 H128 O96 N16 Ca16 P8");
    public static final ModConfigSpec.BooleanValue POD_NEEDS_TRANSMITTER = BUILDER
            .comment("Cápsula de Restauração: o backup só é feito se um Transmissor Sem Fio da rede dela alcançar o jogador ao morrer")
            .define("requireTransmitter", true);
    static {
        BUILDER.pop().push("pump");
    }

    public static final ModConfigSpec.IntValue PUMP_ENERGY = BUILDER
            .comment("Bomba: FE gastos por balde (1.000 mB) bombeado")
            .defineInRange("energyPerBucket", 200, 0, 1_000_000);
    public static final ModConfigSpec.IntValue PUMP_TICKS = BUILDER
            .comment("Bomba: ticks entre um balde e outro")
            .defineInRange("ticksPerBucket", 10, 1, 1_200);
    public static final ModConfigSpec.IntValue PUMP_RANGE = BUILDER
            .comment("Bomba: distância máxima (em blocos) das fontes que ela alcança")
            .defineInRange("range", 32, 1, 128);
    public static final ModConfigSpec.BooleanValue PUMP_INFINITE_WATER = BUILDER
            .comment("Bomba: não remove fontes de água (a água é infinita, como num poço)")
            .define("infiniteWater", true);
    public static final ModConfigSpec.IntValue PUMP_INFINITE_POOL = BUILDER
            .comment("Bomba: lagos de outros fluidos (ex.: lava) com pelo menos tantas fontes contam como infinitos e não são removidos",
                    "(como o Create faz com a lava). 0 desliga. Ignorado quando a bomba está no modo \"remover fontes\".")
            .defineInRange("infinitePoolSize", 1000, 0, 100_000);
    public static final ModConfigSpec.IntValue PUMP_CAPACITY = BUILDER
            .comment("Energia guardada na bomba (FE)")
            .defineInRange("capacity", 100_000, 1_000, Integer.MAX_VALUE);

    static {
        BUILDER.pop().push("fishing");
    }

    public static final ModConfigSpec.IntValue FISHING_ENERGY = BUILDER
            .comment("Máquina de Pesca: FE gastos por tick enquanto espera a fisgada")
            .defineInRange("energyPerTick", 20, 0, 100_000);
    public static final ModConfigSpec.IntValue FISHING_CAPACITY = BUILDER
            .comment("Energia guardada na Máquina de Pesca (FE)")
            .defineInRange("capacity", 50_000, 1_000, Integer.MAX_VALUE);
    public static final ModConfigSpec.IntValue FISHING_BAIT_TICKS = BUILDER
            .comment("Máquina de Pesca: ticks a menos de espera com isca (além de +1 de sorte); a isca gasta 1 por fisgada")
            .defineInRange("baitTicks", 100, 0, 600);

    static {
        BUILDER.pop().push("organic_reconstructor");
    }

    public static final ModConfigSpec.IntValue RECONSTRUCTOR_CAPACITY = BUILDER
            .comment("Energia guardada no Reconstrutor Orgânico (FE)")
            .defineInRange("capacity", 500_000, 10_000, Integer.MAX_VALUE);
    public static final ModConfigSpec.IntValue RECONSTRUCTOR_MAX_NEARBY = BUILDER
            .comment("Reconstrutor Orgânico: para de criar quando há esse número de mobs do mesmo tipo a até 8 blocos")
            .defineInRange("maxNearby", 16, 1, 256);

    static {
        BUILDER.pop();
    }

    public static final ModConfigSpec SPEC = BUILDER.build();

    private Config() {}
}
