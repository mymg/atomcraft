package com.atomcraft.equipment;

import com.atomcraft.Config;
import com.atomcraft.block.entity.WirelessTransmitterBlockEntity;
import com.atomcraft.chemistry.AtomicValue;
import com.atomcraft.chemistry.AtomicValues;
import com.atomcraft.registry.ModComponents;
import com.atomcraft.research.ResearchData;
import com.atomcraft.wireless.Wireless;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;

/**
 * Alimentador Nutritivo: no inventário ou num slot de cinto do Curios, alimenta o jogador com a comida
 * escolhida, montada na hora com os elementos da rede (pelo Transmissor Sem Fio com o cartão do jogador)
 * e um pouco de energia do transmissor. A comida precisa estar pesquisada.
 * Agachado + clique com uma comida na outra mão escolhe a comida; sem comida, liga/desliga.
 */
public class NutrientFeederItem extends Item {

    public enum Result { FED, NOT_HUNGRY, NO_FOOD, NOT_RESEARCHED, NO_SIGNAL, NO_ENERGY, NO_ELEMENTS }

    private static final Map<UUID, Long> LAST_WARNING = new HashMap<>();

    public NutrientFeederItem(Properties properties) {
        super(properties);
    }

    public static boolean active(ItemStack stack) {
        return !Boolean.FALSE.equals(stack.get(ModComponents.ACTIVE.get()));
    }

    public static @Nullable Item food(ItemStack stack) {
        return stack.get(ModComponents.FEEDER_FOOD.get());
    }

    public static void setFood(ItemStack stack, Item food) {
        stack.set(ModComponents.FEEDER_FOOD.get(), food);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return active(stack) && food(stack) != null;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!player.isShiftKeyDown()) return InteractionResult.PASS;
        ItemStack stack = player.getItemInHand(hand);
        ItemStack other = player.getItemInHand(hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND);
        if (!level.isClientSide()) {
            if (other.has(DataComponents.FOOD)) {
                Item item = other.getItem();
                if (AtomicValues.get(level, item) == null) {
                    player.sendOverlayMessage(Component.translatable("message.atomcraft.feeder_no_value", other.getHoverName()).withStyle(ChatFormatting.RED));
                } else if (!ResearchData.get(level.getServer()).isResearched(player.getUUID(), item)) {
                    player.sendOverlayMessage(Component.translatable("message.atomcraft.feeder_not_researched", other.getHoverName()).withStyle(ChatFormatting.RED));
                } else {
                    setFood(stack, item);
                    player.sendOverlayMessage(Component.translatable("message.atomcraft.feeder_food", other.getHoverName()).withStyle(ChatFormatting.AQUA));
                }
            } else {
                boolean active = !active(stack);
                stack.set(ModComponents.ACTIVE.get(), active);
                player.sendOverlayMessage(Component.translatable(active ? "message.atomcraft.feeder_on" : "message.atomcraft.feeder_off")
                        .withStyle(active ? ChatFormatting.AQUA : ChatFormatting.GRAY));
            }
        }
        return InteractionResult.SUCCESS;
    }

    /** Se o jogador está com fome o bastante para comer esta comida sem desperdiçar (ou com pouca fome). */
    public static boolean hungry(Player player, FoodProperties food) {
        int level = player.getFoodData().getFoodLevel();
        return level + food.nutrition() <= 20 || level <= Config.FEEDER_EMERGENCY.get();
    }

    /** Tenta alimentar o jogador uma vez com a comida do alimentador. */
    public static Result feed(ServerPlayer player, ItemStack feeder) {
        Item item = food(feeder);
        if (item == null) return Result.NO_FOOD;
        FoodProperties food = new ItemStack(item).get(DataComponents.FOOD);
        AtomicValue value = AtomicValues.get(player.level(), item);
        if (food == null || value == null) return Result.NO_FOOD;
        if (!hungry(player, food)) return Result.NOT_HUNGRY;
        if (!ResearchData.get(player.level().getServer()).isResearched(player.getUUID(), item)) return Result.NOT_RESEARCHED;
        WirelessTransmitterBlockEntity transmitter = Wireless.find(player);
        if (transmitter == null) return Result.NO_SIGNAL;
        int cost = Config.FEEDER_ENERGY.get();
        if (transmitter.energy().getAmountAsInt() < cost) return Result.NO_ENERGY;
        if (!transmitter.network().extract(value.composition(), 1)) return Result.NO_ELEMENTS;
        Wireless.drain(transmitter, cost);
        player.getFoodData().eat(food);
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.PLAYER_BURP, SoundSource.PLAYERS,
                0.5f, player.level().getRandom().nextFloat() * 0.1f + 0.9f);
        return Result.FED;
    }

    /** Chamado a cada segundo para cada jogador. */
    public static void tick(ServerPlayer player) {
        ItemStack feeder = Worn.find(player, stack -> stack.getItem() instanceof NutrientFeederItem && active(stack) && food(stack) != null);
        if (feeder == null) return;
        Result result = feed(player, feeder);
        if (result == Result.FED || result == Result.NOT_HUNGRY) return;
        // Avisa (no máximo a cada 30 s) quando estiver com fome e não der para comer
        long now = player.level().getGameTime();
        Long last = LAST_WARNING.get(player.getUUID());
        if (last != null && now - last < 600 && now >= last) return;
        LAST_WARNING.put(player.getUUID(), now);
        player.sendOverlayMessage(Component.translatable("message.atomcraft.feeder_" + result.name().toLowerCase(java.util.Locale.ROOT))
                .withStyle(ChatFormatting.GOLD));
    }

    public static void forget(UUID player) {
        LAST_WARNING.remove(player);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltip, TooltipFlag flag) {
        Item item = food(stack);
        if (item == null) {
            tooltip.accept(Component.translatable("tooltip.atomcraft.feeder_no_food").withStyle(ChatFormatting.GRAY));
        } else {
            tooltip.accept(Component.translatable("tooltip.atomcraft.feeder_food", new ItemStack(item).getHoverName())
                    .withStyle(active(stack) ? ChatFormatting.AQUA : ChatFormatting.DARK_GRAY));
        }
        if (!active(stack)) tooltip.accept(Component.translatable("tooltip.atomcraft.feeder_off").withStyle(ChatFormatting.DARK_GRAY));
        tooltip.accept(Component.translatable("tooltip.atomcraft.feeder_cost", Config.FEEDER_ENERGY.get()).withStyle(ChatFormatting.DARK_AQUA));
        tooltip.accept(Component.translatable("tooltip.atomcraft.feeder_hint").withStyle(ChatFormatting.DARK_GRAY));
        tooltip.accept(Component.translatable("tooltip.atomcraft.feeder_hint2").withStyle(ChatFormatting.DARK_GRAY));
    }
}
