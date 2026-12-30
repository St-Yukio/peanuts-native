package dev.peanuts.ui;

import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.regex.Pattern;

/** Validates a share link table (c487: kept for tests; the app reads only the bundled quark.json, so urls() is empty) */
final class ShareRemote {
    static final Pattern QUARK = Pattern.compile("^https://pan\\.quark\\.cn/s/[0-9a-z]{12}$");
    static final Pattern P115 = Pattern.compile("^https://115cdn\\.com/s/[0-9a-z]+\\?password=[0-9a-z]{4}$");

    private ShareRemote() {}

    static List<String> urls() { return Collections.emptyList(); }

    static boolean wellFormed(String url) {
        return url != null && (QUARK.matcher(url).matches() || P115.matcher(url).matches());
    }

    static boolean acceptable(ShareTable table, ShareTable before) {
        if (table == null || table.count() == 0) return false;
        int had = before == null ? 0 : before.count();
        if (had > 0 && table.count() * 5 < had * 4) return false;
        for (String titleId : table.rows()) {
            Iterator<String> it = table.drives(titleId).iterator();
            while (it.hasNext()) if (!wellFormed(table.of(titleId, it.next()))) return false;
            if (table.pending(titleId) && table.drives(titleId).isEmpty()) return false;
        }
        return true;
    }

    static ShareTable parse(String text, ShareTable.Json json, ShareTable before) {
        if (text != null && !text.isEmpty()) {
            try {
                ShareTable table = ShareTable.parse(text, json);
                if (acceptable(table, before)) return table;
            } catch (ShareTable.Bad | RuntimeException ignored) {
                // not a usable table
            }
        }
        return null;
    }

    static boolean same(ShareTable a, ShareTable b) {
        if (a == b) return true;
        if (a == null || b == null || a.count() != b.count() || !a.pendingRows().equals(b.pendingRows())) return false;
        for (String titleId : a.rows()) {
            List<String> drives = a.drives(titleId);
            if (!drives.equals(b.drives(titleId))) return false;
            for (String drive : drives) if (!a.of(titleId, drive).equals(b.of(titleId, drive))) return false;
        }
        return true;
    }
}
