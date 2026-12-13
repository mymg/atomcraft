package com.atomcraft;

import com.atomcraft.chemistry.AtomicValues;
import com.atomcraft.chemistry.CompositionManager;
import com.atomcraft.command.AtomCraftCommand;
import com.atomcraft.network.ModNetwork;
import com.atomcraft.registry.ModBlockEntities;
import com.atomcraft.registry.ModBlocks;
import com.atomcraft.registry.ModCapabilities;
import com.atomcraft.registry.ModComponents;
import com.atomcraft.registry.ModCreativeTab;
import com.atomcraft.registry.ModItems;
import com.atomcraft.registry.ModMenus;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddServerReloadListenersEvent;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import org.slf4j.Logger;

@Mod(AtomCraft.MOD_ID)
public class AtomCraft {

    public static final String MOD_ID = "atomcraft";
    public static final Logger LOGGER = LogUtils.getLogger();

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    public AtomCraft(IEventBus modBus, ModContainer container) {
        com.atomcraft.material.ModMaterials.init(); // registra os materiais antes de entregar os registros ao NeoForge
        com.atomcraft.tools.ModTools.init();
        com.atomcraft.equipment.ModEquipment.init();
        com.atomcraft.fluid.ModFluids.init();
        com.atomcraft.decor.ModDecor.init();
        com.atomcraft.restoration.ModRestoration.init();
        com.atomcraft.fishing.ModFishing.init();
        com.atomcraft.brewing.ModBrewing.init();
        com.atomcraft.organic.ModOrganic.init();
        com.atomcraft.anvil.ModAnvil.init();
        // Âncora Quântica: bloqueio de spawn natural nas chunks carregadas
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent event) -> {
            var reason = event.getSpawnType();
            boolean natural = reason == net.minecraft.world.entity.EntitySpawnReason.NATURAL
                    || reason == net.minecraft.world.entity.EntitySpawnReason.CHUNK_GENERATION
                    || reason == net.minecraft.world.entity.EntitySpawnReason.PATROL
                    || reason == net.minecraft.world.entity.EntitySpawnReason.REINFORCEMENT;
            if (natural && com.atomcraft.block.entity.ChunkLoaderBlockEntity.blockedByAnchor(event.getEntity())) event.setSpawnCancelled(true);
        });
        // Applied Energistics 2 (opcional): Interface ME Atômica e os elementos como recurso do AE2
        if (net.neoforged.fml.ModList.get().isLoaded("ae2")) com.atomcraft.compat.ae2.Ae2Content.init(modBus);
        com.atomcraft.facade.ModFacades.init();
        com.atomcraft.endportal.ModEnderPortal.init();
        ModBlocks.BLOCKS.register(modBus);
        ModItems.ITEMS.register(modBus);
        ModBlockEntities.BLOCK_ENTITIES.register(modBus);
        ModMenus.MENUS.register(modBus);
        ModComponents.COMPONENTS.register(modBus);
        ModCreativeTab.TABS.register(modBus);
        com.atomcraft.worldgen.ModWorldgen.PROCESSORS.register(modBus);
        com.atomcraft.restoration.ModRestoration.ATTACHMENTS.register(modBus);
        modBus.addListener(ModCapabilities::register);
        modBus.addListener(ModNetwork::register);
        container.registerConfig(ModConfig.Type.COMMON, Config.SPEC);

        NeoForge.EVENT_BUS.addListener(AtomCraft::addReloadListeners);
        NeoForge.EVENT_BUS.addListener(AtomCraft::onServerStarted);
        NeoForge.EVENT_BUS.addListener(AtomCraft::onDatapackSync);
        NeoForge.EVENT_BUS.addListener(AtomCraft::registerCommands);
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.LOWEST, com.atomcraft.restoration.RestorationEvents::onDeath);
        NeoForge.EVENT_BUS.addListener(com.atomcraft.restoration.RestorationEvents::onRespawn);
        NeoForge.EVENT_BUS.addListener(com.atomcraft.tools.ToolEvents::onBlockDrops);
        NeoForge.EVENT_BUS.addListener(com.atomcraft.tools.ToolEvents::onEnchantmentLevel);
        NeoForge.EVENT_BUS.addListener(com.atomcraft.equipment.AugmentEnchantments::onEnchantmentLevel);
        NeoForge.EVENT_BUS.addListener(com.atomcraft.tools.NanoKatanaItem::onAttributeModifiers);
        NeoForge.EVENT_BUS.addListener(com.atomcraft.tools.NanoKatanaItem::onAttack);
        com.atomcraft.equipment.EquipmentEvents.register();
        com.atomcraft.anvil.UniqueEnchantmentEvents.register();
        modBus.addListener((net.neoforged.neoforge.common.world.chunk.RegisterTicketControllersEvent event) ->
                event.register(com.atomcraft.block.entity.ChunkLoaderBlockEntity.TICKETS));
        Showcase.register();
    }

    private static void addReloadListeners(AddServerReloadListenersEvent event) {
        event.addListener(id("compositions"), new CompositionManager());
        event.addListener(id("alloys"), new com.atomcraft.alloy.AlloyRecipes());
    }

    private static void onServerStarted(ServerStartedEvent event) {
        AtomicValues.recompute(event.getServer());
        SelfTest.runIfRequested(event.getServer());
    }

    /** Disparado quando um jogador entra (player != null) e após /reload (player == null). */
    private static void onDatapackSync(OnDatapackSyncEvent event) {
        if (event.getPlayer() == null) AtomicValues.recompute(event.getPlayerList().getServer());
        event.getRelevantPlayers().forEach(ModNetwork::syncAll);
    }

    private static void registerCommands(RegisterCommandsEvent event) {
        AtomCraftCommand.register(event.getDispatcher());
    }
}
