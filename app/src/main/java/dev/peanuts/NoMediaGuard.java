package dev.peanuts;

import android.app.Application;
import android.content.Context;
import android.media.MediaScannerConnection;
import android.util.Log;

import dev.peanuts.build.NspDirect;
import dev.peanuts.build.SyncKeys;
import dev.peanuts.companion.Games;

import java.io.File;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Keeps the media scanner from taking the app's own folders into the gallery: saves, work and build folders, build outputs, shared save containers and the
 * app's external files and cache. {@link NoMedia} places a folder's {@code .nomedia}; this also tells the scanner to look again where it is already
 * listed. {@link #protectApp(Context)} does the whole device in the background at every process start, the main process also sweeping the folders this
 * device knows from its settings and its game list (settings, save folders, game homes). The companion packages under a game's {@code peanuts} folder
 * are left to the companion feature ({@link Games.Entry#companionRoot()} stays as it is).
 */
public final class NoMediaGuard {
    private static final String TAG = "peanuts-nomedia";

    private NoMediaGuard() {}

    /** Places {@code .nomedia} in the folder (when it is a folder and not a root) and tells the scanner about it */
    public static boolean hide(Context context, File file) {
        if (!NoMedia.hide(file)) return false;
        notifyScanner(context, file);
        return true;
    }

    /** The same for the shared save container a backup folder sits in (when it is one; see {@link NoMedia#hideSaveContainer(File)}) */
    public static boolean hideSaveContainer(Context context, File file) {
        File hidden = NoMedia.hideSaveContainer(file);
        if (hidden == null) return false;
        notifyScanner(context, hidden);
        return true;
    }

    /** In the background, at every process start: the app's external folders, and in the main process every folder this device knows */
    public static void protectApp(Context context) {
        if (context == null) return;
        final Context app = context.getApplicationContext();
        final boolean main = isMainProcess();
        Thread t = new Thread(() -> protect(app, main), TAG);
        t.setDaemon(true);
        t.setPriority(1);
        t.start();
    }

    private static void protect(Context context, boolean main) {
        try {
            Set<File> placed = new LinkedHashSet<>();
            hideInto(context.getExternalFilesDir(null), placed);
            hideInto(context.getExternalCacheDir(), placed);
            if (main) sweepKnown(context, placed);
            if (placed.isEmpty()) return;
            Log.i(TAG, "placed .nomedia in " + placed.size() + " folder(s)");
            notifyScannerAll(context, placed);
        } catch (Throwable t) {
            Log.w(TAG, "protectApp: " + t);
        }
    }

    private static boolean isMainProcess() {
        String name = Application.getProcessName();
        return name == null || !name.contains(":");
    }

    /** Every folder the settings and the game list name: build folders, save backups, game homes, work and direct folders, the launcher's folders */
    private static void sweepKnown(Context context, Set<File> placed) {
        for (String dir : PeanutsPrefs.buildDirs(context)) {
            File[] games = new File(dir).listFiles(File::isDirectory);
            if (games == null) continue;
            for (File game : games) if (NoMedia.isTitleIdDir(game.getName())) hideInto(game, placed);
        }
        for (Games.Entry entry : Games.load(context)) {
            if (entry.gameDir != null && !entry.gameDir.isEmpty()) {
                File gameDir = new File(entry.gameDir);
                File parent = gameDir.getAbsoluteFile().getParentFile();
                if (parent != null) hideInto(new File(parent, "save-backups"), placed);
                if (!gameDir.isDirectory()) gameDir = parent;
                if (gameDir != null && gameDir.isDirectory()) sweepGameHome(gameDir, entry.titleId, placed);
            }
        }
        Map<String, ?> launcher = context.getSharedPreferences(SyncKeys.LAUNCHER, 0).getAll();
        if (launcher != null) {
            for (Map.Entry<String, ?> e : launcher.entrySet()) {
                String key = e.getKey();
                Object value = e.getValue();
                if (!(value instanceof String)) continue;
                String str = (String) value;
                if (str.isEmpty()) continue;
                if (key.startsWith("folder_save_")) {
                    File container = NoMedia.hideSaveContainer(new File(str));
                    if (container != null) placed.add(container);
                } else if (key.startsWith("folder_pack_")) {
                    File parent = new File(str).getAbsoluteFile().getParentFile();
                    if (parent != null) hideInto(new File(parent, "peanuts"), placed);
                }
            }
        }
        for (String dir : PeanutsPrefs.gameDirs(context)) {
            File gameDir = new File(dir);
            if (!gameDir.isDirectory()) continue;
            sweepPeanutsSubdirs(gameDir, placed);
            File[] kids = gameDir.listFiles(File::isDirectory);
            if (kids == null) continue;
            for (File kid : kids) if (!kid.getName().startsWith(".")) sweepPeanutsSubdirs(kid, placed);
        }
    }

    /** A game's home folder (beside its dump or pack): backups, mods, the work folder and the app's folder in it */
    private static void sweepGameHome(File home, String titleId, Set<File> placed) {
        hideInto(new File(home, "mods"), placed);
        hideInto(new File(home, "save-backups"), placed);
        if (titleId == null || titleId.isEmpty()) return;
        File work = new File(home, titleId.toUpperCase(Locale.ROOT) + "-work");
        hideInto(work, placed);
        hideInto(new File(work, "peanuts"), placed);
    }

    /** A folder that holds games or direct folders: its save backups, mods, a direct NSP/XCI folder, and each work folder and the app's folder in it */
    private static void sweepPeanutsSubdirs(File dir, Set<File> placed) {
        hideInto(new File(dir, "save-backups"), placed);
        hideInto(new File(dir, "mods"), placed);
        File direct = new File(dir, "direct");
        if (new File(direct, NspDirect.MANIFEST).isFile()) hideInto(direct, placed);
        File[] kids = dir.listFiles(File::isDirectory);
        if (kids == null) return;
        for (File kid : kids) {
            if (NoMedia.isWorkDirName(kid.getName())) {
                hideInto(kid, placed);
                hideInto(new File(kid, "peanuts"), placed);
            }
        }
    }

    private static void hideInto(File dir, Set<File> placed) {
        if (NoMedia.hide(dir)) placed.add(dir);
    }

    private static void notifyScanner(Context context, File file) {
        if (context == null || file == null) return;
        Set<File> one = new LinkedHashSet<>();
        one.add(file);
        notifyScannerAll(context.getApplicationContext(), one);
    }

    /** The scanner again over the changed folders: the .nomedia files, and the folders themselves so what it listed goes */
    private static void notifyScannerAll(Context context, Set<File> dirs) {
        if (context == null || dirs.isEmpty()) return;
        ArrayList<String> paths = new ArrayList<>(dirs.size() * 2);
        for (File dir : dirs) {
            paths.add(new File(dir, NoMedia.FILE).getPath());
            paths.add(dir.getPath());
        }
        try {
            MediaScannerConnection.scanFile(context, paths.toArray(new String[0]), null, null);
        } catch (Throwable t) {
            Log.w(TAG, "MediaScannerConnection: " + t);
        }
    }
}
