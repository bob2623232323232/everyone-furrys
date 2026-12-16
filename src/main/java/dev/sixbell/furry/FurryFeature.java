package dev.sixbell.furry;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;
import java.util.List;

public class FurryFeature extends FeatureRenderer<PlayerEntityRenderState, PlayerEntityModel> {
    private static final Identifier WHITE = Identifier.of("furry", "textures/white.png");

    public FurryFeature(FeatureRendererContext<PlayerEntityRenderState, PlayerEntityModel> context) {
        super(context);
    }

    @Override
    public void render(MatrixStack matrices, OrderedRenderCommandQueue queue, int light,
                       PlayerEntityRenderState state, float limbAngle, float limbDistance) {
        if (state.invisible || MinecraftClient.getInstance().world == null) return;
        Entity entity = MinecraftClient.getInstance().world.getEntityById(state.id);
        if (entity == null) return;
        Look look = FurryClient.lookFor(entity.getUuid());

        // Ears follow the head.
        matrices.push();
        getContextModel().head.applyTransform(matrices);
        matrices.translate(0f, -8f / 16f, 0f);
        for (int side : new int[]{1, -1}) {
            draw(matrices, queue, light, look, look.ear(), look.earScale, side);
        }
        matrices.pop();

        // Tail follows the body.
        matrices.push();
        getContextModel().body.applyTransform(matrices);
        matrices.translate(0f, 10f / 16f, 2f / 16f);
        if (look.wag) {
            float swing = (float) Math.sin(state.age * 0.15f) * 0.3f;
            matrices.multiply(RotationAxis.POSITIVE_Y.rotation(swing));
        }
        draw(matrices, queue, light, look, look.tailShape(), look.tailScale, 1);
        matrices.pop();
    }

    private void draw(MatrixStack matrices, OrderedRenderCommandQueue queue, int light,
                      Look look, List<Look.Box> boxes, float scale, int side) {
        if (boxes.isEmpty()) return;
        queue.submitCustom(matrices, RenderLayers.entityCutoutNoCull(WHITE), (entry, buffer) -> {
            float s = scale / 16f;
            for (Look.Box b : boxes) {
                int color = 0xFF000000 | (b.accent ? look.accent : look.main);
                float x1 = side * b.x * s, x2 = side * (b.x + b.w) * s;
                // Model space has y pointing down.
                float y1 = -(b.y + b.h) * s, y2 = -b.y * s;
                float z1 = b.z * s, z2 = (b.z + b.d) * s;
                float[][] c = {
                    {x1, y1, z1}, {x2, y1, z1}, {x2, y2, z1}, {x1, y2, z1},
                    {x1, y1, z2}, {x2, y1, z2}, {x2, y2, z2}, {x1, y2, z2}
                };
                quad(buffer, entry, c, color, light, 0, 1, 2, 3, 0, 0, -1);
                quad(buffer, entry, c, color, light, 5, 4, 7, 6, 0, 0, 1);
                quad(buffer, entry, c, color, light, 4, 0, 3, 7, -side, 0, 0);
                quad(buffer, entry, c, color, light, 1, 5, 6, 2, side, 0, 0);
                quad(buffer, entry, c, color, light, 4, 5, 1, 0, 0, -1, 0);
                quad(buffer, entry, c, color, light, 3, 2, 6, 7, 0, 1, 0);
            }
        });
    }

    private static void quad(VertexConsumer buffer, MatrixStack.Entry entry, float[][] c, int color, int light,
                             int a, int b, int d, int e, float nx, float ny, float nz) {
        for (int i : new int[]{a, b, d, e}) {
            buffer.vertex(entry, c[i][0], c[i][1], c[i][2])
                    .color(color)
                    .texture(0f, 0f)
                    .overlay(OverlayTexture.DEFAULT_UV)
                    .light(light)
                    .normal(entry, nx, ny, nz);
        }
    }
}
