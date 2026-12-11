package com.atomcraft.client;

import com.atomcraft.AtomCraft;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.storage.TagValueInput;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;

import java.util.HashMap;
import java.util.Map;

/**
 * Destaque de máquinas pedido pelo Terminal de Elementos: uma caixa de vidro com contorno brilhante (visto
 * através das paredes) em volta do bloco, só no cliente de quem pediu. Some depois de {@link #DURATION} ticks.
 */
public final class MachineHighlight {

    public static final int DURATION = 20 * 20;
    private static final Map<BlockPos, Entity> ACTIVE = new HashMap<>();
    private static final Map<BlockPos, Long> EXPIRES = new HashMap<>();
    private static int nextId = -0x4154_0000;

    private MachineHighlight() {}

    public static void register() {
        NeoForge.EVENT_BUS.addListener(MachineHighlight::onTick);
    }

    public static boolean isHighlighted(BlockPos pos) {
        return ACTIVE.containsKey(pos);
    }

    /** Liga o destaque (ou desliga, se já estiver ligado) e avisa no chat onde a máquina está. */
    public static void toggle(BlockPos pos, Component name) {
        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel level = minecraft.level;
        if (level == null || minecraft.player == null) return;
        if (ACTIVE.containsKey(pos)) {
            remove(pos);
            return;
        }
        Entity entity = create(level, pos);
        if (entity == null) return;
        ACTIVE.put(pos.immutable(), entity);
        EXPIRES.put(pos.immutable(), level.getGameTime() + DURATION);
        int distance = (int) Math.round(Math.sqrt(minecraft.player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5)));
        minecraft.player.sendSystemMessage(Component.translatable("message.atomcraft.highlight", name,
                pos.getX() + ", " + pos.getY() + ", " + pos.getZ(), distance).withStyle(ChatFormatting.AQUA));
    }

    private static Entity create(ClientLevel level, BlockPos pos) {
        try {
            Display.BlockDisplay display = new Glowing(level);
            CompoundTag tag = new CompoundTag();
            CompoundTag state = new CompoundTag();
            state.putString("Name", "minecraft:light_blue_stained_glass");
            tag.put("block_state", state);
            CompoundTag transformation = new CompoundTag();
            transformation.put("translation", floats(-0.02f, -0.02f, -0.02f));
            transformation.put("scale", floats(1.04f, 1.04f, 1.04f));
            transformation.put("left_rotation", floats(0, 0, 0, 1));
            transformation.put("right_rotation", floats(0, 0, 0, 1));
            tag.put("transformation", transformation);
            tag.putInt("glow_color_override", 0x3FE0D0);
            tag.putBoolean("Glowing", true);
            tag.putFloat("view_range", 8.0f);
            tag.putFloat("width", 1.1f);
            tag.putFloat("height", 1.1f);
            CompoundTag brightness = new CompoundTag();
            brightness.putInt("sky", 15);
            brightness.putInt("block", 15);
            tag.put("brightness", brightness);
            display.load(TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(), tag));
            display.setPos(pos.getX(), pos.getY(), pos.getZ());
            display.setGlowingTag(true);
            display.setId(nextId--);
            level.addEntity(display);
            return display;
        } catch (RuntimeException e) {
            AtomCraft.LOGGER.warn("AtomCraft: não deu para destacar a máquina em {}", pos, e);
            return null;
        }
    }

    /** Estado do destaque (diagnóstico da vitrine do CI). */
    public static String debug(BlockPos pos) {
        Entity entity = ACTIVE.get(pos);
        if (entity == null) return "nenhum";
        ClientLevel level = Minecraft.getInstance().level;
        String state = entity instanceof Display.BlockDisplay display ? (display.blockRenderState() != null ? String.valueOf(display.blockRenderState().blockState()) : "sem estado") : "?";
        String render = entity instanceof Display display ? String.valueOf(display.renderState() != null) : "?";
        int count = 0;
        if (level != null) for (Entity e : level.entitiesForRendering()) if (e == entity) count++;
        return "id=" + entity.getId() + " no mundo=" + (level != null && level.getEntity(entity.getId()) == entity) + " renderizável=" + count
                + " removido=" + entity.isRemoved() + " brilho=" + entity.isCurrentlyGlowing() + " bloco=" + state + " renderState=" + render
                + " pos=" + entity.position() + " tickCount=" + entity.tickCount;
    }

    /** Display de bloco que sempre brilha (no cliente o brilho vem de uma flag que só o servidor liga). */
    private static final class Glowing extends Display.BlockDisplay {
        Glowing(ClientLevel level) {
            super(EntityTypes.BLOCK_DISPLAY, level);
        }

        @Override
        public boolean isCurrentlyGlowing() {
            return true;
        }
    }

    private static ListTag floats(float... values) {
        ListTag list = new ListTag();
        for (float value : values) list.add(FloatTag.valueOf(value));
        return list;
    }

    private static void remove(BlockPos pos) {
        Entity entity = ACTIVE.remove(pos);
        EXPIRES.remove(pos);
        if (entity != null) entity.discard();
    }

    private static void onTick(ClientTickEvent.Post event) {
        if (ACTIVE.isEmpty()) return;
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            ACTIVE.clear();
            EXPIRES.clear();
            return;
        }
        long now = level.getGameTime();
        for (BlockPos pos : java.util.List.copyOf(ACTIVE.keySet())) {
            Entity entity = ACTIVE.get(pos);
            if (entity.level() != level || EXPIRES.getOrDefault(pos, 0L) < now || level.getBlockState(pos).isAir()) remove(pos);
        }
    }
}
