package com.cedarsoftware.util.cache;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class ThreadedLRUCacheStrategy_putAll_Test {

    /**
     * Cache instance used in each test.
     */
    private ThreadedLRUCacheStrategy<String, Integer> cache;

    /**
     * Capacity of the cache for the tests.
     */
    private static final int CAPACITY = 2;

    /**
     * Small delay to allow the background purge task to run.
     */
    private static final int CLEANUP_DELAY_MILLIS = 50;

    /**
     * Default capacity for the shared cache used in the majority of tests.
     */
    private static final int DEFAULT_CAPACITY = 2;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh cache for each test (default capacity).
        cache = new ThreadedLRUCacheStrategy<>(DEFAULT_CAPACITY, CLEANUP_DELAY_MILLIS);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the cache is cleared so that subsequent tests start clean.
        if (cache != null) {
            cache.clear();
        }
    }

    @AfterAll
    static void teardownAfterAll() {
        // Shut down the shared scheduler used by all ThreadedLRUCacheStrategy instances.
        ThreadedLRUCacheStrategy.shutdown();
    }

    // Example provider for potential future parameterized tests.
    static Stream<Arguments> emptyMapProvider() {
        return Stream.of(Arguments.of(Collections.emptyMap()), Arguments.of(Map.of()));
    }

    /**
     * Verify that {@code putAll} inserts every entry from the supplied map.
     */
    @Test
    void putAllAddsAllEntries() {
        // GIVEN
        Map<String, Integer> source = Map.of("a", 1, "b", 2);
        // WHEN
        cache.putAll(source);
        // THEN
        assertEquals(2, cache.size(), "Cache should contain exactly the two inserted entries");
        assertEquals(1, cache.get("a"));
        assertEquals(2, cache.get("b"));
    }

    /**
     * Verify that {@code putAll} respects the cache capacity and evicts the least‑recently‑used
     * entries when the supplied map would overflow the cache.
     */
    @Test
    void putAllEvictsLeastRecentlyUsedWhenOverCapacity() throws InterruptedException {
        // GIVEN: a LinkedHashMap preserves insertion order, which lets us know which entry
        // will be the LRU after the puts.
        Map<String, Integer> source = new LinkedHashMap<>();
        // will become LRU
        source.put("first", 1);
        source.put("second", 2);
        // most recent
        source.put("third", 3);
        // WHEN
        cache.putAll(source);
        // The purge task runs asynchronously; give it a little time to execute.
        Thread.sleep(CLEANUP_DELAY_MILLIS * 2L);
        // THEN
        // The cache capacity is 2, therefore the oldest entry ("first") must have been evicted.
        assertEquals(CAPACITY, cache.size(), "Cache size should be limited to its capacity");
        assertNull(cache.get("first"), "The least‑recently‑used entry should have been evicted");
        assertEquals(2, cache.get("second"));
        assertEquals(3, cache.get("third"));
    }

    /**
     * Verify that calling {@code putAll} with an empty map leaves the cache unchanged.
     */
    @Test
    void putAllWithEmptyMapDoesNothing() {
        // GIVEN
        cache.put("existing", 42);
        assertEquals(1, cache.size());
        // WHEN
        cache.putAll(Map.of());
        // THEN
        assertEquals(1, cache.size(), "Cache size should remain unchanged after putting an empty map");
        assertEquals(42, cache.get("existing"));
    }

    /**
     * Basic functionality: all entries from the source map are inserted.
     */
    @Test
    void putAllBasicFunctionality() {
        Map<String, Integer> source = Map.of("a", 1, "b", 2, "c", 3);
        cache.putAll(source);
        assertEquals(3, cache.size());
        assertEquals(1, cache.get("a"));
        assertEquals(2, cache.get("b"));
        assertEquals(3, cache.get("c"));
    }

    /**
     * Passing a {@code null} map should result in a {@link NullPointerException}.
     */
    @Test
    void putAllWithNullMapThrowsNPE() {
        assertThrows(NullPointerException.class, () -> cache.putAll(null), "putAll(null) must throw NullPointerException");
    }

    /**
     * Over‑writing existing keys – the new values replace the old ones.
     */
    @Test
    void putAllOverwritesExistingKeys() {
        // pre‑populate cache
        cache.put("x", 10);
        cache.put("y", 20);
        Map<String, Integer> source = Map.of("y", 200, "z", 30);
        cache.putAll(source);
        assertEquals(3, cache.size());
        assertEquals(10, cache.get("x"));
        assertEquals(200, cache.get("y"));
        assertEquals(30, cache.get("z"));
    }

    /**
     * The cache must accept {@code null} keys and/or values if its {@code put} permits it.
     */
    @Test
    void putAllWithNullKeyAndValue() {
        Map<String, Integer> source = new HashMap<>() {

            {
                put(null, 5);
                put("k", null);
                // last put for null key wins
                put(null, null);
            }
        };
        cache.putAll(source);
        assertEquals(2, cache.size(), "Two distinct keys (null and \"k\") should be present");
        assertNull(cache.get(null), "Null key should map to the last value (null)");
        assertNull(cache.get("k"));
    }

    /**
     * Unmodifiable source maps should be handled correctly.
     */
    @Test
    void putAllWithUnmodifiableSourceMap() {
        Map<String, Integer> mutable = new HashMap<>() {

            {
                put("u1", 100);
                put("u2", 200);
            }
        };
        Map<String, Integer> source = Collections.unmodifiableMap(mutable);
        cache.putAll(source);
        assertEquals(2, cache.size());
        assertEquals(100, cache.get("u1"));
        assertEquals(200, cache.get("u2"));
    }

    /**
     * LRU eviction when capacity is exceeded (capacity = 3).
     */
    @Test
    void putAllTriggersLruEvictionWhenCapacityExceeded() throws InterruptedException {
        // Create a cache with capacity 3 and pre‑populate it.
        ThreadedLRUCacheStrategy<String, Integer> smallCache = new ThreadedLRUCacheStrategy<>(3, CLEANUP_DELAY_MILLIS);
        smallCache.put("a", 1);
        smallCache.put("b", 2);
        smallCache.put("c", 3);
        // New entries that will cause eviction of the two oldest keys.
        Map<String, Integer> source = Map.of("d", 4, "e", 5);
        smallCache.putAll(source);
        Thread.sleep(CLEANUP_DELAY_MILLIS * 2L);
        assertEquals(3, smallCache.size(), "Cache size must respect its capacity");
        // The three most recent entries should remain.
        assertNull(smallCache.get("a"));
        assertNull(smallCache.get("b"));
        assertEquals(3, smallCache.get("c"));
        assertEquals(4, smallCache.get("d"));
        assertEquals(5, smallCache.get("e"));
        smallCache.clear();
    }

    /**
     * Exceptions thrown while iterating the source map must propagate and leave the cache unchanged.
     */
    @Test
    void putAllPropagatesExceptionFromSourceMapIteration() {
        Map<String, Integer> badMap = new AbstractMap<>() {

            @Override
            public Set<Entry<String, Integer>> entrySet() {
                throw new IllegalStateException("iteration failure");
            }
        };
        // Ensure the cache is empty before the call.
        assertEquals(0, cache.size());
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> cache.putAll(badMap), "Exception from source map iteration must bubble up");
        assertEquals("iteration failure", ex.getMessage());
        // Cache must remain unchanged.
        assertEquals(0, cache.size());
    }

    /**
     * Self‑referential entries (key equals value) should be stored without special handling.
     */
    @Test
    void putAllWithSelfReferentialEntries() {
        Map<String, Object> source = Map.of("self", "self", "num", 42);
        // Use a raw cache to allow mixed value types.
        ThreadedLRUCacheStrategy<String, Object> rawCache = new ThreadedLRUCacheStrategy<>(DEFAULT_CAPACITY, CLEANUP_DELAY_MILLIS);
        rawCache.putAll(source);
        assertEquals(2, rawCache.size());
        assertEquals("self", rawCache.get("self"));
        assertEquals(42, rawCache.get("num"));
        rawCache.clear();
    }

    /**
     * Stress test with a large number of entries (1,000).
     */
    @Test
    void putAllWithLargeNumberOfEntries() {
        // Use a capacity larger than the number of entries to avoid eviction.
        ThreadedLRUCacheStrategy<String, Integer> largeCache = new ThreadedLRUCacheStrategy<>(2000, CLEANUP_DELAY_MILLIS);
        Map<String, Integer> source = IntStream.rangeClosed(1, 1000).boxed().collect(Collectors.toMap(i -> "k" + i, i -> i));
        largeCache.putAll(source);
        assertEquals(1000, largeCache.size());
        assertEquals(500, largeCache.get("k500"));
        assertEquals(1, largeCache.get("k1"));
        assertEquals(1000, largeCache.get("k1000"));
        largeCache.clear();
    }

    /**
     * Duplicate {@code null} key entries – the last value wins.
     */
    @Test
    void putAllWithDuplicateNullKeyEntries() {
        // Pre‑populate cache with a null key.
        ThreadedLRUCacheStrategy<String, Integer> dupNullCache = new ThreadedLRUCacheStrategy<>(DEFAULT_CAPACITY, CLEANUP_DELAY_MILLIS);
        dupNullCache.put(null, 1);
        // Source map with successive puts for the same null key.
        Map<String, Integer> source = new LinkedHashMap<>() {

            {
                put(null, 2);
                put(null, 3);
                put("k", 4);
            }
        };
        dupNullCache.putAll(source);
        assertEquals(2, dupNullCache.size(), "Only two distinct keys (null and \"k\") should exist");
        assertEquals(3, dupNullCache.get(null), "Last value for null key should be 3");
        assertEquals(4, dupNullCache.get("k"));
        dupNullCache.clear();
    }
}