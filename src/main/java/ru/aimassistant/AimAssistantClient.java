package ru.aimassistant;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.KeyMapping;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.InteractionHand;

public final class AimAssistantClient implements ClientModInitializer {
    private static KeyMapping menuKey;
    private static boolean enabled = false;
    private static boolean critsOnly = false;
    private static int tickDelay = 0;

    @Override
    public void onInitializeClient() {
        menuKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.aim_assistant.menu",
                InputConstants.Type.KEYBOARD,
                InputConstants.KEY_RSHIFT,
                KeyMapping.Category.MISC
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menuKey.consumeClick()) {
                if (client.gui.screen() == null) {
                    client.gui.setScreen(new AimAssistantScreen());
                }
            }

            if (!enabled || client.player == null || client.level == null
                    || client.gameMode == null || client.gui.screen() != null) {
                return;
            }

            if (tickDelay > 0) {
                tickDelay--;
                return;
            }

            if (!(client.crosshairPickEntity instanceof LivingEntity target)
                    || !target.isAlive()) {
                return;
            }

            if (!client.player.hasLineOfSight(target)) return;
            if (client.player.distanceToSqr(target) > 16.0) return;

            if (critsOnly && (client.player.onGround()
                    || client.player.getDeltaMovement().y >= 0.0
                    || client.player.onClimbable()
                    || client.player.isInWater()
                    || client.player.isPassenger())) {
                return;
            }

            if (client.player.getAttackStrengthScale(0.0F) >= 1.0F) {
                client.gameMode.attack(client.player, target);
                client.player.swing(
        InteractionHand.MAIN_HAND,
        SwingAnimation.DEFAULT,
        true
);
                tickDelay = 2;
            }
        });
    }

    public static boolean isEnabled() {
        return enabled;
    }

    public static void setEnabled(boolean value) {
        enabled = value;
    }

    public static boolean isCritsOnly() {
        return critsOnly;
    }

    public static void setCritsOnly(boolean value) {
        critsOnly = value;
    }
}
