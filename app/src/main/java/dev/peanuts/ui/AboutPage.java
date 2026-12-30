package dev.peanuts.ui;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.res.AssetManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.util.LruCache;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Predicate;

import dev.peanuts.GameNames;
import dev.peanuts.app.R;
import dev.peanuts.build.Aliases;

/**
 * Settings › About: a Segmented at its top right, Overview, Games, Credits and Licenses.
 * <ul>
 * <li>Overview: the app's badge, its name and version (the build tag below, to copy), what it is, Check for updates, the website, GitHub, the
 *     project's own Forgejo and Questions and answers; beside it Peanuts
 * cracked, the app's own peanut cracked open (CrackedPeanut) over the count.</li>
 * <li>Games: the games with a build kit in the feed (GameCatalog), when the feed was checked and the refresh button, a search over them (GameSearch: names, short names, title IDs, a file's name), All, the ones
 * new in this version and the ones with a companion, each a card with the cover the library shows or its letter, its name, versions and tag, In your
 * library, and why a search found it; a card opens the game's page (GameCatalogPage). With a controller Y goes to the search, ZL and ZR jump by letter,
 * L and R change the filter; on a second screen the game the focus is on is explained.</li>
 * <li>Credits: the makers of the three projects, and up to ten contributors, the rest behind Everyone on GitHub (AboutData).</li>
 * <li>Licenses: what Peanuts Native is built on and what it carries, each opening its page or notice.</li>
 * </ul>
 * The tab, the Games filter and its search are kept while the app runs. Upstream's own About card (its build tag, "Bananas Popped" and list of games) is left out:
 * its three things are here.
 */
final class AboutPage {
    private AboutPage() {}

    static final String[] TABS = {"概览", "游戏", "致谢", "许可证"};
    private static int tab, filter;

    /** The About section's page below its top: the tabs and the one picked. update and faq press the App and Help rows' own actions */
    static void fill(Activity a, LinearLayout col, boolean wide, CharSequence buildTag, Runnable update, Runnable faq) {
        LinearLayout body = new LinearLayout(a);
        body.setOrientation(LinearLayout.VERTICAL);
        PUi.Segmented seg = new PUi.Segmented(a, TABS, tab, i -> {
            tab = i;
            Haptics.play(col, Haptics.Word.CLICK);
            render(a, body, wide, buildTag, update, faq);
            Motion.enterPage(body, 0);
        });
        LinearLayout.LayoutParams sp = wide ? new LinearLayout.LayoutParams(PUi.dp(a, 380), ViewGroup.LayoutParams.WRAP_CONTENT) : PUi.fill();
        if (wide) sp.gravity = Gravity.END;
        PUi.add(col, seg, wide ? 4 : 12, sp);
        PUi.add(col, body, 14);
        render(a, body, wide, buildTag, update, faq);
    }

    private static void render(Activity a, LinearLayout body, boolean wide, CharSequence buildTag, Runnable update, Runnable faq) {
        body.removeAllViews();
        field = null;
        switch (tab) {
            case 1: games(a, body, wide); break;
            case 2: credits(a, body, wide); break;
            case 3: licenses(a, body, wide); break;
            default: overview(a, body, wide, buildTag, update, faq);
        }
        View first = tab == 1 && body.getChildCount() > 1 ? SettingsPage.firstClickable(body.getChildAt(1)) : null;   // Games: the first chip, not the search field (Y goes there)
        if (first == null) first = SettingsPage.firstClickable(body);   // a controller: right from the sidebar, or down from the tabs, lands here (Overview: Check for updates)
        if (first == null) return;
        first.setFocusedByDefault(true);
        if (first.getId() == View.NO_ID) first.setId(View.generateViewId());
        ViewGroup col = body.getParent() instanceof ViewGroup ? (ViewGroup) body.getParent() : null;   // the tabs: down goes here (the page's ScrollView
        if (col != null) for (int i = 0; i < col.getChildCount(); i++) {                             // moves the focus by its own search, nearest first)
            if (!(col.getChildAt(i) instanceof PUi.Segmented)) continue;
            ViewGroup seg = (ViewGroup) col.getChildAt(i);
            for (int k = 0; k < seg.getChildCount(); k++) seg.getChildAt(k).setNextFocusDownId(first.getId());
        }
    }

    // ---- Overview ----

    private static void overview(Activity a, LinearLayout body, boolean wide, CharSequence buildTag, Runnable update, Runnable faq) {
        LinearLayout info = new LinearLayout(a);
        info.setOrientation(LinearLayout.VERTICAL);
        LinearLayout top = PUi.row(a);
        top.addView(Themes.badge(a, 68));
        LinearLayout names = new LinearLayout(a);
        names.setOrientation(LinearLayout.VERTICAL);
        names.setPadding(PUi.dp(a, 14), 0, 0, 0);
        names.addView(PUi.text(a, "Peanuts Native", 24, R.color.pn_text, 800));
        String id = dev.peanuts.update.Shown.version(dev.peanuts.app.BuildConfig.NX_PEANUTS_ID);
        if (!id.isEmpty()) PUi.add(names, PUi.text(a, id, 15, R.color.pn_text_2, 600), 2);
        if (!dev.peanuts.app.BuildConfig.NX_PEANUTS_ID.isEmpty()) {
            TextView fork = PUi.chip(a, dev.peanuts.app.Prefs.FORK);
            fork.setTextIsSelectable(true);
            PUi.add(names, fork, 4, PUi.wrap());
        }
        top.addView(names, PUi.weight());
        info.addView(top);
        if (buildTag != null && buildTag.length() > 0 && !buildTag.toString().equals(id)) {   // which build this is, to copy into a report (every log starts with it)
            TextView tag = PUi.chip(a, buildTag);
            tag.setTextIsSelectable(true);
            PUi.add(info, tag, 10, PUi.wrap());
        }
        TextView what = PUi.body(a, "在这台设备上原生游玩你自己的 Switch 游戏。");
        what.setLineSpacing(0, 1.3f);
        PUi.add(info, what, 12);
        if (!dev.peanuts.app.BuildConfig.NX_PEANUTS_ID.isEmpty()) {
            StringBuilder sb = new StringBuilder("本版本是 " + dev.peanuts.app.Prefs.FORK + "：在 Peanuts Native 基础上修改（界面与游戏名汉化等），以 GPL-3.0-or-later 授权，与上游作者无关。");
            if (!dev.peanuts.app.BuildConfig.NX_COMMIT.isEmpty() && !"unknown".equals(dev.peanuts.app.BuildConfig.NX_COMMIT)) {
                sb.append("本版本对应的源码版本：").append(dev.peanuts.app.BuildConfig.NX_COMMIT).append("。");
            }
            sb.append("需要本版本源码的，请通过发布页面提供的联系方式索取。");
            TextView small = PUi.small(a, sb.toString());
            small.setLineSpacing(0, 1.3f);
            PUi.add(info, small, 8);
        }
        Flow buttons = new Flow(a, PUi.dp(a, 8));
        buttons.addView(PUi.button(a, "检查更新", PUi.Kind.PRIMARY, v -> update.run()));
        buttons.addView(PUi.button(a, "官网", PUi.Kind.TONAL, v -> open(a, AboutData.SITE)));
        buttons.addView(PUi.button(a, "GitHub", PUi.Kind.TONAL, v -> open(a, AboutData.REPO)));
        buttons.addView(PUi.button(a, "Forgejo", PUi.Kind.TONAL, v -> open(a, AboutData.MIRROR)));
        buttons.addView(PUi.button(a, "常见问答", PUi.Kind.TONAL, v -> faq.run()));
        PUi.add(info, buttons, 14);
        View cracked = crackedCard(a, wide);
        if (wide) {
            LinearLayout row = PUi.row(a);
            row.setGravity(Gravity.TOP);
            row.addView(info, PUi.weight());
            LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(PUi.dp(a, 200), ViewGroup.LayoutParams.WRAP_CONTENT);
            cp.setMarginStart(PUi.dp(a, 14));
            row.addView(cracked, cp);
            body.addView(row, PUi.fill());
        } else {
            body.addView(info, PUi.fill());
            PUi.add(body, cracked, 16);
        }
    }

