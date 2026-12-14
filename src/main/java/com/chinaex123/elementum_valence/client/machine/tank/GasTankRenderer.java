package com.chinaex123.elementum_valence.client.machine.tank;

import com.chinaex123.elementum_core.api.gas.GasStack;
import com.chinaex123.elementum_valence.common.blockentity.machine.GasTankBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public class GasTankRenderer<T extends GasTankBlockEntity> implements BlockEntityRenderer<T, GasTankRenderState> {

    private static final Identifier GAS_TEXTURE = Identifier.fromNamespaceAndPath("elementum_core", "textures/gui/gas_texture.png");
    private static final int FRAME_COUNT = 10;
    private static final long FRAME_TIME_MS = 64L;

    @Override
    public GasTankRenderState createRenderState() {
        return new GasTankRenderState();
    }

    @Override
    public void extractRenderState(T tank, GasTankRenderState state, float partialTick,
                                   Vec3 cameraPos, ModelFeatureRenderer.@Nullable CrumblingOverlay crumblingOverlay) {
        BlockEntityRenderer.super.extractRenderState(tank, state, partialTick, cameraPos, crumblingOverlay);
        state.gas = tank.getGasForRender();
        state.capacity = tank.getGasCapacity();
    }

    @Override
    public void submit(GasTankRenderState state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.gas.isEmpty() || state.capacity <= 0) {
            return;
        }
        GasStack gas = state.gas;
        int color = 0xFF000000 | (gas.gas().getTint() & 0xFFFFFF);
        int light = 1572_8880;

        AABB box = state.box;
        float x0 = (float) box.minX;
        float x1 = (float) box.maxX;
        float z0 = (float) box.minZ;
        float z1 = (float) box.maxZ;
        float y0 = (float) box.minY;
        float y1 = (float) box.maxY;
        float ratio = Math.min(1.0F, (float) gas.amount() / (float) state.capacity);
        float filled = (y1 - y0) * ratio;
        float bottom = y0;
        float top = y0 + filled;
        if (top - bottom <= 0.0F) {
            return;
        }

        int frame = (int) ((System.currentTimeMillis() / FRAME_TIME_MS) % FRAME_COUNT);
        float vTop = (float) frame / FRAME_COUNT;
        float vBottom = (float) (frame + 1) / FRAME_COUNT;

        collector.submitCustomGeometry(pose, RenderTypes.entityTranslucent(GAS_TEXTURE),
                (matrix, vertices) -> {
                    float[][] sideUv = {{0.0F, vBottom}, {0.0F, vTop}, {1.0F, vTop}, {1.0F, vBottom}};
                    quad(vertices, matrix, color, light, sideUv, Direction.NORTH,
                            new float[][]{{x1, bottom, z0}, {x1, top, z0}, {x0, top, z0}, {x0, bottom, z0}});
                    quad(vertices, matrix, color, light, sideUv, Direction.SOUTH,
                            new float[][]{{x0, bottom, z1}, {x0, top, z1}, {x1, top, z1}, {x1, bottom, z1}});
                    quad(vertices, matrix, color, light, sideUv, Direction.WEST,
                            new float[][]{{x0, bottom, z0}, {x0, top, z0}, {x0, top, z1}, {x0, bottom, z1}});
                    quad(vertices, matrix, color, light, sideUv, Direction.EAST,
                            new float[][]{{x1, bottom, z1}, {x1, top, z1}, {x1, top, z0}, {x1, bottom, z0}});
                    float[][] topUv = {{0.0F, vTop}, {0.0F, vBottom}, {1.0F, vBottom}, {1.0F, vTop}};
                    quad(vertices, matrix, color, light, topUv, Direction.UP,
                            new float[][]{{x0, top, z0}, {x0, top, z1}, {x1, top, z1}, {x1, top, z0}});
                });
    }

    private static void quad(VertexConsumer vertices, PoseStack.Pose pose, int color, int light,
                             float[][] uvs, Direction normal, float[][] points) {
        for (int index = 0; index < 4; index++) {
            float[] point = points[index];
            float[] uv = uvs[index];
            vertices.addVertex(pose, point[0], point[1], point[2])
                    .setColor(color)
                    .setUv(uv[0], uv[1])
                    .setOverlay(OverlayTexture.NO_OVERLAY)
                    .setLight(light)
                    .setNormal(pose, normal.getStepX(), normal.getStepY(), normal.getStepZ());
        }
    }
}
