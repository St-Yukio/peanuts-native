package dev.peanuts.online;

/**
 * Every word Peanuts shows about online play on Nextendo Network, in one place (as LocalText is Peanuts Local's): Settings › Users' Online account row, the
 * question after Add a user, Nextendo's notice, the sign-in's page and its failure. The UI text rules hold for all of it (NextendoTextJvmTest): no dash or
 * separator glyph between values, no exclamation mark, no emoji, player words only. Plain Java.
 */
public final class NextendoText {
    private NextendoText() {}

    // ---- Settings › Users: the chosen user's Online account row ----
    public static final String ROW = "在线账号";
    public static final String NOT_CONNECTED = "Nextendo，未连接。用于游戏自带的联机模式。";
    public static final String PEANUTS_ONLINE = "Peanuts 联机", NOT_CONNECTED_SHORT = "Nextendo，未连接";   // a phone: the user's Peanuts Online button
    public static final String NO_APPLICATION = "这个版本的 Peanuts 无法登录 Nextendo。";
    public static final String CONNECT = "连接", DISCONNECT = "断开连接", SIGN_IN_AGAIN = "重新登录";
    /** While the browser has the sign-in: the player's own way out of it */
    public static final String CANCEL = "取消", CANCEL_SPOKEN = "取消这次登录";

    /** The row's line for a connected account: its Nextendo name (blank while not known yet) */
    public static String connected(String username) { return username == null || username.isEmpty() ? "Nextendo，已连接" : "Nextendo, " + username; }

    /** The row's line when the sign-in ran out (Nextendo.expired) */
    public static String expired(String username) { return connected(username) + "。登录已过期。"; }

    /** The row's second line for a refusal Nextendo gave the account or this application (Nextendo.refused); null for none */
    /** The button that opens nextendo.network (an account matter Peanuts cannot fix) */
    public static final String NEXTENDO = "打开 nextendo.network";

    /** Whether the player fixes Nextendo's refusal on nextendo.network (the account page's NEXTENDO button) */
    public static boolean fixedOnNextendo(OnlineStatus.Reason r) {
        return r == OnlineStatus.Reason.APP_BLOCKED || r == OnlineStatus.Reason.EMAIL_NOT_VERIFIED || r == OnlineStatus.Reason.DISCORD_NOT_LINKED
                || r == OnlineStatus.Reason.ACCOUNT_SUSPENDED || r == OnlineStatus.Reason.ACCOUNT_REFUSED;
    }

    public static String refused(OnlineStatus.Reason r) {
        if (r == null) return null;
        switch (r) {
            case APP_SUSPENDED: return "Nextendo 暂时拒绝了这个版本的 Peanuts。";
            case APP_BLOCKED: return "这个 Nextendo 账号屏蔽了 Peanuts。请在 nextendo.network 的账号应用列表里重新允许。";
            case EMAIL_NOT_VERIFIED: return "Nextendo 需要已确认的邮箱地址。请在 nextendo.network 上确认。";
            case DISCORD_NOT_LINKED: return "Nextendo 需要关联 Discord 账号。请在 nextendo.network 上关联。";
            case ACCOUNT_SUSPENDED: return "Nextendo 已暂停这个账号。详情见 nextendo.network。";
            case ACCOUNT_CLOSED: return "这个 Nextendo 账号已注销。请连接另一个账号。";
            case ACCOUNT_UNKNOWN: return "Nextendo 已不认识这个账号了。请重新登录。";
            case ONLINE_ELSEWHERE: return "这个 Nextendo 账号正在另一台设备上联机。那台结束游戏几分钟后这边就能用。";
            case ACCOUNT_REFUSED: return "Nextendo 目前限制这个账号联机。原因见 nextendo.network。";
            default: return null;
        }
    }

    /** The connected row opens the account's page */
    public static final String OPEN_ACCOUNT = "打开该账号的页面";

