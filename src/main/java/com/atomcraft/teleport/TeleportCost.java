package com.atomcraft.teleport;

import com.atomcraft.Config;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;

/**
 * Custo de um teleporte: energia do Teleporter de origem e hélio da rede dele (resfria o núcleo quântico).
 * Na mesma dimensão cresce com a distância (até o custo entre dimensões); entre dimensões é fixo.
 */
public record TeleportCost(long energy, int helium) {

    public static TeleportCost between(Identifier fromDim, BlockPos from, Identifier toDim, BlockPos to) {
        long cross = Config.TELEPORTER_CROSS_DIM_ENERGY.get();
        if (!fromDim.equals(toDim)) return new TeleportCost(cross, Config.TELEPORTER_CROSS_DIM_HELIUM.get());
        double distance = Math.sqrt(from.distSqr(to));
        long energy = Math.min(cross, Config.TELEPORTER_BASE_ENERGY.get() + Math.round(distance * Config.TELEPORTER_ENERGY_PER_BLOCK.get()));
        int blocksPerHelium = Math.max(1, Config.TELEPORTER_BLOCKS_PER_HELIUM.get());
        int helium = Math.max(1, (int) Math.ceil(distance / blocksPerHelium));
        return new TeleportCost(energy, Math.min(helium, Config.TELEPORTER_CROSS_DIM_HELIUM.get()));
    }
}
