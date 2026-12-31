package de.z4.cosmetics;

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
import net.minecraft.item.Items;
import net.minecraft.util.Identifier;

public class CosmeticsRenderer extends FeatureRenderer<PlayerEntityRenderState, PlayerEntityModel> {
    private static final Identifier WING = Identifier.of(Z4Client.MOD_ID, "textures/wing.png");
    private static final Identifier SMALL_WING = Identifier.of(Z4Client.MOD_ID, "textures/wing_small.png");
    private static final Identifier CAPE = Identifier.of(Z4Client.MOD_ID, "textures/cape.png");

    // Flatter-Tempo: immer gleich, egal ob du stehst oder läufst
    private static final float FLAP_SPEED = 0.25f;
    private static final float FLAP_STRENGTH = 0.35f;

    public CosmeticsRenderer(FeatureRendererContext<PlayerEntityRenderState, PlayerEntityModel> context) {
        super(context);
    }

    @Override
    public void render(MatrixStack matrices, OrderedRenderCommandQueue queue, int light,
                       PlayerEntityRenderState state, float limbAngle, float limbDistance) {
        MinecraftClient client = MinecraftClient.getInstance();
        // nur beim eigenen Spieler
        if (client.player == null || state.id != client.player.getId() || state.invisible) return;

        matrices.push();
        getContextModel().body.applyTransform(matrices);

        if (Config.wings) {
            float flap = 0.45f + (float) Math.sin(state.age * FLAP_SPEED) * FLAP_STRENGTH;
            queue.submitCustom(matrices, RenderLayers.entityTranslucent(WING), (entry, vertices) -> {
                // große Flügel: Breite, oben, unten
                wing(entry, vertices, light, 1f, flap, 0.85f, -0.75f, 0.65f);
                wing(entry, vertices, light, -1f, flap, 0.85f, -0.75f, 0.65f);
            });
            queue.submitCustom(matrices, RenderLayers.entityTranslucent(SMALL_WING), (entry, vertices) -> {
                wing(entry, vertices, light, 1f, flap, 0.75f, 0.6f, 1.06f);
                wing(entry, vertices, light, -1f, flap, 0.75f, 0.6f, 1.06f);
            });
        }

        if (Config.cape && !state.equippedChestStack.isOf(Items.ELYTRA)) {
            float tickDelta = state.age - (float) Math.floor(state.age);
            queue.submitCustom(matrices, RenderLayers.entityCutoutNoCull(CAPE),
                    (entry, vertices) -> cape(entry, vertices, light, tickDelta));
        }

        matrices.pop();
    }

    private static void wing(MatrixStack.Entry entry, VertexConsumer vertices, int light, float side, float flap,
                             float width, float top, float bottom) {
        float rootX = side * 0.08f;
        float rootZ = 0.22f;
        float tipX = rootX + side * (float) Math.cos(flap) * width;
        float tipZ = rootZ + (float) Math.sin(flap) * width;

        vertex(entry, vertices, light, rootX, top, rootZ, 0, 0);
        vertex(entry, vertices, light, rootX, bottom, rootZ, 0, 1);
        vertex(entry, vertices, light, tipX, bottom, tipZ, 1, 1);
        vertex(entry, vertices, light, tipX, top, tipZ, 1, 0);
    }

    private static void cape(MatrixStack.Entry entry, VertexConsumer vertices, int light, float tickDelta) {
        int n = CapePhysics.SEGMENTS;
        float half = 0.25f;
        float thick = 1f / 16f; // 1 Minecraft-Pixel
        float length = 0.98f / n;

        // Gelenkpunkte: innen (am Rücken) und außen
        float[] y = new float[n + 1], z = new float[n + 1], oy = new float[n + 1], oz = new float[n + 1];
        y[0] = 0f;
        z[0] = 0.14f;
        for (int i = 0; i <= n; i++) {
            float angle = CapePhysics.angle(Math.min(i, n - 1), tickDelta);
            oy[i] = y[i] - (float) Math.sin(angle) * thick;
            oz[i] = z[i] + (float) Math.cos(angle) * thick;
            if (i < n) {
                y[i + 1] = y[i] + (float) Math.cos(angle) * length;
                z[i + 1] = z[i] + (float) Math.sin(angle) * length;
            }
        }

        for (int i = 0; i < n; i++) {
            float v0 = (float) i / n;
            float v1 = (float) (i + 1) / n;
            // außen
            quad(entry, vertices, light,
                    -half, oy[i], oz[i], 1, v0, -half, oy[i + 1], oz[i + 1], 1, v1,
                    half, oy[i + 1], oz[i + 1], 0, v1, half, oy[i], oz[i], 0, v0);
            // innen
            quad(entry, vertices, light,
                    -half, y[i], z[i], 0, v0, -half, y[i + 1], z[i + 1], 0, v1,
                    half, y[i + 1], z[i + 1], 1, v1, half, y[i], z[i], 1, v0);
            // linke und rechte Kante
            for (float x : new float[]{-half, half}) {
                quad(entry, vertices, light,
                        x, y[i], z[i], 0, v0, x, y[i + 1], z[i + 1], 0, v1,
                        x, oy[i + 1], oz[i + 1], 0.06f, v1, x, oy[i], oz[i], 0.06f, v0);
            }
        }
        // obere und untere Kante
        for (int i : new int[]{0, n}) {
            float v = i == 0 ? 0f : 0.97f;
            quad(entry, vertices, light,
                    -half, y[i], z[i], 0, v, -half, oy[i], oz[i], 0, v + 0.03f,
                    half, oy[i], oz[i], 1, v + 0.03f, half, y[i], z[i], 1, v);
        }
    }

    private static void quad(MatrixStack.Entry entry, VertexConsumer vertices, int light,
                             float x1, float y1, float z1, float u1, float v1,
                             float x2, float y2, float z2, float u2, float v2,
                             float x3, float y3, float z3, float u3, float v3,
                             float x4, float y4, float z4, float u4, float v4) {
        vertex(entry, vertices, light, x1, y1, z1, u1, v1);
        vertex(entry, vertices, light, x2, y2, z2, u2, v2);
        vertex(entry, vertices, light, x3, y3, z3, u3, v3);
        vertex(entry, vertices, light, x4, y4, z4, u4, v4);
    }

    private static void vertex(MatrixStack.Entry entry, VertexConsumer vertices, int light,
                               float x, float y, float z, float u, float v) {
        vertices.vertex(entry, x, y, z)
                .color(0xFFFFFFFF)
                .texture(u, v)
                .overlay(OverlayTexture.DEFAULT_UV)
                .light(light)
                .normal(entry, 0f, 0f, 1f);
    }
}