    // ---- The account's page (Settings › Users › a connected user's Online account) ----
    public static String accountOf(String name) { return "Nextendo 账号：" + name; }
    public static final String READY_STATE = "可以联机", STATE_HELD = "被 Nextendo 拦下", FLAG_NONE_SHORT = "暂无";
    public static final String ACCOUNT = "账号", NEXTENDO_NAME = "Nextendo 昵称", FRIEND_CODE = "好友码";
    public static final String ONLINE_PLAY = "联机游玩", GAMES = "可联机的游戏", GAMES_NONE = "库中没有";
    public static final String FRIENDS_AND_ACTIVITY = "好友与动态", FRIENDS = "好友", SHOW_PLAYING = "向好友展示我在玩的游戏", PLAY_HISTORY = "游玩记录";
    public static final String CHANGE_FLAG = "更改地区旗帜", PHONE_OWN = "使用手机本身的";
    public static String flagHelp(String name) { return "显示位置：" + name + " 的名字旁边（联机对局中）。可选任意国家/地区，或沿用手机本身的。"; }
    public static String onNextendoLine(String account) { return (account == null || account.isEmpty() ? "已连接" : account) + "，在 Nextendo 上"; }
    public static String disconnectTitle(String account, String name) { return "要为 " + name + " 断开 " + (account == null || account.isEmpty() ? "Nextendo" : account) + " 吗？"; }
    public static String disconnectText(String name, boolean shared) {
        return shared ? "登录已从本设备移除。本机还有其他用户在用同一个 Nextendo 账号，所以在 Nextendo 一侧仍保持登录。" + name + " 将离线游玩，直到你重新连接。"
                      : "登录已从本设备移除，并在 Nextendo 一侧结束。" + name + " 将离线游玩，直到你重新连接。Nextendo 账号本身不受影响。";
    }

    /** TalkBack: the row in one sentence */
    public static String rowSpoken(String line, String action) { return "在线账号. " + line + (action == null ? "" : ". " + action); }

    // ---- After Add a user, once ----
    public static String askTitle(String name) { return "以联机身份游玩：" + name + "？"; }
    public static String askText(String name) {
        return "为 " + name + " 连接 Nextendo 账号，即可游玩各游戏自带的联机模式（例如全球竞速）。登录页面将在浏览器中打开。";
    }
    public static final String ASK_SMALL = "与朋友本地游玩不需要账号。以后可以在「用户」里连接。";
    public static final String LATER = "稍后";
    // ---- Friends (the account's page › Friends) ----
    public static final String FRIENDS_REQUESTS = "好友请求", FRIENDS_SENT = "等待回应", FRIENDS_BLOCKED = "已拉黑";
    public static final String ADD_FRIEND = "添加好友", SEND_REQUEST = "发送请求", ACCEPT = "接受", DECLINE = "拒绝", UNBLOCK = "取消拉黑";
    public static final String FAVORITE = "常用好友", MAKE_FAVORITE = "设为常用", NOT_FAVORITE = "取消常用", REMOVE_FRIEND = "删除好友", BLOCK = "拉黑";
    public static final String WANTS_TO_BE_FRIENDS = "想加你为好友", WAITING_FOR_ANSWER = "尚未回应", ONLINE_NOW = "在线", OFFLINE_NOW = "离线";
    public static String playing(String game) { return game == null || game.isEmpty() ? PLAYING_NOW : "正在游玩 " + game; }
    public static String yourCode(String code) { return "你的好友码：" + code; }
    public static final String NO_FRIENDS = "Nextendo 上还没有好友。用对方的好友码添加一个。";
    public static final String LIST_CUT = "Nextendo 返回了 300 条以上，这里只显示前 300 条。";
    public static final String FRIEND_CODE_HINT = "SW-1234-5678-9012";
    public static final String FRIEND_CODE_LINE = "对方的好友码在 Peanuts 里他的账号页上，或在 nextendo.network 上。";
    public static final String CODE_FORM = "好友码由 2 个字母和 12 位数字组成，例如 SW-1234-5678-9012。";
    public static String sendTitle(String code) { return "向 " + code + " 发送好友请求？"; }
    public static String acceptTitle(String name) { return "接受 " + name + " 的好友请求？"; }
    public static String declineTitle(String name) { return "拒绝 " + name + " 的好友请求？"; }
    public static String unblockTitle(String name) { return "取消拉黑 " + name + "？"; }
    public static String favoriteTitle(String name, boolean on) { return on ? "将 " + name + " 设为常用好友？" : "将 " + name + " 移出常用好友？"; }
    public static String removeTitle(String name) { return "删除好友 " + name + "？"; }
    public static String removeText(String name) { return name + " 在 Nextendo 上不再是你的好友了，所有游戏里都是。你们任一方以后都可以重新发送请求。"; }
    public static String blockTitle(String name) { return "拉黑 " + name + "？"; }
    public static String blockText(String name) { return "拉黑会结束你和 " + name + " 的好友关系，并把他移到「已拉黑」。可以在那里解除。"; }
    public static final String NEEDS_SIGN_IN = "需要再登录一次";
    public static final String SIGN_IN_RAN_OUT = "Nextendo 的登录已过期。重新登录才能看到这个。";
    public static final String NOT_KEPT = "Peanuts 没能保存这项设置。请重试。";
    public static final String NEEDS_SIGN_IN_TEXT = "这次登录早于 Peanuts 支持好友与游玩记录。请重新登录一次，并在 Nextendo 的页面上允许这些权限。";

