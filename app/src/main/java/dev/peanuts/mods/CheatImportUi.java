package dev.peanuts.mods;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import dev.peanuts.app.CheatsBridge;
import dev.peanuts.app.R;
import dev.peanuts.ui.Feel;
import dev.peanuts.ui.Icons;
import dev.peanuts.ui.PUi;
import dev.peanuts.ui.Sheet;

/**
 * Mods &amp; Cheats › Add (SPEC-mod-menu.md, Package B 2): a file (.zip or .txt) or a folder from this device, read off the UI thread
 * (CheatImport), then one dialog in the app's AlertDialog look: the cheats for the game's version ("Add cheats"), or why not (another version, another game, no
 * build named, nothing found). A pick with romfs or exefs folders, or with files and no cheats at all, is a mod: it goes to the mod import (ModsSection) on the page's Mods tab. Nothing is downloaded.
 * The pickers' results come back through MainActivity.onActivityResult → dev.peanuts.ui.LibrarySettings.result → {@link #result}.
 */
public final class CheatImportUi {
    private CheatImportUi() {}

    public static final int REQ_FILE = CheatsBridge.REQ_FILE, REQ_FOLDER = CheatsBridge.REQ_FOLDER;   // the cheat rows' codes: this page replaces those rows
    private static final int REQ_SAVE = 93;
    private static boolean waiting;   // a pick of this page is open (the rows' sheet uses the same codes)
    private static String saving;     // the source whose zip the open picker is for

    /** Add: a file or a folder */
    public static void add(Activity a, String titleId) {
        Sheet.Body box = new Sheet.Body(a);
        AlertDialog[] d = new AlertDialog[1];
        box.text("在线获取金手指，或从本设备添加此游戏的金手指或 Mod。");
        CheatsPage.Game game = CheatsPage.shown();
        if (game != null) {
            PUi.Setting online = new PUi.Setting(a, "", "在线获取金手指", Feel.row(v -> { d[0].dismiss(); CheatFetch.download(a, game); }))
                    .value("联网查 sthetix 与社区 4 仓库（随包索引 + 在线库，自动显示中文）").chevron(a);
            Icons.tile((TextView) online.view.getChildAt(0), "download");
            box.row(online.view);
        }
        PUi.Setting file = new PUi.Setting(a, "", "单个文件", Feel.row(v -> { d[0].dismiss(); pick(a, false); })).value("一个 .zip 或 .txt").chevron(a);   // fork-i18n-ok: file extensions
        Icons.tile((TextView) file.view.getChildAt(0), "list");
        box.row(file.view);
        PUi.Setting folder = new PUi.Setting(a, "", "文件夹", Feel.row(v -> { d[0].dismiss(); pick(a, true); })).value("含 Atmosphère、Eden 或 Ryujinx 目录，或 Mod 自身的目录").chevron(a);
        Icons.tile((TextView) folder.view.getChildAt(0), "folder");
        box.row(folder.view);
        d[0] = PUi.sheet(a, "添加金手指或 Mod", box).setNegativeButton("取消", null).create();
        Feel.dialog(d[0]);
        d[0].show();
    }

