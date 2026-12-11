package com.atomcraft.compat;

import com.atomcraft.client.render.GeoArmors;
import com.atomcraft.equipment.ModEquipment;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.client.ICurioRenderer;

/** Curios no cliente (só carregada com o Curios instalado): desenha o Jetpack (costas) e os Óculos Analisadores (cabeça). */
public final class CuriosClient {

    private CuriosClient() {}

    public static void register() {
        ICurioRenderer.register(ModEquipment.JETPACK.get(), () -> new GeoCurioRenderer("hydrogen_jetpack", EquipmentSlot.CHEST));
        ICurioRenderer.register(ModEquipment.ANALYZER_GLASSES.get(), () -> new GeoCurioRenderer("analyzer_glasses", EquipmentSlot.HEAD));
    }

    /** Usa o mesmo modelo GeckoLib do item vestido no slot de armadura, posado pelo modelo do jogador. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    static final class GeoCurioRenderer implements ICurioRenderer {
        private final String modelName;
        private final EquipmentSlot slot;
        private GeoArmors.Renderer renderer;

        GeoCurioRenderer(String model, EquipmentSlot slot) {
            this.modelName = model;
            this.slot = slot;
        }
        private static java.lang.reflect.Field levelRenderState;

        /** Estado da câmera do quadro atual (campo interno do LevelRenderer, o mesmo que o GeckoLib usa). */
        private static net.minecraft.client.renderer.state.level.@org.jspecify.annotations.Nullable CameraRenderState camera() {
            try {
                if (levelRenderState == null) {
                    levelRenderState = net.minecraft.client.renderer.LevelRenderer.class.getDeclaredField("levelRenderState");
                    levelRenderState.setAccessible(true);
                }
                Object state = levelRenderState.get(Minecraft.getInstance().levelRenderer);
                return (net.minecraft.client.renderer.state.level.CameraRenderState) state.getClass().getField("cameraRenderState").get(state);
            } catch (ReflectiveOperationException | RuntimeException e) {
                return null;
            }
        }

        @Override
        public <S extends LivingEntityRenderState, M extends EntityModel<? super S>> void render(ItemStack stack, SlotContext slotContext,
                PoseStack poseStack, SubmitNodeCollector collector, int light, S renderState, RenderLayerParent<S, M> parent,
                EntityRendererProvider.Context context, float yRot, float xRot) {
            if (!(stack.getItem() instanceof com.geckolib.animatable.GeoItem item) || !(parent.getModel() instanceof HumanoidModel<?> model)) return;
            // O mesmo item vestido no slot de armadura já é desenhado pela armadura
            if (slotContext.entity().getItemBySlot(slot).is(stack.getItem())) return;
            if (renderer == null) renderer = new GeoArmors.Renderer(modelName);
            float partialTick = Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false);
            var camera = camera();
            if (camera == null) return;
            // Estado de render novo e completo do mesmo tipo do jogador (o modelo do jogador exige o tipo certo)
            var entity = slotContext.entity();
            Object geoState = ((net.minecraft.client.renderer.entity.EntityRenderer) Minecraft.getInstance().getEntityRenderDispatcher()
                    .getRenderer(entity)).createRenderState(entity, partialTick);
            if (!(geoState instanceof HumanoidRenderState humanoid)) return;
            humanoid.lightCoords = light;
            renderer.fillRenderState(item, new com.geckolib.renderer.GeoArmorRenderer.RenderData(stack, slot,
                    slotContext.entity(), model), (com.geckolib.renderer.base.GeoRenderState) geoState, partialTick);
            renderer.performRenderPass((com.geckolib.renderer.base.GeoRenderState) geoState, poseStack, collector, camera);
        }
    }
}
