package de.z4.cosmetics;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.ResourcePackActivationType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.util.InputUtil;
import net.minecraft.resource.ResourcePackManager;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;

public class Z4Client implements ClientModInitializer {
    public static final String MOD_ID = "z4cosmetics";

    @Override
    public void onInitializeClient() {
        Config.load();

        KeyBinding menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.z4cosmetics.menu",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_F12,
                KeyBinding.Category.create(Identifier.of(MOD_ID, "main"))));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            CapePhysics.tick(client);
            while (menuKey.wasPressed()) {
                if (client.currentScreen == null) client.setScreen(new CosmeticsScreen());
            }
        });

        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((type, renderer, helper, context) -> {
            if (renderer instanceof PlayerEntityRenderer<?> playerRenderer) {
                helper.register(new CosmeticsRenderer(playerRenderer));
            }
        });

        ResourceManagerHelper.registerBuiltinResourcePack(
                Identifier.of(MOD_ID, "shield"),
                FabricLoader.getInstance().getModContainer(MOD_ID).orElseThrow(),
                Text.literal("Z4 Schild"),
                ResourcePackActivationType.DEFAULT_ENABLED);

        ClientLifecycleEvents.CLIENT_STARTED.register(Z4Client::applyShield);
    }

    /** Schaltet das eingebaute Resource Pack mit der Schild-Textur an oder aus. */
    public static void applyShield(MinecraftClient client) {
        ResourcePackManager manager = client.getResourcePackManager();
        for (String id : new ArrayList<>(manager.getIds())) {
            if (!id.contains(MOD_ID) || !id.contains("shield")) continue;
            boolean enabled = manager.getEnabledIds().contains(id);
            if (enabled == Config.shield) return;
            if (Config.shield) manager.enable(id);
            else manager.disable(id);
            client.reloadResources();
            return;
        }
    }
}
