package com.atomcraft.fishing;

import com.atomcraft.block.entity.MachineStatus;
import com.atomcraft.menu.BaseMenu;
import com.atomcraft.storage.FilteredItemHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.transfer.item.ResourceHandlerSlot;

import static com.atomcraft.fishing.FishingMachineBlockEntity.*;

public class FishingMachineMenu extends BaseMenu {

    public static final int WIDTH = 176, HEIGHT = 214;
    public static final int ROD_X = 32, ROD_Y = 28, BAIT_X = 32, BAIT_Y = 56, OUTPUT_X = 98, OUTPUT_Y = 26;

    private final ContainerData data;

    public static FishingMachineMenu client(int id, Inventory inventory, RegistryFriendlyByteBuf buf) {
        FilteredItemHandler items = new FilteredItemHandler(SLOTS, 64, (slot, resource) -> switch (slot) {
            case SLOT_ROD -> isRod(resource.toStack(1));
            case SLOT_BAIT -> resource.toStack(1).is(ModFishing.BAIT);
            default -> true;
        }, () -> {}).withCapacityLimit((slot, resource) -> slot == SLOT_ROD ? 1 : Integer.MAX_VALUE);
        return new FishingMachineMenu(id, inventory, buf.readBlockPos(), items, new SimpleContainerData(DATA_COUNT));
    }

    public FishingMachineMenu(int id, Inventory inventory, FishingMachineBlockEntity machine) {
        this(id, inventory, machine.getBlockPos(), machine.items(), machine.data());
    }

    private FishingMachineMenu(int id, Inventory inventory, BlockPos pos, FilteredItemHandler items, ContainerData data) {
        super(ModFishing.FISHING_MACHINE_MENU.get(), id, inventory, pos);
        this.data = data;
        addSlot(new ResourceHandlerSlot(items, items::set, SLOT_ROD, ROD_X, ROD_Y));
        addSlot(new ResourceHandlerSlot(items, items::set, SLOT_BAIT, BAIT_X, BAIT_Y));
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                addSlot(new ResourceHandlerSlot(items, items::set, OUTPUT_START + col + row * 3, OUTPUT_X + col * 18, OUTPUT_Y + row * 18) {
                    @Override
                    public boolean mayPlace(ItemStack stack) {
                        return false;
                    }
                });
            }
        }
        machineSlots = SLOTS;
        addMachineControls(WIDTH);
        addPlayerInventory(inventory, 8, HEIGHT - 82);
        addDataSlots(data);
    }

    @Override
    protected boolean syncsNetwork() {
        return false;
    }

    @Override
    protected Block block() {
        return ModFishing.FISHING_MACHINE.get();
    }

    public float progress() {
        return data.get(DATA_PROGRESS) / 1000f;
    }

    public int energy() {
        return combine(data.get(DATA_ENERGY_LO), data.get(DATA_ENERGY_HI));
    }

    public int capacity() {
        return combine(data.get(DATA_CAPACITY_LO), data.get(DATA_CAPACITY_HI));
    }

    public int water() {
        return data.get(DATA_WATER);
    }

    public MachineStatus status() {
        return MachineStatus.byId(data.get(DATA_STATUS));
    }
}
