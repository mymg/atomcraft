package com.atomcraft.client.render;

import com.atomcraft.organic.OrganicReconstructorBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

/** Holograma da área de spawn do Reconstrutor Orgânico (contorno da área e de cada bloco dela, pulsando). */
public class OrganicReconstructorRenderer implements BlockEntityRenderer<OrganicReconstructorBlockEntity, OrganicReconstructorRenderer.State> {

    public static class State extends BlockEntityRenderState {
        public @Nullable VoxelShape area;
        public @Nullable VoxelShape cells;
        public float pulse;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(OrganicReconstructorBlockEntity machine, State state, float partialTick, Vec3 cameraPos,
                                   ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(machine, state, partialTick, cameraPos, breakProgress);
        if (!machine.hologram()) {
            state.area = state.cells = null;
            return;
        }
        AABB box = machine.areaBox().move(-machine.getBlockPos().getX(), -machine.getBlockPos().getY(), -machine.getBlockPos().getZ());
        state.area = Shapes.create(box);
        VoxelShape cells = Shapes.empty();
        // Grade dos blocos da área (só no chão dela, para não poluir)
        for (int x = (int) box.minX; x < box.maxX; x++) {
            for (int z = (int) box.minZ; z < box.maxZ; z++) {
                cells = Shapes.or(cells, Shapes.box(x + 0.1, box.minY, z + 0.1, x + 0.9, box.minY + 0.02, z + 0.9));
            }
        }
        state.cells = cells;
        long time = machine.getLevel() == null ? 0 : machine.getLevel().getGameTime();
        state.pulse = 0.5f + 0.5f * (float) Math.sin((time + partialTick) * 0.15);
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.area == null) return;
        int alpha = 0x90 + (int) (state.pulse * 0x6F);
        collector.submitShapeOutline(poseStack, state.area, RenderTypes.LINES, (alpha << 24) | 0x5FE8FF, 2.5f, false);
        if (state.cells != null) collector.submitShapeOutline(poseStack, state.cells, RenderTypes.LINES, 0x805FE8FF, 1.0f, false);
    }

    @Override
    public boolean shouldRenderOffScreen() {
        return true;
    }

    @Override
    public AABB getRenderBoundingBox(OrganicReconstructorBlockEntity machine) {
        return machine.areaBox().minmax(new AABB(machine.getBlockPos()));
    }
}
