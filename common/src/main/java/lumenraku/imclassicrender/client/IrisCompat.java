package lumenraku.imclassicrender.client;

import java.lang.reflect.Method;

/**
 * Soft dependency on the Iris/Oculus API, by reflection so the mod runs without Oculus.
 * Oculus 1.20.1 (1.8.x) ships the Iris API at net.irisshaders.iris.api.v0.IrisApi.
 */
public final class IrisCompat {
    static final String IRIS_API = "net.irisshaders.iris.api.v0.IrisApi";
    // Internal Oculus/Iris classes (not public API). Their paths differ between versions, so each version's client
    // setup passes them in; until then (or if they are null) native shader glow is off and the fallback glow is used.
    private static volatile String settingsClass;
    private static volatile String namespacedIdClass;
    private static volatile String renderStateClass;

    private static boolean resolved;
    private static Object api;
    private static Method shadowPass;
    private static Method shaderPack;

    private IrisCompat() {}

    /**
     * Sets the internal Oculus/Iris class names used for native shader glow: the world rendering settings (entity
     * id map), the namespaced id key, and the captured rendering state (current entity id). Null disables it.
     */
    public static void useInternalClasses(String settingsClass, String namespacedIdClass, String renderStateClass) {
        IrisCompat.settingsClass = settingsClass;
        IrisCompat.namespacedIdClass = namespacedIdClass;
        IrisCompat.renderStateClass = renderStateClass;
    }

    private static String irisClass;
    private static Method packName;

    /** Sets the main Oculus/Iris class, which knows the name of the loaded shader pack. Null disables it. */
    public static void useIrisClass(String className) {
        irisClass = className;
        packName = null;
    }

    /** File name of the loaded shader pack, or null when unknown. */
    public static String packName() {
        if (irisClass == null) {
            return null;
        }
        try {
            if (packName == null) {
                packName = Class.forName(irisClass).getMethod("getCurrentPackName");
            }
            return (String) packName.invoke(null);
        } catch (ReflectiveOperationException | LinkageError | RuntimeException e) {
            irisClass = null;
            return null;
        }
    }

    /** True while Oculus renders its shadow map; false when Oculus is absent or the call fails. */
    public static boolean isRenderingShadowPass() {
        resolve();
        return invoke(api, shadowPass);
    }

    /** True when a shader pack is active; false when Oculus is absent, shaders are off, or the call fails. */
    public static boolean isShaderPackInUse() {
        resolve();
        return invoke(api, shaderPack);
    }

    private static void resolve() {
        if (resolved) {
            return;
        }
        resolved = true;
        try {
            Class<?> type = Class.forName(IRIS_API);
            api = type.getMethod("getInstance").invoke(null);
            shadowPass = optionalMethod(type, "isRenderingShadowPass");
            shaderPack = optionalMethod(type, "isShaderPackInUse");
        } catch (ReflectiveOperationException | LinkageError e) {
            api = null;
        }
    }

    private static Method optionalMethod(Class<?> type, String name) {
        try {
            return type.getMethod(name);
        } catch (NoSuchMethodException e) {
            return null;
        }
    }

    /**
     * Shader entity id the active pack's entity.properties assigns to the given entity type, or -1 when Oculus is
     * absent, no pack is loaded, or the pack does not map it.
     */
    public static int entityId(String namespace, String path) {
        String settings = settingsClass, id = namespacedIdClass;
        if (settings == null || id == null) {
            return -1;
        }
        return lookupEntityId(settings, id, namespace, path);
    }

    /**
     * Runs {@code draw} while Oculus treats rendered vertices as entity {@code id} (Oculus writes the current entity
     * id into each vertex as it is built), then restores the previous id. The draw always runs; returns false if the
     * id could not be set.
     */
    public static boolean withEntityId(int id, Runnable draw) {
        String state = renderStateClass;
        if (state == null) {
            draw.run();
            return false;
        }
        return withEntityId(state, id, draw);
    }

