package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.ParameterizedTest;

@ExtendWith(MockitoExtension.class)
class TTLCache_isEmpty_Test {

    private static TTLCache<Integer, String> ttlCache;

    @BeforeEach
    void setupBeforeEach() {
        // A cache with a long TTL so that entries do not expire during the
        // basic “isEmpty” tests.  No size limit (maxSize = -1) and the default
        // cleanup interval (60 000 ms) are sufficient.
        ttlCache = new TTLCache<>(10_000L, -1);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the cache is cleared so that a later test does not see
        // leftover state.  The reference is also cleared for GC.
        // Guard against a corrupted internal map (e.g., when a test
        // intentionally sets it to {@code null}).
        if (ttlCache != null) {
            try {
                ttlCache.clear();
            } catch (NullPointerException ignored) {
                // The cache’s internal map was deliberately corrupted; ignore.
            }
            ttlCache = null;
        }
    }

    @AfterAll
    static void teardownAfterAll() {
        // Shut down the shared background purge thread used by all TTLCache
        // instances.  This mirrors the behaviour of the original test suite.
        TTLCache.shutdown();
    }

    private static Stream<Arguments> provideIsEmptyScenarios() {
        return Stream.of(// 1. newly created cache – already covered, but kept for completeness
        Arguments.of("Newly created cache should be empty", (Runnable) (() -> {
        }), true), // 2. after a single insertion
        Arguments.of("After inserting a single key‑value pair, cache is not empty", (Runnable) (() -> ttlCache.put(1, "A")), false), // 3. insert then remove
        Arguments.of("Insert a key‑value pair and then remove it; cache becomes empty", (Runnable) (() -> {
            ttlCache.put(1, "A");
            ttlCache.remove(1);
        }), true), // 4. insert multiple entries then clear
        Arguments.of("Insert multiple entries, call clear(), cache becomes empty", (Runnable) (() -> {
            ttlCache.put(1, "A");
            ttlCache.put(2, "B");
            ttlCache.put(3, "C");
            ttlCache.clear();
        }), true), // 5. insert several entries without removal
        Arguments.of("Insert several entries without clearing; cache is not empty", (Runnable) (() -> {
            ttlCache.put(1, "A");
            ttlCache.put(2, "B");
            ttlCache.put(3, "C");
        }), false));
    }

    @Test
    void testIsEmptyWhenNewlyCreated() {
        assertTrue(ttlCache.isEmpty(), "A newly created cache should be empty");
    }

    @Test
    void testIsEmptyAfterPut() {
        ttlCache.put(1, "A");
        assertFalse(ttlCache.isEmpty(), "Cache should report non‑empty after a put");
    }

    @Test
    void testIsEmptyAfterClear() {
        ttlCache.put(1, "A");
        ttlCache.put(2, "B");
        assertFalse(ttlCache.isEmpty(), "Cache should be non‑empty before clear");
        ttlCache.clear();
        assertTrue(ttlCache.isEmpty(), "Cache should be empty after clear");
    }

    @Test
    void testIsEmptyAfterEntryExpiration() throws InterruptedException {
        // Use a short TTL and a short cleanup interval so that expiration
        // happens quickly.
        TTLCache<Integer, String> shortTtlCache = new TTLCache<>(200L, -1, 50L);
        shortTtlCache.put(1, "A");
        shortTtlCache.put(2, "B");
        assertFalse(shortTtlCache.isEmpty(), "Cache should contain entries before TTL expires");
        // Wait longer than the TTL (200 ms) to allow the background purge task
        // to remove the entries.
        Thread.sleep(350L);
        assertTrue(shortTtlCache.isEmpty(), "Cache should be empty after entries have expired");
        // No explicit shutdown here – the shared purge thread is managed by
        // the @AfterAll method.
    }

    @Test
    void testIsEmptyAfterRemove() {
        ttlCache.put(1, "A");
        ttlCache.remove(1);
        assertTrue(ttlCache.isEmpty(), "Cache should be empty after inserting a pair and then removing it");
    }

    @Test
    void testIsEmptyWithMultipleInserts() {
        ttlCache.put(1, "A");
        ttlCache.put(2, "B");
        ttlCache.put(3, "C");
        assertFalse(ttlCache.isEmpty(), "Cache should be non‑empty when several entries are present");
    }

    /**
     * Exception test – corrupt the internal map via reflection.
     */
    @Test
    void testIsEmptyWhenInternalMapIsNullThrowsNPE() throws Exception {
        // Corrupt the internal cacheMap field.
        Field mapField = TTLCache.class.getDeclaredField("cacheMap");
        mapField.setAccessible(true);
        mapField.set(ttlCache, null);
        // Expect a NullPointerException when isEmpty() accesses the null map.
        assertThrows(NullPointerException.class, () -> ttlCache.isEmpty(), "Calling isEmpty() on a corrupted TTLCache should throw NullPointerException");
    }

    /* -------------------------------------------------------------
     *  Parameterised test covering the first group from the JSON spec.
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideIsEmptyScenarios")
    void parameterisedIsEmptyTests(String description, Runnable setup, boolean expected) {
        // Reset cache to a clean state (setup may add entries)
        ttlCache.clear();
        setup.run();
        assertEquals(expected, ttlCache.isEmpty(), "Scenario: " + description);
    }
}
