package dev.peanuts.mods;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import dev.peanuts.GameNames;
import dev.peanuts.app.CheatsBridge;
import dev.peanuts.online.NextendoText;
import dev.peanuts.touch.Colors;
import dev.peanuts.touch.Pnc;
import dev.peanuts.ui.Feel;
import dev.peanuts.ui.Sheet;
import dev.peanuts.ui.Toasts;
import io.github.davdxpx.mistel.mncf.CheatReport;
import io.github.davdxpx.mistel.mncf.CodeModule;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.RandomAccessFile;
import java.lang.reflect.Method;
import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.net.URL;
import java.net.UnknownHostException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.net.ssl.HttpsURLConnection;
import org.json.JSONException;
import org.json.JSONObject;

public final class CheatFetch {
    private static final String CANCELLED = "cancelled";
    private static final int COVER = 2;
    static final String INDEX_ASSET = "cheats/cheat-index.tsv";
    private static final long LIMIT_SECONDS = 90;
    private static final int MAX_JSON = 8388608;
    private static final int MAX_TXT = 2097152;
    static final String PINNED = "f8d4f3ed018971388bddda8f816166816703af4f";
    static final String REVS_ASSET = "cheats/cheat-revs.tsv";
    static final String REV_ASSET = "cheats/db-rev.txt";
    static final String SOURCE_FROM = "在线金手指";
    static final String STHETIX = "sthetix/nx-cheats-db";
    static final String STHETIX_FROM = "sthetix 金手指库";
    static final String VERIFIED_ONLINE_FROM = "在线金手指（跨区校验）";
    private static Map<String, List<String[]>> index;
    private static Map<String, List<String[]>> indexByBid;
    private static String rev;
    private static Map<String, String[]> revs;
    private static Handler ui;
    static final String[] HOSTS = {"https://fastly.jsdelivr.net/gh/", "https://testingcf.jsdelivr.net/gh/", "https://gcore.jsdelivr.net/gh/", "https://jsd.onmicrosoft.cn/gh/"};
    private static final Pattern CODE32 = Pattern.compile("^040[0-9A-Fa-f]0000\\s+([0-9A-Fa-f]{8})\\s+([0-9A-Fa-f]{8})$");
    private static final ThreadLocal<Abort> ABORT = new ThreadLocal<>();

    static boolean generic(long j) {
        if ((4294966303L & j) == 3596550144L || (4294965279L & j) == 3573751839L) {
            return true;
        }
        long j2 = 4290774015L & j;
        return j2 == 3506439167L || j2 == 3510633471L || j == 2847898621L || j == 2831252477L || j == 2835446781L || j == 2839641085L || j == 2432697341L;
    }

    private CheatFetch() {
    }

    private static Handler ui() {
        if (ui == null) {
            ui = new Handler(Looper.getMainLooper());
        }
        return ui;
    }

    private static class Failure extends IOException {
        Failure(String str) {
            super(str);
        }
    }

        static final class Abort {
        final AtomicBoolean cancelled;
        final long deadline;

        Abort(AtomicBoolean atomicBoolean, long j) {
            this.cancelled = atomicBoolean;
            this.deadline = j;
        }

        long left() {
            AtomicBoolean atomicBoolean = this.cancelled;
            if (atomicBoolean != null && atomicBoolean.get()) {
                throw new Stopped("cancelled");
            }
            long j = this.deadline;
            if (j <= 0) {
                return Long.MAX_VALUE;
            }
            long jNanoTime = (j - System.nanoTime()) / 1000000;
            if (jNanoTime > 0) {
                return jNanoTime;
            }
            throw new Stopped("查找超时：90 秒内在线金手指库没有回应完。请稍后重试，或从本设备导入。");
        }
    }

    private static final class Stopped extends RuntimeException {
        Stopped(String str) {
            super(str);
        }
    }

    static final class Result {
        final boolean adapted;
        final String build;
        final int count;
        final String error;
        final String from;
        final String noEntry;
        final String text;
        final String viaId;

        Result(String str, String str2, int i, String str3, String str4, String str5) {
            this(str, str2, i, str3, str4, str5, null);
        }

        Result(String str, String str2, int i, String str3, String str4, String str5, String str6) {
            this(str, str2, i, str3, str4, str5, str6, false);
        }

        Result(String str, String str2, int i, String str3, String str4, String str5, String str6, boolean z) {
            this.text = str;
            this.build = str2;
            this.count = i;
            this.from = str3;
            this.noEntry = str4;
            this.error = str5;
            this.viaId = str6;
            this.adapted = z;
        }
    }

    static List<String> candidateTids(String str) {
        ArrayList arrayList = new ArrayList();
        LinkedHashSet linkedHashSet = new LinkedHashSet();
        if (str != null && str.matches("(?i)[0-9a-f]{16}")) {
            String upperCase = str.toUpperCase(Locale.ROOT);
            linkedHashSet.add(upperCase);
            arrayList.add(upperCase);
            String strAliasOf = aliasOf(upperCase);
            if (strAliasOf != null && strAliasOf.matches("(?i)[0-9a-f]{16}") && linkedHashSet.add(strAliasOf.toUpperCase(Locale.ROOT))) {
                arrayList.add(strAliasOf.toUpperCase(Locale.ROOT));
            }
            for (String str2 : GameNames.siblings(upperCase)) {
                if (str2 != null && str2.matches("(?i)[0-9a-f]{16}") && linkedHashSet.add(str2.toUpperCase(Locale.ROOT))) {
                    arrayList.add(str2.toUpperCase(Locale.ROOT));
                }
            }
        }
        return arrayList;
    }

