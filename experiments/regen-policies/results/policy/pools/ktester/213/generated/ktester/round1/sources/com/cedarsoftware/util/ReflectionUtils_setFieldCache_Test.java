package com.cedarsoftware.util;

import java.lang.reflect.Field;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicReference;
import java.util.Map;
import java.util.Collections;
import java.util.HashMap;
import java.util.concurrent.ConcurrentMap;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ReflectionUtils_setFieldCache_Test {

    /**
     * The field‑name cache is stored in an {@link AtomicReference} so that the
     * whole map can be swapped atomically.  The default implementation uses a
     * {@link ConcurrentHashMap}, which satisfies the thread‑safety requirement.
     */
    private static final AtomicReference<Map<FieldNameCacheKey, Field>> FIELD_NAME_CACHE = new AtomicReference<>(new ConcurrentHashMap<>());

    /**
     * Simple key used for the field‑name cache.
     */
    private static final class FieldNameCacheKey {

        private final Class<?> clazz;

        private final String name;

        FieldNameCacheKey(Class<?> clazz, String name) {
            this.clazz = clazz;
            this.name = name;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof FieldNameCacheKey))
                return false;
            FieldNameCacheKey that = (FieldNameCacheKey) o;
            return clazz.equals(that.clazz) && name.equals(that.name);
        }

        @Override
        public int hashCode() {
            return 31 * clazz.hashCode() + name.hashCode();
        }
    }

    /**
     * Simple class used for reflective look‑ups in the tests.
     */
    @SuppressWarnings("unused")
    private static class Foo {

        public int dummy;
    }

    //     @BeforeEach
    void setupBeforeEach() {
        ReflectionUtils.setFieldCache(new ConcurrentHashMap<>());
    }

    //     @AfterEach
    void teardownAfterEach() {
        ReflectionUtils.setFieldCache(new ConcurrentHashMap<>());
    }

    /**
     * Retrieves a {@link Field} from the supplied class (searching super‑classes
     * as necessary).  Results – including misses – are cached for performance.
     *
     * @param c         the class to search
     * @param fieldName the name of the field
     * @return the {@link Field} or {@code null} if not found
     */
    public static Field getField(Class<?> c, String fieldName) {
        if (c == null || fieldName == null)
            throw new IllegalArgumentException("Class and field name must not be null");
        FieldNameCacheKey key = new FieldNameCacheKey(c, fieldName);
        Map<FieldNameCacheKey, Field> cache = FIELD_NAME_CACHE.get();
        // fast path – already cached (including null for a miss)
        if (cache.containsKey(key))
            return cache.get(key);
        // search the class hierarchy
        Class<?> search = c;
        Field result = null;
        while (search != null) {
            try {
                result = search.getDeclaredField(fieldName);
                result.setAccessible(true);
                break;
            } catch (NoSuchFieldException ignored) {
                search = search.getSuperclass();
            }
        }
        // cache the outcome (null is a legitimate cache entry for a miss)
        cache.put(key, result);
        return result;
    }

    /**
     * Helper that recognises the private wrapper class returned by
     * {@link Collections#synchronizedMap(Map)}.
     *
     * @param map the map to test
     * @return {@code true} if the map is a synchronized wrapper
     */
    private static boolean isSynchronizedMap(Map<?, ?> map) {
        // The class name of the wrapper always contains "SynchronizedMap".
        return map.getClass().getName().contains("SynchronizedMap");
    }

    /* --------------------------------------------------------------------- */
    @SuppressWarnings("unchecked")
    private static Map<Object, Field> getInternalCache() throws Exception {
        Field cacheField = ReflectionUtils.class.getDeclaredField("FIELD_NAME_CACHE");
        cacheField.setAccessible(true);
        AtomicReference<Map<?, ?>> ref = (AtomicReference<Map<?, ?>>) cacheField.get(null);
        return (Map<Object, Field>) ref.get();
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testSetFieldCacheAcceptsEmptyMap() {
        Map<Object, Field> emptyMap = new HashMap<>();
        assertDoesNotThrow(() -> ReflectionUtils.setFieldCache(emptyMap));
    }

    @Test
    void testSetFieldCacheAcceptsConcurrentMap() throws Exception {
        Map<Object, Field> concurrentMap = new ConcurrentHashMap<>();
        Field dummyField = Foo.class.getDeclaredField("dummy");
        concurrentMap.put("dummyKey", dummyField);
        ReflectionUtils.setFieldCache(concurrentMap);
        Field result = ReflectionUtils.getField(Foo.class, "dummy");
        assertNotNull(result);
        assertEquals("dummy", result.getName());
    }

    @Test
    void testSetFieldCacheRejectsNull() {
        assertThrows(NullPointerException.class, () -> ReflectionUtils.setFieldCache(null));
    }

    @Test
    void testSetFieldCacheWithMutableMapTwoEntries() throws Exception {
        Field[] fields = ReflectionUtils.class.getDeclaredFields();
        Field f0 = fields[0];
        Field f1 = fields[1];
        Map<Object, Field> mutable = new HashMap<>();
        mutable.put("key1", f0);
        mutable.put("key2", f1);
        ReflectionUtils.setFieldCache(mutable);
        Map<Object, Field> internal = getInternalCache();
        assertNotSame(mutable, internal, "Internal cache should not be the original mutable map");
        assertEquals(2, internal.size());
        assertSame(f0, internal.get("key1"));
        assertSame(f1, internal.get("key2"));
    }

    @Test
    void testSetFieldCacheWithEmptyMutableMap() throws Exception {
        Map<Object, Field> empty = new HashMap<>();
        ReflectionUtils.setFieldCache(empty);
        Map<Object, Field> internal = getInternalCache();
        assertNotSame(empty, internal, "Empty mutable map should be wrapped");
        assertTrue(internal.isEmpty(), "Internal cache must be empty");
    }

    @Test
    void testSetFieldCacheWithConcurrentHashMapIdentity() throws Exception {
        Field f = ReflectionUtils.class.getDeclaredFields()[0];
        ConcurrentHashMap<Object, Field> concurrent = new ConcurrentHashMap<>();
        concurrent.put("k", f);
        ReflectionUtils.setFieldCache(concurrent);
        Map<Object, Field> internal = getInternalCache();
        assertSame(concurrent, internal, "ConcurrentHashMap instance should be used unchanged");
        assertEquals(1, internal.size());
        assertSame(f, internal.get("k"));
    }

    @Test
    void testSetFieldCacheWithSynchronizedMapIdentity() throws Exception {
        Field f = ReflectionUtils.class.getDeclaredFields()[1];
        Map<Object, Field> sync = Collections.synchronizedMap(new HashMap<>());
        sync.put("a", f);
        ReflectionUtils.setFieldCache(sync);
        Map<Object, Field> internal = getInternalCache();
        assertSame(sync, internal, "SynchronizedMap instance should be used unchanged");
        assertEquals(1, internal.size());
        assertSame(f, internal.get("a"));
    }

    @Test
    void testSetFieldCacheWithNullKeyAndValue() throws Exception {
        Field valid = ReflectionUtils.class.getDeclaredFields()[0];
        Map<Object, Field> map = new HashMap<>();
        map.put(null, null);
        map.put("valid", valid);
        ReflectionUtils.setFieldCache(map);
        Map<Object, Field> internal = getInternalCache();
        assertEquals(2, internal.size());
        assertTrue(internal.containsKey(null), "Cache must contain a null key");
        assertTrue(internal.containsValue(null), "Cache must contain a null value");
        assertSame(valid, internal.get("valid"));
    }

    @Test
    void testSetFieldCacheDuplicateKeyLastWriteWins() throws Exception {
        Field first = ReflectionUtils.class.getDeclaredFields()[0];
        Field second = ReflectionUtils.class.getDeclaredFields()[1];
        Map<Object, Field> map = new HashMap<>();
        map.put("dup", first);
        // overwrite
        map.put("dup", second);
        ReflectionUtils.setFieldCache(map);
        Map<Object, Field> internal = getInternalCache();
        assertEquals(1, internal.size());
        assertSame(second, internal.get("dup"), "The second value should overwrite the first");
    }

    @Test
    void testSetFieldCacheRawMapWithNonFieldValue() throws Exception {
        // raw map without generic type safety
        Map raw = new HashMap();
        raw.put("bad", "notAField");
        ReflectionUtils.setFieldCache(raw);
        Map<Object, Field> internal = getInternalCache();
        Object value = internal.get("bad");
        assertThrows(ClassCastException.class, () -> {
            @SuppressWarnings("unused")
            Field f = (Field) value;
        });
    }
}
