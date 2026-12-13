package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.concurrent.ConcurrentMap;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.mockito.Mockito.*;

class TTLCache_size_Test {

    private TTLCache<Integer, String> ttlCache;

    @FunctionalInterface
    private interface CacheAction {

        void accept(TTLCache<Integer, String> cache);
    }

    /**
     * Create a fresh cache before each test.
     * A TTL of 10 000 ms (10 s) and no size limit is sufficient for the size‑related tests.
     */
    @BeforeEach
    void setupBeforeEach() {
        ttlCache = new TTLCache<>(10_000L, -1);
    }

    /**
     * Ensure the cache is cleared after each test so that a previous test cannot affect the next one.
     */
    @AfterEach
    void teardownAfterEach() {
        ttlCache.clear();
    }

    /**
     * The TTLCache class uses a static background thread for purging expired entries.
     * It must be shut down after all tests have run to avoid thread‑leak warnings.
     */
    @AfterAll
    static void teardownAfterAll() {
        TTLCache.shutdown();
    }

    /**
     * Provides a stream of arguments where each entry contains:
     * <ul>
     *   <li>a description (for readability in test reports),</li>
     *   <li>a lambda that mutates the cache to reach the desired state,</li>
     *   <li>the expected size after the mutation.</li>
     * </ul>
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> sizeScenarios() {
        return Stream.of(// case 1 – newly created cache, expected size 0
        arguments("empty cache", (CacheAction) TTLCache::clear, 0), // case 2 – one entry inserted, expected size 1
        arguments("single entry", (CacheAction) c -> c.put(1, "A"), 1), // case 3 – three distinct entries inserted, expected size 3
        arguments("three entries", (CacheAction) c -> {
            c.put(1, "A");
            c.put(2, "B");
            c.put(3, "C");
        }, 3), // case 4 – three entries then remove one, expected size 2
        arguments("remove one of three", (CacheAction) c -> {
            c.put(1, "A");
            c.put(2, "B");
            c.put(3, "C");
            c.remove(2);
        }, 2), // case 5 – non‑empty cache cleared, expected size 0
        arguments("clear after inserts", (CacheAction) c -> {
            c.put(1, "A");
            c.put(2, "B");
            c.clear();
        }, 0));
    }

    @Test
    void sizeWhenEmpty() {
        assertEquals(0, ttlCache.size(), "A newly created cache should be empty");
        assertTrue(ttlCache.isEmpty(), "isEmpty() must agree with size() == 0");
    }

    @Test
    void sizeAfterAddingEntries() {
        ttlCache.put(1, "A");
        ttlCache.put(2, "B");
        ttlCache.put(3, "C");
        assertEquals(3, ttlCache.size(), "Size should reflect the number of inserted entries");
        assertFalse(ttlCache.isEmpty(), "Cache should not be empty after puts");
    }

    @Test
    void sizeAfterRemovingEntries() {
        ttlCache.put(1, "A");
        ttlCache.put(2, "B");
        ttlCache.put(3, "C");
        ttlCache.remove(2);
        assertEquals(2, ttlCache.size(), "Size must decrease after a removal");
        ttlCache.remove(1);
        ttlCache.remove(3);
        assertEquals(0, ttlCache.size(), "All entries removed => size 0");
        assertTrue(ttlCache.isEmpty(), "Cache should be empty after removing everything");
    }

    @Test
    void sizeAfterExpiration() throws InterruptedException {
        // Use a short TTL and a short cleanup interval so the test runs quickly
        ttlCache = new TTLCache<>(200L, -1, 50L);
        ttlCache.put(1, "A");
        ttlCache.put(2, "B");
        ttlCache.put(3, "C");
        assertEquals(3, ttlCache.size(), "Size before expiration must be 3");
        // Wait longer than the TTL; the background purge task will clean the entries
        Thread.sleep(300L);
        // The purge may not have run instantly; give it a tiny extra window
        Thread.sleep(50L);
        assertEquals(0, ttlCache.size(), "All entries should have expired");
        assertTrue(ttlCache.isEmpty(), "Cache should be empty after expiration");
    }

    @Test
    void sizeWithLRUEviction() {
        // Max size = 3, TTL long enough that eviction is the only factor
        ttlCache = new TTLCache<>(10_000L, 3);
        ttlCache.put(1, "A");
        ttlCache.put(2, "B");
        ttlCache.put(3, "C");
        assertEquals(3, ttlCache.size(), "Cache should be full (size 3)");
        // Access key 1 to make it most‑recently used
        ttlCache.get(1);
        // Adding a fourth entry should evict the least‑recently used (key 2)
        ttlCache.put(4, "D");
        assertEquals(3, ttlCache.size(), "Size stays at maxSize after LRU eviction");
        assertNull(ttlCache.get(2), "Key 2 should have been evicted");
        assertEquals("A", ttlCache.get(1));
        assertEquals("D", ttlCache.get(4));
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("sizeScenarios")
    void sizeParameterized(String description, CacheAction action, int expectedSize) {
        // Apply the supplied actions to the freshly created cache
        action.accept(ttlCache);
        assertEquals(expectedSize, ttlCache.size(), () -> String.format("Size mismatch for scenario \"%s\"", description));
        // Verify consistency with isEmpty()
        assertEquals(expectedSize == 0, ttlCache.isEmpty(), () -> "isEmpty() should be consistent with size()");
    }

    @Test
    @DisplayName("size() throws NullPointerException when internal cacheMap is null")
    void sizeThrowsWhenCacheMapIsNull() throws Exception {
        // Use reflection to set the private final field to null
        Field mapField = TTLCache.class.getDeclaredField("cacheMap");
        mapField.setAccessible(true);
        mapField.set(ttlCache, null);
        assertThrows(NullPointerException.class, ttlCache::size, "Calling size() with a null internal map should throw NPE");
    }

    @Test
    @DisplayName("size() propagates RuntimeException thrown by underlying ConcurrentMap")
    void sizePropagatesRuntimeExceptionFromMap() throws Exception {
        // Mock a ConcurrentMap that throws when size() is invoked
        @SuppressWarnings("unchecked")
        ConcurrentMap<Integer, Object> mockMap = mock(ConcurrentMap.class);
        when(mockMap.size()).thenThrow(new RuntimeException("simulated failure"));
        // Inject the mock via reflection
        Field mapField = TTLCache.class.getDeclaredField("cacheMap");
        mapField.setAccessible(true);
        mapField.set(ttlCache, mockMap);
        RuntimeException ex = assertThrows(RuntimeException.class, ttlCache::size, "size() should propagate RuntimeException from the underlying map");
        assertEquals("simulated failure", ex.getMessage(), "Exception message should be preserved");
    }
}
