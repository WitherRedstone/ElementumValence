package com.chinaex123.elementum_valence.client.model;

import com.chinaex123.elementum_core.init.ECGas;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.TypedEntityData;
import net.neoforged.neoforge.fluids.FluidStack;
import org.joml.Vector3f;
import org.joml.Vector3fc;

import java.util.function.Consumer;

public final class TankItemModelRenderer implements SpecialModelRenderer<TankItemModelRenderer.TankData> {

    private static final Identifier GAS_TEXTURE = Identifier.fromNamespaceAndPath("elementum_core", "textures/gui/gas_texture.png");
    private final Bounds bounds;

    private TankItemModelRenderer(Bounds bounds) {
        this.bounds = bounds;
    }

    @Override
    public TankData extractArgument(ItemStack stack) {
        TypedEntityData<net.minecraft.world.level.block.entity.BlockEntityType<?>> data = stack.get(DataComponents.BLOCK_ENTITY_DATA);
        if (data == null) {
            return null;
        }
        var tag = data.getUnsafe();

        FluidStack fluid = FluidStack.OPTIONAL_CODEC
                .parse(net.minecraft.nbt.NbtOps.INSTANCE, tag.getCompoundOrEmpty("FluidOutput"))
                .result().orElse(FluidStack.EMPTY);
        if (!fluid.isEmpty()) {
            return new TankData(clamp01((float) fluid.getAmount() / 6_4000.0F), fluid, fluidTint(fluid));
        }

        String gas = tag.getStringOr("GasId", "");
        int amount = tag.getIntOr("GasAmount", 0);
        if (!gas.isEmpty() && amount > 0 && bounds == Bounds.GAS) {
            return new TankData(clamp01((float) amount / 6_4000.0F), FluidStack.EMPTY, gasTint(gas));
        }
        return null;
    }

    @Override
    public void submit(TankData data, PoseStack pose, SubmitNodeCollector collector,
                       int light, int overlay, boolean hasFoil, int seed) {
        if (data == null || data.ratio() <= 0.0F) {
            return;
        }
        if (data.fluid().isEmpty()) {
            int frame = (int) ((System.currentTimeMillis() / 64L) % 10L);
            float frameV0 = (float) frame / 10.0F;
            float frameV1 = (float) (frame + 1) / 10.0F;
            collector.submitCustomGeometry(pose, RenderTypes.entityTranslucent(GAS_TEXTURE),
                    (p, v) -> quads(v, p, data, 0.0F, 1.0F, frameV0, frameV1));
            return;
        }
        FluidModel spriteModel = Minecraft.getInstance().getModelManager().getFluidStateModelSet()
                .get(data.fluid().getFluid().defaultFluidState());
        TextureAtlasSprite sprite = spriteModel.stillMaterial().sprite();
        float vTop = sprite.getV1() - (sprite.getV1() - sprite.getV0()) * data.ratio();
        RenderType type = RenderTypes.entityTranslucent(sprite.atlasLocation());
        collector.submitCustomGeometry(pose, type,
                (p, v) -> quads(v, p, data, sprite.getU0(), sprite.getU1(), vTop, sprite.getV1()));
    }

    @Override
    public void getExtents(Consumer<Vector3fc> consumer) {
        consumer.accept(new Vector3f(bounds.x0(), bounds.y0(), bounds.z0()));
        consumer.accept(new Vector3f(bounds.x1(), bounds.y1(), bounds.z1()));
    }

    private void quads(VertexConsumer v, PoseStack.Pose p, TankData data, float u0, float u1, float v0, float v1) {
        float top = bounds.y0() + (bounds.y1() - bounds.y0()) * data.ratio();
        float x0 = bounds.x0();
        float x1 = bounds.x1();
        float z0 = bounds.z0();
        float z1 = bounds.z1();
        float y0 = bounds.y0();

        quad(v, p, data, Direction.SOUTH, new float[][]{{x0, y0, z1}, {x1, y0, z1}, {x1, top, z1}, {x0, top, z1}}, u0, v0, u1, v1);
        quad(v, p, data, Direction.NORTH, new float[][]{{x1, y0, z0}, {x0, y0, z0}, {x0, top, z0}, {x1, top, z0}}, u0, v0, u1, v1);
        quad(v, p, data, Direction.EAST, new float[][]{{x1, y0, z1}, {x1, y0, z0}, {x1, top, z0}, {x1, top, z1}}, u0, v0, u1, v1);
        quad(v, p, data, Direction.WEST, new float[][]{{x0, y0, z0}, {x0, y0, z1}, {x0, top, z1}, {x0, top, z0}}, u0, v0, u1, v1);
        quad(v, p, data, Direction.UP, new float[][]{{x0, top, z0}, {x0, top, z1}, {x1, top, z1}, {x1, top, z0}}, u0, v0, u1, v1);
    }

    private static void quad(VertexConsumer v, PoseStack.Pose p, TankData data, Direction normal,
                             float[][] positions, float u0, float v0, float u1, float v1) {
        for (int i = 0; i < 4; i++) {
            float u = (i == 0 || i == 3) ? u0 : u1;
            float w = (i < 2) ? v1 : v0;
            v.addVertex(p, positions[i][0], positions[i][1], positions[i][2])
                    .setColor(data.color())
                    .setUv(u, w)
                    .setOverlay(OverlayTexture.NO_OVERLAY)
                    .setLight(LightCoordsUtil.FULL_BRIGHT)
                    .setNormal(p, normal.getStepX(), normal.getStepY(), normal.getStepZ());
        }
    }

    private static int fluidTint(FluidStack fluid) {
        FluidModel model = Minecraft.getInstance().getModelManager()
                .getFluidStateModelSet().get(fluid.getFluid().defaultFluidState());
        return 0xFF000000 | model.tintSource().color(fluid.getFluid().defaultFluidState().createLegacyBlock());
    }

    private static int gasTint(String gasId) {
        String path = gasId.contains(":") ? gasId.substring(gasId.indexOf(':') + 1) : gasId;
        var holder = ECGas.GASES.getEntries().stream()
                .filter(entry -> entry.unwrapKey().map(key -> key.identifier().getPath()).orElse("").equals(path))
                .findFirst().orElse(null);
        return holder == null ? 0xFFFFFFFF : 0xFF000000 | holder.get().getTint();
    }

    private static float clamp01(float value) {
        return Math.clamp(value, 0.0F, 1.0F);
    }

    public record Bounds(float x0, float x1, float z0, float z1, float y0, float y1) {
        public static final Bounds FLUID = new Bounds(0.03125F, 0.96875F, 0.03125F, 0.96875F, 0.03125F, 0.96875F);
        public static final Bounds GAS = new Bounds(0.15625F, 0.84375F, 0.15625F, 0.84375F, 0.06875F, 0.80625F);
    }

    public record TankData(float ratio, FluidStack fluid, int color) {
    }

    public record Unbaked(Bounds bounds) implements SpecialModelRenderer.Unbaked<TankData> {
        public static final MapCodec<Unbaked> FLUID_CODEC = MapCodec.unit(new Unbaked(Bounds.FLUID));
        public static final MapCodec<Unbaked> GAS_CODEC = MapCodec.unit(new Unbaked(Bounds.GAS));

        @Override
        public SpecialModelRenderer<TankData> bake(SpecialModelRenderer.BakingContext context) {
            return new TankItemModelRenderer(bounds);
        }

        @Override
        public MapCodec<? extends SpecialModelRenderer.Unbaked<TankData>> type() {
            return bounds == Bounds.GAS ? GAS_CODEC : FLUID_CODEC;
        }
    }
}
