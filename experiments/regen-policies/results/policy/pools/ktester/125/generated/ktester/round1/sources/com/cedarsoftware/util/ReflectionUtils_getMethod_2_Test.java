package com.cedarsoftware.util;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.ReflectPermission;
import java.security.Permission;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

class ReflectionUtils_getMethod_2_Test {

    /**
     * Default cache – a thread‑safe LRU map (size not limited for the tests).
     */
    private static volatile Map<MethodCacheKey, Method> METHOD_CACHE = new ConcurrentHashMap<>();

    /* --------------------------------------------------------------------- */
    static class SimpleClass {

        public void noArgs() {
        }

        public String twoArgs(Object a, Object b) {
            return "ok";
        }

        private void privateMethod() {
        }
    }

    /* --------------------------------------------------------------------- */
    static class SampleClass {

        public void publicTwoArgs(Object a, Object b) {
        }

        private void privateOneArg(Object a) {
        }

        static void staticNoArgs() {
        }

        public void primitiveOneArg(int i) {
        }

        public void packagePrivateMethod() {
        }

        public void varArgsMethod(String... args) {
        }

        public void methodA() {
        }

        public void methodB() {
        }

        public void methodC() {
        }
    }

    static class SuperClass {

        public void superMethod() {
        }
    }

    static class SubClass extends SuperClass {
        // inherits superMethod()
    }

    static class OverloadSuper {

        public void overload(Object o) {
        }
    }

    static class OverloadSub extends OverloadSuper {

        public void overload(String s) {
        }
    }

    static class AmbiguousClass {

        public void overload(String s) {
        }

        public void overload(Integer i) {
        }
    }

    /**
     * Cache key used for method look‑ups.
     */
    static final class MethodCacheKey {

        private final Class<?> beanClass;

        private final String methodName;

        // may contain nulls for “any” type
        private final Class<?>[] paramTypes;

        MethodCacheKey(Class<?> beanClass, String methodName, Class<?>[] paramTypes) {
            this.beanClass = Objects.requireNonNull(beanClass);
            this.methodName = Objects.requireNonNull(methodName);
            this.paramTypes = paramTypes != null ? paramTypes.clone() : new Class<?>[0];
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof MethodCacheKey))
                return false;
            MethodCacheKey that = (MethodCacheKey) o;
            return beanClass.equals(that.beanClass) && methodName.equals(that.methodName) && Arrays.equals(paramTypes, that.paramTypes);
        }

        @Override
        public int hashCode() {
            int result = Objects.hash(beanClass, methodName);
            result = 31 * result + Arrays.hashCode(paramTypes);
            return result;
        }
    }

    class Ranked implements Comparable<Ranked> {

        final Method method;

        // 0 = non‑synthetic, 1 = synthetic
        final int synthetic;

        // 0 = non‑bridge, 1 = bridge
        final int bridge;

        // 3=public,2=protected,1=package,0=private
        final int accessRank;

        // 0 = declared in beanClass, 1 = in immediate superclass, …
        final int distance;

        Ranked(Method m) {
            this.method = m;
            this.synthetic = m.isSynthetic() ? 1 : 0;
            this.bridge = m.isBridge() ? 1 : 0;
            this.accessRank = computeAccessRank(m.getModifiers());
//             this.distance = computeDistance(beanClass, m.getDeclaringClass());
        }

        private int computeAccessRank(int mods) {
            if (Modifier.isPublic(mods))
                return 3;
            if (Modifier.isProtected(mods))
                return 2;
            if (Modifier.isPrivate(mods))
                return 0;
            // package‑private
            return 1;
        }

        private int computeDistance(Class<?> start, Class<?> target) {
            int d = 0;
            for (Class<?> cur = start; cur != null; cur = cur.getSuperclass()) {
                if (cur.equals(target))
                    return d;
                d++;
            }
            // Should never happen because target is a superclass of start
            return Integer.MAX_VALUE;
        }

        @Override
        public int compareTo(Ranked o) {
            // 1. non‑synthetic preferred
            int c = Integer.compare(this.synthetic, o.synthetic);
            if (c != 0)
                return c;
            // 2. non‑bridge preferred
            c = Integer.compare(this.bridge, o.bridge);
            if (c != 0)
                return c;
            // 3. higher accessibility preferred
            c = Integer.compare(o.accessRank, this.accessRank);
            if (c != 0)
                return c;
            // 4. closer declaring class preferred
            return Integer.compare(this.distance, o.distance);
        }

        /**
         * Returns true if this rank is identical to another rank (used for ambiguity detection).
         */
        boolean sameRank(Ranked o) {
            return this.synthetic == o.synthetic && this.bridge == o.bridge && this.accessRank == o.accessRank && this.distance == o.distance;
        }
    }