    // ---- A new flag, on Nextendo's profile too (the profil scope) ----
    public static String profileFlagTitle(String country) { return "把 " + country + " 也同步显示到你的 Nextendo 资料里？"; }
    public static final String PROFILE_FLAG_LINE = "其他玩家会在 nextendo.network 上看到你资料里的旗帜。「暂不」则保持现在的。";
    public static final String SHOW_ON_NEXTENDO = "在 Nextendo 上显示";
    public static String profileFlagDone(String country) { return "你的 Nextendo 资料现已显示 " + country + "。"; }

    // ---- A game's page: the friends who play it now ----
    public static final String FRIENDS_PLAYING = "好友正在玩", PLAYING_NOW = "正在游玩";
    public static final String NO_FRIENDS_PLAYING = "现在没有好友在玩这个游戏。";

    // ---- Play history (the account's page › Play history) ----
    public static final String NO_HISTORY = "这个账号的游玩记录里还没有游戏。";
    /** A game's line: the hours played, then when last (lastPlayed's words, or null when Nextendo did not say) */
    public static String playedLine(long seconds, String when) {
        long h = seconds / 3600;
        String hours = h < 1 ? "不足 1 小时" : h + " 小时";
        return when == null ? hours : hours + "，上次游玩：" + when;
    }
    /** When a game was last played: days ago (0 today), and the date for a week and longer (the phone's own form of it) */
    public static String lastPlayed(long days, String date) { return days <= 0 ? "今天" : days == 1 ? "昨天" : days < 7 ? days + " 天前" : date; }

    /** trouble's kinds: a list that did not load, a change the player asked for, a friend request */
    static final int TROUBLE_LIST = 0, TROUBLE_CHANGE = 1, TROUBLE_REQUEST = 2;

    /**
     * Why a friends or profile call did not go through, in the player's words: outcome is NextendoAccount.Outcome's name (this class compiles alone for its
     * test), code the answer's HTTP status, kind one of TROUBLE_LIST, TROUBLE_CHANGE, TROUBLE_REQUEST
     */
    static String trouble(String outcome, int code, int kind) {
        switch (outcome) {
            case "NETWORK": case "UNAVAILABLE": return "Nextendo 未响应，请检查网络连接后重试。";
            case "WAITING": return "Nextendo 请求稍后再试，请片刻后重试。";
            case "NOT_GRANTED": return NEEDS_SIGN_IN + "。";
            case "SIGNED_OUT": case "SIGN_IN_AGAIN": return "Nextendo 登录已过期，请在「用户」中重新登录。";
            case "APP_SUSPENDED": return "Nextendo 暂时拒绝了这个版本的 Peanuts。";
            default:
                if (kind == TROUBLE_REQUEST && code == 404) return "Nextendo 上找不到使用这个好友码的玩家。";
                if (kind == TROUBLE_REQUEST && code == 400) return "这是你自己的好友码。";
                if (kind == TROUBLE_REQUEST && code == 409) return "好友列表上限是 300 人，已经满了。";
                return kind == TROUBLE_LIST ? "Nextendo 没有返回列表。" : "Nextendo 没有接受这次更改。";
        }
    }

