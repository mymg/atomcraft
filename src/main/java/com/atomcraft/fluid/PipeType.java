package com.atomcraft.fluid;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.capabilities.Capabilities;

/**
 * O que um tubo transporta. Todos usam os mesmos níveis ({@link FluidTier}), os mesmos modos de lado
 * (normal / puxar / desligado) e a mesma rede ({@link PipeNetwork}).
 * <ul>
 *   <li>Fluido: mB por tick.</li>
 *   <li>Energia: FE por tick.</li>
 *   <li>Itens: itens a cada {@link #ITEM_PERIOD} ticks (o tooltip mostra por segundo).</li>
 * </ul>
 */
public enum PipeType {
    FLUID("fluid_pipe"),
    ENERGY("energy_pipe"),
    ITEM("item_pipe");

    /** Tubos de itens movem a cada meio segundo. */
    public static final int ITEM_PERIOD = 10;

    private final String suffix;

    PipeType(String suffix) {
        this.suffix = suffix;
    }

    /** Sufixo do id do bloco (ex.: basic_energy_pipe). */
    public String suffix() {
        return suffix;
    }

    /** Ticks entre as transferências (a vazão vale por período). */
    public int period() {
        return this == ITEM ? ITEM_PERIOD : 1;
    }

    /** Quanto o tubo move por período. */
    public int rate(FluidTier tier) {
        return switch (this) {
            case FLUID -> tier.pipeRate();
            case ENERGY -> switch (tier) {
                case BASIC -> 1_000;
                case ADVANCED -> 4_000;
                case ELITE -> 16_000;
                case ULTIMATE -> 64_000;
                case SUPERCONDUCTING -> 256_000;
            };
            case ITEM -> switch (tier) {
                case BASIC -> 4;
                case ADVANCED -> 16;
                case ELITE -> 32;
                case ULTIMATE -> 64;
                case SUPERCONDUCTING -> 0;
            };
        };
    }

    /** Taxa mostrada ao jogador (itens por segundo; fluido e energia por tick). */
    public int displayRate(FluidTier tier) {
        return this == ITEM ? rate(tier) * 20 / ITEM_PERIOD : rate(tier);
    }

    /** Chave de tradução da unidade ("mB/t", "FE/t", "itens/s"). */
    public String unitKey() {
        return "unit.atomcraft.pipe_" + name().toLowerCase();
    }

    /** O bloco vizinho tem o que este tubo transporta? */
    public boolean accepts(Level level, BlockPos pos, Direction side) {
        return switch (this) {
            case FLUID -> level.getCapability(Capabilities.Fluid.BLOCK, pos, side) != null;
            case ENERGY -> level.getCapability(Capabilities.Energy.BLOCK, pos, side) != null;
            case ITEM -> level.getCapability(Capabilities.Item.BLOCK, pos, side) != null;
        };
    }
}
