package dev.peanuts.mods;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.util.Log;
import dev.peanuts.GameNames;
import dev.peanuts.build.BuildLogBundle;
import dev.peanuts.online.NextendoText;
import dev.peanuts.ui.Feel;
import dev.peanuts.ui.Sheet;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UnsupportedEncodingException;
import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.net.URL;
import java.net.URLEncoder;
import java.net.UnknownHostException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import javax.net.ssl.HttpsURLConnection;

public final class ModFetch {
    static final String[] HOSTS = {"https://fastly.jsdelivr.net/gh/", "https://testingcf.jsdelivr.net/gh/", "https://gcore.jsdelivr.net/gh/", "https://jsd.onmicrosoft.cn/gh/"};
    static final String INDEX_ASSET = "cheats/mod-index.tsv";
    private static final long MAX_ZIP = 167772160;
    static final String REVS_ASSET = "cheats/mod-revs.tsv";
    private static Map<String, List<Entry>> index;
    private static Map<String, String[]> revs;

    public interface Chosen {
        void onChosen(Entry entry);
    }

    public interface Progress {
        void at(long j, long j2);
    }

    private ModFetch() {
    }

    public static final class Entry {
        public final String name;
        public final String path;
        public final String repo;
        public final long size;
        public final String titleId;

        Entry(String str, String str2, String str3, long j, String str4) {
            this.titleId = str;
            this.name = str2;
            this.repo = str3;
            this.size = j;
            this.path = str4;
        }

        public String label() {
            return this.name + "（" + ModFetch.mb(this.size) + "）";
        }
    }

        public static String mb(long j) {
        if (j >= BuildLogBundle.PER_FILE) {
            return String.format(Locale.ROOT, "%.1f MB", Double.valueOf(j / 1048576.0d));
        }
        return Math.max(1L, j / 1024) + " KB";
    }

    static synchronized List<Entry> list(Context context, String str) {
        if (index == null) {
            Map<String, List<Entry>> map = new HashMap<>();
            try {
                for (String line : readAsset(context, INDEX_ASSET).split("\n")) {
                    String[] f = line.split("\t");
                    if (f.length < 5) continue;
                    String tid = f[0].trim().toUpperCase(Locale.ROOT);
                    if (!tid.matches("[0-9A-F]{16}")) continue;
                    long size;
                    try { size = Long.parseLong(f[3].trim()); } catch (NumberFormatException e) { continue; }
                    if (size <= 0 || size > MAX_ZIP) continue;
                    map.computeIfAbsent(tid, k -> new ArrayList<>()).add(new Entry(tid, f[1].trim(), f[2].trim(), size, f[4].trim()));
                }
            } catch (IOException e) {
                Log.w("peanuts", "mods: reading " + INDEX_ASSET + ": " + e);
            }
            index = map;
        }
        String upper = str == null ? "" : str.toUpperCase(Locale.ROOT);
        List<Entry> out = index.get(upper);
        return out == null ? new ArrayList<>() : out;
    }

    public static List<Entry> listAll(Context context, String str) {
        ArrayList arrayList = new ArrayList(list(context, str));
        if (str != null && !str.isEmpty()) {
            HashSet hashSet = new HashSet();
            Iterator it = arrayList.iterator();
            while (it.hasNext()) {
                hashSet.add(((Entry) it.next()).name);
            }
            String strAliasOf = CheatFetch.aliasOf(str);
            if (strAliasOf != null && !strAliasOf.equalsIgnoreCase(str)) {
                for (Entry entry : list(context, strAliasOf)) {
                    if (hashSet.add(entry.name)) {
                        arrayList.add(entry);
                    }
                }
            }
            Iterator<String> it2 = GameNames.siblings(str).iterator();
            while (it2.hasNext()) {
                for (Entry entry2 : list(context, it2.next())) {
                    if (hashSet.add(entry2.name)) {
                        arrayList.add(entry2);
                    }
                }
            }
        }
        return arrayList;
    }

