package de.z4.cosmetics;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.function.BooleanSupplier;

public class CosmeticsScreen extends Screen {
    public CosmeticsScreen() {
        super(Text.literal("Z4 Cosmetics"));
    }

    @Override
    protected void init() {
        int x = width / 2 - 100;
        int y = height / 2 - 50;

        toggle(x, y, "Flügel", () -> Config.wings, () -> Config.wings = !Config.wings);
        toggle(x, y + 24, "Cape", () -> Config.cape, () -> Config.cape = !Config.cape);
        toggle(x, y + 48, "Schild", () -> Config.shield, () -> {
            Config.shield = !Config.shield;
            Z4Client.applyShield(client);
        });

        addDrawableChild(ButtonWidget.builder(Text.literal("Fertig"), b -> close())
                .dimensions(x, y + 84, 200, 20).build());
    }

    private void toggle(int x, int y, String name, BooleanSupplier value, Runnable flip) {
        addDrawableChild(ButtonWidget.builder(label(name, value.getAsBoolean()), button -> {
            flip.run();
            Config.save();
            button.setMessage(label(name, value.getAsBoolean()));
        }).dimensions(x, y, 200, 20).build());
    }

    private static Text label(String name, boolean on) {
        return Text.literal(name + ": " + (on ? "§aAN" : "§cAUS"));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, height / 2 - 70, 0xFFFFFFFF);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