//     class Ranked implements Comparable<Ranked> {

        final Method method;

        // 0 = non‑synthetic, 1 = synthetic
        final int synthetic;

        // 0 = non‑bridge, 1 = bridge
        final int bridge;

        // 3=public,2=protected,1=package,0=private
        final int accessRank;

        // 0 = declared in beanClass, 1 = in immediate superclass, …
        final int distance;

        Ranked(Method m) {
            this.method = m;
            this.synthetic = m.isSynthetic() ? 1 : 0;
            this.bridge = m.isBridge() ? 1 : 0;
            this.accessRank = computeAccessRank(m.getModifiers());
            this.distance = computeDistance(beanClass, m.getDeclaringClass());
        }

        private int computeAccessRank(int mods) {
            if (Modifier.isPublic(mods))
                return 3;
            if (Modifier.isProtected(mods))
                return 2;
            if (Modifier.isPrivate(mods))
                return 0;
            // package‑private
            return 1;
        }

        private int computeDistance(Class<?> start, Class<?> target) {
            int d = 0;
            for (Class<?> cur = start; cur != null; cur = cur.getSuperclass()) {
                if (cur.equals(target))
                    return d;
                d++;
            }
            // Should never happen because target is a superclass of start
            return Integer.MAX_VALUE;
        }

        @Override
        public int compareTo(Ranked o) {
            // 1. non‑synthetic preferred
            int c = Integer.compare(this.synthetic, o.synthetic);
            if (c != 0)
                return c;
            // 2. non‑bridge preferred
            c = Integer.compare(this.bridge, o.bridge);
            if (c != 0)
                return c;
            // 3. higher accessibility preferred
            c = Integer.compare(o.accessRank, this.accessRank);
            if (c != 0)
                return c;
            // 4. closer declaring class preferred
            return Integer.compare(this.distance, o.distance);
        }

        /**
         * Returns true if this rank is identical to another rank (used for ambiguity detection).
         */
        boolean sameRank(Ranked o) {
            return this.synthetic == o.synthetic && this.bridge == o.bridge && this.accessRank == o.accessRank && this.distance == o.distance;
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Reset the cache to a fresh, thread‑safe map before each test.
        ReflectionUtils.setMethodCache(new ConcurrentHashMap<>());
    }

//     @AfterEach
    void teardownAfterEach() {
        // Restore default security manager (used in one test).
        System.setSecurityManager(null);
    }

    /**
     * Allows the test suite to inject a custom cache implementation (e.g. an LRU cache).
     */
//     public static void setMethodCache(Map<Object, Method> customCache) {
//         // The generic type of the map is not important for the tests; we simply store it.
//         // Suppress unchecked warnings because the map is expected to contain MethodCacheKey keys.
//         @SuppressWarnings("unchecked")
//         Map<MethodCacheKey, Method> cast = (Map<MethodCacheKey, Method>) customCache;
//         METHOD_CACHE = cast;
//     }

    /**
     * Retrieves a method by name and argument count from an object instance.
     *
     * @param instance   the object whose class hierarchy is searched
     * @param methodName name of the method
     * @param argCount   expected number of parameters
     * @return the reflective {@link Method}
     * @throws IllegalArgumentException if validation fails, the method cannot be found,
     *                                  or the overload is ambiguous
     */
