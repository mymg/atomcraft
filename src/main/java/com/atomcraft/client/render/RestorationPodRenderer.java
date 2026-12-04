package com.atomcraft.client.render;

import com.atomcraft.AtomCraft;
import com.atomcraft.restoration.RestorationPodBlockEntity;
import com.geckolib.model.DefaultedBlockGeoModel;
import com.geckolib.renderer.GeoBlockRenderer;
import com.geckolib.renderer.base.GeoRenderState;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.AABB;
import org.jspecify.annotations.Nullable;

/**
 * Cápsula de Restauração (GeckoLib, 3×3×3). Arquivos: {@code geckolib/models/block/restoration_pod.geo.json},
 * {@code geckolib/animations/block/restoration_pod.animation.json} (animação "idle") e
 * {@code textures/block/restoration_pod.png}. A origem do modelo (0, 0, 0) é o centro da base do bloco do meio.
 */
public class RestorationPodRenderer<R extends BlockEntityRenderState & GeoRenderState> extends GeoBlockRenderer<RestorationPodBlockEntity, R> {

    public RestorationPodRenderer(BlockEntityRendererProvider.Context context) {
        super(context, new DefaultedBlockGeoModel<>(AtomCraft.id("restoration_pod")));
    }

    /** Translúcido, para o vidro da textura aparecer como no Blockbench. */
    @Override
    public @Nullable RenderType getRenderType(R renderState, Identifier texture) {
        return RenderTypes.entityTranslucent(texture);
    }

    /** O modelo ocupa 3×3×3: não pode sumir quando só uma parte está na tela. */
    @Override
    public AABB getRenderBoundingBox(RestorationPodBlockEntity blockEntity) {
        return new AABB(blockEntity.getBlockPos()).inflate(1.25, 0, 1.25).expandTowards(0, 2.25, 0);
    }
}