    static Result fetch(Context context, String str, List<String> list) {
        return fetch(context, str, list, null);
    }

    static Result fetch(Context context, String str, List<String> list, String str2) {
        String str3;
        if (str == null || !str.matches("(?i)[0-9a-f]{16}")) {
            return new Result(null, null, 0, null, null, "此游戏没有标题 ID，无法查询金手指。");
        }
        List<String> listCleanBuilds = cleanBuilds(list);
        if (listCleanBuilds.isEmpty()) {
            return new Result(null, null, 0, null, null, "尚不知道此游戏的版本：请先把游戏准备好（安装或构建一次），再获取金手指。");
        }
        String upperCase = str.toUpperCase(Locale.ROOT);
        List<String> listCandidateTids = candidateTids(upperCase);
        LinkedHashSet linkedHashSet = new LinkedHashSet();
        LinkedHashMap linkedHashMap = new LinkedHashMap();
        boolean z = false;
        String str4 = null;
        boolean z2 = false;
        boolean z3 = false;
        for (String str5 : listCandidateTids) {
            OnlineAttempt onlineAttemptFetchOnlineFor = fetchOnlineFor(context, str5, listCleanBuilds, str5.equals(upperCase) ? null : upperCase);
            z2 |= onlineAttemptFetchOnlineFor.answered;
            z3 |= onlineAttemptFetchOnlineFor.offline;
            if (onlineAttemptFetchOnlineFor.result != null) {
                return onlineAttemptFetchOnlineFor.result;
            }
            if (onlineAttemptFetchOnlineFor.error != null) {
                str4 = onlineAttemptFetchOnlineFor.error;
            }
            linkedHashSet.addAll(onlineAttemptFetchOnlineFor.haveBuilds);
            if (!str5.equals(upperCase) && !onlineAttemptFetchOnlineFor.otherTexts.isEmpty()) {
                linkedHashMap.put(str5, onlineAttemptFetchOnlineFor.otherTexts);
            }
            if (z3 && !z2) {
                break;
            }
        }
        OnlineAttempt onlineAttemptFetchOnlineByBid = (!z3 || z2) ? fetchOnlineByBid(context, upperCase, listCleanBuilds) : new OnlineAttempt();
        boolean z4 = onlineAttemptFetchOnlineByBid.answered | z2;
        if (onlineAttemptFetchOnlineByBid.result != null) {
            return onlineAttemptFetchOnlineByBid.result;
        }
        if (onlineAttemptFetchOnlineByBid.error != null && str4 == null) {
            str4 = onlineAttemptFetchOnlineByBid.error;
        }
        if (str2 != null && !str2.isEmpty()) {
            File file = new File(str2);
            if (MncfMain.has(file)) {
                CrossCheck crossCheckAdaptFromSiblingTexts = adaptFromSiblingTexts(linkedHashMap, listCleanBuilds.get(0), file, VERIFIED_ONLINE_FROM);
                if (crossCheckAdaptFromSiblingTexts.result != null) {
                    return crossCheckAdaptFromSiblingTexts.result;
                }
                z = crossCheckAdaptFromSiblingTexts.sawMismatch;
            }
        }
        if (str4 != null && !z4) {
            return new Result(null, null, 0, null, null, "连不上在线金手指库：" + str4 + "。" + (linkedHashSet.isEmpty() ? "请检查网络后重试，或从本设备导入金手指。" : "在线库里没有适用于你当前版本（" + words(context, upperCase, listCleanBuilds) + "）的金手指；请检查网络后重试，或从本设备导入。"));
        }
        if (linkedHashSet.isEmpty()) {
            if (str4 != null) {
                return new Result(null, null, 0, null, null, str4);
            }
            return new Result(null, null, 0, null, "在线金手指库里还没有收录这个游戏的金手指。", null);
        }
        String strWords = words(context, upperCase, listCleanBuilds);
        String strWords2 = words(context, upperCase, new ArrayList(linkedHashSet));
        if (z) {
            str3 = "\n\n注：已检测同游戏其他区域版本的金手指，但主程序指令偏移与当前港版/亚版不一致（无法混用，已拦截以防崩溃）。";
        } else {
            str3 = "";
        }
        if (str4 != null) {
            str3 = str3 + "\n\n注：在线查询没有全部完成：" + str4 + "。联网正常时重试，可能还有别的版本。";
        }
        return new Result(null, null, 0, null, "在线库中没有适用于你当前版本（" + strWords + "）的金手指。库里收录的版本：" + strWords2 + "。升级或降级游戏到其中一个版本，或从本设备导入对应港版金手指即可使用。" + str3, null);
    }

    private static List<String> cleanBuilds(List<String> list) {
        ArrayList arrayList = new ArrayList();
        if (list != null) {
            for (String str : list) {
                if (str != null && str.matches("(?i)[0-9a-f]{16}")) {
                    arrayList.add(str.toUpperCase(Locale.ROOT));
                }
            }
        }
        return arrayList;
    }

    private static final class OnlineAttempt {
        boolean answered;
        String error;
        final Set<String> haveBuilds;
        boolean offline;
        final List<String> otherTexts;
        Result result;

        private OnlineAttempt() {
            this.haveBuilds = new LinkedHashSet();
            this.otherTexts = new ArrayList();
        }
    }

