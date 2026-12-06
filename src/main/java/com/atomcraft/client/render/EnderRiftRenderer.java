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

    @Override
    public void submit(EndPortalRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        Direction.Axis axis = state.blockState.hasProperty(EnderRiftBlock.AXIS) ? state.blockState.getValue(EnderRiftBlock.AXIS) : Direction.Axis.Y;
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
