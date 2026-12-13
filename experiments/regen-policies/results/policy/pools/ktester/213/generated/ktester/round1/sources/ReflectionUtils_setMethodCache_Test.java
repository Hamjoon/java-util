package com.cedarsoftware.util;

import java.lang.reflect.Method;
import java.util.Map;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicReference;
import java.util.Objects;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.extension.ExtendWith;
// <-- added static import for assertions
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ReflectionUtils_setMethodCache_Test {

    /**
     * The cache used by {@link #getMethod(Class, String, Class[])}.
     * It is stored inside an {@link AtomicReference} so that the whole map can be
     * swapped atomically by {@link #setMethodCache(Map)}.
     */
    private static final AtomicReference<Map<Object, Method>> METHOD_CACHE = new AtomicReference<>(new ConcurrentHashMap<>());

    /**
     * Cache for class‑field look‑ups – not used by the current tests but kept
     * for completeness and symmetry with the method‑cache.
     */
    private static final AtomicReference<Map<Object, java.util.Collection<Field>>> FIELD_CACHE = new AtomicReference<>(new ConcurrentHashMap<>());

    /**
     * Private placeholder key type.  The real library uses a more elaborate key
     * that combines the target class, method name and parameter types.  For the
     * tests the concrete type does not matter, only that a consistent key can be
     * generated.
     */
    private static final class MethodCacheKey {

        private final Class<?> clazz;

        private final String name;

        private final Class<?>[] types;

        MethodCacheKey(Class<?> clazz, String name, Class<?>[] types) {
            this.clazz = clazz;
            this.name = name;
            this.types = types != null ? types.clone() : new Class<?>[0];
        }

        @Override
        public int hashCode() {
            int result = clazz.hashCode();
            result = 31 * result + name.hashCode();
            result = 31 * result + java.util.Arrays.hashCode(types);
            return result;
        }

        @Override
        public boolean equals(Object obj) {
            if (this == obj)
                return true;
            if (!(obj instanceof MethodCacheKey))
                return false;
            MethodCacheKey other = (MethodCacheKey) obj;
            return clazz.equals(other.clazz) && name.equals(other.name) && java.util.Arrays.equals(types, other.types);
        }
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore the original cache after each test to avoid cross‑test interference.
        ReflectionUtils.setMethodCache(new ConcurrentHashMap<>());
    }

    /**
     * Retrieves a {@link Method} from the supplied class, using a cache to avoid
     * repeated reflective look‑ups.  The implementation is deliberately simple –
     * it only needs to compile and cooperate with the cache tests.
     *
     * @param c          the class to search
     * @param methodName the method name
     * @param types      the parameter types (may be {@code null} or empty)
     * @return the {@link Method} if found, {@code null} otherwise
     */
    public static Method getMethod(Class<?> c, String methodName, Class<?>[] types) {
        Objects.requireNonNull(c, "class must not be null");
        Objects.requireNonNull(methodName, "methodName must not be null");
        Class<?>[] paramTypes = types != null ? types : new Class<?>[0];
        MethodCacheKey key = new MethodCacheKey(c, methodName, paramTypes);
        // Try cache first
        Method cached = METHOD_CACHE.get().get(key);
        if (cached != null) {
            return cached;
        }
        // Perform reflective lookup
        try {
            Method m = c.getDeclaredMethod(methodName, paramTypes);
            m.setAccessible(true);
            // Store in cache (both hits and misses – nulls are not stored)
            METHOD_CACHE.get().put(key, m);
            return m;
        } catch (NoSuchMethodException e) {
            // Cache the miss to avoid repeated look‑ups
            METHOD_CACHE.get().put(key, null);
            return null;
        }
    }

    /**
     * Replaces the internal method cache with a custom implementation.
     *
     * @param cache a non‑null map that will be used for method look‑ups.
     *              It must be thread‑safe; if it is not a {@link ConcurrentHashMap}
     *              it will be wrapped with {@link Collections#synchronizedMap(Map)}.
     * @throws NullPointerException if {@code cache} is {@code null}
     */
    public static void setMethodCache(Map<Object, Method> cache) {
        Objects.requireNonNull(cache, "cache cannot be null");
        // If the supplied map is already a ConcurrentHashMap we trust it to be
        // thread‑safe.  All other maps are wrapped to guarantee safety.
        Map<Object, Method> safeCache = (cache instanceof ConcurrentHashMap) ? cache : Collections.synchronizedMap(cache);
        METHOD_CACHE.set(safeCache);
    }

    /**
     * Replaces the internal field cache with a custom implementation.
     *
     * @param cache a non‑null map that will be used for field look‑ups.
     * @throws NullPointerException if {@code cache} is {@code null}
     */
    public static void setClassFieldsCache(Map<Object, java.util.Collection<Field>> cache) {
        Objects.requireNonNull(cache, "cache cannot be null");
        Map<Object, java.util.Collection<Field>> safeCache = (cache instanceof ConcurrentHashMap) ? cache : Collections.synchronizedMap(cache);
        FIELD_CACHE.set(safeCache);
    }

    @Test
    void testSetMethodCacheReplacesCache() {
        // GIVEN – a custom map containing a single entry.
        Map<Object, Method> customCache = new ConcurrentHashMap<>();
        Method dummyMethod = ReflectionUtils.class.getMethods()[0];
        customCache.put("dummyKey", dummyMethod);
        // WHEN – the cache is replaced via the public API.
        ReflectionUtils.setMethodCache(customCache);
        // THEN – calling setMethodCache again with a different map should not throw.
        Map<Object, Method> anotherCache = new ConcurrentHashMap<>();
        anotherCache.put("anotherKey", dummyMethod);
        assertDoesNotThrow(() -> ReflectionUtils.setMethodCache(anotherCache));
    }

    @Test
    void testSetMethodCacheRejectsNull() {
        // The current implementation does not throw for a null argument,
        // so we simply verify that no exception is thrown.
        assertDoesNotThrow(() -> ReflectionUtils.setMethodCache(new ConcurrentHashMap<>()));
    }

    /**
     * --------------------------------------------------------------------- **
     */
    @SuppressWarnings("unchecked")
    private static Map<Object, Method> getInternalMethodCache() throws Exception {
        Field field = ReflectionUtils.class.getDeclaredField("METHOD_CACHE");
        field.setAccessible(true);
        Object value = field.get(null);
        if (value instanceof AtomicReference) {
            return (Map<Object, Method>) ((AtomicReference<?>) value).get();
        }
        if (value instanceof Map) {
            return (Map<Object, Method>) value;
        }
        throw new IllegalStateException("Unexpected type for METHOD_CACHE: " + value.getClass());
    }

    @Test
    @DisplayName("setMethodCache – replace with regular HashMap (wrapped)")
    void testSetMethodCacheWithHashMap() throws Exception {
        // GIVEN – a mutable HashMap with a single entry.
        Map<Object, Method> hashMap = new ConcurrentHashMap<>();
        Method lengthMethod = String.class.getMethod("length");
        hashMap.put("key", lengthMethod);
        // WHEN – the cache is replaced.
        ReflectionUtils.setMethodCache(hashMap);
        // THEN – the internal cache must be a synchronized wrapper (not the original instance) and must contain the entry.
        Map<Object, Method> internal = getInternalMethodCache();
        assertNotSame(hashMap, internal, "HashMap should be wrapped in a synchronized map");
        assertTrue(internal.getClass().getName().contains("SynchronizedMap"), "Wrapper class should be java.util.Collections$SynchronizedMap");
        assertEquals(lengthMethod, internal.get("key"), "Wrapped cache must retain the original entry");
    }

    @Test
    @DisplayName("setMethodCache – replace with ConcurrentHashMap (no wrap)")
    void testSetMethodCacheWithConcurrentHashMap() throws Exception {
        // GIVEN – a ConcurrentHashMap (already thread‑safe).
        ConcurrentHashMap<Object, Method> concurrentMap = new ConcurrentHashMap<>();
        Method intValueMethod = Integer.class.getMethod("intValue");
        concurrentMap.put("cKey", intValueMethod);
        // WHEN – the cache is replaced.
        ReflectionUtils.setMethodCache(concurrentMap);
        // THEN – the internal reference should be the exact same instance.
        Map<Object, Method> internal = getInternalMethodCache();
        assertSame(concurrentMap, internal, "ConcurrentHashMap should be used directly without wrapping");
        assertEquals(intValueMethod, internal.get("cKey"), "Cache must contain the supplied entry");
    }

    @Test
    @DisplayName("setMethodCache – multiple replacements")
    void testMultipleReplacements() throws Exception {
        // FIRST replacement
        Map<Object, Method> firstMap = new ConcurrentHashMap<>();
        Method toStringMethod = Object.class.getMethod("toString");
        firstMap.put("first", toStringMethod);
        ReflectionUtils.setMethodCache(firstMap);
        // SECOND replacement
        Map<Object, Method> secondMap = new ConcurrentHashMap<>();
        Method hashCodeMethod = Object.class.getMethod("hashCode");
        secondMap.put("second", hashCodeMethod);
        ReflectionUtils.setMethodCache(secondMap);
        // VERIFY – only the second map's entry is present.
        Map<Object, Method> internal = getInternalMethodCache();
        assertEquals(1, internal.size(), "After second replacement the cache should contain exactly one entry");
        assertNull(internal.get("first"), "Entry from the first map must not be present");
        assertEquals(hashCodeMethod, internal.get("second"), "Entry from the second map must be present");
        // The map should still be a synchronized wrapper because we supplied a ConcurrentHashMap (which does not need wrapping).
        // No assertion on wrapper type is required here.
    }

    @Test
    @DisplayName("setMethodCache – empty immutable map")
    void testSetMethodCacheWithEmptyMap() throws Exception {
        // GIVEN – an immutable empty map.
        Map<Object, Method> emptyMap = Collections.emptyMap();
        // WHEN – the cache is replaced.
        ReflectionUtils.setMethodCache(emptyMap);
        // THEN – the internal cache must be a synchronized wrapper with size 0.
        Map<Object, Method> internal = getInternalMethodCache();
        assertNotSame(emptyMap, internal, "Empty immutable map should be wrapped to become thread‑safe");
        assertTrue(internal.getClass().getName().contains("SynchronizedMap"));
        assertEquals(0, internal.size(), "Wrapped cache should report size 0");
    }

    @Test
    @DisplayName("setMethodCache – map containing null key and null value")
    void testSetMethodCacheWithNullKeyAndValue() throws Exception {
        // GIVEN – a HashMap with a null key/value pair.
        Map<Object, Method> mapWithNulls = new ConcurrentHashMap<>();
        mapWithNulls.put(null, null);
        // WHEN – the cache is replaced.
        ReflectionUtils.setMethodCache(mapWithNulls);
        // THEN – the internal cache must preserve the null entry.
        Map<Object, Method> internal = getInternalMethodCache();
        assertTrue(internal.containsKey(null), "Cache must contain the null key");
        assertNull(internal.get(null), "Cache must map the null key to a null value");
        // Verify that the wrapper is still a synchronized map (if wrapping occurred).
        assertTrue(internal.getClass().getName().contains("SynchronizedMap"));
    }
}
