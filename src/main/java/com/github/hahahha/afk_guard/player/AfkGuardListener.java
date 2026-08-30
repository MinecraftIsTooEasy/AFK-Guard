package com.github.hahahha.afk_guard.player;

import moddedmite.rustedironcore.api.event.listener.ICombatListener;
import moddedmite.rustedironcore.api.event.listener.ITickListener;
import net.minecraft.Block;
import net.minecraft.Damage;
import net.minecraft.Entity;
import net.minecraft.EntityPlayer;
import net.minecraft.Item;

public class AfkGuardListener implements ITickListener, ICombatListener {
    @Override
    public void onEntityPlayerTick(EntityPlayer player) {
        AfkProtectionManager.onPlayerTick(player);
    }

    @Override
    public void onPlayerReceiveDamageModify(EntityPlayer player, Damage damage) {
        AfkProtectionManager.protectFromStarvation(player, damage);
    }

    @Override
    public float onPlayerRawMeleeDamageModify(EntityPlayer player, Entity target, boolean critical, boolean suspended_in_liquid, float original) {
        AfkProtectionManager.markActive(player);
        return original;
    }

    @Override
    public float onPlayerRawStrVsBlockModify(EntityPlayer player, Item tool, Block block, int metadata, float original) {
        AfkProtectionManager.markActive(player);
        return original;
    }

    @Override
    public float onPlayerStrVsBlockModify(EntityPlayer player, float original) {
        AfkProtectionManager.markActive(player);
        return original;
    }
}
