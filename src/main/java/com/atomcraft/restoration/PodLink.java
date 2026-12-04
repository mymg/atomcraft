package com.atomcraft.restoration;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

/** Cápsula de Restauração à qual o jogador está vinculado (guardado no jogador e mantido ao morrer). */
public record PodLink(String dimension, BlockPos pos) {

    public static final PodLink NONE = new PodLink("", BlockPos.ZERO);

    public static final MapCodec<PodLink> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Codec.STRING.fieldOf("dimension").forGetter(PodLink::dimension),
            BlockPos.CODEC.fieldOf("pos").forGetter(PodLink::pos)
    ).apply(i, PodLink::new));

    public static PodLink of(Level level, BlockPos pos) {
        return new PodLink(level.dimension().identifier().toString(), pos.immutable());
    }

    public boolean isEmpty() {
        return dimension.isEmpty();
    }

    public @Nullable ResourceKey<Level> levelKey() {
        Identifier id = Identifier.tryParse(dimension);
        return id == null ? null : ResourceKey.create(Registries.DIMENSION, id);
    }
}