                                                                private static OnlineAttempt fetchOnlineFor(Context context, String str, List<String> list, String str2) {
        OnlineAttempt out = new OnlineAttempt();
        String body = null;
        int attempts = 0, unreachable = 0;
        for (String host : HOSTS) {
            attempts++;
            try {
                body = get(host + STHETIX + "@" + rev(context) + "/cheats/" + str + ".json", MAX_JSON);
                out.error = null;
                out.answered = true;
                break;
            } catch (NoEntry unused) {
                body = byBranch(context, STHETIX, host + STHETIX + "@%s/cheats/" + str + ".json", MAX_JSON, out);
                if (body == null) continue;
                break;
            } catch (Failure e) {
                out.error = e.getMessage();
                out.answered = true;
                break;
            } catch (Stopped e2) {
                throw e2;
            } catch (IOException | RuntimeException e3) {
                out.error = why(e3);
                if (unreached(e3)) unreachable++;
                break;
            }
        }
        out.offline = attempts > 0 && unreachable == attempts;
        if (body != null) {
            try {
                JSONObject obj = new JSONObject(body);
                Map<String, JSONObject> byBuild = new LinkedHashMap<>();
                Iterator<String> keys = obj.keys();
                while (keys.hasNext()) {
                    String key = keys.next();
                    String build = buildOfKey(key);
                    if (build != null) {
                        out.haveBuilds.add(build);
                        JSONObject block = obj.optJSONObject(key);
                        if (block != null && (byBuild.get(build) == null || key.length() == 16)) byBuild.put(build, block);
                    }
                }
                for (String b : list) {
                    JSONObject block = byBuild.get(b);
                    if (block != null) {
                        Result r = fromBlock(block, b, STHETIX_FROM, str2 == null ? null : str);
                        if (r != null) out.result = r;
                    }
                }
                if (str2 != null) {
                    int n = 0;
                    for (Map.Entry<String, JSONObject> e : byBuild.entrySet()) {
                        if (n >= 6) break;
                        String text = toAtmosphere(e.getValue(), e.getKey());
                        if (text != null) { out.otherTexts.add(text); n++; }
                    }
                }
            } catch (JSONException e4) {
                out.error = "金手指库返回的内容无法解析：" + e4.getMessage();
            }
        }
        Result found = scanIndex(context, str, list, str2, out);
        if (found != null) out.result = found;
        return out;
    }

    private static Result scanIndex(Context context, String str, List<String> list, String str2, OnlineAttempt out) {
        List<String[]> rows = index(context).get(str);
        if (rows == null) return null;
        for (String[] row : rows) out.haveBuilds.add(row[0]);
        for (String b : list) {
            for (String[] row : rows) {
                if (!row[0].equalsIgnoreCase(b)) {
                    OnlineAttempt a = new OnlineAttempt();
                    String text = downloadIndexed(context, row[1], row[2], a);
                    out.answered |= a.answered;
                    out.offline &= a.offline;
                    if (text == null) {
                        if (a.error != null) out.error = a.error;
                    } else {
                        int n = CheatFile.parse(text, -1L).switchable();
                        if (n != 0) return new Result(text, b, n, row[1], null, null, str2 == null ? null : str);
                    }
                }
            }
        }
        return null;
    }

    private static OnlineAttempt fetchOnlineByBid(Context context, String str, List<String> list) {
        OnlineAttempt out = new OnlineAttempt();
        Map<String, List<String[]>> byBid = indexByBid(context);
        boolean any = false, allOffline = true;
        for (String build : list) {
            List<String[]> rows = byBid.get(build);
            if (rows == null) continue;
            for (String[] row : rows) {
                String tid = row[0];
                OnlineAttempt a = new OnlineAttempt();
                String text = downloadIndexed(context, row[1], row[2], a);
                allOffline &= a.offline;
                out.answered |= a.answered;
                if (a.error != null) out.error = a.error;
                if (text != null) {
                    int n = CheatFile.parse(text, -1L).switchable();
                    if (n != 0) {
                        out.result = new Result(text, build, n, row[1], null, null, tid.equals(str) ? null : tid);
                        return out;
                    }
                }
                any = true;
            }
        }
        out.offline = any && allOffline;
        return out;
    }

    private static String downloadIndexed(Context context, String str, String str2, OnlineAttempt onlineAttempt) {
        boolean z = false;
        int i = 0;
        int i2 = 0;
        for (String str3 : HOSTS) {
            i++;
            try {
                String str4 = get(str3 + str + "@" + revOf(context, str) + "/" + str2, MAX_TXT);
                onlineAttempt.error = null;
                onlineAttempt.answered = true;
                return str4;
            } catch (NoEntry unused) {
                String strByBranch = byBranch(context, str, str3 + str + "@%s/" + str2, MAX_TXT, onlineAttempt);
                if (strByBranch != null) {
                    return strByBranch;
                }
            } catch (Failure e) {
                onlineAttempt.error = e.getMessage();
                onlineAttempt.answered = true;
            } catch (Stopped e2) {
                throw e2;
            } catch (IOException | RuntimeException e3) {
                onlineAttempt.error = why(e3);
                if (unreached(e3)) {
                    i2++;
                }
            }
        }
        if (i > 0 && i2 == i) {
            z = true;
        }
        onlineAttempt.offline = z;
        return null;
    }

    private static String byBranch(Context context, String str, String str2, int i, OnlineAttempt onlineAttempt) {
        String strBranchOf = branchOf(context, str);
        if (strBranchOf != null && !strBranchOf.isEmpty()) {
            try {
                return get(str2.replace("%s", strBranchOf), i);
            } catch (NoEntry unused) {
            } catch (Stopped e) {
                throw e;
            } catch (IOException | RuntimeException e2) {
                onlineAttempt.error = why(e2);
                if (!unreached(e2)) {
                    onlineAttempt.answered = true;
                }
                return null;
            }
        }
        return null;
    }

