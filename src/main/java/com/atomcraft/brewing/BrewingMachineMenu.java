package com.atomcraft.brewing;

import com.atomcraft.block.entity.MachineStatus;
import com.atomcraft.menu.BaseMenu;
import com.atomcraft.storage.FilteredItemHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.transfer.item.ResourceHandlerSlot;
import org.jspecify.annotations.Nullable;

import static com.atomcraft.brewing.BrewingMachineBlockEntity.*;

public class BrewingMachineMenu extends BaseMenu {

    public static final int WIDTH = 176, HEIGHT = 222;
    public static final int BOTTLE_X = 26, ROW_Y = 86, OUTPUT_X = 62;

    private final ContainerData data;

    public static BrewingMachineMenu client(int id, Inventory inventory, RegistryFriendlyByteBuf buf) {
        FilteredItemHandler items = new FilteredItemHandler(SLOTS, 64,
                (slot, resource) -> slot != SLOT_BOTTLES || resource.getItem() == Items.GLASS_BOTTLE, () -> {});
        return new BrewingMachineMenu(id, inventory, buf.readBlockPos(), items, new SimpleContainerData(DATA_COUNT));
    }

    public BrewingMachineMenu(int id, Inventory inventory, BrewingMachineBlockEntity machine) {
        this(id, inventory, machine.getBlockPos(), machine.items(), machine.data());
    }

    private BrewingMachineMenu(int id, Inventory inventory, BlockPos pos, FilteredItemHandler items, ContainerData data) {
        super(ModBrewing.BREWING_MACHINE_MENU.get(), id, inventory, pos);
        this.data = data;
        addSlot(new ResourceHandlerSlot(items, items::set, SLOT_BOTTLES, BOTTLE_X, ROW_Y));
        for (int i = 0; i < OUTPUT_SLOTS; i++) {
            addSlot(new ResourceHandlerSlot(items, items::set, OUTPUT_START + i, OUTPUT_X + i * 18, ROW_Y) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return false;
                }
            });
        }
        machineSlots = SLOTS;
        addMachineControls(WIDTH);
        addPlayerInventory(inventory, 8, HEIGHT - 82);
        addDataSlots(data);
    }

    @Override
    protected Block block() {
        return ModBrewing.BREWING_MACHINE.get();
    }

    public PotionRecipes.@Nullable Target selected() {
        return target(data.get(DATA_POTION), data.get(DATA_FORM));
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

    public MachineStatus status() {
        return MachineStatus.byId(data.get(DATA_STATUS));
    }
}
