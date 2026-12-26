package dev.peanuts;

import android.content.Context;
import android.util.Log;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

/**
 * Feeds GameNames from the two asset tables: cheats/zh-game-names.tsv (English name TAB Chinese name, one line per game any region
 * shares) and cheats/zh-game-ids.tsv (title ID TAB Chinese name TAB game key, by title ID. A leading '#' or an empty line is skipped).
 */
public final class GameNamesAsset {
    private static final String TAG = "peanuts";

    private GameNamesAsset() { }

    public static void load(Context c) {
        if (c == null) return;
        loadNames(c);
        loadIds(c);
    }

    private static void loadNames(Context c) {
        try (BufferedReader r = new BufferedReader(new InputStreamReader(c.getAssets().open(GameNames.ASSET), StandardCharsets.UTF_8))) {
            for (String line; (line = r.readLine()) != null; ) {
                if (line.isEmpty() || line.charAt(0) == '#') continue;
                int tab = line.indexOf('\t');
                if (tab > 0 && tab != line.length() - 1) GameNames.feed(line.substring(0, tab), line.substring(tab + 1));
            }
        } catch (IOException | RuntimeException e) {
            Log.w(TAG, "GameNames: reading cheats/zh-game-names.tsv: " + e);
        }
    }

    private static void loadIds(Context c) {
        try (BufferedReader r = new BufferedReader(new InputStreamReader(c.getAssets().open(GameNames.IDS_ASSET), StandardCharsets.UTF_8))) {
            for (String line; (line = r.readLine()) != null; ) {
                if (line.isEmpty() || line.charAt(0) == '#') continue;
                String[] f = line.split("\t");
                if (f.length >= 2) GameNames.feedId(f[0], f[1], f.length > 2 ? f[2] : null);
            }
        } catch (IOException | RuntimeException e) {
            Log.w(TAG, "GameNames: reading cheats/zh-game-ids.tsv: " + e);
        }
    }
}