    private static boolean unreached(Throwable th) {
        return (th instanceof UnknownHostException) || (th instanceof ConnectException) || (th instanceof SocketTimeoutException);
    }

    private static final class CrossCheck {
        Result result;
        boolean sawMismatch;

        private CrossCheck() {
        }
    }

        private static CrossCheck adaptFromSiblingTexts(Map<String, List<String>> map, String str, File file, String str2) {
        MainReader mainReaderOpen;
        Check check = null;
        CrossCheck crossCheck = new CrossCheck();
        if (map.isEmpty() || !MncfMain.has(file) || (mainReaderOpen = MainReader.open(file)) == null) {
            return crossCheck;
        }
        try {
            String str3 = null;
            String key = null;
            for (Map.Entry<String, List<String>> entry : map.entrySet()) {
                for (String str4 : entry.getValue()) {
                    Check checkVerify = verify(str4, mainReaderOpen);
                    if (checkVerify.mismatch) {
                        crossCheck.sawMismatch = true;
                    } else if (checkVerify.ok && (check == null || checkVerify.strong > check.strong)) {
                        if (CheatFile.parse(str4, -1L).switchable() > 0) {
                            key = entry.getKey();
                            str3 = str4;
                            check = checkVerify;
                        }
                    }
                }
            }
            if (check != null && str3 != null) {
                String strWithBuildHeader = withBuildHeader(str3, str);
                int iSwitchable = CheatFile.parse(strWithBuildHeader, -1L).switchable();
                if (iSwitchable > 0) {
                    Check check2 = check;
                    crossCheck.result = new Result(strWithBuildHeader, str, iSwitchable, str2, null, null, key + "（推测适配：" + check2.matched + " 处原指令对得上，其中 " + check2.strong + " 处不是 NOP/RET 这类通用指令；能核对的是它 " + check2.proof + "/" + check2.writes + " 处写入）", true);
                }
            }
            return crossCheck;
        } finally {
            mainReaderOpen.close();
        }
    }

    private static final class Check {
        int matched;
        boolean mismatch;
        boolean ok;
        int proof;
        int strong;
        int writes;

        private Check() {
        }
    }

    private static Check verify(String str, MainReader mainReader) {
        Originals originalsExtractOriginalWords = extractOriginalWords(str, mainReader.textEnd);
        Check check = new Check();
        check.proof = originalsExtractOriginalWords.orig.size();
        check.writes = originalsExtractOriginalWords.writes;
        Iterator<Map.Entry<Long, Long>> it = originalsExtractOriginalWords.orig.entrySet().iterator();
        while (true) {
            if (!it.hasNext()) {
                break;
            }
            Map.Entry<Long, Long> next = it.next();
            long word = mainReader.readWord(next.getKey().longValue());
            if (word >= 0 || !mainReader.unverifiable(next.getKey().longValue())) {
                if (word != next.getValue().longValue()) {
                    check.mismatch = true;
                } else {
                    check.matched++;
                    if (!generic(next.getValue().longValue())) {
                        check.strong++;
                    }
                }
            }
        }
        check.ok = !check.mismatch && check.strong >= 2 && check.proof * 2 >= check.writes;
        return check;
    }

    static final class Originals {
        final Map<Long, Long> orig = new LinkedHashMap();
        int writes;

        Originals() {
        }
    }

    static Originals extractOriginalWords(String str, long j) {
        Originals originals = new Originals();
        Map<Long, Long> map = originals.orig;
        Map<Long, Set<Long>> map2 = new HashMap<>();
        Map<Long, Long> linkedHashMap = new LinkedHashMap<>();
        Map<Long, Long> map3 = new HashMap<>();
        String lowerCase = "";
        for (String str2 : str.replace("\r\n", "\n").split("\n")) {
            String strTrim = str2.trim();
            if (!strTrim.isEmpty()) {
                if ((strTrim.startsWith("[") && strTrim.contains("]")) || (strTrim.startsWith("{") && strTrim.contains("}"))) {
                    lowerCase = strTrim.toLowerCase(Locale.ROOT);
                    map3.clear();
                } else {
                    Matcher matcher = CODE32.matcher(strTrim);
                    if (matcher.matches()) {
                        long unsignedLong = Long.parseUnsignedLong(matcher.group(1), 16);
                        long unsignedLong2 = Long.parseUnsignedLong(matcher.group(2), 16);
                        if ((3 & unsignedLong) == 0 && (j <= 0 || 4 + unsignedLong <= j)) {
                            map2.computeIfAbsent(Long.valueOf(unsignedLong), k -> new LinkedHashSet<>()).add(Long.valueOf(unsignedLong2));
                            Long l = map3.get(Long.valueOf(unsignedLong));
                            if (l == null) {
                                map3.put(Long.valueOf(unsignedLong), Long.valueOf(unsignedLong2));
                            } else if (!l.equals(Long.valueOf(unsignedLong2))) {
                                map.putIfAbsent(Long.valueOf(unsignedLong), l);
                            }
                            if (isRestoreName(lowerCase)) {
                                linkedHashMap.putIfAbsent(Long.valueOf(unsignedLong), Long.valueOf(unsignedLong2));
                            }
                        }
                    }
                }
            }
        }
        for (Map.Entry<Long, Long> entry : linkedHashMap.entrySet()) {
            Set<Long> set = map2.get(entry.getKey());
            if (set != null && set.size() >= 2) map.putIfAbsent(entry.getKey(), entry.getValue());
        }
        originals.writes = map2.size();
        return originals;
    }

