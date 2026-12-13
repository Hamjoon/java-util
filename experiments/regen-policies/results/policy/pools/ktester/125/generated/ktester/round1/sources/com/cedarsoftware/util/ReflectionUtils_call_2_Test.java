package com.cedarsoftware.util;

import java.lang.reflect.InvocationTargetException;
import java.util.Objects;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.concurrent.ConcurrentHashMap;

class ReflectionUtils_call_2_Test {

    /**
     * Cache for methods looked up by declaring class, name and argument count.
     */
    private static final ConcurrentHashMap<MethodKey, Method> METHOD_CACHE = new ConcurrentHashMap<>();

    /**
     * Cache for static methods (class‑independent) – enables null‑instance calls.
     */
    private static final ConcurrentHashMap<String, Method> STATIC_METHOD_CACHE = new ConcurrentHashMap<>();

    /* --------------------------------------------------------------------- *
     *  Composite key for the class‑specific cache                             *
     * --------------------------------------------------------------------- */
    private static final class MethodKey {

        private final Class<?> clazz;

        private final String name;

        private final int argCount;

        private final int hash;

        MethodKey(Class<?> clazz, String name, int argCount) {
            this.clazz = Objects.requireNonNull(clazz);
            this.name = Objects.requireNonNull(name);
            this.argCount = argCount;
            this.hash = Objects.hash(clazz, name, argCount);
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof MethodKey))
                return false;
            MethodKey other = (MethodKey) o;
            return clazz.equals(other.clazz) && name.equals(other.name) && argCount == other.argCount;
        }

        @Override
        public int hashCode() {
            return hash;
        }
    }

    static class SimpleTarget {

        public String greet() {
            return "hello";
        }

        public String echo(String msg) {
            return msg;
        }
    }

    static class PrivateMethodTarget {

        @SuppressWarnings("unused")
        private String hidden() {
            return "secret";
        }
    }

    static class ThrowingTarget {

        public void explode() {
            throw new IllegalStateException("boom");
        }
    }

    static class SampleClass {

        // ----- regular instance methods -----
        public String greet(String name) {
            return "Hello " + name;
        }

        public int instanceOnly() {
            return 7;
        }

        public void doNothing() {
            /* empty */
        }

        public int add(int a, int b) {
            return a + b;
        }

        public String join(String[] parts) {
            return String.join(",", parts);
        }

        public String echo(String s) {
            return "String:" + s;
        }

        public String echo(Object o) {
            return "Object:" + o;
        }

        // ----- static methods -----
        public static int staticValue() {
            return 42;
        }

        // ----- private method (for IllegalAccessException test) -----
        private String privateMethod() {
            return "private";
        }

        // ----- method that throws an exception (for InvocationTargetException test) -----
        public void explode() {
            throw new IllegalStateException("Boom!");
        }
    }

    /**
     * Invoke a method reflectively.
     *
     * @param instance   the object on which to invoke the method; may be {@code null}
     *                   for static methods.
     * @param methodName name of the method; must not be {@code null}
     * @param args       arguments to pass; may be empty but must not be {@code null}
     * @return the method result, or {@code null} for {@code void} methods
     */
    public static Object call(Object instance, String methodName, Object... args) {
        // ----- argument validation -------------------------------------------------
        if (methodName == null)
            throw new IllegalArgumentException("methodName cannot be null");
        if (args == null)
            throw new IllegalArgumentException("args cannot be null");
        Class<?> targetClass = (instance != null) ? instance.getClass() : null;
        int argCount = args.length;
        // ----- try cache first ----------------------------------------------------
        Method method = null;
        if (targetClass != null) {
            method = METHOD_CACHE.get(new MethodKey(targetClass, methodName, argCount));
        } else {
            // static call without instance – look in static cache
            method = STATIC_METHOD_CACHE.get(cacheKey(methodName, argCount));
        }
        // ----- if not cached, perform lookup ---------------------------------------
        if (method == null) {
            if (targetClass != null) {
                method = locateMethod(targetClass, methodName, args);
                // store in both caches (static cache only if method is static)
                METHOD_CACHE.put(new MethodKey(targetClass, methodName, argCount), method);
                if (Modifier.isStatic(method.getModifiers())) {
                    STATIC_METHOD_CACHE.putIfAbsent(cacheKey(methodName, argCount), method);
                }
            } else {
                // No instance and method not cached – cannot resolve
                throw new IllegalArgumentException("No such method: " + methodName + "()");
            }
        }
        // ----- ensure we have a proper instance for instance methods ---------------
        if (!Modifier.isStatic(method.getModifiers()) && instance == null) {
            throw new NullPointerException("cannot invoke instance method on null (method: " + methodName + "())");
        }
        // ----- invoke --------------------------------------------------------------
        try {
            return method.invoke(instance, args);
        } catch (IllegalAccessException iae) {
            RuntimeException re = new RuntimeException("IllegalAccessException occurred attempting to reflectively call method: " + methodName + "()", iae);
            re.initCause(iae);
            throw re;
        } catch (InvocationTargetException ite) {
            Throwable target = ite.getTargetException();
            RuntimeException re = new RuntimeException("Exception thrown inside reflectively called method: " + methodName + "()", target);
            re.initCause(target);
            throw re;
        }
    }

    /**
     * Locate a method (including private) that matches the name and arguments.
     */
    private static Method locateMethod(Class<?> cls, String name, Object[] args) {
        Method[] candidates = getAllMethods(cls);
        Method bestMatch = null;
        int bestScore = -1;
        for (Method m : candidates) {
            if (!m.getName().equals(name))
                continue;
            Class<?>[] params = m.getParameterTypes();
            if (params.length != args.length)
                continue;
            int score = computeMatchScore(params, args);
            if (score < 0)
                // not compatible
                continue;
            if (score > bestScore) {
                bestScore = score;
                bestMatch = m;
            }
        }
        if (bestMatch == null) {
            throw new IllegalArgumentException("No such method: " + name + "()");
        }
        return bestMatch;
    }

    /**
     * Return all declared methods of the class hierarchy (including private).
     */
    private static Method[] getAllMethods(Class<?> cls) {
        java.util.List<Method> list = new java.util.ArrayList<>();
        for (Class<?> c = cls; c != null; c = c.getSuperclass()) {
            list.addAll(Arrays.asList(c.getDeclaredMethods()));
        }
        return list.toArray(new Method[0]);
    }

    /**
     * Compute a score indicating how well the supplied arguments match the
     * parameter types.  Higher score = better match.  Returns -1 if not compatible.
     */
    private static int computeMatchScore(Class<?>[] paramTypes, Object[] args) {
        int score = 0;
        for (int i = 0; i < paramTypes.length; i++) {
            Object arg = args[i];
            Class<?> param = paramTypes[i];
            if (arg == null) {
                if (param.isPrimitive())
                    // null cannot match primitive
                    return -1;
                // neutral score for null reference
                score += 1;
                continue;
            }
            Class<?> argClass = arg.getClass();
            if (param.isPrimitive()) {
                Class<?> boxed = boxPrimitive(param);
                if (boxed == null || !boxed.isAssignableFrom(argClass))
                    return -1;
                // treat boxed primitive as a good match
                score += 2;
                continue;
            }
            if (param.equals(argClass)) {
                // exact match
                score += 3;
            } else if (param.isAssignableFrom(argClass)) {
                // assignable
                score += 2;
            } else {
                // not compatible
                return -1;
            }
        }
        return score;
    }

    /**
     * Simple primitive‑to‑boxed conversion.
     */
    private static Class<?> boxPrimitive(Class<?> primitive) {
        if (primitive == boolean.class)
            return Boolean.class;
        if (primitive == byte.class)
            return Byte.class;
        if (primitive == char.class)
            return Character.class;
        if (primitive == short.class)
            return Short.class;
        if (primitive == int.class)
            return Integer.class;
        if (primitive == long.class)
            return Long.class;
        if (primitive == float.class)
            return Float.class;
        if (primitive == double.class)
            return Double.class;
        return null;
    }

    /**
     * Cache key for static‑method cache (method name + argument count).
     */
    private static String cacheKey(String name, int argCount) {
        return name + "#" + argCount;
    }
}
