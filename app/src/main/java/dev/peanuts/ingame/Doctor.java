package dev.peanuts.ingame;

/**
 * What holds the running game back, in one line, and what helps (the Peanuts tab's Right now). Plain Java, so the rule is tested on the JVM (DoctorJvmTest). The order is
 * the order of what helps: a hot device slows everything down, then the GPU, then the processor, then single long frames.
 */
public final class Doctor {
    private Doctor() {}

    public enum Finding {
        NOTHING_YET("测量中", "稍等，游戏要先画出画面。"),
        HOT("过热降频", "调低帧率上限或分辨率可以降温。"),
        GPU("GPU 已达极限", "降低分辨率最有效。"),
        CPU("处理器已达极限", "调低帧率上限能让运行更平稳。"),
        SLOW("比上限慢", "调低帧率上限或分辨率有帮助。"),
        STUTTERS("短暂卡顿", "通常是新着色器。玩得越久越少。"),
        WARM("运行良好，有点发热", "暂时无需处理。"),
        FINE("运行良好", "没有瓶颈。");

        public final String says, helps;
        Finding(String says, String helps) { this.says = says; this.helps = helps; }
        /** Whether a setting in Performance helps */
        public boolean act() { return this == HOT || this == GPU || this == CPU || this == SLOW; }
    }

    /**
     * thermal: GameStats.throttle's level (2 hot, 1 warm, 0 cool, -1 unknown); gpuBusy in percent, -1 unknown; onPace: the share of the last frames on pace, NaN without
     * frames; lately: stutters in the last minute
     */
    public static Finding find(int thermal, int gpuBusy, float onPace, int lately) {
        if (Float.isNaN(onPace)) return Finding.NOTHING_YET;
        boolean slow = onPace < 0.9f;
        if (thermal >= 2) return Finding.HOT;
        if (slow && gpuBusy >= 95) return Finding.GPU;
        if (slow) return gpuBusy >= 0 && gpuBusy < 85 ? Finding.CPU : Finding.SLOW;
        if (lately >= 2) return Finding.STUTTERS;
        return thermal == 1 ? Finding.WARM : Finding.FINE;
    }

    /** "2 fps more than last time" when both sessions are long enough to compare and differ; null otherwise */
    public static String against(float now, float last) {
        if (!(now > 0) || !(last > 0)) return null;
        int d = Math.round(now) - Math.round(last);
        return d == 0 ? "和上次一样快" : Math.abs(d) + "比上次快 " + (d > 0 ? "more" : "less") + "比上次慢 ";
    }
}
