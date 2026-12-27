package dev.peanuts.build;

import java.util.Locale;
import java.util.regex.Pattern;

/** Which preference keys two-device sync carries: the launcher's and the app's own, leaving device-local keys behind */
public final class SyncKeys {
    public static final String LAUNCHER = "launcher";
    public static final String PEANUTS = "peanuts";
    private static final Pattern PEANUTS_SKIP = Pattern.compile("sync_mate|sync_peers|sync_hub|builtin_drivers_seed|builtin_seed|setup_.*|nextendo_notice_seen");
    private static final Pattern LAUNCHER_SKIP = Pattern.compile("gpu_driver(@[0-9A-Fa-f]{16})?|vk_(facts|info)@.*|copied_from_.*|cheats_(launch_at|ok_at|mark_v)@.*|readiness_seen@.*");

    private SyncKeys() {}

    public static boolean synced(String prefs, String key) {
        boolean skip = false;
        if (prefs != null && key != null && !key.isEmpty()) {
            String p = prefs.toLowerCase(Locale.ROOT);
            if (p.equals(PEANUTS)) skip = PEANUTS_SKIP.matcher(key).matches();
            else if (p.equals(LAUNCHER)) skip = LAUNCHER_SKIP.matcher(key).matches();
        }
        return !skip;
    }
}
