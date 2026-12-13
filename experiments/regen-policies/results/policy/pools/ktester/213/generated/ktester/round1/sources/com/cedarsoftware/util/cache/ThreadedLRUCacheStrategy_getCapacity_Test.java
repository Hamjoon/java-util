package com.cedarsoftware.util.cache;

import java.util.Map;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.provider.CsvSource;
import java.util.HashMap;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.params.ParameterizedTest;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ThreadedLRUCacheStrategy_getCapacity_Test {

    /**
     * Instance under test – created fresh for each test method.
     */
    private ThreadedLRUCacheStrategy<String, Integer> cache;

    /**
     * Common valid parameters used for constructing the cache.
     */
    private static final int VALID_CAPACITY = 5;

    private static final int VALID_CLEANUP_DELAY_MILLIS = 50;

    /**
     * The maximum number of entries the cache is allowed to hold.
     */
    private final int capacity;

    /**
     * Minimum allowed cleanup delay (ms).
     */
    private static final int MIN_CLEANUP_DELAY_MILLIS = 10;

    /**
     * Delay between cleanup runs (ms).
     */
    private final int cleanupDelayMillis;

    /**
     * Underlying storage.
     */
//     private final ConcurrentHashMap<K, V> map = new ConcurrentHashMap<>();

    /**
     * Shared scheduler for all cache instances.
     */
    private static final ScheduledExecutorService SCHEDULER = Executors.newSingleThreadScheduledExecutor();

    @BeforeEach
    void setupBeforeEach() {
        // Fresh cache for each test that relies on the default capacity.
        cache = new ThreadedLRUCacheStrategy<>(VALID_CAPACITY, VALID_CLEANUP_DELAY_MILLIS);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the cache to avoid side‑effects between tests.
        if (cache != null) {
            cache.clear();
        }
    }

    /**
     * @return the maximum number of entries in the cache (as supplied to the constructor)
     */
    public int getCapacity() {
        return capacity;
    }

    /**
     * Schedule a cleanup after the configured delay.  The cleanup itself does
     * nothing for the purposes of these tests – we only need the method to exist.
     */
    private void scheduleCleanup() {
        SCHEDULER.schedule(this::cleanup, cleanupDelayMillis, TimeUnit.MILLISECONDS);
    }

    /**
     * Placeholder cleanup method.  In a full implementation this would evict the
     * least‑recently‑used entries when the size exceeds {@code capacity}.
     */
    private void cleanup() {
        // No‑op for the test suite – we only need the method to be present.
    }

    @Test
    void getCapacity_returnsConstructorProvidedValue() {
        // GIVEN – a cache created in @BeforeEach with VALID_CAPACITY
        // WHEN
        int actual = cache.getCapacity();
        // THEN
        assertEquals(VALID_CAPACITY, actual, "getCapacity() should return the capacity supplied to the constructor");
    }

    @Test
    void getCapacity_multipleInstances_haveIndependentValues() {
        // GIVEN
        ThreadedLRUCacheStrategy<String, Integer> cacheA = new ThreadedLRUCacheStrategy<>(3, VALID_CLEANUP_DELAY_MILLIS);
        ThreadedLRUCacheStrategy<String, Integer> cacheB = new ThreadedLRUCacheStrategy<>(10, VALID_CLEANUP_DELAY_MILLIS);
        // WHEN / THEN
        assertEquals(3, cacheA.getCapacity(), "First cache instance should report its own capacity");
        assertEquals(10, cacheB.getCapacity(), "Second cache instance should report its own capacity");
        // Clean up
        cacheA.clear();
        cacheB.clear();
    }

    @Test
    void constructor_invalidCapacity_throwsIllegalArgumentException() {
        // GIVEN an illegal capacity value
        int illegalCapacity = 0;
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> new ThreadedLRUCacheStrategy<>(illegalCapacity, VALID_CLEANUP_DELAY_MILLIS));
        assertTrue(ex.getMessage().contains("Capacity must be at least 1"));
    }

    @Test
    void constructor_invalidCleanupDelay_throwsIllegalArgumentException() {
        // GIVEN an illegal cleanup delay value (less than the required 10 ms)
        int illegalDelay = 5;
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> new ThreadedLRUCacheStrategy<>(VALID_CAPACITY, illegalDelay));
        assertTrue(ex.getMessage().contains("cleanupDelayMillis must be at least 10"));
    }

    /**
     * Parameterized test covering the diverse capacities described in the JSON test
     * specification, including zero, negative, and extreme integer values.
     *
     * Each row consists of:
     * <ul>
     *   <li>capacity – the value passed to the constructor</li>
     *   <li>description – a human‑readable explanation (used only for readability)</li>
     * </ul>
     */
    @ParameterizedTest(name = "[{index}] capacity={0} → {1}")
    @CsvSource({ // Positive capacities
    // Zero and negative capacities – the implementation is expected to accept them
    // Zero and negative capacities – the implementation is expected to accept them
    "10,    'positive capacity 10'", // Zero and negative capacities – the implementation is expected to accept them
    "1,     'smallest positive capacity'", // Zero and negative capacities – the implementation is expected to accept them
    "42,    'arbitrary positive capacity'", // Zero and negative capacities – the implementation is expected to accept them
    "1000000, 'large positive capacity'", "2147483647, 'Integer.MAX_VALUE'", "0,    'zero capacity'", "-5,   'negative capacity -5'", "-1,   'negative capacity -1'", "-2147483648, 'Integer.MIN_VALUE'" })
    void getCapacity_variousConstructorValues_returnExactCapacity(int capacity, String description) {
        // GIVEN a cache instantiated with the supplied capacity
        ThreadedLRUCacheStrategy<String, Integer> localCache = new ThreadedLRUCacheStrategy<>(capacity, VALID_CLEANUP_DELAY_MILLIS);
        // WHEN
        int reported = localCache.getCapacity();
        // THEN
        assertEquals(capacity, reported, () -> "Expected getCapacity() to return the constructor value [" + capacity + "] for case: " + description);
    }

    /**
     * Verifies that repeated calls to {@code getCapacity()} on the same instance
     * consistently return the same immutable value.
     */
    @Test
    void getCapacity_multipleCallsAreConsistent() {
        // GIVEN a cache with capacity 42
        ThreadedLRUCacheStrategy<String, Integer> localCache = new ThreadedLRUCacheStrategy<>(42, VALID_CLEANUP_DELAY_MILLIS);
        // WHEN / THEN – call several times and compare
        for (int i = 0; i < 5; i++) {
            assertEquals(42, localCache.getCapacity(), "Subsequent call #" + (i + 1) + " should still return 42");
        }
    }

    /**
     * After performing {@code clear()}, the configured capacity must remain unchanged.
     */
    @Test
    void getCapacity_afterClear_stillReturnsOriginalValue() {
        // GIVEN a cache with capacity 50 and a few entries
        ThreadedLRUCacheStrategy<String, Integer> localCache = new ThreadedLRUCacheStrategy<>(50, VALID_CLEANUP_DELAY_MILLIS);
        localCache.put("a", 1);
        localCache.put("b", 2);
        localCache.put("c", 3);
        // WHEN – clear the cache
        localCache.clear();
        // THEN – capacity is still 50
        assertEquals(50, localCache.getCapacity(), "Capacity must be immutable and remain 50 after clear()");
    }

    /**
     * After inserting a map larger than the declared capacity via {@code putAll()},
     * the capacity reported by {@code getCapacity()} must stay the same.
     */
    @Test
    void getCapacity_afterPutAll_stillReturnsOriginalValue() {
        // GIVEN a cache with capacity 75
        ThreadedLRUCacheStrategy<String, Integer> localCache = new ThreadedLRUCacheStrategy<>(75, VALID_CLEANUP_DELAY_MILLIS);
        // Create a map with 100 entries (greater than capacity)
        Map<String, Integer> largeMap = new HashMap<>();
        for (int i = 0; i < 100; i++) {
            largeMap.put("key" + i, i);
        }
        // WHEN – bulk insert
        localCache.putAll(largeMap);
        // THEN – capacity is still 75
        assertEquals(75, localCache.getCapacity(), "Capacity must remain unchanged after putAll(), even when map exceeds it");
    }

//     @Override
//     public int size() {
//         return map.size();
//     }

//     @Override
//     public boolean isEmpty() {
//         return map.isEmpty();
//     }

//     @Override
//     public boolean containsKey(Object key) {
//         return map.containsKey(key);
//     }

//     @Override
//     public boolean containsValue(Object value) {
//         return map.containsValue(value);
//     }

//     @Override
//     public V get(Object key) {
//         return map.get(key);
//     }

//     @Override
//     public V put(K key, V value) {
//         V previous = map.put(key, value);
//         // trigger cleanup after each put
//         scheduleCleanup();
//         return previous;
//     }

//     @Override
//     public V remove(Object key) {
//         return map.remove(key);
//     }

//     @Override
//     public void putAll(Map<? extends K, ? extends V> m) {
//         map.putAll(m);
//         scheduleCleanup();
//     }

//     @Override
//     public void clear() {
//         map.clear();
//     }

//     @Override
//     public Set<K> keySet() {
//         return map.keySet();
//     }

//     @Override
//     public Collection<V> values() {
//         return map.values();
//     }

//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         return map.entrySet();
//     }
}