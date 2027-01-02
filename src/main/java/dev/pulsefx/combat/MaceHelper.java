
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
 * Автоматически выбирает топор, когда прицел наведён на игрока,
 * который активно блокирует щитом, и булаву после прекращения блока.
 * Атаку игрок выполняет самостоятельно.
 */
public final class MaceHelper {
    private static UUID trackedTarget;
    private static boolean targetWasBlocking;

    private MaceHelper() {
    }

    public static void tick(MinecraftClient client) {
        if (client == null || client.player == null || client.world == null
                || client.currentScreen != null) {
            reset();
            return;
        }

        Feature axeHelper = FeatureManager.find("Axe Helper").orElse(null);
        if (axeHelper != null && axeHelper.enabled()) {
            reset();
            return;
        }

        Feature feature = FeatureManager.find("Mace Helper").orElse(null);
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
        int maceSlot = findMace(client);

        if (axeSlot < 0 || maceSlot < 0) {
            return;
        }

        if (target.isBlocking()) {
            targetWasBlocking = true;
            selectSlot(client, axeSlot);
        } else if (targetWasBlocking) {
            selectSlot(client, maceSlot);
            targetWasBlocking = false;
        }
    }

    private static int findAxe(MinecraftClient client) {
        for (int slot = 0; slot < 9; slot++) {
            if (client.player.getInventory()
                    .getStack(slot).getItem() instanceof AxeItem) {
                return slot;
            }
        }
        return -1;
    }

    private static int findMace(MinecraftClient client) {
        for (int slot = 0; slot < 9; slot++) {
            if (client.player.getInventory()
                    .getStack(slot).isOf(Items.MACE)) {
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
