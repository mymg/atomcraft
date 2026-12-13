package com.atomcraft.anvil;

import com.atomcraft.Config;
import com.atomcraft.chemistry.AtomicValue;
import com.atomcraft.chemistry.AtomicValues;
import com.atomcraft.chemistry.Composition;
import com.atomcraft.registry.ModMenus;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.util.StringUtil;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.ItemCombinerMenu;
import net.minecraft.world.inventory.ItemCombinerMenuSlotDefinition;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

/**
 * Bigorna Elétrica: a lógica é a da bigorna vanilla (custos, reparo, encantamentos e renomear), com energia por
 * operação, sem quebrar e com os módulos:
 * <ul>
 *   <li>Economia de XP: custo em níveis −25% por nível (mínimo 1).</li>
 *   <li>Sem Limite: sem o "Caro demais" (40 níveis).</li>
 *   <li>Sem Penalidade: o custo acumulado do item (REPAIR_COST) não sobe.</li>
 *   <li>Reparo com Elementos: sem nada no slot da direita, conserta com os elementos do material de reparo tirados da rede.</li>
 * </ul>
 * No cliente o resultado e o custo só vêm do servidor (o cliente não tem a rede nem os módulos).
 */
public class ElectricAnvilMenu extends ItemCombinerMenu {

    public static final int MODULE_X = 184, MODULE_Y = 22;

    private final @Nullable ElectricAnvilBlockEntity anvil;
    private final BlockPos pos;
    private final DataSlot cost = DataSlot.standalone();
    private final DataSlot energyLo = DataSlot.standalone(), energyHi = DataSlot.standalone();
    private final DataSlot capacityLo = DataSlot.standalone(), capacityHi = DataSlot.standalone();
    private final DataSlot energyCostLo = DataSlot.standalone(), energyCostHi = DataSlot.standalone();
    private final DataSlot flags = DataSlot.standalone();
    private final Container modules;
    private int repairItemCountCost;
    /** Unidades do material de reparo montadas com elementos da rede (Reparo com Elementos). */
    private int elementRepairUnits;
    private @Nullable Composition elementRepairCost;
    private @Nullable String itemName;
    private boolean onlyRenaming;
    /** Extração: como o item fica depois de tirar o encantamento (null fora da extração). */
    private @Nullable ItemStack extractionLeft;

    public static final int FLAG_NO_LIMIT = 1;

    public static ElectricAnvilMenu client(int id, Inventory inventory, RegistryFriendlyByteBuf buf) {
        return new ElectricAnvilMenu(id, inventory, buf.readBlockPos(), null, new SimpleContainer(ElectricAnvilBlockEntity.MODULE_SLOTS));
    }

    public ElectricAnvilMenu(int id, Inventory inventory, ElectricAnvilBlockEntity anvil) {
        this(id, inventory, anvil.getBlockPos(), anvil, anvil.modules());
    }

