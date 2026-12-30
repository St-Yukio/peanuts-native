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
import java.io.InputStream;
import java.lang.ref.WeakReference;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.json.JSONArray;
import org.json.JSONObject;

import dev.peanuts.GameNames;
import dev.peanuts.app.PeanutBackgroundView;
import dev.peanuts.app.R;
import dev.peanuts.app.Streams;
import dev.peanuts.build.KitNotes;
import dev.peanuts.build.KitStage;
import dev.peanuts.build.Kits;
import dev.peanuts.build.ModKits;
import dev.peanuts.local.LdnGames;

/**
 * A game of Settings › About › Games as a page of its own: everything a player wants to know before they dump it, from what the app carries (no network).
 * <ul>
 * <li>At the left (a phone: at the top): the cover the library shows or the game's letter, its name, the versions this app builds and its title ID, whether it
 *     is in the library and in which state (Home's words), and one button: Open game page for a game in the library, else Add game files (Settings › Library's
 *     Add folder sheet).</li>
 * <li>At the right (a phone: below), each section only when it has something to say: What you need (the base game, the update, DLC, the player's own files),
 *     How it runs (the build kit's own sentence, its newest version, what the profile says of Android and memory), Supported (companion, Play together, mod
 *     kits, cheats, Link Play, the frame rate, Display Fill, game options), Known issues (the build kit's known rows, Kits.known, and the reports on
 *     GitHub), Changelog (the build kit's versions, as the game page's What's new draws them) and Brought by.</li>
 * </ul>
 * On a device with a second screen, that screen explains the section the focus is on, What you need first, with the keys while a controller is connected: A
 * the button, X copies the title ID, B back.
 */