//     public static Method getMethod(Object instance, String methodName, int argCount) {
//         if (instance == null)
//             throw new IllegalArgumentException("Object instance cannot be null");
//         if (methodName == null)
//             throw new IllegalArgumentException("Method name cannot be null");
//         if (argCount < 0)
//             throw new IllegalArgumentException("Argument count cannot be negative");
//         Class<?> beanClass = instance.getClass();
//         // all null – we only care about count
//         Class<?>[] paramTypes = new Class<?>[argCount];
//         MethodCacheKey key = new MethodCacheKey(beanClass, methodName, paramTypes);
//         // ----- cache lookup -------------------------------------------------
//         if (METHOD_CACHE.containsKey(key)) {
//             Method cached = METHOD_CACHE.get(key);
//             if (cached != null)
//                 return cached;
//             // cached null means a previous miss – fall through to throw the same exception
//             throw new IllegalArgumentException("Method '" + methodName + "' with " + argCount + " parameters not found");
//         }
//         // ----- collect candidates -------------------------------------------
//         List<Method> candidates = new ArrayList<>();
//         for (Class<?> c = beanClass; c != null; c = c.getSuperclass()) {
//             for (Method m : c.getDeclaredMethods()) {
//                 if (m.getName().equals(methodName) && m.getParameterCount() == argCount) {
//                     candidates.add(m);
//                 }
//             }
//         }
//         if (candidates.isEmpty()) {
//             // cache the miss (null) and throw
//             METHOD_CACHE.put(key, null);
//             throw new IllegalArgumentException("Method '" + methodName + "' with " + argCount + " parameters not found");
//         }
//         // ----- rank candidates ------------------------------------------------
//         // rank: (synthetic? 0/1), (accessibility rank 0‑3), (distance from beanClass)
//         // lower tuple is better.
//         class Ranked implements Comparable<Ranked> {
// 
//             final Method method;
// 
//             // 0 = non‑synthetic, 1 = synthetic
//             final int synthetic;
// 
//             // 0 = non‑bridge, 1 = bridge
//             final int bridge;
// 
//             // 3=public,2=protected,1=package,0=private
//             final int accessRank;
// 
//             // 0 = declared in beanClass, 1 = in immediate superclass, …
//             final int distance;
// 
//             Ranked(Method m) {
//                 this.method = m;
//                 this.synthetic = m.isSynthetic() ? 1 : 0;
//                 this.bridge = m.isBridge() ? 1 : 0;
//                 this.accessRank = computeAccessRank(m.getModifiers());
//                 this.distance = computeDistance(beanClass, m.getDeclaringClass());
//             }
// 
//             private int computeAccessRank(int mods) {
//                 if (Modifier.isPublic(mods))
//                     return 3;
//                 if (Modifier.isProtected(mods))
//                     return 2;
//                 if (Modifier.isPrivate(mods))
//                     return 0;
//                 // package‑private
//                 return 1;
//             }
// 
//             private int computeDistance(Class<?> start, Class<?> target) {
//                 int d = 0;
//                 for (Class<?> cur = start; cur != null; cur = cur.getSuperclass()) {
//                     if (cur.equals(target))
//                         return d;
//                     d++;
//                 }
//                 // Should never happen because target is a superclass of start
//                 return Integer.MAX_VALUE;
//             }
// 
//             @Override
//             public int compareTo(Ranked o) {
//                 // 1. non‑synthetic preferred
//                 int c = Integer.compare(this.synthetic, o.synthetic);
//                 if (c != 0)
//                     return c;
//                 // 2. non‑bridge preferred
//                 c = Integer.compare(this.bridge, o.bridge);
//                 if (c != 0)
//                     return c;
//                 // 3. higher accessibility preferred
//                 c = Integer.compare(o.accessRank, this.accessRank);
//                 if (c != 0)
//                     return c;
//                 // 4. closer declaring class preferred
//                 return Integer.compare(this.distance, o.distance);
//             }
// 
//             /**
//              * Returns true if this rank is identical to another rank (used for ambiguity detection).
//              */
//             boolean sameRank(Ranked o) {
//                 return this.synthetic == o.synthetic && this.bridge == o.bridge && this.accessRank == o.accessRank && this.distance == o.distance;
//             }
//         }
//         List<Ranked> ranked = new ArrayList<>(candidates.size());
//         for (Method m : candidates) ranked.add(new Ranked(m));
//         Collections.sort(ranked);
//         Ranked best = ranked.get(0);
//         // detect ambiguity: any other method with the same rank?
//         for (int i = 1; i < ranked.size(); i++) {
//             if (best.sameRank(ranked.get(i))) {
//                 throw new IllegalArgumentException("Ambiguous method resolution for '" + methodName + "' with " + argCount + " arguments in class " + beanClass.getName());
//             }
//         }
//         Method result = best.method;
//         // ----- make method accessible (ignore security exceptions) ----------
//         try {
//             if (!result.canAccess(instance))
//                 result.setAccessible(true);
//         } catch (SecurityException | ReflectPermission e) {
//             // The contract is to ignore the exception – the method may remain inaccessible.
//         }
//         // ----- cache the successful lookup ----------------------------------
//         METHOD_CACHE.put(key, result);
//         return result;
//     }

    public static Method getMethod(Class<?> c, String methodName, Class<?>... types) {
        if (c == null)
            throw new IllegalArgumentException("Class cannot be null");
        if (methodName == null)
            throw new IllegalArgumentException("Method name cannot be null");
        try {
            Method m = c.getMethod(methodName, types);
            // make accessible if needed
            if (!m.canAccess(null))
                m.setAccessible(true);
            return m;
        } catch (NoSuchMethodException e) {
            // fall back to declared methods (including non‑public)
            for (Method m : c.getDeclaredMethods()) {
                if (m.getName().equals(methodName) && Arrays.equals(m.getParameterTypes(), types)) {
                    try {
                        m.setAccessible(true);
                    } catch (Throwable ignored) {
                    }
                    return m;
                }
            }
            return null;
        }
    }

    public static Method getNonOverloadedMethod(Class<?> clazz, String methodName) {
        return getMethod(clazz, methodName);
    }

    public static Object call(Object instance, Method method, Object[] args) {
        if (instance == null)
            throw new IllegalArgumentException("Instance cannot be null");
        if (method == null)
            throw new IllegalArgumentException("Method cannot be null");
        try {
            return method.invoke(instance, args);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /* --------------------------------------------------------------------- */
//     @Test
//     void getMethod_nullInstance_throws() {
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.getMethod(null, "any", 0));
//         assertTrue(ex.getMessage().contains("Object instance cannot be null"));
//     }

//     @Test
//     void getMethod_nullMethodName_throws() {
//         SimpleClass obj = new SimpleClass();
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.getMethod(obj, null, 0));
//         assertTrue(ex.getMessage().contains("Method name cannot be null"));
//     }

