package com.github.hahahha.afk_guard.compat;

import com.github.hahahha.afk_guard.AfkGuard;
import com.github.hahahha.afk_guard.AfkGuardConfig;
import fi.dy.masa.malilib.config.ConfigManager;
import fi.dy.masa.malilib.config.ConfigTab;
import fi.dy.masa.malilib.config.interfaces.IConfigHandler;
import fi.dy.masa.malilib.config.options.ConfigDouble;
import fi.dy.masa.malilib.config.options.ConfigBase;
import fi.dy.masa.malilib.config.options.ConfigHotkey;
import fi.dy.masa.malilib.config.options.ConfigInteger;
import fi.dy.masa.malilib.gui.screen.DefaultConfigScreen;
import fi.dy.masa.malilib.util.StringUtils;
import net.minecraft.GuiScreen;

import java.util.List;

public class ManyLibConfigBridge {
    private static boolean registered;

    private ManyLibConfigBridge() {
    }

    public static void register() {
        if (registered) {
            return;
        }

        AfkGuardConfig.load();
        AfkGuardManyLibConfig configs = new AfkGuardManyLibConfig();
        configs.load();
        ConfigManager.getInstance().registerConfig(configs);
        registered = true;
    }

    private static class AfkGuardManyLibConfig implements IConfigHandler {
        private final ConfigInteger protectionDelaySeconds;
        private final ConfigDouble minimumStarvationHealth;
        private final List<ConfigBase<?>> values;

        private AfkGuardManyLibConfig() {
            this.protectionDelaySeconds = new ConfigInteger(
                    "afk_guard.protection_delay_seconds",
                    AfkGuardConfig.getProtectionDelaySeconds(),
                    0,
                    86400,
                    false,
                    null
            );
            this.minimumStarvationHealth = new ConfigDouble(
                    "afk_guard.minimum_starvation_health",
                    AfkGuardConfig.getMinimumStarvationHealth(),
                    0.0D,
                    40.0D,
                    false,
                    null
            );
            this.protectionDelaySeconds.setValueChangeCallback(config ->
                    AfkGuardConfig.setProtectionDelaySeconds(config.getIntegerValue())
            );
            this.minimumStarvationHealth.setValueChangeCallback(config ->
                    AfkGuardConfig.setMinimumStarvationHealth((float) config.getDoubleValue())
            );
            this.values = List.of(this.protectionDelaySeconds, this.minimumStarvationHealth);
        }

        @Override
        public void load() {
            AfkGuardConfig.reloadFromFile();
            this.protectionDelaySeconds.setIntegerValue(AfkGuardConfig.getProtectionDelaySeconds());
            this.minimumStarvationHealth.setDoubleValue(AfkGuardConfig.getMinimumStarvationHealth());
        }

        @Override
        public void save() {
            AfkGuardConfig.setProtectionDelaySeconds(this.protectionDelaySeconds.getIntegerValue());
            AfkGuardConfig.setMinimumStarvationHealth((float) this.minimumStarvationHealth.getDoubleValue());
        }

        @Override
        public List<ConfigTab> getConfigTabs() {
            return List.of(new ConfigTab("generic", this.values));
        }

        @Override
        public List<ConfigBase<?>> getValues() {
            return this.values;
        }

        @Override
        public List<ConfigHotkey> getHotkeys() {
            return List.of();
        }

        @Override
        public String getName() {
            return AfkGuard.MOD_ID;
        }

        @Override
        public String getMenuComment() {
            return StringUtils.getTranslatedOrFallback("config.menu.comment." + AfkGuard.MOD_ID, "Configure AFK Guard.");
        }

        @Override
        public GuiScreen getConfigScreen(GuiScreen parentScreen) {
            return new DefaultConfigScreen(parentScreen, this);
        }
    }
}
