package com.atomcraft.compat.ae2;

import appeng.api.stacks.AEKey;
import appeng.api.stacks.AEKeyType;
import com.atomcraft.AtomCraft;
import com.atomcraft.chemistry.ChemicalElement;
import com.mojang.serialization.MapCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.storage.ValueInput;
import org.jspecify.annotations.Nullable;

/** Tipo de recurso "Elementos" do AE2. */
public final class ElementKeyType extends AEKeyType {

    public static final ElementKeyType TYPE = new ElementKeyType();

    private static final MapCodec<ElementKey> CODEC = ChemicalElement.CODEC.fieldOf("id").xmap(ElementKey::of, ElementKey::element);

    private ElementKeyType() {
        super(AtomCraft.id("element"), ElementKey.class, Component.translatable("gui.atomcraft.ae2_elements"));
    }

    @Override
    public MapCodec<? extends AEKey> codec() {
        return CODEC;
    }

    @Override
    public AEKey readFromPacket(RegistryFriendlyByteBuf buf) {
        int ordinal = buf.readVarInt();
        ChemicalElement[] values = ChemicalElement.values();
        return ElementKey.of(values[Math.clamp(ordinal, 0, values.length - 1)]);
    }

    @Override
    public @Nullable AEKey loadKeyFromTag(ValueInput input) {
        return input.getString("id").flatMap(id -> ChemicalElement.CODEC.parse(com.mojang.serialization.JsonOps.INSTANCE,
                new com.google.gson.JsonPrimitive(id)).result()).map(ElementKey::of).orElse(null);
    }
}
