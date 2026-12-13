package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.*;

@ExtendWith(MockitoExtension.class)
class TTLCache_size_Test {

    private TTLCache<Integer, String> ttlCache;

    /* -------------------------------------------------------------
     *  Per‑test lifecycle
     * ------------------------------------------------------------- */
    @BeforeEach
    void setupBeforeEach() {
        // Use a long TTL so that entries do not expire during the normal tests.
        ttlCache = new TTLCache<>(10_000, -1);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the cache to avoid cross‑test contamination.
        if (ttlCache != null) {
            ttlCache.clear();
        }
    }

    @AfterAll
    static void teardownAfterAll() {
        // Ensure the background purge thread is stopped after the whole test suite.
        TTLCache.shutdown();
    }

    @Test
    void size_isZeroOnNewCache() {
        assertEquals(0, ttlCache.size(), "A newly created cache should have size 0");
    }

    @Test
    void size_reflectsNumberOfPutEntries() {
        ttlCache.put(1, "A");
        ttlCache.put(2, "B");
        ttlCache.put(3, "C");
        assertEquals(3, ttlCache.size(), "Size should match the number of distinct entries put");
    }

    @Test
    void size_decreasesAfterRemove() {
        ttlCache.put(1, "A");
        ttlCache.put(2, "B");
        ttlCache.put(3, "C");
        assertEquals(3, ttlCache.size());
        ttlCache.remove(2);
        assertEquals(2, ttlCache.size(), "Size should decrease after an entry is removed");
        assertNull(ttlCache.get(2), "Removed key should return null");
    }

    @Test
    void size_becomesZeroAfterAllEntriesExpire() throws InterruptedException {
        // Small TTL and a short cleanup interval so expiration happens quickly.
        ttlCache = new TTLCache<>(200, -1, 50);
        ttlCache.put(1, "A");
        ttlCache.put(2, "B");
        ttlCache.put(3, "C");
        assertEquals(3, ttlCache.size(), "Cache should contain three entries before expiration");
        // Wait longer than the TTL to allow the purge task to run.
        Thread.sleep(300);
        assertEquals(0, ttlCache.size(), "All entries should have expired and size must be zero");
        assertTrue(ttlCache.isEmpty(), "Cache should report empty after expiration");
    }

    @Test
    void size_isUnaffectedByDuplicatePutForSameKey() {
        ttlCache.put(1, "A");
        // replace value for the same key
        ttlCache.put(1, "B");
        assertEquals(1, ttlCache.size(), "Putting a value for an existing key should not increase size");
        assertEquals("B", ttlCache.get(1), "Value should be updated to the latest put");
    }

    @Test
    void size_isZeroAfterClear() {
        ttlCache.put(10, "X");
        ttlCache.put(20, "Y");
        assertEquals(2, ttlCache.size(), "Pre‑condition: cache should contain two entries");
        ttlCache.clear();
        assertEquals(0, ttlCache.size(), "Calling clear() must reset size to zero");
        assertTrue(ttlCache.isEmpty(), "Cache should report empty after clear()");
    }

    @Test
    void size_reflectsPutAllEntries() {
        Map<Integer, String> source = new HashMap<>();
        source.put(1, "A");
        source.put(2, "B");
        source.put(3, "C");
        source.put(4, "D");
        source.put(5, "E");
        ttlCache.putAll(source);
        assertEquals(5, ttlCache.size(), "putAll() should add all entries from the supplied map");
        // Verify a couple of values to ensure they were really stored.
        assertEquals("A", ttlCache.get(1));
        assertEquals("E", ttlCache.get(5));
    }

    @Test
    void size_isZeroAfterPutAllThenClear() {
        Map<Integer, String> source = new HashMap<>();
        source.put(1, "A");
        source.put(2, "B");
        ttlCache.putAll(source);
        assertEquals(2, ttlCache.size());
        ttlCache.clear();
        assertEquals(0, ttlCache.size(), "Size must return to zero after clear()");
    }

    @Test
    void size_unchangedWhenRemovingNonExistentKey() {
        ttlCache.put(1, "A");
        ttlCache.put(2, "B");
        assertEquals(2, ttlCache.size());
        // Attempt to remove a key that was never added.
        ttlCache.remove(99);
        assertEquals(2, ttlCache.size(), "Removing a non‑existent key must not affect size");
    }

    @Test
    void size_throwsNullPointerExceptionOnNullKeyInsertion() {
        // ConcurrentMap does not allow null keys – TTLCache should propagate the NPE.
        assertThrows(NullPointerException.class, () -> ttlCache.put(null, "nullValue"), "Putting a null key must throw NullPointerException");
        assertEquals(0, ttlCache.size(), "Cache size must remain zero after failed null‑key insertion");
    }

    @Test
    void size_concurrentPutsYieldCorrectTotal() throws InterruptedException, ExecutionException {
        final int threadCount = 10;
        final int keysPerThread = 10;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        Callable<Void> task = () -> {
            for (int i = 0; i < keysPerThread; i++) {
                int key = (int) (Thread.currentThread().getId() * 1000 + i);
                ttlCache.put(key, "V" + key);
            }
            return null;
        };
        // Submit tasks and wait for completion.
        Future<Void>[] futures = new Future[threadCount];
        for (int i = 0; i < threadCount; i++) {
            futures[i] = executor.submit(task);
        }
        for (Future<Void> f : futures) {
            // re‑throw any exception
            f.get();
        }
        executor.shutdown();
        assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS), "Executor should shut down cleanly");
        assertEquals(threadCount * keysPerThread, ttlCache.size(), "After concurrent puts, size must equal total distinct keys inserted");
    }

    @Test
    void size_throwsNullPointerExceptionWhenInternalMapIsNull() throws Exception {
        // Use reflection to set the private cacheMap field to null.
        Field mapField = TTLCache.class.getDeclaredField("cacheMap");
        mapField.setAccessible(true);
        mapField.set(ttlCache, null);
        // The size() implementation directly calls cacheMap.size(), so a NPE is expected.
        assertThrows(NullPointerException.class, ttlCache::size, "Invoking size() when internal cacheMap is null must throw NullPointerException");
    }
}
