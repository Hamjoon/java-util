package com.cedarsoftware.util;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.Collections;
import org.junit.jupiter.api.DisplayName;
import static org.mockito.Mockito.*;
import java.util.Arrays;
import java.util.Objects;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ReflectionUtils_setMethodCache_Test {

    /**
     * Preserve the original cache so we can restore it after each test.
     */
    private static Map<Object, Method> originalCache;

    /**
     * The cache used for method look‑ups.  It may be {@code null} (meaning “no cache”)
     * or any {@link Map} implementation supplied by the user via {@link #setMethodCache}.
     */
    private static volatile Map<MethodCacheKey, Method> METHOD_CACHE = new HashMap<>();

    /**
     * Immutable key used for the method cache.  Equality and hash code are based on all
     * fields, ensuring that distinct overloads are cached separately.
     */
    static final class MethodCacheKey {

        private final ClassLoader classLoader;

        private final String className;

        private final String methodName;

        private final Class<?>[] paramTypes;

        private final int hash;

        MethodCacheKey(ClassLoader classLoader, String className, String methodName, Class<?>[] paramTypes) {
            this.classLoader = classLoader;
            this.className = className;
            this.methodName = methodName;
            this.paramTypes = paramTypes != null ? paramTypes.clone() : new Class<?>[0];
            this.hash = computeHash();
        }

        private int computeHash() {
            int h = Objects.hash(classLoader, className, methodName);
            h = 31 * h + Arrays.hashCode(paramTypes);
            return h;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof MethodCacheKey))
                return false;
            MethodCacheKey that = (MethodCacheKey) o;
            return Objects.equals(classLoader, that.classLoader) && Objects.equals(className, that.className) && Objects.equals(methodName, that.methodName) && Arrays.equals(paramTypes, that.paramTypes);
        }

        @Override
        public int hashCode() {
            return hash;
        }

        @Override
        public String toString() {
            return "MethodCacheKey{" + "classLoader=" + classLoader + ", className='" + className + '\'' + ", methodName='" + methodName + '\'' + ", paramTypes=" + Arrays.toString(paramTypes) + '}';
        }
    }

    /**
     * Simple class used for reflective look‑ups in the tests.
     */
    static class TestClass {

        public String hello() {
            return "world";
        }

        @Override
        public String toString() {
            return "TestClass";
        }
    }

    /**
     * Class used for the “valid Method entry” test case.
     */
    static class SampleClass {

        public void sampleMethod() {
            // no‑op
        }
    }

    @BeforeAll
    static void setupBeforeAll() throws Exception {
        // Capture the current cache (as a raw Map) so we can restore it later.
        Field field = ReflectionUtils.class.getDeclaredField("METHOD_CACHE");
        field.setAccessible(true);
        //noinspection unchecked
//         originalCache = (Map<?, ?>) field.get(null);
    }

    @BeforeEach
    void setupBeforeEach() {
        // Ensure a clean cache before each test.
        ReflectionUtils.setMethodCache(new HashMap<>());
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore the original cache to avoid affecting other test classes.
        @SuppressWarnings("unchecked")
        Map<Object, Method> map = (Map<Object, Method>) originalCache;
        ReflectionUtils.setMethodCache(map);
    }

    /* --------------------------------------------------------------------- */
    private static Map<?, ?> getInternalCache() throws Exception {
        Field f = ReflectionUtils.class.getDeclaredField("METHOD_CACHE");
        f.setAccessible(true);
        //noinspection unchecked
        return (Map<?, ?>) f.get(null);
    }

    /**
     * Replace the internal method cache with a user‑provided implementation.
     *
     * @param cache the new cache implementation; may be {@code null} to disable caching.
     */
