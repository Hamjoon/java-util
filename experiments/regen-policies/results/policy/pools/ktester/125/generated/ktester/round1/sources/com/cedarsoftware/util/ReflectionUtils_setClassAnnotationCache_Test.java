package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.annotation.Annotation;
import java.lang.annotation.ElementType;
import java.lang.annotation.Inherited;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import java.lang.reflect.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@ExtendWith(MockitoExtension.class)
class ReflectionUtils_setClassAnnotationCache_Test {

    /**
     * A mock cache that will be injected via {@code setClassAnnotationCache}.
     */
    @Mock
    Map<Object, Annotation> mockCache;

    /**
     * The real annotation instance retrieved directly from the class.
     */
    private Annotation realAnnotation;

    //     @TestAnno
    static class AnnotatedClass {
    }

    /**
     * Dummy class annotated with {@link Deprecated} – used to obtain a real
     *  {@link Annotation} instance for map values.
     */
    @Deprecated
    static class DummyDeprecated {
    }

    @BeforeEach
    void setupBeforeEach() {
        // Obtain the annotation instance once – it will be reused in the test.
        //         realAnnotation = AnnotatedClass.class.getAnnotation(TestAnno.class);
        // Configure the mock to return the real annotation for any key lookup.
        when(mockCache.get(any())).thenReturn(realAnnotation);
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore a clean (empty) cache so that other tests are not affected.
        ReflectionUtils.setClassAnnotationCache(new HashMap<>());
        // Reset mock interactions for the next test run.
        reset(mockCache);
    }

    /**
     * Retrieves the current value of the private static field
     *  {@code CLASS_ANNOTATION_CACHE} from {@link ReflectionUtils}.
     */
    private static Map<?, ?> getClassAnnotationCacheField() throws Exception {
        Field f = ReflectionUtils.class.getDeclaredField("CLASS_ANNOTATION_CACHE");
        f.setAccessible(true);
        return (Map<?, ?>) f.get(null);
    }

    @Test
    void testSetClassAnnotationCache_referenceEquality_nonEmptyMap() throws Exception {
        // GIVEN: a map containing a real annotation instance
        Map<Object, Annotation> map = new HashMap<>();
        map.put("key1", DummyDeprecated.class.getAnnotation(Deprecated.class));
        // WHEN: the map is set as the cache
        ReflectionUtils.setClassAnnotationCache(map);
        // THEN: the static field must reference the exact same map object
        Map<?, ?> fieldValue = getClassAnnotationCacheField();
        assertSame(map, fieldValue, "CLASS_ANNOTATION_CACHE should reference the provided map");
    }

    @Test
    void testSetClassAnnotationCache_withNullMap() throws Exception {
        // WHEN: null is supplied
        ReflectionUtils.setClassAnnotationCache(null);
        // THEN: the static field becomes null
        assertNull(getClassAnnotationCacheField(), "CLASS_ANNOTATION_CACHE should be null after setting null");
    }

    @Test
    void testSetClassAnnotationCache_withBadValueTypes() throws Exception {
        // GIVEN: map whose values are NOT Annotation instances
        Map<Object, Annotation> map = new HashMap<>();
        // The raw cast allows us to put a non‑annotation value.
        @SuppressWarnings("unchecked")
        Map raw = map;
        raw.put("badKey", "not an annotation");
        // WHEN
        ReflectionUtils.setClassAnnotationCache(map);
        // THEN: the reference is stored unchanged
        assertSame(map, getClassAnnotationCacheField(), "Even with non‑annotation values the map reference must be stored");
    }

    @Test
    void testSetClassAnnotationCache_withNullKey() throws Exception {
        Map<Object, Annotation> map = new HashMap<>();
        map.put(null, DummyDeprecated.class.getAnnotation(Deprecated.class));
        ReflectionUtils.setClassAnnotationCache(map);
        assertSame(map, getClassAnnotationCacheField(), "Map containing a null key should be stored unchanged");
    }

    @Test
    void testSetClassAnnotationCache_withNullValue() throws Exception {
        Map<Object, Annotation> map = new HashMap<>();
        map.put("keyWithNullValue", null);
        ReflectionUtils.setClassAnnotationCache(map);
        assertSame(map, getClassAnnotationCacheField(), "Map containing a null value should be stored unchanged");
    }

    @Test
    void testSetClassAnnotationCache_withUnmodifiableMap() throws Exception {
        Map<Object, Annotation> mutable = new HashMap<>();
        mutable.put("key", DummyDeprecated.class.getAnnotation(Deprecated.class));
        Map<Object, Annotation> unmodifiable = Collections.unmodifiableMap(mutable);
        ReflectionUtils.setClassAnnotationCache(unmodifiable);
        assertSame(unmodifiable, getClassAnnotationCacheField(), "Unmodifiable map should be accepted and stored as‑is");
    }

