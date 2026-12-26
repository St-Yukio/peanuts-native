package dev.peanuts.build;

import dev.peanuts.NoMedia;
import java.io.File;
import java.io.FilenameFilter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class Originals {
    public static final int AFTER_BUILD_ASK = 1;
    public static final int AFTER_BUILD_DELETE = 2;
    public static final int AFTER_BUILD_KEEP = 0;
    public static final String UNREADABLE = "<unreadable>";
    static final String[] SAVE_WORK_SIBLINGS = {".new", ".re", ".work", ".old", ".restore"};
    static final String[] SAVE_PEND_MARKERS = {".pend1", ".pend2"};
    static final String[] SAVE_JOURNAL_MARKERS = {".pend1", ".pend2", ".restore-set"};
    private static final List<String> DUMP_SECTIONS = Arrays.asList("exefs", "romfs", "control", "meta", "logo");
    private static final List<String> DUMP_ADDON_DIRS = Arrays.asList("dlc", "addons");
    private static final Pattern MOD_VARIANT_DIR = Pattern.compile("mod-[0-9a-f]{6,}");
    private static final Pattern MOD_VARIANT_ID = Pattern.compile("([0-9A-Fa-f]{16})-mod-[0-9a-f]{6,}");
    private static final Pattern STALE_INCOMING = Pattern.compile("\\.incoming-\\d{8}-\\d{6}");
    private static final Pattern STALE_OLD_PACK = Pattern.compile("pack\\.old-\\d{8}-\\d{6}");

    public static int afterBuildMode(boolean z, boolean z2) {
        if (z) {
            return 1;
        }
        return z2 ? 2 : 0;
    }

    private Originals() {
    }

    public static final class Item {
        public final File file;
        public final boolean nup;

        public Item(File file, boolean z) {
            this.file = file;
            this.nup = z;
        }
    }

    public static final class Game {
        public File base;
        public boolean baseNup;
        public String titleId;
        public List<Item> originals = new ArrayList();
        public List<Item> updates = new ArrayList();
        public List<Item> dlcs = new ArrayList();

        public Game() {
        }

        public Game(String str) {
            this.titleId = str;
        }
    }

    public static List<File> deletable(Game game, List<Game> list) {
        ArrayList arrayList = new ArrayList();
        if (game != null && game.base != null && game.baseNup && game.base.isFile() && game.base.length() != 0) {
            String strCanon = canon(game.base);
            LinkedHashSet linkedHashSet = new LinkedHashSet();
            if (list != null) {
                Iterator<Game> it = list.iterator();
                while (it.hasNext()) {
                    linkedHashSet.addAll(inUseOf(it.next(), game));
                }
            }
            LinkedHashSet linkedHashSet2 = new LinkedHashSet();
            for (Item item : concat(game.originals, game.updates, game.dlcs)) {
                if (item != null && item.file != null && !item.nup) {
                    File file = item.file;
                    if (file.isFile() && file.length() != 0) {
                        String strCanon2 = canon(file);
                        if (!strCanon2.equals(strCanon) && !linkedHashSet.contains(strCanon2) && linkedHashSet2.add(strCanon2)) {
                            arrayList.add(file);
                        }
                    }
                }
            }
        }
        return arrayList;
    }

    public static List<File> sourceFiles(Game game, List<Game> list) {
        if (game == null || game.base == null) {
            return new ArrayList();
        }
        if (game.baseNup) {
            return deletable(game, list);
        }
        if (!NspDirect.isDirect(game.base)) {
            return new ArrayList();
        }
        LinkedHashSet linkedHashSet = new LinkedHashSet();
        if (list != null) {
            for (Game game2 : list) {
                if (game2 != null && game2 != game && !sameId(game2.titleId, game.titleId)) {
                    linkedHashSet.addAll(inUseOf(game2, null));
                }
            }
        }
        ArrayList arrayList = new ArrayList();
        LinkedHashSet linkedHashSet2 = new LinkedHashSet();
        Iterator<String> it = NspDirect.referencedFiles(game.base).iterator();
        while (it.hasNext()) {
            File file = new File(it.next());
            if (file.isFile() && file.length() != 0) {
                String strCanon = canon(file);
                if (!linkedHashSet.contains(strCanon) && linkedHashSet2.add(strCanon)) {
                    arrayList.add(file);
                }
            }
        }
        return arrayList;
    }

    public static boolean stillSafe(Game game, List<Game> list, List<File> list2) {
        if (game == null || game.base == null || !game.baseNup || !game.base.isFile() || game.base.length() == 0) {
            return false;
        }
        LinkedHashSet linkedHashSet = new LinkedHashSet();
        Iterator<File> it = deletable(game, list).iterator();
        while (it.hasNext()) {
            linkedHashSet.add(canon(it.next()));
        }
        for (File file : list2) {
            if (file != null && file.exists() && !linkedHashSet.contains(canon(file))) {
                return false;
            }
        }
        return true;
    }

    public static boolean baseShared(Game game, List<Game> list) {
        if (game != null && game.base != null) {
            String strCanon = canon(game.base);
            if (list == null) {
                return false;
            }
            for (Game game2 : list) {
                if (game2 != null && game2.base != null && game2 != game && !sameId(game2.titleId, game.titleId) && strCanon.equals(canon(game2.base))) {
                    return true;
                }
            }
        }
        return false;
    }

    public static List<String> sharedBy(Game game, List<Game> list) {
        ArrayList arrayList = new ArrayList();
        if (game != null && game.base != null && list != null) {
            String strCanon = canon(game.base);
            for (Game game2 : list) {
                if (game2 != null && game2.base != null && game2 != game && game2.titleId != null && !sameId(game2.titleId, game.titleId) && strCanon.equals(canon(game2.base)) && !arrayList.contains(game2.titleId)) {
                    arrayList.add(game2.titleId);
                }
            }
        }
        return arrayList;
    }

    private static boolean sameId(String str, String str2) {
        return (str == null || str2 == null || !str.equalsIgnoreCase(str2)) ? false : true;
    }

    public static Set<String> inUseOfGame(Game game) {
        return inUseOf(game, null);
    }

    private static Set<String> inUseOf(Game game, Game game2) {
        LinkedHashSet linkedHashSet = new LinkedHashSet();
        if (game == null) {
            return linkedHashSet;
        }
        if (game != game2 && (game2 == null || game2.titleId == null || game.titleId == null || !game.titleId.equalsIgnoreCase(game2.titleId))) {
            if (game.base != null) {
                linkedHashSet.add(canon(game.base));
            }
            for (Item item : concat(game.originals, game.updates, game.dlcs)) {
                if (item != null && item.file != null) {
                    linkedHashSet.add(canon(item.file));
                }
            }
        }
        linkedHashSet.addAll(directRefs(game));
        return linkedHashSet;
    }

    private static Set<String> directRefs(Game game) {
        LinkedHashSet linkedHashSet = new LinkedHashSet();
        if (game != null && game.base != null) {
            Iterator<String> it = NspDirect.referencedFiles(game.base).iterator();
            while (it.hasNext()) {
                linkedHashSet.add(it.next());
            }
        }
        return linkedHashSet;
    }

    public static boolean isSaveSibling(String str, String str2, boolean z) {
        if (str == null || str2 == null || str2.isEmpty()) {
            return false;
        }
        if (str.equals(str2) || str.equals(str2 + ".lock") || str.equals(str2 + "_device")) {
            return true;
        }
        for (String str3 : SAVE_JOURNAL_MARKERS) {
            if (str.equals(str2 + str3)) {
                return true;
            }
        }
        if (z) {
            for (String str4 : SAVE_WORK_SIBLINGS) {
                if (str.equals(str2 + str4)) {
                    return true;
                }
            }
        }
        if (str.startsWith(str2 + "_user_")) {
            String strSubstring = str.substring(str2.length() + "_user_".length());
            if (strSubstring.length() == 32) {
                for (int i = 0; i < 32; i++) {
                    char cCharAt = strSubstring.charAt(i);
                    if ((cCharAt < '0' || cCharAt > '9') && ((cCharAt < 'a' || cCharAt > 'f') && (cCharAt < 'A' || cCharAt > 'F'))) {
                        return false;
                    }
                }
                return true;
            }
        }
        return false;
    }

    public static boolean isSaveSibling(String str, String str2) {
        return isSaveSibling(str, str2, false);
    }

    public static boolean savePending(File file, String str) {
        if (file == null || str == null || str.isEmpty()) {
            return false;
        }
        String[] strArr = {str, str + "_device"};
        for (int i = 0; i < 2; i++) {
            String str2 = strArr[i];
            for (String str3 : SAVE_PEND_MARKERS) {
                if (new File(file, str2 + str3).exists()) {
                    return true;
                }
            }
        }
        return new File(file, str + ".restore-set").exists();
    }

    public static boolean isSaveWorkSibling(String str, String str2) {
        if (str != null && str2 != null && !str2.isEmpty()) {
            for (String str3 : SAVE_WORK_SIBLINGS) {
                if (str.equals(str2 + str3)) {
                    return true;
                }
            }
        }
        return false;
    }

    public static String saveContainerWhy(File file, String str) {
        if (file == null) {
            return null;
        }
        if (NoMedia.isSaveContainerName(file.getName())) {
            return "它的名字是常见的存档容器名（" + file.getName() + "）";
        }
        File[] fileArrListFiles = file.listFiles(f -> f.isDirectory());
        if (fileArrListFiles == null) {
            return null;
        }
        ArrayList<String> arrayList = new ArrayList();
        for (File file2 : fileArrListFiles) {
            if (isTitleId(file2.getName())) {
                arrayList.add(file2.getName());
            }
        }
        if (arrayList.isEmpty()) {
            return null;
        }
        ArrayList arrayList2 = new ArrayList();
        for (String str2 : arrayList) {
            if (str == null || !str2.equalsIgnoreCase(str)) {
                arrayList2.add(str2);
            }
        }
        return !arrayList2.isEmpty() ? "里面有别的游戏的存档：" + String.join("、", arrayList2) : "里面有按标题 ID 分的子目录：" + String.join("、", arrayList);
    }

    private static boolean isTitleId(String str) {
        if (str == null || str.length() != 16) {
            return false;
        }
        for (int i = 0; i < 16; i++) {
            char cCharAt = str.charAt(i);
            if ((cCharAt < '0' || cCharAt > '9') && ((cCharAt < 'a' || cCharAt > 'f') && (cCharAt < 'A' || cCharAt > 'F'))) {
                return false;
            }
        }
        return true;
    }

    public static boolean isDumpLayoutEntry(File file, File file2) {
        if (file != null && file2 != null && file2.exists()) {
            String name = file2.getName();
            if (name.equals(".layout-moves.tsv")) {
                return file2.isFile();
            }
            if (!file2.isDirectory()) {
                return false;
            }
            if (name.equals("base")) {
                return isVersionPackage(file2);
            }
            if (name.equals("updates")) {
                return numberedPackages(file2);
            }
            if (DUMP_ADDON_DIRS.contains(name)) {
                return addonDirs(file2);
            }
            if (name.equals("switch2")) {
                File[] fileArrListFiles = file2.listFiles(f -> f.isDirectory());
                if (fileArrListFiles == null) {
                    return false;
                }
                for (File file3 : fileArrListFiles) {
                    String name2 = file3.getName();
                    if (name2.equals("base")) {
                        if (!isVersionPackage(file3)) {
                            return false;
                        }
                    } else if (!name2.equals("updates") || !numberedPackages(file3)) {
                        return false;
                    }
                }
                return true;
            }
            if (name.equals("program")) {
                File[] fileArrListFiles2 = file2.listFiles(f -> f.isDirectory());
                if (fileArrListFiles2 == null || fileArrListFiles2.length == 0) {
                    return false;
                }
                boolean z = false;
                for (File file4 : fileArrListFiles2) {
                    if (!file4.getName().matches("\\d{1,9}") || (!hasContent(file4) && !hasContent(new File(file4, "program")))) {
                        return false;
                    }
                    if (file4.getName().matches("0+")) {
                        z = true;
                    }
                }
                return z;
            }
            if (name.matches("(?i)program0*[1-9]\\d{0,2}")) {
                return new File(file2, "exefs/main.npdm").isFile();
            }
            if (DUMP_SECTIONS.contains(name) && oneVersion(file) && (!name.equals("exefs") || hasCode(file2))) {
                return true;
            }
        }
        return false;
    }

    private static boolean hasCode(File file) {
        return new File(file, "main").isFile() || new File(file, "main.npdm").isFile();
    }

    private static boolean hasContent(File file) {
        return new File(file, "exefs").isDirectory() || new File(file, "romfs").isDirectory();
    }

    private static boolean oneVersion(File file) {
        return !new File(file, "base").isDirectory() && hasCode(new File(file, "exefs"));
    }

    private static boolean isVersionPackage(File file) {
        String[] strArr = {"", "program/0", "program/0/program"};
        for (int i = 0; i < 3; i++) {
            String str = strArr[i];
            File file2 = str.isEmpty() ? file : new File(file, str);
            File file3 = new File(file2, "exefs");
            if ((file3.isDirectory() && hasCode(file3)) || new File(file2, "romfs").isDirectory() || new File(file2, "control/control.nacp").isFile()) {
                return true;
            }
            String[] list = new File(file2, "meta").list((d, n) -> n.toLowerCase(Locale.ROOT).endsWith(".cnmt"));
            if (list != null && list.length > 0) {
                return true;
            }
        }
        return false;
    }

    private static boolean numberedPackages(File file) {
        File[] fileArrListFiles = file.listFiles();
        if (fileArrListFiles == null) {
            return false;
        }
        for (File file2 : fileArrListFiles) {
            if (!file2.isDirectory() || !file2.getName().matches("\\d{1,18}") || !isVersionPackage(file2)) {
                return false;
            }
        }
        return true;
    }

    private static boolean addonDirs(File file) {
        File[] fileArrListFiles = file.listFiles();
        if (fileArrListFiles == null) {
            return false;
        }
        for (File file2 : fileArrListFiles) {
            if (!file2.isDirectory() || !isTitleId(file2.getName())) {
                return false;
            }
        }
        return true;
    }

    public static boolean isBuildArtifact(String str, String str2) {
        if (str == null || str.isEmpty()) {
            return false;
        }
        if (!str.equals("pack") && !str.equals("direct") && !str.equals("peanuts") && !str.equals(".build.lock") && !str.equals("_清理记录.txt") && !str.equals(NoMedia.FILE)) {
            String lowerCase = str.toLowerCase(Locale.ROOT);
            if (!lowerCase.endsWith(".nup") && !lowerCase.endsWith(".nup.part")) {
                return str2 != null && str.equals(new StringBuilder().append(str2).append("-work").toString());
            }
        }
        return true;
    }

    public static boolean isModBuildArtifact(String str, String str2) {
        return isModVariantDir(str) || isModWorkDir(str, str2);
    }

    public static boolean isModVariantDir(String str) {
        return str != null && MOD_VARIANT_DIR.matcher(str).matches();
    }

    public static boolean isModWorkDir(String str, String str2) {
        if (str == null || !str.endsWith("-work")) {
            return false;
        }
        return isVariantIdOf(str.substring(0, str.length() - "-work".length()), str2);
    }

    public static boolean isVariantIdOf(String str, String str2) {
        if (str != null && str2 != null && str2.matches("[0-9A-Fa-f]{16}")) {
            Matcher matcher = MOD_VARIANT_ID.matcher(str);
            if (matcher.matches() && matcher.group(1).equalsIgnoreCase(str2)) {
                return true;
            }
        }
        return false;
    }

    public static boolean isStaleBuildTemp(String str) {
        if (str != null) {
            return STALE_INCOMING.matcher(str).matches() || STALE_OLD_PACK.matcher(str).matches();
        }
        return false;
    }

    public static boolean isStaleOldPack(String str) {
        return str != null && STALE_OLD_PACK.matcher(str).matches();
    }

    public static boolean isPlayerData(String str) {
        if (str != null) {
            return str.equals("mods") || str.equals("sdcard");
        }
        return false;
    }

    public static List<List<String>> classifyGameDir(File[] fileArr, String str) {
        ArrayList arrayList = new ArrayList();
        ArrayList arrayList2 = new ArrayList();
        if (fileArr == null) {
            arrayList2.add(UNREADABLE);
            return Arrays.asList(arrayList, arrayList2);
        }
        Arrays.sort(fileArr);
        for (File file : fileArr) {
            String name = file.getName();
            if (isBuildArtifact(name, str)) {
                arrayList.add(name);
            } else {
                arrayList2.add(name);
            }
        }
        return Arrays.asList(arrayList, arrayList2);
    }

    public static boolean packSharedByOthers(File file, List<File> list) {
        if (file != null && list != null) {
            String strCanon = canon(file);
            for (File file2 : list) {
                if (file2 != null) {
                    String strCanon2 = canon(file2);
                    if (strCanon2.equals(strCanon) || strCanon2.startsWith(strCanon + File.separator) || strCanon.startsWith(strCanon2 + File.separator)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private static List<Item> concat(List<Item> list, List<Item> list2, List<Item> list3) {
        ArrayList arrayList = new ArrayList(list.size() + list2.size() + list3.size());
        arrayList.addAll(list);
        arrayList.addAll(list2);
        arrayList.addAll(list3);
        return arrayList;
    }

    public static String canon(File file) {
        try {
            return file.getCanonicalPath();
        } catch (IOException unused) {
            return file.getAbsolutePath();
        }
    }
}
