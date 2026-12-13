package com.cedarsoftware.util;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class LRUCache_put_Test {

    /**
     * Cache instance used by the tests.
     */
    private LRUCache<Integer, String> cache;

    /**
     * Creates a fresh cache before each test method.
     */
    @BeforeEach
    void setupBeforeEach() {
        // Default to LOCKING – individual tests can replace it with the desired strategy.
        cache = new LRUCache<>(3, LRUCache.StrategyType.LOCKING);
    }

    /**
     * No per‑test teardown needed for the current tests.
     */
    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the cache to avoid cross‑test interference.
        cache.clear();
    }

    /**
     * Shut down the thread pool used by the threaded strategy after all tests have run.
     */
    @AfterAll
    static void teardownAfterAll() {
        ThreadedLRUCacheStrategy.shutdown();
    }

    /**
     * Provides the two strategy types supported by {@link LRUCache}.
     */
    static Collection<LRUCache.StrategyType> strategies() {
        return Arrays.asList(LRUCache.StrategyType.LOCKING, LRUCache.StrategyType.THREADED);
    }

    /**
     * Helper method that uses reflection to replace the private final {@code strategy}
     * field of an {@link LRUCache} instance.
     *
     * @param target   the cache whose strategy should be replaced
     * @param newValue the new strategy map (may be {@code null})
     * @throws Exception if reflection fails
     */
    private static void setStrategyField(LRUCache<?, ?> target, Map<?, ?> newValue) throws Exception {
        Field field = LRUCache.class.getDeclaredField("strategy");
        field.setAccessible(true);
        // Remove final modifier if present (Java 12+ may require additional handling, but for test purposes setAccessible suffices)
        field.set(target, newValue);
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void putAndGet_basicFunctionality(LRUCache.StrategyType strategy) {
        cache = new LRUCache<>(3, strategy);
        assertNull(cache.put(1, "A"));
        assertNull(cache.put(2, "B"));
        assertNull(cache.put(3, "C"));
        assertEquals("A", cache.get(1));
        assertEquals("B", cache.get(2));
        assertEquals("C", cache.get(3));
        assertEquals(3, cache.size());
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void put_overwritesExistingEntry_returnsPreviousValue(LRUCache.StrategyType strategy) {
        cache = new LRUCache<>(3, strategy);
        cache.put(1, "first");
        String previous = cache.put(1, "second");
        assertEquals("first", previous);
        assertEquals("second", cache.get(1));
        assertEquals(1, cache.size());
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void put_acceptsNullKeyAndValue(LRUCache.StrategyType strategy) {
        cache = new LRUCache<>(3, strategy);
        // null key, non‑null value
        assertNull(cache.put(null, "value"));
        assertTrue(cache.containsKey(null));
        assertTrue(cache.containsValue("value"));
        assertEquals("value", cache.get(null));
        // null key, null value (overwrite)
        assertEquals("value", cache.put(null, null));
        assertTrue(cache.containsKey(null));
        assertTrue(cache.containsValue(null));
        assertNull(cache.get(null));
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void put_triggersEvictionWhenCapacityExceeded(LRUCache.StrategyType strategy) throws InterruptedException {
        // Use a capacity of 2 to make the eviction observable quickly.
        cache = new LRUCache<>(2, strategy);
        cache.put(1, "A");
        cache.put(2, "B");
        // Access key 1 to make it most‑recently used.
        assertEquals("A", cache.get(1));
        // Adding a third entry should evict the least‑recently used (key 2).
        cache.put(3, "C");
        // For the threaded strategy eviction happens asynchronously, so we wait a short time.
        if (strategy == LRUCache.StrategyType.THREADED) {
            // give the cleanup thread a chance to run
            Thread.sleep(200);
        }
        assertTrue(cache.containsKey(1), "Key 1 should still be present");
        assertTrue(cache.containsKey(3), "Key 3 should be present");
        assertFalse(cache.containsKey(2), "Key 2 should have been evicted");
        assertNull(cache.get(2));
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void put_returnsPreviousValueWhenKeyAlreadyExists(LRUCache.StrategyType strategy) {
        cache = new LRUCache<>(3, strategy);
        cache.put(10, "old");
        String previous = cache.put(10, "new");
        assertEquals("old", previous);
        assertEquals("new", cache.get(10));
    }

    /**
     * Verify that a RuntimeException thrown by the underlying strategy is
     * propagated unchanged by {@code LRUCache.put}.
     */
//     @Test
//     void put_propagatesRuntimeExceptionFromStrategy() throws Exception {
//         // Create a mock map that throws on put
//         @SuppressWarnings("unchecked")
//         Map<Integer, String> mockStrategy = mock(Map.class);
//         when(mockStrategy.put(anyInt(), anyString())).thenThrow(new RuntimeException("Strategy failure"));
//         // Inject the mock via reflection
//         setStrategyField(cache, mockStrategy);
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> cache.put(99, "boom"));
//         assertEquals("Strategy failure", ex.getMessage());
//     }

    /**
     * After calling {@code shutdown()}, any subsequent {@code put} must throw
     * {@link IllegalStateException}.
     */
    @Test
    void put_afterShutdown_throwsIllegalStateException() {
        cache.shutdown();
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> cache.put(1, "value"));
        assertTrue(ex.getMessage().contains("shut down"));
    }

    /**
     * Clear the cache and then reuse it – the entry should be treated as new.
     */
    @Test
    void clear_andReuse_putAfterClear_returnsNull() {
        assertNull(cache.put(42, "first"));
        // no return value, just ensure it empties the cache
        cache.clear();
        assertNull(cache.put(42, "second"));
        assertEquals("second", cache.get(42));
    }

    /**
     * Simulate a strategy that does not allow null keys – it should throw
     * {@link IllegalArgumentException} which must be propagated.
     */
//     @Test
//     void put_nullKeyDisallowed_propagatesIllegalArgumentException() throws Exception {
//         @SuppressWarnings("unchecked")
//         Map<Integer, String> mockStrategy = mock(Map.class);
//         when(mockStrategy.put(isNull(), anyString())).thenThrow(new IllegalArgumentException("null keys not allowed"));
//         setStrategyField(cache, mockStrategy);
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> cache.put(null, "value"));
//         assertEquals("null keys not allowed", ex.getMessage());
//     }

    /**
     * Simulate a strategy that does not allow null values – it should throw
     * {@link IllegalArgumentException} which must be propagated.
     */
//     @Test
//     void put_nullValueDisallowed_propagatesIllegalArgumentException() throws Exception {
//         @SuppressWarnings("unchecked")
//         Map<Integer, String> mockStrategy = mock(Map.class);
//         when(mockStrategy.put(anyInt(), isNull())).thenThrow(new IllegalArgumentException("null values not allowed"));
//         setStrategyField(cache, mockStrategy);
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> cache.put(7, null));
//         assertEquals("null values not allowed", ex.getMessage());
//     }

    /**
     * Verify that a {@link ClassCastException} caused by a mismatched key type
     * is propagated.
     */
//     @Test
//     void put_keyTypeMismatch_propagatesClassCastException() throws Exception {
//         // Use a raw LRUCache to bypass compile‑time generic checks
//         LRUCache rawCache = new LRUCache<>(3, LRUCache.StrategyType.LOCKING);
//         @SuppressWarnings("unchecked")
//         Map rawStrategy = mock(Map.class);
//         when(rawStrategy.put(any(), any())).thenThrow(new ClassCastException("Key type mismatch"));
//         setStrategyField(rawCache, rawStrategy);
//         assertThrows(ClassCastException.class, () -> rawCache.put(12345, 99));
//     }

    /**
     * Verify that a {@link ClassCastException} caused by a mismatched value type
     * is propagated.
     */
//     @Test
//     void put_valueTypeMismatch_propagatesClassCastException() throws Exception {
//         // Use a raw LRUCache to bypass compile‑time generic checks
//         LRUCache rawCache = new LRUCache<>(3, LRUCache.StrategyType.LOCKING);
//         @SuppressWarnings("unchecked")
//         Map rawStrategy = mock(Map.class);
//         when(rawStrategy.put(any(), any())).thenThrow(new ClassCastException("Value type mismatch"));
//         setStrategyField(rawCache, rawStrategy);
//         assertThrows(ClassCastException.class, () -> rawCache.put("validKey", "stringValue"));
//     }

    /**
     * When the backing map is unmodifiable, a {@link UnsupportedOperationException}
     * should be thrown and propagated.
     */
    @Test
    void put_unmodifiableStrategy_propagatesUnsupportedOperationException() throws Exception {
        Map<Integer, String> unmodifiable = Collections.unmodifiableMap(new HashMap<>());
        setStrategyField(cache, unmodifiable);
        assertThrows(UnsupportedOperationException.class, () -> cache.put(1, "value"));
    }

    /**
     * If the internal {@code strategy} field is {@code null}, any call to {@code put}
     * must result in a {@link NullPointerException}.
     */
    @Test
    void put_nullStrategyReference_throwsNullPointerException() throws Exception {
        setStrategyField(cache, null);
        assertThrows(NullPointerException.class, () -> cache.put(1, "value"));
    }
}