package ru.aimassistant;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class AimAssistantScreen extends Screen {

    public AimAssistantScreen() {
        super(Component.literal("Aim Assistant"));
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        int y = this.height / 2 - 35;

        addRenderableWidget(Button.builder(
                Component.literal("Автоатака: " +
                        (AimAssistantClient.isEnabled() ? "ВКЛ" : "ВЫКЛ")),
                button -> {
                    AimAssistantClient.setEnabled(!AimAssistantClient.isEnabled());
                    button.setMessage(Component.literal("Автоатака: " +
                            (AimAssistantClient.isEnabled() ? "ВКЛ" : "ВЫКЛ")));
                }).bounds(cx - 100, y, 200, 20).build());

        addRenderableWidget(Button.builder(
                Component.literal("Криты: " +
                        (AimAssistantClient.isCritsOnly() ? "ВКЛ" : "ВЫКЛ")),
                button -> {
                    AimAssistantClient.setCritsOnly(!AimAssistantClient.isCritsOnly());
                    button.setMessage(Component.literal("Криты: " +
                            (AimAssistantClient.isCritsOnly() ? "ВКЛ" : "ВЫКЛ")));
                }).bounds(cx - 100, y + 28, 200, 20).build());

        addRenderableWidget(Button.builder(
                Component.literal("Закрыть"),
                button -> onClose()
        ).bounds(cx - 100, y + 56, 200, 20).build());
    }

    @Override
    public void extractRenderState(
            GuiGraphicsExtractor graphics,
            int mouseX,
            int mouseY,
            float delta
    ) {
        extractBackground(graphics, mouseX, mouseY, delta);
        graphics.centeredText(font, title, width / 2, height / 2 - 65, 0xFFFFFF);
        super.extractRenderState(graphics, mouseX, mouseY, delta);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
