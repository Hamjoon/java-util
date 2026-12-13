package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.lang.annotation.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Stream;

class ReflectionUtils_setMethodAnnotationCache_Test {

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
    static class MyConcurrentMap<K, V> extends ConcurrentHashMap<K, V> {
    }

    @BeforeEach
    void setupBeforeEach() {
        // Ensure a clean cache before each test.
        ReflectionUtils.setMethodAnnotationCache(new HashMap<>());
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the cache again to avoid cross‑test contamination.
        ReflectionUtils.setMethodAnnotationCache(new HashMap<>());
    }

    /**
     * Checks whether the supplied map instance is a synchronized wrapper created
     * by {@link Collections#synchronizedMap(Map)}.
     */
    private static boolean isSynchronizedWrapper(Map<?, ?> map) {
        return map != null && map.getClass().getName().contains("SynchronizedMap");
    }

//     @Test
//     void setMethodAnnotationCache_ReplacesCacheWithoutBreakingLookup() throws NoSuchMethodException {
//         // Arrange – obtain the Method instance for the annotated method.
//         Method method = ReflectionUtils.getMethod(Sample.class, "annotatedMethod");
//         // Pre‑condition: the annotation is discoverable via the public API.
//         TestAnno before = ReflectionUtils.getMethodAnnotation(method, TestAnno.class);
//         assertNotNull(before, "Annotation should be present before cache manipulation");
//         // Act – replace the internal cache with an empty map.
//         Map<Object, Annotation> emptyCache = new HashMap<>();
//         ReflectionUtils.setMethodAnnotationCache(emptyCache);
//         // Assert – the annotation is still retrievable; the cache replacement
//         // must not interfere with the fallback reflective lookup.
//         TestAnno after = ReflectionUtils.getMethodAnnotation(method, TestAnno.class);
//         assertNotNull(after, "Annotation should still be present after cache replacement");
//         assertEquals(before, after, "Returned annotation instance should be the same");
//     }

//     @Test
//     void setMethodAnnotationCache_AllowsCustomMapImplementation() throws NoSuchMethodException {
//         // Arrange – a custom map that pretends to be thread‑safe.
//         Map<Object, Annotation> customMap = new java.util.concurrent.ConcurrentHashMap<>();
//         // Act – set the custom map as the cache.
//         ReflectionUtils.setMethodAnnotationCache(customMap);
//         // Verify that normal operation still works.
//         Method method = ReflectionUtils.getMethod(Sample.class, "annotatedMethod");
//         TestAnno anno = ReflectionUtils.getMethodAnnotation(method, TestAnno.class);
//         assertNotNull(anno, "Annotation lookup must succeed after installing a custom cache");
//     }

    @Test
    void setMethodAnnotationCache_NullMapThrowsNpe() {
        // The implementation uses ensureThreadSafe which expects a non‑null argument.
        // Verify that a clear NPE is thrown rather than an obscure error.
        assertThrows(NullPointerException.class, () -> ReflectionUtils.setMethodAnnotationCache(null));
    }

    /**
     * Retrieves the current internal cache map via reflection.
     *
     * @return the map stored inside {@code METHOD_ANNOTATION_CACHE}
     * @throws Exception if reflection fails
     */
    @SuppressWarnings("unchecked")
    private static Map<Object, Annotation> getInternalCache() throws Exception {
        Field field = ReflectionUtils.class.getDeclaredField("METHOD_ANNOTATION_CACHE");
        field.setAccessible(true);
        AtomicReference<Map<?, ?>> ref = (AtomicReference<Map<?, ?>>) field.get(null);
        return (Map<Object, Annotation>) ref.get();
    }

    @Test
    void setMethodAnnotationCache_ConcurrentHashMap_isStoredAsIs() throws Exception {
        Map<Object, Annotation> concurrent = new ConcurrentHashMap<>();
        ReflectionUtils.setMethodAnnotationCache(concurrent);
        Map<Object, Annotation> internal = getInternalCache();
        assertSame(concurrent, internal, "ConcurrentHashMap should be stored unchanged (no wrapping)");
    }

    @Test
    void setMethodAnnotationCache_HashMap_isWrappedWithSynchronizedMap() throws Exception {
        Map<Object, Annotation> plain = new HashMap<>();
        ReflectionUtils.setMethodAnnotationCache(plain);
        Map<Object, Annotation> internal = getInternalCache();
        assertNotSame(plain, internal, "Plain HashMap must be wrapped – the stored map should be a different instance");
        assertTrue(isSynchronizedWrapper(internal), "The wrapper should be a Collections$SynchronizedMap");
    }

