package dev.peanuts.ui;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import dev.peanuts.GameNames;
import dev.peanuts.touch.ControlsDoc;
import io.github.davdxpx.mistel.mncf.CheatReport;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicBoolean;
import javax.net.ssl.HttpsURLConnection;
import org.json.JSONException;
import org.json.JSONObject;

public final class ShareLinks {
    private static final String CACHE = "share-links.json";
    private static final String ETAG_PREF = "share_links_etag";
    private static final long MIN_GAP_MS = 60000;
    private static volatile Map<String, List<String>> kin;
    private static volatile long lastAsk;
    private static volatile ShareTable table;
    private static Handler ui;
    private static final AtomicBoolean fetching = new AtomicBoolean();
    private static final CopyOnWriteArrayList<Runnable> LISTENERS = new CopyOnWriteArrayList<>();
    private static final ShareTable.Json ORG_JSON = new OrgJson();

    private ShareLinks() {
    }

    private static Handler ui() {
        if (ui == null) {
            ui = new Handler(Looper.getMainLooper());
        }
        return ui;
    }

    static String of(Context context, String str, String str2) {
        return table(context).of(str, str2);
    }

    static List<String> drives(Context context, String str) {
        return table(context).drives(str);
    }

    static boolean any(Context context, String str) {
        return table(context).any(str);
    }

    static boolean pending(Context context, String str) {
        return table(context).pending(str);
    }

    static int count(Context context) {
        return table(context).count();
    }

    private static Map<String, List<String>> kinIndex(Context context) {
        if (kin != null) return kin;
        synchronized (ShareLinks.class) {
            if (kin == null) {
                Map<String, List<String>> m = new HashMap<>();
                try {
                    String txt = readAll(context.getAssets().open("cheats/zh-game-ids.tsv"));
                    for (String line : txt.split("\n")) {
                        if (line.isEmpty() || line.startsWith("#")) continue;
                        String[] f = line.split("\t");
                        if (f.length < 1) continue;
                        String tid = f[0].trim().toUpperCase(java.util.Locale.ROOT);
                        if (tid.length() != 16) continue;
                        List<String> sib = GameNames.siblings(tid);
                        if (sib != null && !sib.isEmpty()) m.put(tid, sib);
                    }
                } catch (IOException | RuntimeException e) {
                    Log.w("peanuts", "share: the stand-ins were not read: " + e);
                }
                kin = m;
            }
        }
        return kin;
    }

    private static ShareTable shown(Context context, ShareTable shareTable) {
        return shareTable.standIns(kinIndex(context));
    }

    static String label(String str) {
        return "p115".equals(str) ? "115 网盘分享" : "夸克网盘分享";
    }

    private static final class OrgJson implements ShareTable.Json {
        OrgJson() {
        }

        @Override // dev.peanuts.ui.ShareTable.Json
        public Object read(String str) throws ShareTable.Bad {
            try {
                return new JSONObject(str);
            } catch (JSONException e) {
                throw new ShareTable.Bad("not JSON: " + e.getMessage(), e);
            }
        }

        @Override // dev.peanuts.ui.ShareTable.Json
        public Object object(Object obj, String str) {
            return ((JSONObject) obj).optJSONObject(str);
        }

        @Override // dev.peanuts.ui.ShareTable.Json
        public String string(Object obj, String str) {
            Object objOpt = ((JSONObject) obj).opt(str);
            if (objOpt instanceof String) {
                return (String) objOpt;
            }
            return null;
        }

        @Override // dev.peanuts.ui.ShareTable.Json
        public boolean bool(Object obj, String str) {
            Object objOpt = ((JSONObject) obj).opt(str);
            if (objOpt instanceof Boolean) {
                return ((Boolean) objOpt).booleanValue();
            }
            return (objOpt instanceof String) && "true".equalsIgnoreCase((String) objOpt);
        }

        @Override // dev.peanuts.ui.ShareTable.Json
        public Iterable<String> keys(Object obj) {
            final Iterator<String> itKeys = ((JSONObject) obj).keys();
            return () -> itKeys;
        }
    }

