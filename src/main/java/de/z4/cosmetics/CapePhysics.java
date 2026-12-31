package de.z4.cosmetics;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;

/** Das Cape ist eine Kette aus Segmenten: Schwerkraft zieht sie nach unten, Fahrtwind nach hinten. */
public final class CapePhysics {
    public static final int SEGMENTS = 8;

    private static final float[] angle = new float[SEGMENTS];
    private static final float[] previous = new float[SEGMENTS];
    private static final float[] velocity = new float[SEGMENTS];

    private static ClientPlayerEntity lastPlayer;
    private static double lastX, lastY, lastZ;
    private static int ticks;

    public static void tick(MinecraftClient client) {
        ClientPlayerEntity player = client.player;
        if (player == null || client.isPaused()) return;

        if (player != lastPlayer) {
            lastPlayer = player;
            lastX = player.getX();
            lastY = player.getY();
            lastZ = player.getZ();
        }

        double dx = player.getX() - lastX;
        double dy = player.getY() - lastY;
        double dz = player.getZ() - lastZ;
        lastX = player.getX();
        lastY = player.getY();
        lastZ = player.getZ();
        ticks++;

        double yaw = Math.toRadians(player.bodyYaw);
        float forward = (float) (dx * -Math.sin(yaw) + dz * Math.cos(yaw));
        forward = Math.max(0f, Math.min(forward, 0.5f));
        float falling = (float) Math.max(0, Math.min(-dy * 1.5, 1.2));

        float wind = 0.06f + forward * 3.5f + falling;

        for (int i = 0; i < SEGMENTS; i++) {
            previous[i] = angle[i];
            float wave = (float) Math.sin(ticks * 0.6 - i * 0.8) * forward * 0.5f;
            float target = (i == 0 ? wind : angle[i - 1] * 0.5f + wind * 0.5f) + wave;
            velocity[i] += (target - angle[i]) * 0.22f;
            velocity[i] *= 0.68f;
            // nie nach vorne, damit das Cape nicht im Körper verschwindet
            angle[i] = Math.max(0.03f, Math.min(angle[i] + velocity[i], 2.2f));
        }
    }

    public static float angle(int i, float tickDelta) {
        return previous[i] + (angle[i] - previous[i]) * tickDelta;
    }
}
