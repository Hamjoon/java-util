package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collection;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@ExtendWith(MockitoExtension.class)
class TTLCache_values_Test {

    private TTLCache<Integer, String> ttlCache;

    /**
     * Creates a fresh cache instance before each test. The TTL is set to 1 second and the
     * cleanup interval to 200 ms so that expiration can be observed quickly without
     * affecting the logic of {@link TTLCache#values()}.
     */
    @BeforeEach
    void setupBeforeEach() {
        ttlCache = new TTLCache<>(1000L, -1, 200L);
    }

    /**
     * Clears the cache after each test to avoid cross‑test contamination.
     */
    @AfterEach
    void teardownAfterEach() throws Exception {
        if (ttlCache != null) {
            // Restore a valid map if a test corrupted it.
            Field cacheMapField = TTLCache.class.getDeclaredField("cacheMap");
            cacheMapField.setAccessible(true);
            if (cacheMapField.get(ttlCache) == null) {
                cacheMapField.set(ttlCache, new ConcurrentHashMap<>());
            }
            ttlCache.clear();
        }
    }

    /**
     * Shuts down the shared background purge thread used by all TTLCache instances.
     */
    @AfterAll
    static void teardownAfterAll() {
        TTLCache.shutdown();
    }

    @Test
    void testValuesReturnsAllValues() {
        // given
        ttlCache.put(1, "A");
        ttlCache.put(2, "B");
        ttlCache.put(3, "C");
        // when
        Collection<String> values = ttlCache.values();
        // then
        assertEquals(3, values.size(), "The collection should contain three values");
        assertTrue(values.containsAll(List.of("A", "B", "C")), "The collection should contain exactly the inserted values");
    }

    @Test
    void testValuesAfterExpiration() throws InterruptedException {
        // given
        ttlCache.put(1, "X");
        ttlCache.put(2, "Y");
        // Wait longer than the TTL (1 second) so that entries expire.
        Thread.sleep(1500L);
        // when
        Collection<String> values = ttlCache.values();
        // then
        assertTrue(values.isEmpty(), "Values should be empty after entries have expired");
    }

    @Test
    void testValuesEmptyCache() {
        // when
        Collection<String> values = ttlCache.values();
        // then
        assertTrue(values.isEmpty(), "Values should be empty when the cache has no entries");
    }

    /**
     * {@code valuesNullCacheMap}
     *
     * Simulates a corrupted TTLCache where the internal {@code cacheMap} field is {@code null}.
     * The {@link TTLCache#values()} implementation iterates over {@code cacheMap.values()},
     * which should result in a {@link NullPointerException}.
     */
    @Test
    void testValuesNullCacheMapThrowsNPE() throws Exception {
        // Use reflection to set the private final field `cacheMap` to null.
        Field cacheMapField = TTLCache.class.getDeclaredField("cacheMap");
        cacheMapField.setAccessible(true);
        cacheMapField.set(ttlCache, null);
        // The method should now throw NPE when trying to iterate over a null map.
        assertThrows(NullPointerException.class, ttlCache::values, "Calling values() with a null internal cacheMap must throw NullPointerException");
        // Restore a valid map so that @AfterEach does not encounter NPE.
        cacheMapField.set(ttlCache, new ConcurrentHashMap<>());
    }

    /**
     * {@code valuesEntryWithNullNode}
     *
     * Inserts a {@code CacheEntry} whose internal {@code node} reference is {@code null}.
     * When {@link TTLCache#values()} accesses {@code entry.node.value}, a
     * {@link NullPointerException} is expected.
     */
    @Test
    void testValuesEntryWithNullNodeThrowsNPE() throws Exception {
        // -----------------------------------------------------------------
        // 1. Insert a normal entry so we have a real CacheEntry instance.
        // -----------------------------------------------------------------
        ttlCache.put(42, "malformed");
        // -----------------------------------------------------------------
        // 2. Retrieve the internal CacheEntry and nullify its `node` field.
        // -----------------------------------------------------------------
        Field cacheMapField = TTLCache.class.getDeclaredField("cacheMap");
        cacheMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ConcurrentMap<Integer, Object> internalMap = (ConcurrentMap<Integer, Object>) cacheMapField.get(ttlCache);
        // this is a CacheEntry instance
        Object entryInstance = internalMap.get(42);
        // TTLCache$CacheEntry
        Class<?> entryClass = entryInstance.getClass();
        Field nodeField = entryClass.getDeclaredField("node");
        nodeField.setAccessible(true);
        // corrupt the entry
        nodeField.set(entryInstance, null);
        // -----------------------------------------------------------------
        // 3. Verify that values() now throws NullPointerException.
        // -----------------------------------------------------------------
        assertThrows(NullPointerException.class, ttlCache::values, "Calling values() when an entry's node is null must throw NullPointerException");
    }
}