    /** A switch's state, as TalkBack says it */
    public static final String ON = "开", OFF = "关";

    // ---- Nextendo's notice, once on this device before the first sign-in (Nextendo.CONSENT in the text rules) ----
    public static final String NOTICE_TITLE = "使用 Nextendo 联机";
    public static final String NOTICE_SUBTITLE = "本设备只显示一次";
    public static final String[] NOTICE = {
        "联机功能把游戏连接到 Nextendo Network（nextendo.network），这是一个独立的社区服务，不属于 Peanuts Native，也不属于任天堂。",
        "Nextendo 会获得你的 Nextendo 账号、游戏名称与版本，以及你的网络地址。",
        "对局中，其他玩家的主机和手机会直接连到你的设备，并看到你的昵称和网络地址。",
        "只有在 设置 › 用户 › 在线账号 里打开「向好友展示我在玩的游戏」后，Nextendo 上的好友才能看到你在玩什么。",
        "在那里适用 Nextendo 自己的规则与隐私政策。只有经过联机测试的游戏才能联机，且必须不带 Mod 和金手指。",
        "你在 nextendo.network 上登录，Peanuts 不会索要你的密码。",
    };
    public static final String NOT_NOW = "暂不", CONTINUE = "继续";

    // ---- After the sign-in ----
    /** The note after a sign-in that finished, over the account page it opens */
    public static String connectedNote(String name, String username) {
        return name + " 已连接到 Nextendo" + (username == null || username.isEmpty() ? "。" : "，身份为 " + username + "。");
    }
    public static String flagTitle(String country) { return "你在游戏中的旗帜：" + country; }
    public static final String FLAG_NONE = "你在游戏中的旗帜：暂未设置";
    public static final String CHANGE = "更改";
    public static final String TESTED = "已测试", NOT_TESTED = "未测试";

    // ---- The flag picker ----
    public static final String FLAG_PICK = "你在游戏中的旗帜";
    public static String phoneFlag(String country) { return country == null ? "手机本身的" : "手机本身的（" + country + ")"; }

    // ---- When the sign-in did not finish ----
    public static String failTitle(String name) { return name + " 还没连接"; }
    public static final String TRY_AGAIN = "重试", BACK = "返回";

    /**
     * The failure's line from Nextendo.signIn's answer (its own words go to the log; these are the player's): the browser's sign-in turned down or not
     * matching, no answer in time, signed in without a game pass (with Nextendo's reason when it gave one), another sign-in open, Nextendo's request to
     * wait, no application in this build, or no connection. Nothing changed in each case but the game pass one
     */
    public static String failLine(String why) {
        String w = why == null ? "" : why;
        if (w.equals("timeout")) return "浏览器 5 分钟内没有响应。未做任何更改。";
        if (w.startsWith("no_game_token")) {
            String line = null;
            try { line = refused(OnlineStatus.Reason.valueOf(w.substring(w.indexOf(':') + 1))); } catch (IllegalArgumentException e) { /* no reason of Nextendo's */ }
            return line != null ? line : "已登录，但 Nextendo 还没发放联机凭证。请稍后再试。";
        }
        if (w.equals("wait")) return "Nextendo 让 Peanuts 稍等一下。请过一分钟再试。未做任何更改。";
        if (w.equals("busy")) return "还有一次登录没有完成。请先在浏览器里完成它。";
        if (w.equals("denied") || w.equals("mismatch") || w.equals("no_tokens")) return "登录没有在浏览器里完成。未做任何更改。";
        if (w.equals("no_application")) return NO_APPLICATION;
        return "登录未完成。未做任何更改。请检查网络后再试。";
    }

