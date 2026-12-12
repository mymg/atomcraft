package com.atomcraft.anvil;

import com.atomcraft.Config;
import com.atomcraft.block.entity.MachineBlockEntity;
import com.atomcraft.block.entity.MachineStatus;
import com.atomcraft.registry.ModBlockEntities;
import com.atomcraft.storage.EnergyReceiver;
import com.atomcraft.upgrade.UpgradeType;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.transfer.energy.SimpleEnergyHandler;

/** Bigorna Elétrica: bateria e os 6 slots de módulos (os itens da bigorna em si ficam no menu, como na vanilla). */
public class ElectricAnvilBlockEntity extends MachineBlockEntity implements EnergyReceiver {

    public static final int MODULE_SLOTS = 6;

    private final SimpleEnergyHandler energy = new SimpleEnergyHandler(Config.ANVIL_CAPACITY.get(),
            Math.max(1, Config.ANVIL_CAPACITY.get() / 20), 0) {
        @Override
        protected void onEnergyChanged(int previousAmount) {
            setChanged();
        }
    };

    private final SimpleContainer modules = new SimpleContainer(MODULE_SLOTS) {
        @Override
        public boolean canPlaceItem(int slot, ItemStack stack) {
            return stack.getItem() instanceof AnvilModuleItem;
        }

        @Override
        public int getMaxStackSize() {
            return 1;
        }

        @Override
        public void setChanged() {
            super.setChanged();
            ElectricAnvilBlockEntity.this.setChanged();
        }
    };

    public ElectricAnvilBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ELECTRIC_ANVIL.get(), pos, state);
    }

    @Override
    public SimpleEnergyHandler energy() {
        return energy;
    }

    public SimpleContainer modules() {
        return modules;
    }

    /** Maior nível instalado do módulo (0 = não instalado). */
    public int moduleTier(AnvilModule type) {
        return tierIn(modules, type);
    }

    public static int tierIn(net.minecraft.world.Container container, AnvilModule type) {
        int tier = 0;
        for (int i = 0; i < container.getContainerSize(); i++) {
            if (container.getItem(i).getItem() instanceof AnvilModuleItem module && module.type() == type) tier = Math.max(tier, module.tier());
        }
        return tier;
    }

    @Override
    public void serverTick() {
        status = energy.getAmountAsInt() > 0 ? MachineStatus.IDLE : MachineStatus.NO_ENERGY;
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        super.preRemoveSideEffects(pos, state);
        if (level != null) net.minecraft.world.Containers.dropContents(level, pos, modules);
    }

    @Override
    public boolean supportsUpgrade(UpgradeType type) {
        return false;
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.atomcraft.electric_anvil");
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new ElectricAnvilMenu(id, inventory, this);
    }

    @Override
    public void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        energy.deserialize(input.childOrEmpty("energy"));
        modules.clearContent();
        input.read("modules", ItemStack.OPTIONAL_CODEC.listOf()).ifPresent(list -> {
            for (int i = 0; i < Math.min(list.size(), MODULE_SLOTS); i++) modules.setItem(i, list.get(i));
        });
    }

    @Override
    public void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        energy.serialize(output.child("energy"));
        java.util.List<ItemStack> list = new java.util.ArrayList<>();
        for (int i = 0; i < MODULE_SLOTS; i++) list.add(modules.getItem(i));
        output.store("modules", ItemStack.OPTIONAL_CODEC.listOf(), list);
    }
}
