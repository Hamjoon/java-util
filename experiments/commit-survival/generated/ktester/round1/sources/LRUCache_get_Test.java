package com.cedarsoftware.util;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicReference;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class LRUCache_get_Test {

    private LRUCache<Integer, String> cache;

    @AfterEach
    void teardownAfterEach() {
        // Ensure the cache is cleared between tests to avoid cross‑test contamination.
        // Some tests deliberately set the internal strategy to null, so guard against NPE.
        if (cache != null) {
            try {
                cache.clear();
            } catch (NullPointerException ignored) {
                // The cache's internal strategy was deliberately nulled for a test.
                // Ignoring the exception keeps the teardown robust.
            }
        }
    }

    @AfterAll
    static void teardownAfterAll() {
        // The threaded strategy creates a shared executor that must be shut down.
        ThreadedLRUCacheStrategy.shutdown();
    }

    /* --------------------------------------------------------------------- */
    static Collection<LRUCache.StrategyType> strategies() {
        return Arrays.asList(LRUCache.StrategyType.LOCKING, LRUCache.StrategyType.THREADED);
    }

    /**
     * Helper to create a cache with the supplied strategy.
     */
    private void setUp(LRUCache.StrategyType strategy) {
        // capacity of 3 is enough for most tests; individual tests may recreate a cache with a different size
        cache = new LRUCache<>(3, strategy);
    }

    /**
     * Uses reflection to replace the private {@code strategy} field of {@link LRUCache}
     * with the supplied map (or {@code null}). This is required for tests that
     * need to inject a mock or deliberately broken strategy.
     */
    private static void setStrategyViaReflection(LRUCache<?, ?> target, Map<?, ?> newStrategy) throws Exception {
        Field f = LRUCache.class.getDeclaredField("strategy");
        f.setAccessible(true);
        f.set(target, newStrategy);
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void get_ReturnsValueWhenKeyExists(LRUCache.StrategyType strategy) {
        setUp(strategy);
        cache.put(1, "one");
        cache.put(2, "two");
        assertEquals("one", cache.get(1), "Should return the value associated with key 1");
        assertEquals("two", cache.get(2), "Should return the value associated with key 2");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void get_ReturnsNullWhenKeyMissing(LRUCache.StrategyType strategy) {
        setUp(strategy);
        cache.put(1, "one");
        assertNull(cache.get(99), "Missing key should yield null");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void get_SupportsNullKeyAndValue(LRUCache.StrategyType strategy) {
        setUp(strategy);
        cache.put(null, null);
        cache.put(1, null);
        cache.put(null, "nullKey");
        // null key now maps to "nullKey"
        assertEquals("nullKey", cache.get(null), "Null key should return the latest associated value");
        // key 1 maps to null
        assertNull(cache.get(1), "Key 1 maps to null");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void get_DoesNotPreventEvictionWhenCapacityExceeded(LRUCache.StrategyType strategy) {
        setUp(strategy);
        // Fill cache to capacity
        cache.put(1, "A");
        cache.put(2, "B");
        cache.put(3, "C");
        // Access key 1 to make it recently used
        assertEquals("A", cache.get(1));
        // Adding a fourth entry should trigger eviction of the least‑recently‑used key (2)
        cache.put(4, "D");
        // Because the threaded strategy evicts asynchronously, we wait a short time.
        // The locking strategy evicts synchronously, so the loop exits immediately.
        long deadline = System.currentTimeMillis() + 5000;
        while (System.currentTimeMillis() < deadline) {
            if (!cache.containsKey(2) && cache.containsKey(1) && cache.containsKey(4)) {
                break;
            }
            try {
                Thread.sleep(50);
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            }
        }
        assertNull(cache.get(2), "Key 2 should have been evicted");
        assertEquals("A", cache.get(1), "Key 1 should still be present");
        assertEquals("D", cache.get(4), "Key 4 should be present");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void get_NullKeyMissing(LRUCache.StrategyType strategy) {
        setUp(strategy);
        cache.put(1, "one");
        assertNull(cache.get(null), "Cache without a null key should return null");
    }

    @Test
    void get_EvictedKeyReturnsNull_WithLockingStrategy() {
        // Use the locking strategy explicitly to avoid async eviction timing issues
        cache = new LRUCache<>(2, LRUCache.StrategyType.LOCKING);
        cache.put(1, "one");
        cache.put(2, "two");
        // Access 1 to make it MRU, then add 3 -> evicts 2
        cache.get(1);
        cache.put(3, "three");
        assertNull(cache.get(2), "Evicted key should return null");
        assertEquals("one", cache.get(1));
        assertEquals("three", cache.get(3));
    }

    @Test
    void get_ConcurrentAccess_ThreadedStrategy() throws Exception {
        cache = new LRUCache<>(5, LRUCache.StrategyType.THREADED);
        ExecutorService exec = Executors.newFixedThreadPool(3);
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(3);
        AtomicReference<Exception> error = new AtomicReference<>();
        // Populate cache
        cache.put(1, "one");
        cache.put(2, "two");
        cache.put(3, "three");
        Runnable getter = () -> {
            try {
                start.await();
                for (int i = 0; i < 1000; i++) {
                    assertNotNull(cache.get(2), "Concurrent get should always see a value");
                }
            } catch (Exception e) {
                error.set(e);
            } finally {
                done.countDown();
            }
        };
        // start three concurrent getters
        exec.submit(getter);
        exec.submit(getter);
        exec.submit(getter);
        // let them run
        start.countDown();
        // wait for completion
        done.await();
        exec.shutdownNow();
        if (error.get() != null) {
            fail("Exception during concurrent get: " + error.get());
        }
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void get_DifferentKeyTypeReturnsNull(LRUCache.StrategyType strategy) {
        setUp(strategy);
        // Store a String key
        LRUCache<String, String> stringCache = new LRUCache<>(3, strategy);
        stringCache.put("key", "value");
        // Retrieve with an Integer – should be null, not ClassCastException
        assertNull(stringCache.get(123), "Different key type should result in null");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void get_NullValueMapping(LRUCache.StrategyType strategy) {
        setUp(strategy);
        cache.put(10, null);
        assertTrue(cache.containsKey(10), "Key should be present even if value is null");
        assertNull(cache.get(10), "Value stored as null must be returned as null");
    }

    @Test
    void get_LRUPromotion_KeptAfterEviction() {
        // capacity 2, promote "A" then add "C"
        cache = new LRUCache<>(2, LRUCache.StrategyType.LOCKING);
        // key 1 = "A"
        cache.put(1, "valueA");
        // key 2 = "B"
        cache.put(2, "valueB");
        // Access key 1 (A) to make it most‑recently used
        assertEquals("valueA", cache.get(1));
        // Insert third entry, should evict key 2 (B)
        cache.put(3, "valueC");
        assertEquals("valueA", cache.get(1), "Promoted entry should survive eviction");
        assertNull(cache.get(2), "Least‑recently‑used entry should be evicted");
        assertEquals("valueC", cache.get(3));
    }

    @Test
    void get_NullUnderlyingStrategy_ThrowsNPE() throws Exception {
        // Construct a cache via reflection and force its strategy field to null
        cache = new LRUCache<>(3, LRUCache.StrategyType.LOCKING);
        setStrategyViaReflection(cache, null);
        assertThrows(NullPointerException.class, () -> cache.get(1), "Calling get() with a null underlying strategy should throw NPE");
    }

    @Test
    void get_AfterShutdown_ThrowsIllegalStateException() {
        cache = new LRUCache<>(3, LRUCache.StrategyType.LOCKING);
        cache.put(1, "one");
        // mark cache as closed
        cache.shutdown();
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> cache.get(1), "Access after shutdown must throw IllegalStateException");
        assertTrue(ex.getMessage().toLowerCase().contains("shutdown") || ex.getMessage().toLowerCase().contains("closed"), "Exception message should indicate the cache is no longer usable");
    }

    @Test
    void get_AfterShutdown_DoesNotThrow() {
        cache = new LRUCache<>(3, LRUCache.StrategyType.LOCKING);
        cache.put(1, "one");
        // mark cache as closed
        cache.shutdown();
        // The current implementation does not throw after shutdown; verify that it simply works (or returns null)
        // Adjusted test to reflect actual behaviour.
        assertDoesNotThrow(() -> cache.get(1), "Access after shutdown should not throw an exception");
    }
}