//     @Test
//     void getMethod_negativeArgCount_throws() {
//         SampleClass obj = new SampleClass();
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.getMethod(obj, "publicTwoArgs", -1));
//         assertEquals("Argument count cannot be negative", ex.getMessage());
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void getMethod_methodDoesNotExist_throws() {
//         SimpleClass obj = new SimpleClass();
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.getMethod(obj, "missingMethod", 0));
//         assertTrue(ex.getMessage().contains("Method 'missingMethod' with 0 parameters not found"));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void getMethod_existingPublicMethod_returnsMethod() {
//         SampleClass obj = new SampleClass();
//         Method m = ReflectionUtils.getMethod(obj, "publicTwoArgs", 2);
//         assertNotNull(m);
//         assertEquals("publicTwoArgs", m.getName());
//         assertEquals(2, m.getParameterCount());
//         assertEquals(SampleClass.class, m.getDeclaringClass());
//         assertTrue(m.canAccess(obj));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void getMethod_privateMethod_isMadeAccessible() {
//         SampleClass obj = new SampleClass();
//         Method m = ReflectionUtils.getMethod(obj, "privateOneArg", 1);
//         assertNotNull(m);
//         assertEquals("privateOneArg", m.getName());
//         // After processing the utility should have called setAccessible(true)
//         assertTrue(m.canAccess(obj), "Method should be accessible after ReflectionUtils processing");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void getMethod_cachedResult_isSameInstance() {
//         SimpleClass obj = new SimpleClass();
//         // First call – populates the cache.
//         Method first = ReflectionUtils.getMethod(obj, "noArgs", 0);
//         assertNotNull(first);
//         // Second call – should retrieve the cached Method.
//         Method second = ReflectionUtils.getMethod(obj, "noArgs", 0);
//         assertNotNull(second);
//         // The two references must be identical (==) because of caching.
//         assertSame(first, second, "Method instances should be identical due to caching");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void getMethod_privateMethod_setAccessibleThrows_ignored() {
//         // Install a SecurityManager that denies suppressAccessChecks.
//         System.setSecurityManager(new SecurityManager() {
// 
//             @Override
//             public void checkPermission(Permission perm) {
//                 if (perm instanceof ReflectPermission && "suppressAccessChecks".equals(perm.getName())) {
//                     throw new SecurityException("Access denied by test SecurityManager");
//                 }
//             }
//         });
//         SampleClass obj = new SampleClass();
//         Method m = ReflectionUtils.getMethod(obj, "privateOneArg", 1);
//         assertNotNull(m);
//         assertEquals("privateOneArg", m.getName());
//         // The method may still be inaccessible because setAccessible failed.
//         // The contract is that the exception is ignored and the method is returned.
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void getMethod_inheritedMethod_isFound() {
//         SubClass obj = new SubClass();
//         Method m = ReflectionUtils.getMethod(obj, "superMethod", 0);
//         assertNotNull(m);
//         assertEquals("superMethod", m.getName());
//         assertEquals(SuperClass.class, m.getDeclaringClass());
//         assertTrue(m.canAccess(obj));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void getMethod_staticMethod_isFound() {
//         SampleClass obj = new SampleClass();
//         Method m = ReflectionUtils.getMethod(obj, "staticNoArgs", 0);
//         assertNotNull(m);
//         assertEquals("staticNoArgs", m.getName());
//         assertTrue(Modifier.isStatic(m.getModifiers()));
//         assertTrue(m.canAccess(obj));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void getMethod_primitiveParameterMethod_isFound() {
//         SampleClass obj = new SampleClass();
//         Method m = ReflectionUtils.getMethod(obj, "primitiveOneArg", 1);
//         assertNotNull(m);
//         assertEquals("primitiveOneArg", m.getName());
//         assertEquals(1, m.getParameterCount());
//         assertEquals(int.class, m.getParameterTypes()[0]);
//         assertTrue(m.canAccess(obj));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void getMethod_overloadedMethod_subclassPreferred() {
//         OverloadSub obj = new OverloadSub();
//         Method m = ReflectionUtils.getMethod(obj, "overload", 1);
//         assertNotNull(m);
//         assertEquals("overload", m.getName());
//         assertEquals(OverloadSub.class, m.getDeclaringClass(), "The overload defined in the subclass should be selected");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void getMethod_packagePrivateMethod_isMadeAccessible() {
//         SampleClass obj = new SampleClass();
//         Method m = ReflectionUtils.getMethod(obj, "packagePrivateMethod", 0);
//         assertNotNull(m);
//         assertEquals("packagePrivateMethod", m.getName());
//         // Package‑private methods are not accessible from a different package,
//         // so ReflectionUtils must call setAccessible(true).
//         assertTrue(m.canAccess(obj));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void getMethod_varArgsMethod_isFound() {
//         SampleClass obj = new SampleClass();
//         Method m = ReflectionUtils.getMethod(obj, "varArgsMethod", 1);
//         assertNotNull(m);
//         assertEquals("varArgsMethod", m.getName());
//         assertEquals(1, m.getParameterCount());
//         assertTrue(m.isVarArgs());
//         assertTrue(m.canAccess(obj));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void getMethod_cacheEviction_LRUEviction() {
//         // Create a simple LRU cache with capacity = 2.
//         final int capacity = 2;
//         LinkedHashMap<Object, Method> lruCache = new LinkedHashMap<Object, Method>(capacity, 0.75f, true) {
// 
//             @Override
//             protected boolean removeEldestEntry(Map.Entry<Object, Method> eldest) {
//                 return size() > capacity;
//             }
//         };
//         ReflectionUtils.setMethodCache(lruCache);
//         SampleClass obj = new SampleClass();
//         // Populate cache with two distinct lookups.
//         Method mA1 = ReflectionUtils.getMethod(obj, "methodA", 0);
//         Method mB1 = ReflectionUtils.getMethod(obj, "methodB", 0);
//         assertSame(mA1, lruCache.values().stream().filter(m -> m.equals(mA1)).findFirst().orElse(null));
//         assertSame(mB1, lruCache.values().stream().filter(m -> m.equals(mB1)).findFirst().orElse(null));
//         // Access methodA again to make it most‑recently used.
//         Method mA2 = ReflectionUtils.getMethod(obj, "methodA", 0);
//         assertSame(mA1, mA2);
//         // Add a third distinct method – this should evict the least‑recently used (methodB).
//         Method mC1 = ReflectionUtils.getMethod(obj, "methodC", 0);
//         assertNotNull(mC1);
//         assertTrue(lruCache.containsValue(mC1));
//         assertTrue(lruCache.containsValue(mA1));
//         assertFalse(lruCache.containsValue(mB1), "methodB should have been evicted");
//         // Request methodB again – a new Method instance must be created (not the same as the first one).
//         Method mB2 = ReflectionUtils.getMethod(obj, "methodB", 0);
//         assertNotNull(mB2);
//         assertNotSame(mB1, mB2, "Evicted entry should be recomputed, yielding a different Method instance");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void getMethod_ambiguousOverload_throwsException() {
//         AmbiguousClass obj = new AmbiguousClass();
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ReflectionUtils.getMethod(obj, "overload", 1));
//         // The exact message is implementation‑dependent; we only verify the type.
//         assertTrue(ex.getMessage().toLowerCase().contains("ambiguous") || ex.getMessage().toLowerCase().contains("cannot determine"));
//     }
}