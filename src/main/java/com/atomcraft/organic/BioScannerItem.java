package com.atomcraft.organic;

import com.atomcraft.network.ModNetwork;
import com.atomcraft.research.ResearchData;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.function.Consumer;

/** Scanner Biológico: clique direito num mob para aprender a composição dele (libera no Reconstrutor Orgânico). */
public class BioScannerItem extends Item {

    public BioScannerItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        if (!(target instanceof Mob mob) || !MobCompositions.allowed(mob.getType())) {
            if (!player.level().isClientSide()) {
                player.sendOverlayMessage(Component.translatable("message.atomcraft.scan_denied", target.getDisplayName()).withStyle(ChatFormatting.RED));
            }
            return InteractionResult.SUCCESS;
        }
        if (!(player instanceof ServerPlayer serverPlayer) || !(player.level() instanceof ServerLevel level)) return InteractionResult.SUCCESS;
        Identifier id = BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType());
        var recipe = MobCompositions.get(level, mob.getType());
        if (recipe == null) {
            player.sendOverlayMessage(Component.translatable("message.atomcraft.scan_denied", target.getDisplayName()).withStyle(ChatFormatting.RED));
            return InteractionResult.SUCCESS;
        }
        boolean added = ResearchData.get(level.getServer()).scanMob(player.getUUID(), id);
        Component name = mob.getType().getDescription();
        player.sendSystemMessage(Component.translatable(added ? "message.atomcraft.scan_new" : "message.atomcraft.scan_known", name)
                .withStyle(added ? ChatFormatting.GREEN : ChatFormatting.GRAY));
        player.sendSystemMessage(Component.literal(recipe.cost().formula()).withStyle(ChatFormatting.AQUA));
        level.playSound(null, mob.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 0.4f, 1.8f);
        player.getCooldowns().addCooldown(stack, 20);
        if (added) ModNetwork.syncResearch(serverPlayer);
        return InteractionResult.SUCCESS;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        tooltip.accept(Component.translatable("tooltip.atomcraft.bio_scanner").withStyle(ChatFormatting.GRAY));
    }
}