    private static void pick(Activity a, boolean folder) {
        Intent i = folder ? new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE) : new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*")
                .putExtra(Intent.EXTRA_MIME_TYPES, new String[] {"application/zip", "application/x-zip-compressed", "text/plain", "application/octet-stream"});
        i.putExtra(android.provider.DocumentsContract.EXTRA_INITIAL_URI, Uri.parse("content://com.android.externalstorage.documents/document/primary%3A"));
        try { waiting = true; a.startActivityForResult(i, folder ? REQ_FOLDER : REQ_FILE); }
        catch (android.content.ActivityNotFoundException e) { dev.peanuts.ui.Toasts.makeText(a, "此设备没有文件选择器。", Toast.LENGTH_LONG).show(); }
    }

    /** A source's sheet › Save as a ZIP: the system's file picker makes the file, named as the source so an import names it the same ({@link #save}) */
    static void saveZip(Activity a, CheatSources.Source s) {
        saving = s.id;
        Intent i = new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("application/zip")
                .putExtra(Intent.EXTRA_TITLE, s.name.replaceAll("[\\\\/:*?\"<>|\\p{Cntrl}]", "-") + ".zip");
        try { a.startActivityForResult(i, REQ_SAVE); }
        catch (android.content.ActivityNotFoundException e) { dev.peanuts.ui.Toasts.makeText(a, "此设备没有文件选择器。", Toast.LENGTH_LONG).show(); }
    }

    /** The zip is made whole before the picked file is opened, so a source that cannot be read leaves no half zip */
    private static void save(Activity a, Uri to) {
        CheatsPage.Game g = CheatsPage.shown();
        CheatSources.Source s = g == null || saving == null ? null : CheatSources.find(CheatsBridge.folder(a, g.titleId), saving);
        saving = null;
        if (s == null) { dev.peanuts.ui.Toasts.makeText(a, "未保存。请重新打开游戏的「Mod 与金手指」再保存一次。", Toast.LENGTH_LONG).show(); return; }
        android.content.Context app = a.getApplicationContext();
        new Thread(() -> {
            String msg;
            ByteArrayOutputStream zip = new ByteArrayOutputStream();
            try {
                int n = CheatSources.exportSource(zip, g.titleId, s);
                try (OutputStream os = app.getContentResolver().openOutputStream(to, "wt")) {
                    if (os == null) throw new IOException("该文件夹未能接收文件");
                    zip.writeTo(os);
                }
                msg = "已保存 " + s.name + " 的 " + CheatsPage.count(n, "个文件") + "。";
            } catch (IOException | RuntimeException e) {
                android.util.Log.w("peanuts", "cheats: save a source: " + e);
                msg = "未保存：文件写不进去。" + s.name + " 保持原样。";
            }
            String fm = msg;
            new android.os.Handler(android.os.Looper.getMainLooper()).post(() -> dev.peanuts.ui.Toasts.makeText(app, fm, Toast.LENGTH_LONG).show());
        }, "peanuts-cheats-save").start();
    }

    /** LibrarySettings.result (Mods & Cheats' pickers, asked before CheatsBridge's): true when the request was Add's or Save's, the ones this page started */
    public static boolean result(Activity a, int request, int result, Intent data) {
        if (request == REQ_SAVE) {
            if (result == Activity.RESULT_OK && data != null && data.getData() != null) save(a, data.getData());
            return true;
        }
        if (request != REQ_FILE && request != REQ_FOLDER || !waiting) return false;
        waiting = false;
        if (result != Activity.RESULT_OK || data == null || data.getData() == null) return true;
        CheatsPage.Game g = CheatsPage.shown();
        if (g == null) { dev.peanuts.ui.Toasts.makeText(a, "请重新打开该游戏的「Mod 与金手指」页面来添加。", Toast.LENGTH_LONG).show(); return true; }
        Uri u = data.getData();
        boolean folder = request == REQ_FOLDER;
        CheatPick.read(a, u, folder, g.titleId, CheatsBridge.builds(g.titleId, g.packDir), "添加金手指或 Mod", r -> {
            if (r.error != null) { Feel.refused(a); message(a, "未添加", r.error); return; }
            decide(a, g, r.found, r.name == null ? "它" : r.name, r.from, u, r.display, folder);
        });
        return true;
    }

    /** One dialog for what the pick holds */
    static void decide(Activity a, CheatsPage.Game g, CheatImport.Found f, String what, String from, Uri u, String display, boolean folder) {
        String build = CheatsBridge.builds(g.titleId, g.packDir).stream().findFirst().orElse(null);
        String version = build == null ? null : CheatsBridge.version(g.titleId, build);
        String yours = version != null ? version : "你的版本";
        if (!CheatSources.FROM_FILE.equals(from) && f.noCheatsButFiles()) f.mod = true;   // the mod import says what it can take ("No cheats in it" did not, #3373)
        String kind = folder ? "文件夹" : CheatSources.FROM_ZIP.equals(from) ? "压缩包" : "文件";
        if (f.mod) {   // romfs or exefs: the mod import, which takes a mod's cheats along
            if (!CheatsPage.showMods() || !dev.peanuts.settings.ModsSection.installPicked(a, u, display, folder)) dev.peanuts.ui.Toasts.makeText(a, "请重新打开该游戏的「Mod 与金手指」页面来安装此 Mod。", Toast.LENGTH_LONG).show();
            return;
        }
        if (build == null) { message(a, "请先构建游戏", "金手指是按游戏版本制作的，而此游戏的版本还不可知。请先准备好游戏，再添加金手指。"); return; }
        File folderOf = CheatsBridge.folder(a, g.titleId);
        if (!f.forGame.isEmpty()) {
            for (CheatImport.Hit h : f.forGame) {
                CheatSources.Source same = CheatSources.sameAs(folderOf, h.bid, h.text);
                if (same != null && f.forGame.size() == 1) { message(a, "已经添加过", same.name + " 含有相同的金手指，未添加任何内容。"); return; }
            }
            int n = f.cheats();
            List<String[]> lines = new ArrayList<>();
            lines.add(new String[] {"check", CheatsPage.count(n, "个金手指") + "，适用于你的版本",
                    "构建 " + CheatsPage.shortBuild(build) + "，也就是你的游戏所用的那个。" + (f.groups() > 0 ? " " + CheatsPage.count(f.groups(), "个分组") + "。" : "")});
            if (f.unsupported() > 0) lines.add(new String[] {"info", "另有 " + f.unsupported() + " 条不受支持",
                    "它们用到了 Peanuts 不运行的那部分金手指格式。会列出来，但保持关闭。"});
            if (f.restores()) lines.add(new String[] {"info", "已略过 Restore Code", "关闭金手指时，Peanuts 会自动恢复原始代码。"});
            if (!f.otherVersion.isEmpty()) lines.add(new String[] {"info", CheatsPage.count(f.otherVersion.size(), "个文件") + "，属于其他版本",
                    "会随之一并保留：游戏为那个版本时即可生效。"});
            if (!folder && CheatSources.FROM_ZIP.equals(from)) lines.add(new String[] {"info", "此压缩包中没有 Mod", "Mod 的添加方式相同：包含 romfs 或 exefs 文件夹的压缩包。"});
            dialog(a, "添加金手指", "来自 " + what + "，用于 " + g.name + (version != null ? " " + version : "") + "。", lines,
                    "取消", null, "添加 " + CheatsPage.count(n, "个金手指"), () -> take(a, f, from, n));
            return;
        }
        if (!f.otherVersion.isEmpty()) {
            List<String> theirs = new ArrayList<>();
            int n = 0;
            for (CheatImport.Hit h : f.otherVersion) { if (!theirs.contains(CheatsPage.shortBuild(h.bid))) theirs.add(CheatsPage.shortBuild(h.bid)); n += h.cheats(); }
            List<String[]> lines = new ArrayList<>();
            lines.add(new String[] {"warning", kind + "里的版本：构建 " + String.join(", ", theirs),
                    "你的游戏：" + yours + "，构建 " + CheatsPage.shortBuild(build) + "。这 " + CheatsPage.count(n, "个金手指") + " 一个都对不上位置。"});
            lines.add(new String[] {"info", "去找适用于 " + yours + " 的金手指", "文件必须命名为 " + build + ".txt，或以那个构建号开头。"});
            dialog(a, "这些金手指是另一个版本的", "金手指只在它制作时的那个确切构建上生效。", lines,
                    "仍然保留", () -> take(a, f, from, 0), "确定", null);
            return;
        }
        if (!f.otherGame.isEmpty()) {
            message(a, "这些金手指是另一个游戏的", kind + " 里它们的标题 ID 是 " + f.otherGame.get(0).tid + "，不是这个游戏的。未添加任何内容。");
            return;
        }
        if (!f.noBuild.isEmpty()) {
            List<String[]> lines = new ArrayList<>();
            lines.add(new String[] {"info", "把它命名为 " + build + ".txt", "或者在开头写一行 build " + build + "，如果它是为 " + yours + " 做的。"});
            dialog(a, "这些金手指没有标明版本", "金手指文件必须说明它是为游戏的哪个构建做的。未添加任何内容。", lines, null, null, "确定", null);
            return;
        }
        message(a, "里面没有金手指", kind + " 里没有金手指文件。金手指是放在 Atmosphère、Eden 或 Ryujinx 文件夹里的文本文件；Mod 则是含 romfs 或 exefs 文件夹的压缩包或文件夹。");
    }

    /** The pick's sources added (one per Eden or Ryujinx set, else one), on; n: the game's cheats, for the line after */
    private static void take(Activity a, CheatImport.Found f, String from, int n) {
        CheatsPage.Game g = CheatsPage.shown();
        if (g == null) return;
        File folder = CheatsBridge.folder(a, g.titleId);
        List<String> added = new ArrayList<>();
        try {
            long now = System.currentTimeMillis();
            for (Map.Entry<String, Map<String, String>> e : f.sources().entrySet()) added.add(CheatSources.add(folder, e.getKey(), from, e.getValue(), now++).name);
        } catch (IOException | RuntimeException e) {
            Feel.refused(a);
            android.util.Log.w("peanuts", "cheats: adding a source: " + e);
            message(a, "未添加", "金手指未能存入应用的存储空间" + (added.isEmpty() ? "" : "（" + String.join("、", added) + " 已添加）") + "。请释放一些空间后重新添加。");
            CheatsPage.rebuild();
            return;
        }
        Feel.accepted(a);
        dev.peanuts.ui.Toasts.makeText(a, n > 0 ? "已添加 " + CheatsPage.count(n, "个金手指") + "。请开启你想要的项目。" : "已为其他版本保留。", Toast.LENGTH_LONG).show();
        CheatsPage.rebuild();
    }

    // ---- The dialogs, in the app's AlertDialog look ----

    private static void message(Activity a, String title, String text) {
        AlertDialog d = new dev.peanuts.ui.Sheet(a).setTitle(title).setMessage(text).setPositiveButton("确定", null).create();
        Feel.dialog(d);
        d.show();
    }

    /** A dialog with a lead and lines of an icon, a heading and a line under it (icon: check, info, warning) */
    private static void dialog(Activity a, String title, String lead, List<String[]> lines, String negative, Runnable onNegative, String positive, Runnable onPositive) {
        Sheet.Body box = new Sheet.Body(a);
        box.text(lead).setLineSpacing(0, 1.15f);
        for (String[] line : lines) {
            LinearLayout r = PUi.row(a);
            r.setGravity(android.view.Gravity.TOP);
            TextView tile = PUi.text(a, "", 12, R.color.pn_text, 400);
            tile.setBackground(PUi.round(PUi.col(a, R.color.pn_tint), PUi.dp(a, 10), 0, 0));
            r.addView(tile, new LinearLayout.LayoutParams(PUi.dp(a, 32), PUi.dp(a, 32)));
            Icons.tile(tile, line[0]);
            LinearLayout col = new LinearLayout(a);
            col.setOrientation(LinearLayout.VERTICAL);
            col.setPadding(PUi.dp(a, 12), PUi.dp(a, 1), 0, 0);
            col.addView(PUi.text(a, line[1], 15, R.color.pn_text, 600));
            TextView sub = PUi.small(a, line[2]);
            sub.setLineSpacing(0, 1.1f);
            col.addView(sub);
            r.addView(col, PUi.weight());
            box.group(r);   // a line, not a pressable row: no inner room of its own to stand on
        }
        AlertDialog.Builder b = PUi.sheet(a, title, box);
        if (positive != null) b.setPositiveButton(positive, onPositive == null ? null : Feel.confirm((x, w) -> onPositive.run()));
        if (negative != null) b.setNegativeButton(negative, onNegative == null ? null : (x, w) -> onNegative.run());
        AlertDialog d = b.create();
        Feel.dialog(d);
        d.show();
    }

}
