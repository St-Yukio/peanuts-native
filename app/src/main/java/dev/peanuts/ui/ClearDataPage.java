package dev.peanuts.ui;

import android.app.Activity;
import android.app.ActivityManager;
import android.app.AlertDialog;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;

import dev.peanuts.app.R;

import java.io.File;

/**
 * Android's Clear storage for this app (the manifest's manageSpaceActivity: Settings › Apps › Peanuts Native › Storage shows Manage space in its place).
 * Clearing the app's data takes the saves, their backups and the builds in the app's storage with it (AppStorage.root), which players did after an update
 * to get past a setup that did not go on, and lost their saves. This page says what goes, with the sizes, before anything is deleted; Delete all is
 * Android's own clear (ActivityManager.clearApplicationUserData), Cancel the default.
 */
public final class ClearDataPage extends Activity {
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        File ext = getExternalFilesDir(null), root = ext != null ? ext : getFilesDir();   // AppStorage.root
        AlertDialog counting = counting();
        new Thread(() -> {
            long saves = size(new File(root, "saves")) + size(new File(getFilesDir(), "save"));   // the first versions' private saves (GameActivity.saveDir)
            long backups = size(new File(root, "save-backups"));
            long builds = size(new File(root, "packs"));
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) return;   // Cancel or Back while it counted, or a page made anew that counts again
                counting.dismiss();
                ask(saves, backups, builds);
            });
        }, "peanuts-clear-size").start();
    }

    /** Many saves or builds take seconds to count: the page says so, with Cancel, rather than staying empty */
    private AlertDialog counting() {
        Sheet.Body box = new Sheet.Body(this);
        box.text("正在统计本应用占用的空间。");
        ProgressBar bar = Strip.card(this);
        bar.setIndeterminate(true);
        box.group(bar);
        AlertDialog d = PUi.sheet(this, "删除应用数据？", box).setNegativeButton("取消", (x, w) -> finish()).create();
        d.setOnCancelListener(x -> finish());
        d.show();
        return d;
    }

    /** What a clear deletes, in words; Delete all clears it, anything else leaves it */
    private void ask(long saves, long backups, long builds) {
        Sheet.Body box = new Sheet.Body(this);
        box.text("这只会删掉本应用自己占用的部分，而且无法撤销。");
        LinearLayout list = new LinearLayout(this);   // what goes: one group, its lines close together
        list.setOrientation(LinearLayout.VERTICAL);
        String folder = dev.peanuts.PeanutsPrefs.saveDir(this);   // Settings › Library › Saves folder: outside the app's storage, so a clear leaves it
        PUi.add(list, PUi.body(this, folder == null ? "你的存档，" + size(saves) + "。" : "应用存储里的存档，" + size(saves) + "。你的外部存档文件夹 "
                + folder + " 会保留：之后在设置 › 游戏库重新指定它，即可继续使用里面的存档。"), 0);
        PUi.add(list, PUi.body(this, "它们的备份，" + size(backups) + "。"), 4);
        PUi.add(list, PUi.body(this, "应用存储里的构建产物，" + size(builds) + "。所有游戏都需要重新构建。"), 4);
        PUi.add(list, PUi.body(this, "你的 keys、固件、GPU 驱动和设置。"), 4);
        box.group(list);
        box.note("你的游戏文件和选过的文件夹都会保留。更新后仍然接不下去的旧设置，需要等应用的下一次更新，而不是清数据。");
        AlertDialog d = PUi.sheet(this, "删除应用数据？", box)
                .setPositiveButton("删除全部", (x, w) -> clear())
                .setNegativeButton("取消", null).create();
        d.setOnDismissListener(x -> { if (!isChangingConfigurations()) finish(); });
        d.setOnShowListener(x -> {
            Button yes = d.getButton(AlertDialog.BUTTON_POSITIVE);
            if (yes != null) yes.setTextColor(PUi.col(this, R.color.pn_danger));
            Button no = d.getButton(AlertDialog.BUTTON_NEGATIVE);
            if (no != null) no.requestFocus();
        });
        d.show();
    }

    private void clear() {
        ActivityManager am = getSystemService(ActivityManager.class);
        if (am == null || !am.clearApplicationUserData()) finish();   // on success Android ends the app's processes itself
    }

    static String size(long bytes) {
        return bytes <= 0 ? "none" : dev.peanuts.build.Reimport.size(bytes);
    }

    /** A folder's bytes, every file in it */
    static long size(File f) {
        if (f.isFile()) return f.length();
        File[] kids = f.listFiles();
        long n = 0;
        if (kids != null) for (File k : kids) n += size(k);
        return n;
    }
}
