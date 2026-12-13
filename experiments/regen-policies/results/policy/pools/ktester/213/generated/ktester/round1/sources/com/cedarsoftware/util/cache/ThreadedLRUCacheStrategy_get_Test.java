package com.cedarsoftware.util.cache;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.Collection;
import java.util.Arrays;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;
import java.util.stream.Stream;
import java.util.Set;
import java.util.HashMap;
import java.lang.reflect.Field;

import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;

// import static com.cedarsoftware.util.convert.MapConversions.V;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ThreadedLRUCacheStrategy_get_Test {

    private static final int CAPACITY = 5;
    private static final int CLEANUP_DELAY_MILLIS = 50;

    private ThreadedLRUCacheStrategy<String, Integer> cache;

    /**
     * Sentinel object used to represent a {@code null} key inside the
     * {@code NullSafeConcurrentMap}.
     */
    private static final Object NULL_KEY = new Object();

    /* ---------- Group: keyHashCodeThrowsException ---------- */
    static class RuntimeExceptionKey {
        @Override
        public int hashCode() {
            throw new RuntimeException("hashCode failure");
        }

        @Override
        public boolean equals(Object o) {
            return this == o;
        }
    }

    /* --------------------------------------------------------------------- */
//     private static final class NullSafeConcurrentMap<K, V> implements ConcurrentMap<K, V> {

        private final ConcurrentMap<Object, V> delegate = new ConcurrentHashMap<>();

        private Object translateKey(Object key) {
            return key == null ? NULL_KEY : key;
        }

        @Override
        public V put(K key, V value) {
            return delegate.put(translateKey(key), value);
        }

        @Override
        public V get(Object key) {
            return delegate.get(translateKey(key));
        }

        @Override
        public V remove(Object key) {
            return delegate.remove(translateKey(key));
        }

        @Override
        public boolean containsKey(Object key) {
            return delegate.containsKey(translateKey(key));
        }

        @Override
        public boolean containsValue(Object value) {
            return delegate.containsValue(value);
        }

        @Override
        public void clear() {
            delegate.clear();
        }

        @Override
        public int size() {
            return delegate.size();
        }

        @Override
        public boolean isEmpty() {
            return delegate.isEmpty();
        }

        @Override
        public Set<K> keySet() {
            Set<K> ks = new java.util.HashSet<>();
            for (Object k : delegate.keySet()) {
                ks.add(k == NULL_KEY ? null : (K) k);
            }
            return ks;
        }

        @Override
        public Collection<V> values() {
            return delegate.values();
        }

        @Override
        public Set<Entry<K, V>> entrySet() {
            Set<Entry<K, V>> es = new java.util.HashSet<>();
            for (Entry<Object, V> e : delegate.entrySet()) {
                K key = e.getKey() == NULL_KEY ? null : (K) e.getKey();
                es.add(new java.util.AbstractMap.SimpleEntry<>(key, e.getValue()));
            }
            return es;
        }

        @Override
        public V putIfAbsent(K key, V value) {
            return delegate.putIfAbsent(translateKey(key), value);
        }

        @Override
        public boolean remove(Object key, Object value) {
            return delegate.remove(translateKey(key), value);
        }

        @Override
        public boolean replace(K key, V oldValue, V newValue) {
            return delegate.replace(translateKey(key), oldValue, newValue);
        }

        @Override
        public V replace(K key, V value) {
            return delegate.replace(translateKey(key), value);
        }

        @Override
        public V getOrDefault(Object key, V defaultValue) {
            return delegate.getOrDefault(translateKey(key), defaultValue);
        }

        @Override
        public void forEach(java.util.function.BiConsumer<? super K, ? super V> action) {
            delegate.forEach((k, v) -> action.accept(k == NULL_KEY ? null : (K) k, v));
        }

        @Override
        public void replaceAll(java.util.function.BiFunction<? super K, ? super V, ? extends V> function) {
            delegate.replaceAll((k, v) -> function.apply(k == NULL_KEY ? null : (K) k, v));
        }

        @Override
        public V computeIfAbsent(K key, java.util.function.Function<? super K, ? extends V> mappingFunction) {
            return delegate.computeIfAbsent(translateKey(key), k -> mappingFunction.apply(key));
        }

        @Override
        public V computeIfPresent(K key, java.util.function.BiFunction<? super K, ? super V, ? extends V> remappingFunction) {
            return delegate.computeIfPresent(translateKey(key), (k, v) -> remappingFunction.apply(key, v));
        }

        @Override
        public V compute(K key, java.util.function.BiFunction<? super K, ? super V, ? extends V> remappingFunction) {
            return delegate.compute(translateKey(key), (k, v) -> remappingFunction.apply(key, v));
        }

        @Override
        public V merge(K key, V value, java.util.function.BiFunction<? super V, ? super V, ? extends V> remappingFunction) {
            return delegate.merge(translateKey(key), value, remappingFunction);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        cache = new ThreadedLRUCacheStrategy<>(CAPACITY, CLEANUP_DELAY_MILLIS);
        // Populate with a few deterministic entries.
        cache.put("existingKey", 42);
        cache.put("nullValueKey", null);
        cache.put("primaryKey", 1);
        cache.put("timeKey", 100);
        // placeholder; will be replaced later in a specific test.
        cache.put("listKey", 0);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the cache is cleared so that any background cleanup task does not interfere
        // with subsequent tests.
        cache.clear();
    }

    private static void setPrivateField(Object target, String fieldName, Object value) {
        try {
            Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            f.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // ---------- Parameterized test for simple present/missing keys ----------
    private static Stream<Arguments> simpleKeyProvider() {
        return Stream.of(Arguments.of("existingKey", 42), Arguments.of("missingKey", null));
    }

    /* --------------------------------------------------------------------- */
    private static Object mapKey(Object key) {
        return key == null ? NULL_KEY : key;
    }

    @Test
    void get_ExistingKey_ReturnsAssociatedValue() {
        // GIVEN
        String key = "two";
        Integer expectedValue = 2;
        cache.put(key, expectedValue);
        int sizeBefore = cache.size();
        // WHEN
        Integer actualValue = cache.get(key);
        // THEN
        assertEquals(expectedValue, actualValue, "The value returned by get() should match the value that was put into the cache.");
        assertEquals(sizeBefore, cache.size(), "Calling get() on an existing key must not modify the cache size.");
    }

    @Test
    void get_NonExistingKey_ReturnsNull() {
        // GIVEN
        String missingKey = "missing";
        int sizeBefore = cache.size();
        // WHEN
        Integer result = cache.get(missingKey);
        // THEN
        assertNull(result, "Getting a key that is not present in the cache should return null.");
        assertEquals(sizeBefore, cache.size(), "Calling get() on a missing key must not modify the cache size.");
    }

    @Test
    void get_UpdatesLruTimestampIndirectly() {
        // Fill the cache to its capacity.
        for (int i = 4; i <= CAPACITY; i++) {
            cache.put("key" + i, i);
        }
        assertEquals(CAPACITY, cache.size(), "Cache should be at full capacity.");
        // Access an early entry to refresh its timestamp.
        cache.get("one");
        // Insert a new entry, forcing eviction.
        cache.put("newKey", 99);
        // The entry "one" should still be present because its timestamp was refreshed.
        assertTrue(cache.containsKey("one"), "The entry accessed via get() should not be evicted when the cache exceeds capacity.");
        // The cache size must still respect the configured capacity.
        assertTrue(cache.size() <= CAPACITY, "Cache size must never exceed the configured capacity.");
    }

    /* -------------------------------------------------------------
     *  Helper methods for reflection access
     * ------------------------------------------------------------- */
    @SuppressWarnings("unchecked")
    private static <T> T getPrivateField(Object target, String fieldName) {
        try {
            Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            return (T) f.get(target);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // ---------- Group: existingKey with null value ----------
    @Test
    void get_KeyExistsWithNullValue_ReturnsNullAndUpdatesTimestamp() throws Exception {
        // Access internal node for the key.
        Map<?, ?> internal = (Map<?, ?>) getPrivateField(cache, "cache");
        Object node = internal.get("nullValueKey");
        long tsBefore = (long) getPrivateField(node, "timestamp");
        Integer result = cache.get("nullValueKey");
        assertNull(result, "Cache hit with null value should return null.");
        long tsAfter = (long) getPrivateField(node, "timestamp");
        assertTrue(tsAfter > tsBefore, "Timestamp must be refreshed on get().");
    }

    // ---------- Group: nullKeyPresent ----------
    @Test
    void get_NullKeyPresent_ReturnsAssociatedValueAndUpdatesTimestamp() throws Exception {
        cache.put(null, 777);
        Map<?, ?> internal = (Map<?, ?>) getPrivateField(cache, "cache");
        Object node = internal.get(null);
        long tsBefore = (long) getPrivateField(node, "timestamp");
        Integer result = cache.get(null);
        assertEquals(777, result);
        long tsAfter = (long) getPrivateField(node, "timestamp");
        assertTrue(tsAfter > tsBefore, "Timestamp for null-key entry must be refreshed.");
    }

    // ---------- Group: nullKeyMissing ----------
    @Test
    void get_NullKeyMissing_ReturnsNull() {
        assertNull(cache.get(null), "Missing null key should yield null.");
    }

    // ---------- Group: wrongTypeKey ----------
    @Test
    void get_WrongTypeKey_ReturnsNull() {
        assertNull(cache.get(123), "Wrong‑type key should not be found and return null.");
    }

    // ---------- Group: timestampUpdateVerification ----------
    @Test
    void get_TimestampUpdateVerification() throws Exception {
        // Ensure the key exists
        cache.put("timeKey", 555);
        Map<?, ?> internal = (Map<?, ?>) getPrivateField(cache, "cache");
        Object node = internal.get("timeKey");
        long before = (long) getPrivateField(node, "timestamp");
        // Small pause to guarantee a measurable time difference
        Thread.sleep(1);
        cache.get("timeKey");
        long after = (long) getPrivateField(node, "timestamp");
        assertTrue(after > before, "Timestamp must increase after get().");
    }

    // ---------- Group: unchangedOtherEntries ----------
    @Test
    void get_UnchangedOtherEntries_TimestampsRemainUnchanged() throws Exception {
        // Populate additional keys
        cache.put("a", 1);
        cache.put("b", 2);
        cache.put("c", 3);
        // Capture timestamps before access
        Map<String, Long> before = new HashMap<>();
        Map<?, ?> internal = (Map<?, ?>) getPrivateField(cache, "cache");
        for (String k : Arrays.asList("primaryKey", "a", "b", "c")) {
            Object node = internal.get(k);
            before.put(k, (Long) getPrivateField(node, "timestamp"));
        }
        // Access only primaryKey
        cache.get("primaryKey");
        // Verify only primaryKey timestamp changed
        for (String k : before.keySet()) {
            Object node = internal.get(k);
            long after = (Long) getPrivateField(node, "timestamp");
            if (k.equals("primaryKey")) {
                assertTrue(after > before.get(k), "primaryKey timestamp must be refreshed.");
            } else {
                assertEquals(before.get(k).longValue(), after,
                        "Timestamp of non‑accessed key '" + k + "' must stay unchanged.");
            }
        }
    }

    // ---------- Group: mutableValueReference ----------
    @Test
    void get_MutableValueReference_ReturnsSameInstance() {
        List<String> mutableList = new ArrayList<>(List.of("initial"));
        // Use raw type to bypass generic type checking.
        ThreadedLRUCacheStrategy rawCache = (ThreadedLRUCacheStrategy) cache;
        rawCache.put("listKey", mutableList);
        Object resultObj = rawCache.get("listKey");
        List<String> result = (List<String>) resultObj;
        assertSame(mutableList, result, "Returned list must be the same instance stored.");
        // Mutate through the reference and verify cache reflects the change.
        result.add("added");
        assertEquals(List.of("initial", "added"), mutableList,
                "Modifications via returned reference must affect the cached object.");
    }

    // ---------- Group: nullKeyThrowsNPE ----------
    @Test
    void get_NullKeyThrowsNPE_WhenUnderlyingMapDisallowsNulls() throws Exception {
        // Replace internal cache with a plain ConcurrentHashMap (does not allow null keys)
        ConcurrentHashMap<Object, Object> unsafeMap = new ConcurrentHashMap<>();
        setPrivateField(cache, "cache", unsafeMap);
        assertThrows(NullPointerException.class, () -> cache.get(null),
                "Underlying map that disallows null keys should cause NPE.");
    }

    // ---------- Group: cacheFieldNull ----------
    @Test
    void get_CacheFieldNull_ThrowsNPE() throws Exception {
        setPrivateField(cache, "cache", null);
        assertThrows(NullPointerException.class, () -> cache.get("anyKey"),
                "If internal cache field is null, get() must throw NPE.");
    }

    @Test
    void get_KeyHashCodeThrowsException_PropagatesRuntimeException() {
        RuntimeExceptionKey badKey = new RuntimeExceptionKey();
        RuntimeException ex = assertThrows(RuntimeException.class, () -> cache.get(badKey),
                "Exception from key.hashCode() must propagate.");
        assertEquals("hashCode failure", ex.getMessage());
    }

    @ParameterizedTest
    @MethodSource("simpleKeyProvider")
    void get_SimpleKeyScenarios(String key, Integer expected) {
        int sizeBefore = cache.size();
        Integer actual = cache.get(key);
        assertEquals(expected, actual);
        assertEquals(sizeBefore, cache.size(),
                "Cache size must remain unchanged for both hit and miss.");
    }
}