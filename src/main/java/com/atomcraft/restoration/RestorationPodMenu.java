package com.atomcraft.restoration;

import com.atomcraft.block.entity.MachineStatus;
import com.atomcraft.menu.BaseMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.level.block.Block;

/** Cápsula de Restauração: energia, vínculo e os requisitos do backup. */
public class RestorationPodMenu extends BaseMenu {

    public static final int WIDTH = 176, HEIGHT = 124;

    private final ContainerData data;

    public static RestorationPodMenu client(int id, Inventory inventory, RegistryFriendlyByteBuf buf) {
        return new RestorationPodMenu(id, inventory, buf.readBlockPos(), new SimpleContainerData(RestorationPodBlockEntity.DATA_COUNT));
    }

    public RestorationPodMenu(int id, Inventory inventory, RestorationPodBlockEntity pod) {
        this(id, inventory, pod.getBlockPos(), pod.data());
    }

    private RestorationPodMenu(int id, Inventory inventory, BlockPos pos, ContainerData data) {
        super(ModRestoration.POD_MENU.get(), id, inventory, pos);
        this.data = data;
        addMachineControlsWithoutUpgrades();
        addDataSlots(data);
    }

    @Override
    protected Block block() {
        return ModRestoration.POD.get();
    }

    @Override
    protected boolean syncsNetwork() {
        return false;
    }

    public int energy() {
        return combine(data.get(RestorationPodBlockEntity.DATA_ENERGY_LO), data.get(RestorationPodBlockEntity.DATA_ENERGY_HI));
    }

    public int capacity() {
        return combine(data.get(RestorationPodBlockEntity.DATA_CAPACITY_LO), data.get(RestorationPodBlockEntity.DATA_CAPACITY_HI));
    }

    public int cost() {
        return combine(data.get(RestorationPodBlockEntity.DATA_COST_LO), data.get(RestorationPodBlockEntity.DATA_COST_HI));
    }

    public boolean flag(int flag) {
        return (data.get(RestorationPodBlockEntity.DATA_FLAGS) & flag) != 0;
    }

    public MachineStatus status() {
        return MachineStatus.byId(data.get(RestorationPodBlockEntity.DATA_STATUS));
    }
}
