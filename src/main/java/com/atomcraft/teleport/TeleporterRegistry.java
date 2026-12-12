package com.atomcraft.teleport;

import com.atomcraft.AtomCraft;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/** Todos os Teleporters do mundo (de qualquer dimensão), para a lista de destinos. */
public class TeleporterRegistry extends SavedData {

    /** Um Teleporter: nome, onde está, dono e se é público. */
    public record Entry(UUID id, String name, Identifier dimension, BlockPos pos, Optional<UUID> owner, String ownerName, boolean isPublic) {
        public static final Codec<Entry> CODEC = RecordCodecBuilder.create(i -> i.group(
                UUIDUtil.STRING_CODEC.fieldOf("id").forGetter(Entry::id),
                Codec.STRING.fieldOf("name").forGetter(Entry::name),
                Identifier.CODEC.fieldOf("dimension").forGetter(Entry::dimension),
                BlockPos.CODEC.fieldOf("pos").forGetter(Entry::pos),
                UUIDUtil.STRING_CODEC.optionalFieldOf("owner").forGetter(Entry::owner),
                Codec.STRING.optionalFieldOf("owner_name", "").forGetter(Entry::ownerName),
                Codec.BOOL.optionalFieldOf("public", false).forGetter(Entry::isPublic)
        ).apply(i, Entry::new));

        /** O jogador pode ir para este Teleporter? (o dono sempre; os outros, se for público) */
        public boolean visibleTo(UUID player) {
            return isPublic || owner.isEmpty() || owner.get().equals(player);
        }
    }

    private static final Codec<TeleporterRegistry> CODEC = Entry.CODEC.listOf().xmap(TeleporterRegistry::new, TeleporterRegistry::list);
    public static final SavedDataType<TeleporterRegistry> TYPE = new SavedDataType<>(AtomCraft.id("teleporters"), TeleporterRegistry::new, CODEC);

    private final Map<UUID, Entry> entries = new LinkedHashMap<>();

    private TeleporterRegistry() {}

    private TeleporterRegistry(List<Entry> list) {
        for (Entry entry : list) entries.put(entry.id(), entry);
    }

    public static TeleporterRegistry get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(TYPE);
    }

    public List<Entry> list() {
        return new ArrayList<>(entries.values());
    }

    public @Nullable Entry get(UUID id) {
        return entries.get(id);
    }

    public void put(Entry entry) {
        if (!entry.equals(entries.get(entry.id()))) {
            entries.put(entry.id(), entry);
            setDirty();
        }
    }

    public void remove(UUID id) {
        if (entries.remove(id) != null) setDirty();
    }
}
