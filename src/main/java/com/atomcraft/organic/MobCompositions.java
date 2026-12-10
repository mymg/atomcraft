package com.atomcraft.organic;

import com.atomcraft.AtomCraft;
import com.atomcraft.chemistry.AtomicValue;
import com.atomcraft.chemistry.AtomicValues;
import com.atomcraft.chemistry.ChemicalElement;
import com.atomcraft.chemistry.Composition;
import com.mojang.authlib.GameProfile;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import org.jspecify.annotations.Nullable;

import java.util.Collection;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Composição dos mobs para o Reconstrutor Orgânico.
 * <p>
 * Corpo: uma base orgânica (C, H, O, N, Ca, P, S, Na, K) proporcional ao volume da caixa do mob. Mais, elemento a
 * elemento, o máximo que os drops dele renderam em {@value #SAMPLES} mortes simuladas com Pilhagem III; assim
 * reconstruir um mob sempre custa mais do que os drops devolvem no Atomizador. Energia e tempo crescem com a vida.
 */
public final class MobCompositions {

    /** Mobs que não podem ser escaneados nem reconstruídos (chefes etc.). */
    public static final TagKey<EntityType<?>> BLACKLIST = TagKey.create(Registries.ENTITY_TYPE, AtomCraft.id("reconstructor_blacklist"));

    private static final int SAMPLES = 32;
    private static final GameProfile PROFILE = new GameProfile(UUID.fromString("6c1e4b3f-9d52-4e8b-af63-b8d1a26f4c2a"), "[AtomCraft]");
    /** Base orgânica por m³ de volume. */
    private static final Map<ChemicalElement, Double> BODY = new EnumMap<>(Map.of(
            ChemicalElement.CARBON, 40.0, ChemicalElement.HYDROGEN, 64.0, ChemicalElement.OXYGEN, 28.0,
            ChemicalElement.NITROGEN, 8.0, ChemicalElement.CALCIUM, 3.0, ChemicalElement.PHOSPHORUS, 2.0,
            ChemicalElement.SULFUR, 1.0, ChemicalElement.SODIUM, 1.0, ChemicalElement.POTASSIUM, 1.0));

    /** Custo de reconstruir um mob. */
    public record MobRecipe(Composition cost, long energy, int ticks) {}

    private static final Map<EntityType<?>, MobRecipe> CACHE = new HashMap<>();

    private MobCompositions() {}

    public static synchronized void invalidate() {
        CACHE.clear();
    }

    /** Dá para escanear/reconstruir: mob comum (passivo ou agressivo), fora da lista negra. */
    public static boolean allowed(EntityType<?> type) {
        return !type.builtInRegistryHolder().is(BLACKLIST) && type.canSummon() && type.getCategory() != net.minecraft.world.entity.MobCategory.MISC;
    }

    public static @Nullable EntityType<?> type(Identifier id) {
        return BuiltInRegistries.ENTITY_TYPE.getOptional(id).orElse(null);
    }

    public static Map<Identifier, Composition> costs(Level level, Collection<Identifier> ids) {
        Map<Identifier, Composition> result = new HashMap<>();
        if (!(level instanceof ServerLevel serverLevel)) return result;
        for (Identifier id : ids) {
            EntityType<?> type = type(id);
            MobRecipe recipe = type == null ? null : get(serverLevel, type);
            if (recipe != null) result.put(id, recipe.cost());
        }
        return result;
    }

    public static synchronized @Nullable MobRecipe get(ServerLevel level, EntityType<?> type) {
        if (!allowed(type)) return null;
        MobRecipe cached = CACHE.get(type);
        if (cached != null) return cached;
        Entity entity = type.create(level, EntitySpawnReason.LOAD);
        if (!(entity instanceof Mob mob)) {
            if (entity != null) entity.discard();
            return null;
        }
        try {
            var dimensions = type.getDimensions();
            double volume = Math.max(0.25, dimensions.width() * dimensions.width() * dimensions.height());
            EnumMap<ChemicalElement, Long> cost = new EnumMap<>(ChemicalElement.class);
            BODY.forEach((element, perCube) -> cost.put(element, Math.max(1L, (long) Math.ceil(perCube * volume))));
            maxDrops(level, mob).forEach((element, amount) -> cost.merge(element, amount, Long::sum));
            float health = mob.getMaxHealth();
            MobRecipe recipe = new MobRecipe(new Composition(cost), 10_000L + (long) (health * 2_000), 200 + Math.round(health * 10));
            CACHE.put(type, recipe);
            return recipe;
        } finally {
            entity.discard();
        }
    }

    /** Elemento a elemento, o máximo que os drops renderam nas mortes simuladas (com Pilhagem III). */
    private static Map<ChemicalElement, Long> maxDrops(ServerLevel level, Mob mob) {
        Map<ChemicalElement, Long> max = new EnumMap<>(ChemicalElement.class);
        FakePlayer killer = killer(level);
        ItemStack sword = new ItemStack(Items.NETHERITE_SWORD);
        var enchantments = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        sword.enchant(enchantments.getOrThrow(Enchantments.LOOTING), 3);
        killer.setItemInHand(InteractionHand.MAIN_HAND, sword);
        try {
            for (int i = 0; i < SAMPLES; i++) {
                Map<ChemicalElement, Long> roll = new EnumMap<>(ChemicalElement.class);
                for (ItemStack stack : drops(level, mob, killer)) {
                    AtomicValue value = AtomicValues.get(stack.getItem(), false);
                    if (value == null) continue;
                    value.composition().elements().forEach((element, amount) -> roll.merge(element, amount * stack.getCount(), Long::sum));
                }
                roll.forEach((element, amount) -> max.merge(element, amount, Math::max));
            }
        } finally {
            killer.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        }
        return max;
    }

    public static FakePlayer killer(ServerLevel level) {
        return FakePlayerFactory.get(level, PROFILE);
    }

    /** Drops de uma morte do mob pelas mãos do jogador falso (usa a tabela de loot do mob). */
    public static List<ItemStack> drops(ServerLevel level, Mob mob, FakePlayer killer) {
        var key = mob.getLootTable();
        if (key.isEmpty()) return List.of();
        LootTable table = level.getServer().reloadableRegistries().getLootTable(key.get());
        Vec3 origin = mob.position();
        killer.setPos(origin);
        DamageSource source = level.damageSources().playerAttack(killer);
        LootParams params = new LootParams.Builder(level)
                .withParameter(LootContextParams.THIS_ENTITY, mob)
                .withParameter(LootContextParams.ORIGIN, origin)
                .withParameter(LootContextParams.DAMAGE_SOURCE, source)
                .withParameter(LootContextParams.ATTACKING_ENTITY, killer)
                .withParameter(LootContextParams.DIRECT_ATTACKING_ENTITY, killer)
                .withParameter(LootContextParams.LAST_DAMAGE_PLAYER, killer)
                .withLuck(killer.getLuck())
                .create(LootContextParamSets.ENTITY);
        return table.getRandomItems(params);
    }

    public static float health(Entity entity) {
        return entity instanceof LivingEntity living ? living.getMaxHealth() : 1f;
    }
}