    @Test
    void setMethodAnnotationCache_NullMap_throwsNPE() {
        assertThrows(NullPointerException.class, () -> ReflectionUtils.setMethodAnnotationCache(null), "Passing null must result in NullPointerException");
    }

    @Test
    void setMethodAnnotationCache_ReplacePreviousCache_correctlySwaps() throws Exception {
        // First set a plain HashMap (will be wrapped)
        Map<Object, Annotation> first = new HashMap<>();
        ReflectionUtils.setMethodAnnotationCache(first);
        Map<Object, Annotation> afterFirst = getInternalCache();
        assertTrue(isSynchronizedWrapper(afterFirst), "First cache should be a synchronized wrapper");
        // Then set a ConcurrentHashMap – should replace the previous wrapper
        Map<Object, Annotation> second = new ConcurrentHashMap<>();
        ReflectionUtils.setMethodAnnotationCache(second);
        Map<Object, Annotation> afterSecond = getInternalCache();
        assertSame(second, afterSecond, "Second cache (ConcurrentHashMap) must replace the previous map");
    }

    @Test
    void setMethodAnnotationCache_AlreadySynchronizedMap_isStoredAsIs() throws Exception {
        Map<Object, Annotation> sync = Collections.synchronizedMap(new HashMap<>());
        ReflectionUtils.setMethodAnnotationCache(sync);
        Map<Object, Annotation> internal = getInternalCache();
        assertSame(sync, internal, "A map that is already a synchronized wrapper must be stored unchanged");
    }

    @Test
    void setMethodAnnotationCache_EmptyMap_isWrapped() throws Exception {
        Map<Object, Annotation> empty = Collections.emptyMap();
        ReflectionUtils.setMethodAnnotationCache(empty);
        Map<Object, Annotation> internal = getInternalCache();
        assertNotSame(empty, internal, "EmptyMap is immutable – it must be wrapped with a synchronized map");
        assertTrue(isSynchronizedWrapper(internal), "Resulting map should be a Collections$SynchronizedMap");
    }

    @Test
    void setMethodAnnotationCache_UnmodifiableMap_isWrapped() throws Exception {
        Map<Object, Annotation> unmod = Collections.unmodifiableMap(new HashMap<>());
        ReflectionUtils.setMethodAnnotationCache(unmod);
        Map<Object, Annotation> internal = getInternalCache();
        assertNotSame(unmod, internal, "UnmodifiableMap must be wrapped – stored instance should differ");
        assertTrue(isSynchronizedWrapper(internal), "Wrapped map should be a Collections$SynchronizedMap");
    }

    @Test
    void setMethodAnnotationCache_IdempotentSameInstance_noReplacement() throws Exception {
        Map<Object, Annotation> concurrent = new ConcurrentHashMap<>();
        ReflectionUtils.setMethodAnnotationCache(concurrent);
        Map<Object, Annotation> afterFirst = getInternalCache();
        // Call again with the exact same instance
        ReflectionUtils.setMethodAnnotationCache(concurrent);
        Map<Object, Annotation> afterSecond = getInternalCache();
        assertSame(afterFirst, afterSecond, "Calling setMethodAnnotationCache twice with the same instance must not create a new reference");
    }

    @Test
    void setMethodAnnotationCache_ThreadSafeSubclass_isStoredAsIs() throws Exception {
        MyConcurrentMap<Object, Annotation> custom = new MyConcurrentMap<>();
        ReflectionUtils.setMethodAnnotationCache(custom);
        Map<Object, Annotation> internal = getInternalCache();
        assertSame(custom, internal, "A subclass of ConcurrentHashMap should be recognised as thread‑safe and stored unchanged");
    }

//     @Test
//     void annotationLookupWorksRegardlessOfCacheImplementation() throws NoSuchMethodException {
//         Method method = ReflectionUtils.getMethod(Sample.class, "annotatedMethod");
//         // Pre‑condition: annotation is present
//         TestAnno before = ReflectionUtils.getMethodAnnotation(method, TestAnno.class);
//         assertNotNull(before, "Annotation must be present before cache manipulation");
//         // Replace cache with a plain HashMap (will be wrapped)
//         ReflectionUtils.setMethodAnnotationCache(new HashMap<>());
//         // Lookup again – should succeed and return the same annotation instance
//         TestAnno after = ReflectionUtils.getMethodAnnotation(method, TestAnno.class);
//         assertNotNull(after, "Annotation must still be present after cache replacement");
//         assertEquals(before, after, "Returned annotation instance should be identical");
//     }
}