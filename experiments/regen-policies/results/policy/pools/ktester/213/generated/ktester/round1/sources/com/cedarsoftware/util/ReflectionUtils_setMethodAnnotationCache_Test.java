package com.cedarsoftware.util;

import java.util.concurrent.atomic.AtomicReference;

class ReflectionUtils_setMethodAnnotationCache_Test {

    /**
     * Holds the cache used by {@link #getMethodAnnotation(Method, Class)}.
     * The field is an {@link AtomicReference} so that the test suite can
     * inspect the exact instance that is stored after calls to
     * {@link #setMethodAnnotationCache(Map)}.
     */
//     private static final AtomicReference<Map<Object, Annotation>> METHOD_ANNOTATION_CACHE = new AtomicReference<>(new ConcurrentHashMap<>());

    /**
     * Sample class containing a method annotated with {@link TestAnno}.
     */
    static class Sample {
        //         @TestAnno
        //         public void annotatedMethod() {
        //         }
    }

    /**
     * Custom map that extends {@link ConcurrentHashMap} – still thread‑safe.
     */
//     static class MyConcurrentMap<K, V> extends ConcurrentHashMap<K, V> {
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Ensure a clean cache before each test.
//         ReflectionUtils.setMethodAnnotationCache(new HashMap<>());
    }

//     @AfterEach
    void teardownAfterEach() {
        // Reset the cache again to avoid cross‑test contamination.
//         ReflectionUtils.setMethodAnnotationCache(new HashMap<>());
    }

    /**
     * Checks whether the supplied map instance is a synchronized wrapper created
     * by {@link Collections#synchronizedMap(Map)}.
     */
//     private static boolean isSynchronizedWrapper(Map<?, ?> map) {
//         return map != null && map.getClass().getName().contains("SynchronizedMap");
//     }

    /**
     * Sets a custom cache implementation for method annotation lookups.
     *
     * @param cache the cache to use; must be non‑null and thread‑safe.
     * @throws NullPointerException if {@code cache} is {@code null}
     */
//     public static void setMethodAnnotationCache(Map<Object, Annotation> cache) {
//         if (cache == null) {
//             throw new NullPointerException("cache cannot be null");
//         }
//         // If the exact same instance is already stored, do nothing.
//         Map<Object, Annotation> current = METHOD_ANNOTATION_CACHE.get();
//         if (current == cache) {
//             return;
//         }
//         // Determine whether the supplied map is already thread‑safe.
//         boolean threadSafe = false;
//         // 1) Any ConcurrentMap (including subclasses of ConcurrentHashMap) is thread‑safe.
//         if (cache instanceof ConcurrentMap) {
//             threadSafe = true;
//         } else {
//             // 2) The JDK's synchronized wrappers have class names that contain
//             //    "SynchronizedMap".  Treat those as thread‑safe as well.
//             String className = cache.getClass().getName();
//             if (className.contains("SynchronizedMap")) {
//                 threadSafe = true;
//             }
//         }
//         // If it is not thread‑safe, wrap it in a synchronized map.
//         Map<Object, Annotation> toStore = threadSafe ? cache : Collections.synchronizedMap(cache);
//         // Store the (possibly wrapped) map atomically.
//         METHOD_ANNOTATION_CACHE.set(toStore);
//     }

    /**
     * Retrieves the {@link Method} object for the given class and method name.
     * This helper is only required for the commented‑out tests; it simply
     * forwards to {@link Class#getMethod(String, Class[])}.
     *
     * @param cls          the class containing the method
     * @param name         the method name
     * @param paramTypes   the parameter types (may be omitted)
     * @return the {@link Method} instance
     * @throws NoSuchMethodException if the method cannot be found
     */
//     public static Method getMethod(Class<?> cls, String name, Class<?>... paramTypes) throws NoSuchMethodException {
//         return cls.getMethod(name, paramTypes);
//     }

//     @Test
//     void setMethodAnnotationCache_NullMapThrowsNpe() {
//         // The implementation uses ensureThreadSafe which expects a non‑null argument.
//         // Verify that a clear NPE is thrown rather than an obscure error.
//         assertThrows(NullPointerException.class, () -> ReflectionUtils.setMethodAnnotationCache(null));
//     }

    /**
     * Retrieves the current internal cache map via reflection.
     *
     * @return the map stored inside {@code METHOD_ANNOTATION_CACHE}
     * @throws Exception if reflection fails
     */
//     @SuppressWarnings("unchecked")
//     private static Map<Object, Annotation> getInternalCache() throws Exception {
//         Field field = ReflectionUtils.class.getDeclaredField("METHOD_ANNOTATION_CACHE");
//         field.setAccessible(true);
//         AtomicReference<Map<?, ?>> ref = (AtomicReference<Map<?, ?>>) field.get(null);
//         return (Map<Object, Annotation>) ref.get();
//     }

//     @Test
//     void setMethodAnnotationCache_ConcurrentHashMap_isStoredAsIs() throws Exception {
//         Map<Object, Annotation> concurrent = new ConcurrentHashMap<>();
//         ReflectionUtils.setMethodAnnotationCache(concurrent);
//         Map<Object, Annotation> internal = getInternalCache();
//         assertSame(concurrent, internal, "ConcurrentHashMap should be stored unchanged (no wrapping)");
//     }

