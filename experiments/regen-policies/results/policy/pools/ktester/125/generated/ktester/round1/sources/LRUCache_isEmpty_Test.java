package com.cedarsoftware.util;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class LRUCache_isEmpty_Test {

    private LRUCache<Integer, String> cache;

    @BeforeEach
    void setupBeforeEach() {
        // Use the locking strategy for deterministic behavior in unit tests.
        cache = new LRUCache<>(3, LRUCache.StrategyType.LOCKING);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the cache is cleared so that each test starts with a fresh state.
        cache.clear();
    }

    @AfterAll
    static void teardownAfterAll() {
        // Shut down any background threads used by the threaded strategy (a no‑op for LOCKING).
        ThreadedLRUCacheStrategy.shutdown();
    }

    /* --------------------------------------------------------------------- */
    private static void injectStrategy(LRUCache<?, ?> target, Map<?, ?> strategy) throws Exception {
        Field f = LRUCache.class.getDeclaredField("strategy");
        f.setAccessible(true);
        f.set(target, strategy);
    }

    @Test
    void testIsEmptyReturnsTrueForNewCache() {
        // Given: a newly created cache (already set up in @BeforeEach)
        // When: checking emptiness
        boolean empty = cache.isEmpty();
        // Then: the cache should be empty
        assertTrue(empty, "A newly created cache must be empty");
        assertEquals(0, cache.size(), "Size of a newly created cache must be 0");
    }

    @Test
    void testIsEmptyReturnsFalseAfterPut() {
        // Given: a cache with a single entry
        cache.put(1, "A");
        // When: checking emptiness
        boolean empty = cache.isEmpty();
        // Then: the cache should not be empty
        assertFalse(empty, "Cache with entries must report not empty");
        assertEquals(1, cache.size(), "Size should reflect the number of inserted entries");
    }

    @Test
    void testIsEmptyWithNullKeyAndValue() {
        // Given: a cache containing a null key and null value
        cache.put(null, null);
        // When: checking emptiness
        boolean empty = cache.isEmpty();
        // Then: the cache must not be empty
        assertFalse(empty, "Cache containing a null key/value must not be empty");
        assertTrue(cache.containsKey(null), "Cache should contain the null key");
        assertTrue(cache.containsValue(null), "Cache should contain the null value");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testIsEmptyAfterClear() {
        // Populate the cache
        cache.put(1, "A");
        cache.put(2, "B");
        assertFalse(cache.isEmpty(), "Pre‑condition: cache should not be empty");
        // Clear it
        cache.clear();
        // Verify emptiness
        assertTrue(cache.isEmpty(), "Cache must be empty after clear()");
        assertEquals(0, cache.size(), "Size must be zero after clear()");
    }

    /* --------------------------------------------------------------------- */
//     @Test
//     void testIsEmptyWithMockedStrategyReturnsTrue() throws Exception {
//         // Create a mock Map that reports empty
//         @SuppressWarnings("unchecked")
//         Map<Integer, String> mockMap = mock(Map.class);
//         when(mockMap.isEmpty()).thenReturn(true);
//         // Inject the mock into the cache via reflection
//         injectStrategy(cache, mockMap);
//         // Call isEmpty and verify delegation
//         assertTrue(cache.isEmpty(), "LRUCache should forward isEmpty() and return true");
//         verify(mockMap, times(1)).isEmpty();
//     }

//     @Test
//     void testIsEmptyWithMockedStrategyReturnsFalse() throws Exception {
//         @SuppressWarnings("unchecked")
//         Map<Integer, String> mockMap = mock(Map.class);
//         when(mockMap.isEmpty()).thenReturn(false);
//         injectStrategy(cache, mockMap);
//         assertFalse(cache.isEmpty(), "LRUCache should forward isEmpty() and return false");
//         verify(mockMap, times(1)).isEmpty();
//     }

    /* --------------------------------------------------------------------- */
    @Test
    void testIsEmptyAfterRemovingSoleEntry() {
        cache.put(42, "Answer");
        assertFalse(cache.isEmpty(), "Pre‑condition: cache not empty after put");
        cache.remove(42);
        assertTrue(cache.isEmpty(), "Cache must be empty after removing its only entry");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testIsEmptyAfterPutAllNonEmpty() {
        Map<Integer, String> source = new HashMap<>();
        source.put(1, "A");
        source.put(2, "B");
        source.put(3, "C");
        cache.putAll(source);
        assertFalse(cache.isEmpty(), "Cache must not be empty after putAll with entries");
        assertEquals(3, cache.size(), "Size should reflect number of entries added via putAll");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testIsEmptyAfterPutAllEmpty() {
        cache.putAll(Collections.emptyMap());
        assertTrue(cache.isEmpty(), "Cache should remain empty after putAll with an empty map");
        assertEquals(0, cache.size(), "Size must stay zero");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testIsEmptyAfterShutdownClearsCache() {
        cache.put(1, "A");
        cache.put(2, "B");
        assertFalse(cache.isEmpty(), "Pre‑condition: cache not empty before shutdown");
        // According to docs, shutdown clears the strategy
        cache.shutdown();
        assertTrue(cache.isEmpty(), "Cache must be empty after shutdown()");
        assertEquals(0, cache.size(), "Size must be zero after shutdown");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testIsEmptyThreadedStrategyInitiallyEmpty() {
        LRUCache<Integer, String> threadedCache = new LRUCache<>(3, LRUCache.StrategyType.THREADED);
        assertTrue(threadedCache.isEmpty(), "Threaded strategy cache should be empty initially");
        // clean up
        threadedCache.clear();
    }

    @Test
    void testIsEmptyThreadedStrategyAfterPut() {
        LRUCache<Integer, String> threadedCache = new LRUCache<>(3, LRUCache.StrategyType.THREADED);
        threadedCache.put(10, "ten");
        assertFalse(threadedCache.isEmpty(), "Threaded strategy cache should not be empty after put");
        // clean up
        threadedCache.clear();
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testIsEmptyWithNullUnderlyingStrategyThrowsNPE() throws Exception {
        // Use reflection to set the private 'strategy' field to null
        injectStrategy(cache, null);
        // Expect NPE when calling isEmpty()
        assertThrows(NullPointerException.class, () -> cache.isEmpty(), "Calling isEmpty() with a null backing map must throw NullPointerException");
    }

    /* --------------------------------------------------------------------- */
//     @Test
//     void testIsEmptyPropagatesIllegalStateException() throws Exception {
//         @SuppressWarnings("unchecked")
//         Map<Integer, String> mockMap = mock(Map.class);
//         when(mockMap.isEmpty()).thenThrow(new IllegalStateException("boom"));
//         injectStrategy(cache, mockMap);
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> cache.isEmpty(), "LRUCache.isEmpty() must propagate IllegalStateException");
//         assertEquals("boom", ex.getMessage());
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void testIsEmptyPropagatesUnsupportedOperationException() throws Exception {
//         @SuppressWarnings("unchecked")
//         Map<Integer, String> mockMap = mock(Map.class);
//         when(mockMap.isEmpty()).thenThrow(new UnsupportedOperationException("not supported"));
//         injectStrategy(cache, mockMap);
//         UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> cache.isEmpty(), "LRUCache.isEmpty() must propagate UnsupportedOperationException");
//         assertEquals("not supported", ex.getMessage());
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void testIsEmptyPropagatesConcurrentModificationException() throws Exception {
//         @SuppressWarnings("unchecked")
//         Map<Integer, String> mockMap = mock(Map.class);
//         when(mockMap.isEmpty()).thenThrow(new java.util.ConcurrentModificationException("concurrent"));
//         injectStrategy(cache, mockMap);
//         java.util.ConcurrentModificationException ex = assertThrows(java.util.ConcurrentModificationException.class, () -> cache.isEmpty(), "LRUCache.isEmpty() must propagate ConcurrentModificationException");
//         assertEquals("concurrent", ex.getMessage());
//     }
}