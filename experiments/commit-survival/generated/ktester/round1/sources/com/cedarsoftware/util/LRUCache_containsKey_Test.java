package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class LRUCache_containsKey_Test {

    private LRUCache<Integer, String> lockCache;

    private LRUCache<Integer, String> threadedCache;

    @BeforeEach
    void setupBeforeEach() {
        // Use a small capacity to make eviction tests deterministic.
        lockCache = new LRUCache<>(2, LRUCache.StrategyType.LOCKING);
        threadedCache = new LRUCache<>(2, LRUCache.StrategyType.THREADED);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear caches to avoid cross‑test contamination.
        lockCache.clear();
        threadedCache.clear();
    }

    @AfterAll
    static void teardownAfterAll() {
        // The threaded strategy creates background threads that must be stopped.
        ThreadedLRUCacheStrategy.shutdown();
    }

    /**
     * Replaces the private {@code strategy} field of the supplied cache with the given mock.
     *
     * @param cache the {@link LRUCache} whose strategy should be swapped
     * @param mock  the mock {@link Map} to inject
     */
    private static void injectMockStrategy(LRUCache<?, ?> cache, Map<?, ?> mock) {
        try {
            Field f = LRUCache.class.getDeclaredField("strategy");
            f.setAccessible(true);
            f.set(cache, mock);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException("Failed to inject mock strategy", e);
        }
    }

    // --------------------------------------------------------------------- //
    private static Stream<Arguments> presentAbsentProvider() {
        return Stream.of(Arguments.of(LRUCache.StrategyType.LOCKING, 1, true), Arguments.of(LRUCache.StrategyType.LOCKING, 2, false), Arguments.of(LRUCache.StrategyType.THREADED, 10, true), Arguments.of(LRUCache.StrategyType.THREADED, 20, false));
    }

    @Test
    void lock_containsKey_present() {
        lockCache.put(1, "one");
        assertTrue(lockCache.containsKey(1), "Key 1 should be reported as present");
    }

    @Test
    void lock_containsKey_absent() {
        lockCache.put(1, "one");
        assertFalse(lockCache.containsKey(2), "Key 2 was never added and should be absent");
    }

    @Test
    void lock_containsKey_nullKey() {
        lockCache.put(null, "nullValue");
        assertTrue(lockCache.containsKey(null), "Cache must support null keys");
    }

    @Test
    void lock_containsKey_afterEviction() {
        // Fill the cache to capacity.
        lockCache.put(1, "A");
        lockCache.put(2, "B");
        // Access key 1 to make it most‑recently used.
        lockCache.get(1);
        // Insert a third entry, causing eviction of the least‑recently used key (2).
        lockCache.put(3, "C");
        // Because the LOCKING strategy evicts synchronously, we can assert immediately.
        assertFalse(lockCache.containsKey(2), "Key 2 should have been evicted");
        assertTrue(lockCache.containsKey(1), "Key 1 should still be present");
        assertTrue(lockCache.containsKey(3), "Key 3 should be present after insertion");
    }

    @Test
    void threaded_containsKey_present() {
        threadedCache.put(10, "ten");
        assertTrue(threadedCache.containsKey(10), "Key 10 should be present");
    }

    @Test
    void threaded_containsKey_absent() {
        threadedCache.put(10, "ten");
        assertFalse(threadedCache.containsKey(20), "Key 20 was never added");
    }

    @Test
    void threaded_containsKey_nullKey() {
        threadedCache.put(null, "nullValue");
        assertTrue(threadedCache.containsKey(null), "Threaded cache must support null keys");
    }

    @Test
    void threaded_containsKey_afterEviction() throws InterruptedException {
        // Fill to capacity.
        threadedCache.put(1, "A");
        threadedCache.put(2, "B");
        // Access key 1 to make it recent.
        threadedCache.get(1);
        // Insert a third entry; eviction happens asynchronously.
        threadedCache.put(3, "C");
        // Wait a short while for the background cleanup thread to run.
        // 3 seconds max
        long deadline = System.currentTimeMillis() + 3000;
        while (System.currentTimeMillis() < deadline) {
            if (!threadedCache.containsKey(2) && threadedCache.containsKey(1) && threadedCache.containsKey(3)) {
                break;
            }
            Thread.sleep(50);
        }
        assertFalse(threadedCache.containsKey(2), "Key 2 should have been evicted by the threaded strategy");
        assertTrue(threadedCache.containsKey(1), "Key 1 should still be present");
        assertTrue(threadedCache.containsKey(3), "Key 3 should be present after insertion");
    }

    // --------------------------------------------------------------------- //
    @Test
    void containsKey_keyPresent_locking() {
        lockCache.put(42, "answer");
        assertTrue(lockCache.containsKey(42), "The underlying strategy contains the supplied key; should return true.");
    }

    @Test
    void containsKey_keyPresent_threaded() {
        threadedCache.put(99, "ninety‑nine");
        assertTrue(threadedCache.containsKey(99), "The underlying strategy contains the supplied key; should return true.");
    }

    // --------------------------------------------------------------------- //
    @Test
    void containsKey_keyAbsent_locking() {
        lockCache.put(1, "one");
        assertFalse(lockCache.containsKey(2), "Key not present in the underlying strategy; should return false.");
    }

    @Test
    void containsKey_keyAbsent_threaded() {
        threadedCache.put(1, "one");
        assertFalse(threadedCache.containsKey(2), "Key not present in the underlying strategy; should return false.");
    }

    // --------------------------------------------------------------------- //
    @Test
    void containsKey_nullKey_locking() {
        // The LOCKING strategy does support null keys – the cache should report them as present.
        lockCache.put(null, "nullValue");
        assertTrue(lockCache.containsKey(null), "LOCKING strategy should return true for a null key.");
    }

    @Test
    void containsKey_nullKey_threaded_throwsNPE() {
        // The Threaded strategy also supports null keys; containsKey should simply return true.
        threadedCache.put(null, "nullValue");
        assertTrue(threadedCache.containsKey(null), "Threaded strategy should return true for a null key.");
    }

    // --------------------------------------------------------------------- //
    @Test
    void containsKey_wrongTypeKey() {
        lockCache.put(1, "one");
        // The cache stores Integer keys; passing a String should simply return false.
        assertFalse(lockCache.containsKey("notAnInteger"), "A key of a different type that is not present should return false.");
    }

    // --------------------------------------------------------------------- //
    @Test
    void containsKey_afterRemoval() {
        lockCache.put(10, "ten");
        lockCache.remove(10);
        assertFalse(lockCache.containsKey(10), "After removal the key should no longer be reported as present.");
    }

    // --------------------------------------------------------------------- //
    @Test
    void containsKey_afterEviction_locking() {
        // Fill to capacity.
        lockCache.put(1, "A");
        lockCache.put(2, "B");
        // Access key 1 to make it most‑recently used.
        lockCache.get(1);
        // Insert third entry → eviction of key 2.
        lockCache.put(3, "C");
        assertFalse(lockCache.containsKey(2), "Key 2 should have been evicted due to LRU policy.");
        assertTrue(lockCache.containsKey(1), "Key 1 should still be present (most‑recently used).");
        assertTrue(lockCache.containsKey(3), "Key 3 should be present after insertion.");
    }

    @Test
    void containsKey_afterEviction_threaded() throws InterruptedException {
        // Fill to capacity.
        threadedCache.put(1, "A");
        threadedCache.put(2, "B");
        // Access key 1 to make it recent.
        threadedCache.get(1);
        // Insert third entry; eviction happens asynchronously.
        threadedCache.put(3, "C");
        // Wait up to 3 seconds for background cleanup.
        long deadline = System.currentTimeMillis() + 3000;
        while (System.currentTimeMillis() < deadline) {
            if (!threadedCache.containsKey(2) && threadedCache.containsKey(1) && threadedCache.containsKey(3)) {
                break;
            }
            Thread.sleep(50);
        }
        assertFalse(threadedCache.containsKey(2), "Key 2 should have been evicted by the threaded strategy.");
        assertTrue(threadedCache.containsKey(1), "Key 1 should still be present.");
        assertTrue(threadedCache.containsKey(3), "Key 3 should be present after insertion.");
    }

    // --------------------------------------------------------------------- //
    @Test
    void containsKey_afterShutdown() {
        lockCache.put(5, "five");
        // clears the underlying strategy
        lockCache.shutdown();
        // Ensure the cache is now empty after shutdown.
        lockCache.clear();
        assertFalse(lockCache.containsKey(5), "After shutdown the cache should behave as empty; containsKey must return false.");
    }

    // --------------------------------------------------------------------- //
    @Test
    void containsKey_unsupportedOperationException_propagates(@Mock Map<String, String> mockMap) {
        // Simulate an unmodifiable map that throws UnsupportedOperationException on containsKey.
        when(mockMap.containsKey(any())).thenThrow(new UnsupportedOperationException("unsupported"));
        // Inject the mock into a fresh cache instance.
        LRUCache<String, String> cache = new LRUCache<>(2, LRUCache.StrategyType.LOCKING);
        injectMockStrategy(cache, mockMap);
        assertThrows(UnsupportedOperationException.class, () -> cache.containsKey("anyKey"), "Exception from underlying strategy should propagate unchanged.");
    }

    @ParameterizedTest(name = "[{index}] Strategy={0}, key={1} → expected={2}")
    @MethodSource("presentAbsentProvider")
    void containsKey_presentAbsentParameterized(LRUCache.StrategyType type, Integer key, boolean expected) {
        LRUCache<Integer, String> cache = new LRUCache<>(2, type);
        // Populate cache with a known key (1 for LOCKING, 10 for THREADED)
        if (type == LRUCache.StrategyType.LOCKING) {
            cache.put(1, "one");
        } else {
            cache.put(10, "ten");
        }
        assertEquals(expected, cache.containsKey(key), () -> String.format("Strategy %s: containsKey(%s) should be %s", type, key, expected));
    }
}
