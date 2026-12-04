package com.atomcraft.storage;

import com.atomcraft.chemistry.ChemicalElement;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

/**
 * Partição de um disco: quais elementos ele aceita e, opcionalmente, quanto de cada um.
 * Sem partição (mapa vazio) o disco aceita qualquer elemento. Limite 0 = sem limite.
 * <p>
 * {@code voidExcess}: quando a rede não tem mais espaço para um elemento que este disco aceita (disco cheio
 * ou limite atingido), o excesso é destruído em vez de travar as máquinas.
 */
public record DiskPartition(Map<ChemicalElement, Long> limits, boolean voidExcess) {

    public static final DiskPartition NONE = new DiskPartition(Map.of(), false);

    private static final Codec<Map<ChemicalElement, Long>> LIMITS_CODEC = Codec.unboundedMap(ChemicalElement.CODEC, Codec.LONG);

    /** Formato atual (limites + voidar) com o formato antigo (só o mapa) como alternativa. */
    public static final Codec<DiskPartition> CODEC = Codec.withAlternative(
            RecordCodecBuilder.create(i -> i.group(
                    LIMITS_CODEC.optionalFieldOf("limits", Map.of()).forGetter(DiskPartition::limits),
                    Codec.BOOL.optionalFieldOf("void_excess", false).forGetter(DiskPartition::voidExcess)
            ).apply(i, DiskPartition::of)),
            LIMITS_CODEC.xmap(DiskPartition::of, DiskPartition::limits));

    public static final StreamCodec<ByteBuf, DiskPartition> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.map(HashMap<ChemicalElement, Long>::new, ChemicalElement.STREAM_CODEC, ByteBufCodecs.VAR_LONG),
            partition -> new HashMap<>(partition.limits()),
            ByteBufCodecs.BOOL, DiskPartition::voidExcess,
            DiskPartition::of);

    public static DiskPartition of(Map<ChemicalElement, Long> limits) {
        return of(limits, false);
    }

    public static DiskPartition of(Map<ChemicalElement, Long> limits, boolean voidExcess) {
        if (limits.isEmpty() && !voidExcess) return NONE;
        Map<ChemicalElement, Long> copy = new EnumMap<>(ChemicalElement.class);
        limits.forEach((element, limit) -> copy.put(element, Math.max(0, limit)));
        return new DiskPartition(Map.copyOf(copy), voidExcess);
    }

    /** Sem partição e sem voidar: o componente pode ser removido do disco. */
    public boolean isEmpty() {
        return limits.isEmpty() && !voidExcess;
    }

    /** Tem elementos escolhidos (aceita só eles). */
    public boolean partitioned() {
        return !limits.isEmpty();
    }

    public boolean allows(ChemicalElement element) {
        return limits.isEmpty() || limits.containsKey(element);
    }

    /** O excesso deste elemento é destruído quando não cabe mais na rede? */
    public boolean voids(ChemicalElement element) {
        return voidExcess && allows(element);
    }

    /** Quanto ainda cabe do elemento, considerando só a partição (sem a capacidade do disco). */
    public long room(ChemicalElement element, long current) {
        if (limits.isEmpty()) return Long.MAX_VALUE;
        Long limit = limits.get(element);
        if (limit == null) return 0;
        return limit == 0 ? Long.MAX_VALUE : Math.max(0, limit - current);
    }
}
