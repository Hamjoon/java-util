package com.cedarsoftware.util;

import java.util.Collections;
import java.util.Map;
import java.util.HashMap;
import java.util.Collection;
import java.util.Set;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledFuture;
import java.util.stream.Stream;
import java.lang.reflect.Field;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link TTLCache#isEmpty()} and related behaviours.
 */
@ExtendWith(MockitoExtension.class)
class TTLCache_isEmpty_Test {

    /** Cache instance used by the tests. */
    private TTLCache<Integer, String> ttlCache;

    /** Helper holder for parameterized test data. */
    private static class CacheScenario {

        final String description;
        final java.util.function.Consumer<TTLCache<Integer, String>> mutator;
        final boolean expectedEmpty;

        CacheScenario(String description,
                      java.util.function.Consumer<TTLCache<Integer, String>> mutator,
                      boolean expectedEmpty) {
            this.description = description;
            this.mutator = mutator;
            this.expectedEmpty = expectedEmpty;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    /** Runs before each test method. Creates a fresh cache with a generous TTL so that
     * expiration does not interfere with the basic {@code isEmpty()} contract. */
    @BeforeEach
    void setupBeforeEach() {
        // TTL = 10 seconds, no size limit, default cleanup interval.
        ttlCache = new TTLCache<>(10_000L, -1);
    }

    /** Runs after each test method. Clears the cache and releases the reference. */
    @AfterEach
    void teardownAfterEach() {
        if (ttlCache != null) {
            ttlCache.clear();
            ttlCache = null;
        }
    }

    /** Runs once after all tests. Shuts down the shared background thread used by {@link TTLCache}. */
    @AfterAll
    static void teardownAfterAll() {
        TTLCache.shutdown();
    }

    /** Parameterized source covering a subset of edge‑case behaviours. */
    private static Stream<CacheScenario> edgeCaseScenarios() {
        return Stream.of(
                new CacheScenario("clear on new cache", cache -> cache.clear(), true),
                new CacheScenario("remove non‑existent key", cache -> {
                    cache.put(1, "A");
                    cache.remove(99);
                }, false),
                new CacheScenario("replace same key", cache -> {
                    cache.put(1, "A");
                    cache.put(1, "B");
                }, false),
                new CacheScenario("putAll empty map", cache -> cache.putAll(Collections.emptyMap()), true),
                new CacheScenario("putAll non‑empty map", cache -> cache.putAll(Map.of(1, "A", 2, "B")), false)
        );
    }

    /* --------------------------------------------------------------------- */
    /*                         TEST METHODS                                 */
    /* --------------------------------------------------------------------- */

    @Test
    void isEmpty_onNewCache_returnsTrue() {
        assertTrue(ttlCache.isEmpty(), "A newly created cache should be empty");
    }

    @Test
    void isEmpty_afterPut_returnsFalse() {
        ttlCache.put(1, "A");
        assertFalse(ttlCache.isEmpty(), "Cache should not be empty after a put operation");
    }

    @Test
    void isEmpty_afterPutAndRemove_returnsTrue() {
        ttlCache.put(42, "answer");
        assertFalse(ttlCache.isEmpty(), "Cache should not be empty after insertion");
        ttlCache.remove(42);
        assertTrue(ttlCache.isEmpty(), "Cache should be empty after removing the sole entry");
    }

    @Test
    void isEmpty_afterExpiration_returnsTrue() throws InterruptedException {
        // Short TTL (200 ms) and cleanup interval (50 ms) so expiration happens fast.
        TTLCache<Integer, String> shortLivedCache = new TTLCache<>(200L, -1, 50L);
        shortLivedCache.put(1, "A");
        shortLivedCache.put(2, "B");
        assertFalse(shortLivedCache.isEmpty(), "Cache should contain entries before TTL expires");
        Thread.sleep(300L);
        assertTrue(shortLivedCache.isEmpty(), "Cache should be empty after entries have expired");
        shortLivedCache.clear();
    }

    @Test
    void isEmpty_afterClear_returnsTrue() {
        ttlCache.put(1, "A");
        ttlCache.put(2, "B");
        ttlCache.clear();
        assertTrue(ttlCache.isEmpty(), "Cache should be empty after clear()");
    }

    @Test
    void isEmpty_afterMultipleRemovals_returnsTrue() {
        ttlCache.put(1, "A");
        ttlCache.put(2, "B");
        ttlCache.put(3, "C");
        ttlCache.remove(1);
        ttlCache.remove(2);
        ttlCache.remove(3);
        assertTrue(ttlCache.isEmpty(), "Cache should be empty after all entries are removed");
    }

    @Test
    void isEmpty_clearOnEmptyCache_returnsTrue() {
        ttlCache.clear();
        assertTrue(ttlCache.isEmpty(), "Calling clear() on an empty cache should keep it empty");
    }

    @Test
    void isEmpty_removeNonExistentKey_returnsFalse() {
        ttlCache.put(1, "A");
        ttlCache.remove(99);
        assertFalse(ttlCache.isEmpty(), "Cache should still contain the original entry after removing a missing key");
    }

    @Test
    void isEmpty_putSameKeyReplace_returnsFalse() {
        ttlCache.put(1, "A");
        ttlCache.put(1, "B");
        assertFalse(ttlCache.isEmpty(), "Cache should still contain one entry after a replace");
    }

    @Test
    void isEmpty_putAllEmptyMap_returnsTrue() {
        ttlCache.putAll(Collections.emptyMap());
        assertTrue(ttlCache.isEmpty(), "putAll(emptyMap) should leave the cache empty");
    }

    @Test
    void isEmpty_putAllNonEmptyMap_returnsFalse() {
        Map<Integer, String> source = new HashMap<>();
        source.put(1, "A");
        source.put(2, "B");
        ttlCache.putAll(source);
        assertFalse(ttlCache.isEmpty(), "putAll(nonEmptyMap) should make the cache non‑empty");
    }

    @Test
    void isEmpty_entrySetClear_returnsTrue() {
        ttlCache.put(1, "A");
        ttlCache.put(2, "B");
        ttlCache.entrySet().clear();
        assertTrue(ttlCache.isEmpty(), "entrySet().clear() must empty the cache");
    }

    @Test
    void isEmpty_removeNullKey_throwsNPE() {
        assertThrows(NullPointerException.class,
                () -> ttlCache.remove(null),
                "remove(null) should throw NullPointerException");
    }

    @Test
    void isEmpty_internalCacheMapNull_throwsNPE() throws Exception {
        Field mapField = TTLCache.class.getDeclaredField("cacheMap");
        mapField.setAccessible(true);
        mapField.set(ttlCache, null);
        assertThrows(NullPointerException.class,
                ttlCache::isEmpty,
                "Calling isEmpty() when internal cacheMap is null should throw NullPointerException");
    }

    @Test
    void isEmpty_customMapThrowsUOE_propagatesException() throws Exception {
        @SuppressWarnings("unchecked")
        ConcurrentMap<Integer, ?> mockMap = mock(ConcurrentMap.class);
        when(mockMap.isEmpty()).thenThrow(new UnsupportedOperationException("not supported"));

        TTLCache<Integer, String> cache = new TTLCache<>(10_000L, -1);
        Field mapField = TTLCache.class.getDeclaredField("cacheMap");
        mapField.setAccessible(true);
        mapField.set(cache, mockMap);

        UnsupportedOperationException thrown = assertThrows(UnsupportedOperationException.class,
                cache::isEmpty,
                "isEmpty() should propagate UnsupportedOperationException from underlying map");
        assertEquals("not supported", thrown.getMessage());
    }

    @ParameterizedTest(name = "{index} => {0}")
    @MethodSource("edgeCaseScenarios")
    void isEmpty_edgeCases_parameterized(CacheScenario scenario) {
        scenario.mutator.accept(ttlCache);
        if (scenario.expectedEmpty) {
            assertTrue(ttlCache.isEmpty(), scenario.description + " – expected empty");
        } else {
            assertFalse(ttlCache.isEmpty(), scenario.description + " – expected not empty");
        }
    }
}