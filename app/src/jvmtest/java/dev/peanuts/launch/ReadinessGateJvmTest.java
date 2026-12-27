// the readiness check's start gate (ReadinessGate) on the JVM; tests/test_p5_build.py runs it
package dev.peanuts.launch;

public final class ReadinessGateJvmTest {
    private static void check(boolean ok, String what) { if (!ok) throw new AssertionError(what); }

    public static void main(String[] args) {
        // armed before the surface: waits for it, then schedules once
        ReadinessGate g = new ReadinessGate();
        check(!g.arm(), "no surface yet: arm waits for the surface");
        check(!g.arm(), "arming again still waits");
        check(g.onSurfaceReady(), "the surface comes: schedule after the frame");
        check(!g.onSurfaceReady(), "the surface again: nothing more");
        check(g.tryFire(), "the probe starts once");
        check(!g.tryFire(), "not twice");
        check(g.isFired() && !g.isCancelled(), "fired, not cancelled");

        // the surface came before the check armed (the fallback meanwhile): arm schedules at once
        ReadinessGate s = new ReadinessGate();
        check(!s.onSurfaceReady(), "before arming: nothing scheduled");
        check(!s.tryFire(), "not armed: no probe");
        check(s.arm(), "armed with the surface here: schedule now");
        check(!s.arm(), "already scheduled");
        check(s.tryFire(), "fires");

        // cancelled: neither schedules nor fires
        ReadinessGate c = new ReadinessGate();
        c.cancel();
        check(c.isCancelled(), "cancelled");
        check(!c.arm(), "a cancelled gate never arms");
        check(!c.tryFire(), "a cancelled gate never fires");
        check(!c.onSurfaceReady(), "nor schedules");
        System.out.println("ok");
    }
}
