package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.TimeUnit;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.ConcurrentMap;

@ExtendWith(MockitoExtension.class)
class TTLCache_keySet_Test {

    private TTLCache<Integer, String> ttlCache;

    /**
     * Initialise a fresh cache before each test. The chosen TTL (1000 ms) and
     * cleanup interval (200 ms) give us deterministic behaviour while keeping
     * the test run fast.
     */
    @BeforeEach
    void setupBeforeEach() {
        ttlCache = new TTLCache<>(1000, -1, 200);
    }

    /**
     * Clear the cache after each test to avoid cross‑test contamination.
     */
    @AfterEach
    void teardownAfterEach() {
        if (ttlCache != null) {
            ttlCache.clear();
        }
    }

    /**
     * Shut down the background purge thread once all tests have finished.
     */
    @AfterAll
    static void teardownAfterAll() {
        TTLCache.shutdown();
    }

    @Test
    void keySetContainsAllInsertedKeys() {
        ttlCache.put(1, "A");
        ttlCache.put(2, "B");
        ttlCache.put(3, "C");
        Set<Integer> keys = ttlCache.keySet();
        assertEquals(3, keys.size(), "keySet should contain exactly three keys");
        assertTrue(keys.contains(1), "keySet should contain key 1");
        assertTrue(keys.contains(2), "keySet should contain key 2");
        assertTrue(keys.contains(3), "keySet should contain key 3");
    }

    @Test
    void keySetReflectsRemovedEntries() {
        ttlCache.put(10, "X");
        ttlCache.put(20, "Y");
        ttlCache.put(30, "Z");
        // Remove one entry and check the key set.
        ttlCache.remove(20);
        Set<Integer> keys = ttlCache.keySet();
        assertEquals(2, keys.size(), "keySet should contain two keys after removal");
        assertTrue(keys.contains(10));
        assertTrue(keys.contains(30));
        assertFalse(keys.contains(20), "Removed key must not appear in keySet");
    }

    @Test
    void keySetIsEmptyAfterAllEntriesExpire() throws InterruptedException {
        // Very short TTL so that entries expire quickly.
        TTLCache<Integer, String> shortTtlCache = new TTLCache<>(200, -1, 50);
        shortTtlCache.put(1, "A");
        shortTtlCache.put(2, "B");
        // Wait longer than the TTL to ensure expiration.
        TimeUnit.MILLISECONDS.sleep(300);
        Set<Integer> keys = shortTtlCache.keySet();
        assertTrue(keys.isEmpty(), "keySet should be empty after all entries have expired");
        // Clean up the temporary cache instance.
        shortTtlCache.clear();
    }

    @Test
    void keySetEmptyCache() {
        // No entries have been added.
        Set<Integer> keys = ttlCache.keySet();
        assertTrue(keys.isEmpty(), "A newly created cache should return an empty key set");
    }

    @Test
    void keySetSingleEntry() {
        // using hashCode as Integer key
        ttlCache.put("alpha".hashCode(), "1");
        Set<Integer> keys = ttlCache.keySet();
        assertEquals(1, keys.size(), "keySet should contain exactly one key");
        assertTrue(keys.contains("alpha".hashCode()), "keySet must contain the inserted key");
    }

    @Test
    void keySetMultipleEntries() {
        ttlCache.put("one".hashCode(), "1");
        ttlCache.put("two".hashCode(), "2");
        ttlCache.put("three".hashCode(), "3");
        Set<Integer> keys = ttlCache.keySet();
        Set<Integer> expected = new HashSet<>(Arrays.asList("one".hashCode(), "two".hashCode(), "three".hashCode()));
        assertEquals(expected, keys, "keySet must contain all inserted keys (order irrelevant)");
    }

    @Test
    void keySetDuplicateKeys() {
        ttlCache.put("dup".hashCode(), "first");
        // should replace the first value
        ttlCache.put("dup".hashCode(), "second");
        Set<Integer> keys = ttlCache.keySet();
        assertEquals(1, keys.size(), "Duplicate key insertion must not create extra keys");
        assertTrue(keys.contains("dup".hashCode()), "The duplicate key must still be present");
    }

    @Test
    void keySetAfterRemoval() {
        ttlCache.put("keep".hashCode(), "keepValue");
        ttlCache.put("remove".hashCode(), "removeValue");
        ttlCache.remove("remove".hashCode());
        Set<Integer> keys = ttlCache.keySet();
        assertEquals(1, keys.size(), "After removal only one key should remain");
        assertTrue(keys.contains("keep".hashCode()));
        assertFalse(keys.contains("remove".hashCode()));
    }

    @Test
    void keySetWithNullKey() {
        // TTLCache supports null keys via a sentinel, so this should be allowed.
        ttlCache.put(null, "nullValue");
        Set<Integer> keys = ttlCache.keySet();
        assertEquals(1, keys.size(), "Cache with a null key should report one key");
        assertTrue(keys.contains(null), "The key set must contain the null key");
    }

    @Test
    void keySetNullCacheEntry() throws Exception {
        // Obtain the private cacheMap field via reflection.
        Field mapField = TTLCache.class.getDeclaredField("cacheMap");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ConcurrentMap<Integer, Object> map = (ConcurrentMap<Integer, Object>) mapField.get(ttlCache);
        // Insert a null CacheEntry for a dummy key.
        map.put(999, null);
        // Expect a NullPointerException when keySet() iterates over the null entry.
        assertThrows(NullPointerException.class, () -> ttlCache.keySet(), "Iterating over a null CacheEntry should throw NPE");
    }

    @Test
    void keySetEntryWithNullNode() throws Exception {
        // Obtain the private cacheMap field via reflection.
        Field mapField = TTLCache.class.getDeclaredField("cacheMap");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ConcurrentMap<Integer, Object> map = (ConcurrentMap<Integer, Object>) mapField.get(ttlCache);
        // Create a mock CacheEntry whose 'node' field is null.
        Class<?> cacheEntryClass = Class.forName("com.cedarsoftware.util.TTLCache$CacheEntry");
        Object mockEntry = Mockito.mock(cacheEntryClass);
        // Use reflection to set the private 'node' field to null.
        Field nodeField = cacheEntryClass.getDeclaredField("node");
        nodeField.setAccessible(true);
        nodeField.set(mockEntry, null);
        // Insert the malformed entry into the map.
        map.put(123, mockEntry);
        // Expect a NullPointerException when keySet() dereferences entry.node.key.
        assertThrows(NullPointerException.class, () -> ttlCache.keySet(), "CacheEntry with null node should cause NPE during keySet()");
    }
}
