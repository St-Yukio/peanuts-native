package dev.peanuts.ui;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Insets;
import android.graphics.Outline;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.WindowInsets;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.IntConsumer;

import dev.peanuts.GameNames;
import dev.peanuts.PeanutsPrefs;
import dev.peanuts.app.GamePagePort;
import dev.peanuts.app.PeanutBackgroundView;
import dev.peanuts.app.R;
import dev.peanuts.build.KitNotes;
import dev.peanuts.build.KitStage;
import dev.peanuts.build.Kits;
import dev.peanuts.build.ModKits;
import dev.peanuts.local.LdnGames;
import dev.peanuts.local.LocalText;

/**
 * A game of Settings › About › Games as a page of its own (c487 layout): the header with back, the game's name, its title ID
 * and versions, and the primary button; a card with the cover, Chinese name, version chips, its state, and tap to copy the
 * title ID; the official Chinese status note; the profile's supported builds with their main build IDs; then three tabs:
 * overview (supported versions and title IDs with tap-to-copy, cloud drive shares, what you need, how it runs, what is
 * supported), changelog (the build kit's versions) and more (regional versions, known issues, contributors).
 */
public final class GameCatalogPage extends Activity {
    private static final String TAG = "peanuts", ID = "title_id";
    private static final int SHOWN = 2;
    private static final String[] TABS = {"概览", "更新日志", "更多"};
    private static WeakReference<Activity> owner = new WeakReference<>(null);   // Settings' activity: the game page and the folder picker open there

    static void open(Activity a, String titleId) {
        owner = new WeakReference<>(a);
        a.startActivity(new Intent(a, GameCatalogPage.class).putExtra(ID, titleId));
    }

    private GameCatalog.Entry game;
    private LibraryScanner.Title mine;   // the scan's title (its files), null for a game only in upstream's list
    private String state;                // Home's state of the game, null when it is not in the library
    private String primaryWord = "";
    private Runnable primary;
    private Button primaryButton;
    private boolean aPressed;   // A went down here with nothing in focus: its release presses the button (the release of the A that opened the page does not)
    private final List<Section> sections = new ArrayList<>();
    private int tab;
    private LinearLayout column, tabBody;
    private Section needSection;