    static /* synthetic */ void lambda$onChange$0(View view, Runnable runnable) {
        if (view.isAttachedToWindow()) {
            runnable.run();
        }
    }

    static void onChange(final View view, final Runnable runnable) {
        if (view == null || runnable == null) {
            return;
        }
        final Runnable runnable2 = new Runnable() { // from class: dev.peanuts.ui.ShareLinks$$ExternalSyntheticLambda1
            @Override // java.lang.Runnable
            public final void run() {
                ShareLinks.lambda$onChange$0(view, runnable);
            }
        };
        LISTENERS.add(runnable2);
        view.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() { // from class: dev.peanuts.ui.ShareLinks.2
            @Override // android.view.View.OnAttachStateChangeListener
            public void onViewAttachedToWindow(View view2) {
            }

            @Override // android.view.View.OnAttachStateChangeListener
            public void onViewDetachedFromWindow(View view2) {
                ShareLinks.LISTENERS.remove(runnable2);
                view2.removeOnAttachStateChangeListener(this);
            }
        });
    }

    public static void refresh(Context context) {
        final Context applicationContext = context.getApplicationContext();
        table(applicationContext);
        long jCurrentTimeMillis = System.currentTimeMillis();
        if (jCurrentTimeMillis - lastAsk >= 60000 || table == null) {
            lastAsk = jCurrentTimeMillis;
            if (fetching.compareAndSet(false, true)) {
                try {
                    Thread thread = new Thread(new Runnable() { // from class: dev.peanuts.ui.ShareLinks$$ExternalSyntheticLambda0
                        @Override // java.lang.Runnable
                        public final void run() {
                            ShareLinks.fetch(applicationContext);
                        }
                    }, "peanuts-share-links");
                    thread.setDaemon(true);
                    thread.start();
                } catch (Throwable th) {
                    fetching.set(false);
                    Log.w("peanuts", "share: refresh thread not started: " + th);
                }
            }
        }
    }

    private static ShareTable table(Context context) {
        ShareTable shareTable = table;
        if (shareTable != null) {
            return shareTable;
        }
        synchronized (ShareLinks.class) {
            if (table != null) {
                return table;
            }
            Context applicationContext = context.getApplicationContext();
            ShareTable file = readFile(new File(applicationContext.getFilesDir(), CACHE));
            if (file == null) {
                file = readShipped(applicationContext);
            }
            table = shown(applicationContext, file);
            return table;
        }
    }

    private static ShareTable readShipped(Context context) {
        ShareTable shareTable = ShareTable.EMPTY;
        try {
            int identifier = context.getResources().getIdentifier("quark", CheatReport.RAW, context.getPackageName());
            InputStream inputStreamOpenRawResource = identifier != 0 ? context.getResources().openRawResource(identifier) : context.getAssets().open("quark.json");
            try {
                return ShareTable.parse(readAll(inputStreamOpenRawResource), ORG_JSON);
            } finally {
                inputStreamOpenRawResource.close();
            }
        } catch (ShareTable.Bad | IOException | RuntimeException e) {
            Log.w("peanuts", "share: the share links are not readable: " + e);
            return ShareTable.EMPTY;
        }
    }

    private static ShareTable readFile(File file) {
        if (file.isFile() && file.length() > 0 && file.length() <= 2097152) {
            try {
                FileInputStream fileInputStream = new FileInputStream(file);
                try {
                    ShareTable shareTable = ShareTable.parse(readAll(fileInputStream), ORG_JSON);
                    fileInputStream.close();
                    return shareTable;
                } catch (Throwable th) {
                    try {
                        fileInputStream.close();
                    } catch (Throwable th2) {
                        th.addSuppressed(th2);
                    }
                    throw th;
                }
            } catch (ShareTable.Bad | IOException | RuntimeException unused) {
            }
        }
        return null;
    }

    private static String readAll(InputStream inputStream) throws IOException {
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        byte[] bArr = new byte[8192];
        while (true) {
            int i = inputStream.read(bArr);
            if (i > 0) {
                if (byteArrayOutputStream.size() + i > 2097152) {
                    throw new IOException("share links too large");
                }
                byteArrayOutputStream.write(bArr, 0, i);
            } else {
                return new String(byteArrayOutputStream.toByteArray(), StandardCharsets.UTF_8);
            }
        }
    }

            public static void fetch(Context context) {
        try {
            String string = context.getSharedPreferences("peanuts", 0).getString(ETAG_PREF, null);
            for (String str : ShareRemote.urls()) {
                try {
                    String[] strArr = get(str, string);
                    if (strArr == null) {
                        break;
                    }
                    ShareTable shareTable = ShareRemote.parse(strArr[0], ORG_JSON, table);
                    if (shareTable != null) {
                        ShareTable shareTableShown = shown(context, shareTable);
                        String str2 = strArr[1];
                        if (ShareRemote.same(shareTableShown, table)) {
                            saveEtag(context, str2);
                            break;
                        } else if (writeFile(new File(context.getFilesDir(), CACHE), strArr[0])) {
                            table = shareTableShown;
                            saveEtag(context, str2);
                            notifyChanged();
                            break;
                        }
                    }
                } catch (IOException | RuntimeException e) {
                    Log.w("peanuts", "share: " + str + ": " + e);
                }
            }
            fetching.set(false);
        } catch (Throwable th) {
            fetching.set(false);
            throw th;
        }
    }

    private static void saveEtag(Context context, String str) {
        if (str == null || str.isEmpty()) {
            return;
        }
        context.getSharedPreferences("peanuts", 0).edit().putString(ETAG_PREF, str).apply();
    }

    private static String[] get(String str, String str2) throws IOException {
        HttpsURLConnection httpsURLConnection = (HttpsURLConnection) new URL(str).openConnection();
        httpsURLConnection.setRequestProperty("User-Agent", "PeanutsNative-share-links");
        httpsURLConnection.setRequestProperty("Accept", "application/json");
        httpsURLConnection.setRequestProperty("Accept-Encoding", "identity");
        if (str2 != null && !str2.isEmpty()) {
            httpsURLConnection.setRequestProperty("If-None-Match", str2);
        }
        httpsURLConnection.setConnectTimeout(ControlsDoc.STEP_MAX_MS);
        httpsURLConnection.setReadTimeout(15000);
        httpsURLConnection.setInstanceFollowRedirects(true);
        try {
            int responseCode = httpsURLConnection.getResponseCode();
            if (responseCode == 304) {
                httpsURLConnection.disconnect();
                return null;
            }
            if (responseCode != 200) {
                throw new IOException("HTTP " + responseCode);
            }
            InputStream inputStream = httpsURLConnection.getInputStream();
            try {
                String all = readAll(inputStream);
                if (inputStream != null) {
                    inputStream.close();
                }
                String[] strArr = {all, httpsURLConnection.getHeaderField("ETag")};
                httpsURLConnection.disconnect();
                return strArr;
            } catch (Throwable th) {
                if (inputStream != null) {
                    try {
                        inputStream.close();
                    } catch (Throwable th2) {
                        th.addSuppressed(th2);
                    }
                }
                throw th;
            }
        } catch (Throwable th3) {
            httpsURLConnection.disconnect();
            throw th3;
        }
    }

    private static boolean writeFile(File file, String str) {
        try {
            File parentFile = file.getParentFile();
            if (parentFile != null) {
                parentFile.mkdirs();
            }
            File file2 = new File(parentFile, "share-links.json.tmp");
            FileOutputStream fileOutputStream = new FileOutputStream(file2);
            try {
                fileOutputStream.write(str.getBytes(StandardCharsets.UTF_8));
                fileOutputStream.close();
                try {
                    Files.move(file2.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
                } catch (IOException unused) {
                    Files.move(file2.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING);
                }
                file2.delete();
                return true;
            } catch (Throwable th) {
                try {
                    fileOutputStream.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
                throw th;
            }
        } catch (IOException | RuntimeException e) {
            Log.w("peanuts", "share: the table was not saved: " + e);
            return false;
        }
    }

    private static void notifyChanged() {
        Handler handlerUi = ui();
        Iterator<Runnable> it = LISTENERS.iterator();
        while (it.hasNext()) {
            handlerUi.post(it.next());
        }
    }
}
