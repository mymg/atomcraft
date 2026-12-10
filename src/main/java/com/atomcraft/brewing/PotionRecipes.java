package com.atomcraft.brewing;

import com.atomcraft.chemistry.AtomicValue;
import com.atomcraft.chemistry.AtomicValues;
import com.atomcraft.chemistry.Composition;
import com.atomcraft.chemistry.FluidValues;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionBrewing;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.material.Fluids;
import org.jspecify.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Receitas da Máquina de Poções, tiradas da alquimia do jogo (vanilla, NeoForge e de outros mods): para cada poção
 * que dá para fazer a partir da garrafa de água, o caminho mais curto de ingredientes. O custo de uma leva de 3
 * garrafas é a água das 3 + os elementos de cada ingrediente do caminho (no suporte de poções, 1 ingrediente vale
 * para 3 garrafas).
 */
public final class PotionRecipes {

    public static final int BATCH = 3;
    /** Tempo e energia por etapa do caminho (no suporte de poções, cada etapa leva 20 s). */
    public static final int TICKS_PER_STEP = 100;
    public static final int ENERGY_PER_STEP = 2_000;

    /** Forma (poção normal, de arremesso ou persistente) e a poção. */
    public record Target(Item container, Holder<Potion> potion) {
        public ItemStack stack() {
            return PotionContents.createItemStack(container, potion);
        }

        public int formIndex() {
            return container == Items.SPLASH_POTION ? 1 : container == Items.LINGERING_POTION ? 2 : 0;
        }

        /** Efeitos da poção (para saber se o jogador já desbloqueou). */
        public Set<Identifier> effects() {
            Set<Identifier> ids = new HashSet<>();
            for (MobEffectInstance effect : potion.value().getEffects()) {
                Identifier id = BuiltInRegistries.MOB_EFFECT.getKey(effect.getEffect().value());
                if (id != null) ids.add(id);
            }
            return ids;
        }

        public boolean unlockedBy(Collection<Identifier> known) {
            return known.containsAll(effects());
        }
    }

    /** Caminho até a poção: os ingredientes, na ordem. */
    public record Recipe(Target target, List<Item> ingredients, @Nullable Composition cost) {
        public int steps() {
            return Math.max(1, ingredients.size());
        }

        public int ticks() {
            return TICKS_PER_STEP * steps();
        }

        public long energy() {
            return (long) ENERGY_PER_STEP * steps();
        }
    }

    /** Cache por lado (0 servidor, 1 cliente): no jogo local os dois rodam juntos. */
    private static final @Nullable PotionBrewing[] cachedFor = new PotionBrewing[2];
    @SuppressWarnings("unchecked")
    private static final Map<Target, Recipe>[] cached = new Map[] {Map.of(), Map.of()};

    private PotionRecipes() {}

    /** Todas as poções alcançáveis (na ordem em que aparecem na alquimia, a mais simples primeiro). */
    /** Efeitos de qualquer coisa com poção (poções, flechas com efeito...). */
    public static Set<Identifier> effectsOf(ItemStack stack) {
        Set<Identifier> ids = new HashSet<>();
        PotionContents contents = stack.get(net.minecraft.core.component.DataComponents.POTION_CONTENTS);
        if (contents == null) return ids;
        for (MobEffectInstance effect : contents.getAllEffects()) {
            Identifier id = BuiltInRegistries.MOB_EFFECT.getKey(effect.getEffect().value());
            if (id != null) ids.add(id);
        }
        return ids;
    }

    public static synchronized Map<Target, Recipe> all(PotionBrewing brewing, boolean clientSide) {
        int side = clientSide ? 1 : 0;
        if (brewing != cachedFor[side]) {
            cached[side] = compute(brewing, clientSide);
            cachedFor[side] = brewing;
        }
        return cached[side];
    }

    /** Limpa o cache (valores atômicos mudaram). */
    public static synchronized void invalidate() {
        cachedFor[0] = cachedFor[1] = null;
    }

    public static @Nullable Recipe get(PotionBrewing brewing, boolean clientSide, Target target) {
        return all(brewing, clientSide).get(target);
    }

    /** Poções que o jogador pode fazer: as sem efeito (estranha, mundana...) e as com todos os efeitos desbloqueados. */
    public static List<Recipe> available(PotionBrewing brewing, boolean clientSide, Collection<Identifier> knownEffects) {
        List<Recipe> result = new ArrayList<>();
        for (Recipe recipe : all(brewing, clientSide).values()) {
            if (recipe.cost() != null && recipe.target().unlockedBy(knownEffects)) result.add(recipe);
        }
        return result;
    }

    private static Map<Target, Recipe> compute(PotionBrewing brewing, boolean clientSide) {
        List<Item> ingredients = new ArrayList<>();
        for (Item item : BuiltInRegistries.ITEM) {
            if (item != Items.AIR && brewing.isIngredient(new ItemStack(item))) ingredients.add(item);
        }
        Target start = new Target(Items.POTION, Potions.WATER);
        Map<Target, List<Item>> paths = new LinkedHashMap<>();
        paths.put(start, List.of());
        ArrayDeque<Target> queue = new ArrayDeque<>();
        queue.add(start);
        while (!queue.isEmpty()) {
            Target current = queue.poll();
            ItemStack input = current.stack();
            for (Item ingredient : ingredients) {
                ItemStack reagent = new ItemStack(ingredient);
                if (!brewing.hasMix(input, reagent)) continue;
                ItemStack result = brewing.mix(reagent, input.copy());
                PotionContents contents = result.get(net.minecraft.core.component.DataComponents.POTION_CONTENTS);
                Item container = result.getItem();
                if (contents == null || contents.potion().isEmpty() || !contents.customEffects().isEmpty()) continue;
                if (container != Items.POTION && container != Items.SPLASH_POTION && container != Items.LINGERING_POTION) continue;
                Target next = new Target(container, contents.potion().get());
                if (paths.containsKey(next)) continue;
                List<Item> path = new ArrayList<>(paths.get(current));
                path.add(ingredient);
                paths.put(next, List.copyOf(path));
                queue.add(next);
            }
        }
        Composition water = water(clientSide);
        Map<Target, Recipe> result = new LinkedHashMap<>();
        paths.forEach((target, path) -> {
            if (target.equals(start)) return;
            result.put(target, new Recipe(target, path, cost(path, water, clientSide)));
        });
        return result;
    }

    /** Água de uma garrafa (1/4 de balde). */
    private static Composition water(boolean clientSide) {
        Composition bucket = FluidValues.perBucket(Fluids.WATER, clientSide);
        return bucket == null ? Composition.EMPTY : bucket.divideFloor(4);
    }

    private static @Nullable Composition cost(List<Item> path, Composition water, boolean clientSide) {
        Composition total = water.times(BATCH);
        for (Item item : path) {
            AtomicValue value = AtomicValues.get(item, clientSide);
            if (value == null) return null;
            total = total.plus(value.composition());
        }
        return total;
    }
}
