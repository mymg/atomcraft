package com.atomcraft.block.entity;

import com.atomcraft.chemistry.ChemicalElement;
import com.atomcraft.chemistry.Composition;
import com.atomcraft.menu.TerminalMenu;
import com.atomcraft.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import java.util.EnumMap;

/**
 * Terminal de Elementos: mostra todos os elementos guardados na rede, guarda a reserva mínima de cada
 * elemento (as máquinas não usam o que estiver abaixo dela) e lista as máquinas conectadas com a prioridade
 * de cada uma.
 */
public class TerminalBlockEntity extends BlockEntity implements MenuProvider {

    public static final long MAX_RESERVE = 1_000_000_000_000L;

    private final EnumMap<ChemicalElement, Long> reserves = new EnumMap<>(ChemicalElement.class);

    public TerminalBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.TERMINAL.get(), pos, state);
    }

    public Composition reserves() {
        return new Composition(reserves);
    }

    public long reserve(ChemicalElement element) {
        return reserves.getOrDefault(element, 0L);
    }

    public void setReserve(ChemicalElement element, long amount) {
        long value = Math.clamp(amount, 0, MAX_RESERVE);
        if (value == 0) reserves.remove(element);
        else reserves.put(element, value);
        setChanged();
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.atomcraft.terminal");
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new TerminalMenu(id, inventory, worldPosition);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        reserves.clear();
        input.read("reserves", Composition.CODEC).ifPresent(c -> reserves.putAll(c.elements()));
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        if (!reserves.isEmpty()) output.store("reserves", Composition.CODEC, new Composition(reserves));
    }

    /** Posição enviada ao cliente ao abrir o menu (vale também para o openMenu do vanilla, ex.: modo espectador). */
    @Override
    public void writeClientSideData(net.minecraft.world.inventory.AbstractContainerMenu menu, net.minecraft.network.RegistryFriendlyByteBuf buffer) {
        buffer.writeBlockPos(worldPosition);
    }
}
