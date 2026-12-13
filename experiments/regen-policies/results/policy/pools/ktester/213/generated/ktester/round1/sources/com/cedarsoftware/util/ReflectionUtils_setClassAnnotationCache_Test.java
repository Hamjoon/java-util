package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.annotation.*;
import java.lang.reflect.*;
import java.util.*;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicReference;

@ExtendWith(MockitoExtension.class)
class ReflectionUtils_setClassAnnotationCache_Test {

//     @TestAnno
    private static class AnnotatedClass {
    }

    /**
     * Ensure that each test starts with a clean (empty) cache so that the
     * outcome of one test does not affect another.
     */
    @BeforeEach
    void setupBeforeEach() {
        // Reset the internal cache to an empty map before each test.
        // The cache is thread‑safe, so a plain HashMap is acceptable here;
        // {@code setClassAnnotationCache} will wrap it as needed.
        ReflectionUtils.setClassAnnotationCache(new HashMap<>());
    }

    /**
     * Creates a proxy instance of {@link DummyAnno} with the supplied {@code value}.
     */
//     private static Annotation dummyAnnotation(String value) {
//         InvocationHandler handler = (proxy, method, args) -> {
//             if ("annotationType".equals(method.getName())) {
//                 return DummyAnno.class;
//             }
//             if ("value".equals(method.getName())) {
//                 return value;
//             }
//             return method.getDefaultValue();
//         };
//         return (Annotation) Proxy.newProxyInstance(DummyAnno.class.getClassLoader(), new Class[] { DummyAnno.class }, handler);
//     }

    /**
     * Retrieves the current internal cache (the map wrapped by the atomic reference)
     * via reflection.
     */
    @SuppressWarnings("unchecked")
    private static Map<Object, Annotation> getInternalCache() {
        try {
            Field field = ReflectionUtils.class.getDeclaredField("CLASS_ANNOTATION_CACHE");
            field.setAccessible(true);
            AtomicReference<Map<? super Object, Annotation>> ref = (AtomicReference<Map<? super Object, Annotation>>) field.get(null);
            return (Map<Object, Annotation>) ref.get();
        } catch (Exception e) {
            throw new AssertionError("Unable to access internal cache", e);
        }
    }

//     @Test
//     void setClassAnnotationCacheAcceptsEmptyMap() {
//         Map<Object, Annotation> empty = new HashMap<>();
//         Assertions.assertDoesNotThrow(() -> ReflectionUtils.setClassAnnotationCache(empty));
//         // After resetting the cache, a normal lookup should still succeed.
//         TestAnno anno = ReflectionUtils.getClassAnnotation(AnnotatedClass.class, TestAnno.class);
//         Assertions.assertNotNull(anno, "Annotation should be found after resetting cache with an empty map");
//     }

//     @Test
//     void setClassAnnotationCacheAcceptsPrePopulatedMap() {
//         // Prepare a map that already contains an entry for a different class.
//         // The concrete key type used by ReflectionUtils is internal, but the
//         // map can hold any objects; the utility will simply ignore entries it
//         // does not recognise.  The purpose of this test is to ensure that
//         // passing a non‑empty map does not cause failures.
//         Map<Object, Annotation> prePopulated = new HashMap<>();
//         prePopulated.put("dummyKey", new Annotation() {
// 
//             @Override
//             public Class<? extends Annotation> annotationType() {
//                 // any annotation type works
//                 return Override.class;
//             }
//         });
//         Assertions.assertDoesNotThrow(() -> ReflectionUtils.setClassAnnotationCache(prePopulated));
//         // Verify normal operation still works.
//         TestAnno anno = ReflectionUtils.getClassAnnotation(AnnotatedClass.class, TestAnno.class);
//         Assertions.assertNotNull(anno, "Annotation should still be retrievable after setting a pre‑populated map");
//     }

//     @Test
//     void setClassAnnotationCacheCanBeCalledMultipleTimes() {
//         // First cache reset.
//         ReflectionUtils.setClassAnnotationCache(new HashMap<>());
//         // Second cache reset with a different map instance.
//         Map<Object, Annotation> another = new HashMap<>();
//         ReflectionUtils.setClassAnnotationCache(another);
//         // Third reset with an empty map again.
//         ReflectionUtils.setClassAnnotationCache(new HashMap<>());
//         // The public API must still behave correctly.
//         TestAnno anno = ReflectionUtils.getClassAnnotation(AnnotatedClass.class, TestAnno.class);
//         Assertions.assertNotNull(anno, "Annotation should be available after multiple cache swaps");
//     }

    @Test
    void setClassAnnotationCacheRejectsNullArgument() {
        // The contract of the method does not allow a null map; a
        // NullPointerException is expected.
        Assertions.assertThrows(NullPointerException.class, () -> ReflectionUtils.setClassAnnotationCache(null), "Passing null should result in NPE");
    }

    @Test
    void validCacheReplacement_hashMapIsWrapped() {
        Map<Object, Annotation> hashMap = new HashMap<>();
        ReflectionUtils.setClassAnnotationCache(hashMap);
        Map<Object, Annotation> internal = getInternalCache();
        // The internal map must be a thread‑safe implementation (ConcurrentMap)
        Assertions.assertTrue(internal instanceof ConcurrentMap, "HashMap should be converted to a ConcurrentMap");
        // It should be empty because the supplied map was empty.
        Assertions.assertTrue(internal.isEmpty(), "Internal cache should be empty");
    }

