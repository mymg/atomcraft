package com.atomcraft.client.render;

import com.atomcraft.endportal.EnderRiftBlock;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.TheEndPortalRenderer;
import net.minecraft.client.renderer.blockentity.state.EndPortalRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.Direction;

/**
 * Fenda do Fim: o mesmo desenho do portal do Fim (uma placa deitada), girado para ficar em pé quando o eixo da
 * fenda é X ou Z.
 */
public class EnderRiftRenderer extends TheEndPortalRenderer {

    /** Estado com o eixo da fenda. */
    public static class RiftState extends EndPortalRenderState {
        public Direction.Axis axis = Direction.Axis.Y;
    }

    @Override
    public EndPortalRenderState createRenderState() {
        return new RiftState();
    }

    @Override
    public void extractRenderState(net.minecraft.world.level.block.entity.TheEndPortalBlockEntity blockEntity, EndPortalRenderState state,
                                   float partialTick, net.minecraft.world.phys.Vec3 cameraPos,
                                   net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay breakProgress) {
        super.extractRenderState(blockEntity, state, partialTick, cameraPos, breakProgress);
        if (state instanceof RiftState rift && blockEntity.getBlockState().hasProperty(EnderRiftBlock.AXIS)) {
            rift.axis = blockEntity.getBlockState().getValue(EnderRiftBlock.AXIS);
        }
    }

    @Override
    public void submit(EndPortalRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        Direction.Axis axis = state instanceof RiftState rift ? rift.axis : Direction.Axis.Y;
        poseStack.pushPose();
        if (axis != Direction.Axis.Y) {
            poseStack.translate(0.5, 0.5, 0.5);
            poseStack.mulPose(axis == Direction.Axis.Z ? Axis.XP.rotationDegrees(90) : Axis.ZP.rotationDegrees(90));
            poseStack.translate(-0.5, -0.5, -0.5);
        }
        // a placa do portal original fica entre 6 e 12 px; centraliza no bloco
        poseStack.translate(0, -1 / 16f, 0);
        super.submit(state, poseStack, collector, camera);
        poseStack.popPose();
    }
}
