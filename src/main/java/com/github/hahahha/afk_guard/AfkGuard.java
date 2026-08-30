package com.github.hahahha.afk_guard;

import com.github.hahahha.afk_guard.compat.ManyLibIntegration;
import com.github.hahahha.afk_guard.player.AfkGuardListener;
import moddedmite.rustedironcore.api.event.Handlers;
import net.fabricmc.api.ModInitializer;
import net.xiaoyu233.fml.ModResourceManager;

public class AfkGuard implements ModInitializer {
    public static final String MOD_ID = "afk_guard";

    @Override
    public void onInitialize() {
        ModResourceManager.addResourcePackDomain(MOD_ID);
        AfkGuardConfig.load();
        ManyLibIntegration.registerIfPresent();

        AfkGuardListener afkGuardListener = new AfkGuardListener();
        Handlers.Tick.register(afkGuardListener);
        Handlers.Combat.register(afkGuardListener);
    }
}
