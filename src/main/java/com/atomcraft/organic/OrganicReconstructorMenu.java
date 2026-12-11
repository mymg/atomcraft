package com.atomcraft.organic;

import com.atomcraft.block.entity.MachineStatus;
import com.atomcraft.menu.BaseMenu;
import com.atomcraft.storage.FilteredItemHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.transfer.item.ResourceHandlerSlot;
import org.jspecify.annotations.Nullable;

import static com.atomcraft.organic.OrganicReconstructorBlockEntity.*;

public class OrganicReconstructorMenu extends BaseMenu {

    public static final int WIDTH = 176, HEIGHT = 222;
    public static final int OUTPUT_X = 8, OUTPUT_Y = 86;

    private final ContainerData data;

    public static OrganicReconstructorMenu client(int id, Inventory inventory, RegistryFriendlyByteBuf buf) {
        FilteredItemHandler output = new FilteredItemHandler(OUTPUT_SLOTS, 64, (slot, resource) -> true, () -> {});
        return new OrganicReconstructorMenu(id, inventory, buf.readBlockPos(), output, new SimpleContainerData(DATA_COUNT));
    }

    public OrganicReconstructorMenu(int id, Inventory inventory, OrganicReconstructorBlockEntity machine) {
        this(id, inventory, machine.getBlockPos(), machine.output(), machine.data());
    }

    private OrganicReconstructorMenu(int id, Inventory inventory, BlockPos pos, FilteredItemHandler output, ContainerData data) {
        super(ModOrganic.RECONSTRUCTOR_MENU.get(), id, inventory, pos);
        this.data = data;
        for (int i = 0; i < OUTPUT_SLOTS; i++) {
            addSlot(new ResourceHandlerSlot(output, output::set, i, OUTPUT_X + i * 18, OUTPUT_Y) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return false;
                }
            });
        }
        machineSlots = OUTPUT_SLOTS;
        addMachineControls(WIDTH);
        addPlayerInventory(inventory, 8, HEIGHT - 82);
        addDataSlots(data);
    }

    @Override
    protected Block block() {
        return ModOrganic.RECONSTRUCTOR.get();
    }

    public @Nullable EntityType<?> selected() {
        int id = data.get(DATA_MOB);
        return id <= 0 ? null : BuiltInRegistries.ENTITY_TYPE.byId(id - 1);
    }

    /** Tamanho (0–2) e deslocamento (3–5) da área. */
    public int area(int index) {
        return data.get(DATA_AREA + index) - MAX_OFFSET;
    }

    public boolean hologram() {
        return data.get(DATA_HOLOGRAM) != 0;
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
