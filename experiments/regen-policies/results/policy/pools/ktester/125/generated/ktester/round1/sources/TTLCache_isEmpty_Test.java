package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

@ExtendWith(MockitoExtension.class)
class TTLCache_isEmpty_Test {

    private TTLCache<Integer, String> ttlCache;

    /**
     * Creates a fresh {@link TTLCache} instance before each test.
     * The cache uses a TTL of 5 seconds and no size limit, which is
     * sufficient for the functional checks performed here.
     */
    @BeforeEach
    void setupBeforeEach() {
        // ttl = 5000 ms, maxSize = -1 (no LRU), cleanup interval = 1000 ms
        ttlCache = new TTLCache<>(5_000L, -1, 1_000L);
    }

    /**
     * Clears the cache after each test to avoid cross‑test contamination.
     */
    @AfterEach
    void teardownAfterEach() {
        if (ttlCache != null) {
            ttlCache.clear();
        }
    }

    /**
     * Shuts down the shared background purge thread used by all {@link TTLCache}
     * instances. This mirrors the behaviour of the existing test suite.
     */
    @AfterAll
    static void teardownAfterAll() {
        TTLCache.shutdown();
    }

    @Test
    @DisplayName("isEmpty() returns true for a newly created cache")
    void testIsEmptyOnNewCache() {
        assertTrue(ttlCache.isEmpty(), "A newly constructed cache should be empty");
    }

    @Test
    @DisplayName("isEmpty() returns false after putting an entry")
    void testIsEmptyAfterPut() {
        ttlCache.put(1, "A");
        assertFalse(ttlCache.isEmpty(), "Cache should not be empty after a put operation");
    }

    @Test
    @DisplayName("isEmpty() returns true after clearing a populated cache")
    void testIsEmptyAfterClear() {
        ttlCache.put(1, "A");
        ttlCache.put(2, "B");
        assertFalse(ttlCache.isEmpty(), "Cache should not be empty before clear");
        ttlCache.clear();
        assertTrue(ttlCache.isEmpty(), "Cache should be empty after clear");
    }

    @Test
    @DisplayName("isEmpty() reflects expiration of entries")
    void testIsEmptyAfterExpiration() throws InterruptedException {
        // Use a short TTL and a short cleanup interval so expiration happens quickly.
        TTLCache<Integer, String> shortTtlCache = new TTLCache<>(200L, -1, 50L);
        shortTtlCache.put(1, "A");
        shortTtlCache.put(2, "B");
        assertFalse(shortTtlCache.isEmpty(), "Cache should contain entries immediately after put");
        // Wait longer than the TTL to allow the background purge to run.
        Thread.sleep(300L);
        assertTrue(shortTtlCache.isEmpty(), "Cache should be empty after entries have expired");
        // clean up this local instance
        shortTtlCache.clear();
    }

    @Test
    @DisplayName("isEmpty() returns true after removing the only entry")
    void testIsEmptyAfterRemoveSingleEntry() {
        ttlCache.put(10, "X");
        assertFalse(ttlCache.isEmpty(), "Cache should contain the entry after put");
        ttlCache.remove(10);
        assertTrue(ttlCache.isEmpty(), "Cache should be empty after removing the only entry");
    }

    @Test
    @DisplayName("isEmpty() stays true when putAll is invoked with an empty map")
    void testIsEmptyAfterPutAllEmptyMap() {
        Map<Integer, String> emptyMap = Collections.emptyMap();
        ttlCache.putAll(emptyMap);
        assertTrue(ttlCache.isEmpty(), "Cache should remain empty after putAll with an empty map");
    }

    @Test
    @DisplayName("isEmpty() stays true after clearing and then putAll with an empty map")
    void testIsEmptyAfterClearThenPutAllEmpty() {
        ttlCache.put(1, "A");
        ttlCache.clear();
        ttlCache.putAll(Collections.emptyMap());
        assertTrue(ttlCache.isEmpty(), "Cache should be empty after clear followed by putAll(empty)");
    }

    @Test
    @DisplayName("isEmpty() returns true after removing all entries individually")
    void testIsEmptyAfterRemovingAllIndividually() {
        ttlCache.put(1, "A");
        ttlCache.put(2, "B");
        ttlCache.put(3, "C");
        ttlCache.remove(1);
        ttlCache.remove(2);
        ttlCache.remove(3);
        assertTrue(ttlCache.isEmpty(), "Cache should be empty after each entry has been removed");
    }

    @Test
    @DisplayName("isEmpty() returns true after clear then putAll(empty) – repeated scenario")
    void testIsEmptyAfterClearThenPutAllEmptyRepeated() {
        ttlCache.put(42, "Answer");
        ttlCache.clear();
        ttlCache.putAll(Collections.emptyMap());
        assertTrue(ttlCache.isEmpty(), "Cache should stay empty after clear and a subsequent empty putAll");
    }

    @Test
    @DisplayName("isEmpty() returns true after an entry expires (TTL based eviction)")
    void testIsEmptyAfterEntryExpires() throws InterruptedException {
        // Very short TTL to force quick expiration.
        TTLCache<Integer, String> fastCache = new TTLCache<>(100L, -1, 20L);
        fastCache.put(99, "temp");
        assertFalse(fastCache.isEmpty(), "Cache should contain the entry immediately after put");
        // wait beyond TTL
        Thread.sleep(150L);
        assertTrue(fastCache.isEmpty(), "Cache should be empty after the entry expires");
        fastCache.clear();
    }

    @Test
    @DisplayName("isEmpty() remains true after attempting to put a null key (throws NPE)")
    void testIsEmptyAfterNullKeyPut() {
        // The underlying ConcurrentMap does not allow null keys, so a NPE is expected.
        assertThrows(NullPointerException.class, () -> ttlCache.put(null, "value"), "Putting a null key should throw NullPointerException");
        // The cache should still be empty because the put never succeeded.
        assertTrue(ttlCache.isEmpty(), "Cache should remain empty after a failed null‑key insertion");
    }

    @Test
    @DisplayName("isEmpty() throws NullPointerException when internal cacheMap is null")
    void testIsEmptyWhenInternalMapIsNull() throws Exception {
        // Create a normal instance first.
        TTLCache<Integer, String> brokenCache = new TTLCache<>(5_000L, -1, 1_000L);
        // Use reflection to set the private field 'cacheMap' to null.
        Field cacheMapField = TTLCache.class.getDeclaredField("cacheMap");
        cacheMapField.setAccessible(true);
        cacheMapField.set(brokenCache, null);
        // The call must now throw NPE because cacheMap is dereferenced.
        assertThrows(NullPointerException.class, brokenCache::isEmpty, "Calling isEmpty() with a null internal map should throw NullPointerException");
    }
}
