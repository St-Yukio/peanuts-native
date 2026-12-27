package dev.peanuts.launch;

/**
 * When the readiness check's GPU probe starts, while the game's cover is still on its way up: not before the surface is there and a frame has been drawn
 * ({@link #AFTER_SURFACE_MS} after it), and a fallback ({@link #FALLBACK_MS}) when the surface never comes, so a start never waits for the check because
 * of the gate. Fires once; {@link #cancel()} when the game ends first. No Android class here.
 */
public final class ReadinessGate {
    /** The wait after the surface's first frame */
    public static final long AFTER_SURFACE_MS = 120;
    /** The wait without a surface */
    public static final long FALLBACK_MS = 350;
    private boolean armed, surfaceReady, scheduled, fired, cancelled;

    /** The check wants the probe: true when the surface is here already (schedule {@link #AFTER_SURFACE_MS} from now), false to arm it for the surface */
    public synchronized boolean arm() {
        if (cancelled || fired) return false;
        armed = true;
        if (!surfaceReady || scheduled) return false;
        scheduled = true;
        return true;
    }

    /** The surface is here: true when the probe is armed and waits for it (schedule {@link #AFTER_SURFACE_MS} from now) */
    public synchronized boolean onSurfaceReady() {
        surfaceReady = true;
        if (cancelled || fired || !armed || scheduled) return false;
        scheduled = true;
        return true;
    }

    /** The probe starts now: false when it already did (or the gate was cancelled) */
    public synchronized boolean tryFire() {
        if (cancelled || fired || !armed) return false;
        fired = true;
        return true;
    }

    public synchronized void cancel() { cancelled = true; }
    public synchronized boolean isFired() { return fired; }
    public synchronized boolean isCancelled() { return cancelled; }
}
