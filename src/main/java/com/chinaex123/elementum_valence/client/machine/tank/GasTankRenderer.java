package com.chinaex123.elementum_valence.client.machine.tank;

import com.chinaex123.elementum_valence.blockentity.machine.GasTankBlockEntity;
import com.chinaex123.elementum_core.api.gas.GasStack;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public class GasTankRenderer<T extends GasTankBlockEntity> implements BlockEntityRenderer<T, GasTankRenderState> {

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
        FluidModel model = Minecraft.getInstance().getModelManager().getFluidStateModelSet()
                .get(Fluids.WATER.defaultFluidState());
        TextureAtlasSprite sprite = model.stillMaterial().sprite();
        int color = 0xFF000000 | (gas.gas().getTint() & 0xFFFFFF);
        int light = 15728880;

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
        float heightSpan = Math.max(1.0E-4F, y1 - y0);
        float vBottom = sprite.getV(1.0F - (bottom - y0) / heightSpan);
        float vTop = sprite.getV(1.0F - (top - y0) / heightSpan);

        collector.submitCustomGeometry(pose, RenderTypes.entityTranslucent(sprite.atlasLocation()),
                (matrix, vertices) -> {
                    float su0 = sprite.getU(0.0F);
                    float su1 = sprite.getU(1.0F);
                    float sv0 = sprite.getV(0.0F);
                    float sv1 = sprite.getV(1.0F);
                    float[][] sideUv = {{su0, vBottom}, {su0, vTop}, {su1, vTop}, {su1, vBottom}};
                    quad(vertices, matrix, color, light, sideUv, Direction.NORTH,
                            new float[][]{{x1, bottom, z0}, {x1, top, z0}, {x0, top, z0}, {x0, bottom, z0}});
                    quad(vertices, matrix, color, light, sideUv, Direction.SOUTH,
                            new float[][]{{x0, bottom, z1}, {x0, top, z1}, {x1, top, z1}, {x1, bottom, z1}});
                    quad(vertices, matrix, color, light, sideUv, Direction.WEST,
                            new float[][]{{x0, bottom, z0}, {x0, top, z0}, {x0, top, z1}, {x0, bottom, z1}});
                    quad(vertices, matrix, color, light, sideUv, Direction.EAST,
                            new float[][]{{x1, bottom, z1}, {x1, top, z1}, {x1, top, z0}, {x1, bottom, z0}});
                    float[][] topUv = {{su0, sv0}, {su0, sv1}, {su1, sv1}, {su1, sv0}};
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