    private ElectricAnvilMenu(int id, Inventory inventory, BlockPos pos, @Nullable ElectricAnvilBlockEntity anvil, Container modules) {
        super(ModMenus.ELECTRIC_ANVIL.get(), id, inventory,
                anvil == null ? ContainerLevelAccess.NULL : ContainerLevelAccess.create(anvil.getLevel(), pos), slotDefinitions());
        this.anvil = anvil;
        this.pos = pos;
        this.modules = modules;
        for (int i = 0; i < ElectricAnvilBlockEntity.MODULE_SLOTS; i++) {
            addSlot(new Slot(modules, i, MODULE_X + (i % 2) * 18, MODULE_Y + (i / 2) * 18) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return stack.getItem() instanceof AnvilModuleItem;
                }

                @Override
                public int getMaxStackSize() {
                    return 1;
                }

                @Override
                public void setChanged() {
                    super.setChanged();
                    ElectricAnvilMenu.this.slotsChanged(inputSlots);
                }
            });
        }
        addDataSlot(cost);
        addDataSlot(energyLo);
        addDataSlot(energyHi);
        addDataSlot(capacityLo);
        addDataSlot(capacityHi);
        addDataSlot(energyCostLo);
        addDataSlot(energyCostHi);
        addDataSlot(flags);
    }

    private static ItemCombinerMenuSlotDefinition slotDefinitions() {
        return ItemCombinerMenuSlotDefinition.create()
                .withSlot(0, 27, 47, stack -> true)
                .withSlot(1, 76, 47, stack -> true)
                .withResultSlot(2, 134, 47)
                .build();
    }

    public BlockPos pos() {
        return pos;
    }

    private int tier(AnvilModule type) {
        return ElectricAnvilBlockEntity.tierIn(modules, type);
    }

    @Override
    protected boolean isValidBlock(BlockState state) {
        return state.is(ModAnvil.ELECTRIC_ANVIL.get());
    }

    @Override
    protected boolean canMoveIntoInputSlots(ItemStack stack) {
        return !(stack.getItem() instanceof AnvilModuleItem);
    }

    /** Energia de uma operação com este custo em níveis. */
    public static long energyFor(int levels) {
        return Config.ANVIL_ENERGY_BASE.get() + (long) Config.ANVIL_ENERGY_PER_LEVEL.get() * Math.max(0, levels);
    }

    @Override
    public void broadcastChanges() {
        if (anvil != null) {
            int stored = anvil.energy().getAmountAsInt(), capacity = anvil.energy().getCapacityAsInt();
            energyLo.set(stored & 0xFFFF);
            energyHi.set((stored >>> 16) & 0xFFFF);
            capacityLo.set(capacity & 0xFFFF);
            capacityHi.set((capacity >>> 16) & 0xFFFF);
            int needed = (int) Math.min(Integer.MAX_VALUE, energyFor(cost.get()));
            energyCostLo.set(needed & 0xFFFF);
            energyCostHi.set((needed >>> 16) & 0xFFFF);
            flags.set(tier(AnvilModule.NO_LIMIT) > 0 ? FLAG_NO_LIMIT : 0);
        }
        super.broadcastChanges();
    }

    public int energy() {
        return (energyHi.get() << 16) | (energyLo.get() & 0xFFFF);
    }

    public int capacity() {
        return (capacityHi.get() << 16) | (capacityLo.get() & 0xFFFF);
    }

    /** Energia que a operação atual vai gastar. */
    public int energyNeeded() {
        return (energyCostHi.get() << 16) | (energyCostLo.get() & 0xFFFF);
    }

    public boolean noLimit() {
        return (flags.get() & FLAG_NO_LIMIT) != 0;
    }

    public int getCost() {
        return cost.get();
    }

    @Override
    protected boolean mayPickup(Player player, boolean hasItem) {
        boolean levels = player.hasInfiniteMaterials() || player.experienceLevel >= cost.get();
        boolean power = anvil == null ? energy() >= energyNeeded() : anvil.energy().getAmountAsLong() >= energyFor(cost.get());
        return levels && power && cost.get() > 0;
    }

    @Override
    protected void onTake(Player player, ItemStack carried) {
        if (!player.hasInfiniteMaterials()) player.giveExperienceLevels(-cost.get());
        if (extractionLeft != null) {
            // Extração: o item continua, sem o encantamento; gasta um livro
            if (anvil != null) anvil.energy().set((int) Math.max(0, anvil.energy().getAmountAsLong() - energyFor(cost.get())));
            ItemStack left = extractionLeft;
            extractionLeft = null;
            ItemStack book = inputSlots.getItem(1);
            book.shrink(1);
            inputSlots.setItem(1, book.isEmpty() ? ItemStack.EMPTY : book);
            cost.set(0);
            inputSlots.setItem(0, left);
            access.execute((level, blockPos) -> level.levelEvent(1030, blockPos, 0));
            return;
        }
        if (anvil != null) {
            anvil.energy().set((int) Math.max(0, anvil.energy().getAmountAsLong() - energyFor(cost.get())));
            if (elementRepairUnits > 0 && elementRepairCost != null) anvil.network().extract(elementRepairCost, elementRepairUnits, anvil);
        }
        if (repairItemCountCost > 0) {
            ItemStack addition = inputSlots.getItem(1);
            if (!addition.isEmpty() && addition.getCount() > repairItemCountCost) {
                addition.shrink(repairItemCountCost);
                inputSlots.setItem(1, addition);
            } else {
                inputSlots.setItem(1, ItemStack.EMPTY);
            }
        } else if (!onlyRenaming && elementRepairUnits == 0) {
            inputSlots.setItem(1, ItemStack.EMPTY);
        }
        cost.set(0);
        elementRepairUnits = 0;
        inputSlots.setItem(0, ItemStack.EMPTY);
        // Nunca quebra: só o som da bigorna
        access.execute((level, blockPos) -> level.levelEvent(1030, blockPos, 0));
    }

    @Override
    public void createResult() {
        if (anvil == null) return; // no cliente, resultado e custo vêm do servidor
        compute();
    }

    /** Material de reparo do item (o primeiro da lista REPAIRABLE) e o valor atômico dele. */
    private @Nullable AtomicValue repairMaterial(ItemStack stack) {
        var repairable = stack.get(DataComponents.REPAIRABLE);
        if (repairable == null || anvil == null || anvil.getLevel() == null) return null;
        HolderSet<Item> items = repairable.items();
        for (Holder<Item> holder : items) {
            AtomicValue value = AtomicValues.get(anvil.getLevel(), holder.value());
            if (value != null && !value.composition().isEmpty()) return value;
        }
        return null;
    }

    private void compute() {
        ItemStack input = inputSlots.getItem(0);
        onlyRenaming = false;
        elementRepairUnits = 0;
        elementRepairCost = null;
        extractionLeft = null;
        cost.set(1);
        int price = 0;
        long tax = 0L;
        int namingCost = 0;
        if (input.isEmpty() || !EnchantmentHelper.canStoreEnchantments(input)) {
            resultSlots.setItem(0, ItemStack.EMPTY);
            cost.set(0);
            return;
        }
        ItemStack result = input.copy();
        ItemStack addition = inputSlots.getItem(1);
        ItemEnchantments.Mutable enchantments = new ItemEnchantments.Mutable(EnchantmentHelper.getEnchantmentsForCrafting(result));
        tax += (long) input.getOrDefault(DataComponents.REPAIR_COST, 0) + addition.getOrDefault(DataComponents.REPAIR_COST, 0);
        repairItemCountCost = 0;
        if (tier(AnvilModule.EXTRACTION) > 0 && addition.is(net.minecraft.world.item.Items.BOOK) && !input.has(DataComponents.STORED_ENCHANTMENTS)
                && !enchantments.keySet().isEmpty()) {
            extract(input, enchantments);
            return;
        }
        if (addition.getItem() instanceof UniqueCoreItem core) {
            // Encantamento único: só com o módulo, num item que aceita, sem conflito
            Holder<Enchantment> holder = anvil.getLevel() == null ? null : core.enchantment().holder(anvil.getLevel().registryAccess());
            boolean ok = tier(AnvilModule.UNIQUE) > 0 && holder != null && input.supportsEnchantment(holder) && enchantments.getLevel(holder) == 0;
            if (ok) for (Holder<Enchantment> other : enchantments.keySet()) if (!Enchantment.areCompatible(holder, other)) ok = false;
            if (!ok) {
                resultSlots.setItem(0, ItemStack.EMPTY);
                cost.set(0);
                return;
            }
            enchantments.set(holder, 1);
            price += UNIQUE_COST;
            repairItemCountCost = 1;
        } else if (!addition.isEmpty()) {
            boolean usingBook = addition.has(DataComponents.STORED_ENCHANTMENTS);
            if (result.isDamageableItem() && input.isValidRepairItem(addition)) {
                int repairAmount = Math.min(result.getDamageValue(), result.getMaxDamage() / 4);
                if (repairAmount <= 0) {
                    resultSlots.setItem(0, ItemStack.EMPTY);
                    cost.set(0);
                    return;
                }
                int count;
                for (count = 0; repairAmount > 0 && count < addition.getCount(); count++) {
                    result.setDamageValue(result.getDamageValue() - repairAmount);
                    price++;
                    repairAmount = Math.min(result.getDamageValue(), result.getMaxDamage() / 4);
                }
                repairItemCountCost = count;
            } else {
                if (!usingBook && (!result.is(addition.getItem()) || !result.isDamageableItem())) {
                    resultSlots.setItem(0, ItemStack.EMPTY);
                    cost.set(0);
                    return;
                }
                if (result.isDamageableItem() && !usingBook) {
                    int remaining1 = input.getMaxDamage() - input.getDamageValue();
                    int remaining2 = addition.getMaxDamage() - addition.getDamageValue();
                    int additional = remaining2 + result.getMaxDamage() * 12 / 100;
                    int resultDamage = Math.max(0, result.getMaxDamage() - (remaining1 + additional));
                    if (resultDamage < result.getDamageValue()) {
                        result.setDamageValue(resultDamage);
                        price += 2;
                    }
                }
                ItemEnchantments additionalEnchantments = EnchantmentHelper.getEnchantmentsForCrafting(addition);
                boolean anyCompatible = false, anyIncompatible = false;
                for (Object2IntMap.Entry<Holder<Enchantment>> entry : additionalEnchantments.entrySet()) {
                    Holder<Enchantment> holder = entry.getKey();
                    int current = enchantments.getLevel(holder);
                    int level = entry.getIntValue();
                    level = current == level ? level + 1 : Math.max(level, current);
                    Enchantment enchantment = holder.value();
                    boolean compatible = input.supportsEnchantment(holder) || player.getAbilities().instabuild;
                    for (Holder<Enchantment> other : enchantments.keySet()) {
                        if (!other.equals(holder) && !Enchantment.areCompatible(holder, other)) {
                            compatible = false;
                            price++;
                        }
                    }
                    if (!compatible) {
                        anyIncompatible = true;
                    } else {
                        anyCompatible = true;
                        // Sobrecarga: 1 nível acima do máximo (só para encantamentos com mais de um nível)
                        int cap = enchantment.getMaxLevel() + (tier(AnvilModule.OVERLOAD) > 0 && enchantment.getMaxLevel() > 1 ? 1 : 0);
                        level = Math.min(level, Math.max(cap, current));
                        enchantments.set(holder, level);
                        int fee = enchantment.getAnvilCost();
                        if (usingBook) fee = Math.max(1, fee / 2);
                        price += fee * level * (level > enchantment.getMaxLevel() ? 2 : 1);
                        if (input.getCount() > 1) price = 40;
                    }
                }
                if (anyIncompatible && !anyCompatible) {
                    resultSlots.setItem(0, ItemStack.EMPTY);
                    cost.set(0);
                    return;
                }
            }
        } else if (tier(AnvilModule.ELEMENT_REPAIR) > 0 && result.isDamageableItem() && result.getDamageValue() > 0) {
            // Reparo com Elementos: as unidades de material que faltam, montadas com a rede
            AtomicValue material = repairMaterial(input);
            if (material != null && anvil != null) {
                long available = anvil.network().maxExtractable(material.composition(), anvil);
                int units = 0;
                int repairAmount = Math.min(result.getDamageValue(), result.getMaxDamage() / 4);
                while (repairAmount > 0 && units < available) {
                    result.setDamageValue(result.getDamageValue() - repairAmount);
                    price++;
                    units++;
                    repairAmount = Math.min(result.getDamageValue(), result.getMaxDamage() / 4);
                }
                elementRepairUnits = units;
                elementRepairCost = material.composition();
            }
        }

        if (itemName != null && !StringUtil.isBlank(itemName)) {
            if (!itemName.equals(input.getHoverName().getString())) {
                namingCost = 1;
                price += namingCost;
                result.set(DataComponents.CUSTOM_NAME, Component.literal(itemName));
            }
        } else if (input.has(DataComponents.CUSTOM_NAME)) {
            namingCost = 1;
            price += namingCost;
            result.remove(DataComponents.CUSTOM_NAME);
        }

        int finalPrice = price <= 0 ? 0 : (int) Mth.clamp(tax + price, 0L, Integer.MAX_VALUE);
        // Economia de XP: −25% por nível (mínimo 1)
        int saver = tier(AnvilModule.XP_SAVER);
        if (finalPrice > 0 && saver > 0) finalPrice = Math.max(1, (int) Math.ceil(finalPrice * (1 - 0.25 * saver)));
        cost.set(finalPrice);
        if (price <= 0) result = ItemStack.EMPTY;
        boolean noLimit = tier(AnvilModule.NO_LIMIT) > 0;
        if (namingCost == price && namingCost > 0) {
            if (cost.get() >= 40 && !noLimit) cost.set(39);
            onlyRenaming = true;
        }
        if (cost.get() >= 40 && !noLimit && !player.hasInfiniteMaterials()) result = ItemStack.EMPTY;

        if (!result.isEmpty()) {
            int baseCost = Math.max(result.getOrDefault(DataComponents.REPAIR_COST, 0), addition.getOrDefault(DataComponents.REPAIR_COST, 0));
            // Sem Penalidade: o custo acumulado não sobe
            if ((namingCost != price || namingCost == 0) && tier(AnvilModule.NO_PENALTY) == 0) {
                baseCost = AnvilMenu.calculateIncreasedRepairCost(baseCost);
            }
            result.set(DataComponents.REPAIR_COST, baseCost);
            EnchantmentHelper.setEnchantments(result, enchantments.toImmutable());
        }
        resultSlots.setItem(0, result);
        broadcastChanges();
    }

    /** Níveis para aplicar um Núcleo de Encantamento Único. */
    public static final int UNIQUE_COST = 10;

    /** Extração: o primeiro encantamento do item vai para um livro (ou volta a ser Núcleo, se for único). */
    private void extract(ItemStack input, ItemEnchantments.Mutable enchantments) {
        Holder<Enchantment> holder = enchantments.keySet().iterator().next();
        int level = enchantments.getLevel(holder);
        ItemStack out;
        UniqueEnchantments unique = UniqueEnchantments.of(holder);
        if (unique != null) {
            out = new ItemStack(ModAnvil.core(unique).get());
        } else {
            out = new ItemStack(net.minecraft.world.item.Items.ENCHANTED_BOOK);
            ItemEnchantments.Mutable stored = new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);
            stored.set(holder, level);
            out.set(DataComponents.STORED_ENCHANTMENTS, stored.toImmutable());
        }
        ItemStack left = input.copy();
        enchantments.set(holder, 0);
        EnchantmentHelper.setEnchantments(left, enchantments.toImmutable());
        int price = unique != null ? UNIQUE_COST : Math.max(1, holder.value().getAnvilCost() * level / 2);
        int saver = tier(AnvilModule.XP_SAVER);
        if (saver > 0) price = Math.max(1, (int) Math.ceil(price * (1 - 0.25 * saver)));
        extractionLeft = left;
        cost.set(price);
        resultSlots.setItem(0, out);
        broadcastChanges();
    }

    /** Nome digitado (pacote da tela). */
    public boolean setItemName(String name) {
        String filtered = StringUtil.filterText(name);
        if (filtered.length() > AnvilMenu.MAX_NAME_LENGTH || filtered.equals(itemName)) return false;
        itemName = filtered;
        if (getSlot(2).hasItem()) {
            ItemStack stack = getSlot(2).getItem();
            if (StringUtil.isBlank(filtered)) stack.remove(DataComponents.CUSTOM_NAME);
            else stack.set(DataComponents.CUSTOM_NAME, Component.literal(filtered));
        }
        createResult();
        return true;
    }

    /** Shift-clique: módulos vão e voltam do painel; o resto como na bigorna vanilla. */
    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        int moduleStart = slots.size() - ElectricAnvilBlockEntity.MODULE_SLOTS;
        int inventoryStart = getResultSlot() + 1;
        Slot slot = slots.get(index);
        if (slot.hasItem() && (index >= moduleStart || slot.getItem().getItem() instanceof AnvilModuleItem)) {
            ItemStack stack = slot.getItem();
            ItemStack copy = stack.copy();
            boolean moved = index >= moduleStart
                    ? moveItemStackTo(stack, inventoryStart, moduleStart, true)
                    : moveItemStackTo(stack, moduleStart, slots.size(), false);
            if (!moved) return ItemStack.EMPTY;
            if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
            else slot.setChanged();
            createResult();
            return copy;
        }
        return super.quickMoveStack(player, index);
    }
}