    private static boolean isRestoreName(String str) {
        return str.contains("off") || str.contains(CheatReport.RESTORE) || str.contains("disable") || str.contains(Colors.DEFAULT) || str.contains("还原") || str.contains("恢复") || str.contains(NextendoText.OFF);
    }

    private static String withBuildHeader(String str, String str2) {
        return "build " + str2 + "\n\n" + str.replace("\r\n", "\n").replaceFirst("(?i)^[ \t\ufeff]*(?:build|构建)\\s+[0-9a-f]+\\s*\n?", "").trim() + "\n";
    }

    private static final class MainReader {
        private final List<CodeModule.Run> changed;
        private final RandomAccessFile orig;
        private final long[] origOffsets;
        private final RandomAccessFile patched;
        final long textEnd;

        private MainReader(long j, RandomAccessFile randomAccessFile, RandomAccessFile randomAccessFile2, List<CodeModule.Run> list, long[] jArr) {
            this.textEnd = j;
            this.patched = randomAccessFile;
            this.orig = randomAccessFile2;
            this.changed = list;
            this.origOffsets = jArr;
        }

        static MainReader open(File file) {
            RandomAccessFile randomAccessFile;
            try {
                long jNum = MncfMain.num(MncfMain.header(new File(file, "main.fixups.tsv")), "TEXT_END", -1L);
                long length = 0;
                if (jNum <= 0) {
                    return null;
                }
                File file2 = new File(file, "main.patched.bin");
                if (!file2.isFile()) {
                    return null;
                }
                List<CodeModule.Run> listChanged = MncfMain.changed(file);
                File file3 = new File(file, "main.orig.bin");
                RandomAccessFile randomAccessFile2 = (listChanged.isEmpty() || !file3.isFile()) ? null : new RandomAccessFile(file3, "r");
                long[] jArr = new long[listChanged.size()];
                for (int i = 0; i < listChanged.size(); i++) {
                    jArr[i] = length;
                    length += listChanged.get(i).length();
                }
                if (randomAccessFile2 == null || file3.length() >= length) {
                    randomAccessFile = randomAccessFile2;
                } else {
                    randomAccessFile2.close();
                    randomAccessFile = null;
                }
                return new MainReader(jNum, new RandomAccessFile(file2, "r"), randomAccessFile, listChanged, jArr);
            } catch (IOException | RuntimeException unused) {
                return null;
            }
        }

        long readWord(long j) {
            for (int i = 0; i < this.changed.size(); i++) {
                try {
                    CodeModule.Run run = this.changed.get(i);
                    if (j >= run.offset() && 4 + j <= run.offset() + run.length()) {
                        RandomAccessFile randomAccessFile = this.orig;
                        if (randomAccessFile == null) {
                            return -1L;
                        }
                        return readLe32(randomAccessFile, this.origOffsets[i] + (j - run.offset()));
                    }
                } catch (IOException unused) {
                    return -1L;
                }
            }
            try {
                return readLe32(this.patched, j);
            } catch (IOException e) {
                return -1L;
            }
        }

        boolean unverifiable(long j) {
            if (this.orig != null) {
                return false;
            }
            for (CodeModule.Run run : this.changed) {
                if (j >= run.offset() && 4 + j <= run.offset() + run.length()) {
                    return true;
                }
            }
            return false;
        }

        private static long readLe32(RandomAccessFile randomAccessFile, long j) throws IOException {
            if (j < 0 || 4 + j > randomAccessFile.length()) {
                return -1L;
            }
            randomAccessFile.seek(j);
            int i = randomAccessFile.read();
            int i2 = randomAccessFile.read();
            int i3 = randomAccessFile.read();
            int i4 = randomAccessFile.read();
            if ((i | i2 | i3 | i4) < 0) {
                return -1L;
            }
            return (((long) i2) << 8) | ((long) i) | (((long) i3) << 16) | (((long) i4) << 24);
        }

        void close() {
            try {
                this.patched.close();
            } catch (IOException unused) {
            }
            RandomAccessFile randomAccessFile = this.orig;
            if (randomAccessFile != null) {
                try {
                    randomAccessFile.close();
                } catch (IOException unused2) {
                }
            }
        }
    }

    static String aliasOf(String str) {
        try {
            Method declaredMethod = Class.forName("dev.peanuts.build.Aliases").getDeclaredMethod(Pnc.SOURCE, String.class);
            declaredMethod.setAccessible(true);
            Object objInvoke = declaredMethod.invoke(null, str);
            if (objInvoke == null) {
                return null;
            }
            return objInvoke.toString().toUpperCase(Locale.ROOT);
        } catch (Throwable unused) {
            return null;
        }
    }

    static String buildOfKey(String str) {
        if (str == null) {
            return null;
        }
        String strTrim = str.trim();
        if (strTrim.length() < 16 || strTrim.length() > 64) {
            return null;
        }
        for (int i = 0; i < strTrim.length(); i++) {
            char cCharAt = strTrim.charAt(i);
            if ((cCharAt < '0' || cCharAt > '9') && ((cCharAt < 'a' || cCharAt > 'f') && (cCharAt < 'A' || cCharAt > 'F'))) {
                return null;
            }
        }
        return strTrim.substring(0, 16).toUpperCase(Locale.ROOT);
    }