    // ---- A game's page: Peanuts Online's tile and area (online play with Nextendo is one of its sections), and the quick menu's card ----
    public static final String SECTION = "使用 Nextendo 联机";
    public static final String SWITCH = "联机游玩";
    public static final String SWITCH_LINE = "游戏自带的联机菜单走 Nextendo，可和全球玩家对局。关闭：这个游戏保持离线。";
    /** The tile while the page reads the game's version for the first time (the area shows a ring) */
    public static final String READING_VERSION = "正在检查游戏版本";
    public static String playingAs(String name) { return "当前玩家：" + name; }
    public static String playingLine(String account) { return "Nextendo 账号 " + account + "。用哪个用户由首页决定。"; }
    public static String noAccount(String name) { return name + " 没有在线账号。"; }
    public static String version(String required, String installed) {
        if (installed == null) return "Nextendo 支持的版本 " + required + ".";
        return "Nextendo 支持的版本 " + required + ". " + (required.equals(installed) ? "你的版本一致。" : "你的是 " + installed + ".");
    }
    public static final String VERSION = "游戏版本";
    public static String intro(String game) { return game + " 的联机模式走 Nextendo Network，可和全球玩家对局。"; }

    // ---- The quick menu's Online card (Players tab) ----
    public static final String CARD_ON = "使用 Nextendo 联机";
    public static final String CARD_OFF = "本次启动已关闭联机";
    public static String cardAccount(String account) { return account == null || account.isEmpty() ? "正在使用你的 Nextendo 账号" : "当前玩家：" + account; }
    public static String cardFlag(String country) { return country == null ? "名字旁不显示旗帜" : country + " 的旗帜显示在你名字旁"; }
    public static final String RESTART = "重启并联机";
    public static final String RESTART_LINE = "现在联机可用了。重启游戏即可联机：上次存档之后的进度会丢失。";
    public static final String SIGN_IN_FIRST = "先在 设置 › 用户 里登录，然后回来重启游戏。";

    /** How the running game's connection to Nextendo stands: a pill's word and one line */
    public enum Connection {
        WAITING("尚未连接", "在游戏菜单里选择联机即可连接。"),
        CONNECTED("已连接", "已连接到 Nextendo Network。"),
        PLAYING("正在联机", "正在 Nextendo Network 上联机。"),
        NO_ANSWER("无响应", "Nextendo 没有响应。请检查网络，然后在游戏里重试。");
        public final String pill, line;
        Connection(String pill, String line) { this.pill = pill; this.line = line; }
    }

    /**
     * The host's counters (Bridge.onlineState: "tls_ok N tls_failed N connect_failed N session 0|1"; "" without a host) as the connection: the game's online
     * play open is playing online, one finished handshake is connected
     */
    public static Connection connection(String state) {
        if (playingOnline(state)) return Connection.PLAYING;
        int ok = count(state, "tls_ok"), failed = count(state, "tls_failed") + count(state, "connect_failed");
        return ok > 0 ? Connection.CONNECTED : failed > 0 ? Connection.NO_ANSWER : Connection.WAITING;
    }

    /** Whether the game has its online play open now (the host's "session 1") */
    public static boolean playingOnline(String state) { return count(state, "session") > 0; }

    /** Whether the game is in its online play now: in its online menus (a connection to Nextendo open, "tls_open N") or in an online session */
    public static boolean onlineNow(String state) { return count(state, "tls_open") > 0 || playingOnline(state); }

