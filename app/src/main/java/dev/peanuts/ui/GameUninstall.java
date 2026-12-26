package dev.peanuts.ui;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import dev.peanuts.GameNames;
import dev.peanuts.NoMedia;
import dev.peanuts.PeanutsPrefs;
import dev.peanuts.app.AppStorage;
import dev.peanuts.app.CheatsBridge;
import dev.peanuts.app.GamePagePort;
import dev.peanuts.app.R;
import dev.peanuts.build.BuildLogBundle;
import dev.peanuts.build.NspDirect;
import dev.peanuts.build.Originals;
import dev.peanuts.mods.CheatSources;
import dev.peanuts.online.NextendoText;
import java.io.File;
import java.io.IOException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.regex.Pattern;

public final class GameUninstall {
    private GameUninstall() {
    }

    static final class Choice {
        boolean deleteFetched = true;
        boolean deleteSources;
        boolean deleteYes;
        List<CheatSources.Source> fetched;
        boolean neverAsk;

        Choice() {
        }
    }

    public static void ask(final Activity activity, final String str, final String str2, final String str3, final String str4, final Runnable runnable) {
        final String strOf = GameNames.of(str, str2);
        final ArrayList<File> arrayList = new ArrayList();
        Iterator<String> it = GamePagePort.saveFolders(activity, str, str3).iterator();
        while (it.hasNext()) {
            File file = new File(it.next());
            if (file.isDirectory()) {
                arrayList.add(file);
            }
        }
        if (!PeanutsPrefs.uninstallAskSave(activity)) {
            Choice choice = new Choice();
            choice.deleteYes = PeanutsPrefs.uninstallSaveDefault(activity);
            run(activity, strOf, str, str2, str3, str4, arrayList, choice, runnable, null);
            return;
        }
        List<String> listSharingNames = sharingNames(activity, str, str3);
        ArrayList arrayList2 = new ArrayList(arrayList);
        ArrayList arrayList3 = new ArrayList();
        ArrayList arrayList4 = new ArrayList();
        for (File file2 : arrayList) {
            String strSaveContainerWhy = Originals.saveContainerWhy(file2, str);
            if (strSaveContainerWhy != null) {
                arrayList3.add(file2);
                arrayList4.add(strSaveContainerWhy);
            }
        }
        arrayList2.removeAll(arrayList3);
        Sheet.Body body = new Sheet.Body(activity);
        final List<File> listSourceFilesOf = sourceFilesOf(activity, str, str3, str4);
        long length = 0;
        for (File file3 : listSourceFilesOf) {
            if (file3.isFile()) {
                length += file3.length();
            }
        }
        body.text("将删除此游戏与它的全部构建产物（游戏包、.nup、更新与 DLC、构建缓存、日志），并移出游戏列表。之后想玩需要重新添加游戏文件并构建。");
        if (!listSourceFilesOf.isEmpty()) {
            StringBuilder sb = new StringBuilder("原始游戏文件（删掉后无法恢复，想再玩 / 添加更新或 DLC 要重新准备这些文件；默认保留，要删请勾选下面的选项）：");
            for (Iterator<File> it2 = listSourceFilesOf.iterator(); it2.hasNext(); it2 = it2) {
                File next = it2.next();
                sb.append("\n• ").append(next.getName()).append("（").append(human(next.length())).append("）\n  ").append(next.getPath());
            }
            sb.append("\n共 ").append(human(length));
            body.note(sb.toString());
        } else {
            body.note("此游戏没有另外的原始游戏文件要单独清理（它自己就是游戏本体，随上面的卸载一起删）。");
        }
        if (!listSharingNames.isEmpty()) {
            body.note("注意：本体文件与这些游戏共用，会保留本体：" + String.join("、", listSharingNames));
        }
        if (arrayList.isEmpty()) {
            body.note("此游戏当前没有发现存档。");
        } else {
            if (!arrayList2.isEmpty()) {
                StringBuilder sb2 = new StringBuilder("存档（勾选「同时清理游戏存档」后全部清理）：");
                Iterator it3 = arrayList2.iterator();
                while (it3.hasNext()) {
                    sb2.append("\n• ").append(((File) it3.next()).getPath());
                }
                body.note(sb2.toString());
            }
            for (int i = 0; i < arrayList3.size(); i++) {
                body.note("存档文件夹 " + ((File) arrayList3.get(i)).getPath() + " 像是公共容器（" + ((String) arrayList4.get(i)) + "），不会清理，已保留。");
            }
        }
        Choice choice2 = new Choice();
        final Choice[] choiceArr = {choice2};
        choice2.deleteYes = false;
        if (!listSourceFilesOf.isEmpty()) {
            CheckBox checkBox = new CheckBox(activity);
            checkBox.setText("同时删除上面列出的原始游戏文件（" + human(length) + "，删除后无法恢复）");
            checkBox.setChecked(false);
            checkBox.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: dev.peanuts.ui.GameUninstall$$ExternalSyntheticLambda15
                @Override // android.widget.CompoundButton.OnCheckedChangeListener
                public final void onCheckedChanged(CompoundButton compoundButton, boolean z) {
                    choiceArr[0].deleteSources = z;
                }
            });
            body.under(checkBox);
        }
        choiceArr[0].fetched = downloads(activity, str);
        if (!choiceArr[0].fetched.isEmpty()) {
            CheckBox checkBox2 = new CheckBox(activity);
            checkBox2.setText("同时清理在线下载和一键载入的金手指（" + choiceArr[0].fetched.size() + " 个来源，保留本机手动导入的文件）");
            checkBox2.setChecked(choiceArr[0].deleteFetched);
            checkBox2.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: dev.peanuts.ui.GameUninstall$$ExternalSyntheticLambda1
                @Override // android.widget.CompoundButton.OnCheckedChangeListener
                public final void onCheckedChanged(CompoundButton compoundButton, boolean z) {
                    choiceArr[0].deleteFetched = z;
                }
            });
            body.under(checkBox2);
        }
        CheckBox checkBox3 = new CheckBox(activity);
        checkBox3.setText("同时清理游戏存档");
        checkBox3.setChecked(false);
        checkBox3.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: dev.peanuts.ui.GameUninstall$$ExternalSyntheticLambda2
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public final void onCheckedChanged(CompoundButton compoundButton, boolean z) {
                choiceArr[0].deleteYes = z;
            }
        });
        body.under(checkBox3);
        CheckBox checkBox4 = new CheckBox(activity);
        checkBox4.setText("以后卸载游戏都不要再问存档（可在 设置 › 游戏库 › 卸载时询问存档 改回来）");
        checkBox4.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: dev.peanuts.ui.GameUninstall$$ExternalSyntheticLambda3
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public final void onCheckedChanged(CompoundButton compoundButton, boolean z) {
                choiceArr[0].neverAsk = z;
            }
        });
        body.under(checkBox4);
        final AlertDialog alertDialogCreate = PUi.sheet(activity, "卸载 " + strOf + "？", body).setPositiveButton((CharSequence) "卸载", new DialogInterface.OnClickListener() { // from class: dev.peanuts.ui.GameUninstall$$ExternalSyntheticLambda4
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i2) {
                GameUninstall.run(activity, strOf, str, str2, str3, str4, arrayList, choiceArr[0], runnable, listSourceFilesOf);
            }
        }).setNegativeButton((CharSequence) NextendoText.CANCEL, (DialogInterface.OnClickListener) null).create();
        alertDialogCreate.setOnShowListener(new DialogInterface.OnShowListener() { // from class: dev.peanuts.ui.GameUninstall$$ExternalSyntheticLambda5
            @Override // android.content.DialogInterface.OnShowListener
            public final void onShow(DialogInterface dialogInterface) {
                GameUninstall.lambda$ask$5(alertDialogCreate, activity, dialogInterface);
            }
        });
        alertDialogCreate.show();
    }

    static /* synthetic */ void lambda$ask$5(AlertDialog alertDialog, Activity activity, DialogInterface dialogInterface) {
        Button button = alertDialog.getButton(-1);
        if (button != null) {
            button.setTextColor(PUi.col(activity, R.color.pn_danger));
        }
        Button button2 = alertDialog.getButton(-2);
        if (button2 != null) {
            button2.requestFocus();
        }
    }

        public static void run(final Activity activity, final String str, final String str2, String str3, final String str4, final String str5, final List<File> list, final Choice choice, Runnable runnable, final List<File> list2) {
        if (choice.neverAsk) {
            PeanutsPrefs.uninstallAskSave(activity, false);
            PeanutsPrefs.uninstallSaveDefault(activity, choice.deleteYes);
        }
        if (runnable != null) {
            runnable.run();
        }
        String strBusyWhy = GamePagePort.busyWhy(activity, str2);
        if (strBusyWhy != null) {
            Toasts.makeText(activity, strBusyWhy, 1).show();
            return;
        }
        final AlertDialog alertDialogShow = new Sheet(activity).setMessage((CharSequence) ("正在卸载 " + str + "…")).setCancelable(false).show();
        final boolean z = choice.deleteYes;
        final boolean z2 = choice.deleteSources;
        new Thread(new Runnable() { // from class: dev.peanuts.ui.GameUninstall$$ExternalSyntheticLambda6
            @Override // java.lang.Runnable
            public final void run() {
                GameUninstall.lambda$run$7(choice, activity, str2, str4, str5, z, list, list2, z2, str, alertDialogShow);
            }
        }, "peanuts-uninstall").start();
    }

    static /* synthetic */ void lambda$run$7(Choice choice, final Activity activity, String str, String str2, String str3, boolean z, List list, List list2, boolean z2, String str4, final AlertDialog alertDialog) {
        ArrayList arrayList;
        ArrayList arrayList2;
        LinkedHashMap<String, Long> linkedHashMap = new LinkedHashMap<>();
        ArrayList arrayList3 = new ArrayList();
        ArrayList arrayList4 = new ArrayList();
        if (choice.deleteFetched) {
            arrayList = arrayList3;
            arrayList2 = arrayList4;
            clearDownloads(activity, str, str2, str3, choice.fetched, arrayList, arrayList2);
        } else {
            arrayList = arrayList3;
            arrayList2 = arrayList4;
            arrayList2.add("已保留在线下载和一键载入的金手指。");
        }
        if (z) {
            deleteSaves(activity, str, str2, list, arrayList);
        }
        ArrayList arrayList5 = arrayList;
        ArrayList arrayList6 = arrayList2;
        deleteGame(activity, str, str2, str3, linkedHashMap, arrayList5, arrayList6, list2, z2);
        boolean zRemoveListed = GamePagePort.removeListed(activity, str, str2);
        long jLongValue = 0;
        for (Long v : linkedHashMap.values()) jLongValue += v;
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, Long> entry : linkedHashMap.entrySet()) {
            sb.append("• ").append(entry.getKey()).append("\u3000").append(human(entry.getValue())).append("\n");
        }
        final String str5 = "已卸载 " + str4 + "，释放 " + human(jLongValue) + "。" + (z ? "当前存档位置的存档已清理（旧版本留下的存档副本与备份不受影响）。" : "存档已保留。") + (zRemoveListed ? "" : "\n（此游戏不在列表中，仅删除了文件）") + (arrayList5.isEmpty() ? "" : "\n\n部分内容未能删除：\n" + String.join("\n", arrayList5)) + (arrayList6.isEmpty() ? "" : "\n\n" + String.join("\n", arrayList6));
        final String strTrim = sb.toString().trim();
        new Handler(Looper.getMainLooper()).post(new Runnable() { // from class: dev.peanuts.ui.GameUninstall$$ExternalSyntheticLambda14
            @Override // java.lang.Runnable
            public final void run() {
                GameUninstall.lambda$run$6(alertDialog, activity, strTrim, str5);
            }
        });
    }

    static /* synthetic */ void lambda$run$6(AlertDialog alertDialog, Activity activity, String str, String str2) {
        alertDialog.dismiss();
        if (activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        Sheet title = new Sheet(activity).setTitle((CharSequence) "卸载完成");
        if (!str.isEmpty()) {
            str2 = str2 + "\n\n" + str;
        }
        title.setMessage((CharSequence) str2).setPositiveButton((CharSequence) "确定", (DialogInterface.OnClickListener) null).show();
        Library.rescan(activity);
    }

    private static List<CheatSources.Source> downloads(Activity activity, String str) {
        if (str == null || !str.matches("(?i)[0-9a-f]{16}")) {
            return Collections.emptyList();
        }
        return CheatSources.fetchedSources(CheatsBridge.folder(activity, str));
    }

    private static void clearDownloads(Activity activity, String titleId, String gameDir, String packDir, List<CheatSources.Source> list, List<String> failed, List<String> notes) {
        List<CheatSources.Source> sources;
        if (list != null) sources = list;
        else {
            try { sources = CheatSources.fetchedSources(CheatsBridge.folder(activity, titleId)); }
            catch (Exception e) {
                Log.w("peanuts", "uninstall: cheat cleanup failed", e);
                failed.add("金手指未能完整清理。");
                return;
            }
        }
        if (sources.isEmpty()) return;
        File folder = CheatsBridge.folder(activity, titleId);
        int n = 0;
        for (CheatSources.Source s : sources) {
            try {
                if (CheatSources.removeFetched(folder, s)) n++;
                else failed.add("金手指来源已变化或无法清理：" + s.name);
            } catch (Exception e) {
                Log.w("peanuts", "uninstall: cheat cleanup failed: " + s.name, e);
                failed.add("金手指来源未能清理：" + s.name);
            }
        }
        if (n > 0) notes.add("已清理 " + n + " 个下载或一键载入的金手指来源。");
    }

    private static List<File> otherPacks(Activity activity, String str) {
        String str2;
        String str3;
        ArrayList arrayList = new ArrayList();
        for (String[] strArr : GamePagePort.games(activity)) {
            if (strArr != null && (str2 = strArr[0]) != null && !str2.equalsIgnoreCase(str) && strArr.length >= 4 && (str3 = strArr[3]) != null && !str3.isEmpty()) {
                arrayList.add(new File(strArr[3]));
            }
        }
        return arrayList;
    }

    static List<String> sharingNames(Activity activity, String str, String str2) {
        LibraryScanner.Title next;
        ArrayList arrayList = new ArrayList(GamePagePort.sharingGames(activity, str, str2));
        Iterator<LibraryScanner.Title> it = Library.titlesNow().iterator();
        do {
            if (!it.hasNext()) {
                next = null;
                break;
            }
            next = it.next();
        } while (!next.titleId.equalsIgnoreCase(str));
        if (next != null) {
            Originals.Game gameOriginalsGame = originalsGame(next);
            ArrayList<Originals.Game> arrayList2 = new ArrayList<>();
            HashMap<String, String> map = new HashMap<>();
            for (LibraryScanner.Title title : Library.titlesNow()) {
                arrayList2.add(originalsGame(title));
                String shown = GameNames.of(title.titleId, title.name);
                if (shown != null && !shown.isEmpty()) map.putIfAbsent(title.titleId.toUpperCase(Locale.ROOT), shown);
            }
            for (String str3 : Originals.sharedBy(gameOriginalsGame, arrayList2)) {
                String str4 = (String) map.getOrDefault(str3.toUpperCase(Locale.ROOT), str3);
                if (!arrayList.contains(str4)) {
                    arrayList.add(str4);
                }
            }
        }
        return arrayList;
    }

    private static void deleteSaves(Activity activity, String str, String str2, List<File> list, List<String> list2) {
        ArrayList<File> arrayList = new ArrayList(list);
        File fileAppSaveFolder = GamePagePort.appSaveFolder(activity, str);
        if (fileAppSaveFolder != null && fileAppSaveFolder.isDirectory()) {
            arrayList.add(fileAppSaveFolder);
        }
        for (File file : arrayList) {
            if (file.isDirectory()) {
                String strSaveContainerWhy = Originals.saveContainerWhy(file, str);
                if (strSaveContainerWhy != null) {
                    list2.add("存档文件夹 " + file.getPath() + " 像是公共容器（" + strSaveContainerWhy + "），已保留，没有清理");
                } else {
                    File parentFile = file.getParentFile();
                    File[] fileArrListFiles = parentFile == null ? null : parentFile.listFiles();
                    if (fileArrListFiles != null) {
                        boolean zSavePending = Originals.savePending(parentFile, file.getName());
                        for (File file2 : fileArrListFiles) {
                            String name = file2.getName();
                            if (!Originals.isSaveSibling(name, file.getName(), zSavePending)) {
                                if (Originals.isSaveWorkSibling(name, file.getName())) {
                                    list2.add("已保留 " + file2.getPath() + "：存档旁没有进行中的恢复标记，它可能是你自己的备份");
                                }
                            } else if (file2.isDirectory()) {
                                if (!deleteTree(file2)) {
                                    list2.add("未能全部删除：" + file2.getPath());
                                }
                            } else if (file2.isFile() && !file2.delete() && file2.exists()) {
                                list2.add("未能删除：" + file2.getPath());
                            }
                        }
                    }
                }
            }
        }
    }

    private static void deleteGame(Activity activity, String titleId, String gameDir, String packDir, Map<String, Long> sizes, List<String> failed, List<String> notes, List<File> originals, boolean deleteOriginals) {
        LibraryScanner.Title title = null;
        for (LibraryScanner.Title t : Library.titlesNow()) {
            if (t.titleId.equalsIgnoreCase(titleId)) { title = t; break; }
        }
        boolean noSharing = sharingNames(activity, titleId, gameDir).isEmpty();
        Set<String> usedByOthers = new HashSet<>();
        for (LibraryScanner.Title t : Library.titlesNow()) {
            if (!t.titleId.equalsIgnoreCase(titleId)) usedByOthers.addAll(Originals.inUseOfGame(originalsGame(t)));
        }
        List<File> sources = originals != null ? originals : sourceFilesOf(activity, titleId, gameDir, packDir);
        Set<String> sourceSet = new HashSet<>();
        for (File f : sources) if (f != null) sourceSet.add(Originals.canon(f));
        boolean wipeHome = noSharing;
        if (title != null && title.base != null) {
            if (!noSharing) {
                notes.add("本体文件与其他游戏共用，已保留：" + title.base.file.getPath());
            } else if (title.base.isDirect()) {
                List<String> refs = new ArrayList<>(NspDirect.referencedFiles(title.base.file));
                if (usedInside(usedByOthers, title.base.file)) notes.add("直读目录里有别的游戏正在使用的文件，已保留：" + title.base.file.getPath());
                else if (safeToWipeDirect(title.base.file)) deleteOne(title.base.file, "游戏本体（直读目录）", sizes, failed);
                else notes.add("已保留直读目录（里面有不属于本游戏的内容）：" + title.base.file.getPath());
                if (deleteOriginals) {
                    for (String r : refs) {
                        File f = new File(r);
                        if (sourceSet.contains(Originals.canon(f)) && !usedByOthers.contains(Originals.canon(f))) deleteOne(f, "原始游戏文件（直读所用）", sizes, failed);
                    }
                }
            } else {
                if (title.base.isNup()) {
                    deleteOne(title.base.file, "游戏本体（.nup）", sizes, failed);
                    if (deleteOriginals) {
                        for (LibraryScanner.Source src : title.originals) {
                            if (sourceSet.contains(Originals.canon(src.file)) && !usedByOthers.contains(Originals.canon(src.file))) deleteOne(src.file, "原始游戏文件", sizes, failed);
                        }
                    }
                } else if (title.base.isDump()) {
                    deleteOne(new File(title.base.file, titleId + "-work"), "工作目录", sizes, failed);
                    if (usedInside(usedByOthers, title.base.file)) notes.add("转储文件夹里有别的游戏正在使用的文件，已保留：" + title.base.file.getPath());
                    else if (safeToWipeHome(title.base.file, titleId)) deleteOne(title.base.file, "游戏本体（转储）", sizes, failed);
                    else notes.add("已保留转储文件夹（里面有不属于本游戏的内容）：" + title.base.file.getPath());
                } else {
                    deleteOne(title.base.file, "游戏本体（转储）", sizes, failed);
                }
                if (noSharing) {
                    for (LibraryScanner.Source src : title.updates) deleteListedSource(src.file, deleteOriginals, sourceSet, usedByOthers, "更新文件", sizes, failed);
                    for (LibraryScanner.Source src : title.dlcs) deleteListedSource(src.file, deleteOriginals, sourceSet, usedByOthers, "DLC 文件", sizes, failed);
                }
            }
        }
        if (title != null && title.home != null) {
            deleteOne(new File(title.home, titleId + "-work"), "工作目录", sizes, failed);
            File[] inHome = title.home.listFiles();
            if (inHome != null) for (File f : inHome) if (f.isDirectory() && Originals.isModWorkDir(f.getName(), titleId)) deleteOne(f, "工作目录（含 Mod 版本）", sizes, failed);
            if (wipeHome && !usedInside(usedByOthers, title.home) && safeToWipeHome(title.home, titleId)) {
                deleteOne(title.home, "游戏文件夹", sizes, failed);
            } else {
                List<String> kept = new ArrayList<>();
                if (inHome != null) for (File f : inHome) if (Originals.isPlayerData(f.getName())) kept.add(f.getName());
                if (!kept.isEmpty()) notes.add("已保留 " + title.home.getPath() + " 里的 Mod / SD 卡数据（" + String.join("、", kept) + "）");
            }
        }
        if (gameDir != null && noSharing) {
            File f = new File(gameDir);
            if (!f.isDirectory()) deleteOne(f, GamePagePort.isNup(f) ? "游戏本体（.nup）" : "游戏文件", sizes, failed);
        }
        if (packDir != null && !Originals.packSharedByOthers(new File(packDir), otherPacks(activity, titleId))) {
            deleteOne(new File(packDir), "构建产物（游戏包）", sizes, failed);
        } else if (packDir != null) {
            notes.add("构建产物（游戏包）与其他游戏共用，已保留：" + packDir);
        }
        deleteOne(AppStorage.pack(activity, titleId), "构建产物（应用内游戏包）", sizes, failed);
        for (File f : GamePagePort.appVariantPacks(activity, titleId)) deleteOne(f, "构建产物（含 Mod 版本）", sizes, failed);
        LinkedHashSet<String> buildDirs = new LinkedHashSet<>();
        String upper = titleId == null ? "" : titleId.toUpperCase(Locale.ROOT);
        for (File f : PeanutsPrefs.buildGameDirs(activity, titleId)) if (f != null) buildDirs.add(Originals.canon(f));
        String modBuild = "构建产物（含 Mod 版本）";
        for (String path : buildDirs) {
            File dir = new File(path);
            if (!dir.isDirectory() || !dir.getName().equals(upper)) continue;
            File[] files = dir.listFiles();
            if (files == null) { notes.add("读不了 " + dir.getPath() + " 里的内容，已原样保留"); continue; }
            List<List<String>> cls = Originals.classifyGameDir(files, upper);
            ArrayList<String> kept = new ArrayList<>(cls.get(1));
            for (File f : files) {
                if (f.isDirectory()) {
                    boolean stale = Originals.isStaleBuildTemp(f.getName());
                    if (stale || Originals.isModBuildArtifact(f.getName(), upper)) {
                        deleteOne(f, stale ? "过期的构建临时目录" : modBuild, sizes, failed);
                        kept.remove(f.getName());
                    }
                }
            }
            boolean deletedNupWhileShared = false;
            for (String name : cls.get(0)) {
                if (!noSharing && name.toLowerCase(Locale.ROOT).endsWith(".nup")) deletedNupWhileShared = true;
                deleteOne(new File(dir, name), "构建产物（" + name + "）", sizes, failed);
            }
            if (!kept.isEmpty()) {
                notes.add("已保留 " + dir.getPath() + " 里的非构建内容（" + String.join("、", kept) + "）");
            } else if (!deletedNupWhileShared) {
                if (usedInside(usedByOthers, dir)) notes.add("构建目录里有别的游戏正在使用的文件，已保留：" + dir.getPath());
                else deleteOne(dir, "构建目录", sizes, failed);
            }
        }
        deleteOne(new File(new File(activity.getNoBackupFilesDir(), "reuse"), upper), "构建缓存", sizes, failed);
        deleteOne(new File(new File(activity.getFilesDir(), "aoc"), upper), "DLC 链接", sizes, failed);
        File ext = activity.getExternalFilesDir(null);
        if (ext == null) ext = activity.getFilesDir();
        File[] logs = new File(ext, "logs").listFiles();
        if (logs != null) for (File f : logs) if (f.getName().startsWith(titleId + "-")) deleteOne(f, "日志", sizes, failed);
        deleteOne(new File(PeanutsPrefs.iconsDir(activity), upper + ".png"), "封面图标", sizes, failed);
        deleteOne(new File(new File(activity.getFilesDir(), "peanuts-pictures"), upper), "自定义封面", sizes, failed);
        GamePagePort.forgetTitle(activity, titleId);
        if (deleteOriginals) {
            if (sources.isEmpty()) return;
            notes.add("原始游戏文件已按勾选删除（要再玩需重新准备这些文件）。");
            return;
        }
        if (sources.isEmpty()) return;
        StringBuilder sb = new StringBuilder();
        long bytes = 0;
        for (File f : sources) {
            if (f != null && f.exists()) {
                bytes += f.isFile() ? f.length() : 0L;
                if (sb.length() > 0) sb.append("、");
                sb.append(f.getName());
            }
        }
        if (sb.length() > 0) notes.add("原始游戏文件已保留（" + human(bytes) + "）：" + sb + "。不需要时可直接在文件管理器里删掉。");
    }

    private static boolean safeToWipeHome(File file, String str) {
        File[] fileArrListFiles = file.listFiles();
        if (fileArrListFiles == null) {
            return false;
        }
        String strQuote = Pattern.quote(str);
        for (File file2 : fileArrListFiles) {
            String name = file2.getName();
            if (!name.equals(NoMedia.FILE) && ((!file2.isDirectory() || (!name.equals(str + "-work") && !name.matches("(?i)" + strQuote))) && ((!file2.isDirectory() || !Originals.isModWorkDir(name, str)) && ((!file2.isFile() || !name.matches("(?i)" + strQuote + "\\.(png|jpg|jpeg|webp)")) && ((!file2.isFile() || ((!name.endsWith(".tsv") && !name.endsWith(".json")) || name.length() > 96 || !name.matches("(?i).*" + strQuote + ".*"))) && (!file2.isDirectory() || !Originals.isDumpLayoutEntry(file, file2))))))) {
                return false;
            }
        }
        return true;
    }

    static boolean safeToWipeDirect(File file) {
        File[] fileArrListFiles = file.listFiles();
        if (fileArrListFiles == null) {
            return false;
        }
        for (File file2 : fileArrListFiles) {
            String name = file2.getName();
            if (!name.equals(NoMedia.FILE) && ((!file2.isFile() || (!name.equals(NspDirect.MANIFEST) && !name.equals("nsp-direct.tsv.partial"))) && ((!file2.isDirectory() || !name.equals(".staging")) && (!file2.isDirectory() || ((!name.equals("base") && !name.equals("updates")) || !Originals.isDumpLayoutEntry(file, file2)))))) {
                return false;
            }
        }
        return true;
    }

    private static boolean usedInside(Set<String> set, File file) {
        if (set != null && file != null) {
            String strCanon = Originals.canon(file);
            if (strCanon.isEmpty()) {
                return false;
            }
            for (String str : set) {
                if (str != null && str.startsWith(strCanon + File.separator)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static void deleteListedSource(File file, boolean z, Set<String> set, Set<String> set2, String str, Map<String, Long> map, List<String> list) {
        if (file == null) {
            return;
        }
        String strCanon = Originals.canon(file);
        if (set2.contains(strCanon)) {
            return;
        }
        if (GamePagePort.isNup(file) || (z && set.contains(strCanon))) {
            deleteOne(file, str, map, list);
        }
    }

    private static List<File> sourceFilesOf(Activity activity, String str, String str2, String str3) {
        LibraryScanner.Title next;
        Iterator<LibraryScanner.Title> it = Library.titlesNow().iterator();
        do {
            if (!it.hasNext()) {
                next = null;
                break;
            }
            next = it.next();
        } while (!next.titleId.equalsIgnoreCase(str));
        if (next == null) {
            return new ArrayList();
        }
        Originals.Game gameOriginalsGame = originalsGame(next);
        return Originals.sourceFiles(gameOriginalsGame, originalsGames(str, gameOriginalsGame));
    }

    private static void deleteOne(File file, String str, Map<String, Long> map, List<String> list) {
        if (file != null) {
            if (file.exists() || isSymlink(file)) {
                long jSizeOf = sizeOf(file);
                if (!(file.isDirectory() ? deleteTree(file) : file.delete())) {
                    if (!file.exists() || list == null) {
                        return;
                    }
                    list.add("未能全部删除：" + file.getPath());
                    return;
                }
                if (map == null || jSizeOf <= 0) {
                    return;
                }
                if (str == null) {
                    str = "其他";
                }
                map.merge(str, Long.valueOf(jSizeOf), new BiFunction() { // from class: dev.peanuts.ui.GameUninstall$$ExternalSyntheticLambda13
                    @Override // java.util.function.BiFunction
                    public final Object apply(Object obj, Object obj2) {
                        return Long.valueOf(Long.sum(((Long) obj).longValue(), ((Long) obj2).longValue()));
                    }
                });
            }
        }
    }

    private static boolean isSymlink(File file) {
        try {
            return Files.isSymbolicLink(file.toPath());
        } catch (RuntimeException unused) {
            return false;
        }
    }

    private static boolean deleteTree(File file) {
        try {
            Files.walkFileTree(file.toPath(), new SimpleFileVisitor<Path>() { // from class: dev.peanuts.ui.GameUninstall.1
                @Override // java.nio.file.SimpleFileVisitor, java.nio.file.FileVisitor
                public FileVisitResult visitFile(Path path, BasicFileAttributes basicFileAttributes) throws IOException {
                    Files.deleteIfExists(path);
                    return FileVisitResult.CONTINUE;
                }

                @Override // java.nio.file.SimpleFileVisitor, java.nio.file.FileVisitor
                public FileVisitResult postVisitDirectory(Path path, IOException iOException) throws IOException {
                    if (iOException != null) {
                        throw iOException;
                    }
                    Files.deleteIfExists(path);
                    return FileVisitResult.CONTINUE;
                }
            });
            return true;
        } catch (IOException | RuntimeException unused) {
            return false;
        }
    }

    private static long sizeOf(File file) {
        if (file == null || !file.exists()) {
            return 0L;
        }
        if (file.isFile()) {
            return file.length();
        }
        final long[] jArr = {0};
        try {
            Files.walkFileTree(file.toPath(), new SimpleFileVisitor<Path>() { // from class: dev.peanuts.ui.GameUninstall.2
                @Override // java.nio.file.SimpleFileVisitor, java.nio.file.FileVisitor
                public FileVisitResult visitFile(Path path, BasicFileAttributes basicFileAttributes) {
                    if (basicFileAttributes.isRegularFile()) {
                        long[] jArr2 = jArr;
                        jArr2[0] = jArr2[0] + basicFileAttributes.size();
                    }
                    return FileVisitResult.CONTINUE;
                }

                @Override // java.nio.file.SimpleFileVisitor, java.nio.file.FileVisitor
                public FileVisitResult visitFileFailed(Path path, IOException iOException) {
                    return FileVisitResult.CONTINUE;
                }
            });
        } catch (IOException unused) {
        }
        return jArr[0];
    }

    static String human(long j) {
        return j >= 1024 ? BuildLogBundle.size(j) : j + " B";
    }

    public static void afterBuild(final Activity activity, final String str, String str2) {
        try {
            int iAfterBuildMode = Originals.afterBuildMode(PeanutsPrefs.buildDoneAskOriginal(activity), PeanutsPrefs.buildDoneOriginalDefault(activity));
            if (iAfterBuildMode == 0) {
                return;
            }
            final List<File> listDeletableOriginals = deletableOriginals(activity, str);
            if (listDeletableOriginals.isEmpty()) {
                return;
            }
            if (iAfterBuildMode == 2) {
                deleteOriginalsNow(activity, str, listDeletableOriginals);
                return;
            }
            Sheet.Body body = new Sheet.Body(activity);
            StringBuilder sb = new StringBuilder();
            long length = 0;
            for (File file : listDeletableOriginals) {
                length += file.length();
                sb.append("• ").append(file.getName()).append("（").append(human(file.length())).append("）\n");
            }
            body.text("构建完成！游戏现在从构建产物启动，并保留它自己的游戏文件（.nup）；下面这些是用来生成它的原始文件（本体原件、升补包与 DLC），删掉后游戏照常能玩、能重新构建，但之后要添加游戏更新或 DLC 时会重新用到它们。删除后无法恢复。");
            body.note(sb.toString().trim() + "\n\n共 " + human(length));
            final Choice[] choiceArr = {new Choice()};
            final AlertDialog[] alertDialogArr = new AlertDialog[1];
            final CheckBox checkBox = new CheckBox(activity);
            checkBox.setText("删除这些原始游戏文件（本体原件、升补包、DLC）");
            checkBox.setChecked(false);
            checkBox.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: dev.peanuts.ui.GameUninstall$$ExternalSyntheticLambda7
                @Override // android.widget.CompoundButton.OnCheckedChangeListener
                public final void onCheckedChanged(CompoundButton compoundButton, boolean z) {
                    GameUninstall.lambda$afterBuild$8(choiceArr, alertDialogArr, compoundButton, z);
                }
            });
            body.under(checkBox);
            CheckBox checkBox2 = new CheckBox(activity);
            checkBox2.setText("以后构建完成都不要再问原始游戏文件（可在 设置 › 游戏库 › 卸载时询问存档／构建后询问删原件 改回来）");
            checkBox2.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: dev.peanuts.ui.GameUninstall$$ExternalSyntheticLambda8
                @Override // android.widget.CompoundButton.OnCheckedChangeListener
                public final void onCheckedChanged(CompoundButton compoundButton, boolean z) {
                    choiceArr[0].neverAsk = z;
                }
            });
            body.under(checkBox2);
            final AlertDialog alertDialogCreate = PUi.sheet(activity, "删除原始游戏文件？", body).setPositiveButton((CharSequence) "删除", new DialogInterface.OnClickListener() { // from class: dev.peanuts.ui.GameUninstall$$ExternalSyntheticLambda9
                @Override // android.content.DialogInterface.OnClickListener
                public final void onClick(DialogInterface dialogInterface, int i) {
                    GameUninstall.lambda$afterBuild$10(choiceArr, activity, str, listDeletableOriginals, dialogInterface, i);
                }
            }).setNegativeButton((CharSequence) "保留", new DialogInterface.OnClickListener() { // from class: dev.peanuts.ui.GameUninstall$$ExternalSyntheticLambda10
                @Override // android.content.DialogInterface.OnClickListener
                public final void onClick(DialogInterface dialogInterface, int i) {
                    GameUninstall.lambda$afterBuild$11(choiceArr, activity, dialogInterface, i);
                }
            }).create();
            alertDialogArr[0] = alertDialogCreate;
            alertDialogCreate.setOnShowListener(new DialogInterface.OnShowListener() { // from class: dev.peanuts.ui.GameUninstall$$ExternalSyntheticLambda11
                @Override // android.content.DialogInterface.OnShowListener
                public final void onShow(DialogInterface dialogInterface) {
                    GameUninstall.lambda$afterBuild$12(alertDialogCreate, activity, checkBox, dialogInterface);
                }
            });
            alertDialogCreate.show();
        } catch (RuntimeException unused) {
        }
    }

    static /* synthetic */ void lambda$afterBuild$8(Choice[] choiceArr, AlertDialog[] alertDialogArr, CompoundButton compoundButton, boolean z) {
        Button button;
        choiceArr[0].deleteYes = z;
        AlertDialog alertDialog = alertDialogArr[0];
        if (alertDialog == null || (button = alertDialog.getButton(-1)) == null) {
            return;
        }
        button.setEnabled(z);
    }

    static /* synthetic */ void lambda$afterBuild$10(Choice[] choiceArr, Activity activity, String str, List list, DialogInterface dialogInterface, int i) {
        if (choiceArr[0].deleteYes) {
            if (choiceArr[0].neverAsk) {
                PeanutsPrefs.buildDoneAskOriginal(activity, false);
                PeanutsPrefs.buildDoneOriginalDefault(activity, true);
            }
            deleteOriginalsNow(activity, str, list);
        }
    }

    static /* synthetic */ void lambda$afterBuild$11(Choice[] choiceArr, Activity activity, DialogInterface dialogInterface, int i) {
        if (choiceArr[0].neverAsk) {
            PeanutsPrefs.buildDoneAskOriginal(activity, false);
            PeanutsPrefs.buildDoneOriginalDefault(activity, false);
        }
    }

    static /* synthetic */ void lambda$afterBuild$12(AlertDialog alertDialog, Activity activity, CheckBox checkBox, DialogInterface dialogInterface) {
        Button button = alertDialog.getButton(-1);
        if (button != null) {
            button.setTextColor(PUi.col(activity, R.color.pn_danger));
            button.setEnabled(checkBox.isChecked());
        }
        Button button2 = alertDialog.getButton(-2);
        if (button2 != null) {
            button2.requestFocus();
        }
    }

    static Originals.Game originalsGame(LibraryScanner.Title title) {
        Originals.Game game = new Originals.Game();
        if (title != null) {
            game.titleId = title.titleId;
            if (title.base != null) {
                game.base = title.base.file;
                game.baseNup = title.base.isNup();
            }
            for (LibraryScanner.Source source : title.originals) {
                game.originals.add(new Originals.Item(source.file, source.isNup()));
            }
            for (LibraryScanner.Source source2 : title.updates) {
                game.updates.add(new Originals.Item(source2.file, source2.isNup()));
            }
            for (LibraryScanner.Source source3 : title.dlcs) {
                game.dlcs.add(new Originals.Item(source3.file, source3.isNup()));
            }
        }
        return game;
    }

    private static List<Originals.Game> originalsGames(String str, Originals.Game game) {
        ArrayList arrayList = new ArrayList();
        for (LibraryScanner.Title title : Library.titlesNow()) {
            if (game == null || !title.titleId.equalsIgnoreCase(str)) {
                arrayList.add(originalsGame(title));
            } else {
                arrayList.add(game);
            }
        }
        if (game != null && arrayList.isEmpty()) {
            arrayList.add(game);
        }
        return arrayList;
    }

    private static List<File> deletableOriginals(Activity activity, String str) {
        LibraryScanner.Title next;
        Iterator<LibraryScanner.Title> it = Library.titlesNow().iterator();
        do {
            if (!it.hasNext()) {
                next = null;
                break;
            }
            next = it.next();
        } while (!next.titleId.equalsIgnoreCase(str));
        if (next == null) {
            return new ArrayList();
        }
        Originals.Game gameOriginalsGame = originalsGame(next);
        return Originals.deletable(gameOriginalsGame, originalsGames(str, gameOriginalsGame));
    }

    private static void deleteOriginalsNow(final Activity activity, final String str, final List<File> list) {
        if (list == null || list.isEmpty()) {
            return;
        }
        final AlertDialog alertDialogShow = new Sheet(activity).setMessage((CharSequence) "正在删除原始游戏文件…").setCancelable(false).show();
        new Thread(new Runnable() { // from class: dev.peanuts.ui.GameUninstall$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                GameUninstall.lambda$deleteOriginalsNow$14(str, activity, list, alertDialogShow);
            }
        }, "peanuts-free-originals").start();
    }

    static /* synthetic */ void lambda$deleteOriginalsNow$14(String str, final Activity activity, List list, final AlertDialog alertDialog) {
        LibraryScanner.Title next;
        Iterator<LibraryScanner.Title> it = Library.titlesNow().iterator();
        do {
            if (!it.hasNext()) {
                next = null;
                break;
            }
            next = it.next();
        } while (!next.titleId.equalsIgnoreCase(str));
        if (next != null && next.base != null) {
            LibraryScanner.icon(activity, next);
        }
        Originals.Game gameOriginalsGame = originalsGame(next);
        final boolean z = next != null && Originals.stillSafe(gameOriginalsGame, originalsGames(str, gameOriginalsGame), list);
        final ArrayList arrayList = new ArrayList();
        long j = 0;
        if (z) {
            Iterator it2 = list.iterator();
            while (it2.hasNext()) {
                File file = (File) it2.next();
                long length = file.length();
                if (file.delete()) {
                    j += length;
                } else {
                    arrayList.add(file.getName());
                }
            }
        }
        final long j2 = j;
        new Handler(Looper.getMainLooper()).post(new Runnable() { // from class: dev.peanuts.ui.GameUninstall$$ExternalSyntheticLambda12
            @Override // java.lang.Runnable
            public final void run() {
                GameUninstall.lambda$deleteOriginalsNow$13(alertDialog, activity, z, j2, arrayList);
            }
        });
    }

    static /* synthetic */ void lambda$deleteOriginalsNow$13(AlertDialog alertDialog, Activity activity, boolean z, long j, List list) {
        alertDialog.dismiss();
        if (activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        if (!z) {
            Toasts.makeText(activity, "没有删除任何原始游戏文件：游戏文件刚刚发生了变化（.nup 不在原处、已清空，或其中有文件正被直接读取）。请重新扫描后再试。", 1).show();
        } else {
            Toasts.makeText(activity, "已删除原始游戏文件，释放 " + human(j) + (list.isEmpty() ? "" : "；未能删除：" + String.join("、", list)), 1).show();
        }
        Library.rescan(activity);
    }
}
