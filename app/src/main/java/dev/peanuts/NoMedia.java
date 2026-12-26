package dev.peanuts;

import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

public final class NoMedia {
    public static final String FILE = ".nomedia";
    private static final Pattern UUID_VOLUME = Pattern.compile("[0-9A-Fa-f]{4}-[0-9A-Fa-f]{4}");
    private static final Pattern HEX16 = Pattern.compile("[0-9A-Fa-f]{16}");
    private static final Pattern WORK_DIR = Pattern.compile("[0-9A-Fa-f]{16}(-mod-[0-9A-Fa-f]+)?-work", 2);
    private static final Set<String> PUBLIC_TOP_DIRS = new HashSet(Arrays.asList("dcim", "pictures", "movies", "music", "podcasts", "ringtones", "alarms", "notifications", "audiobooks", "download", "downloads", "documents", "android"));
    private static final Set<String> SAVE_CONTAINERS = new HashSet(Arrays.asList("save-backups", "saves", "save", "saves-test", "save-seed", "save-import"));

    private NoMedia() {
    }

    public static boolean hide(File file) {
        if (file != null && file.isDirectory() && !isProtectedRoot(file)) {
            File file2 = new File(file, FILE);
            if (file2.exists()) {
                return false;
            }
            try {
                return file2.createNewFile();
            } catch (IOException | SecurityException unused) {
            }
        }
        return false;
    }

    public static File hideSaveContainer(File file) {
        File parentFile;
        if (file != null && (parentFile = file.getParentFile()) != null && isSaveContainerName(parentFile.getName()) && hide(parentFile)) {
            return parentFile;
        }
        return null;
    }

    public static boolean isSaveContainerName(String str) {
        return str != null && SAVE_CONTAINERS.contains(str.toLowerCase(Locale.ROOT));
    }

    public static boolean isTitleIdDir(String str) {
        return str != null && HEX16.matcher(str).matches();
    }

    public static boolean isWorkDirName(String str) {
        return str != null && WORK_DIR.matcher(str).matches();
    }

    public static boolean isProtectedRoot(File file) {
        if (file == null) {
            return true;
        }
        return isProtectedPath(file.getAbsolutePath());
    }

    static boolean isProtectedPath(String str) {
        if (str == null || str.isEmpty()) {
            return true;
        }
        String strReplace = str.replace('\\', '/');
        while (strReplace.length() > 1 && strReplace.endsWith("/")) {
            strReplace = strReplace.substring(0, strReplace.length() - 1);
        }
        if (strReplace.equals("/")) {
            return true;
        }
        if (strReplace.startsWith("/")) {
            strReplace = strReplace.substring(1);
        }
        String[] strArrSplit = strReplace.split("/");
        if (strArrSplit.length == 0) {
            return true;
        }
        int iVolumePrefixLen = volumePrefixLen(strArrSplit);
        if (iVolumePrefixLen > 0) {
            if (strArrSplit.length <= iVolumePrefixLen) {
                return true;
            }
            String lowerCase = strArrSplit[iVolumePrefixLen].toLowerCase(Locale.ROOT);
            int i = iVolumePrefixLen + 1;
            if (strArrSplit.length == i) {
                return PUBLIC_TOP_DIRS.contains(lowerCase);
            }
            if (strArrSplit.length != iVolumePrefixLen + 2 || !"android".equals(lowerCase)) {
                return false;
            }
            String lowerCase2 = strArrSplit[i].toLowerCase(Locale.ROOT);
            return "data".equals(lowerCase2) || "obb".equals(lowerCase2) || "media".equals(lowerCase2);
        }
        if (strArrSplit.length == 1) {
            return true;
        }
        return strArrSplit.length == 2 && ("storage".equalsIgnoreCase(strArrSplit[0]) || "mnt".equalsIgnoreCase(strArrSplit[0]) || "data".equalsIgnoreCase(strArrSplit[0]));
    }

    private static int volumePrefixLen(String[] strArr) {
        String lowerCase = strArr[0].toLowerCase(Locale.ROOT);
        if ("sdcard".equals(lowerCase)) {
            return 1;
        }
        if ("storage".equals(lowerCase)) {
            if (strArr.length >= 2 && "self".equalsIgnoreCase(strArr[1])) {
                return (strArr.length < 3 || !"primary".equalsIgnoreCase(strArr[2])) ? 2 : 3;
            }
            if (strArr.length >= 3 && "emulated".equalsIgnoreCase(strArr[1]) && isDigits(strArr[2])) {
                return 3;
            }
            if (strArr.length >= 2 && UUID_VOLUME.matcher(strArr[1]).matches()) {
                return 2;
            }
            if ((strArr.length >= 2 && "sdcard0".equalsIgnoreCase(strArr[1])) || (strArr.length >= 2 && "sdcard1".equalsIgnoreCase(strArr[1]))) {
                return 2;
            }
        }
        if ("data".equals(lowerCase) && strArr.length >= 3 && "media".equalsIgnoreCase(strArr[1]) && isDigits(strArr[2])) {
            return 3;
        }
        return ("mnt".equals(lowerCase) && strArr.length >= 3 && "media_rw".equalsIgnoreCase(strArr[1])) ? 3 : 0;
    }

    private static boolean isDigits(String str) {
        if (str == null || str.isEmpty()) {
            return false;
        }
        for (int i = 0; i < str.length(); i++) {
            char cCharAt = str.charAt(i);
            if (cCharAt < '0' || cCharAt > '9') {
                return false;
            }
        }
        return true;
    }
}