    /** Peanuts cracked: the peanut, open, in a round tile; the count under it, kept up to date while it shows */
    private static View crackedCard(Activity a, boolean wide) {
        LinearLayout card = PUi.card(a);
        card.setGravity(Gravity.CENTER_HORIZONTAL);
        int p = PUi.dp(a, 16);
        card.setPadding(p, p, p, p);
        FrameLayout disc = new FrameLayout(a);
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.OVAL);
        g.setColor(PUi.col(a, R.color.pn_tint));
        disc.setBackground(g);
        disc.addView(new CrackedPeanut(a), new FrameLayout.LayoutParams(PUi.dp(a, 112), PUi.dp(a, 112), Gravity.CENTER));
        card.addView(disc, new LinearLayout.LayoutParams(PUi.dp(a, 120), PUi.dp(a, 120)));
        TextView count = PUi.text(a, number(Cracked.total(a)), 30, R.color.pn_text, 800);
        count.setFontFeatureSettings("tnum");
        count.setGravity(Gravity.CENTER);
        PUi.add(card, count, 6, PUi.wrap());
        TextView label = PUi.text(a, "敲碎的花生", 15, R.color.pn_text, 700);
        label.setGravity(Gravity.CENTER);
        PUi.add(card, label, 0, PUi.wrap());
        card.setContentDescription(number(Cracked.total(a)) + " 颗花生已敲碎");
        Runnable update = () -> { long n = Cracked.total(a); count.setText(number(n)); card.setContentDescription(number(n) + " 颗花生已敲碎"); };
        card.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override public void onViewAttachedToWindow(View v) { Cracked.listen(a, update); update.run(); Cracked.settle(a); }
            @Override public void onViewDetachedFromWindow(View v) { Cracked.unlisten(update); }
        });
        return card;
    }

    static String number(long n) { return java.text.NumberFormat.getIntegerInstance().format(n); }

    // ---- Games ----

    private static String query = "";    // the Games tab's search, kept while the app runs (Home's Find brings one: search)
    private static EditText field;       // the search field of the Games tab that shows, null on another tab
    private static final android.os.Handler UI = new android.os.Handler(android.os.Looper.getMainLooper());
    private static final int THUMB_CACHE_MAX = 256, THUMB_RETRY_MAX = 3, THUMB_RETRY_MS = 20000;
    private static final LruCache<String, Bitmap> THUMB_CACHE = new LruCache<>(THUMB_CACHE_MAX);
    private static final Set<String> THUMB_LOADING = Collections.synchronizedSet(new HashSet<>());
    private static final Set<String> THUMB_MISSING = Collections.synchronizedSet(new HashSet<>());
    private static final Map<String, long[]> THUMB_RETRY = Collections.synchronizedMap(new HashMap<>());
    private static final ExecutorService THUMB_THREADS = Executors.newFixedThreadPool(2, r -> {
        Thread t = new Thread(r, "peanuts-about-cover");
        t.setDaemon(true);
        return t;
    });
    private static Runnable typed, explaining;

    /** Home's Find matched none of the player's games: About opens on Games with its words (Library.noHit, then Settings › About) */
    static void search(String q) { tab = 1; filter = 0; query = q == null ? "" : q.trim(); }

    /** How many games of the catalog the search finds for these words (Home's Find, when none of the player's games has them) */
    static int matches(Context c, String q) {
        if (q == null || q.trim().isEmpty()) return 0;
        return GameSearch.find(GameCatalog.searchList(GameCatalog.all(c)), q).hits.size();
    }

    /** Back (B) while the search field has the focus: the focus leaves it and the keyboard goes, Settings stays; true when it did (SettingsPage.onBack) */
    static boolean onBack(Activity a) {
        EditText f = field;
        if (f == null || !f.hasFocus() || !f.isAttachedToWindow() || f.getContext() != a) return false;
        keyboard(f, false);
        View next = f.focusSearch(View.FOCUS_DOWN);
        if (next != null) next.requestFocus(); else f.clearFocus();
        return true;
    }

    /** One card: a game and its regional releases in the catalog, grouped by GameNames.groupKey */
    private static final class Shown {
        final List<GameCatalog.Entry> all = new ArrayList<>();
        final String key, name, orig;
        GameSearch.Hit hit;
        GameCatalog.Entry hitEntry;
        Shown(String key, String name, String orig) { this.key = key; this.name = name; this.orig = orig; }
        /** The name on the card: the Chinese name, with the catalog's own name after it when it differs */
        String label() {
            if (orig == null || orig.isEmpty() || orig.equals(name)) return name;
            return name + "（" + orig + "）";
        }
        /** The entry a card shows: the first in the library, else the first of the group */
        GameCatalog.Entry game() {
            for (GameCatalog.Entry e : all) if (GameCatalog.state(e.titleId) != null) return e;
            return all.get(0);
        }
        boolean any(Predicate<GameCatalog.Entry> p) {
            for (GameCatalog.Entry e : all) if (p.test(e)) return true;
            return false;
        }
    }

    private static Map<String, Shown> group(List<GameCatalog.Entry> list) {
        LinkedHashMap<String, Shown> out = new LinkedHashMap<>();
        for (GameCatalog.Entry e : list) {
            String catalog = GameNames.catalog(e.titleId, e.name);
            String key = GameNames.groupKey(e.titleId, e.name);
            Shown s = out.get(key);
            if (s == null) {
                s = new Shown(key, catalog, e.name);
                out.put(key, s);
            }
            s.all.add(e);
        }
        return out;
    }

    private static void games(Activity a, LinearLayout body, boolean wide) {
        if (GameCatalog.all(a).isEmpty()) { field = null; body.addView(PUi.small(a, "此版本不含游戏列表。")); return; }
        LinearLayout results = new LinearLayout(a);
        results.setOrientation(LinearLayout.VERTICAL);
        body.addView(searchField(a, results, wide), PUi.fill());
        LinearLayout source = PUi.row(a);
        PUi.add(body, source, 8);
        PUi.add(body, results, 8);
        source(a, source, results, wide, null);
        results(a, results, wide);
        if (KitsUi.feed() == null) KitsUi.refreshSummaryAsync(a, () -> {
            if (!results.isAttachedToWindow()) return;
            source(a, source, results, wide, null);
            results(a, results, wide);
        });
    }

    /** Where the list is from and how old it is, and the refresh button, which fetches the kits' feed also while downloads are off (the player asks for it here) */
    private static void source(Activity a, LinearLayout row, LinearLayout results, boolean wide, String said) {
        row.removeAllViews();
        String from = GameCatalog.fromFeed(a) ? "列表来自构建套件，检查于 " + KitsPage.ago(KitsUi.fetchedAt()) + "。"
                : "当前是本版本自带的列表。点「检查更新」可从构建套件获取完整列表。";
        row.addView(PUi.small(a, said == null ? from : said), PUi.weight());
        android.widget.Button b = PUi.button(a, "检查更新", PUi.Kind.QUIET, null);
        b.setOnClickListener(Haptics.on(Haptics.Word.CLICK, v -> {
            b.setEnabled(false);
            b.setText("检查中");
            Context app = a.getApplicationContext();
            new Thread(() -> {
                dev.peanuts.build.PnkFeedClient.FeedSnapshot s = null;
                try {
                    s = dev.peanuts.build.PnkFeedClient.syncFeedManual(app, null);
                } catch (OutOfMemoryError | RuntimeException e) {
                    android.util.Log.w("peanuts", "games: the kits' list was not checked: " + e);
                }
                boolean ok = s != null && s.signatureVerified && s.error == null;
                if (ok) KitsUi.cacheSnapshot(s);
                else android.util.Log.w("peanuts", "games: the kits' list was not checked: " + (s == null ? "error" : s.error));
                final boolean good = ok;
                a.runOnUiThread(() -> {
                    if (good) KitsUi.kitChanged();
                    if (!row.isAttachedToWindow()) return;
                    source(a, row, results, wide, good ? null : "列表没能获取。请联网后再试一次。");
                    if (good) results(a, results, wide);
                });
            }, "games-check").start();
        }));
        row.addView(b, PUi.wrap());
    }

    /** The search field: the magnifier, the words, and an x that empties it. Typing searches as it goes; Done or Enter hides the keyboard */
    private static View searchField(Activity a, LinearLayout results, boolean wide) {
        LinearLayout f = PUi.row(a);
        f.setPadding(PUi.dp(a, 14), 0, PUi.dp(a, 4), 0);
        f.setBackground(PUi.round(PUi.col(a, R.color.pn_tint), PUi.dp(a, 999), 0, 0));
        ImageView glass = new ImageView(a);
        glass.setImageDrawable(PUi.icon(a, R.drawable.ic_search, R.color.pn_accent));
        glass.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        f.addView(glass, new LinearLayout.LayoutParams(PUi.dp(a, 22), PUi.dp(a, 22)));
        EditText e = new EditText(a);
        e.setHint("搜索名称、简称或标题 ID");
        e.setText(query);
        e.setSelection(query.length());
        e.setSingleLine(true);
        e.setBackground(null);
        e.setTextSize(16);
        e.setTextColor(PUi.col(a, R.color.pn_text));
        e.setHintTextColor(PUi.col(a, R.color.pn_text_2));
        e.setImeOptions(EditorInfo.IME_ACTION_SEARCH | EditorInfo.IME_FLAG_NO_EXTRACT_UI);
        e.setPadding(PUi.dp(a, 10), 0, PUi.dp(a, 6), 0);
        e.setContentDescription("搜索游戏");
        f.addView(e, new LinearLayout.LayoutParams(0, PUi.dp(a, 48), 1));
        ImageView x = new ImageView(a);
        x.setImageDrawable(CoverMarks.icon(a, "close", PUi.col(a, R.color.pn_text)));
        x.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        x.setPadding(PUi.dp(a, 10), PUi.dp(a, 10), PUi.dp(a, 10), PUi.dp(a, 10));
        x.setContentDescription("清除搜索");
        x.setBackground(PUi.ripple(a, PUi.round(PUi.col(a, R.color.pn_tint), PUi.dp(a, 999), 0, 0)));
        x.setOnClickListener(Haptics.on(Haptics.Word.CLICK, v -> e.setText("")));
        x.setVisibility(query.isEmpty() ? View.INVISIBLE : View.VISIBLE);
        f.addView(x, new LinearLayout.LayoutParams(PUi.dp(a, 40), PUi.dp(a, 40)));
        e.addTextChangedListener(new android.text.TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int af) {}
            @Override public void onTextChanged(CharSequence s, int st, int b, int c) {}
            @Override public void afterTextChanged(android.text.Editable s) {
                String q = s.toString().trim();
                x.setVisibility(s.length() == 0 ? View.INVISIBLE : View.VISIBLE);
                if (q.equals(query)) return;
                query = q;
                if (typed != null) UI.removeCallbacks(typed);
                typed = () -> { if (results.isAttachedToWindow()) results(a, results, wide); };
                UI.postDelayed(typed, 120);   // a word typed fast is searched once
            }
        });
        e.setOnEditorActionListener((v, id, ev) -> {
            keyboard(e, false);
            View first = SettingsPage.firstClickable(results);
            if (first != null && !e.isInTouchMode()) first.requestFocus();
            return true;
        });
        e.setOnFocusChangeListener((v, has) -> { if (has) explainSearch(a); });
        field = e;
        return f;
    }

    private static void keyboard(EditText e, boolean show) {
        InputMethodManager im = e.getContext().getSystemService(InputMethodManager.class);
        if (im == null) return;
        if (show) im.showSoftInput(e, InputMethodManager.SHOW_IMPLICIT); else im.hideSoftInputFromWindow(e.getWindowToken(), 0);
    }

    /** The filter chips with their counts, what the search says, the cards, and the close matches under them */
    private static void results(Activity a, LinearLayout box, boolean wide) {
        box.removeAllViews();
        List<GameCatalog.Entry> all = GameCatalog.all(a);
        Map<String, Shown> groups = group(all);
        List<Shown> list = new ArrayList<>(), close = new ArrayList<>();
        GameSearch.Found found = query.isEmpty() ? null : GameSearch.find(GameCatalog.searchList(all), query);
        if (found == null) list.addAll(groups.values());
        else {
            HashSet<String> seen = new HashSet<>();
            for (GameSearch.Hit h : found.hits) {
                GameCatalog.Entry e = GameCatalog.entry(all, h.game);
                Shown s = e == null ? null : groups.get(GameNames.groupKey(e.titleId, e.name));
                if (s == null || !seen.add(s.key)) continue;
                s.hit = h;
                s.hitEntry = e;
                list.add(s);
            }
            for (GameSearch.Game g : found.close) {
                GameCatalog.Entry e = GameCatalog.entry(all, g);
                Shown s = e == null ? null : groups.get(GameNames.groupKey(e.titleId, e.name));
                if (s != null && !list.contains(s) && !close.contains(s)) close.add(s);
            }
        }
        List<Shown> fresh = new ArrayList<>(), comp = new ArrayList<>(), shares = new ArrayList<>(), zhList = new ArrayList<>(), swapList = new ArrayList<>(), otherList = new ArrayList<>(), fanList = new ArrayList<>(), noneList = new ArrayList<>();
        for (Shown s : list) {
            if (s.any(e -> e.isNew)) fresh.add(s);
            if (s.any(e -> e.companion)) comp.add(s);
            if (s.any(e -> ShareLinks.any(a, e.titleId))) shares.add(s);
            String zh = zhState(a, s);
            if ("zh".equals(zh)) zhList.add(s);
            else if ("swap".equals(zh)) swapList.add(s);
            else if (dev.peanuts.build.BuildListener.OTHER.equals(zh)) otherList.add(s);
            else if ("fan".equals(zh)) fanList.add(s);
            else noneList.add(s);
        }
        final List<List<Shown>> filters = java.util.Arrays.asList(list, fresh, comp, shares, zhList, swapList, otherList, fanList, noneList);
        int[] counts = {list.size(), fresh.size(), comp.size(), shares.size(), zhList.size(), swapList.size(), otherList.size(), fanList.size(), noneList.size()};
        boolean[] has = new boolean[9];   // a filter the list has games for: searching, its chip stays with its count, also 0
        has[0] = true;
        for (int i = 1; i < 9; i++) has[i] = counts[i] > 0;
        String[] labels = {"全部", "本版新增 " + GameCatalog.appVersion, "含双屏伴侣", "有网盘", "自带中文", "换区中文", "别区有中文", "民间汉化", "无中文"};
        LinearLayout grid = new LinearLayout(a);
        grid.setOrientation(LinearLayout.VERTICAL);
        Flow chips = new Flow(a, PUi.dp(a, 8));
        List<TextView> chipViews = new ArrayList<>();
        if (filter < 0 || filter >= labels.length || !has[filter]) filter = 0;
        for (int i = 0; i < labels.length; i++) {
            if (!has[i]) continue;
            int k = i;
            TextView chip = filterChip(a, labels[i], counts[i]);
            chip.setOnClickListener(v -> {
                if (filter == k) return;
                filter = k;
                Haptics.play(v, Haptics.Word.CLICK);
                for (TextView t : chipViews) styleChip(a, t, ((Integer) t.getTag()) == filter);
                grid(a, grid, wide, filters.get(filter), chipViews);
                Motion.enterPage(grid, 0);
            });
            chip.setTag(k);
            chip.setOnKeyListener(keys(a, grid, chipViews));
            chipViews.add(chip);
            chips.addView(chip);
        }
        for (TextView t : chipViews) styleChip(a, t, ((Integer) t.getTag()) == filter);
        box.addView(chips, PUi.fill());
        if (found != null && list.isEmpty()) {
            String said = found.idUnknown ? "本应用不含这个标题 ID 的游戏。列表里是它支持构建的全部游戏。"
                    : "没有匹配 “" + query + "” 的游戏。" + (close.isEmpty() ? " 可以试试简称，或你文件上的标题 ID。" : "");
            PUi.add(box, PUi.body(a, said), 12);
        }
        PUi.add(box, grid, 12);
        grid(a, grid, wide, filters.get(filter), chipViews);
        if (!close.isEmpty()) {
            PUi.add(box, PUi.section(a, "相近的结果"), PUi.SECTION_GAP);
            LinearLayout near = new LinearLayout(a);
            near.setOrientation(LinearLayout.VERTICAL);
            PUi.add(box, near, 8);
            grid(a, near, wide, close, chipViews);
        }
    }

    /** The Chinese status of a card: swap wins, then zh, fan, other; none when every release is none */
    private static String zhState(Activity a, Shown shown) {
        int best = 4;
        for (GameCatalog.Entry e : shown.all) {
            String s = ZhStatus.of(a, e.titleId);
            if ("swap".equals(s)) return "swap";
            int rank = "zh".equals(s) ? 0 : "fan".equals(s) ? 1 : dev.peanuts.build.BuildListener.OTHER.equals(s) ? 2 : 3;
            if (rank < best) best = rank;
        }
        return best == 0 ? "zh" : best == 1 ? "fan" : best == 2 ? dev.peanuts.build.BuildListener.OTHER : "none";
    }

    static String zhBadge(String state) {
        if ("none".equals(state)) return "无中文";
        if (dev.peanuts.build.BuildListener.OTHER.equals(state)) return "别区有中文";
        if ("fan".equals(state)) return "汉化";
        if ("swap".equals(state)) return "换区中文";
        return null;
    }

    static String zhSay(String state) {
        return "none".equals(state) ? "没有中文" : dev.peanuts.build.BuildListener.OTHER.equals(state) ? "中文在别的区服，本应用还没有适配"
                : "fan".equals(state) ? "中文靠民间汉化" : "swap".equals(state) ? "换一个区服就有中文" : "";
    }

    /** A small badge of a card (share, pending verification, Chinese status) */
    private static TextView badge(Activity a, String text, int color) {
        TextView t = PUi.text(a, text, 12, color, 600);
        t.setSingleLine(true);
        t.setGravity(Gravity.CENTER);
        t.setIncludeFontPadding(false);
        t.setBackground(PUi.round(PUi.col(a, R.color.pn_tint), PUi.dp(a, 999), 0, 0));
        t.setPadding(PUi.dp(a, 6), 0, PUi.dp(a, 6), 0);
        t.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        return t;
    }

    private static TextView filterChip(Activity a, String label, int count) {
        TextView t = PUi.text(a, label + "  " + count, 14, R.color.pn_text, 700);
        t.setGravity(Gravity.CENTER_VERTICAL);
        t.setMinHeight(PUi.dp(a, 40));
        t.setPadding(PUi.dp(a, 14), 0, PUi.dp(a, 14), 0);
        t.setClickable(true);
        t.setFocusable(true);
        t.setContentDescription(label + ", " + count + " 款游戏");   // a search finds one game often
        return t;
    }

    private static void styleChip(Activity a, TextView t, boolean on) {
        t.setBackground(on ? PUi.round(PUi.col(a, R.color.pn_primary), PUi.dp(a, 14), 0, 0) : PUi.ripple(a, PUi.round(PUi.col(a, R.color.pn_tint), PUi.dp(a, 14), 0, 0)));
        t.setTextColor(PUi.col(a, on ? R.color.pn_on_primary : R.color.pn_text));
        t.setSelected(on);
    }

    /** The cards, as many side by side as fit at about 220 dp each */
    private static void grid(Activity a, LinearLayout grid, boolean wide, List<Shown> games, List<TextView> chips) {
        grid.removeAllViews();
        int avail = SettingsPage.paneDp(a);
        int cols = Math.max(1, Math.min(3, avail / 220));
        LinearLayout row = null;
        for (int i = 0; i < games.size(); i++) {
            if (i % cols == 0) { row = PUi.row(a); row.setGravity(Gravity.TOP); PUi.add(grid, row, i == 0 ? 0 : 8); }
            LinearLayout.LayoutParams lp = PUi.weight();
            if (i % cols > 0) lp.setMarginStart(PUi.dp(a, 8));
            View card = gameCard(a, games.get(i));
            card.setOnKeyListener(keys(a, grid, chips));
            row.addView(card, lp);
        }
        if (row != null) for (int k = games.size() % cols; k > 0 && k < cols; k++) {   // the last row's empty places keep the cards' width
            LinearLayout.LayoutParams lp = PUi.weight();
            lp.setMarginStart(PUi.dp(a, 8));
            row.addView(new View(a), lp);
        }
    }

    /** A card's cover: the library's own cover, else the built-in cover (also through the regional alias), else the game's letter */
    private static View thumb(Activity a, String titleId, String name, boolean inLibrary, int sizeDp) {
        TextView tile = PUi.tile(a, name, sizeDp);
        Bitmap cover = inLibrary ? GameCatalog.cover(titleId) : null;
        String key = titleId == null ? "" : titleId.toUpperCase(Locale.ROOT);
        if (cover == null) cover = THUMB_CACHE.get(key);
        if (cover != null) { PUi.tileIcon(tile, cover); return tile; }
        int px = Math.max(1, PUi.dp(a, sizeDp));
        if (!key.isEmpty() && thumbWorthAsking(key) && THUMB_LOADING.add(key)) thumbLater(a, key, px, tile);
        return tile;
    }

    private static boolean thumbWorthAsking(String key) {
        if (THUMB_MISSING.contains(key)) return false;
        long[] r = THUMB_RETRY.get(key);
        if (r == null) return true;
        return r[0] < THUMB_RETRY_MAX && System.currentTimeMillis() >= r[1];
    }

    private static void thumbLater(Activity a, final String key, final int px, final TextView tile) {
        final AssetManager assets = a.getApplicationContext().getAssets();
        THUMB_THREADS.execute(() -> {
            final Bitmap b = builtinThumb(assets, key, px);
            final boolean carried = b != null || coverCarried(assets, key);
            UI.post(() -> {
                if (b != null) {
                    THUMB_CACHE.put(key, b);
                    THUMB_RETRY.remove(key);
                    if (tile.isAttachedToWindow()) PUi.tileIcon(tile, b);
                } else if (carried) {
                    long[] r = THUMB_RETRY.get(key);
                    if (r == null) r = new long[] {0, 0};
                    r[0]++;
                    r[1] = System.currentTimeMillis() + THUMB_RETRY_MS;
                    THUMB_RETRY.put(key, r);
                } else {
                    THUMB_MISSING.add(key);
                }
                THUMB_LOADING.remove(key);
            });
        });
    }

    /** Whether the app carries a cover for the title or its regional alias (the asset exists but did not decode: worth a later retry) */
    private static boolean coverCarried(AssetManager assets, String titleId) {
        if (assets == null || titleId == null || titleId.isEmpty()) return false;
        String[] ids = {titleId, Aliases.source(titleId)};
        for (String id : ids) {
            if (id == null || id.isEmpty()) continue;
            try (InputStream in = assets.open("covers/" + id.toUpperCase(Locale.ROOT) + ".webp")) {
                return true;
            } catch (IOException | RuntimeException ignored) {
                // try the alias, else none
            }
        }
        return false;
    }

    /** A sampled square thumbnail of the built-in cover (title ID, then its regional alias) in RGB_565, scaled to px */
    private static Bitmap builtinThumb(AssetManager assets, String titleId, int px) {
        if (assets == null || titleId == null || titleId.isEmpty() || px <= 0) return null;
        String[] ids = {titleId, Aliases.source(titleId)};
        for (String id : ids) {
            if (id == null || id.isEmpty()) continue;
            String path = "covers/" + id.toUpperCase(Locale.ROOT) + ".webp";
            try {
                BitmapFactory.Options bounds = new BitmapFactory.Options();
                bounds.inJustDecodeBounds = true;
                try (InputStream in = assets.open(path)) { BitmapFactory.decodeStream(in, null, bounds); }
                if (bounds.outWidth <= 0 || bounds.outHeight <= 0) continue;
                BitmapFactory.Options opts = new BitmapFactory.Options();
                opts.inSampleSize = 1;
                while (bounds.outWidth / (opts.inSampleSize * 2) >= px && bounds.outHeight / (opts.inSampleSize * 2) >= px) opts.inSampleSize *= 2;
                opts.inPreferredConfig = Bitmap.Config.RGB_565;
                Bitmap b;
                try (InputStream in = assets.open(path)) { b = BitmapFactory.decodeStream(in, null, opts); }
                if (b == null) {
                    BitmapFactory.Options plain = new BitmapFactory.Options();
                    plain.inSampleSize = opts.inSampleSize;
                    try (InputStream in = assets.open(path)) { b = BitmapFactory.decodeStream(in, null, plain); }
                }
                if (b == null) continue;
                if (b.getWidth() == px && b.getHeight() == px) return b;
                Bitmap scaled = Bitmap.createScaledBitmap(b, px, px, true);
                if (scaled != b) b.recycle();
                return scaled;
            } catch (IOException | RuntimeException ignored) {
                // try the alias, else none
            }
        }
        return null;
    }

    /** A game's card: the cover the library shows or its letter, its name, the versions this app builds, its tag, In your library, and why a search found it */
    private static View gameCard(Activity a, Shown s) {
        GameCatalog.Entry g = s.game();
        LinearLayout card = PUi.card(a);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        int p = PUi.dp(a, 8);
        card.setPadding(p, p, p, p);
        String mine = null;
        GameCatalog.Entry owned = null;
        for (GameCatalog.Entry e : s.all) {
            String st = GameCatalog.state(e.titleId);
            if (st != null) { mine = st; owned = e; break; }
        }
        String label = s.label();
        card.addView(thumb(a, g.titleId, s.name, owned != null, 44));
        LinearLayout col = new LinearLayout(a);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setPadding(PUi.dp(a, 10), 0, 0, 0);
        TextView name = PUi.text(a, label, 14, R.color.pn_text, 600);
        name.setSingleLine(true);
        name.setEllipsize(TextUtils.TruncateAt.END);
        col.addView(name);
        Flow line = new Flow(a, PUi.dp(a, 6));
        String versions = versionsLine(s);
        if (!versions.isEmpty()) {
            TextView v = PUi.text(a, versions, 12, R.color.pn_text_2, 400);
            v.setFontFeatureSettings("tnum");
            line.addView(v);
        }
        String tag = s.any(e -> e.isNew) ? "本版新增 " + GameCatalog.appVersion : s.any(e -> e.companion) ? "双屏" : null;
        if (tag != null) {
            TextView t = PUi.text(a, tag, 11, R.color.pn_text_2, 600);
            t.setSingleLine(true);
            t.setBackground(PUi.round(PUi.col(a, R.color.pn_tint), PUi.dp(a, 999), 0, 0));
            t.setPadding(PUi.dp(a, 8), PUi.dp(a, 2), PUi.dp(a, 8), PUi.dp(a, 2));
            line.addView(t);
        }
        if (s.any(e -> ShareLinks.any(a, e.titleId))) line.addView(badge(a, "有网盘", R.color.pn_accent));
        if (s.any(e -> ShareLinks.pending(a, e.titleId))) line.addView(badge(a, "待验证", R.color.pn_danger));
        if (mine != null) line.addView(PUi.status(a, "已在库", R.color.pn_leaf));
        String zhState = zhState(a, s);
        String zhBadge = zhBadge(zhState);
        if (zhBadge != null) line.addView(badge(a, zhBadge, "swap".equals(zhState) ? R.color.pn_leaf : "fan".equals(zhState) ? R.color.pn_accent : R.color.pn_danger));
        if (line.getChildCount() > 0) PUi.add(col, line, 3);
        String why = why(s);
        if (why != null) {
            TextView w = PUi.text(a, why, 12, R.color.pn_accent, 600);
            w.setMaxLines(3);
            PUi.add(col, w, 3);
        }
        card.addView(col, PUi.weight());
        card.setBackground(PUi.ripple(a, PUi.round(PUi.col(a, R.color.pn_card), PUi.dp(a, 20), PUi.col(a, R.color.pn_card_stroke), PUi.dp(a, 1))));
        card.setClickable(true);
        card.setFocusable(true);
        card.setContentDescription(label + (why == null ? "" : ", " + why) + (zhSay(zhState).isEmpty() ? "" : "，" + zhSay(zhState)));
        card.setTag(label);   // the letter jump reads it
        card.setOnClickListener(Haptics.on(Haptics.Word.CLICK, v -> GameCatalogPage.open(a, g.titleId)));
        String stated = mine;
        card.setOnFocusChangeListener((v, has) -> { if (has) explainCard(a, s, stated); });
        return card;
    }

    /** The versions line of a card: one region's, or each regional release's versions with its region name */
    private static String versionsLine(Shown s) {
        if (s.all.size() == 1) return s.all.get(0).versionsLine();
        List<String> parts = new ArrayList<>();
        for (GameCatalog.Entry e : s.all) {
            String versions = e.versionsLine();
            String region = GameNames.regionOf(e.titleId);
            if (region == null) {
                if (!versions.isEmpty()) parts.add(versions);
            } else {
                if (!versions.isEmpty()) region = versions + "（" + region + "）";
                parts.add(region);
            }
        }
        return String.join(", ", parts);
    }

    /** Why a search found a game that its name does not say: a short name, another name, a title ID, a file name's version; null for its name */
    private static String why(Shown s) {
        GameSearch.Hit h = s.hit;
        if (h == null) return null;
        GameCatalog.Entry g = s.hitEntry != null ? s.hitEntry : s.game();
        if (h.file >= 0 && h.why != GameSearch.Why.DLC) {
            String v = g.version(h.file);
            if (v == null && !g.unnumbered().isEmpty()) return "按其标题 ID 找到";   // the file can be one of the versions the feed names without a number
            if (h.file == 0) return v != null || g.updates().isEmpty() ? "这是本体。本应用会构建它。" : "这是本体。";
            if (v != null) return "这是更新档 " + v + "，本应用会构建它。";
            return "这是本应用不构建的更新档。请导出版本 " + GameCatalog.or(g.updates()) + "。";
        }
        switch (h.why) {
            case SHORT: return "由简称 “" + h.by + "” 找到";
            case AKA: return "别名：" + h.by;
            case ZH: return "由中文名找到";
            case ID: return "由标题 ID 找到";
            case UPDATE: return "这个标题 ID 是它的更新档";
            case DLC: return "这个标题 ID 是它的 DLC";
            default: return null;
        }
    }

    /**
     * On a card or a chip: Y the search field (and the keyboard), ZL and ZR the previous or next letter (the first card of it, the letter large for a moment), L
     * and R the filter before or after
     */
    private static View.OnKeyListener keys(Activity a, LinearLayout grid, List<TextView> chips) {
        return (v, code, ev) -> {
            Haptics.focusKey(v, ev);
            if (ev.getAction() != KeyEvent.ACTION_DOWN) return false;
            if (code == KeyEvent.KEYCODE_BUTTON_L2 || code == KeyEvent.KEYCODE_BUTTON_R2) { letter(a, grid, v, code == KeyEvent.KEYCODE_BUTTON_R2 ? 1 : -1, ev.getRepeatCount() > 0); return true; }
            if (ev.getRepeatCount() != 0) return false;
            if (code == KeyEvent.KEYCODE_BUTTON_Y && field != null) { field.requestFocus(); keyboard(field, true); return true; }
            if (code == KeyEvent.KEYCODE_BUTTON_L1 || code == KeyEvent.KEYCODE_BUTTON_R1) {
                int at = -1;
                for (int i = 0; i < chips.size(); i++) if (((Integer) chips.get(i).getTag()) == filter) at = i;
                int to = at + (code == KeyEvent.KEYCODE_BUTTON_R1 ? 1 : -1);
                if (to < 0 || to >= chips.size()) { Haptics.play(v, Haptics.Word.EDGE); return true; }
                chips.get(to).performClick();
                if (!v.isInTouchMode()) chips.get(to).requestFocus();
                return true;
            }
            return false;
        };
    }

    /** ZL / ZR: the first card of the previous or next letter among this grid's cards (HomeOrder.jump), the letter large for a moment */
    private static void letter(Activity a, LinearLayout grid, View from, int dir, boolean held) {
        List<View> cards = new ArrayList<>();
        List<String> names = new ArrayList<>();
        for (int r = 0; r < grid.getChildCount(); r++) {
            View row = grid.getChildAt(r);
            if (row instanceof LinearLayout) for (int c = 0; c < ((LinearLayout) row).getChildCount(); c++) {
                View card = ((LinearLayout) row).getChildAt(c);
                if (card.getTag() instanceof String) { cards.add(card); names.add((String) card.getTag()); }
            }
        }
        int at = cards.indexOf(from), to = at < 0 ? (dir > 0 && !cards.isEmpty() ? 0 : -1) : HomeOrder.jump(names, at, dir);
        if (to < 0) { if (!held) Haptics.play(from, Haptics.Word.EDGE); return; }
        Haptics.play(from, Haptics.Word.TICK);
        cards.get(to).requestFocus();
        View content = a.findViewById(android.R.id.content);
        if (content instanceof FrameLayout) LetterRail.bubble((FrameLayout) content, HomeOrder.letter(names.get(to)));
    }

    // ---- The second screen: the game the focus is on ----

    /** Once the D-pad rests on a card: its state, what to dump, what comes with it and its newest change, and the keys */
    private static void explainCard(Activity a, Shown s, String st) {
        GameCatalog.Entry g = s.game();
        if (explaining != null) UI.removeCallbacks(explaining);
        explaining = () -> {
            BottomScreen.Explain e = new BottomScreen.Explain();
            e.key = "game:" + g.titleId;
            e.icon = "game";
            e.title = s.label();
            e.place = "关于 › 游戏";
            e.text = st == null ? "不在你的库中。" : "已在库中，" + st + "。";
            e.rows = new ArrayList<>();
            if (s.all.size() > 1) {
                e.text = e.text + "本卡含 " + s.all.size() + " 个区域版本。";
                for (GameCatalog.Entry r : s.all) {
                    String region = GameNames.regionOf(r.titleId);
                    String vl = r.versionsLine();
                    e.rows.add(new CharSequence[] {(region == null ? "区域版本" : region) + (vl.isEmpty() ? "" : " " + vl), "标题 ID " + r.titleId});
                }
            }
            List<String> ups = g.updates();
            e.rows.add(new CharSequence[] {"需要什么", ups.isEmpty() ? "本体，标题 ID " + g.titleId + (g.unnumbered().isEmpty() ? "" : "，版本 " + GameCatalog.or(g.unnumbered())) : "本体和更新档 " + GameCatalog.or(ups)});
            if (!ups.isEmpty()) e.rows.add(new CharSequence[] {"标题 ID", g.titleId + " 和 " + g.updateId()});
            List<String> with = new ArrayList<>();
            if (g.companion) with.add("双屏伴侣");
            if (dev.peanuts.local.LdnGames.tested(g.titleId)) with.add("一起游玩");
            if (!dev.peanuts.build.ModKits.mods(a, g.titleId).isEmpty()) with.add("Mod 套件");
            if (GameCatalog.facts(g.titleId).cheats) with.add("金手指");
            if (!with.isEmpty()) e.rows.add(new CharSequence[] {"已支持", String.join(", ", with)});
            if (s.any(x -> ShareLinks.pending(a, x.titleId))) e.rows.add(new CharSequence[] {"网盘资源", "待验证：与已适配版本校验一致，但还没有在真机上完整跑过。"});
            String zhState = zhState(a, s);
            if (!"zh".equals(zhState)) {
                for (GameCatalog.Entry r : s.all) {
                    if (!zhState.equals(ZhStatus.of(a, r.titleId))) continue;
                    String[] releases = ZhStatus.releases(a, r.titleId);
                    e.rows.add(new CharSequence[] {"中文：" + zhSay(zhState) + (releases.length == 0 ? "" : "（" + String.join("、", releases) + "）"), String.valueOf(ZhStatus.note(a, r.titleId))});
                }
            } else {
                for (GameCatalog.Entry r : s.all) {
                    String note = ZhStatus.note(a, r.titleId);
                    if (note != null) { e.rows.add(new CharSequence[] {"中文：自带", note}); break; }
                }
            }
            List<dev.peanuts.build.KitNotes.Version> h = GameCatalog.history(a, g);
            if (!h.isEmpty() && !h.get(0).notes.isEmpty()) {
                String d = KitsUi.day(h.get(0).date);
                e.rows.add(new CharSequence[] {"最新改动 " + h.get(0).version + (d == null ? "" : ", " + d), h.get(0).notes.get(0).text});
            }
            List<String[]> k = new ArrayList<>();
            k.add(new String[] {"A", "打开"});
            k.add(new String[] {"Y", "搜索"});
            k.add(new String[] {"ZL", ""});
            k.add(new String[] {"ZR", "按字母"});
            k.add(new String[] {"B", "返回"});
            e.keys = k;
            BottomScreen.explain(a, e);
        };
        UI.postDelayed(explaining, 120);   // the D-pad held over the cards: only the one it stops on
    }

    /** The search field: what it finds */
    private static void explainSearch(Activity a) {
        if (explaining != null) UI.removeCallbacks(explaining);
        BottomScreen.Explain e = new BottomScreen.Explain();
        e.key = "games:search";
        e.icon = "search";
        e.title = "搜索游戏";
        e.place = "关于 › 游戏";
        e.text = "可以输入游戏名或其中几个字（顺序不限）、简称（如 SMO、BotW）、标题 ID，或带你文件版本号的文件名。";
        List<String[]> k = new ArrayList<>();
        k.add(new String[] {"A", "键盘"});
        k.add(new String[] {"B", "返回"});
        e.keys = k;
        BottomScreen.explain(a, e);
    }

    // ---- Credits ----

    private static void credits(Activity a, LinearLayout body, boolean wide) {
        LinearLayout made = section(a, "开发者");
        for (String[] m : AboutData.MADE_BY) made.addView(linkRow(a, m[0], m[1], null, m[2], initial(a, m[0], 36, 11)));
        LinearLayout people = section(a, "贡献者");
        Flow names = new Flow(a, PUi.dp(a, 8));
        for (String c : AboutData.CONTRIBUTED) names.addView(person(a, c));
        LinearLayout pad = new LinearLayout(a);
        pad.setOrientation(LinearLayout.VERTICAL);
        int p = PUi.dp(a, 8);
        pad.setPadding(p, PUi.dp(a, 4), p, p);
        pad.addView(names, PUi.fill());
        TextView everyone = PUi.button(a, "在 GitHub 上查看全部", PUi.Kind.QUIET, v -> open(a, AboutData.CONTRIBUTORS));
        everyone.setCompoundDrawablesRelativeWithIntrinsicBounds(null, null, Icons.get(a, "external", Icons.Ink.NORMAL), null);
        everyone.setCompoundDrawablePadding(PUi.dp(a, 6));
        PUi.add(pad, everyone, 8, PUi.wrap());
        TextView thanks = PUi.small(a, "感谢所有在自己的设备上测试游戏并反馈所见的人。");
        PUi.add(pad, thanks, 6);
        people.addView(pad);
        pair(a, body, wide, made, people);
    }

    /** A contributor: the round initial and the name, on the tint; opens their GitHub page */
    static View person(Activity a, String name) {
        LinearLayout v = PUi.row(a);
        v.setPadding(PUi.dp(a, 4), PUi.dp(a, 4), PUi.dp(a, 12), PUi.dp(a, 4));
        v.setBackground(PUi.ripple(a, PUi.round(PUi.col(a, R.color.pn_tint), PUi.dp(a, 999), 0, 0)));
        TextView i = initial(a, name, 28, 999);
        i.setBackground(PUi.round(PUi.col(a, R.color.pn_card), PUi.dp(a, 999), 0, 0));
        v.addView(i);
        TextView n = PUi.text(a, name, 13, R.color.pn_text, 600);
        LinearLayout.LayoutParams lp = PUi.wrap();
        lp.setMarginStart(PUi.dp(a, 8));
        v.addView(n, lp);
        v.setClickable(true);
        v.setFocusable(true);
        v.setContentDescription(name + "，GitHub");
        v.setOnClickListener(x -> { Haptics.play(x, Haptics.Word.TICK); open(a, "https://github.com/" + name); });
        return v;
    }

    private static TextView initial(Activity a, String name, int sizeDp, int radiusDp) {
        TextView t = PUi.text(a, name.substring(0, 1).toUpperCase(java.util.Locale.ROOT), sizeDp * 0.44f, R.color.pn_accent, 800);
        t.setGravity(Gravity.CENTER);
        t.setIncludeFontPadding(false);
        t.setBackground(PUi.round(PUi.col(a, R.color.pn_tint), PUi.dp(a, radiusDp), 0, 0));
        t.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        t.setLayoutParams(new LinearLayout.LayoutParams(PUi.dp(a, sizeDp), PUi.dp(a, sizeDp)));
        return t;
    }

    // ---- Licenses ----

    private static void licenses(Activity a, LinearLayout body, boolean wide) {
        LinearLayout built = section(a, "构建基础");
        for (String[] l : AboutData.BUILT_ON) built.addView(linkRow(a, l[0], l[1], l[2], l[3], null));
        LinearLayout third = section(a, "内置组件");
        for (String[] l : AboutData.THIRD_PARTY) third.addView(linkRow(a, l[0], l[1], l[2], l[3], null));
        pair(a, body, wide, built, third);
        LinearLayout verify = section(a, "已签名构建套件");
        LinearLayout pad = new LinearLayout(a);
        pad.setOrientation(LinearLayout.VERTICAL);
        int p = PUi.dp(a, 10);
        pad.setPadding(p, PUi.dp(a, 4), p, p);
        TextView note = PUi.body(a, "每个 .pnk 构建套件在安装前都会用内置根密钥以及已签名的委托列表和撤销列表校验。过期或已撤销的签名会被拒绝。");
        note.setLineSpacing(0, 1.3f);
        pad.addView(note, PUi.fill());
        verify.addView(pad);
        PUi.add(body, verify, 12);
    }

    // ---- Pieces ----

    /** A card with its label inside at the top (Made by, Contributors, Built on, In this app) */
    private static LinearLayout section(Activity a, String label) {
        LinearLayout card = PUi.listCard(a);
        TextView l = PUi.section(a, label);
        l.setPadding(PUi.dp(a, 10), PUi.dp(a, 6), 0, PUi.dp(a, 4));
        card.addView(l);
        return card;
    }

    /** Two cards side by side on a wide window, one under the other on a phone */
    private static void pair(Activity a, LinearLayout body, boolean wide, View first, View second) {
        if (!wide) { body.addView(first, PUi.fill()); PUi.add(body, second, 12); return; }
        LinearLayout row = PUi.row(a);
        row.setGravity(Gravity.TOP);
        row.addView(first, PUi.weight());
        LinearLayout.LayoutParams lp = PUi.weight();
        lp.setMarginStart(PUi.dp(a, 10));
        row.addView(second, lp);
        body.addView(row, PUi.fill());
    }

    /** A row that opens a page: optional leading tile, the title over its line, an optional license pill, the "opens outside" mark */
    private static View linkRow(Activity a, String title, String line, String pill, String url, View lead) {
        LinearLayout r = PUi.row(a);
        r.setMinimumHeight(PUi.dp(a, 48));
        r.setPadding(PUi.dp(a, 10), PUi.dp(a, 6), PUi.dp(a, 10), PUi.dp(a, 6));
        r.setBackground(PUi.ripple(a, PUi.round(Color.TRANSPARENT, PUi.dp(a, 12), 0, 0)));
        if (lead != null) r.addView(lead);
        LinearLayout col = new LinearLayout(a);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setPadding(PUi.dp(a, lead != null ? 12 : 4), 0, PUi.dp(a, 8), 0);
        col.addView(PUi.text(a, title, 15, R.color.pn_text, 600));
        if (line != null && !line.isEmpty()) col.addView(PUi.small(a, line));
        r.addView(col, PUi.weight());
        if (pill != null) {
            TextView t = PUi.text(a, pill, 11, R.color.pn_accent, 600);
            t.setSingleLine(true);
            t.setBackground(PUi.round(Color.TRANSPARENT, PUi.dp(a, 999), PUi.col(a, R.color.pn_card_stroke), PUi.dp(a, 1)));
            t.setPadding(PUi.dp(a, 8), PUi.dp(a, 3), PUi.dp(a, 8), PUi.dp(a, 3));
            LinearLayout.LayoutParams pp = PUi.wrap();
            pp.setMarginEnd(PUi.dp(a, 8));
            r.addView(t, pp);
        }
        ImageView out = new ImageView(a);
        out.setImageDrawable(Icons.get(a, "external", Icons.Ink.QUIET));
        out.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        r.addView(out, new LinearLayout.LayoutParams(PUi.dp(a, 18), PUi.dp(a, 18)));
        r.setClickable(true);
        r.setFocusable(true);
        r.setContentDescription(title + (line == null ? "" : ", " + line) + "，将在浏览器中打开");
        r.setOnClickListener(v -> { Haptics.play(v, Haptics.Word.TICK); open(a, url); });
        return r;
    }

    /** A page in the browser */
    static void open(Activity a, String url) {
        try { a.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url))); }
        catch (android.content.ActivityNotFoundException e) { Toasts.makeText(a, "没有浏览器可打开 " + url, Toast.LENGTH_LONG).show(); }
    }

    /** Views side by side, wrapping to the next line when one does not fit (AdvancedPage's chips do the same) */
    static final class Flow extends ViewGroup {
        private final int gap;
        Flow(Context c, int gap) { super(c); this.gap = gap; }

        @Override protected void onMeasure(int wSpec, int hSpec) {
            int maxW = MeasureSpec.getSize(wSpec), x = 0, y = 0, rowH = 0;
            for (int i = 0; i < getChildCount(); i++) {
                View c = getChildAt(i);
                if (c.getVisibility() == GONE) continue;
                c.measure(MeasureSpec.makeMeasureSpec(maxW, MeasureSpec.AT_MOST), MeasureSpec.UNSPECIFIED);
                if (x > 0 && x + c.getMeasuredWidth() > maxW) { x = 0; y += rowH + gap; rowH = 0; }
                x += c.getMeasuredWidth() + gap;
                rowH = Math.max(rowH, c.getMeasuredHeight());
            }
            setMeasuredDimension(maxW, y + rowH);
        }

        @Override protected void onLayout(boolean changed, int l, int t, int r, int b) {
            int maxW = r - l, x = 0, y = 0, rowH = 0;
            for (int i = 0; i < getChildCount(); i++) {
                View c = getChildAt(i);
                if (c.getVisibility() == GONE) continue;
                if (x > 0 && x + c.getMeasuredWidth() > maxW) { x = 0; y += rowH + gap; rowH = 0; }
                c.layout(x, y, x + c.getMeasuredWidth(), y + c.getMeasuredHeight());
                x += c.getMeasuredWidth() + gap;
                rowH = Math.max(rowH, c.getMeasuredHeight());
            }
        }
    }
}