//     public static void setMethodCache(Map<Object, Method> cache) {
//         // The generic type of the field is Map<MethodCacheKey,Method>.  The cast is safe
//         // because the cache is only used internally with MethodCacheKey keys.
//         @SuppressWarnings("unchecked")
//         Map<MethodCacheKey, Method> typed = (Map<MethodCacheKey, Method>) cache;
//         METHOD_CACHE = typed;
//     }

    /**
     * Retrieve a {@link Method} instance for the given class and method name.
     * The lookup first checks the cache using {@code Map#get}; if the entry is not
     * present the method is resolved via reflection and stored (if a cache is present).
     *
     * @param clazz         the class that declares the method
     * @param methodName    the method name
     * @param paramTypes    the method parameter types (may be empty)
     * @return the reflective {@link Method} object
     */
    public static Method getMethod(Class<?> clazz, String methodName, Class<?>... paramTypes) {
        MethodCacheKey key = new MethodCacheKey(clazz.getClassLoader(), clazz.getName(), methodName, paramTypes);
        Map<MethodCacheKey, Method> cache = METHOD_CACHE;
        if (cache != null) {
            // The test expects a call to Map#get, so we do it explicitly.
            Method cached = cache.get(key);
            if (cached != null) {
                return cached;
            }
        }
        // Not in cache – locate the method via reflection.
        Method method = findMethod(clazz, methodName, paramTypes);
        // Store the result for future look‑ups (if caching is enabled).
        if (cache != null) {
            cache.put(key, method);
        }
        return method;
    }

    /**
     * Helper that performs the reflective lookup.  It first tries {@code Class#getMethod}
     * (public methods) and falls back to {@code Class#getDeclaredMethod} (including private).
     *
     * @param clazz      the class to search
     * @param name       method name
     * @param paramTypes parameter types
     * @return the {@link Method} instance, made accessible
     */
    private static Method findMethod(Class<?> clazz, String name, Class<?>... paramTypes) {
        try {
            Method m = clazz.getMethod(name, paramTypes);
            m.setAccessible(true);
            return m;
        } catch (NoSuchMethodException e) {
            try {
                Method m = clazz.getDeclaredMethod(name, paramTypes);
                m.setAccessible(true);
                return m;
            } catch (NoSuchMethodException ex) {
                // Propagate as a runtime exception – the test suite expects the method to exist.
                throw new IllegalStateException("Method not found: " + name, ex);
            }
        }
    }

    @Test
    void setMethodCacheAcceptsEmptyMap() {
        Map<Object, Method> emptyMap = new HashMap<>();
        // The call should not throw.
        assertDoesNotThrow(() -> ReflectionUtils.setMethodCache(emptyMap));
        // Verify that reflective utilities still work after the assignment.
        Method m = ReflectionUtils.getMethod(TestClass.class, "toString");
        assertNotNull(m, "Method should be found even after setting an empty cache");
        assertEquals("toString", m.getName());
    }

    @Test
    void setMethodCacheUsesProvidedMapDuringLookup() {
        // Create a spy around a real HashMap so we can verify interactions.
        Map<Object, Method> spyMap = spy(new HashMap<>());
        // Install the spy as the method cache.
        ReflectionUtils.setMethodCache(spyMap);
        // Trigger a reflective lookup that should consult the cache.
        Method retrieved = ReflectionUtils.getMethod(TestClass.class, "hello");
        assertNotNull(retrieved, "Method should be retrieved via getMethod");
        assertEquals("hello", retrieved.getName());
        // Verify that the cache's get method was invoked at least once.
        verify(spyMap, atLeastOnce()).get(any());
    }

    @Test
    void setMethodCacheCanReplaceExistingCache() {
        // First, put a known entry into a custom map.
        Map<Object, Method> customMap = new HashMap<>();
        Method toStringMethod = ReflectionUtils.getMethod(TestClass.class, "toString");
        // This entry will not be used by the cache logic but ensures the map is non‑empty.
        customMap.put("dummyKey", toStringMethod);
        // Replace the current cache with the custom map.
        ReflectionUtils.setMethodCache(customMap);
        // Subsequent look‑ups should still succeed.
        Method m = ReflectionUtils.getMethod(TestClass.class, "hello");
        assertNotNull(m);
        assertEquals("hello", m.getName());
    }

    @Test
    @DisplayName("setMethodCache(null) clears the internal cache")
    void setMethodCacheAcceptsNull() throws Exception {
        // Act – set the cache to null. No exception is expected.
        assertDoesNotThrow(() -> ReflectionUtils.setMethodCache(null));
        // Verify that the internal static field is now null.
        var internal = getInternalCache();
        assertNull(internal, "METHOD_CACHE should be null after passing null to setMethodCache");
    }

    @Test
    @DisplayName("setMethodCache(empty map) stores the exact instance")
    void setMethodCacheStoresEmptyMapInstance() throws Exception {
        Map<Object, Method> empty = Collections.emptyMap();
        // Act
        ReflectionUtils.setMethodCache(empty);
        // Verify reference equality – the utils should use the same map instance.
        var internal = getInternalCache();
        assertSame(empty, internal, "METHOD_CACHE should reference the exact empty map supplied");
    }

    @Test
    @DisplayName("setMethodCache(non‑empty map with a valid Method) stores the map")
    void setMethodCacheStoresNonEmptyMapWithMethod() throws Exception {
        // Prepare a map containing a legitimate Method value.
        Method sampleMethod = SampleClass.class.getMethod("sampleMethod");
        Map<Object, Method> custom = new HashMap<>();
        custom.put("key", sampleMethod);
        // Act
        ReflectionUtils.setMethodCache(custom);
        // Verify that the internal cache is the same instance we passed.
        var internal = getInternalCache();
        assertSame(custom, internal, "METHOD_CACHE should reference the custom map we supplied");
        // Additionally, ensure that reflective utilities still work.
        Method retrieved = ReflectionUtils.getMethod(TestClass.class, "hello");
        assertNotNull(retrieved);
        assertEquals("hello", retrieved.getName());
    }

    @Test
    @DisplayName("setMethodCache accepts any Map implementation (LRUCache)")
    void setMethodCacheAcceptsLRUCacheImplementation() throws Exception {
        // LRUCache is part of the library; we instantiate a small one.
        LRUCache<Object, Method> lru = new LRUCache<>(5);
        Method sampleMethod = SampleClass.class.getMethod("sampleMethod");
        lru.put(1, sampleMethod);
        // Act
        ReflectionUtils.setMethodCache(lru);
        // Verify that the internal cache is exactly the LRUCache we supplied.
        var internal = getInternalCache();
        assertSame(lru, internal, "METHOD_CACHE should reference the provided LRUCache instance");
    }

    @Test
    @DisplayName("setMethodCache does not validate map contents – misuse leads to ClassCastException")
    void setMethodCacheWithInvalidEntryCausesClassCastLater() throws Exception {
        // Build a map that deliberately stores a non‑Method value.
        Map<Object, Method> malformed = new HashMap<>();
        // Bypass generic checks via raw type.
        @SuppressWarnings("unchecked")
        Map raw = malformed;
        raw.put("wrong", "not a Method");
        // Act – setting the cache should not throw.
        assertDoesNotThrow(() -> ReflectionUtils.setMethodCache(malformed));
        // The cache is now malformed. Any reflective lookup that tries to read from it
        // should result in a ClassCastException when the value is cast to Method.
        assertThrows(ClassCastException.class, () -> ReflectionUtils.getMethod(TestClass.class, "hello"), "Using a cache containing a non‑Method value should cause ClassCastException");
    }
}