    @Test
    void testSetClassAnnotationCache_withLargeMap() throws Exception {
        Map<Object, Annotation> largeMap = new HashMap<>(10_000);
        Annotation anno = DummyDeprecated.class.getAnnotation(Deprecated.class);
        for (int i = 0; i < 10_000; i++) {
            largeMap.put("k" + i, anno);
        }
        ReflectionUtils.setClassAnnotationCache(largeMap);
        assertSame(largeMap, getClassAnnotationCacheField(), "Large map reference must be stored without copying");
    }

    @Test
    void testSetClassAnnotationCache_withCustomLRUCacheInstance() throws Exception {
        // LRUCache is part of the library; we use the raw type to avoid generic issues.
        @SuppressWarnings("unchecked")
        Map<Object, Annotation> lru = new LRUCache<>(100);
        lru.put("k", DummyDeprecated.class.getAnnotation(Deprecated.class));
        ReflectionUtils.setClassAnnotationCache(lru);
        assertSame(lru, getClassAnnotationCacheField(), "Custom LRUCache instance should be stored as the cache");
    }

    @Test
    void testSetClassAnnotationCache_withDynamicProxyMap() throws Exception {
        Map<Object, Annotation> backing = new ConcurrentHashMap<>();
        backing.put("p", DummyDeprecated.class.getAnnotation(Deprecated.class));
        // Create a proxy that simply forwards all calls to the backing map.
        @SuppressWarnings("unchecked")
        Map<Object, Annotation> proxy = (Map<Object, Annotation>) Proxy.newProxyInstance(Map.class.getClassLoader(), new Class<?>[] { Map.class }, (Object proxyObj, java.lang.reflect.Method method, Object[] args) -> method.invoke(backing, args));
        ReflectionUtils.setClassAnnotationCache(proxy);
        assertSame(proxy, getClassAnnotationCacheField(), "Dynamic proxy map should be stored as the cache");
    }

    @Test
    void testSetClassAnnotationCache_withListThrowsClassCastException() throws Exception {
        Method m = ReflectionUtils.class.getDeclaredMethod("setClassAnnotationCache", Map.class);
        List<String> list = Arrays.asList("elem1", "elem2");
        InvocationTargetException ite = assertThrows(InvocationTargetException.class, () -> m.invoke(null, list), "Invoking with a List should result in a ClassCastException wrapped in InvocationTargetException");
        assertTrue(ite.getCause() instanceof ClassCastException, "Root cause must be ClassCastException");
    }

    @Test
    void testSetClassAnnotationCache_withStringThrowsClassCastException() throws Exception {
        Method m = ReflectionUtils.class.getDeclaredMethod("setClassAnnotationCache", Map.class);
        String notAMap = "I am not a map";
        InvocationTargetException ite = assertThrows(InvocationTargetException.class, () -> m.invoke(null, notAMap), "Invoking with a String should result in a ClassCastException wrapped in InvocationTargetException");
        assertTrue(ite.getCause() instanceof ClassCastException, "Root cause must be ClassCastException");
    }

    @Test
    void testSetClassAnnotationCache_withIntegerThrowsClassCastException() throws Exception {
        Method m = ReflectionUtils.class.getDeclaredMethod("setClassAnnotationCache", Map.class);
        Integer notAMap = 12345;
        InvocationTargetException ite = assertThrows(InvocationTargetException.class, () -> m.invoke(null, notAMap), "Invoking with an Integer should result in a ClassCastException wrapped in InvocationTargetException");
        assertTrue(ite.getCause() instanceof ClassCastException, "Root cause must be ClassCastException");
    }

    @Test
    void testSetClassAnnotationCache_withListThrowsIllegalArgumentException() throws Exception {
        Method m = ReflectionUtils.class.getDeclaredMethod("setClassAnnotationCache", Map.class);
        List<String> list = Arrays.asList("elem1", "elem2");
        IllegalArgumentException iae = assertThrows(IllegalArgumentException.class, () -> m.invoke(null, list), "Invoking with a List should result in an IllegalArgumentException");
        assertTrue(iae.getMessage().contains("argument type mismatch"), "Exception message should indicate an argument type mismatch");
    }

    @Test
    void testSetClassAnnotationCache_withStringThrowsIllegalArgumentException() throws Exception {
        Method m = ReflectionUtils.class.getDeclaredMethod("setClassAnnotationCache", Map.class);
        String notAMap = "I am not a map";
        IllegalArgumentException iae = assertThrows(IllegalArgumentException.class, () -> m.invoke(null, notAMap), "Invoking with a String should result in an IllegalArgumentException");
        assertTrue(iae.getMessage().contains("argument type mismatch"), "Exception message should indicate an argument type mismatch");
    }

    @Test
    void testSetClassAnnotationCache_withIntegerThrowsIllegalArgumentException() throws Exception {
        Method m = ReflectionUtils.class.getDeclaredMethod("setClassAnnotationCache", Map.class);
        Integer notAMap = 12345;
        IllegalArgumentException iae = assertThrows(IllegalArgumentException.class, () -> m.invoke(null, notAMap), "Invoking with an Integer should result in an IllegalArgumentException");
        assertTrue(iae.getMessage().contains("argument type mismatch"), "Exception message should indicate an argument type mismatch");
    }
}
