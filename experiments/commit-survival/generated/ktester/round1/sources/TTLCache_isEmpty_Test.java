package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentMap;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TTLCache_isEmpty_Test {

    /**
     * Cache instance used by the tests.
     */
    private TTLCache<Integer, String> ttlCache;

    /**
     * Helper holder for parameterized test data.
     */
    private static class CacheScenario {

        final String description;

        final java.util.function.Consumer<TTLCache<Integer, String>> mutator;

        final boolean expectedEmpty;

        CacheScenario(String description, java.util.function.Consumer<TTLCache<Integer, String>> mutator, boolean expectedEmpty) {
            this.description = description;
            this.mutator = mutator;
            this.expectedEmpty = expectedEmpty;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    /**
     * Runs before each test method. Creates a fresh cache with a generous TTL so that
     * expiration does not interfere with the basic {@code isEmpty()} contract.
     */
    @BeforeEach
    void setupBeforeEach() {
        // TTL = 10 seconds, no size limit, default cleanup interval.
        ttlCache = new TTLCache<>(10_000L, -1);
    }

    /**
     * Runs after each test method. Clears the cache and releases the reference.
     */
    @AfterEach
    void teardownAfterEach() {
        if (ttlCache != null) {
            ttlCache.clear();
            ttlCache = null;
        }
    }

    /**
     * Runs once after all tests. Shuts down the shared background thread used by
     * {@link TTLCache}.
     */
    @AfterAll
    static void teardownAfterAll() {
        TTLCache.shutdown();
    }

    /**
     * Parameterized source covering a subset of edge‑case behaviours.
     * Each entry is a lambda that mutates the cache before the assertion.
     */
    private static Stream<CacheScenario> edgeCaseScenarios() {
        return Stream.of(new CacheScenario("clear on new cache", cache -> cache.clear(), true), new CacheScenario("remove non‑existent key", cache -> {
            cache.put(1, "A");
            cache.remove(99);
        }, false), new CacheScenario("replace same key", cache -> {
            cache.put(1, "A");
            cache.put(1, "B");
        }, false), new CacheScenario("putAll empty map", cache -> cache.putAll(Collections.emptyMap()), true), new CacheScenario("putAll non‑empty map", cache -> cache.putAll(Map.of(1, "A", 2, "B")), false));
    }

    /**
     * Verify that a newly constructed cache reports {@code true} for {@code isEmpty()}.
     */
    @Test
    void isEmpty_onNewCache_returnsTrue() {
        assertTrue(ttlCache.isEmpty(), "A newly created cache should be empty");
    }

    /**
     * Verify that after adding an entry the cache reports {@code false} for {@code isEmpty()}.
     */
    @Test
    void isEmpty_afterPut_returnsFalse() {
        ttlCache.put(1, "A");
        assertFalse(ttlCache.isEmpty(), "Cache should not be empty after a put operation");
    }

    /**
     * Verify that after removing the only entry the cache becomes empty again.
     */
    @Test
    void isEmpty_afterPutAndRemove_returnsTrue() {
        ttlCache.put(42, "answer");
        assertFalse(ttlCache.isEmpty(), "Cache should not be empty after insertion");
        ttlCache.remove(42);
        assertTrue(ttlCache.isEmpty(), "Cache should be empty after removing the sole entry");
    }

    /**
     * Verify that expiration of entries also makes the cache empty.
     * Uses a short TTL and cleanup interval to force expiration quickly.
     */
    @Test
    void isEmpty_afterExpiration_returnsTrue() throws InterruptedException {
        // Short TTL (200 ms) and cleanup interval (50 ms) so expiration happens fast.
        TTLCache<Integer, String> shortLivedCache = new TTLCache<>(200L, -1, 50L);
        shortLivedCache.put(1, "A");
        shortLivedCache.put(2, "B");
        // Ensure the cache is not empty immediately after insertion.
        assertFalse(shortLivedCache.isEmpty(), "Cache should contain entries before TTL expires");
        // Wait longer than the TTL.
        Thread.sleep(300L);
        // After expiration the cache should report empty.
        assertTrue(shortLivedCache.isEmpty(), "Cache should be empty after entries have expired");
        // Clean up the temporary cache instance.
        shortLivedCache.clear();
    }

    /**
     * Verify that clearing a cache that already contains entries makes it empty.
     */
    @Test
    void isEmpty_afterClear_returnsTrue() {
        ttlCache.put(1, "A");
        ttlCache.put(2, "B");
        ttlCache.clear();
        assertTrue(ttlCache.isEmpty(), "Cache should be empty after clear()");
    }

    /**
     * Verify that removing each entry individually empties the cache.
     */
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

    /**
     * clear() on an already empty cache must leave it empty.
     */
    @Test
    void isEmpty_clearOnEmptyCache_returnsTrue() {
        // no entries present
        ttlCache.clear();
        assertTrue(ttlCache.isEmpty(), "Calling clear() on an empty cache should keep it empty");
    }

    /**
     * Removing a non‑existent key does not affect emptiness.
     */
    @Test
    void isEmpty_removeNonExistentKey_returnsFalse() {
        ttlCache.put(1, "A");
        // key 99 was never added
        ttlCache.remove(99);
        assertFalse(ttlCache.isEmpty(), "Cache should still contain the original entry after removing a missing key");
    }

    /**
     * Putting a value with an existing key replaces the entry but does not change emptiness.
     */
    @Test
    void isEmpty_putSameKeyReplace_returnsFalse() {
        ttlCache.put(1, "A");
        // replace
        ttlCache.put(1, "B");
        assertFalse(ttlCache.isEmpty(), "Cache should still contain one entry after a replace");
    }

    /**
     * putAll() with an empty map must not add entries.
     */
    @Test
    void isEmpty_putAllEmptyMap_returnsTrue() {
        ttlCache.putAll(Collections.emptyMap());
        assertTrue(ttlCache.isEmpty(), "putAll(emptyMap) should leave the cache empty");
    }

    /**
     * putAll() with a non‑empty map adds entries.
     */
    @Test
    void isEmpty_putAllNonEmptyMap_returnsFalse() {
        Map<Integer, String> source = new HashMap<>();
        source.put(1, "A");
        source.put(2, "B");
        ttlCache.putAll(source);
        assertFalse(ttlCache.isEmpty(), "putAll(nonEmptyMap) should make the cache non‑empty");
    }

    /**
     * entrySet().clear() removes all entries via the view.
     */
    @Test
    void isEmpty_entrySetClear_returnsTrue() {
        ttlCache.put(1, "A");
        ttlCache.put(2, "B");
        ttlCache.entrySet().clear();
        assertTrue(ttlCache.isEmpty(), "entrySet().clear() must empty the cache");
    }

    /**
     * remove(null) must throw NullPointerException (ConcurrentMap does not allow null keys).
     */
    @Test
    void isEmpty_removeNullKey_throwsNPE() {
        assertThrows(NullPointerException.class, () -> ttlCache.remove(null), "remove(null) should throw NullPointerException");
    }

    /**
     * Forcing the internal cacheMap to null should cause isEmpty() to throw NPE.
     */
    @Test
    void isEmpty_internalCacheMapNull_throwsNPE() throws Exception {
        // Use reflection to set the private field to null.
        Field mapField = TTLCache.class.getDeclaredField("cacheMap");
        mapField.setAccessible(true);
        mapField.set(ttlCache, null);
        assertThrows(NullPointerException.class, ttlCache::isEmpty, "Calling isEmpty() when internal cacheMap is null should throw NullPointerException");
    }

    /**
     * A custom ConcurrentMap whose isEmpty() throws UnsupportedOperationException propagates it.
     */
    @Test
    void isEmpty_customMapThrowsUOE_propagatesException() throws Exception {
        // Create a mock ConcurrentMap that throws on isEmpty()
        @SuppressWarnings("unchecked")
        ConcurrentMap<Integer, ?> mockMap = mock(ConcurrentMap.class);
        when(mockMap.isEmpty()).thenThrow(new UnsupportedOperationException("not supported"));
        // Inject the mock into a fresh TTLCache instance via reflection.
        TTLCache<Integer, String> cache = new TTLCache<>(10_000L, -1);
        Field mapField = TTLCache.class.getDeclaredField("cacheMap");
        mapField.setAccessible(true);
        mapField.set(cache, mockMap);
        UnsupportedOperationException thrown = assertThrows(UnsupportedOperationException.class, cache::isEmpty, "isEmpty() should propagate UnsupportedOperationException from underlying map");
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
