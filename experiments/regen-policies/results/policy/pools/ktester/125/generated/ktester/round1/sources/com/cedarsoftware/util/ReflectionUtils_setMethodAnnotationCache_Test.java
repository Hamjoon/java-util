package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.annotation.*;
import java.lang.reflect.Method;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class ReflectionUtils_setMethodAnnotationCache_Test {

    private Method annotatedMethod;

    /**
     * Class containing a method annotated with {@link TestAnno}.
     */
    private static class Sample {

//         @TestAnno
//         void annotatedMethod() {
//         }
    }

    @FunctionalInterface
    private interface CacheVerifier {

        void verify(Map<?, ?> cache) throws Exception;
    }

    @BeforeEach
    void setupBeforeEach() throws NoSuchMethodException {
        // Resolve the method that carries the test annotation once per test.
        annotatedMethod = Sample.class.getDeclaredMethod("annotatedMethod");
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore the original cache (the default LRUCache) so tests do not interfere.
        Field cacheField = ReflectionUtils.class.getDeclaredField("METHOD_ANNOTATION_CACHE");
        cacheField.setAccessible(true);
        // The default cache size is stored in a private static field CACHE_SIZE.
        Field sizeField = ReflectionUtils.class.getDeclaredField("CACHE_SIZE");
        sizeField.setAccessible(true);
        int defaultSize = (int) sizeField.get(null);
        // Replace the field with a fresh LRUCache of the default size.
        cacheField.set(null, new LRUCache<>(defaultSize));
    }

    /**
     * Retrieves the current value of the private static cache field via reflection.
     */
    private static Map<?, ?> getInternalCache() throws Exception {
        Field f = ReflectionUtils.class.getDeclaredField("METHOD_ANNOTATION_CACHE");
        f.setAccessible(true);
        //noinspection unchecked
        return (Map<?, ?>) f.get(null);
    }

    /**
     * Supplies the three “Cache Replacement Tests” cases.
     */
    private static Stream<Arguments> cacheReplacementProvider() {
        // 1) plain HashMap
        Map<Object, Annotation> hashMap = new HashMap<>();
        // 2) singleton map with a custom Override annotation instance
        Annotation overrideAnno = new Override() {

            @Override
            public Class<? extends Annotation> annotationType() {
                return Override.class;
            }
        };
        Map<Object, Annotation> singleton = Collections.singletonMap(new Object(), overrideAnno);
        // 3) custom LRUCache instance (size 10)
        LRUCache<Object, Annotation> lruCache = new LRUCache<>(10);
        return Stream.of(Arguments.of("HashMap instance", hashMap, (CacheVerifier) cache -> {
            Assertions.assertSame(hashMap, cache, "The internal cache should be the exact HashMap supplied");
        }), Arguments.of("Singleton map with Override annotation", singleton, (CacheVerifier) cache -> {
            Assertions.assertEquals(1, cache.size(), "Cache should contain exactly one entry");
            Map.Entry<?, ?> entry = cache.entrySet().iterator().next();
            Assertions.assertEquals(singleton.keySet().iterator().next(), entry.getKey(), "Key stored in cache must match the supplied key");
            Assertions.assertEquals(overrideAnno, entry.getValue(), "Value stored in cache must be the supplied annotation instance");
        }), Arguments.of("Custom LRUCache instance", lruCache, (CacheVerifier) cache -> {
            Assertions.assertSame(lruCache, cache, "The internal cache should be the exact LRUCache supplied");
        }));
    }

    /**
     * Verify that providing an empty cache does not interfere with the normal
     * annotation lookup logic. After swapping the cache we still expect
     * {@link ReflectionUtils#getMethodAnnotation(Method, Class)} to return
     * the real annotation present on the method.
     */
//     @Test
//     void testSetMethodAnnotationCacheWithEmptyMap() {
//         // Replace the internal cache with an empty map.
//         Map<Object, Annotation> emptyCache = Collections.emptyMap();
//         ReflectionUtils.setMethodAnnotationCache(emptyCache);
//         // The utility should still be able to locate the annotation via reflection.
//         TestAnno anno = ReflectionUtils.getMethodAnnotation(annotatedMethod, TestAnno.class);
//         Assertions.assertNotNull(anno, "Annotation should be found even after setting an empty cache");
//     }

    /**
     * Verify that the cache can be replaced multiple times without throwing
     * exceptions and that the utility continues to work after each replacement.
     */
//     @Test
//     void testSetMethodAnnotationCacheMultipleReplacements() {
//         // First replacement with a mutable map (initially empty).
//         Map<Object, Annotation> firstCache = new HashMap<>();
//         ReflectionUtils.setMethodAnnotationCache(firstCache);
//         // Second replacement with another mutable map.
//         Map<Object, Annotation> secondCache = new HashMap<>();
//         ReflectionUtils.setMethodAnnotationCache(secondCache);
//         // After the second replacement the annotation lookup must still succeed.
//         TestAnno anno = ReflectionUtils.getMethodAnnotation(annotatedMethod, TestAnno.class);
//         Assertions.assertNotNull(anno, "Annotation should still be found after multiple cache replacements");
//     }

    @ParameterizedTest(name = "{0}")
    @MethodSource("cacheReplacementProvider")
    void testCacheReplacements(String description, Map<Object, Annotation> suppliedCache, CacheVerifier verifier) throws Exception {
        // Act – replace the cache
        ReflectionUtils.setMethodAnnotationCache(suppliedCache);
        // Assert – verify the internal field matches expectations
        Map<?, ?> internal = getInternalCache();
        verifier.verify(internal);
    }

    @Test
    void testSetMethodAnnotationCacheWithNull() throws Exception {
        // Act – set the cache to null
        ReflectionUtils.setMethodAnnotationCache(null);
        // Assert – internal field should be null
        Map<?, ?> internal = getInternalCache();
        Assertions.assertNull(internal, "Internal METHOD_ANNOTATION_CACHE should become null when null is supplied");
    }

    @Test
    void testSetMethodAnnotationCacheWithInvalidType() throws Exception {
        // Prepare a non‑Map object and cast it to raw Map to bypass compile‑time checks.
        @SuppressWarnings("unchecked")
        Map<Object, Annotation> bogus = (Map) new ArrayList<>();
        // Act – the method must not throw
        Assertions.assertDoesNotThrow(() -> ReflectionUtils.setMethodAnnotationCache(bogus), "setMethodAnnotationCache should accept any object that can be cast to Map without throwing");
        // Verify that the internal field now references the same ArrayList instance.
        Map<?, ?> internal = getInternalCache();
        Assertions.assertSame(bogus, internal, "Internal cache should reference the exact object that was supplied, even if it is not a proper Map");
    }

    @Test
    void testSetMethodAnnotationCacheWithExplicitEmptyHashMap() throws Exception {
        Map<Object, Annotation> emptyHashMap = new HashMap<>();
        // Act
        ReflectionUtils.setMethodAnnotationCache(emptyHashMap);
        // Assert – the internal cache must be the same instance
        Map<?, ?> internal = getInternalCache();
        Assertions.assertSame(emptyHashMap, internal, "Internal cache should be the exact empty HashMap instance supplied");
    }
}