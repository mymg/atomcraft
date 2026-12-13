package com.atomcraft.client.render;

import com.atomcraft.teleport.TeleporterBlockEntity;
import com.geckolib.renderer.base.GeoRenderState;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;

/** Teleporter animado (GeckoLib): {@code geckolib/models/block/teleporter.geo.json}, animação "idle", {@code textures/block/teleporter.png}. */
public class TeleporterRenderer<R extends BlockEntityRenderState & GeoRenderState> extends TallMachineRenderer<TeleporterBlockEntity, R> {

    public TeleporterRenderer(BlockEntityRendererProvider.Context context) {
        super(context, "teleporter");
    }
}
