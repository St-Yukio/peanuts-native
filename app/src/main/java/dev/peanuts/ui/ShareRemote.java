package dev.peanuts.ui;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.regex.Pattern;

final class ShareRemote {
    static final String BRANCH = "share-links";
    static final String PATH = "links.json";
    private static final String RAW = "https://raw.githubusercontent.com/notEatOranges/peanuts-native/share-links/links.json";
    static final String REPO = "notEatOranges/peanuts-native";
    private static final String[] JSD = {"https://fastly.jsdelivr.net/gh/notEatOranges/peanuts-native@share-links/links.json", "https://testingcf.jsdelivr.net/gh/notEatOranges/peanuts-native@share-links/links.json", "https://gcore.jsdelivr.net/gh/notEatOranges/peanuts-native@share-links/links.json", "https://jsd.onmicrosoft.cn/gh/notEatOranges/peanuts-native@share-links/links.json"};
    static final Pattern QUARK = Pattern.compile("^https://pan\\.quark\\.cn/s/[0-9a-z]{12}$");
    static final Pattern P115 = Pattern.compile("^https://115cdn\\.com/s/[0-9a-z]+\\?password=[0-9a-z]{4}$");

    private ShareRemote() {
    }

    static List<String> urls() {
        String[] strArr = JSD;
        ArrayList arrayList = new ArrayList(strArr.length + 1);
        arrayList.add(RAW);
        Collections.addAll(arrayList, strArr);
        return Collections.unmodifiableList(arrayList);
    }

    static boolean wellFormed(String str) {
        if (str != null) {
            return QUARK.matcher(str).matches() || P115.matcher(str).matches();
        }
        return false;
    }

    static boolean acceptable(ShareTable shareTable, ShareTable shareTable2) {
        if (shareTable == null || shareTable.count() == 0) {
            return false;
        }
        int iCount = shareTable2 == null ? 0 : shareTable2.count();
        if (iCount > 0 && shareTable.count() * 5 < iCount * 4) {
            return false;
        }
        for (String str : shareTable.rows()) {
            Iterator<String> it = shareTable.drives(str).iterator();
            while (it.hasNext()) {
                if (!wellFormed(shareTable.of(str, it.next()))) {
                    return false;
                }
            }
            if (shareTable.pending(str) && shareTable.drives(str).isEmpty()) {
                return false;
            }
        }
        return true;
    }

    static ShareTable parse(String str, ShareTable.Json json, ShareTable shareTable) {
        if (str != null && !str.isEmpty()) {
            try {
                ShareTable shareTable2 = ShareTable.parse(str, json);
                if (acceptable(shareTable2, shareTable)) {
                    return shareTable2;
                }
            } catch (ShareTable.Bad | RuntimeException unused) {
            }
        }
        return null;
    }

    static boolean same(ShareTable shareTable, ShareTable shareTable2) {
        if (shareTable == shareTable2) {
            return true;
        }
        if (shareTable == null || shareTable2 == null || shareTable.count() != shareTable2.count() || !shareTable.pendingRows().equals(shareTable2.pendingRows())) {
            return false;
        }
        for (String str : shareTable.rows()) {
            List<String> listDrives = shareTable.drives(str);
            if (!listDrives.equals(shareTable2.drives(str))) {
                return false;
            }
            for (String str2 : listDrives) {
                if (!shareTable.of(str, str2).equals(shareTable2.of(str, str2))) {
                    return false;
                }
            }
        }
        return true;
    }
}
