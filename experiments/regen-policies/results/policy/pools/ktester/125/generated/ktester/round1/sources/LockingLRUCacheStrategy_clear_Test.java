package com.cedarsoftware.util.cache;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class LockingLRUCacheStrategy_clear_Test {

    private static final int CAPACITY = 5;

    private LockingLRUCacheStrategy<String, Integer> cache;

    /**
     * Simple holder for a key/value pair used by the parameterised tests.
     */
    private static final class KV {

        final String key;

        final Integer value;

        KV(String key, Integer value) {
            this.key = key;
            this.value = value;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh cache for each test to guarantee isolation.
        cache = new LockingLRUCacheStrategy<>(CAPACITY);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the cache reference is cleared after each test.
        cache = null;
    }

    /**
     * Populates the cache with the supplied key/value pairs.
     */
    private void putAll(KV... entries) {
        for (KV e : entries) {
            cache.put(e.key, e.value);
        }
    }

    /**
     * Returns a stream of arguments for the {@code clearIdempotent} test.
     */
    private static Stream<Arguments> idempotentArguments() {
        return Stream.of(// case: empty cache, clear twice
        Arguments.of(Collections.emptyList(), 0, true, "Empty cache cleared twice"), // case: single entry, clear twice
        Arguments.of(List.of(new KV("X", 42)), 0, true, "Cache with one entry cleared twice"));
    }

    @Test
    void clear_RemovesAllEntries_AndCacheIsEmpty() {
        // given: a cache populated with a few entries
        cache.put("one", 1);
        cache.put("two", 2);
        cache.put("three", 3);
        assertEquals(3, cache.size(), "pre‑condition: cache should contain three entries");
        assertFalse(cache.isEmpty(), "pre‑condition: cache should not be empty");
        assertEquals(1, cache.get("one"));
        assertEquals(2, cache.get("two"));
        assertEquals(3, cache.get("three"));
        // when: clear is invoked
        cache.clear();
        // then: the cache reports empty and all look‑ups return null
        assertTrue(cache.isEmpty(), "cache should be empty after clear");
        assertEquals(0, cache.size(), "size should be zero after clear");
        assertNull(cache.get("one"));
        assertNull(cache.get("two"));
        assertNull(cache.get("three"));
        assertFalse(cache.containsKey("one"));
        assertFalse(cache.containsValue(1));
    }

    @Test
    void clear_OnAlreadyEmptyCache_IsIdempotent() {
        // given: an empty cache
        assertTrue(cache.isEmpty(), "pre‑condition: cache starts empty");
        assertEquals(0, cache.size());
        // when: clear is called on the empty cache
        cache.clear();
        // then: cache remains empty and no exception is thrown
        assertTrue(cache.isEmpty(), "cache should remain empty after clear");
        assertEquals(0, cache.size());
    }

    @Test
    void clear_AllowsCacheToBeReusedAfterwards() {
        // given: a cache with entries, then cleared
        cache.put("alpha", 10);
        cache.put("beta", 20);
        cache.clear();
        // when: new entries are added after clear
        cache.put("gamma", 30);
        cache.put("delta", 40);
        // then: the new entries are present and behave like a fresh cache
        assertEquals(2, cache.size());
        assertFalse(cache.isEmpty());
        assertEquals(30, cache.get("gamma"));
        assertEquals(40, cache.get("delta"));
        assertNull(cache.get("alpha"));
        assertNull(cache.get("beta"));
    }

    @Test
    void clear_DoesNotThrowWhenConcurrentAccessOccurs() {
        // This test ensures that clear does not dead‑lock when other threads are
        // performing reads. We simulate a simple concurrent scenario without
        // needing advanced concurrency utilities.
        // given: populate the cache
        cache.put("k1", 100);
        cache.put("k2", 200);
        // when: another thread reads while the main thread clears
        Thread reader = new Thread(() -> {
            // Repeatedly read; any exception would cause the test to fail.
            for (int i = 0; i < 1000; i++) {
                cache.get("k1");
                cache.containsKey("k2");
                cache.size();
            }
        });
        reader.start();
        // clear while the reader thread is active
        cache.clear();
        // then: ensure the clear completed and the cache is empty
        assertTrue(cache.isEmpty());
        assertEquals(0, cache.size());
        // wait for the reader to finish to avoid test leakage
        try {
            reader.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            fail("Reader thread was interrupted");
        }
    }

    /**
     * Group: clearEmptyCache
     *
     * <p>Calling {@code clear()} on a newly created cache that has never stored any
     * entries should leave the cache empty without throwing exceptions.</p>
     */
    @Test
    void clearEmptyCache() {
        // pre‑condition: cache is freshly created and therefore empty
        assertTrue(cache.isEmpty(), "Cache should start empty");
        assertEquals(0, cache.size(), "Cache size should be zero");
        // when
        cache.clear();
        // then
        assertTrue(cache.isEmpty(), "Cache must remain empty after clear");
        assertEquals(0, cache.size(), "Cache size must stay zero after clear");
    }

    /**
     * Group: clearNonEmptyCache
     *
     * <p>Populate the cache with several entries, invoke {@code clear()}, and verify
     * that all entries are removed, size becomes 0, {@code isEmpty()} returns true,
     * and subsequent lookups return {@code null}.</p>
     */
    @Test
    void clearNonEmptyCache() {
        // given: three entries
        putAll(new KV("A", 1), new KV("B", 2), new KV("C", 3));
        assertEquals(3, cache.size(), "Pre‑condition: cache should contain three entries");
        assertFalse(cache.isEmpty(), "Pre‑condition: cache should not be empty");
        assertEquals(1, cache.get("A"));
        assertEquals(2, cache.get("B"));
        assertEquals(3, cache.get("C"));
        // when
        cache.clear();
        // then
        assertTrue(cache.isEmpty(), "Cache should be empty after clear");
        assertEquals(0, cache.size(), "Size should be zero after clear");
        assertNull(cache.get("A"), "Lookup after clear must return null");
        assertFalse(cache.containsKey("B"), "containsKey must be false after clear");
        assertFalse(cache.containsValue(3), "containsValue must be false after clear");
    }

    /**
     * Group: clearIdempotent
     *
     * <p>Two scenarios are covered:
     * <ul>
     *   <li>Calling {@code clear()} twice on an already empty cache.</li>
     *   <li>Calling {@code clear()} twice after a single entry has been added.</li>
     * </ul>
     * The operation must be idempotent – the cache stays empty and no exception is thrown.</p>
     */
    @ParameterizedTest(name = "{3}")
    @MethodSource("idempotentArguments")
    void clearIdempotent(List<KV> initialEntries, int expectedSizeAfterClear, boolean expectedEmptyAfterClear, String description) {
        // given: optional initial entries
        if (!initialEntries.isEmpty()) {
            initialEntries.forEach(e -> cache.put(e.key, e.value));
        }
        // first clear (may be a no‑op)
        cache.clear();
        // second clear – the operation under test
        cache.clear();
        // then
        assertEquals(expectedSizeAfterClear, cache.size(), "Cache size after two clears should match expectation");
        assertEquals(expectedEmptyAfterClear, cache.isEmpty(), "Cache emptiness after two clears should match expectation");
    }

    /**
     * Group: clearThreadSafety
     *
     * <p>Populate the cache and start several threads that each invoke {@code clear()}
     * simultaneously. After all threads finish, the cache must be empty and no
     * thread should have been blocked indefinitely (i.e., no deadlock).</p>
     */
    @Test
    void clearThreadSafety() throws InterruptedException {
        // given: populate the cache with a few entries
        putAll(new KV("K1", 10), new KV("K2", 20), new KV("K3", 30));
        int threadCount = 5;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threadCount);
        // each thread will wait on startLatch, then call clear()
        for (int i = 0; i < threadCount; i++) {
            executor.submit(() -> {
                try {
                    // ensure all threads start clear at the same time
                    startLatch.await();
                    cache.clear();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    doneLatch.countDown();
                }
            });
        }
        // when: release all threads to run clear concurrently
        startLatch.countDown();
        // wait for all threads to finish (with a reasonable timeout)
        assertTrue(doneLatch.await(5, TimeUnit.SECONDS), "All clear‑invoking threads should finish without deadlock");
        // then: cache must be empty
        assertTrue(cache.isEmpty(), "Cache should be empty after concurrent clears");
        assertEquals(0, cache.size(), "Cache size must be zero after concurrent clears");
        executor.shutdownNow();
    }

    /**
     * Group: clearAfterPutAndRemove
     *
     * <p>Perform a mix of {@code put} and {@code remove} operations, then call
     * {@code clear()} and verify that the cache is completely empty.</p>
     */
    @Test
    void clearAfterPutAndRemove() {
        // given: put two entries and remove one of them
        cache.put("M", 100);
        cache.put("N", 200);
        assertEquals(2, cache.size(), "Cache should contain two entries before removal");
        cache.remove("M");
        assertEquals(1, cache.size(), "Cache should contain one entry after removal");
        assertFalse(cache.containsKey("M"), "Key 'M' should have been removed");
        // when: clear the cache
        cache.clear();
        // then: cache must be empty and contain no residual state
        assertTrue(cache.isEmpty(), "Cache should be empty after clear");
        assertEquals(0, cache.size(), "Size should be zero after clear");
        assertFalse(cache.containsKey("N"), "Key 'N' must not be present after clear");
        assertNull(cache.get("N"), "Lookup for 'N' must return null after clear");
    }
}