package dev.peanuts.build;

/**
 * How far a build kit was tried on Android with one version of its game: the kit says it for each (kit.toml's status), and the feed passes it on. Not what a
 * kit is allowed to do: that is its signature.
 */
public enum KitStage {
    VERIFIED("已测试", "游戏已用这个套件构建，并在 Android 上玩过。"),
    SUPPORTED("玩过", "游戏在 Android 上玩过，但时间不长，或是在这个套件之前玩的。"),
    EXPERIMENTAL("实验性", "游戏能在 Android 上启动，还没有人玩到更后面。"),
    UNTESTED("未测试", "还没有人报告过它在 Android 上的运行情况。"),
    BROKEN("不能运行", "在 Android 上试过，游戏目前还无法运行。");   // of one GPU and driver (KitRun), and of a game version when every report says so

    /** The word a player reads, and what it means */
    public final String word, words;

    KitStage(String word, String words) { this.word = word; this.words = words; }

    /** A word this app does not know, from a later kit, promises nothing */
    static KitStage of(String status) {
        for (KitStage s : values()) if (s.name().equalsIgnoreCase(status)) return s;
        return UNTESTED;
    }

    /** Too little was tried to put it in place without a question */
    public boolean asks() { return this == EXPERIMENTAL || this == UNTESTED || this == BROKEN; }
}
