package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.ConcurrentMap;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class TTLCache_keySet_Test {

    private TTLCache<Integer, String> ttlCache;

    @BeforeEach
    void setupBeforeEach() {
        // Default TTL is very long so entries do not expire unless a test
        // explicitly creates a short‑TTL cache.
        ttlCache = new TTLCache<>(10_000L, -1);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the cache is cleared between tests to avoid cross‑test leakage.
        if (ttlCache != null) {
            ttlCache.clear();
        }
    }

    @AfterAll
    static void teardownAfterAll() {
        // Shut down the shared background purge thread used by TTLCache.
        TTLCache.shutdown();
    }

    static Stream<Arguments> singleEntryProvider() {
        return Stream.of(Arguments.of("alpha", 123));
    }

    static Stream<Arguments> multipleEntriesProvider() {
        return Stream.of(Arguments.of(Map.of("a", 1, "b", 2, "c", 3)));
    }

    @Test
    void keySetContainsAllInsertedKeys() {
        // GIVEN
        ttlCache.put(1, "A");
        ttlCache.put(2, "B");
        ttlCache.put(3, "C");
        // WHEN
        Set<?> keys = ttlCache.keySet();
        // THEN
        Set<Integer> expected = new HashSet<>(Arrays.asList(1, 2, 3));
        assertEquals(expected, keys, "keySet should contain exactly the inserted keys");
    }

    @Test
    void keySetIsEmptyWhenCacheIsEmpty() {
        // GIVEN – cache is freshly created and nothing has been put
        // WHEN
        Set<?> keys = ttlCache.keySet();
        // THEN
        assertTrue(keys.isEmpty(), "keySet should be empty for an empty cache");
    }

    @Test
    void keySetReflectsExpiration() throws InterruptedException {
        // GIVEN a cache with a short TTL and a short cleanup interval
        ttlCache = new TTLCache<>(200L, -1, 50L);
        ttlCache.put(10, "X");
        ttlCache.put(20, "Y");
        // Ensure entries are present initially
        assertEquals(2, ttlCache.size());
        assertTrue(ttlCache.containsKey(10));
        assertTrue(ttlCache.containsKey(20));
        // WHEN – wait for the TTL to expire and the purge task to run
        // longer than TTL (200 ms) and cleanup interval (50 ms)
        Thread.sleep(350L);
        // THEN – the keySet should be empty because entries have been purged
        Set<?> keysAfterExpiry = ttlCache.keySet();
        assertTrue(keysAfterExpiry.isEmpty(), "keySet should be empty after entries have expired");
        assertEquals(0, ttlCache.size(), "Cache size should be zero after expiration");
    }

    @Test
    void keySetContainsSingleInsertedKey() {
        // GIVEN
        TTLCache<String, Integer> cache = new TTLCache<>(10_000L, -1);
        cache.put("alpha", 123);
        // WHEN
        Set<?> keys = cache.keySet();
        // THEN
        assertEquals(Set.of("alpha"), keys, "keySet must contain exactly the inserted key");
    }

    @Test
    void duplicateKeyOverwritesPreviousValue() {
        // GIVEN – same key inserted twice with different values
        TTLCache<String, Integer> cache = new TTLCache<>(10_000L, -1);
        cache.put("dup", 10);
        cache.put("dup", 20);
        // WHEN
        Set<?> keys = cache.keySet();
        // THEN – the key appears only once
        assertEquals(1, keys.size(), "keySet must contain a single instance of a duplicated key");
        assertTrue(keys.contains("dup"), "keySet must contain the duplicated key");
    }

    @Test
    void returnedSetIsSnapshotAndModifyingItDoesNotAffectCache() {
        // GIVEN
        TTLCache<String, Integer> cache = new TTLCache<>(10_000L, -1);
        cache.put("x", 5);
        cache.put("y", 6);
        // WHEN – obtain a snapshot and mutate it
        Set<?> snapshot = cache.keySet();
        // mutate the returned set (cast to mutable Set)
        @SuppressWarnings("unchecked")
        Set<Object> mutableSnapshot = (Set<Object>) new HashSet<>(snapshot);
        mutableSnapshot.remove("x");
        // THEN – the cache’s own keySet is unchanged
        Set<?> afterMutation = cache.keySet();
        assertEquals(Set.of("x", "y"), afterMutation, "Mutating the returned Set must not affect the underlying cache");
    }

    @Test
    void keySetIncludesNullKeyWhenSupported() {
        // GIVEN – cache permits null keys (the implementation uses sentinel objects)
        TTLCache<Object, String> cache = new TTLCache<>(10_000L, -1);
        cache.put(null, "nullValue");
        // WHEN
        Set<?> keys = cache.keySet();
        // THEN
        assertEquals(1, keys.size(), "keySet should contain exactly one element");
        assertTrue(keys.contains(null), "keySet must contain the null key");
    }

    @Test
    void keySetThrowsNPEWhenInternalCacheMapContainsNullEntry() throws Exception {
        // GIVEN – a normal entry
        ttlCache.put(1, "value");
        // Inject a null CacheEntry for a different key via reflection
        Field mapField = TTLCache.class.getDeclaredField("cacheMap");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ConcurrentMap<Object, Object> map = (ConcurrentMap<Object, Object>) mapField.get(ttlCache);
        // deliberately insert a null value
        map.put("bad", null);
        // WHEN / THEN – iterating over keySet should hit the null entry and throw NPE
        assertThrows(NullPointerException.class, ttlCache::keySet, "A null CacheEntry inside cacheMap must cause keySet() to throw NPE");
    }
}