    @Test
    void validCacheReplacement_unmodifiableMapIsReplaced() {
        Map<Object, Annotation> unmodifiable = Collections.unmodifiableMap(new HashMap<>());
        ReflectionUtils.setClassAnnotationCache(unmodifiable);
        Map<Object, Annotation> internal = getInternalCache();
        Assertions.assertTrue(internal instanceof ConcurrentMap, "Unmodifiable map should be replaced by a true concurrent map");
        Assertions.assertNotSame(unmodifiable, internal, "Internal cache must not be the same instance as the supplied unmodifiable map");
        Assertions.assertTrue(internal.isEmpty(), "Internal cache should be empty");
    }

//     @Test
//     void validCacheReplacement_concurrentHashMapIsKept() {
//         ConcurrentHashMap<Object, Annotation> concurrent = new ConcurrentHashMap<>();
//         ReflectionUtils.setClassAnnotationCache(concurrent);
//         Map<Object, Annotation> internal = getInternalCache();
//         Assertions.assertSame(concurrent, internal, "When a ConcurrentHashMap is supplied it should be kept as‑is");
//     }

    @Test
    void cacheContentPreservation_prePopulatedMap() {
        Map<Object, Annotation> source = Map.of("key1", dummyAnnotation("A"), "key2", dummyAnnotation("B"));
        ReflectionUtils.setClassAnnotationCache(source);
        Map<Object, Annotation> internal = getInternalCache();
        Assertions.assertEquals(2, internal.size(), "Internal cache should contain two entries");
        Assertions.assertEquals(source.get("key1"), internal.get("key1"));
        Assertions.assertEquals(source.get("key2"), internal.get("key2"));
    }

    @Test
    void threadSafetyVerification_hashMapConverted() {
        Map<Object, Annotation> hashMap = new HashMap<>();
        ReflectionUtils.setClassAnnotationCache(hashMap);
        Map<Object, Annotation> internal = getInternalCache();
        Assertions.assertTrue(internal instanceof ConcurrentMap, "Internal cache must implement ConcurrentMap after wrapping a HashMap");
    }

    @Test
    void synchronizedMapConversion_isReplacedByConcurrentMap() {
        Map<Object, Annotation> syncMap = Collections.synchronizedMap(new HashMap<>());
        ReflectionUtils.setClassAnnotationCache(syncMap);
        Map<Object, Annotation> internal = getInternalCache();
        Assertions.assertTrue(internal instanceof ConcurrentMap, "Synchronized map should be replaced by a true ConcurrentMap");
        Assertions.assertNotSame(syncMap, internal, "Internal cache must not be the same instance as the supplied synchronized map");
    }

    @Test
    void originalMapMutationIsolation_hashMap() {
        Map<Object, Annotation> original = new HashMap<>();
        original.put("key", dummyAnnotation("X"));
        ReflectionUtils.setClassAnnotationCache(original);
        // Mutate the original map after the swap.
        original.put("key2", dummyAnnotation("Y"));
        Map<Object, Annotation> internal = getInternalCache();
        Assertions.assertEquals(1, internal.size(), "Internal cache should not reflect later mutations of the original map");
        Assertions.assertTrue(internal.containsKey("key"));
        Assertions.assertFalse(internal.containsKey("key2"));
    }

    @Test
    void lruCacheHandling_preservesEntriesAndIsConcurrent() {
        // LRUCache is part of the library; it implements Map.
        LRUCache<Object, Annotation> lru = new LRUCache<>(10);
        lru.put("a", dummyAnnotation("A"));
        lru.put("b", dummyAnnotation("B"));
        ReflectionUtils.setClassAnnotationCache(lru);
        Map<Object, Annotation> internal = getInternalCache();
        Assertions.assertTrue(internal instanceof ConcurrentMap, "Internal cache derived from LRUCache should be a ConcurrentMap");
        Assertions.assertEquals(2, internal.size());
        Assertions.assertEquals(lru.get("a"), internal.get("a"));
        Assertions.assertEquals(lru.get("b"), internal.get("b"));
    }

//     @Test
//     void repeatedCacheReplacement_firstThenSecond() {
//         // First replacement with an immutable map.
//         Map<Object, Annotation> first = Map.of("first", dummyAnnotation("1"));
//         ReflectionUtils.setClassAnnotationCache(first);
//         Map<Object, Annotation> afterFirst = getInternalCache();
//         Assertions.assertEquals(1, afterFirst.size());
//         Assertions.assertEquals(first.get("first"), afterFirst.get("first"));
//         // Second replacement with a concurrent map containing a different entry.
//         ConcurrentHashMap<Object, Annotation> second = new ConcurrentHashMap<>();
//         second.put("second", dummyAnnotation("2"));
//         ReflectionUtils.setClassAnnotationCache(second);
//         Map<Object, Annotation> afterSecond = getInternalCache();
//         Assertions.assertEquals(1, afterSecond.size());
//         Assertions.assertNull(afterSecond.get("first"), "Previous entry must be removed");
//         Assertions.assertEquals(second.get("second"), afterSecond.get("second"));
//     }

    @Test
    void mapWithNullEntries_isPreserved() {
        Map<Object, Annotation> mapWithNulls = new HashMap<>();
        mapWithNulls.put(null, dummyAnnotation("nullKey"));
        mapWithNulls.put("nullValue", null);
        ReflectionUtils.setClassAnnotationCache(mapWithNulls);
        Map<Object, Annotation> internal = getInternalCache();
        Assertions.assertEquals(2, internal.size(), "Both entries (null key and null value) should be present");
        Assertions.assertTrue(internal.containsKey(null));
        Assertions.assertEquals(dummyAnnotation("nullKey"), internal.get(null));
        Assertions.assertTrue(internal.containsKey("nullValue"));
        Assertions.assertNull(internal.get("nullValue"));
    }
}