package com.atomcraft.registry;

import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * Expõe os inventários e a energia para outros mods: pipes, esteiras, hoppers e
 * cabos de energia (FE) de qualquer mod que use as capacidades do NeoForge.
 */
public final class ModCapabilities {

    public static void register(RegisterCapabilitiesEvent event) {
        // Fluidos: tanques, canos, bomba e entrada de fluido do Atomizador
        event.registerBlockEntity(Capabilities.Fluid.BLOCK, ModBlockEntities.FLUID_TANK.get(), (be, side) -> be.tank());
        event.registerBlockEntity(Capabilities.Fluid.BLOCK, ModBlockEntities.FLUID_PIPE.get(), (be, side) -> be.handler(side));
        event.registerBlockEntity(Capabilities.Item.BLOCK, ModBlockEntities.FLUID_PIPE.get(), (be, side) -> be.itemHandler(side));
        event.registerBlockEntity(Capabilities.Energy.BLOCK, ModBlockEntities.FLUID_PIPE.get(), (be, side) -> be.energyHandler(side));
        event.registerBlockEntity(Capabilities.Fluid.BLOCK, ModBlockEntities.PUMP.get(), (be, side) -> be.automation());
        event.registerBlockEntity(Capabilities.Energy.BLOCK, ModBlockEntities.PUMP.get(), (be, side) -> be.energy());
        event.registerBlockEntity(Capabilities.Fluid.BLOCK, ModBlockEntities.ATOMIZER.get(), (be, side) -> be.fluidAutomation());
        for (var entry : com.atomcraft.fluid.ModFluids.TANK_ITEMS.entrySet()) {
            int capacity = entry.getKey().tankCapacity();
            event.registerItem(Capabilities.Fluid.ITEM, (stack, access) -> new net.neoforged.neoforge.transfer.fluid.ItemAccessFluidHandler(
                    access, ModComponents.FLUID_CONTENT.get(), capacity), entry.getValue().get());
        }
        event.registerBlockEntity(Capabilities.Item.BLOCK, ModBlockEntities.ATOMIZER.get(), (be, side) -> be.automation());
        event.registerBlockEntity(Capabilities.Item.BLOCK, ModBlockEntities.ANALYZER.get(), (be, side) -> be.automation());
        event.registerBlockEntity(Capabilities.Item.BLOCK, ModBlockEntities.REPLICATOR.get(), (be, side) -> be.automation());
        event.registerBlockEntity(Capabilities.Energy.BLOCK, ModBlockEntities.REPLICATOR.get(), (be, side) -> be.energy());
        event.registerBlockEntity(Capabilities.Energy.BLOCK, ModBlockEntities.ENERGY_CELL.get(), (be, side) -> be.handlerFor(side));
        event.registerBlockEntity(Capabilities.Energy.BLOCK, ModBlockEntities.ENERGY_MATRIX.get(), (be, side) -> be.handlerFor(side));
        event.registerBlockEntity(Capabilities.Energy.BLOCK, ModBlockEntities.MATRIX_PORT.get(), (be, side) -> be.energy());
        event.registerBlockEntity(Capabilities.Energy.BLOCK, ModBlockEntities.WIRELESS_TRANSMITTER.get(), (be, side) -> be.energy());
        event.registerBlockEntity(Capabilities.Energy.BLOCK, ModBlockEntities.MODULE_BENCH.get(), (be, side) -> be.energy());
        event.registerBlockEntity(Capabilities.Energy.BLOCK, ModBlockEntities.CHUNK_LOADER.get(), (be, side) -> be.energy());
        event.registerBlockEntity(Capabilities.Energy.BLOCK, ModBlockEntities.TELEPORTER.get(), (be, side) -> be.energy());
        event.registerBlockEntity(Capabilities.Energy.BLOCK, ModBlockEntities.ELECTRIC_ANVIL.get(), (be, side) -> be.energy());
        event.registerBlockEntity(Capabilities.Energy.BLOCK, com.atomcraft.restoration.ModRestoration.POD_ENTITY.get(), (be, side) -> be.energy());
        event.registerBlockEntity(Capabilities.Energy.BLOCK, com.atomcraft.fishing.ModFishing.FISHING_MACHINE_ENTITY.get(), (be, side) -> be.energy());
        event.registerBlockEntity(Capabilities.Item.BLOCK, com.atomcraft.fishing.ModFishing.FISHING_MACHINE_ENTITY.get(), (be, side) -> be.automation());
        event.registerBlockEntity(Capabilities.Energy.BLOCK, com.atomcraft.brewing.ModBrewing.BREWING_MACHINE_ENTITY.get(), (be, side) -> be.energy());
        event.registerBlockEntity(Capabilities.Item.BLOCK, com.atomcraft.brewing.ModBrewing.BREWING_MACHINE_ENTITY.get(), (be, side) -> be.automation());
        event.registerBlockEntity(Capabilities.Energy.BLOCK, com.atomcraft.organic.ModOrganic.RECONSTRUCTOR_ENTITY.get(), (be, side) -> be.energy());
        event.registerBlockEntity(Capabilities.Item.BLOCK, com.atomcraft.organic.ModOrganic.RECONSTRUCTOR_ENTITY.get(), (be, side) -> be.automation());
        // Pontos de conexão do Replicador Quântico (carcaças do meio das faces de baixo, com a estrutura formada)
        event.registerBlock(Capabilities.Energy.BLOCK, (level, pos, state, be, side) -> {
            var replicator = com.atomcraft.block.QuantumPartBlock.controllerOf(level, pos, state);
            return replicator == null ? null : replicator.energy();
        }, ModBlocks.QUANTUM_CASING.get());
        event.registerBlock(Capabilities.Item.BLOCK, (level, pos, state, be, side) -> {
            var replicator = com.atomcraft.block.QuantumPartBlock.controllerOf(level, pos, state);
            return replicator == null ? null : replicator.automation();
        }, ModBlocks.QUANTUM_CASING.get());
        for (var type : java.util.List.of(ModBlockEntities.ADVANCED_REPLICATOR.get(), ModBlockEntities.QUANTUM_REPLICATOR.get())) {
            event.registerBlockEntity(Capabilities.Item.BLOCK, type, (be, side) -> be.automation());
            event.registerBlockEntity(Capabilities.Energy.BLOCK, type, (be, side) -> be.energy());
        }
        event.registerBlockEntity(Capabilities.Energy.BLOCK, ModBlockEntities.ATOMIZER.get(), (be, side) -> be.energy());
        event.registerBlockEntity(Capabilities.Item.BLOCK, ModBlockEntities.DRIVE.get(), (be, side) -> be.disks());
        event.registerBlockEntity(Capabilities.Item.BLOCK, ModBlockEntities.COMBUSTION_GENERATOR.get(), (be, side) -> be.automation());
        event.registerBlockEntity(Capabilities.Energy.BLOCK, ModBlockEntities.COMBUSTION_GENERATOR.get(), (be, side) -> be.energy());
        event.registerBlockEntity(Capabilities.Energy.BLOCK, ModBlockEntities.CARBON_GENERATOR.get(), (be, side) -> be.energy());
        event.registerBlockEntity(Capabilities.Energy.BLOCK, ModBlockEntities.FUSION_REACTOR.get(), (be, side) -> be.energy());
        event.registerBlockEntity(Capabilities.Energy.BLOCK, ModBlockEntities.SYNTHESIZER.get(), (be, side) -> be.energy());
        event.registerBlockEntity(Capabilities.Energy.BLOCK, ModBlockEntities.ALLOY_FORGE.get(), (be, side) -> be.energy());
        event.registerBlockEntity(Capabilities.Item.BLOCK, ModBlockEntities.ALLOY_FORGE.get(), (be, side) -> be.automation());
        event.registerBlockEntity(Capabilities.Energy.BLOCK, ModBlockEntities.REACTOR_PORT.get(), (be, side) -> be.energy());
        event.registerBlockEntity(Capabilities.Item.BLOCK, ModBlockEntities.SYNTHESIZER.get(), (be, side) -> be.automation());
    }

    private ModCapabilities() {}
}
