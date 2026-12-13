package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Constructor;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.lang.reflect.Proxy;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ReflectionUtils_setConstructorCache_Test {

    /**
     * Simple dummy class used to obtain a real {@link Constructor} instance for test data.
     */
    private static class DummyClass {

        public DummyClass() {
        }
    }

    /**
     * Before every test we replace the internal constructor cache with a fresh, empty map.
     * This guarantees that each test runs with a clean state and that the cache we provide
     * in the test is the one actually used by {@link ReflectionUtils}.
     */
    @BeforeEach
    void setupBeforeEach() {
        ReflectionUtils.setConstructorCache(new HashMap<>());
    }

    /**
     * After each test we again clear the cache to avoid leaking state to other test classes.
     */
    @AfterEach
    void teardownAfterEach() {
        ReflectionUtils.setConstructorCache(new HashMap<>());
    }

    private static Object getConstructorCacheField() throws Exception {
        Field f = ReflectionUtils.class.getDeclaredField("CONSTRUCTOR_CACHE");
        f.setAccessible(true);
        return f.get(null);
    }

    /**
     * Supplies the various map instances described in the JSON test cases.
     *
     * <p>Each {@code Arguments} consists of:
     * <ul>
     *   <li>the map (or {@code null}) to pass to {@code setConstructorCache}</li>
     *   <li>a short description used for the test name and error messages</li>
     * </ul>
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> provideCaches() throws Exception {
        // a simple class with a no‑arg constructor for test data
        Constructor<?> dummyCtor = DummyClass.class.getDeclaredConstructor();
        return Stream.of(// ---- setConstructorCache behavior ----
        org.junit.jupiter.params.provider.Arguments.of(new HashMap<Object, Constructor<?>>() {

            {
                put("key", dummyCtor);
            }
        }, "non‑empty map (contains a real Constructor)"), org.junit.jupiter.params.provider.Arguments.of(new HashMap<>(), "empty map"), org.junit.jupiter.params.provider.Arguments.of(null, "null map"), org.junit.jupiter.params.provider.Arguments.of(new LinkedHashMap<String, String>() {

            {
                put("a", "b");
            }
        }, "generic‑type‑mismatch map (LinkedHashMap<String,String>)"), // ---- setConstructorCache edge cases ----
        org.junit.jupiter.params.provider.Arguments.of(Collections.unmodifiableMap(new HashMap<Object, Constructor<?>>()), "unmodifiable map"), org.junit.jupiter.params.provider.Arguments.of(new HashMap<Object, Constructor<?>>() {

            {
                put(null, dummyCtor);
            }
        }, "map containing a null key"), org.junit.jupiter.params.provider.Arguments.of(new HashMap<Object, Constructor<?>>() {

            {
                put("nullValue", null);
            }
        }, "map containing a null value"), org.junit.jupiter.params.provider.Arguments.of(new ConcurrentHashMap<Object, Constructor<?>>() {

            {
                put("concurrent", dummyCtor);
            }
        }, "ConcurrentHashMap instance"), org.junit.jupiter.params.provider.Arguments.of(new TreeMap<Object, Constructor<?>>() {

            {
                for (int i = 0; i < 1000; i++) {
                    put("key" + i, dummyCtor);
                }
            }
        }, "large TreeMap with 1000 entries"), org.junit.jupiter.params.provider.Arguments.of(new LRUCache<Object, Constructor<?>>(10) {

            {
                put("a", dummyCtor);
            }
        }, "LRUCache instance"), org.junit.jupiter.params.provider.Arguments.of(createProxyMap(), "proxy map that throws on put"));
    }

    @Test
    void testSetConstructorCacheReplacesCacheAndIsUsedByGetConstructor() {
        // GIVEN – a custom cache that we can inspect after the reflective call
        Map<Object, Constructor<?>> customCache = new HashMap<>();
        assertTrue(customCache.isEmpty(), "Pre‑condition: custom cache must start empty");
        // WHEN – we install the custom cache
        ReflectionUtils.setConstructorCache(customCache);
        // AND – we request a constructor via the public API
        // String has a public constructor that takes a byte[] argument
        Constructor<?> ctor = ReflectionUtils.getConstructor(String.class, byte[].class);
        // THEN – the call must return a non‑null constructor
        assertNotNull(ctor, "ReflectionUtils.getConstructor should locate the String(byte[]) constructor");
        // AND – the custom cache must now contain at least one entry (the constructor we just fetched)
        assertFalse(customCache.isEmpty(), "Custom cache should have been populated by getConstructor");
        assertTrue(customCache.containsValue(ctor), "Custom cache should contain the constructor that was retrieved");
    }

    /**
     * Verifies that {@code setConstructorCache} stores the exact map instance
     * supplied, without invoking any of its methods.
     *
     * @param cache       the map (or {@code null}) passed to the setter
     * @param description short description used for the test name
     */
    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("provideCaches")
    @SuppressWarnings("unchecked")
    void testSetConstructorCacheStoresProvidedMap(Object cache, String description) throws Exception {
        // WHEN – install the provided cache (raw cast needed for generic mismatch cases)
        ReflectionUtils.setConstructorCache((Map) cache);
        // THEN – the private static field must reference the exact same instance
        Object stored = getConstructorCacheField();
        assertSame(cache, stored, () -> "CONSTRUCTOR_CACHE should reference the same map instance for case: " + description);
    }

    /**
     * Creates a {@link Map} proxy that throws {@link UnsupportedOperationException}
     * on any {@code put} invocation.  All other methods return harmless defaults.
     *
     * @return a proxy implementing {@code Map<Object,Constructor<?>>}
     */
    @SuppressWarnings("unchecked")
    private static Map<Object, Constructor<?>> createProxyMap() {
        return (Map<Object, Constructor<?>>) Proxy.newProxyInstance(ReflectionUtils.class.getClassLoader(), new Class[] { Map.class }, (proxy, method, args) -> {
            if ("put".equals(method.getName())) {
                throw new UnsupportedOperationException("put not allowed");
            }
            // Return sensible defaults for other methods
            Class<?> ret = method.getReturnType();
            if (ret.isPrimitive()) {
                if (ret == boolean.class)
                    return false;
                if (ret == char.class)
                    return '\0';
                // numeric primitives
                return 0;
            }
            return null;
        });
    }
}