    private static Result fromBlock(JSONObject jSONObject, String str, String str2, String str3) {
        int iSwitchable;
        String atmosphere = toAtmosphere(jSONObject, str);
        if (atmosphere == null || (iSwitchable = CheatFile.parse(atmosphere, -1L).switchable()) == 0) {
            return null;
        }
        return new Result(atmosphere, str, iSwitchable, str2, null, null, str3);
    }

    private static String words(Context context, String str, List<String> list) {
        ArrayList arrayList = new ArrayList();
        for (int i = 0; i < list.size() && i < 6; i++) {
            String str2 = list.get(i);
            String strVersion = CheatsBridge.version(str, str2);
            if (strVersion == null) {
                strVersion = str2.substring(0, 8);
            }
            arrayList.add(strVersion);
        }
        return String.join("、", arrayList) + (list.size() > 6 ? " 等" : "");
    }

    static synchronized String rev(Context context) {
        String str = rev;
        if (str != null) {
            return str;
        }
        String str2 = PINNED;
        try {
            String strTrim = readAsset(context, REV_ASSET).trim();
            if (strTrim.matches("(?i)[0-9a-f]{40}")) {
                str2 = strTrim;
            }
        } catch (IOException e) {
            Log.w("peanuts", "cheats: reading cheats/db-rev.txt: " + e);
        }
        rev = str2;
        return str2;
    }

    static synchronized String revOf(Context context, String str) {
        String[] strArr;
        loadRevs(context);
        strArr = revs.get(str);
        return strArr != null ? strArr[0] : rev(context);
    }

    static synchronized String branchOf(Context context, String str) {
        String[] strArr;
        loadRevs(context);
        strArr = revs.get(str);
        return strArr == null ? null : strArr[1];
    }

    private static void loadRevs(Context context) {
        if (revs != null) {
            return;
        }
        HashMap map = new HashMap();
        try {
            for (String str : readAsset(context, REVS_ASSET).split("\n")) {
                String[] strArrSplit = str.split("\t");
                if (strArrSplit.length >= 2 && strArrSplit[1].trim().matches("(?i)[0-9a-f]{40}")) {
                    String strTrim = strArrSplit[0].trim();
                    String[] strArr = new String[2];
                    strArr[0] = strArrSplit[1].trim();
                    strArr[1] = strArrSplit.length > 2 ? strArrSplit[2].trim() : "main";
                    map.put(strTrim, strArr);
                }
            }
        } catch (IOException e) {
            Log.w("peanuts", "cheats: reading cheats/cheat-revs.tsv: " + e);
        }
        revs = map;
    }

    private static synchronized void loadIndex(Context context) {
        if (index != null) {
            return;
        }
        HashMap map = new HashMap();
        HashMap map2 = new HashMap();
        try {
            for (String str : readAsset(context, INDEX_ASSET).split("\n")) {
                String[] strArrSplit = str.split("\t");
                if (strArrSplit.length >= 4) {
                    String upperCase = strArrSplit[0].trim().toUpperCase(Locale.ROOT);
                    String upperCase2 = strArrSplit[1].trim().toUpperCase(Locale.ROOT);
                    if (upperCase.matches("[0-9A-F]{16}") && upperCase2.matches("[0-9A-F]{16}")) {
                        String strTrim = strArrSplit[2].trim();
                        String strTrim2 = strArrSplit[3].trim();
                        ((List) map.computeIfAbsent(upperCase, new Function() { // from class: dev.peanuts.mods.CheatFetch$$ExternalSyntheticLambda4
                            @Override // java.util.function.Function
                            public final Object apply(Object obj) {
                                return CheatFetch.lambda$loadIndex$1((String) obj);
                            }
                        })).add(new String[]{upperCase2, strTrim, strTrim2});
                        ((List) map2.computeIfAbsent(upperCase2, new Function() { // from class: dev.peanuts.mods.CheatFetch$$ExternalSyntheticLambda5
                            @Override // java.util.function.Function
                            public final Object apply(Object obj) {
                                return CheatFetch.lambda$loadIndex$2((String) obj);
                            }
                        })).add(new String[]{upperCase, strTrim, strTrim2});
                    }
                }
            }
        } catch (IOException e) {
            Log.w("peanuts", "cheats: reading cheats/cheat-index.tsv: " + e);
        }
        index = map;
        indexByBid = map2;
    }

    static /* synthetic */ List lambda$loadIndex$1(String str) {
        return new ArrayList();
    }

    static /* synthetic */ List lambda$loadIndex$2(String str) {
        return new ArrayList();
    }

    static synchronized Map<String, List<String[]>> index(Context context) {
        loadIndex(context);
        return index;
    }

