package com.atomcraft.facade;

import com.atomcraft.registry.ModComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

import java.util.function.Consumer;

/**
 * Façade: cobre um tubo ou cabo com a aparência de outro bloco (e colisão de bloco inteiro).
 * <ul>
 *   <li>Agachado + clique num bloco inteiro: a pilha copia a aparência dele.</li>
 *   <li>Clique num tubo/cabo: aplica (gasta uma). Agachado + mão vazia no tubo/cabo: tira de volta.</li>
 * </ul>
 */
public class FacadeItem extends Item {

    public FacadeItem(Properties properties) {
        super(properties);
    }

    public static ItemStack of(BlockState look, int count) {
        ItemStack stack = new ItemStack(ModFacades.FACADE.get(), count);
        stack.set(ModComponents.FACADE_LOOK.get(), look);
        return stack;
    }

    public static @Nullable BlockState look(ItemStack stack) {
        return stack.get(ModComponents.FACADE_LOOK.get());
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Player player = context.getPlayer();
        ItemStack stack = context.getItemInHand();
        BlockState look = look(stack);
        if (level.getBlockEntity(pos) instanceof FacadeHolder holder) {
            if (look == null) {
                if (player != null && !level.isClientSide()) {
                    player.sendOverlayMessage(Component.translatable("message.atomcraft.facade_blank").withStyle(ChatFormatting.YELLOW));
                }
                return InteractionResult.FAIL;
            }
            if (look.equals(holder.facade())) return InteractionResult.PASS;
            if (!level.isClientSide()) {
                holder.dropFacade();
                holder.applyFacade(look);
                if (player == null || !player.getAbilities().instabuild) stack.shrink(1);
                level.playSound(null, pos, look.getSoundType().getPlaceSound(), SoundSource.BLOCKS, 1.0f, 0.9f);
            }
            return InteractionResult.SUCCESS;
        }
        if (player != null && player.isSecondaryUseActive()) {
            BlockState target = level.getBlockState(pos);
            if (!FacadeHolder.validLook(target, level, pos)) {
                if (!level.isClientSide()) {
                    player.sendOverlayMessage(Component.translatable("message.atomcraft.facade_invalid").withStyle(ChatFormatting.RED));
                }
                return InteractionResult.FAIL;
            }
            if (!level.isClientSide()) {
                stack.set(ModComponents.FACADE_LOOK.get(), target);
                player.sendOverlayMessage(Component.translatable("message.atomcraft.facade_copied", target.getBlock().getName())
                        .withStyle(ChatFormatting.AQUA));
                level.playSound(null, pos, SoundEvents.UI_CARTOGRAPHY_TABLE_TAKE_RESULT, SoundSource.PLAYERS, 0.6f, 1.2f);
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    @Override
    public Component getName(ItemStack stack) {
        BlockState look = look(stack);
        return look == null ? Component.translatable("item.atomcraft.facade_blank")
                : Component.translatable("item.atomcraft.facade_of", look.getBlock().getName());
    }

    @Override
    @SuppressWarnings("deprecation")
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        tooltip.accept(Component.translatable(look(stack) == null ? "tooltip.atomcraft.facade_blank" : "tooltip.atomcraft.facade_apply")
                .withStyle(ChatFormatting.GRAY));
        tooltip.accept(Component.translatable("tooltip.atomcraft.facade_remove").withStyle(ChatFormatting.DARK_GRAY));
    }
}
