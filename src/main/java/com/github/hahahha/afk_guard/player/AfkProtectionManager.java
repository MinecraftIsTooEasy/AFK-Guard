package com.github.hahahha.afk_guard.player;

import com.github.hahahha.afk_guard.AfkGuardConfig;
import net.minecraft.Damage;
import net.minecraft.EntityPlayer;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * Tracks server-side player activity and clamps starvation damage for true AFK players.
 */
public class AfkProtectionManager {
    private static final double POSITION_EPSILON_SQ = 1.0E-6D;
    private static final float ROTATION_EPSILON = 0.01F;
    private static final float INPUT_EPSILON = 1.0E-4F;

    private static final Map<EntityPlayer, ActivityState> STATES = new WeakHashMap<>();

    private AfkProtectionManager() {
    }

    public static void onPlayerTick(EntityPlayer player) {
        if (player == null || player.worldObj == null || player.worldObj.isRemote) {
            return;
        }

        ActivityState state = stateFor(player);
        if (state.hasActivityChanged(player)) {
            markActive(player);
        }
        state.capture(player);
    }

    public static void markActive(EntityPlayer player) {
        if (player == null || player.worldObj == null || player.worldObj.isRemote) {
            return;
        }

        ActivityState state = stateFor(player);
        state.lastActivityTick = player.worldObj.getTotalWorldTime();
        state.capture(player);
    }

    public static void protectFromStarvation(EntityPlayer player, Damage damage) {
        if (player == null || damage == null || !damage.isStarving() || !isProtected(player)) {
            return;
        }

        float health = player.getHealth();
        float minimumHealth = AfkGuardConfig.getMinimumStarvationHealth();
        if (health <= minimumHealth) {
            damage.setNil();
            return;
        }

        float maximumAllowedDamage = health - minimumHealth;
        if (damage.getAmount() > maximumAllowedDamage) {
            if (maximumAllowedDamage <= 0.0F) {
                damage.setNil();
            } else {
                damage.setAmount(maximumAllowedDamage);
            }
        }
    }

    private static boolean isProtected(EntityPlayer player) {
        ActivityState state = stateFor(player);
        return player.worldObj.getTotalWorldTime() - state.lastActivityTick >= AfkGuardConfig.getProtectionDelayTicks();
    }

    private static ActivityState stateFor(EntityPlayer player) {
        ActivityState state = STATES.get(player);
        if (state == null) {
            state = new ActivityState(player);
            STATES.put(player, state);
        }
        return state;
    }

    private static class ActivityState {
        private long lastActivityTick;
        private double lastX;
        private double lastY;
        private double lastZ;
        private float lastYaw;
        private float lastPitch;
        private int lastSwingProgress;
        private boolean lastSwinging;

        private ActivityState(EntityPlayer player) {
            this.lastActivityTick = player.worldObj.getTotalWorldTime();
            this.capture(player);
        }

        private boolean hasActivityChanged(EntityPlayer player) {
            if (Math.abs(player.moveForward) > INPUT_EPSILON || Math.abs(player.moveStrafing) > INPUT_EPSILON) {
                return true;
            }
            if (player.isUsingItem()) {
                return true;
            }
            if (player.fishEntity != null) {
                return true;
            }
            if (player.isSwingInProgress != this.lastSwinging || player.swingProgressInt != this.lastSwingProgress) {
                return true;
            }

            // A moving mount can move the player without any player input.
            if (player.ridingEntity == null) {
                double dx = player.posX - this.lastX;
                double dy = player.posY - this.lastY;
                double dz = player.posZ - this.lastZ;
                if (dx * dx + dy * dy + dz * dz > POSITION_EPSILON_SQ) {
                    return true;
                }
            }

            return Math.abs(player.rotationYaw - this.lastYaw) > ROTATION_EPSILON
                    || Math.abs(player.rotationPitch - this.lastPitch) > ROTATION_EPSILON;
        }

        private void capture(EntityPlayer player) {
            this.lastX = player.posX;
            this.lastY = player.posY;
            this.lastZ = player.posZ;
            this.lastYaw = player.rotationYaw;
            this.lastPitch = player.rotationPitch;
            this.lastSwingProgress = player.swingProgressInt;
            this.lastSwinging = player.isSwingInProgress;
        }
    }
}
