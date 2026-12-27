package dev.peanuts.ui;

import android.content.Context;
import android.util.Log;

import dev.peanuts.PeanutsPrefs;
import dev.peanuts.build.ModdedBuild;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;

/**
 * A build started from a game's Build area, through a port of its own (GameSheet, in another module of the app than BuildPipeline): the game's state
 * becomes a BuildRequest and the build's progress and end become {@link Listener}. The pipeline is found by name ({@link #PIPELINE_CLASS}); a build of an
 * app version that does not carry it ends with a card that says so ({@link Stub}).
 */
public interface BuildPort {
    String PIPELINE_CLASS = "dev.peanuts.build.BuildPipeline";

    /** The build as the Build area hears it: progress (step, percent 0-100, detail) and the end */
    interface Listener {
        void done(boolean ok, String error);
        void progress(String step, long percent, long of);
    }

    void build(Context context, GameSheet.State state, Listener listener);

    /** This app version's port: the pipeline, or the stub */
    static BuildPort get() { return Holder.PORT; }

    final class Holder {
        static final BuildPort PORT = make();

        private Holder() {}

        private static BuildPort make() {
            try {
                Class<?> cls = Class.forName(PIPELINE_CLASS);
                return BuildPort.class.isAssignableFrom(cls) ? (BuildPort) cls.getDeclaredConstructor().newInstance() : new Pipeline(cls);
            } catch (Throwable t) {
                Log.i("peanuts", "build pipeline not available: " + t);
                return new Stub();
            }
        }
    }

    /** BuildPipeline.start(Context, BuildRequest, BuildListener), through reflection, the request filled from the Build area's state */
    final class Pipeline implements BuildPort {
        private final Class<?> request, listener;
        private final Method start;

        Pipeline(Class<?> pipeline) throws ReflectiveOperationException {
            request = Class.forName("dev.peanuts.build.BuildRequest");
            listener = Class.forName("dev.peanuts.build.BuildListener");
            start = pipeline.getMethod(ModdedBuild.AUTO_START, Context.class, request, listener);
        }

        @Override
        public void build(Context context, GameSheet.State state, final Listener l) {
            try {
                Object req = request.getDeclaredConstructor().newInstance();
                set(req, "titleId", state.titleId);
                set(req, "name", state.name);
                set(req, "base", state.base);
                set(req, "update", state.update);
                set(req, "dlcs", new ArrayList<>(state.dlcs));
                set(req, "gameDir", PeanutsPrefs.homeFor(context, state.base));
                set(req, "companionPackage", state.installCompanion ? state.companionPackage : null);
                Object proxy = Proxy.newProxyInstance(listener.getClassLoader(), new Class<?>[] {listener}, new InvocationHandler() {
                    @Override
                    public Object invoke(Object self, Method method, Object[] args) {
                        switch (method.getName()) {
                            case "toString": return "BuildListener(peanuts.ui)";
                            case "equals": return self == args[0];
                            case "hashCode": return System.identityHashCode(self);
                            case "progress": {
                                Object detail = args.length > 2 ? args[2] : null;
                                l.progress(detail == null || detail.toString().isEmpty() ? String.valueOf(args[0]) : args[0] + ": " + detail,
                                        ((Number) args[1]).longValue(), 100);
                                return null;
                            }
                            case "done":
                                l.done(Boolean.TRUE.equals(args[0]), args[1] == null ? "" : args[1].toString());
                                return null;
                            default:
                                return null;
                        }
                    }
                });
                start.invoke(null, context, req, proxy);
            } catch (Throwable t) {
                Throwable e = t.getCause() != null ? t.getCause() : t;
                Log.w("peanuts", "build: " + e);
                l.done(false, "构建无法启动。请再次点按“构建”。");
            }
        }

        private void set(Object req, String field, Object value) throws ReflectiveOperationException {
            request.getField(field).set(req, value);
        }
    }

    /** An app version whose classes carry no pipeline */
    final class Stub implements BuildPort {
        @Override
        public void build(Context context, GameSheet.State state, Listener listener) {
            Log.w("peanuts", "build: no dev.peanuts.build.BuildPipeline in this APK");
            listener.done(false, "此应用版本无法在手机上构建游戏。");
        }
    }
}
