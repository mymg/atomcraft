package com.atomcraft.restoration;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.gamerules.GameRules;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

import java.util.Set;

/**
 * Morte e renascimento com a Cápsula de Restauração:
 * <ul>
 *   <li>Ao morrer (último a ouvir o evento, então só se a morte for de verdade), se a cápsula puder, ela guarda o
 *       inventário e a experiência e gasta os elementos e a energia; nada cai no chão.</li>
 *   <li>Ao renascer, o jogador aparece na frente da cápsula (como uma cama) e recebe o backup de volta.</li>
 * </ul>
 */
public final class RestorationEvents {

    private RestorationEvents() {}

    public static void onDeath(LivingDeathEvent event) {
        if (event.isCanceled() || !(event.getEntity() instanceof ServerPlayer player) || player.isSpectator()) return;
        if (player.level().getGameRules().get(GameRules.KEEP_INVENTORY)) return;
        RestorationPodBlockEntity pod = RestorationPodBlockEntity.linkedPod(player);
        if (pod == null) return;
        RestorationPodBlockEntity.Result result = pod.check(player);
        if (result == RestorationPodBlockEntity.Result.OK) {
            pod.storeBackup(player);
            player.sendSystemMessage(Component.translatable("message.atomcraft.pod_backup_saved").withStyle(ChatFormatting.AQUA));
        } else {
            player.sendSystemMessage(Component.translatable("message.atomcraft.pod_backup_failed",
                    Component.translatable("message.atomcraft.pod_fail." + result.name().toLowerCase())).withStyle(ChatFormatting.RED));
        }
    }

    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.isEndConquered() || !(event.getEntity() instanceof ServerPlayer player)) return;
        RestorationPodBlockEntity pod = RestorationPodBlockEntity.linkedPod(player);
        if (pod == null || !(pod.getLevel() instanceof ServerLevel level)) return;
        BlockPos spot = pod.respawnSpot();
        player.teleportTo(level, spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5, Set.of(), pod.respawnYaw(), 0f, false);
        if (player.getUUID().equals(pod.backupOwner())) {
            pod.restore(player);
            player.sendSystemMessage(Component.translatable("message.atomcraft.pod_restored").withStyle(ChatFormatting.AQUA));
        }
    }
}
