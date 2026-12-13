package com.atomcraft.anvil;

import com.atomcraft.Config;
import com.atomcraft.block.entity.WirelessTransmitterBlockEntity;
import com.atomcraft.equipment.Battery;
import com.atomcraft.equipment.Powered;
import com.atomcraft.tools.AtomicDisintegratorItem;
import com.atomcraft.wireless.Wireless;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import net.neoforged.neoforge.event.level.ExplosionKnockbackEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.Iterator;

/** Efeitos dos encantamentos únicos da Bigorna Elétrica. */
public final class UniqueEnchantmentEvents {

    private static final TagKey<Item> ORES = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("c", "ores"));
    private static final TagKey<Item> RAW_MATERIALS = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("c", "raw_materials"));
    private static final EquipmentSlot[] ARMOR = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

    private UniqueEnchantmentEvents() {}

    public static void register() {
        // Depois dos outros (Fortuna etc. já aplicados nos drops)
        NeoForge.EVENT_BUS.addListener(EventPriority.LOW, UniqueEnchantmentEvents::onBlockDrops);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, UniqueEnchantmentEvents::onDamageDealt);
        NeoForge.EVENT_BUS.addListener(UniqueEnchantmentEvents::onIncomingDamage);
        NeoForge.EVENT_BUS.addListener(UniqueEnchantmentEvents::onExplosionKnockback);
        NeoForge.EVENT_BUS.addListener(UniqueEnchantmentEvents::onPlayerTick);
    }

    /** Transmutação → Desintegração → Ímã Atômico, nessa ordem. */
    private static void onBlockDrops(BlockDropsEvent event) {
        if (!(event.getBreaker() instanceof Player player) || !(event.getLevel() instanceof ServerLevel level)) return;
        ItemStack tool = event.getTool();
        if (tool.isEmpty()) return;
        var registries = level.registryAccess();
        if (UniqueEnchantments.TRANSMUTATION.level(registries, tool) > 0) {
            for (ItemEntity drop : event.getDrops()) {
                ItemStack smelted = smelt(level, drop.getItem());
                if (!smelted.isEmpty()) drop.setItem(smelted);
            }
        }
        if (UniqueEnchantments.DISINTEGRATION.level(registries, tool) > 0) {
            WirelessTransmitterBlockEntity transmitter = Wireless.find(player);
            if (transmitter != null) event.getDrops().removeIf(drop -> AtomicDisintegratorItem.atomize(transmitter, drop.getItem()));
        }
        if (UniqueEnchantments.ATOMIC_MAGNET.level(registries, tool) > 0) {
            for (Iterator<ItemEntity> it = event.getDrops().iterator(); it.hasNext(); ) {
                ItemStack stack = it.next().getItem();
                player.getInventory().add(stack);
                if (stack.isEmpty()) it.remove();
            }
        }
    }

    /** Minério ou minério bruto fundido (vazio se não for minério ou não tiver receita de fornalha). */
    public static ItemStack smelt(ServerLevel level, ItemStack stack) {
        if (stack.isEmpty() || !(stack.is(ORES) || stack.is(RAW_MATERIALS))) return ItemStack.EMPTY;
        SingleRecipeInput input = new SingleRecipeInput(stack.copyWithCount(1));
        return level.recipeAccess().getRecipeFor(RecipeType.SMELTING, input, level)
                .map(holder -> {
                    ItemStack out = holder.value().assemble(input);
                    return out.isEmpty() ? ItemStack.EMPTY : out.copyWithCount(out.getCount() * stack.getCount());
                })
                .orElse(ItemStack.EMPTY);
    }

    /** Sifão de Energia: o dano causado recarrega as baterias da armadura do atacante. */
    private static void onDamageDealt(LivingIncomingDamageEvent event) {
        if (event.isCanceled() || event.getAmount() <= 0) return;
        if (!(event.getSource().getEntity() instanceof Player player) || player.level().isClientSide()) return;
        ItemStack weapon = event.getSource().getWeaponItem() != null ? event.getSource().getWeaponItem() : player.getMainHandItem();
        if (UniqueEnchantments.ENERGY_SIPHON.level(player.level().registryAccess(), weapon) <= 0) return;
        siphon(player, (int) Math.min(Integer.MAX_VALUE, Math.round(event.getAmount() * Config.SIPHON_FE_PER_DAMAGE.get())));
    }

    /** Divide {@code amount} FE entre as peças com bateria vestidas. Devolve quanto entrou. */
    public static int siphon(LivingEntity entity, int amount) {
        int given = 0;
        for (EquipmentSlot slot : ARMOR) {
            if (amount - given <= 0) break;
            ItemStack stack = entity.getItemBySlot(slot);
            int capacity = Powered.capacity(stack);
            if (capacity <= 0) continue;
            int add = Math.min(amount - given, capacity - Battery.energy(stack));
            if (add <= 0) continue;
            Battery.set(stack, Battery.energy(stack) + add, capacity);
            given += add;
        }
        return given;
    }

    /** Peças de armadura vestidas com Estabilidade Quântica. */
    public static int stabilityPieces(LivingEntity entity) {
        int pieces = 0;
        for (EquipmentSlot slot : ARMOR) {
            if (UniqueEnchantments.QUANTUM_STABILITY.level(entity.level().registryAccess(), entity.getItemBySlot(slot)) > 0) pieces++;
        }
        return pieces;
    }

    private static void onIncomingDamage(LivingIncomingDamageEvent event) {
        if (!event.getSource().is(DamageTypeTags.IS_EXPLOSION)) return;
        int pieces = stabilityPieces(event.getEntity());
        if (pieces > 0) event.setAmount(event.getAmount() * Math.max(0f, 1f - 0.25f * pieces));
    }

    private static void onExplosionKnockback(ExplosionKnockbackEvent event) {
        if (!(event.getAffectedEntity() instanceof LivingEntity living)) return;
        int pieces = stabilityPieces(living);
        if (pieces > 0) event.setKnockbackVelocity(event.getKnockbackVelocity().scale(Math.max(0, 1 - 0.25 * pieces)));
    }

    /** Autorreparo Elétrico: a cada segundo conserta alguns pontos gastando energia das baterias ou do transmissor. */
    private static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide() || player.tickCount % 20 != 0) return;
        var registries = player.level().registryAccess();
        var inventory = player.getInventory();
        WirelessTransmitterBlockEntity transmitter = null;
        boolean searched = false;
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItem(i);
            if (!stack.isDamaged() || UniqueEnchantments.ELECTRIC_SELF_REPAIR.level(registries, stack) <= 0) continue;
            int points = Math.min(stack.getDamageValue(), Config.SELF_REPAIR_POINTS.get());
            int cost = Config.SELF_REPAIR_FE_PER_POINT.get();
            int repaired = 0;
            while (repaired < points) {
                if (payFromBatteries(player, cost)) {
                    repaired++;
                    continue;
                }
                if (!searched) {
                    transmitter = Wireless.find(player);
                    searched = true;
                }
                if (transmitter != null && Wireless.drain(transmitter, cost)) repaired++;
                else break;
            }
            if (repaired > 0) stack.setDamageValue(stack.getDamageValue() - repaired);
        }
    }

    private static boolean payFromBatteries(Player player, int amount) {
        var inventory = player.getInventory();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItem(i);
            int capacity = Powered.capacity(stack);
            if (capacity > 0 && Battery.use(stack, amount, capacity)) return true;
        }
        return false;
    }
}