public final class GameCatalogPage extends Activity {
    private static final String TAG = "peanuts", ID = "title_id";
    private static WeakReference<Activity> owner = new WeakReference<>(null);   // Settings' activity: the game page and the folder picker open there
    private static Map<String, JSONObject> WRITE_UPS;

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
        ShareLinks.refresh(this);   // cloud drive shares: cached table at once, then the remote links.json in the background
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
            java.lang.reflect.Method m = Class.forName("dev.peanuts.app.PadFocus").getDeclaredMethod("watch", android.view.Window.class);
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
        if (cm != null) cm.setPrimaryClip(ClipData.newPlainText("标题 ID", game.titleId));
        Haptics.play(getWindow().getDecorView(), Haptics.Word.TICK);
        Toasts.makeText(this, "已复制标题 ID " + game.titleId + "。", Toast.LENGTH_SHORT).show();
    }

    // ---- The page

    private void build(FrameLayout frame) {
        boolean wide = getResources().getConfiguration().screenWidthDp >= GamePage.WIDE_DP;
        mine = GameCatalog.owned(game.titleId);
        state = GameCatalog.state(game.titleId);
        frame.addView(new PeanutBackgroundView(this), new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(wide ? LinearLayout.HORIZONTAL : LinearLayout.VERTICAL);
        ScrollView scroll = new ScrollView(this);
        scroll.setClipToPadding(false);
        scroll.setScrollBarStyle(View.SCROLLBARS_OUTSIDE_OVERLAY);
        scroll.setFocusable(false);
        LinearLayout column = new LinearLayout(this);
        column.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(column, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        View button = button();
        if (wide) {
            LinearLayout side = new LinearLayout(this);
            side.setOrientation(LinearLayout.VERTICAL);
            side.addView(PUi.back(this, v -> finish()), new LinearLayout.LayoutParams(PUi.dp(this, 40), PUi.dp(this, 40)));
            LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(PUi.dp(this, 140), PUi.dp(this, 140));
            cp.topMargin = PUi.dp(this, 10);
            side.addView(cover(140), cp);
            PUi.add(side, name(18), 10);
            PUi.add(side, chips(), 6);
            View st = state();
            if (st != null) PUi.add(side, st, 8);
            side.addView(new View(this), new LinearLayout.LayoutParams(1, 0, 1));
            LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, PUi.dp(this, 48));
            bp.topMargin = PUi.dp(this, 12);
            side.addView(button, bp);
            root.addView(side, new LinearLayout.LayoutParams(PUi.dp(this, GamePage.PANEL_DP), ViewGroup.LayoutParams.MATCH_PARENT));
            LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1);
            rp.leftMargin = PUi.dp(this, GamePage.GAP_DP);
            root.addView(scroll, rp);
        } else {
            LinearLayout bar = PUi.row(this);
            bar.setMinimumHeight(PUi.dp(this, 48));
            bar.addView(PUi.back(this, v -> finish()));
            column.addView(bar);
            LinearLayout head = PUi.row(this);
            head.addView(cover(96), new LinearLayout.LayoutParams(PUi.dp(this, 96), PUi.dp(this, 96)));
            LinearLayout col = new LinearLayout(this);
            col.setOrientation(LinearLayout.VERTICAL);
            col.setPadding(PUi.dp(this, 14), 0, 0, 0);
            col.addView(name(20));
            PUi.add(col, chips(), 6);
            View st = state();
            if (st != null) PUi.add(col, st, 6);
            head.addView(col, PUi.weight());
            PUi.add(column, head, 8);
            PUi.add(column, button, 14, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, PUi.dp(this, 48)));
            root.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        }
        zhNote(column);
        regions(column);
        sections(column, wide);
        frame.addView(root, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        root.setOnApplyWindowInsetsListener((v, in) -> {
            Insets i = in.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
            int g = PUi.dp(this, 20), w = getResources().getDisplayMetrics().widthPixels;
            int edge = Math.max(g, (w - i.left - i.right - PUi.dp(this, wide ? 1040 : SettingsPage.PAGE_DP)) / 2);
            if (wide) {
                root.setPadding(i.left + edge, i.top + PUi.dp(this, 8), i.right + edge, 0);
                ((View) button.getParent()).setPadding(0, 0, 0, i.bottom + PUi.dp(this, 16));
                scroll.setPadding(0, 0, 0, i.bottom + PUi.dp(this, 24));
            } else {
                root.setPadding(0, i.top, 0, 0);
                scroll.setPadding(i.left + edge, PUi.dp(this, 8), i.right + edge, i.bottom + PUi.dp(this, 24));
            }
            return in;
        });
        root.requestApplyInsets();
        button.setFocusedByDefault(true);
    }

    private TextView name(float sp) {
        TextView t = PUi.text(this, GameNames.catalog(game.titleId, game.name), sp, R.color.pn_text, 800);
        t.setMaxLines(3);
        t.setEllipsize(TextUtils.TruncateAt.END);
        t.setAccessibilityHeading(true);
        return t;
    }

    /** The versions this app builds and the title ID, as chips */
    private View chips() {
        AboutPage.Flow f = new AboutPage.Flow(this, PUi.dp(this, 6));
        for (String v : game.versions) if (!v.isEmpty()) f.addView(PUi.chip(this, v));
        TextView id = PUi.chip(this, game.titleId);
        id.setFontFeatureSettings("tnum");
        f.addView(id);
        return f;
    }

    /** In your library, and its state in Home's words; null when it is not in the library */
    private View state() {
        String s = state;
        if (s == null) return PUi.small(this, "不在你的游戏库里");
        boolean ready = s.equals("就绪");   // fork-i18n-ok: state labels translated with Library
        TextView t = PUi.status(this, "已在你的游戏库里，" + s, ready ? R.color.pn_leaf : s.equals("需要构建") ? R.color.pn_text_2 : R.color.pn_danger);   // fork-i18n-ok: state labels translated with Library
        t.setMaxLines(2);
        return t;
    }

    /** The cover the library shows, else the one kept in files/icons, else the app's built-in cover, else the game's letter */
    private View cover(int sizeDp) {
        if (state == null) return coverOffLibrary(sizeDp);
        Bitmap b = GameCatalog.cover(game.titleId);
        File kept = new File(dev.peanuts.PeanutsPrefs.iconsDir(this), game.titleId + ".png");
        ImageView v = new ImageView(this);
        v.setScaleType(ImageView.ScaleType.CENTER_CROP);
        v.setBackground(PUi.round(PUi.col(this, R.color.pn_tint), PUi.dp(this, 16), 0, 0));
        v.setOutlineProvider(new ViewOutlineProvider() {
            @Override public void getOutline(View x, Outline o) { o.setRoundRect(0, 0, x.getWidth(), x.getHeight(), PUi.dp(x.getContext(), 16)); }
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
    private View coverOffLibrary(int sizeDp) {
        final Context app = getApplicationContext();
        final TextView tile = PUi.tile(this, GameNames.catalog(game.titleId, game.name), sizeDp);
        final ImageView image = new ImageView(this);
        image.setScaleType(ImageView.ScaleType.CENTER_CROP);
        int r = PUi.dp(this, 16);
        image.setBackground(PUi.round(PUi.col(this, R.color.pn_tint), r, 0, 0));
        image.setOutlineProvider(new ViewOutlineProvider() {
            @Override public void getOutline(View x, Outline o) { o.setRoundRect(0, 0, x.getWidth(), x.getHeight(), PUi.dp(x.getContext(), 16)); }
        });
        image.setClipToOutline(true);
        image.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        image.setVisibility(View.INVISIBLE);
        FrameLayout frame = new FrameLayout(this);
        int px = PUi.dp(this, sizeDp);
        frame.addView(tile, new FrameLayout.LayoutParams(px, px));
        frame.addView(image, new FrameLayout.LayoutParams(px, px));
        new Thread(() -> {
            final Bitmap b = GamePictures.builtin(app, game.titleId);
            if (b != null) runOnUiThread(() -> { image.setImageBitmap(b); image.setVisibility(View.VISIBLE); tile.setVisibility(View.GONE); });
        }, "peanuts-catalog-builtin").start();
        return frame;
    }

    /** Open game page for a game in the library, else Add game files: both on Settings' activity, which this page goes back to */
    private View button() {
        Activity o = owner.get();
        boolean have = state != null;
        primaryWord = have ? "打开游戏页" : "添加游戏文件";
        primary = () -> {
            finish();
            if (o == null || o.isFinishing() || o.isDestroyed()) return;
            String area = "就绪".equals(state) ? null : GameAreas.BUILD;   // ready: the page's tiles; else its Build area says what the files need   // fork-i18n-ok: state labels translated with Library
            if (have) o.getWindow().getDecorView().post(() -> dev.peanuts.app.GamePagePort.open(o, game.titleId, area));
            else o.getWindow().getDecorView().post(() -> LibraryFolders.addSheet(o));
        };
        Button b = PUi.button(this, primaryWord, PUi.Kind.PRIMARY, Feel.heavy(v -> primary.run()));
        b.setGravity(Gravity.CENTER);
        b.setOnFocusChangeListener((v, has) -> { if (has) explain(null, primaryWord); });
        primaryButton = b;
        return b;
    }

    // ---- The sections

    /** Official Chinese status (ZhStatus): a sentence in a tinted card, and the other regions with Chinese when there are any */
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
        PUi.add(column, PUi.section(this, s.label), PUi.SECTION_GAP);
        s.card = card(s);
        PUi.add(column, s.card, 8);
        sections.add(s);
    }

    /** Other regional releases of this game: region tag, versions this app builds and title ID */
    private void regions(LinearLayout column) {
        List<GameCatalog.Entry> others = GameCatalog.regions(this, game);
        if (others.isEmpty()) return;
        PUi.add(column, PUi.section(this, "区域版本"), 24);
        LinearLayout card = PUi.listCard(this);
        for (int i = 0; i < others.size(); i++) {
            if (i > 0) card.addView(PUi.divider(this));
            GameCatalog.Entry e = others.get(i);
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.VERTICAL);
            row.setPadding(PUi.dp(this, 10), PUi.dp(this, 8), PUi.dp(this, 10), PUi.dp(this, 8));
            String region = GameNames.regionOf(e.titleId);
            String versions = e.versionsLine();
            if (region == null) region = "另一个区域";
            row.addView(PUi.text(this, region + (versions.isEmpty() ? "" : " " + versions), 15, R.color.pn_text, 700));
            PUi.add(row, PUi.small(this, "标题 ID " + e.titleId + "。同一款游戏的另一区域 dump，目录列表上与本页这一版并作一款。"), 2);
            card.addView(row, PUi.fill());
        }
        PUi.add(column, card, 8);
    }

    /** The catalog's game write-up (covers/info.json: g genre, d description, f feature bullets), null when none */
    private static JSONObject writeUpOf(Context context, String titleId) {
        if (WRITE_UPS == null) {
            HashMap<String, JSONObject> map = new HashMap<>();
            try (InputStream in = context.getAssets().open("covers/info.json")) {
                JSONObject root = new JSONObject(new String(Streams.readAll(in), StandardCharsets.UTF_8));
                Iterator<String> keys = root.keys();
                while (keys.hasNext()) {
                    String k = keys.next();
                    map.put(k.toUpperCase(Locale.ROOT), root.getJSONObject(k));
                }
            } catch (Exception ignored) {
                // no info table: no game introduction section
            }
            WRITE_UPS = map;
        }
        return WRITE_UPS.get(titleId == null ? "" : titleId.toUpperCase(Locale.ROOT));
    }

    private void writeUp(LinearLayout column) {
        JSONObject info = writeUpOf(this, game.titleId);
        if (info == null) return;
        String desc = info.optString("d", "").trim(), genre = info.optString("g", "").trim();
        JSONArray features = info.optJSONArray("f");
        if (desc.isEmpty() && genre.isEmpty() && (features == null || features.length() == 0)) return;
        PUi.add(column, PUi.section(this, "游戏介绍"), 24);
        LinearLayout card = PUi.listCard(this);
        int p = PUi.dp(this, 14);
        card.setPadding(p, PUi.dp(this, 12), p, PUi.dp(this, 14));
        if (!genre.isEmpty()) PUi.add(card, PUi.text(this, genre, 12, R.color.pn_accent, 700), 0, PUi.wrap());
        if (!desc.isEmpty()) {
            TextView d = PUi.text(this, desc, 15, R.color.pn_text, 400);
            d.setLineSpacing(PUi.dp(this, 6), 1.02f);
            PUi.add(card, d, genre.isEmpty() ? 0 : 8);
        }
        if (features != null && features.length() > 0) {
            PUi.add(card, PUi.section(this, "玩法特色"), desc.isEmpty() && genre.isEmpty() ? 0 : 14);
            for (int i = 0; i < features.length(); i++) {
                LinearLayout row = PUi.row(this);
                row.setGravity(Gravity.CENTER_VERTICAL);
                View dot = new View(this);
                dot.setBackground(PUi.round(PUi.col(this, R.color.pn_accent), PUi.dp(this, 2.5f), 0, 0));
                LinearLayout.LayoutParams dp = new LinearLayout.LayoutParams(PUi.dp(this, 5), PUi.dp(this, 5));
                dp.topMargin = PUi.dp(this, 8);
                dp.setMarginEnd(PUi.dp(this, 9));
                row.addView(dot, dp);
                TextView line = PUi.text(this, features.optString(i), 14, R.color.pn_text, 400);
                line.setLineSpacing(PUi.dp(this, 3), 1.0f);
                row.addView(line, PUi.weight());
                PUi.add(card, row, i == 0 ? 8 : 6);
            }
        }
        PUi.add(column, card, 8);
    }

    private void sections(LinearLayout column, boolean wide) {
        sections.clear();
        List<KitNotes.Version> history = GameCatalog.history(this, game);
        writeUp(column);
        Section need = need();
        Section runs = runs(history);
        Section supported = supported();
        Section shares = shares();
        boolean first = true;
        for (Section s : new Section[] {need, runs, supported, shares}) {
            if (s.rows.isEmpty()) continue;
            PUi.add(column, PUi.section(this, s.label), first ? (wide ? 4 : 18) : PUi.SECTION_GAP);
            s.card = card(s);
            PUi.add(column, s.card, 8);
            sections.add(s);
            first = false;
        }
        if ("版本不符".equals(state)) {   // the files are a version this app does not build   // fork-i18n-ok: state labels translated with Library
            LinearLayout w = PUi.inner(this, R.color.pn_warn_tint);
            w.addView(PUi.text(this, "你的文件带了一个本应用不构建的更新档", 15, R.color.pn_text, 700));
            PUi.add(w, PUi.body(this, game.updates().isEmpty() && !game.unnumbered().isEmpty() ? "请导出可构建的版本 " + GameCatalog.or(game.unnumbered()) + " 并添加进来，然后重新构建。"
                    : "请导出更新档 " + GameCatalog.or(game.updates()) + "（标题 ID " + game.updateId() + "）并添加进来，然后重新构建。"), 4);
            LinearLayout.LayoutParams lp = PUi.fill();
            if (wide) lp.bottomMargin = PUi.dp(this, 10); else lp.topMargin = PUi.dp(this, 14);
            column.addView(w, wide ? 0 : column.indexOfChild(need.card) - 1, lp);
        }
        known(column);
        if (!history.isEmpty()) changelog(column, history);
        if (!game.contributors.isEmpty()) {
            PUi.add(column, PUi.section(this, "贡献者"), PUi.SECTION_GAP);
            AboutPage.Flow names = new AboutPage.Flow(this, PUi.dp(this, 8));
            for (String c : game.contributors) names.addView(AboutPage.person(this, c));
            PUi.add(column, names, 8);
        }
    }

    /** Cloud drive shares for this game (ShareLinks), shown when it has any; pending marks an untested region version */
    private Section shares() {
        Section s = new Section("网盘分享");
        boolean pending = ShareLinks.pending(this, game.titleId);
        for (String d : ShareLinks.drives(this, game.titleId)) s.row(ShareLinks.label(d) + (pending ? "（待验证）" : ""), ShareLinks.of(this, game.titleId, d));
        if (pending && !s.rows.isEmpty()) s.row("待验证", "这份资源与已适配版本校验一致，但还没有在真机上完整跑过；遇到问题请反馈。");
        return s;
    }

    /** What you need: the base game, the update this app builds, DLC, and the player's own files */
    private Section need() {
        Section s = new Section("需要什么");
        List<String> ups = game.updates(), other = game.unnumbered();
        String base = "标题 ID " + game.titleId;
        if (ups.isEmpty() && !other.isEmpty()) s.row("游戏本体", base);
        else if (ups.isEmpty()) {
            String v = game.versions.isEmpty() ? "" : game.versions.get(0);
            s.row("游戏本体", base + (v.isEmpty() ? "。无需更新档。" : "。版本 " + v + "，无需更新档。"));
        } else {
            s.row("游戏本体", base);
            String newest = ups.get(ups.size() - 1);
            String more = (ups.size() > 1 ? " " + newest + " 是最新的。" : "") + (game.baseAlone() ? " 没有它，本体也能构建。" : "");
            s.row("更新 " + GameCatalog.or(ups), "标题 ID " + game.updateId() + (more.isEmpty() ? "" : "。" + more));   // a title ID alone ends as the base game's does
        }
        if (!other.isEmpty()) s.row("版本 " + GameCatalog.or(other), "构建套件会构建" + (other.size() == 1 ? "它" : "它们") + (ups.isEmpty() ? "" : "，也会构建更新档") + "。更新档的标题 ID 是 " + game.updateId() + "。");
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

    /** How it runs: the build kit's sentence of what it builds, the game versions it added, its newest version, Android's status and memory */
    private Section runs(List<KitNotes.Version> h) {
        Section s = new Section("运行情况");
        if (!h.isEmpty()) {
            KitNotes.Version first = h.get(h.size() - 1), newest = h.get(0);
            String said = null;
            for (KitNotes.Note n : first.notes) if (n.kind.equals(KitNotes.NEW) && n.text.startsWith("Builds")) { said = n.text; break; }
            String day = KitsUi.day(newest.date);
            String kit = "构建套件 " + newest.version + (day == null ? "" : ", " + day);
            if (said != null) s.row(stripDot(said), kit);
            for (KitNotes.Version v : h) for (KitNotes.Note n : v.notes) if (n.kind.equals(KitNotes.GAME)) s.row(stripDot(n.text), "构建套件 " + v.version);
            if (said == null) s.row(kit, null);
        }
        if (game.kit != null) for (Map.Entry<String, KitStage> t : game.kit.newest().stages.entrySet())   // how far the kit was tried with each game version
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
        if (game.companion) s.row("双屏伴侣", "游玩时显示在第二块屏幕上，可在「设置 › 屏幕」里调整。");
        if (LdnGames.tested(game.titleId)) s.row("一起游玩", "已在同一 Wi-Fi 下的两台设备间测试通过。");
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
        PUi.add(column, PUi.section(this, s.label), PUi.SECTION_GAP);
        s.card = card(s);
        PUi.add(column, s.card, 8);
        Button reports = PUi.button(this, "在 GitHub 上反馈", PUi.Kind.QUIET, Haptics.on(Haptics.Word.TICK, v -> AboutPage.open(this, AboutData.REPO + "/issues?q=" + game.titleId)));
        reports.setCompoundDrawablesRelativeWithIntrinsicBounds(null, null, Icons.get(this, "external", Icons.Ink.NORMAL), null);
        reports.setCompoundDrawablePadding(PUi.dp(this, 6));
        reports.setContentDescription("在 GitHub 上反馈，用浏览器打开");
        reports.setOnFocusChangeListener((v, has) -> { if (has) explain(s, "在 GitHub 上反馈"); });
        PUi.add(column, reports, 4, PUi.wrap());
        sections.add(s);
    }

    /** The build kit's versions, newest first, two of them open, the rest behind a button (the game page's What's new draws them the same) */
    private void changelog(LinearLayout column, List<KitNotes.Version> h) {
        Section s = new Section("更新日志");
        PUi.add(column, PUi.section(this, s.label), PUi.SECTION_GAP);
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
                if (older.getChildCount() > 0) older.getChildAt(0).requestFocus();   // a controller goes on reading where the button was
            }));
            more.setOnFocusChangeListener((v, has) -> { if (has) explain(s, more.getText().toString()); });
            PUi.add(column, more, 4, PUi.wrap());
            older.setVisibility(View.GONE);
            column.addView(older, PUi.fill());
        }
        sections.add(s);
    }

    private static final int SHOWN = 2;

    // ---- The second screen

    /** What the focus is on: a section, or (null) What you need with what the two title IDs mean; press: what A does there, null when nothing */
    private void explain(Section s, String press) {
        BottomScreen.Explain e = new BottomScreen.Explain();
        Section need = sections.isEmpty() ? null : sections.get(0);
        if (s == null) {
            e.icon = "dlc";
            e.title = "需要什么";
            e.text = !game.unnumbered().isEmpty() ? "导出构建套件支持的版本的游戏文件。更新档的标题 ID 末三位是 800。"
                    : game.updates().isEmpty() ? "导出游戏本体即可，本应用不依赖更新档就能构建。"
                    : "导出游戏本体和它的任意一个更新档。两者的标题 ID 只有末三位不同：000 是本体，800 是更新档。";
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
        e.place = game.name;
        List<String[]> keys = new ArrayList<>();
        if (press != null) keys.add(new String[] {"A", press});   // a section's card has nothing to press
        keys.add(new String[] {"X", "复制标题 ID"});
        keys.add(new String[] {"B", "返回"});
        e.keys = keys;
        BottomScreen.pageExplain(e);
    }
}