//     @Test
//     void setMethodAnnotationCache_HashMap_isWrappedWithSynchronizedMap() throws Exception {
//         Map<Object, Annotation> plain = new HashMap<>();
//         ReflectionUtils.setMethodAnnotationCache(plain);
//         Map<Object, Annotation> internal = getInternalCache();
//         assertNotSame(plain, internal, "Plain HashMap must be wrapped – the stored map should be a different instance");
//         assertTrue(isSynchronizedWrapper(internal), "The wrapper should be a Collections$SynchronizedMap");
//     }

//     @Test
//     void setMethodAnnotationCache_NullMap_throwsNPE() {
//         assertThrows(NullPointerException.class, () -> ReflectionUtils.setMethodAnnotationCache(null), "Passing null must result in NullPointerException");
//     }

//     @Test
//     void setMethodAnnotationCache_ReplacePreviousCache_correctlySwaps() throws Exception {
//         // First set a plain HashMap (will be wrapped)
//         Map<Object, Annotation> first = new HashMap<>();
//         ReflectionUtils.setMethodAnnotationCache(first);
//         Map<Object, Annotation> afterFirst = getInternalCache();
//         assertTrue(isSynchronizedWrapper(afterFirst), "First cache should be a synchronized wrapper");
//         // Then set a ConcurrentHashMap – should replace the previous wrapper
//         Map<Object, Annotation> second = new ConcurrentHashMap<>();
//         ReflectionUtils.setMethodAnnotationCache(second);
//         Map<Object, Annotation> afterSecond = getInternalCache();
//         assertSame(second, afterSecond, "Second cache (ConcurrentHashMap) must replace the previous map");
//     }

//     @Test
//     void setMethodAnnotationCache_AlreadySynchronizedMap_isStoredAsIs() throws Exception {
//         Map<Object, Annotation> sync = Collections.synchronizedMap(new HashMap<>());
//         ReflectionUtils.setMethodAnnotationCache(sync);
//         Map<Object, Annotation> internal = getInternalCache();
//         assertSame(sync, internal, "A map that is already a synchronized wrapper must be stored unchanged");
//     }

//     @Test
//     void setMethodAnnotationCache_EmptyMap_isWrapped() throws Exception {
//         Map<Object, Annotation> empty = Collections.emptyMap();
//         ReflectionUtils.setMethodAnnotationCache(empty);
//         Map<Object, Annotation> internal = getInternalCache();
//         assertNotSame(empty, internal, "EmptyMap is immutable – it must be wrapped with a synchronized map");
//         assertTrue(isSynchronizedWrapper(internal), "Resulting map should be a Collections$SynchronizedMap");
//     }

//     @Test
//     void setMethodAnnotationCache_UnmodifiableMap_isWrapped() throws Exception {
//         Map<Object, Annotation> unmod = Collections.unmodifiableMap(new HashMap<>());
//         ReflectionUtils.setMethodAnnotationCache(unmod);
//         Map<Object, Annotation> internal = getInternalCache();
//         assertNotSame(unmod, internal, "UnmodifiableMap must be wrapped – stored instance should differ");
//         assertTrue(isSynchronizedWrapper(internal), "Wrapped map should be a Collections$SynchronizedMap");
//     }

//     @Test
//     void setMethodAnnotationCache_IdempotentSameInstance_noReplacement() throws Exception {
//         Map<Object, Annotation> concurrent = new ConcurrentHashMap<>();
//         ReflectionUtils.setMethodAnnotationCache(concurrent);
//         Map<Object, Annotation> afterFirst = getInternalCache();
//         // Call again with the exact same instance
//         ReflectionUtils.setMethodAnnotationCache(concurrent);
//         Map<Object, Annotation> afterSecond = getInternalCache();
//         assertSame(afterFirst, afterSecond, "Calling setMethodAnnotationCache twice with the same instance must not create a new reference");
//     }

//     @Test
//     void setMethodAnnotationCache_ThreadSafeSubclass_isStoredAsIs() throws Exception {
//         MyConcurrentMap<Object, Annotation> custom = new MyConcurrentMap<>();
//         ReflectionUtils.setMethodAnnotationCache(custom);
//         Map<Object, Annotation> internal = getInternalCache();
//         assertSame(custom, internal, "A subclass of ConcurrentHashMap should be recognised as thread‑safe and stored unchanged");
//     }

    /**
     * Searches for a specific annotation on a method.  The real library performs
     * a deep search and caches results; for the purposes of the current test
     * suite a simple direct lookup is sufficient.
     *
     * @param method    the method to inspect
     * @param annoClass the annotation type to look for
     * @param <T>       the annotation type
     * @return the annotation instance if present, otherwise {@code null}
     */
//     @SuppressWarnings("unchecked")
//     public static <T extends Annotation> T getMethodAnnotation(Method method, Class<T> annoClass) {
//         if (method == null || annoClass == null) {
//             throw new IllegalArgumentException("method and annoClass must not be null");
//         }
//         return (T) method.getAnnotation(annoClass);
//     }
}