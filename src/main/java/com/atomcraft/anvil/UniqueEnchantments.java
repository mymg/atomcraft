package com.atomcraft.anvil;

import com.atomcraft.AtomCraft;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import org.jspecify.annotations.Nullable;

import java.util.Locale;

/**
 * Encantamentos únicos: só existem pela Bigorna Elétrica com o módulo de Encantamentos Únicos, aplicando o Núcleo do
 * encantamento (não saem na mesa de encantamento, em baús nem em trocas). Os efeitos ficam em {@link UniqueEnchantmentEvents}.
 */
public enum UniqueEnchantments {
    /** Ferramentas: o que quebra vira elementos na rede (pelo Transmissor Sem Fio). */
    DISINTEGRATION,
    /** Ferramentas: os drops vão direto para o inventário. */
    ATOMIC_MAGNET,
    /** Ferramentas: minérios e minérios brutos saem fundidos. */
    TRANSMUTATION,
    /** Armas: o dano causado recarrega as baterias da armadura vestida. */
    ENERGY_SIPHON,
    /** Armadura: menos dano e empurrão de explosões (25% por peça). */
    QUANTUM_STABILITY,
    /** Qualquer item com durabilidade: conserta sozinho gastando energia. */
    ELECTRIC_SELF_REPAIR;

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    public ResourceKey<Enchantment> key() {
        return ResourceKey.create(Registries.ENCHANTMENT, AtomCraft.id(id()));
    }

    public @Nullable Holder<Enchantment> holder(HolderLookup.Provider registries) {
        return registries.lookupOrThrow(Registries.ENCHANTMENT).get(key()).orElse(null);
    }

    /** Nível do encantamento no item (0 se não tiver ou se o registro não tiver o encantamento). */
    public int level(HolderLookup.Provider registries, ItemStack stack) {
        Holder<Enchantment> holder = holder(registries);
        return holder == null || stack.isEmpty() ? 0 : EnchantmentHelper.getItemEnchantmentLevel(holder, stack);
    }

    /** Qual encantamento único é este (null se não for um deles). */
    public static @Nullable UniqueEnchantments of(Holder<Enchantment> holder) {
        for (UniqueEnchantments unique : values()) if (holder.is(unique.key())) return unique;
        return null;
    }
}
