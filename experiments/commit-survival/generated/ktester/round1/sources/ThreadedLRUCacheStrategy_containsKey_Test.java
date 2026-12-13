package com.cedarsoftware.util.cache;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ThreadedLRUCacheStrategy_containsKey_Test {

    /**
     * Cache instance used in the tests.
     */
    private ThreadedLRUCacheStrategy<String, Integer> cache;

    /**
     * Small delay used for the scheduled purge task (milliseconds).
     */
    private static final int CLEANUP_DELAY_MILLIS = 50;

    @BeforeEach
    void setupBeforeEach() {
        // Capacity of 5 gives us room for the basic tests.
        cache = new ThreadedLRUCacheStrategy<>(5, CLEANUP_DELAY_MILLIS);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the cache is cleared between tests to avoid cross‑test interference.
        cache.clear();
    }

    @AfterAll
    static void teardownAfterAll() {
        // Shut down the shared scheduler used by all ThreadedLRUCacheStrategy instances.
        ThreadedLRUCacheStrategy.shutdown();
    }

    /**
     * Supplies test data for the basic {@code containsKey} scenarios.
     *
     * <p>Each {@code Arguments} instance contains:
     * <ul>
     *   <li>the key to query,</li>
     *   <li>a flag indicating whether the key should be present before the call,</li>
     *   <li>the expected boolean result (or {@code null} when an exception is expected),</li>
     *   <li>the expected exception class (or {@code null} when no exception is expected),</li>
     *   <li>a description used in assertion messages.</li>
     * </ul>
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> basicBehaviorProvider() {
        return Stream.of(// existing key → true
        org.junit.jupiter.params.provider.Arguments.of("existingKey", true, true, null, "The underlying cache contains an entry for the supplied key."), // missing key → false
        org.junit.jupiter.params.provider.Arguments.of("missingKey", false, false, null, "The underlying cache does not contain the supplied key."), // null key → NPE (as per JSON spec)
        org.junit.jupiter.params.provider.Arguments.of(null, false, null, NullPointerException.class, "Passing a null key should propagate NullPointerException."), // key of wrong type → false
        org.junit.jupiter.params.provider.Arguments.of(12345, false, false, null, "Key of a different type than the generic K is supplied; should return false."));
    }

    @Test
    void containsKey_returnsTrueForExistingKey() {
        String key = "alpha";
        cache.put(key, 1);
        assertTrue(cache.containsKey(key), "Cache should contain the key that was just put.");
    }

    @Test
    void containsKey_returnsFalseForMissingKey() {
        assertFalse(cache.containsKey("nonexistent"), "Cache should not contain a key that was never added.");
    }

    @Test
    void containsKey_allowsNullKey() {
        cache.put(null, 42);
        assertTrue(cache.containsKey(null), "Cache should report true for a null key that was added.");
    }

    @Test
    void containsKey_reflectsEvictionAfterCapacityExceeded() throws InterruptedException {
        // Capacity of 2 forces eviction once the third entry is added.
        ThreadedLRUCacheStrategy<String, Integer> smallCache = new ThreadedLRUCacheStrategy<>(2, CLEANUP_DELAY_MILLIS);
        try {
            // will become LRU
            smallCache.put("first", 1);
            smallCache.put("second", 2);
            // Access "second" to make it MRU (optional, but clarifies intent)
            smallCache.get("second");
            // triggers eviction of "first"
            smallCache.put("third", 3);
            // Give the background purge task time to run.
            TimeUnit.MILLISECONDS.sleep(CLEANUP_DELAY_MILLIS * 2L);
            assertFalse(smallCache.containsKey("first"), "The least‑recently‑used entry should have been evicted after exceeding capacity.");
            assertTrue(smallCache.containsKey("second"), "The more recently used entry should still be present.");
            assertTrue(smallCache.containsKey("third"), "The newly added entry should be present.");
        } finally {
            smallCache.clear();
        }
    }

    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("basicBehaviorProvider")
    void containsKey_basicScenarios(Object key, boolean prepopulate, Boolean expectedResult, Class<? extends Throwable> expectedException, String description) {
        // Arrange: optionally put a value for the key if the scenario requires it.
        if (prepopulate && key != null) {
            // safe cast because we only prepopulate when the key is a String (the cache generic type)
            @SuppressWarnings("unchecked")
            String k = (String) key;
            cache.put(k, 1);
        }
        // Act & Assert
        if (expectedException != null) {
            assertThrows(expectedException, () -> cache.containsKey(key), description);
        } else {
            assertEquals(expectedResult, cache.containsKey(key), description);
        }
    }

    @Test
    void containsKey_returnsFalseAfterClear() {
        String tempKey = "tempKey";
        cache.put(tempKey, 99);
        assertTrue(cache.containsKey(tempKey), "Key must be present before clear.");
        cache.clear();
        assertFalse(cache.containsKey(tempKey), "After clear, the key should no longer be present.");
    }
}