    static synchronized Map<String, List<String[]>> indexByBid(Context context) {
        loadIndex(context);
        return indexByBid;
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

    static String toAtmosphere(JSONObject jSONObject, String str) {
        StringBuilder sbAppend = new StringBuilder("build ").append(str).append('\n');
        Iterator<String> itKeys = jSONObject.keys();
        boolean z = false;
        while (itKeys.hasNext()) {
            String next = itKeys.next();
            String strOptString = jSONObject.optString(next, "");
            if (!strOptString.isEmpty()) {
                String strTrim = strOptString.replace("\r\n", "\n").trim();
                if (!strTrim.startsWith("[") && !strTrim.startsWith("{")) {
                    strTrim = "[" + next.replaceAll("^\\[|\\]$", "") + "]\n" + strTrim;
                }
                sbAppend.append('\n').append(strTrim).append('\n');
                z = true;
            }
        }
        if (z) {
            return sbAppend.toString();
        }
        return null;
    }

    private static String get(String str, int i) throws IOException {
        Abort abort = ABORT.get();
        long jLeft = abort == null ? Long.MAX_VALUE : abort.left();
        URL url = new URL(str);
        if (!"https".equals(url.getProtocol())) {
            throw new Failure("不是 https 链接。");
        }
        HttpsURLConnection httpsURLConnection = (HttpsURLConnection) url.openConnection();
        httpsURLConnection.setRequestProperty("User-Agent", "PeanutsNative-cheats");
        httpsURLConnection.setRequestProperty("Accept", "*/*");
        httpsURLConnection.setConnectTimeout(jLeft == Long.MAX_VALUE ? 12000 : (int) Math.max(1L, Math.min(12000L, jLeft)));
        httpsURLConnection.setReadTimeout(jLeft == Long.MAX_VALUE ? CheatImport.MAX_PATHS : (int) Math.max(1L, Math.min(20000L, jLeft)));
        httpsURLConnection.setInstanceFollowRedirects(true);
        try {
            int responseCode = httpsURLConnection.getResponseCode();
            if (responseCode == 404) {
                throw new NoEntry();
            }
            if (responseCode == 429) {
                throw new Failure("请求过于频繁，请稍后再试。");
            }
            if (responseCode == 403) {
                String str2 = "";
                try {
                    InputStream errorStream = httpsURLConnection.getErrorStream();
                    if (errorStream != null) {
                        try {
                            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
                            byte[] bArr = new byte[2048];
                            int i2 = 0;
                            while (true) {
                                int i3 = errorStream.read(bArr);
                                if (i3 <= 0 || i2 >= 4096) {
                                    break;
                                }
                                byteArrayOutputStream.write(bArr, 0, i3);
                                i2 += i3;
                            }
                            str2 = new String(byteArrayOutputStream.toByteArray(), StandardCharsets.UTF_8);
                        } catch (Throwable th) {
                            if (errorStream != null) {
                                try {
                                    errorStream.close();
                                } catch (Throwable th2) {
                                    th.addSuppressed(th2);
                                }
                            }
                            throw th;
                        }
                    }
                    if (errorStream != null) {
                        errorStream.close();
                    }
                } catch (IOException unused) {
                }
                if (!str2.contains("Package size exceeded") && !str2.contains("configured limit of 50 MB")) {
                    throw new Failure("服务器拒绝下载（HTTP 403）。");
                }
                throw new NoEntry();
            }
            if (responseCode != 200) {
                throw new Failure("服务器返回 HTTP " + responseCode + "。");
            }
            InputStream inputStream = httpsURLConnection.getInputStream();
            try {
                ByteArrayOutputStream byteArrayOutputStream2 = new ByteArrayOutputStream();
                byte[] bArr2 = new byte[16384];
                while (true) {
                    int i4 = inputStream.read(bArr2);
                    if (i4 > 0) {
                        if (abort != null) {
                            abort.left();
                        }
                        if (byteArrayOutputStream2.size() + i4 > i) {
                            throw new Failure("内容过大：不是金手指数据。");
                        }
                        byteArrayOutputStream2.write(bArr2, 0, i4);
                    } else {
                        String str3 = new String(byteArrayOutputStream2.toByteArray(), StandardCharsets.UTF_8);
                        if (inputStream != null) {
                            inputStream.close();
                        }
                        httpsURLConnection.disconnect();
                        return str3;
                    }
                }
            } catch (Throwable th3) {
                if (inputStream != null) {
                    try {
                        inputStream.close();
                    } catch (Throwable th4) {
                        th3.addSuppressed(th4);
                    }
                }
                throw th3;
            }
        } catch (Throwable th5) {
            httpsURLConnection.disconnect();
            throw th5;
        }
    }

    private static final class NoEntry extends Failure {
        NoEntry() {
            super("数据库中无此游戏");
        }
    }

    private static String why(Throwable th) {
        if (th instanceof NoEntry) {
            return th.getMessage();
        }
        if ((th instanceof UnknownHostException) || (th instanceof ConnectException)) {
            return "网络不可用（连不上金手指库）。";
        }
        if (th instanceof SocketTimeoutException) {
            return "网络超时（金手指库没有回应）。";
        }
        return th.getMessage() != null ? th.getMessage() : th.getClass().getSimpleName();
    }

    private static boolean gone(Activity activity) {
        return activity.isFinishing() || activity.isDestroyed();
    }

    static boolean adapted(Result result) {
        return result != null && result.adapted;
    }

    private static void confirmAdapted(Activity activity, Result result, final Runnable runnable) {
        AlertDialog alertDialogCreate = new Sheet(activity).setTitle((CharSequence) "载入跨区适配的金手指？").setMessage((CharSequence) ("这份金手指来自同一款游戏其他区域的版本，那一版的主程序与你这份的构建 ID 不同，不能直接通用。\n\n应用读了你这份游戏的程序，核对了它要改写的原指令：" + (result.viaId == null ? "" : result.viaId) + "。\n据此<b>推测</b>它可以用在你这个版本上，但核对只覆盖其中一部分位置，其余位置是否一致无从得知。\n\n载入后请先只开启一项试试；游戏若崩溃、卡死或数值错乱，立刻关掉这份来源。")).setPositiveButton((CharSequence) "载入", new DialogInterface.OnClickListener() { // from class: dev.peanuts.mods.CheatFetch$$ExternalSyntheticLambda0
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                runnable.run();
            }
        }).setNegativeButton((CharSequence) NextendoText.CANCEL, (DialogInterface.OnClickListener) null).create();
        Feel.dialog(alertDialogCreate);
        alertDialogCreate.show();
    }