    /** A section: its label, its rows ({title, line}) for the second screen too, and the card that shows them */
    private static final class Section {
        final String label;
        final List<CharSequence[]> rows = new ArrayList<>();
        View card;
        Section(String label) { this.label = label; }
        Section row(CharSequence title, CharSequence line) { rows.add(new CharSequence[] {title, line}); return this; }
    }

    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        game = GameCatalog.of(this, getIntent().getStringExtra(ID));
        if (game == null) { finish(); return; }
        getWindow().setDecorFitsSystemWindows(false);
        FrameLayout frame = new FrameLayout(this);
        frame.setBackgroundColor(PUi.col(this, R.color.pn_bg));
        setContentView(frame);
        try { build(frame); }
        catch (RuntimeException | LinkageError e) {   // a page of reading: nothing in it may close the app
            Log.e(TAG, "games: the page of " + game.titleId + " did not open", e);
            finish();
            return;
        }
        try {   // a controller: Settings' focus frame (PadFocus, package-private)
            Method m = Class.forName("dev.peanuts.app.PadFocus").getDeclaredMethod("watch", android.view.Window.class);
            m.setAccessible(true);
            m.invoke(null, getWindow());
        } catch (ReflectiveOperationException | RuntimeException e) { Log.w(TAG, "focus frame: " + e); }
    }

    @Override protected void onStart() {
        super.onStart();
        if (game != null) explain(null, primaryWord);
    }

    @Override protected void onStop() {
        BottomScreen.pageExplain(null);
        super.onStop();
    }

    @Override public boolean onKeyUp(int code, KeyEvent e) {
        if (code == KeyEvent.KEYCODE_BUTTON_B) { finish(); return true; }
        if (code == KeyEvent.KEYCODE_BUTTON_X) { copyId(); return true; }
        if (code == KeyEvent.KEYCODE_BUTTON_A && aPressed) { aPressed = false; if (primaryButton != null) primaryButton.performClick(); return true; }
        return super.onKeyUp(code, e);
    }

    /**
     * X acts when it comes up. A with nothing in focus is the button the second screen names for it: the page opens in touch mode with no focus (AYN Thor),
     * where A's fallback (the D-pad's centre) only left touch mode and the first A was lost
     */
    @Override public boolean onKeyDown(int code, KeyEvent e) {
        if (code == KeyEvent.KEYCODE_BUTTON_A && getCurrentFocus() == null) { if (e.getRepeatCount() == 0) aPressed = true; return true; }
        return code == KeyEvent.KEYCODE_BUTTON_X || super.onKeyDown(code, e);
    }

    private void copyId() {
        ClipboardManager cm = getSystemService(ClipboardManager.class);
        if (cm != null) cm.setPrimaryClip(ClipData.newPlainText("Title ID", game.titleId));
        Haptics.play(getWindow().getDecorView(), Haptics.Word.TICK);
        Toasts.makeText(this, "已复制Title ID " + game.titleId + "。", Toast.LENGTH_SHORT).show();
    }

    private void copy(String label, String text) {
        ClipboardManager cm = getSystemService(ClipboardManager.class);
        if (cm == null) return;
        cm.setPrimaryClip(ClipData.newPlainText(label, text));
        Toasts.makeText(this, "已复制" + label + "地址", Toast.LENGTH_SHORT).show();
    }

    // ---- The page

    private void build(FrameLayout frame) {
        mine = GameCatalog.owned(game.titleId);
        state = GameCatalog.state(game.titleId);
        frame.addView(new PeanutBackgroundView(this), new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        LinearLayout headerWrap = new LinearLayout(this);
        headerWrap.setOrientation(LinearLayout.VERTICAL);
        View button = button();
        headerWrap.addView(PUi.header(this, PUi.back(this, v -> finish()), GameNames.catalog(game.titleId, game.name),
                game.titleId + (game.versions.isEmpty() ? "" : "，" + String.join(" / ", game.versions)), button));
        View divider = new View(this);
        divider.setBackgroundColor(PUi.col(this, R.color.pn_card_stroke));
        headerWrap.addView(divider, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, PUi.dp(this, 0.5f))));
        root.addView(headerWrap, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setClipToPadding(false);
        scroll.setVerticalScrollBarEnabled(false);
        column = new LinearLayout(this);
        column.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(column, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        root.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        frame.addView(root, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        LinearLayout card = PUi.card(this);
        LinearLayout row = PUi.row(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        int posterH = Math.round(96 * 1.3333334f);
        row.addView(cover(96, posterH), new LinearLayout.LayoutParams(PUi.dp(this, 96), PUi.dp(this, posterH)));
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setPadding(PUi.dp(this, 16), 0, 0, 0);
        col.addView(name(20));
        PUi.add(col, chips(), 8);
        View st = state();
        if (st != null) PUi.add(col, st, 8);
        TextView copy = PUi.text(this, "点按复制Title ID", 11.5f, R.color.pn_accent, 600);
        copy.setClickable(true);
        copy.setFocusable(true);
        copy.setPadding(0, PUi.dp(this, 4), PUi.dp(this, 8), PUi.dp(this, 4));
        copy.setOnClickListener(v -> copyId());
        PUi.add(col, copy, 6, PUi.wrap());
        row.addView(col, PUi.weight());
        card.addView(row, PUi.fill());
        PUi.add(column, card, 4);
        zhNote(column);
        buildsNote(column);
        if ("版本不符".equals(state)) {   // the files are a version this app does not build   // fork-i18n-ok: state labels translated with Library
            LinearLayout w = PUi.inner(this, R.color.pn_warn_tint);
            w.addView(PUi.text(this, "你的文件带了一个本应用不构建的更新档", 15, R.color.pn_text, 700));
            PUi.add(w, PUi.body(this, "请导出更新档 " + GameCatalog.or(game.updates()) + "（Title ID " + game.updateId() + "）并添加进来，然后重新构建。"), 4);
            PUi.add(column, w, 12);
        } else if ("Wrong version".equals(state)) {   // fork-i18n-ok: state labels translated with Library
            LinearLayout w = PUi.inner(this, R.color.pn_warn_tint);
            w.addView(PUi.text(this, "你的文件是这个版本不构建的更新档", 15, R.color.pn_text, 700));
            PUi.add(w, PUi.body(this, (!game.updates().isEmpty() || game.unnumbered().isEmpty())
                    ? "请导出 " + GameCatalog.or(game.updates()) + " 更新档（Title ID " + game.updateId() + "）再加入，然后重新构建。"
                    : "请导出 " + GameCatalog.or(game.unnumbered()) + " 版本再加入，然后重新构建。"), 4);
            PUi.add(column, w, 12);
        }
        PUi.add(column, new PUi.Segmented(this, TABS, tab, (IntConsumer) i -> {
            if (i == tab) return;
            tab = i;
            showTab();
            Haptics.play(tabBody, Haptics.Word.CLICK);
            View first = SettingsPage.firstClickable(tabBody);
            if (first == null || first.isInTouchMode()) explain(null, primaryWord);
            else first.requestFocus();
        }), 14);
        tabBody = new LinearLayout(this);
        tabBody.setOrientation(LinearLayout.VERTICAL);
        PUi.add(column, tabBody, 10);
        sections(tabBody, false);
        button.setFocusedByDefault(true);

        root.setOnApplyWindowInsetsListener((v, in) -> {
            Insets i = in.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
            int g = PUi.dp(this, 20), w = getResources().getDisplayMetrics().widthPixels;
            int edge = Math.max(g, (w - i.left - i.right - PUi.dp(this, 880)) / 2);
            root.setPadding(0, i.top, 0, 0);
            headerWrap.setPadding(i.left + edge, 0, i.right + edge, 0);
            scroll.setPadding(i.left + edge, 0, i.right + edge, i.bottom + PUi.dp(this, 24));
            return in;
        });
        if (frame.isAttachedToWindow()) root.requestApplyInsets();
        else frame.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override public void onViewAttachedToWindow(View v) { v.removeOnAttachStateChangeListener(this); v.requestApplyInsets(); }
            @Override public void onViewDetachedFromWindow(View v) {}
        });
    }

    private void showTab() {
        if (tabBody != null && tabBody.getParent() instanceof ViewGroup) ((ViewGroup) tabBody.getParent()).removeView(tabBody);
        tabBody = new LinearLayout(this);
        tabBody.setOrientation(LinearLayout.VERTICAL);
        if (column != null) {
            LinearLayout.LayoutParams lp = PUi.fill();
            lp.topMargin = PUi.dp(this, 10);
            column.addView(tabBody, lp);
        }
        sections(tabBody, false);
        Motion.enterPage(tabBody, 0);
    }

    private TextView name(float sp) {
        TextView t = PUi.text(this, GameNames.catalog(game.titleId, game.name), sp, R.color.pn_text, 800);
        t.setMaxLines(3);
        t.setEllipsize(TextUtils.TruncateAt.END);
        t.setAccessibilityHeading(true);
        return t;
    }

    private View chips() {
        AboutPage.Flow f = new AboutPage.Flow(this, PUi.dp(this, 6));
        for (String v : game.versions) if (!v.isEmpty()) f.addView(PUi.chip(this, v));
        TextView id = PUi.chip(this, game.titleId);
        id.setFontFeatureSettings("tnum");
        f.addView(id);
        return f;
    }

    private void zhNote(LinearLayout column) {
        String of = ZhStatus.of(this, game.titleId);
        String note = ZhStatus.note(this, game.titleId);
        String[] releases = ZhStatus.releases(this, game.titleId);
        if ("zh".equals(of) && note == null) return;
        boolean isZh = "zh".equals(of), isFan = "fan".equals(of), isSwap = "swap".equals(of), isOther = "other".equals(of);
        int fill = isZh || isSwap ? R.color.pn_tint : isFan ? R.color.pn_warn_tint : R.color.pn_danger_tint;
        LinearLayout inner = PUi.inner(this, fill);
        String head = isZh ? "中文：这个版本自带" : isSwap ? "中文：换一个区服就有（本应用已支持）"
                : isOther ? "中文：在别的区服，本应用还没有适配" : isFan ? "中文：靠民间汉化" : "中文：没有";
        inner.addView(PUi.text(this, head, 15, R.color.pn_text, 700));
        if (note != null) PUi.add(inner, PUi.body(this, note), 4);
        PUi.add(column, inner, 12);
        if (releases.length == 0) return;
        Section s = new Section(isSwap ? "有官方中文的区服（本应用已支持）" : "有官方中文的区服（本应用还没有适配）");
        for (String rid : releases) {
            GameCatalog.Entry e = GameCatalog.of(this, rid);
            String versions = e == null ? "" : e.versionsLine();
            String line = "Title ID " + rid + (isSwap
                    ? (e == null ? "。这个区服靠本页这个版本构建，把它的游戏文件交给本应用即可。" : "。在 设置 › 关于 › 游戏 里搜这个Title ID 就是它。")
                    : "。本应用还没有它的构建档案。");
            s.row(GameNames.catalog(rid, rid) + (versions.isEmpty() ? "" : " " + versions), line);
        }
        put(column, s);
    }

    /** The profile's builds for this game, with their main build IDs (from Profile.buildMap) */
    private void buildsNote(LinearLayout column) {
        Map<Long, String> mainBuilds = mainBuilds(game.titleId);
        Section s = new Section("本应用支持的版本");
        boolean any = false;
        for (int i = 0; i < game.numbers.size(); i++) {
            long n = game.numbers.get(i);
            String id = mainBuilds.get(n);
            if (id != null && !id.isEmpty()) {
                s.row((game.versions.get(i).isEmpty() ? "本体" : game.versions.get(i)) + "（版本号 " + n + "）", "main build ID " + id);
                any = true;
            }
        }
        if (any) put(column, s);
    }

    private static Map<Long, String> mainBuilds(String titleId) {
        Map<Long, String> out = new LinkedHashMap<>();
        try {
            Method of = Class.forName("dev.peanuts.app.Profile").getDeclaredMethod("of", String.class);
            of.setAccessible(true);
            Object p = of.invoke(null, titleId);
            if (p != null) {
                Method bm = p.getClass().getDeclaredMethod("buildMap");
                bm.setAccessible(true);
                Object map = bm.invoke(p);
                if (map instanceof Map) {
                    for (Object eo : ((Map<?, ?>) map).entrySet()) {
                        Map.Entry<?, ?> e = (Map.Entry<?, ?>) eo;
                        Object v = e.getValue() instanceof Map ? ((Map<?, ?>) e.getValue()).get("main") : null;
                        if (e.getKey() instanceof Long && v != null) out.put((Long) e.getKey(), String.valueOf(v));
                    }
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "games: the builds of " + titleId + " are not readable: " + t);
        }
        return out;
    }

    /** In your library, and its state in Home's words; null when it is not in the library */
    private View state() {
        String s = state;
        if (s == null) return PUi.small(this, "不在你的游戏库里");
        boolean ready = "就绪".equals(s);   // fork-i18n-ok: state labels translated with Library
        boolean needBuild = "需要构建".equals(s);   // fork-i18n-ok: state labels translated with Library
        LinearLayout row = PUi.row(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.addView(PUi.status(this, ready ? "已就绪" : s, ready ? R.color.pn_leaf : needBuild ? R.color.pn_text_2 : R.color.pn_danger), PUi.wrap());
        TextView small = PUi.small(this, "已在你的游戏库里");
        LinearLayout.LayoutParams lp = PUi.wrap();
        lp.setMarginStart(PUi.dp(this, 8));
        row.addView(small, lp);
        return row;
    }

    /** The cover the library shows, else the one kept in files/icons, else the app's built-in cover, else the game's letter */
    private View cover(int wDp, int hDp) {
        if (state == null) return coverOffLibrary(wDp, hDp);
        Bitmap b = GameCatalog.cover(game.titleId);
        File kept = new File(PeanutsPrefs.iconsDir(this), game.titleId + ".png");
        ImageView v = new ImageView(this);
        v.setScaleType(ImageView.ScaleType.CENTER_CROP);
        v.setBackground(PUi.round(PUi.col(this, R.color.pn_tint), PUi.dp(this, 20), 0, 0));
        v.setOutlineProvider(new ViewOutlineProvider() {
            @Override public void getOutline(View x, Outline o) { o.setRoundRect(0, 0, x.getWidth(), x.getHeight(), PUi.dp(x.getContext(), 20)); }
        });
        v.setClipToOutline(true);
        v.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        if (b != null) v.setImageBitmap(b);
        else {
            final Context app = getApplicationContext();
            new Thread(() -> {
                Bitmap k = kept.isFile() ? BitmapFactory.decodeFile(kept.getPath()) : null;
                if (k == null) k = GamePictures.builtin(app, game.titleId);
                if (k != null) { final Bitmap got = k; runOnUiThread(() -> v.setImageBitmap(got)); }
            }, "peanuts-catalog-cover").start();
        }
        return v;
    }

    /** A game not in the library: the letter tile with the app's built-in cover laid over it when there is one (the title's or its regional alias's) */
    private View coverOffLibrary(int wDp, int hDp) {
        final Context app = getApplicationContext();
        final TextView tile = PUi.tile(this, GameNames.catalog(game.titleId, game.name), wDp);
        final ImageView image = new ImageView(this);
        image.setScaleType(ImageView.ScaleType.CENTER_CROP);
        int r = PUi.dp(this, 20);
        image.setBackground(PUi.round(PUi.col(this, R.color.pn_tint), r, 0, 0));
        image.setOutlineProvider(new ViewOutlineProvider() {
            @Override public void getOutline(View x, Outline o) { o.setRoundRect(0, 0, x.getWidth(), x.getHeight(), PUi.dp(x.getContext(), 20)); }
        });
        image.setClipToOutline(true);
        image.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        image.setVisibility(View.INVISIBLE);
        FrameLayout frame = new FrameLayout(this);
        int pw = PUi.dp(this, wDp), ph = PUi.dp(this, hDp);
        frame.addView(tile, new FrameLayout.LayoutParams(pw, ph));
        frame.addView(image, new FrameLayout.LayoutParams(pw, ph));
        new Thread(() -> {
            final Bitmap b = GamePictures.builtin(app, game.titleId);
            if (b != null) runOnUiThread(() -> { image.setImageBitmap(b); image.setVisibility(View.VISIBLE); tile.setVisibility(View.GONE); });
        }, "peanuts-catalog-builtin").start();
        return frame;
    }

    /** The header button: Open game page for a game in the library, else Add game files (on Settings' activity, which this page goes back to) */
    private View button() {
        Activity o = owner.get();
        boolean have = state != null;
        primaryWord = have ? "打开游戏页" : "添加游戏文件";
        primary = () -> {
            finish();
            if (o == null || o.isFinishing() || o.isDestroyed()) return;
            String area = "就绪".equals(state) ? null : GameAreas.BUILD;   // ready: the page's tiles; else its Build area says what the files need   // fork-i18n-ok: state labels translated with Library
            if (have) o.getWindow().getDecorView().post(() -> GamePagePort.open(o, game.titleId, area));
            else o.getWindow().getDecorView().post(() -> LibraryFolders.addSheet(o));
        };
        Button b = PUi.button(this, primaryWord, PUi.Kind.PRIMARY, Feel.heavy(v -> primary.run()));
        b.setTextSize(13);
        b.setMinHeight(PUi.dp(this, 38));
        b.setMinimumHeight(PUi.dp(this, 38));
        int p = PUi.dp(this, 12);
        b.setPadding(p, 0, p, 0);
        b.setGravity(Gravity.CENTER);
        b.setOnFocusChangeListener((v, has) -> { if (has) explain(null, primaryWord); });
        primaryButton = b;
        return b;
    }

    // ---- The tabs and their sections

    private void sections(LinearLayout column, boolean wide) {
        sections.clear();
        List<KitNotes.Version> history = GameCatalog.history(this, game);
        Section need = need();
        needSection = need;
        Section runs = runs(history);
        Section supported = supported();
        if (tab == 0) {
            versions(column);
            share(column);
            put(column, need);
            put(column, runs);
            put(column, supported);
            return;
        }
        if (tab == 1) {
            if (history.isEmpty()) put(column, new Section("更新日志").row("暂无更新记录", "构建套件更新后会写在这里。"));
            else changelog(column, history);
            return;
        }
        regions(column);
        known(column);
        if (!game.contributors.isEmpty()) {
            PUi.add(column, PUi.section(this, "贡献者"), 24);
            AboutPage.Flow names = new AboutPage.Flow(this, PUi.dp(this, 8));
            for (String c : game.contributors) names.addView(AboutPage.person(this, c));
            PUi.add(column, names, 8);
        }
    }

    private void put(LinearLayout column, Section s) {
        if (s.rows.isEmpty()) return;
        PUi.add(column, PUi.section(this, s.label), 24);
        s.card = card(s);
        PUi.add(column, s.card, 8);
        sections.add(s);
    }

    /** Supported versions and title IDs: the game and its regional releases, the update, each row taps to copy the title ID */
    private void versions(LinearLayout column) {
        Section s = new Section("支持版本与Title ID");
        List<GameCatalog.Entry> entries = new ArrayList<>();
        entries.add(game);
        entries.addAll(GameCatalog.regions(this, game));
        boolean multi = entries.size() > 1;
        List<String> ids = new ArrayList<>();
        for (GameCatalog.Entry e : entries) {
            String region = GameNames.regionOf(e.titleId);
            String vl = e.versionsLine();
            String label;
            if (multi) label = (region == null ? "另一个区域" : region) + " " + vl;
            else if (vl.isEmpty()) label = "本体";
            else label = "版本 " + vl;
            s.row(label, "Title ID " + e.titleId);
            ids.add(e.titleId);
        }
        if (!game.updates().isEmpty()) {
            s.row("更新 " + GameCatalog.or(game.updates()), "Title ID " + game.updateId());
            ids.add(game.updateId());
        } else if (!game.unnumbered().isEmpty()) {
            s.row("版本 " + GameCatalog.or(game.unnumbered()), "Title ID " + game.titleId);
            ids.add(game.titleId);
        }
        PUi.add(column, PUi.section(this, s.label), 24);
        s.card = versionCard(s, ids);
        PUi.add(column, s.card, 8);
        sections.add(s);
    }

    private View versionCard(Section s, List<String> ids) {
        LinearLayout c = PUi.listCard(this);
        for (int i = 0; i < s.rows.size(); i++) {
            if (i > 0) c.addView(PUi.divider(this));
            LinearLayout row = PUi.row(this);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(PUi.dp(this, 10), PUi.dp(this, 8), PUi.dp(this, 10), PUi.dp(this, 8));
            row.setMinimumHeight(PUi.dp(this, 46));
            row.setBackground(ThemeParts.pressable(this, ThemeParts.Part.ROW, 0, PUi.dp(this, 10), 0, 0));
            row.addView(PUi.text(this, s.rows.get(i)[0], 15, R.color.pn_text, 600), PUi.weight());
            final String id = ids.get(i);
            TextView tv = PUi.text(this, id, 14, R.color.pn_accent, 700);
            tv.setFontFeatureSettings("tnum");
            tv.setSingleLine(true);
            LinearLayout.LayoutParams lp = PUi.wrap();
            lp.leftMargin = PUi.dp(this, 12);
            row.addView(tv, lp);
            row.setContentDescription(s.rows.get(i)[0] + "，" + s.rows.get(i)[1] + "，点按复制Title ID");
            row.setOnClickListener(Haptics.on(Haptics.Word.TICK, v -> {
                ClipboardManager cm = getSystemService(ClipboardManager.class);
                if (cm != null) cm.setPrimaryClip(ClipData.newPlainText("Title ID", id));
                Haptics.play(getWindow().getDecorView(), Haptics.Word.TICK);
                Toasts.makeText(this, "已复制Title ID " + id + "。", Toast.LENGTH_SHORT).show();
            }));
            c.addView(row, PUi.fill());
        }
        focusable(c, s);
        return c;
    }

    /** Cloud drive shares: one card per drive, with a pending chip when the resource is not verified on a device yet */
    private void share(LinearLayout column) {
        List<String> drives = ShareLinks.drives(this, game.titleId);
        if (drives.isEmpty()) return;
        boolean pending = ShareLinks.pending(this, game.titleId);
        boolean first = true;
        for (String drive : drives) {
            final String url = ShareLinks.of(this, game.titleId, drive);
            final String label = ShareLinks.label(drive);
            Section s = new Section(first ? "网盘分享" : label);
            s.row(label + (pending ? "（待验证）" : ""), url);
            if (pending && first) s.row("待验证", "这份资源与已适配版本校验一致，但还没有在真机上完整跑过；遇到问题请反馈。");
            PUi.add(column, PUi.section(this, s.label), 24);
            LinearLayout c = PUi.listCard(this);
            int p = PUi.dp(this, 14);
            c.setPadding(p, PUi.dp(this, 12), p, PUi.dp(this, 14));
            LinearLayout row = PUi.row(this);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.addView(PUi.text(this, label, 16, R.color.pn_text, 700), PUi.weight());
            if (pending) {
                TextView chip = PUi.chip(this, "待验证");
                chip.setTextColor(PUi.col(this, R.color.pn_danger));
                row.addView(chip, PUi.wrap());
            }
            c.addView(row, PUi.fill());
            TextView urlView = PUi.text(this, url, 13.5f, R.color.pn_accent, 600);
            urlView.setSingleLine(true);
            urlView.setEllipsize(TextUtils.TruncateAt.MIDDLE);
            urlView.setFontFeatureSettings("tnum");
            PUi.add(c, urlView, 6);
            if (pending) PUi.add(c, PUi.small(this, "这份资源与已适配版本校验一致，但还没有在真机上完整跑过；遇到问题请反馈。"), 4);
            LinearLayout buttons = PUi.row(this);
            buttons.setGravity(Gravity.CENTER_VERTICAL);
            Button open = PUi.button(this, "打开分享页", PUi.Kind.PRIMARY, Haptics.on(Haptics.Word.TICK, v -> AboutPage.open(this, url)));
            open.setCompoundDrawablesRelativeWithIntrinsicBounds((Drawable) null, null, Icons.get(this, "external", Icons.Ink.NORMAL), null);
            open.setCompoundDrawablePadding(PUi.dp(this, 6));
            open.setContentDescription("打开" + label + "分享页，用浏览器打开");
            buttons.addView(open, PUi.weight());
            Button copyBtn = PUi.button(this, "复制地址", PUi.Kind.SOFT, Haptics.on(Haptics.Word.TICK, v -> copy(label, url)));
            copyBtn.setContentDescription("复制" + label + "地址");
            LinearLayout.LayoutParams lp = PUi.wrap();
            lp.leftMargin = PUi.dp(this, 10);
            buttons.addView(copyBtn, lp);
            PUi.add(c, buttons, 12, PUi.fill());
            c.setFocusable(true);
            focusable(c, s);
            PUi.add(column, c, 8);
            sections.add(s);
            first = false;
        }
    }

    /** Other regional releases of this game: region tag, versions this app builds and title ID */
    private void regions(LinearLayout column) {
        List<GameCatalog.Entry> others = GameCatalog.regions(this, game);
        if (others.isEmpty()) return;
        Section s = new Section("区域版本");
        for (GameCatalog.Entry e : others) {
            String region = GameNames.regionOf(e.titleId);
            String vl = e.versionsLine();
            s.row((region == null ? "另一个区域" : region) + (vl.isEmpty() ? "" : " " + vl),
                    "Title ID " + e.titleId + "。同一款游戏的另一区域 dump，目录列表上与本页这一版并作一款。");
        }
        put(column, s);
    }

    /** What you need: the base game, the update this app builds, DLC, and the player's own files */
    private Section need() {
        Section s = new Section("需要什么");
        List<String> ups = game.updates(), other = game.unnumbered();
        String base = "Title ID " + game.titleId;
        if (ups.isEmpty() && !other.isEmpty()) s.row("游戏本体", base);
        else if (ups.isEmpty()) {
            String v = game.versions.isEmpty() ? "" : game.versions.get(0);
            s.row("游戏本体", base + (v.isEmpty() ? "。无需更新档。" : "。版本 " + v + "，无需更新档。"));
        } else {
            s.row("游戏本体", base);
            String newest = ups.get(ups.size() - 1);
            String more = (ups.size() > 1 ? " " + newest + " 是最新的。" : "") + (game.baseAlone() ? " 没有它，本体也能构建。" : "");
            s.row("更新 " + GameCatalog.or(ups), "Title ID " + game.updateId() + (more.isEmpty() ? "" : "。" + more));
        }
        if (!other.isEmpty()) s.row("版本 " + GameCatalog.or(other), "构建套件会构建" + (other.size() == 1 ? "它" : "它们") + (ups.isEmpty() ? "" : "，也会构建更新档") + "。更新档的Title ID 是 " + game.updateId() + "。");
        s.row("DLC", "可选。你自己拥有的 DLC 会随游戏一起进构建。");
        if (state != null) s.row("你的文件", yours(state));
        return s;
    }

    private String yours(String state) {
        if (mine == null) return state + ".";   // only in upstream's list: no files the scan read
        String v = mine.updates.isEmpty() ? "只有本体" : "本体加一个更新档";
        if (!mine.dlcs.isEmpty()) v += ", " + mine.dlcs.size() + " DLC";
        return v + ". " + state + ".";
    }

    /** How it runs: the build kit's newest version, what its game notes say, how far each version was tried, Android status and memory */
    private Section runs(List<KitNotes.Version> h) {
        Section s = new Section("运行情况");
        if (!h.isEmpty()) {
            KitNotes.Version newest = h.get(0);
            String day = KitsUi.day(newest.date);
            s.row("构建套件 " + newest.version + (day == null ? "" : ", " + day), null);
            for (KitNotes.Version v : h) for (KitNotes.Note n : v.notes) if (KitNotes.GAME.equals(n.kind)) s.row(stripDot(n.text), "构建套件 " + v.version);
        }
        if (game.kit != null) for (Map.Entry<String, KitStage> t : game.kit.newest().stages.entrySet())
            s.row(t.getKey().matches("\\d.*") ? "Version " + t.getKey() + ", " + t.getValue().word.toLowerCase(Locale.ROOT) : t.getValue().word, t.getValue().words);
        GameCatalog.Facts f = GameCatalog.facts(game.titleId);
        if (f.status.equals("bring-up")) s.row("仍在 Android 上打磨中", "在任何设备上都可能闪退或画错。");
        String mem = GameCatalog.memory(f.reqs);
        if (mem != null) s.row(mem, "设置 → 帮助里的「就绪检查」会说这台设备有多少。");
        return s;
    }

    private static String stripDot(String s) { return s.endsWith(".") ? s.substring(0, s.length() - 1) : s; }

    /** Supported: what comes with the game here, only what it has */
    private Section supported() {
        Section s = new Section("支持的功能");
        GameCatalog.Facts f = GameCatalog.facts(game.titleId);
        if (game.companion) s.row(DeviceScreens.COMPANION, "游玩时显示在第二块屏幕上，可在「设置 › 屏幕」里调整。");
        if (LdnGames.tested(game.titleId)) s.row(LocalText.PLAY_TOGETHER, "已在同一 Wi-Fi 下的两台设备间测试通过。");
        for (ModKits.Mod m : ModKits.mods(this, game.titleId)) {
            ModKits.Kit k = ModKits.newest(this, game.titleId, m.port, false);
            s.row("Mod 套件：" + m.name + (k == null ? "" : " " + k.version), "在游戏的「Mod 与金手指」里添加 mod，构建时由构建套件让它生效。");
        }
        if (f.cheats) s.row("自带金手指", "在游戏的「Mod 与金手指」里打开。");
        if (f.linkPlay) s.row("联机游玩", "与托管游戏的电脑联机游玩。");
        if (f.fpsMax > 60) s.row("最高 " + f.fpsMax + " 帧", "帧率上限，在游戏的「画面」里调。");
        if (f.fill) s.row("画面填充", f.fillUntested ? "本游戏尚未测试。" : "画面会撑满你屏幕的形状。");
        if (f.options > 0) s.row(f.options == 1 ? "1 个独有游戏选项" : f.options + " 个独有游戏选项", "在游戏的「游戏选项」里。");
        return s;
    }

    /** A section's card: its rows, title over line; the card takes the focus, so a controller reads down the page and the second screen explains it */
    private View card(Section s) {
        LinearLayout c = PUi.listCard(this);
        for (int i = 0; i < s.rows.size(); i++) {
            if (i > 0) c.addView(PUi.divider(this));
            LinearLayout r = new LinearLayout(this);
            r.setOrientation(LinearLayout.VERTICAL);
            r.setPadding(PUi.dp(this, 10), PUi.dp(this, 8), PUi.dp(this, 10), PUi.dp(this, 8));
            r.addView(PUi.text(this, s.rows.get(i)[0], 15, R.color.pn_text, 600));
            CharSequence line = s.rows.get(i)[1];
            if (line != null && line.length() > 0) PUi.add(r, PUi.small(this, line), 2);
            c.addView(r, PUi.fill());
        }
        focusable(c, s);
        return c;
    }

    private void focusable(View c, Section s) {
        c.setFocusable(true);
        c.setOnFocusChangeListener((v, has) -> { if (has) explain(s, null); });
    }

    /** Known issues: the build kit's known rows (none: that none is listed), and the players' reports on GitHub, found by the title ID */
    private void known(LinearLayout column) {
        Section s = new Section("已知问题");
        for (KitNotes.Note n : Kits.known(this, game.titleId)) s.row(n.text, KitNotes.by(n.authors));
        if (s.rows.isEmpty()) s.row("暂无记录", "玩家反馈在 GitHub 上。");
        PUi.add(column, PUi.section(this, s.label), 24);
        s.card = card(s);
        PUi.add(column, s.card, 8);
        Button reports = PUi.button(this, "在 GitHub 上反馈", PUi.Kind.QUIET, Haptics.on(Haptics.Word.TICK, v -> AboutPage.open(this, AboutData.REPO + "/issues?q=" + game.titleId)));
        reports.setCompoundDrawablesRelativeWithIntrinsicBounds((Drawable) null, null, Icons.get(this, "external", Icons.Ink.NORMAL), null);
        reports.setCompoundDrawablePadding(PUi.dp(this, 6));
        reports.setContentDescription("在 GitHub 上反馈，用浏览器打开");
        reports.setOnFocusChangeListener((v, has) -> { if (has) explain(s, "在 GitHub 上反馈"); });
        PUi.add(column, reports, 4, PUi.wrap());
        sections.add(s);
    }

    /** The build kit's versions, newest first, two of them open, the rest behind a button (the game page's What's new draws them the same) */
    private void changelog(LinearLayout column, List<KitNotes.Version> h) {
        Section s = new Section("更新日志");
        PUi.add(column, PUi.section(this, s.label), 24);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        LinearLayout older = new LinearLayout(this);
        older.setOrientation(LinearLayout.VERTICAL);
        for (int i = 0; i < h.size(); i++) {
            KitNotes.Version v = h.get(i);
            String d = KitsUi.day(v.date);
            View e = KitsUi.version(this, v.version, d, v.notes, false);
            if (i < SHOWN) { focusable(e, s); PUi.add(box, e, i == 0 ? 0 : 8); }
            else PUi.add(older, e, 8);
            if (i < SHOWN && !v.notes.isEmpty()) s.row(v.version + (d == null ? "" : ", " + d), v.notes.get(0).text);
        }
        column.addView(box, PUi.fill());
        ((LinearLayout.LayoutParams) box.getLayoutParams()).topMargin = PUi.dp(this, 8);
        if (h.size() > SHOWN) {
            int rest = h.size() - SHOWN;
            Button more = PUi.button(this, rest == 1 ? "显示更早的版本" : "显示其余 " + rest + " 个版本", PUi.Kind.QUIET, null);
            more.setOnClickListener(Haptics.on(Haptics.Word.TICK, v -> {
                more.setVisibility(View.GONE);
                older.setVisibility(View.VISIBLE);
                for (int i = 0; i < older.getChildCount(); i++) focusable(older.getChildAt(i), s);
                if (older.getChildCount() > 0) older.getChildAt(0).requestFocus();
            }));
            more.setOnFocusChangeListener((v, has) -> { if (has) explain(s, more.getText().toString()); });
            PUi.add(column, more, 4, PUi.wrap());
            older.setVisibility(View.GONE);
            column.addView(older, PUi.fill());
        }
        sections.add(s);
    }

    // ---- The second screen

    /** What the focus is on: a section, or (null) What you need with what the two title IDs mean; press: what A does there, null when nothing */
    private void explain(Section s, String press) {
        BottomScreen.Explain e = new BottomScreen.Explain();
        Section need = needSection;
        if (s == null) {
            e.icon = "dlc";
            e.title = "需要什么";
            e.text = game.unnumbered().isEmpty()
                    ? (game.updates().isEmpty() ? "导出游戏本体即可，本应用不依赖更新档就能构建。" : "导出游戏本体和它的任意一个更新档。两者的Title ID 只有末三位不同：000 是本体，800 是更新档。")
                    : "导出构建套件支持的某个版本即可。更新档的Title ID 末三位是 800。";
            e.rows = need == null ? new ArrayList<>() : need.rows;
            e.key = "need";
        } else {
            e.icon = s.label.equals("更新日志") ? "history" : s.label.equals("支持的功能") ? "check" : s.label.equals("运行情况") ? "gauge" : s.label.equals("已知问题") ? "warning" : "dlc";   // fork-i18n-ok: checks this class's translated section labels
            e.title = s.label;
            e.rows = s.rows;
            e.key = s.label;
            if (s.label.equals("已知问题")) {   // fork-i18n-ok: checks this class's translated section labels; whole sentences: a row's title on the second screen is one line
                StringBuilder t = new StringBuilder();
                for (CharSequence[] r : s.rows) t.append(t.length() == 0 ? "" : "\n").append(r[0]).append(r[1] == null || r[1].length() == 0 ? "" : "\n" + r[1]);
                e.text = t.toString();
                e.rows = new ArrayList<>();
            }
        }
        e.place = GameNames.catalog(game.titleId, game.name);
        List<String[]> keys = new ArrayList<>();
        if (press != null) keys.add(new String[] {"A", press});
        keys.add(new String[] {"X", "复制Title ID"});
        keys.add(new String[] {"B", "返回"});
        e.keys = keys;
        BottomScreen.pageExplain(e);
    }
}
