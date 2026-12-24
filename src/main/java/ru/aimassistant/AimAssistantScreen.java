package ru.aimassistant;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public final class AimAssistantScreen extends Screen {
    public AimAssistantScreen() {
        super(Text.literal("Aim Assistant"));
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        int y = this.height / 2 - 35;

        addDrawableChild(ButtonWidget.builder(
                Text.literal("Автоатака: " + (AimAssistantClient.isEnabled() ? "ВКЛ" : "ВЫКЛ")),
                button -> {
                    AimAssistantClient.setEnabled(!AimAssistantClient.isEnabled());
                    button.setMessage(Text.literal("Автоатака: " +
                            (AimAssistantClient.isEnabled() ? "ВКЛ" : "ВЫКЛ")));
                }).dimensions(cx - 100, y, 200, 20).build());

        addDrawableChild(ButtonWidget.builder(
                Text.literal("Криты: " + (AimAssistantClient.isCritsOnly() ? "ВКЛ" : "ВЫКЛ")),
                button -> {
                    AimAssistantClient.setCritsOnly(!AimAssistantClient.isCritsOnly());
                    button.setMessage(Text.literal("Криты: " +
                            (AimAssistantClient.isCritsOnly() ? "ВКЛ" : "ВЫКЛ")));
                }).dimensions(cx - 100, y + 28, 200, 20).build());

        addDrawableChild(ButtonWidget.builder(
                Text.literal("Закрыть"),
                button -> close()).dimensions(cx - 100, y + 56, 200, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, height / 2 - 65, 0xFFFFFF);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
