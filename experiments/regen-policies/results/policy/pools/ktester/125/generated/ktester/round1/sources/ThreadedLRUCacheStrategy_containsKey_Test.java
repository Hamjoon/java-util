package com.cedarsoftware.util.cache;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Tests for {@link ThreadedLRUCacheStrategy#containsKey(Object)}.
 *
 * The tests verify that {@code containsKey} correctly reports the presence
 * of keys that have been added to the cache, returns {@code false} for keys
 * that are not present, and correctly handles {@code null} keys (the cache
 * permits {@code null} keys).
 *
 * The cache is created fresh for each test to avoid cross‑test interference.
 * After each test the cache is cleared, and after all tests the shared
 * scheduler used by {@link ThreadedLRUCacheStrategy} is shut down.
 */
@ExtendWith(MockitoExtension.class)
class ThreadedLRUCacheStrategy_containsKey_Test{

    /** Cache instance used by each test. */
    private ThreadedLRUCacheStrategy<String, Integer> cache;

    /** Initialise shared resources before any test runs. */
    @BeforeAll
    static void setupBeforeAll() {
        // No shared resources needed for these tests.
    }

    /** Create a fresh cache before each test. */
    @BeforeEach
    void setupBeforeEach() {
        // capacity = 5, cleanup delay = 50 ms (arbitrary but valid)
        cache = new ThreadedLRUCacheStrategy<>(5, 50);
    }

    /** Clear the cache after each test to avoid side effects. */
    @AfterEach
    void teardownAfterEach() {
        if (cache != null) {
            cache.clear();
        }
    }

    /** Shut down the shared scheduler after all tests have finished. */
    @AfterAll
    static void teardownAfterAll() {
        ThreadedLRUCacheStrategy.shutdown();
    }

    /** {@code containsKey} should return {@code true} for a key that was put into the cache. */
    @Test
    void containsKey_returnsTrueWhenKeyPresent() {
        // given
        String key = "alpha";
        Integer value = 42;
        cache.put(key, value);

        // when
        boolean result = cache.containsKey(key);

        // then
        assertTrue(result, "containsKey should return true for a key that exists in the cache");
    }

    /** {@code containsKey} should return {@code false} for a key that was never added. */
    @Test
    void containsKey_returnsFalseWhenKeyAbsent() {
        // given
        String presentKey = "beta";
        String absentKey = "gamma";
        cache.put(presentKey, 1);

        // when
        boolean result = cache.containsKey(absentKey);

        // then
        assertFalse(result, "containsKey should return false for a key that does not exist in the cache");
    }

    /** The cache supports {@code null} keys; {@code containsKey(null)} should reflect their presence. */
    @Test
    void containsKey_handlesNullKey() {
        // given
        cache.put(null, 99);

        // when
        boolean containsNull = cache.containsKey(null);
        boolean containsOther = cache.containsKey("nonexistent");

        // then
        assertTrue(containsNull, "containsKey should return true for a null key that was put into the cache");
        assertFalse(containsOther, "containsKey should return false for a non‑existent key");
    }

    /** Verify that the constructor validates its arguments (capacity < 1). */
    @Test
    void constructor_throwsWhenCapacityInvalid() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> new ThreadedLRUCacheStrategy<String, Integer>(0, 50));
        assertEquals("Capacity must be at least 1.", ex.getMessage());
    }

    /** Verify that the constructor validates its arguments (cleanupDelayMillis < 10). */
    @Test
    void constructor_throwsWhenCleanupDelayInvalid() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> new ThreadedLRUCacheStrategy<String, Integer>(5, 5));
        assertEquals("cleanupDelayMillis must be at least 10 milliseconds.", ex.getMessage());
    }
}