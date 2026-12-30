package dev.peanuts.ui;

import android.content.Context;
import android.util.Log;

import dev.peanuts.build.RegionalResolver;
import io.github.davdxpx.mistel.mncf.CheatReport;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.json.JSONException;
import org.json.JSONObject;

/**
 * Cloud drive shares of the catalog's games, read only from the bundled quark.json (c487: shipped with the APK, no network
 * refresh). The table is shown through {@link ShareTable#standIns} with the catalog's regional aliases and the Chinese status
 * table, so a playable Chinese release's share stands in for a kin that has none.
 */
public final class ShareLinks {
    private static volatile Map<String, List<String>> kin;
    private static volatile ShareTable table;
    private static final ShareTable.Json ORG_JSON = new OrgJson();

    private ShareLinks() {}

    static String of(Context context, String titleId, String drive) { return table(context).of(titleId, drive); }

    static List<String> drives(Context context, String titleId) { return table(context).drives(titleId); }

    static boolean any(Context context, String titleId) { return table(context).any(titleId); }

    static boolean pending(Context context, String titleId) { return table(context).pending(titleId); }

    static int count(Context context) { return table(context).count(); }

    static boolean chineseStandIn(Context context, String titleId) { return table(context).chineseStandIn(titleId); }

    private static Map<String, List<String>> kinIndex(Context context) {
        if (kin != null) return kin;
        synchronized (ShareLinks.class) {
            if (kin == null) {
                Map<String, String> names = new HashMap<>();
                for (GameCatalog.Entry entry : GameCatalog.all(context)) {
                    if (entry.titleId != null && entry.titleId.length() == 16) names.put(entry.titleId, entry.name);
                }
                try {
                    kin = RegionalResolver.kinIndex(context, names);
                } catch (RuntimeException e) {
                    Log.w("peanuts", "share: the stand-ins were not read: " + e);
                    kin = Collections.emptyMap();
                }
            }
        }
        return kin;
    }

    private static ShareTable shown(Context context, ShareTable shareTable) {
        return shareTable.standIns(kinIndex(context), RegionalResolver.chineseReleases(context), ZhStatus.noChinese(context));
    }

    static String label(String drive) {
        return "p115".equals(drive) ? "115 网盘分享" : "夸克网盘分享";
    }

    private static final class OrgJson implements ShareTable.Json {
        OrgJson() {}

        @Override public Object read(String s) throws ShareTable.Bad {
            try {
                return new JSONObject(s);
            } catch (JSONException e) {
                throw new ShareTable.Bad("not JSON: " + e.getMessage(), e);
            }
        }

        @Override public Object object(Object o, String key) { return ((JSONObject) o).optJSONObject(key); }

        @Override public String string(Object o, String key) {
            Object v = ((JSONObject) o).opt(key);
            return v instanceof String ? (String) v : null;
        }

        @Override public boolean bool(Object o, String key) {
            Object v = ((JSONObject) o).opt(key);
            return v instanceof Boolean ? (Boolean) v : (v instanceof String) && "true".equalsIgnoreCase((String) v);
        }

        @Override public Iterable<String> keys(Object o) {
            final Iterator<String> it = ((JSONObject) o).keys();
            return () -> it;
        }
    }

    /** Builds the table once (bundled quark.json); the app's startup calls keep the old name */
    public static void refresh(Context context) {
        table(context.getApplicationContext());
    }

    private static ShareTable table(Context context) {
        ShareTable t = table;
        if (t != null) return t;
        synchronized (ShareLinks.class) {
            if (table == null) {
                Context app = context.getApplicationContext();
                table = shown(app, readShipped(app));
            }
            return table;
        }
    }

    private static ShareTable readShipped(Context context) {
        ShareTable out = ShareTable.EMPTY;
        try {
            int id = context.getResources().getIdentifier("quark", CheatReport.RAW, context.getPackageName());
            InputStream in = id != 0 ? context.getResources().openRawResource(id) : context.getAssets().open("quark.json");
            try {
                return ShareTable.parse(readAll(in), ORG_JSON);
            } finally {
                in.close();
            }
        } catch (ShareTable.Bad | IOException | RuntimeException e) {
            Log.w("peanuts", "share: the share links are not readable: " + e);
            return ShareTable.EMPTY;
        }
    }

    private static String readAll(InputStream in) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buf = new byte[8192];
        while (true) {
            int n = in.read(buf);
            if (n <= 0) return new String(out.toByteArray(), StandardCharsets.UTF_8);
            if (out.size() + n > 2097152) throw new IOException("share links too large");
            out.write(buf, 0, n);
        }
    }
}