    public static void choose(Activity activity, String str, final Chosen chosen) {
        final List<Entry> listListAll = listAll(activity, str);
        if (listListAll.isEmpty()) {
            AlertDialog alertDialogCreate = new Sheet(activity).setTitle((CharSequence) "没有在线 Mod").setMessage((CharSequence) "在线 Mod 库里还没有这个游戏的 Mod。\n\n这个库目前覆盖一百多个游戏，大多是塞尔达、宝可梦、马力欧这类热门作；其余游戏可以用「文件夹」或「Zip 文件」导入本机已有的 Mod。").setPositiveButton((CharSequence) "确定", (DialogInterface.OnClickListener) null).create();
            Feel.dialog(alertDialogCreate);
            alertDialogCreate.show();
            return;
        }
        String[] strArr = new String[listListAll.size()];
        for (int i = 0; i < listListAll.size(); i++) {
            Entry entry = listListAll.get(i);
            strArr[i] = ModNames.zh(activity, entry.titleId, entry.name) + "（" + mb(entry.size) + ((str == null || entry.titleId.equalsIgnoreCase(str)) ? "" : "，跨区") + "）";
        }
        AlertDialog alertDialogCreate2 = new Sheet(activity).setTitle((CharSequence) ("在线 Mod（" + listListAll.size() + " 个）")).setItems((CharSequence[]) strArr, new DialogInterface.OnClickListener() { // from class: dev.peanuts.mods.ModFetch$$ExternalSyntheticLambda0
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i2) {
                chosen.onChosen((ModFetch.Entry) listListAll.get(i2));
            }
        }).setNegativeButton((CharSequence) NextendoText.CANCEL, (DialogInterface.OnClickListener) null).create();
        Feel.dialog(alertDialogCreate2);
        alertDialogCreate2.show();
    }

    public static void downloadTo(Context context, Entry entry, File file, Progress progress) throws IOException {
        int i = 0;
        String str = null;
        if ("direct".equalsIgnoreCase(entry.repo) || (entry.path != null && entry.path.startsWith("https://"))) {
            String[] strArrSplit = entry.path.split("\\|");
            int length = strArrSplit.length;
            while (i < length) {
                String strTrim = strArrSplit[i].trim();
                if (!strTrim.isEmpty()) {
                    try {
                        get(strTrim, file, progress, 0L);
                        return;
                    } catch (IOException | RuntimeException e) {
                        String strWhy = why(e);
                        file.delete();
                        str = strWhy;
                    }
                }
                i++;
            }
            if (str == null) {
                str = "直链地址无效。";
            }
            throw new IOException(str);
        }
        String strRev = rev(context, entry.repo);
        String strBranch = branch(context, entry.repo);
        String[] strArr = HOSTS;
        int length2 = strArr.length;
        String strWhy2 = null;
        while (i < length2) {
            String str2 = strArr[i];
            try {
                get(str2 + entry.repo + "@" + strRev + "/" + entry.path, file, progress, entry.size, strBranch == null ? null : str2 + entry.repo + "@" + strBranch + "/" + entry.path);
                return;
            } catch (IOException | RuntimeException e2) {
                strWhy2 = why(e2);
                file.delete();
                i++;
            }
        }
        try {
            get("https://raw.githubusercontent.com/" + entry.repo + "/" + strRev + "/" + encodePath(entry.path), file, progress, entry.size, strBranch != null ? "https://raw.githubusercontent.com/" + entry.repo + "/" + strBranch + "/" + encodePath(entry.path) : null);
        } catch (IOException | RuntimeException e3) {
            if (strWhy2 == null) {
                strWhy2 = why(e3);
            }
            file.delete();
            if (strWhy2 == null) {
                strWhy2 = "连不上 Mod 库。";
            }
            throw new IOException(strWhy2);
        }
    }

    private static String encodePath(String str) {
        StringBuilder sb = new StringBuilder(str.length() + 24);
        for (String str2 : str.split("/", -1)) {
            if (sb.length() > 0) {
                sb.append('/');
            }
            try {
                sb.append(URLEncoder.encode(str2, StandardCharsets.UTF_8.name()).replace("+", "%20"));
            } catch (UnsupportedEncodingException unused) {
                sb.append(str2);
            }
        }
        return sb.toString();
    }

    private static void get(String str, File file, Progress progress, long j) throws IOException {
        get(str, file, progress, j, null);
    }

    private static void get(String str, File file, Progress progress, long j, String str2) throws IOException {
        try {
            fetch(str, file, progress, j);
        } catch (Gone unused) {
            if (str2 == null) {
                throw new IOException("库里已经找不到这个文件。");
            }
            try {
                fetch(str2, file, progress, 0L);
            } catch (Gone unused2) {
                throw new IOException("库里已经找不到这个文件。");
            }
        }
    }

    private static final class Gone extends IOException {
        private Gone() {
        }
    }

            private static void fetch(String u, File file, Progress progress, long expect) throws IOException {
        URL url = new URL(u);
        if (!"https".equals(url.getProtocol())) throw new IOException("不是 https 链接。");
        HttpsURLConnection conn = (HttpsURLConnection) url.openConnection();
        conn.setRequestProperty("User-Agent", "PeanutsNative-mods");
        conn.setRequestProperty("Accept", "*/*");
        conn.setConnectTimeout(12000);
        conn.setReadTimeout(30000);
        conn.setInstanceFollowRedirects(true);
        try {
            int code = conn.getResponseCode();
            if (code == 404) throw new Gone();
            if (code == 429) throw new IOException("请求过于频繁，请稍后再试。");
            if (code == 403) throw new IOException("服务器拒绝下载（HTTP 403）。");
            if (code != 200) throw new IOException("服务器返回 HTTP " + code + "。");
            long total = conn.getContentLengthLong() > 0 ? conn.getContentLengthLong() : 0L;
            try (InputStream in = conn.getInputStream(); FileOutputStream out = new FileOutputStream(file)) {
                byte[] buf = new byte[32768];
                long got = 0;
                int n;
                while ((n = in.read(buf)) > 0) {
                    got += n;
                    if (got > MAX_ZIP) throw new IOException("这个包比预期大得多，已中止。");
                    out.write(buf, 0, n);
                    if (progress != null) progress.at(got, total);
                }
                if (total > 0 && got != total) throw new IOException("下载不完整：收到 " + mb(got) + "，应为 " + mb(total) + "。");
                if (expect > 0 && got != expect) throw new IOException("下载到的文件与清单记的大小不一致（" + mb(got) + "，应为 " + mb(expect) + "），可能没有下全。");
                if (!isZip(file)) throw new IOException("下载到的不是 zip 压缩包（多半是网络登录页的应答）。");
            }
        } finally {
            conn.disconnect();
        }
    }

    private static boolean isZip(File file) {
        if (file.length() < 4) {
            return false;
        }
        try {
            FileInputStream fileInputStream = new FileInputStream(file);
            try {
                int i = fileInputStream.read();
                int i2 = fileInputStream.read();
                int i3 = fileInputStream.read();
                int i4 = fileInputStream.read();
                boolean z = i == 80 && i2 == 75 && (i3 == 3 || i3 == 5 || i3 == 7) && (i4 == 4 || i4 == 6 || i4 == 8);
                fileInputStream.close();
                return z;
            } catch (Throwable th) {
                try {
                    fileInputStream.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
                throw th;
            }
        } catch (IOException unused) {
            return false;
        }
    }

    private static synchronized String rev(Context context, String str) throws IOException {
        String[] strArrRevOf;
        strArrRevOf = revOf(context, str);
        if (strArrRevOf == null) {
            throw new IOException("清单里没有 " + str + " 的提交号。");
        }
        return strArrRevOf[0];
    }

    private static String branch(Context context, String str) throws IOException {
        String[] strArrRevOf = revOf(context, str);
        if (strArrRevOf == null || strArrRevOf.length < 2 || strArrRevOf[1].isEmpty()) {
            return null;
        }
        return strArrRevOf[1];
    }

    private static synchronized String[] revOf(Context context, String str) throws IOException {
        if (revs == null) {
            HashMap map = new HashMap();
            for (String str2 : readAsset(context, REVS_ASSET).split("\n")) {
                String[] strArrSplit = str2.split("\t");
                if (strArrSplit.length >= 2 && strArrSplit[1].trim().matches("(?i)[0-9a-f]{40}")) {
                    String strTrim = strArrSplit[0].trim();
                    String[] strArr = new String[2];
                    strArr[0] = strArrSplit[1].trim();
                    strArr[1] = strArrSplit.length > 2 ? strArrSplit[2].trim() : "";
                    map.put(strTrim, strArr);
                }
            }
            revs = map;
        }
        return revs.get(str);
    }

    private static String readAsset(Context context, String str) throws IOException {
        InputStream inputStreamOpen = context.getAssets().open(str);
        try {
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            byte[] bArr = new byte[16384];
            while (true) {
                int i = inputStreamOpen.read(bArr);
                if (i <= 0) {
                    break;
                }
                byteArrayOutputStream.write(bArr, 0, i);
            }
            String str2 = new String(byteArrayOutputStream.toByteArray(), StandardCharsets.UTF_8);
            if (inputStreamOpen != null) {
                inputStreamOpen.close();
            }
            return str2;
        } catch (Throwable th) {
            if (inputStreamOpen != null) {
                try {
                    inputStreamOpen.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
            }
            throw th;
        }
    }

    public static String why(Throwable th) {
        if ((th instanceof UnknownHostException) || (th instanceof ConnectException)) {
            return "网络不可用（连不上 Mod 库）。";
        }
        if (th instanceof SocketTimeoutException) {
            return "网络超时（Mod 库没有回应）。";
        }
        String message = th.getMessage();
        return (message == null || message.isEmpty()) ? th.getClass().getSimpleName() : message;
    }
}
