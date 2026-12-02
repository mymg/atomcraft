package com.atomcraft.worldgen;

import com.atomcraft.decor.ModDecor;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

import java.util.ArrayList;
import java.util.List;

/**
 * Sorteia UM Cache de Laboratório da estrutura e troca a tabela de loot dele pela tabela "rara"
 * (a única com chance de peça Nano Desgastada). Assim cada laboratório dá no máximo uma peça.
 */
public class RareCacheProcessor extends StructureProcessor {

    public static final MapCodec<RareCacheProcessor> CODEC = Codec.STRING.fieldOf("loot_table")
            .xmap(RareCacheProcessor::new, processor -> processor.lootTable);

    private final String lootTable;

    public RareCacheProcessor(String lootTable) {
        this.lootTable = lootTable;
    }

    @Override
    public List<StructureTemplate.StructureBlockInfo> finalizeProcessing(ServerLevelAccessor level, BlockPos offset, BlockPos pos,
            List<StructureTemplate.StructureBlockInfo> originalBlockInfos, List<StructureTemplate.StructureBlockInfo> processedBlockInfos,
            StructurePlaceSettings settings) {
        List<Integer> caches = new ArrayList<>();
        for (int i = 0; i < processedBlockInfos.size(); i++) {
            StructureTemplate.StructureBlockInfo info = processedBlockInfos.get(i);
            if (info.state().is(ModDecor.LABORATORY_CACHE.get()) && info.nbt() != null) caches.add(i);
        }
        if (caches.isEmpty()) return processedBlockInfos;
        RandomSource random = settings.getRandom(offset);
        int chosen = caches.get(random.nextInt(caches.size()));
        StructureTemplate.StructureBlockInfo info = processedBlockInfos.get(chosen);
        CompoundTag nbt = info.nbt().copy();
        nbt.putString("LootTable", lootTable);
        List<StructureTemplate.StructureBlockInfo> result = new ArrayList<>(processedBlockInfos);
        result.set(chosen, new StructureTemplate.StructureBlockInfo(info.pos(), info.state(), nbt));
        return result;
    }

    @Override
    protected StructureProcessorType<?> getType() {
        return ModWorldgen.RARE_CACHE.get();
    }
}
