package ru.aimassistant;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public final class AimAssistantClient implements ClientModInitializer {
    private static KeyBinding menuKey;
    private static boolean enabled = false;
    private static boolean critsOnly = false;
    private static int tickDelay = 0;

    @Override
    public void onInitializeClient() {
        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.aim_assistant.menu",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "category.aim_assistant"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menuKey.wasPressed()) {
                if (client.currentScreen == null) {
                    client.setScreen(new AimAssistantScreen());
                }
            }

            if (!enabled || client.player == null || client.world == null
                    || client.interactionManager == null || client.currentScreen != null) {
                return;
            }

            if (tickDelay > 0) {
                tickDelay--;
                return;
            }

            Entity target = client.targetedEntity;
            if (!(target instanceof LivingEntity living) || !living.isAlive()) return;
            if (!(target instanceof PlayerEntity) && !living.isMobOrPlayer()) return;
            if (!client.player.canSee(target)) return;
            if (client.player.squaredDistanceTo(target) > 16.0) return;

            // Optional critical-only mode: only attack while falling and not on the ground.
            if (critsOnly && (client.player.isOnGround()
                    || client.player.getVelocity().y >= 0.0
                    || client.player.isClimbing()
                    || client.player.isTouchingWater()
                    || client.player.hasVehicle())) {
                return;
            }

            if (client.player.getAttackCooldownProgress(0.0F) >= 1.0F) {
                client.interactionManager.attackEntity(client.player, target);
                client.player.swingHand(net.minecraft.util.Hand.MAIN_HAND);
                tickDelay = 2;
            }
        });
    }

    static boolean isEnabled() { return enabled; }
    static void setEnabled(boolean value) { enabled = value; }
    static boolean isCritsOnly() { return critsOnly; }
    static void setCritsOnly(boolean value) { critsOnly = value; }
}