    // Reflection handles for lookupEntityId, cached per class-name pair (render thread only). The looked-up ids are
    // never cached: the shader pack, and with it the id map, can change at any time.
    private static String settingsCached, idCached;
    private static Object settingsInstance;
    private static Method getEntityIds;
    private static java.lang.reflect.Constructor<?> idConstructor;

    static int lookupEntityId(String settingsClass, String idClass, String namespace, String path) {
        if (!settingsClass.equals(settingsCached) || !idClass.equals(idCached)) {
            settingsCached = settingsClass;
            idCached = idClass;
            try {
                settingsInstance = Class.forName(settingsClass).getField("INSTANCE").get(null);
                getEntityIds = settingsInstance.getClass().getMethod("getEntityIds");
                idConstructor = Class.forName(idClass).getConstructor(String.class, String.class);
            } catch (ReflectiveOperationException | LinkageError | RuntimeException e) {
                settingsInstance = null;
            }
        }
        if (settingsInstance == null) {
            return -1;
        }
        try {
            Object ids = getEntityIds.invoke(settingsInstance);
            if (ids == null) {
                return -1;
            }
            Object key = idConstructor.newInstance(namespace, path);
            if (ids instanceof java.util.function.ToIntFunction<?> fn) {
                @SuppressWarnings("unchecked")
                java.util.function.ToIntFunction<Object> f = (java.util.function.ToIntFunction<Object>) fn;
                return f.applyAsInt(key);
            }
            Method getInt = ids.getClass().getMethod("getInt", Object.class);
            return (Integer) getInt.invoke(ids, key);
        } catch (ReflectiveOperationException | LinkageError | RuntimeException e) {
            return -1;
        }
    }

    private static String stateClassCached;
    private static Object stateInstance;
    private static Method stateGet;
    private static Method stateSet;

    static boolean withEntityId(String stateClass, int id, Runnable draw) {
        if (!stateClass.equals(stateClassCached)) {
            stateClassCached = stateClass;
            try {
                Class<?> type = Class.forName(stateClass);
                stateInstance = type.getField("INSTANCE").get(null);
                stateGet = type.getMethod("getCurrentRenderedEntity");
                stateSet = type.getMethod("setCurrentEntity", int.class);
            } catch (ReflectiveOperationException | LinkageError e) {
                stateInstance = null;
            }
        }
        int previous;
        try {
            if (stateInstance == null) {
                draw.run();
                return false;
            }
            previous = (Integer) stateGet.invoke(stateInstance);
            stateSet.invoke(stateInstance, id);
        } catch (ReflectiveOperationException | RuntimeException e) {
            draw.run();
            return false;
        }
        try {
            draw.run();
        } finally {
            try {
                stateSet.invoke(stateInstance, previous);
            } catch (ReflectiveOperationException | RuntimeException ignored) {
                // nothing more we can do; Oculus resets the id after the next entity anyway
            }
        }
        return true;
    }

    /** Uncached lookups against an arbitrary API class name (tests use a stub of the same shape). */
    static boolean query(String apiClassName) {
        return queryMethod(apiClassName, "isRenderingShadowPass");
    }

    static boolean queryShaderPack(String apiClassName) {
        return queryMethod(apiClassName, "isShaderPackInUse");
    }

    private static boolean queryMethod(String apiClassName, String method) {
        try {
            Class<?> type = Class.forName(apiClassName);
            return invoke(type.getMethod("getInstance").invoke(null), type.getMethod(method));
        } catch (ReflectiveOperationException | LinkageError e) {
            return false;
        }
    }

    private static boolean invoke(Object instance, Method method) {
        if (instance == null || method == null) {
            return false;
        }
        try {
            return (Boolean) method.invoke(instance);
        } catch (ReflectiveOperationException | RuntimeException e) {
            return false;
        }
    }
}
