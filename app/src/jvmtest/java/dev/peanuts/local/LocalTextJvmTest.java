// a test of the fork's own classes (Peanuts Local: the words of the Play together sheet and its pages)
package dev.peanuts.local;

/** LocalText on the JVM (no argument; prints "ok" or throws): the canvas boards' words, and which explanation each room's state gets */
public final class LocalTextJvmTest {
    private static void eq(Object got, Object want, String what) {
        if (got == null ? want != null : !got.equals(want)) throw new AssertionError(what + ": got " + got + ", want " + want);
    }

    private static final String MK8D = "0100152000022000";

    public static void main(String[] args) {
        LdnGames.profile = id -> MK8D.equals(id) ? "tested Mario Kart|Wireless Play|race" : "";   // its game.tsv local_play row (test_local_ldn_games.py checks it)
        String[] mk = LdnGames.play(MK8D);

        // P1: the sheet
        eq(LocalText.where("Mario Kart 8 Deluxe"), "Mario Kart 8 Deluxe，在同一个 Wi-Fi 下", "under the title");
        eq(LocalText.HOST_LINE, "同一 Wi-Fi 下的其他人可以加入你", "the Host row's line (P1)");
        eq(LocalText.nearby(0), null, "no room: no line");
        eq(LocalText.nearby(1), "1 个附近的房间", "one room");
        eq(LocalText.nearby(3), "3 个附近的房间", "rooms");
        eq(LocalText.READY_NOTE, "每台设备都需要已经准备好这个游戏，并各用各的存档。联互联网游玩以后再做。", "P1's sentence");

        // P2 and T4: Host a room
        eq(LocalText.modsOn(0), "未启用", "no mods");
        eq(LocalText.modsOn(2), "已启用 2 项", "two on");
        eq(LocalText.hostSteps(mk), "游戏开始后，打开它的本地联机。在「Mario Kart」中：Wireless Play。 游戏运行期间房间一直开放。这个界面关掉的话，所有人都会离开房间。", "P2's steps, Mario Kart");
        eq(LocalText.hostSteps(null), "游戏开始后，打开它的本地联机。 游戏运行期间房间一直开放。这个界面关掉的话，所有人都会离开房间。", "P2's steps, any other game");
        eq(LocalText.hostNow(mk), "游戏开始后，打开 Wireless Play并开一个房间。游戏一跑起来，其他玩家就能在花生里看到它。", "T4");
        eq(LocalText.hostNow(null), "游戏开始后，打开 它的本地联机模式并开一个房间。游戏一跑起来，其他玩家就能在花生里看到它。", "T4, other");
        eq(LocalText.address("a.b"), "地址 a.b", "the address line");

        // P3, P4 and T3: Join a room
        eq(LocalText.players(2, 8), "2 / 共 8 名玩家", "players");
        eq(LocalText.players(0, 0), "房间尚未开放", "a room the game has not opened");
        eq(LocalText.otherVersion("4.0.0", "4.0.1"), "对方的版本：4.0.0。你的版本：4.0.1", "P3 with both versions");
        eq(LocalText.otherVersion(null, "4.0.1"), "版本不同", "the host's version not known");
        eq(LocalText.otherVersion("4.0.0", null), "版本不同", "ours not known");
        eq(LocalText.otherVersion("4.0.1", "4.0.1"), "版本不同", "the same version with another build: no numbers");
        eq(LocalText.empty("Mario Kart 8 Deluxe"), "当有人在这个 Wi-Fi 下开 Mario Kart 8 Deluxe 的房间时，会显示在这里。", "P4's empty state");

        // P6: why a room cannot be joined
        LocalText.Why w = LocalText.why(RoomCompat.OTHER_VERSION, "Lena", "Mario Kart 8 Deluxe", true, true, "4.0.0", "4.0.1", 2, 8, false);
        eq(w.title, "Lena 的房间 玩的是版本 4.0.0", "other version");
        eq(w.text, "你的是 4.0.1. 同一个房间里的所有人必须用相同版本的游戏。请在两台设备上导入相同的更新档，然后重新构建。", "P6");
        eq(w.again, false, "no Try again");
        w = LocalText.why(RoomCompat.OTHER_VERSION, "Lena", null, true, true, null, "4.0.1", 2, 8, false);
        eq(w.title, "Lena 的房间 玩的是另一个版本", "other version without d");
        eq(w.text.startsWith("同一个房间里的所有人必须用相同版本"), true, "no numbers without d");
        w = LocalText.why(RoomCompat.OK, "Lena", null, true, true, null, null, 8, 8, false);
        eq(w.title, "Lena 的房间 已满", "full");
        eq(w.text, "8 / 共 8 人。有人离开后，房间会重新显示为空位。", "P6 full");
        eq(LocalText.why(RoomCompat.OK, "Lena", null, true, true, null, null, 2, 8, false), null, "a room that can be joined");
        eq(LocalText.why(RoomCompat.OK, "Lena", null, true, true, null, null, 0, 0, false), null, "a room not open yet can be joined");
        eq(LocalText.why(RoomCompat.OTHER_MODS, "Kai", null, true, true, null, null, 3, 8, false).title, "Kai 的房间 开着别的 Mod", "other mods");
        w = LocalText.why(RoomCompat.OTHER_GAME, "Mia", "Some Game", true, false, null, null, 1, 4, false);
        eq(w.title, "请先构建 Some Game", "another game in the library, not built");
        eq(w.text, "Mia 的房间 正在玩 Some Game。在它的游戏页里构建，然后加入。", "build first");
        eq(LocalText.why(RoomCompat.OTHER_GAME, "Mia", "Some Game", true, true, null, null, 1, 4, false).title, "Mia 的房间 正在玩 Some Game", "another game, built");
        eq(LocalText.why(RoomCompat.OTHER_GAME, "Tim", "Some Game", false, false, null, null, 1, 4, false).title, "Some Game 不在你的游戏库里", "not in your games");
        eq(LocalText.why(RoomCompat.OTHER_GAME, "Tim", null, false, false, null, null, 1, 4, false).title, "Tim 的房间 玩的是你没有的游戏", "unknown game");
        eq(LocalText.why(RoomCompat.NOT_BUILT, "Lena", "Mario Kart 8 Deluxe", true, false, null, null, 1, 8, false).title, "请先构建 Mario Kart 8 Deluxe",
                "this game not built");
        eq(LocalText.why(RoomCompat.OTHER_PROTOCOL, "Kai", null, false, false, null, null, 0, 0, true).title, "Kai 的房间 需要更新版本的花生", "newer protocol");
        eq(LocalText.why(RoomCompat.OTHER_PROTOCOL, "Kai", null, false, false, null, null, 0, 0, false).title, "Kai 的房间 的花生版本太旧", "older protocol");
        w = LocalText.unreached("Lena");
        eq(w.title, "连不上 Lena 的房间", "join failed");
        eq(w.text, "两台设备需要在同一个 Wi-Fi 下。有些 Wi-Fi 会把设备隔开，常见于访客网络。用手机热点可以。", "P6 reach");
        eq(w.again, true, "Try again");
        eq(LocalText.unreached(null).title, "无法连接房间", "a room by its code");
        eq(LocalText.UNREACHABLE, "连不上这个房间。两台设备需要在同一个 Wi-Fi 下。有些 Wi-Fi 会把设备隔开，常见于访客网络。用手机热点可以。", "the reach sentence with the shown words");

        // P7 and T3: a room
        String[] s = LocalText.joinSteps(mk, "Lena", "Mia");
        eq(s.length, 3, "three steps");
        eq(s[0], "在这里启动游戏。", "step 1");
        eq(s[1], "在 Mario Kart 里打开 Wireless Play，然后找房间。", "step 2, Mario Kart");
        eq(s[2], "选择 Lena 的房间。你在race中的名称是 Mia。", "step 3, Mario Kart");
        s = LocalText.joinSteps(null, null, "Mia");
        eq(s[1], "在游戏里打开它的本地联机，然后找房间。", "step 2, any game");
        eq(s[2], "选择 房主 的房间。你在game中的名称是 Mia。", "step 3, a room by its code");
        eq(LocalText.joinNow(mk, "Lena"), "游戏开始后，打开 Wireless Play，选中 Lena 的房间。", "T3");
        eq(LocalText.notOpen(mk, "Lena"), "Lena 还没有在 Wireless Play 里创建房间。你可以现在就开始：它会出现在你的游戏里，只要 Lena 一创建就会出现。",
                "P7 and T3, a room not open yet, Mario Kart");
        eq(LocalText.notOpen(null, "Lena"), "Lena 还没有在 游戏的本地联机 里创建房间。你可以现在就开始：它会出现在你的游戏里，只要 Lena 一创建就会出现。", "the same, any game");
        eq(LocalText.codeRoom("C008M"), "房间 C008M", "a room by its code");

        // the Players tab before a room (a start without choosing)
        eq(LocalText.codeAdded("C008M"), "房间 C008M 已添加。游戏搜索房间时就会出现。", "a typed code");
        eq(LocalText.mark(RoomCompat.OK), null, "a room that shows up: no reason");
        eq(LocalText.mark(RoomCompat.OTHER_MODS), "其他 Mod", "other mods");
        eq(LocalText.mark(RoomCompat.OTHER_VERSION), "版本不同", "other version");
        for (RoomCompat k : RoomCompat.values()) if (k != RoomCompat.OK) eq(LocalText.mark(k) != null && LocalText.mark(k).length() <= 14, true, "a short mark for " + k);
        for (String t : new String[] {LocalText.READY_TITLE, LocalText.READY_LINE, LocalText.SAME_WIFI, LocalText.PLAY_ALONE, LocalText.CODE_SUB})
            eq(t.contains("Mario") || t.contains("Wireless"), false, "no game's own words: " + t);
        eq(LocalText.joinSteps(mk, "Lena", "Sam")[1], "在 Mario Kart 里打开 Wireless Play，然后找房间。", "P7 unchanged");

        // P10
        eq(LocalText.NO_WIFI_STEPS.length, 3, "three steps");
        for (String[] st : LocalText.NO_WIFI_STEPS) eq(st.length, 2, "a title and a sentence");
        System.out.println("ok");
    }
}