    /**
     * The players the game met online (Bridge.onlinePlayers: a name a line) as plain names: control and format marks out, line breaks out, blank-looking
     * spaces as spaces, trimmed, at most 32 characters; empty and repeated ones left out, at most 12
     */
    public static java.util.List<String> players(String lines) {
        java.util.List<String> out = new java.util.ArrayList<>();
        if (lines == null) return out;
        for (String l : lines.split("\n")) {
            StringBuilder b = new StringBuilder();
            for (int i = 0; i < l.length(); ) {
                int cp = l.codePointAt(i), t = Character.getType(cp);
                i += Character.charCount(cp);
                if (t == Character.CONTROL || t == Character.FORMAT || t == Character.UNASSIGNED || t == Character.PRIVATE_USE || t == Character.SURROGATE
                        || t == Character.LINE_SEPARATOR || t == Character.PARAGRAPH_SEPARATOR) continue;
                if (t == Character.SPACE_SEPARATOR || cp == 0x115F || cp == 0x1160 || cp == 0x2800 || cp == 0x3164 || cp == 0xFFA0) b.append(' ');
                else b.appendCodePoint(cp);
            }
            String n = b.toString().trim();
            if (n.codePointCount(0, n.length()) > 32) n = n.substring(0, n.offsetByCodePoints(0, 32)).trim();
            if (!n.isEmpty() && !out.contains(n) && out.size() < 12) out.add(n);
        }
        return out;
    }
    private static int count(String state, String key) {
        if (state == null) return 0;
        String[] w = state.trim().split("\\s+");
        for (int i = 0; i + 1 < w.length; i++) if (w[i].equals(key)) try { return Math.max(0, Integer.parseInt(w[i + 1])); } catch (NumberFormatException e) { return 0; }
        return 0;
    }

    /** Whether online play can reach Nextendo now: the words for a ready state when it cannot (the Online account page, a game's page, the Players tab) */
    public enum Reach {
        OK(READY_STATE, null),
        NO_NETWORK("没有网络连接", "联机需要联网。离线游玩照常可用。"),
        NO_ANSWER("连不上 Nextendo", "现在连不上 Nextendo。离线游玩照常可用。");
        public final String pill, line;
        Reach(String pill, String line) { this.pill = pill; this.line = line; }
    }

    /** How long a request without an answer keeps "not reachable": a page laid again meanwhile still says it (its own request renews it), and it never sticks */
    public static final long NO_ANSWER_MS = 5 * 60_000;

    /** network: the device has one (ConnectivityManager); unansweredAt: when the last Nextendo request got no answer (0: it got one); now: the same clock */
    public static Reach reach(boolean network, long unansweredAt, long now) {
        if (!network) return Reach.NO_NETWORK;
        return unansweredAt > 0 && now >= unansweredAt && now - unansweredAt < NO_ANSWER_MS ? Reach.NO_ANSWER : Reach.OK;
    }

    /** say's mods when some are on and how many is not known (a start's own mods value) */
    public static final int SOME = Integer.MAX_VALUE;

    /** The way out of a reason: what its button does */
    public enum Way { NONE, CONNECT, SIGN_IN_AGAIN, BUILD, MODS, NEXTENDO, TURN_ON }

    /** What a game's online state says: the tile's short line, the page's one calm sentence, and its way out (a button's words, or null) */
    public static final class Say {
        public final String tile, sentence, action;
        public final Way way;
        Say(String tile, String sentence, Way way, String action) { this.tile = tile; this.sentence = sentence; this.way = way; this.action = action; }
    }

