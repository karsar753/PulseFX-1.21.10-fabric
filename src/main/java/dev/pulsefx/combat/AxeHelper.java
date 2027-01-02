
package dev.pulsefx.combat;

import dev.pulsefx.feature.Feature;
import dev.pulsefx.feature.FeatureManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.AxeItem;
import net.minecraft.item.Items;
import net.minecraft.util.hit.EntityHitResult;

import java.util.UUID;

/**
 * Выбирает топор против игрока, активно блокирующего щитом,
 * и меч после прекращения блокирования. Атаку выполняет игрок.
 */
public final class AxeHelper {
    private static UUID trackedTarget;
    private static boolean targetWasBlocking;

    private AxeHelper() {
    }

    public static void tick(MinecraftClient client) {
        if (client == null || client.player == null || client.world == null
                || client.currentScreen != null) {
            reset();
            return;
        }

        Feature feature = FeatureManager.find("Axe Helper").orElse(null);
        if (feature == null || !feature.enabled()
                || !(client.crosshairTarget instanceof EntityHitResult hit)
                || !(hit.getEntity() instanceof PlayerEntity target)
                || target == client.player || !target.isAlive()) {
            reset();
            return;
        }

        UUID targetId = target.getUuid();
        if (!targetId.equals(trackedTarget)) {
            trackedTarget = targetId;
            targetWasBlocking = false;
        }

        int axeSlot = findAxe(client);
        int swordSlot = findSword(client);

        if (axeSlot < 0 || swordSlot < 0) {
            return;
        }

        if (target.isBlocking()) {
            targetWasBlocking = true;
            selectSlot(client, axeSlot);
        } else if (targetWasBlocking) {
            selectSlot(client, swordSlot);
            targetWasBlocking = false;
        }
    }

    private static int findAxe(MinecraftClient client) {
        for (int slot = 0; slot < 9; slot++) {
            if (client.player.getInventory().getStack(slot).getItem()
                    instanceof AxeItem) {
                return slot;
            }
        }
        return -1;
    }

    private static int findSword(MinecraftClient client) {
        for (int slot = 0; slot < 9; slot++) {
            var item = client.player.getInventory().getStack(slot).getItem();

            if (item == Items.WOODEN_SWORD
                    || item == Items.STONE_SWORD
                    || item == Items.IRON_SWORD
                    || item == Items.GOLDEN_SWORD
                    || item == Items.DIAMOND_SWORD
                    || item == Items.NETHERITE_SWORD) {
                return slot;
            }
        }
        return -1;
    }

    private static void selectSlot(MinecraftClient client, int slot) {
        if (client.player.getInventory().getSelectedSlot() != slot) {
            client.player.getInventory().setSelectedSlot(slot);
        }
    }

    private static void reset() {
        trackedTarget = null;
        targetWasBlocking = false;
    }
}
