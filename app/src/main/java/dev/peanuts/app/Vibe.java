package dev.peanuts.app;

import android.content.Context;
import android.os.Build;
import android.os.SystemClock;
import android.os.VibrationAttributes;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.os.VibratorManager;
import android.view.InputDevice;

/**
 * The game's own rumble strength (Game settings › Controls › Rumble strength, the in-game panel's Controls tab; Prefs.rumblePct, 0 to 100 % in steps of
 * {@link #STEP}, default {@link #DEFAULT_PCT}). A share of the motor on one curve for everything: the phone's rumble scales its amplitude and turns the lower
 * settings into bursts and gaps (a motor that takes no amplitude gets gentler too); a controller's own motor takes a plain one-shot at the share itself (its
 * firmware drops waveforms and has coarse steps). The sliders sample the setting as they are picked: on a connected controller's own motor when it has one,
 * else on the phone's. The app's own feedback (Haptics, MenuFeel, the on-screen controls) is not this setting.
 */
final class Vibe {
    private Vibe() {}

    /** The strength's steps, 0 to 100 % in fives: the sliders' names */
    static final int STEP = 5;
    /** A game without its own value rumbles at this share of the motor */
    static final int DEFAULT_PCT = 20;
    static final String[] STEP_NAMES = stepNames();

    /** A controller's own motor needs a long burst and only a plain one-shot with an amplitude reaches it: 400 ms is the length the Controllers page's own sample uses */
    private static final int PAD_MS = 400;
    /** The samples come at most this often while a thumb moves */
    private static final long PREVIEW_MS = 90;

    private static Vibrator phone;
    private static long previewedAt;

    private static String[] stepNames() {
        String[] out = new String[100 / STEP + 1];
        for (int i = 0; i < out.length; i++) out[i] = (i * STEP) + "%";
        return out;
    }

    /** A strength's share of the motor, 0..1: steeper than straight, so the low steps are far gentler than their number says (20 % is about a tenth of the motor) */
    static float curve(int pct) {
        if (pct <= 0) return 0f;
        if (pct >= 100) return 1f;
        return (float) Math.pow(pct / 100f, 1.5f);
    }

    /** The phone's amplitude for a game's rumble at this strength: the envelope's level (1..255) scaled by the curve */
    static int phoneAmp(int raw, int pct) {
        float share = curve(pct);
        return raw <= 0 || share <= 0f ? 0 : Math.max(1, Math.min(255, Math.round(raw * share)));
    }

    /** A controller's amplitude for a game's rumble at this strength: linear, as its motor's steps are coarse */
    static int padAmp(float level, int pct) {
        return level <= 0f || pct <= 0 ? 0 : Math.max(1, Math.min(255, Math.round(255 * level * pct / 100f)));
    }

    /** One burst's length (ms): short and about as long at every strength (4 ms faint, 11 ms at full), so a motor spins up the same either way */
    static int onMs(int pct) { return 4 + Math.round(8 * curve(pct)); }

    /** The silence after a burst: the share of the time the motor runs is the strength itself (shorter as the setting rises) */
    static int offMs(int pct) {
        if (pct <= 0) return 200;
        return Math.max(2, Math.min(200, Math.round(onMs(pct) * (100 - pct) / (float) pct)));
    }

    /**
     * A vibration of lenMs at amp (1..255) shaped by the strength: at 95 % and above one continuous burst, below it bursts and gaps (a waveform, never a
     * repeat). A motor that takes no amplitude is therefore gentler too, and a driver that rounds very short pulses up still follows, because the silence
     * is not touched. One burst is at least one.
     */
    static VibrationEffect wave(int lenMs, int amp, int pct) {
        if (pct <= 0 || amp <= 0) return VibrationEffect.createOneShot(1, 0);
        if (pct >= 95) return VibrationEffect.createOneShot(lenMs, amp);
        int on = onMs(pct), off = offMs(pct);
        int n = Math.max(1, Math.round(lenMs / (float) (on + off)));
        long[] timings = new long[n * 2 + 1];
        int[] amps = new int[n * 2 + 1];
        for (int i = 0; i < n; i++) {
            timings[1 + i * 2] = on;
            amps[1 + i * 2] = amp;
            timings[2 + i * 2] = off;
            amps[2 + i * 2] = 0;
        }
        return VibrationEffect.createWaveform(timings, amps, -1);
    }

    /**
     * A slider's sample while the thumb moves: the strength being picked, at most eleven a second. A controller connected with a motor of its own samples it
     * instead of the phone (the phone is silent while a pad plays the game's rumble), as the pad answers: a plain one-shot of 400 ms at 255 x the setting,
     * linearly. Otherwise the phone plays a pulse shaped by {@link #wave}.
     */
    static void preview(Context c, int ms, float level, int pct) {
        long now = SystemClock.uptimeMillis();
        if (now - previewedAt < PREVIEW_MS) return;
        previewedAt = now;
        Vibrator pad = pad(c);
        if (pad != null && pad != motor(c)) {
            if (pct <= 0) { pad.cancel(); return; }
            int amp = Math.max(1, Math.min(255, Math.round(255 * level * pct / 100f)));
            try { pad.vibrate(VibrationEffect.createOneShot(PAD_MS, amp)); } catch (RuntimeException ignored) { /* a pad that refuses it: nothing */ }
            return;
        }
        pulse(c, ms, level, pct);
    }

    /** A sample on the phone's own motor: 0 % is silence; false when the phone has no vibrator at all or refuses the effect */
    static boolean pulse(Context c, int ms, float level, int pct) {
        if (pct <= 0) return true;
        Vibrator v = motor(c);
        if (v == null || !v.hasVibrator()) return false;
        int amp = Math.max(1, Math.min(255, Math.round(255 * level * curve(pct))));
        int len = Math.max(8, Math.round(ms * (0.30f + 0.0080f * pct)));
        try {
            VibrationEffect effect = wave(len, amp, pct);
            if (Build.VERSION.SDK_INT >= 33) v.vibrate(effect, VibrationAttributes.createForUsage(VibrationAttributes.USAGE_TOUCH));
            else v.vibrate(effect);
            return true;
        } catch (RuntimeException e) { return false; }
    }

    /**
     * A connected controller's own vibrator, when it has one: the first gamepad or joystick whose InputDevice reports a vibrator. A handheld's built-in pad
     * reports none of its own (its motor is the phone's, which {@link #motor} already has), so this stays null there and the phone samples as before.
     */
    static Vibrator pad(Context c) {
        try {
            for (int id : InputDevice.getDeviceIds()) {
                InputDevice d = InputDevice.getDevice(id);
                if (d == null) continue;
                if ((d.getSources() & (InputDevice.SOURCE_GAMEPAD | InputDevice.SOURCE_JOYSTICK)) == 0) continue;
                VibratorManager m = d.getVibratorManager();
                if (m == null || m.getVibratorIds().length == 0) continue;
                Vibrator v = m.getDefaultVibrator();
                if (v != null && v.hasVibrator()) return v;
            }
        } catch (RuntimeException ignored) { /* no device list on this build: the phone */ }
        return null;
    }

    /** The phone's own vibrator, once */
    static synchronized Vibrator motor(Context c) {
        if (phone == null) {
            try {
                VibratorManager m = (VibratorManager) c.getApplicationContext().getSystemService(Context.VIBRATOR_MANAGER_SERVICE);
                Vibrator v = m == null ? null : m.getDefaultVibrator();
                if (v != null && v.hasVibrator()) phone = v;
            } catch (RuntimeException ignored) { /* no vibrator: silence */ }
        }
        return phone;
    }
}