    /**
     * The state in the player's words, in the order a player fixes things (OnlineRun's): turned off for the game, Nextendo's reason (null: available), then
     * the mods. user: who plays (Settings › Users' name); account: their Nextendo name (null or blank: not known); expired: their sign-in ran out; mods: how
     * many mods and cheats are on (0: none, below 0: not known yet); required and installed: the versions (null: not known). reach: whether Nextendo can be
     * reached now; it changes only the ready state (every other reason holds without a network too)
     */
    public static Say say(Reach reach, boolean turnedOff, OnlineStatus.Reason reason, int mods, boolean expired, String user, String account, String required, String installed) {
        if (turnedOff) return new Say("本游戏已关闭", "本游戏的联机已关闭。", Way.TURN_ON, "开启");
        if (reason != null && reason != OnlineStatus.Reason.AVAILABLE) switch (reason) {
            case NO_APPLICATION: return new Say("此版本 Peanuts 不含", NO_APPLICATION, Way.NONE, null);
            case SIGNED_OUT:
                return expired ? new Say(SIGN_IN_AGAIN, user + " 的 Nextendo 登录已过期。", Way.SIGN_IN_AGAIN, SIGN_IN_AGAIN)
                               : new Say("连接一个联机账号", noAccount(user), Way.CONNECT, CONNECT);
            case NOT_VERIFIED: return new Say("Nextendo 暂不支持", "Nextendo 现在没有为这款游戏提供联机。", Way.NONE, null);
            case CATALOG_UNKNOWN: return new Say("正在检查 Nextendo 的游戏列表", "Peanuts 还没读到 Nextendo 的游戏与版本清单，联网时会去读。", Way.NONE, null);
            case NEEDS_UPDATE:
                return new Say(required == null ? "需要另一个版本" : "需要版本 " + required,
                        (required == null ? "Nextendo 用的是这款游戏的另一个版本。" : version(required, installed)) + " 导入更新档后重新构建这个游戏。",
                        Way.BUILD, "构建");
            case BUILD_UNKNOWN: return new Say("先构建游戏", "Peanuts 还不知道这个游戏的构建。先构建一次，之后就能联机了。", Way.BUILD, "构建");
            case APP_SUSPENDED: return new Say("被 Nextendo 拒绝", refused(reason), Way.NONE, null);
            case APP_BLOCKED: return new Say("Peanuts 在 Nextendo 上被屏蔽", user + " 的 Nextendo 账号屏蔽了 Peanuts。请在账号的应用列表里重新放行。", Way.NEXTENDO, NEXTENDO);
            case EMAIL_NOT_VERIFIED: return new Say("请在 Nextendo 上验证邮箱", "联机前 Nextendo 需要一个已验证的邮箱地址。", Way.NEXTENDO, NEXTENDO);
            case DISCORD_NOT_LINKED: return new Say("Nextendo 需要绑定 Discord", "联机前 Nextendo 需要绑定一个 Discord 账号。", Way.NEXTENDO, NEXTENDO);
            case ACCOUNT_SUSPENDED: return new Say("账号在 Nextendo 被停用", "Nextendo 已停用 " + user + " 的账号。详情见 nextendo.network。", Way.NEXTENDO, NEXTENDO);
            case ACCOUNT_CLOSED: return new Say("账号在 Nextendo 已注销", user + " 的 Nextendo 账号已注销。可在 设置 › 用户 里连接另一个。", Way.NONE, null);
            case ACCOUNT_UNKNOWN: return new Say(SIGN_IN_AGAIN, "Nextendo 已经不认得 " + user + " 的账号了。", Way.SIGN_IN_AGAIN, SIGN_IN_AGAIN);
            case ONLINE_ELSEWHERE: return new Say("在另一台设备上联机", user + " 的 Nextendo 账号此刻正在别处联机。等那局结束后过几分钟，这里就能用。", Way.NONE, null);
            case ACCOUNT_REFUSED: return new Say(STATE_HELD, "Nextendo 现在不让 " + user + " 的账号联机。原因见 nextendo.network。", Way.NEXTENDO, NEXTENDO);
            case NO_GAME_TOKEN: return new Say("正在续期联机凭证", user + " 的联机凭证需要续期。Peanuts 会在联网时自动续，之后游戏就能联机。", Way.NONE, null);
            default: break;
        }
        if (mods > 0) return new Say("Mod 或金手指开启时联机关闭",
                "联机需要游戏不带 mod 和金手指。" + (mods == SOME ? "" : mods == 1 ? " 已开启 1 项。" : " 已开启 " + mods + " 项。"), Way.MODS, "Mod 与金手指");
        if (reach != Reach.OK) return new Say(reach.pill, reach.line, Way.NONE, null);
        boolean named = account != null && !account.isEmpty();
        return new Say(named ? "以 " + account + " 联机游玩" : "可联机游玩", named ? "已就绪，将以 " + account + " 联机游玩。" : "已就绪，可开始联机游玩。", Way.NONE, null);
    }
}
