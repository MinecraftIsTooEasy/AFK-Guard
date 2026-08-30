package com.github.hahahha.afk_guard.compat;

public class ManyLibIntegration {
    private static final String MANYLIB_CONFIG_MANAGER = "fi.dy.masa.malilib.config.ConfigManager";
    private static final String MANYLIB_BRIDGE = "com.github.hahahha.afk_guard.compat.ManyLibConfigBridge";

    private ManyLibIntegration() {
    }

    public static void registerIfPresent() {
        try {
            ClassLoader loader = ManyLibIntegration.class.getClassLoader();
            Class.forName(MANYLIB_CONFIG_MANAGER, false, loader);
            Class.forName(MANYLIB_BRIDGE, true, loader).getMethod("register").invoke(null);
        } catch (ClassNotFoundException ignored) {
            // ManyLib is optional; the JSON file remains the fallback configuration path.
        } catch (ReflectiveOperationException | LinkageError e) {
            e.printStackTrace();
        }
    }
}
