package com.atomcraft.client.render;

import com.atomcraft.AtomCraft;
import com.atomcraft.block.MachineBlock;
import com.atomcraft.restoration.RestorationPodBlock;
import com.atomcraft.restoration.RestorationPodBlockEntity;
import com.atomcraft.storage.NetworkNode;
import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.model.DefaultedBlockGeoModel;
import com.geckolib.renderer.GeoBlockRenderer;
import com.geckolib.renderer.base.BoneSnapshots;
import com.geckolib.renderer.base.GeoRenderState;
import com.geckolib.renderer.base.RenderPassInfo;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.AABB;
import org.jspecify.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

/**
 * Cápsula de Restauração (GeckoLib, 3×3×3). Arquivos: {@code geckolib/models/block/restoration_pod.geo.json},
 * {@code geckolib/animations/block/restoration_pod.animation.json} e {@code textures/block/restoration_pod.png}.
 * A origem do modelo (0, 0, 0) é o centro da base do bloco do meio. Os soquetes (socket_W/E/S) só aparecem com um
 * cabo ligado neles.
 */
public class RestorationPodRenderer<R extends BlockEntityRenderState & GeoRenderState> extends GeoBlockRenderer<RestorationPodBlockEntity, R> {

    private static final Map<String, DataTicket<Boolean>> SOCKET_TICKETS = new HashMap<>();

    static {
        for (RestorationPodBlock.Socket socket : RestorationPodBlock.SOCKETS) {
            SOCKET_TICKETS.put(socket.bone(), DataTicket.create("atomcraft_" + socket.bone().toLowerCase(), Boolean.class));
        }
    }

    public RestorationPodRenderer(BlockEntityRendererProvider.Context context) {
        super(context, new DefaultedBlockGeoModel<>(AtomCraft.id("restoration_pod")));
    }

    /** Translúcido, para o vidro da textura aparecer como no Blockbench. */
    @Override
    public @Nullable RenderType getRenderType(R renderState, Identifier texture) {
        return RenderTypes.entityTranslucent(texture);
    }

    /** Guarda no estado de renderização quais soquetes têm cabo ligado. */
    @Override
    public void addRenderData(RestorationPodBlockEntity pod, @Nullable Void relatedObject, R renderState, float partialTick) {
        super.addRenderData(pod, relatedObject, renderState, partialTick);
        if (pod.getLevel() == null) return;
        Direction facing = pod.getBlockState().getValue(MachineBlock.FACING);
        for (RestorationPodBlock.Socket socket : RestorationPodBlock.SOCKETS) {
            Direction side = socket.side(facing);
            BlockPos outside = pod.getBlockPos().offset(socket.dx(facing), 0, socket.dz(facing)).relative(side);
            boolean connected = NetworkNode.connects(pod.getLevel().getBlockState(outside), side.getOpposite());
            renderState.addGeckolibData(SOCKET_TICKETS.get(socket.bone()), connected);
        }
    }

    /** Esconde os soquetes sem cabo. */
    @Override
    public void adjustModelBonesForRender(RenderPassInfo<R> renderPassInfo, BoneSnapshots snapshots) {
        super.adjustModelBonesForRender(renderPassInfo, snapshots);
        for (Map.Entry<String, DataTicket<Boolean>> entry : SOCKET_TICKETS.entrySet()) {
            if (!renderPassInfo.getOrDefaultGeckolibData(entry.getValue(), false)) {
                snapshots.ifPresent(entry.getKey(), bone -> bone.skipRender(true).skipChildrenRender(true));
            }
        }
    }

    /** O modelo ocupa 3×3×3: não pode sumir quando só uma parte está na tela. */
    @Override
    public AABB getRenderBoundingBox(RestorationPodBlockEntity blockEntity) {
        return new AABB(blockEntity.getBlockPos()).inflate(1.25, 0, 1.25).expandTowards(0, 2.25, 0);
    }
}