        public static void download(final Activity activity, final CheatsPage.Game game) {
        final ArrayList arrayList = new ArrayList(CheatsBridge.builds(game.titleId, game.packDir));
        final AtomicBoolean atomicBoolean = new AtomicBoolean(false);
        final AlertDialog alertDialogCreate = new Sheet(activity).setMessage((CharSequence) "正在联网查找在线金手指（支持港版跨区与指令校验）…").setNegativeButton((CharSequence) NextendoText.CANCEL, new DialogInterface.OnClickListener() { // from class: dev.peanuts.mods.CheatFetch$$ExternalSyntheticLambda6
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                atomicBoolean.set(true);
            }
        }).setCancelable(false).create();
        Feel.dialog(alertDialogCreate);
        alertDialogCreate.show();
        new Thread(new Runnable() { // from class: dev.peanuts.mods.CheatFetch$$ExternalSyntheticLambda7
            @Override // java.lang.Runnable
            public final void run() {
                CheatFetch.lambda$download$7(atomicBoolean, activity, game, arrayList, alertDialogCreate);
            }
        }, "cheat-fetch").start();
    }

    static /* synthetic */ void lambda$download$7(final AtomicBoolean atomicBoolean, final Activity activity, CheatsPage.Game game, List list, final AlertDialog alertDialog) {
        Result r;
        try {
            ThreadLocal<Abort> threadLocal = ABORT;
            threadLocal.set(new Abort(atomicBoolean, System.nanoTime() + TimeUnit.SECONDS.toNanos(LIMIT_SECONDS)));
            r = fetch(activity, game.titleId, list, game.packDir);
        } catch (Throwable th) {
            r = new Result(null, null, 0, null, null, why(th));
        } finally {
            ABORT.remove();
        }
        final Result resultFetch = r;
        ui().post(new Runnable() { // from class: dev.peanuts.mods.CheatFetch$$ExternalSyntheticLambda2
            @Override // java.lang.Runnable
            public final void run() {
                CheatFetch.lambda$download$6(alertDialog, activity, atomicBoolean, resultFetch);
            }
        });
    }

    static /* synthetic */ void lambda$download$6(AlertDialog alertDialog, final Activity activity, AtomicBoolean atomicBoolean, final Result result) {
        CheatsPage.Game gameShown;
        try {
            alertDialog.dismiss();
        } catch (RuntimeException unused) {
        }
        if (gone(activity) || atomicBoolean.get() || "cancelled".equals(result.error) || (gameShown = CheatsPage.shown()) == null) {
            return;
        }
        if (result.error != null) {
            Feel.refused(activity);
            message(activity, "未获取", result.error);
        } else if (result.text == null) {
            message(activity, "没有可用的金手指", result.noEntry == null ? "库里没有适用于此游戏的金手指。" : result.noEntry);
        } else if (adapted(result)) {
            confirmAdapted(activity, result, new Runnable() { // from class: dev.peanuts.mods.CheatFetch$$ExternalSyntheticLambda1
                @Override // java.lang.Runnable
                public final void run() {
                    CheatFetch.lambda$download$5(activity, result);
                }
            });
        } else {
            saveAndNotify(activity, gameShown, result);
        }
    }

    static /* synthetic */ void lambda$download$5(Activity activity, Result result) {
        CheatsPage.Game gameShown = CheatsPage.shown();
        if (gameShown == null || gone(activity)) {
            return;
        }
        saveAndNotify(activity, gameShown, result);
    }

    private static void saveAndNotify(Activity activity, CheatsPage.Game game, Result result) {
        File fileFolder = CheatsBridge.folder(activity, game.titleId);
        String strVersion = CheatsBridge.version(game.titleId, result.build);
        try {
            LinkedHashMap linkedHashMap = new LinkedHashMap();
            linkedHashMap.put(result.build, result.text);
            CheatSources.Source sourceSameAs = CheatSources.sameAs(fileFolder, result.build, result.text);
            if (sourceSameAs != null) {
                message(activity, "已经获取过", sourceSameAs.name + " 含有相同的金手指，未重复添加。");
                return;
            }
            if (strVersion == null) {
                strVersion = CheatsPage.shortBuild(result.build);
            }
            String str = result.from == null ? SOURCE_FROM : result.from;
            CheatSources.addFetched(fileFolder, str + " " + strVersion, str, linkedHashMap, System.currentTimeMillis());
            Feel.accepted(activity);
            Toasts.makeText(activity, "已获取 " + CheatsPage.count(result.count, "个金手指") + "（版本 " + strVersion + "）" + (result.viaId == null ? "" : "（跨区匹配：" + result.viaId + "）") + "。请开启你想要的项目。", 1).show();
            CheatsPage.rebuild();
        } catch (IOException | RuntimeException e) {
            Feel.refused(activity);
            Log.w("peanuts", "cheats: saving a cheat source: " + e);
            message(activity, "未获取", "金手指未能存入应用的存储空间。请释放一些空间后重试。");
            CheatsPage.rebuild();
        }
    }

    private static void message(Activity activity, String str, String str2) {
        AlertDialog alertDialogCreate = new Sheet(activity).setTitle((CharSequence) str).setMessage((CharSequence) str2).setPositiveButton((CharSequence) "确定", (DialogInterface.OnClickListener) null).create();
        Feel.dialog(alertDialogCreate);
        alertDialogCreate.show();
    }
}
