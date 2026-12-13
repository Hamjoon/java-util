package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.function.Executable;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LRUCache_containsKey_Test {

    private LRUCache<Integer, String> cache;

    @BeforeEach
    void setupBeforeEach() {
        // a default cache (capacity 3, LOCKING) – individual tests may replace it
        cache = new LRUCache<>(3, LRUCache.StrategyType.LOCKING);
    }

    @AfterEach
    void teardownAfterEach() {
        // ensure the cache is cleared between tests
        if (cache != null) {
            cache.clear();
        }
    }

    /**
     * ---------- test data providers ---------- **
     */
    static Collection<LRUCache.StrategyType> strategies() {
        return Arrays.asList(LRUCache.StrategyType.LOCKING, LRUCache.StrategyType.THREADED);
    }

    /**
     * Helper that uses reflection to replace the private final {@code strategy} field.
     *
     * @param cache    the cache instance whose strategy should be replaced
     * @param strategy the new strategy (may be {@code null})
     */
    private static void setStrategyViaReflection(LRUCache<?, ?> cache, Map<?, ?> strategy) throws Exception {
        Field field = LRUCache.class.getDeclaredField("strategy");
        field.setAccessible(true);
        // Remove final modifier if present (Java 12+ may need additional handling, but for test purposes setAccessible suffices)
        field.set(cache, strategy);
    }

    /**
     * ---------- tests for containsKey ---------- **
     */
    @ParameterizedTest
    @MethodSource("strategies")
    void testContainsKeyWhenKeyIsPresent(LRUCache.StrategyType strategy) {
        cache = new LRUCache<>(5, strategy);
        cache.put(1, "one");
        cache.put(2, "two");
        cache.put(3, "three");
        assertTrue(cache.containsKey(1), "Key 1 should be present");
        assertTrue(cache.containsKey(2), "Key 2 should be present");
        assertTrue(cache.containsKey(3), "Key 3 should be present");
        assertFalse(cache.containsKey(4), "Key 4 should not be present");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void testContainsKeyAfterEviction(LRUCache.StrategyType strategy) {
        // capacity 2 – after inserting 3 distinct keys, the least‑recently‑used one must be evicted
        cache = new LRUCache<>(2, strategy);
        cache.put(10, "A");
        cache.put(20, "B");
        // access 10 to make it MRU
        assertEquals("A", cache.get(10));
        // inserting a third entry should evict key 20
        cache.put(30, "C");
        // give the threaded strategy a moment to clean up (if needed)
        if (strategy == LRUCache.StrategyType.THREADED) {
            try {
                // small pause, not a strict guarantee but sufficient for test stability
                Thread.sleep(200);
            } catch (InterruptedException ignored) {
            }
        }
        assertTrue(cache.containsKey(10), "Key 10 should still be present (MRU)");
        assertTrue(cache.containsKey(30), "Key 30 should be present (newly added)");
        assertFalse(cache.containsKey(20), "Key 20 should have been evicted");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void testContainsKeyWithNullKey(LRUCache.StrategyType strategy) {
        cache = new LRUCache<>(3, strategy);
        cache.put(null, "nullValue");
        assertTrue(cache.containsKey(null), "Cache must report presence of a null key");
        assertEquals("nullValue", cache.get(null), "Value associated with null key should be retrievable");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void testContainsKeyWithNullValue(LRUCache.StrategyType strategy) {
        cache = new LRUCache<>(3, strategy);
        cache.put(99, null);
        assertTrue(cache.containsKey(99), "Key 99 should be present even if its value is null");
        assertTrue(cache.containsValue(null), "Cache should report presence of a null value");
    }

    /**
     * An empty cache must return false for any key, including {@code null}.
     */
    @ParameterizedTest
    @MethodSource("strategies")
    void testContainsKey_EmptyCache(LRUCache.StrategyType strategy) {
        cache = new LRUCache<>(3, strategy);
        assertFalse(cache.containsKey(null), "Empty cache should return false for null key");
        assertFalse(cache.containsKey("anyKey"), "Empty cache should return false for a non‑null key");
    }

    /**
     * After inserting a known entry, {@code containsKey} must return true for that key.
     */
    @ParameterizedTest
    @MethodSource("strategies")
    void testContainsKey_ExistingKey(LRUCache.StrategyType strategy) {
        cache = new LRUCache<>(3, strategy);
        // using Integer key to stay compatible with the generic type of the field
        cache.put(1, "one");
        assertTrue(cache.containsKey(1), "Cache should contain the key that was just added");
    }

    /**
     * A key that was never added must not be reported as present.
     */
    @ParameterizedTest
    @MethodSource("strategies")
    void testContainsKey_NonExistingKey(LRUCache.StrategyType strategy) {
        cache = new LRUCache<>(3, strategy);
        cache.put(1, "one");
        assertFalse(cache.containsKey(2), "Cache should not contain a key that was never added");
    }

    /**
     * After removal, the key must no longer be present.
     */
    @ParameterizedTest
    @MethodSource("strategies")
    void testContainsKey_AfterRemoval(LRUCache.StrategyType strategy) {
        cache = new LRUCache<>(3, strategy);
        cache.put(5, "five");
        assertTrue(cache.containsKey(5), "Pre‑condition: key must be present before removal");
        cache.remove(5);
        assertFalse(cache.containsKey(5), "Key should be absent after removal");
    }

    /**
     * Passing a key of the wrong generic type should simply return false (no exception).
     */
    @ParameterizedTest
    @MethodSource("strategies")
    void testContainsKey_WrongTypeKey(LRUCache.StrategyType strategy) {
        // Cache declared with String keys, Integer values
        LRUCache<String, Integer> stringCache = new LRUCache<>(3, strategy);
        stringCache.put("alpha", 1);
        // Passing an Integer where a String is expected
        assertFalse(stringCache.containsKey(12345), "Wrong‑type key should return false, not throw");
    }

    /**
     * A cache with capacity zero cannot store entries; {@code containsKey} must always be false.
     */
    @ParameterizedTest
    @MethodSource("strategies")
    void testContainsKey_CapacityZero(LRUCache.StrategyType strategy) {
        LRUCache<Integer, String> zeroCapCache = new LRUCache<>(0, strategy);
        zeroCapCache.put(1, "one");
        assertFalse(zeroCapCache.containsKey(1), "Cache with capacity 0 must never contain entries");
        assertFalse(zeroCapCache.containsKey("any"), "Cache with capacity 0 must return false for any key");
    }

    /**
     * When the underlying strategy does not allow {@code null} keys, it may throw {@link NullPointerException}.
     * The exception should propagate out of {@code containsKey}.
     */
    @Test
    void testContainsKey_NullKeyUnsupported() throws Exception {
        // Create a normal cache then replace its strategy with a mock that throws NPE on null key
        cache = new LRUCache<>(3, LRUCache.StrategyType.LOCKING);
        @SuppressWarnings("unchecked")
        Map<Integer, String> mockStrategy = mock(Map.class);
        when(mockStrategy.containsKey(null)).thenThrow(new NullPointerException("null keys not allowed"));
        // inject the mock via reflection
        setStrategyViaReflection(cache, mockStrategy);
        Executable call = () -> cache.containsKey(null);
        assertThrows(NullPointerException.class, call, "NullPointerException should be propagated");
    }

    /**
     * When the underlying strategy enforces a specific key type (e.g., a {@code TreeMap}),
     * passing a key of the wrong type may cause a {@link ClassCastException}.
     * The exception should be propagated.
     */
    @Test
    void testContainsKey_WrongTypeKeyException() throws Exception {
        cache = new LRUCache<>(3, LRUCache.StrategyType.LOCKING);
        @SuppressWarnings("unchecked")
        Map<Integer, String> mockStrategy = mock(Map.class);
        when(mockStrategy.containsKey(any())).thenAnswer(invocation -> {
            Object key = invocation.getArgument(0);
            if (!(key instanceof Integer)) {
                throw new ClassCastException("Expected Integer key");
            }
            return false;
        });
        setStrategyViaReflection(cache, mockStrategy);
        Executable call = () -> cache.containsKey("stringKey");
        assertThrows(ClassCastException.class, call, "ClassCastException should be propagated");
    }

    /**
     * If an {@code LRUCache} instance is constructed (via reflection) with a {@code null}
     * internal strategy, any call to {@code containsKey} must result in a {@link NullPointerException}.
     */
    @Test
    void testContainsKey_StrategyNull() throws Exception {
        // Use the public constructor then null‑out the strategy field
        cache = new LRUCache<>(3, LRUCache.StrategyType.LOCKING);
        setStrategyViaReflection(cache, null);
        Executable call = () -> cache.containsKey("anyKey");
        assertThrows(NullPointerException.class, call, "Calling containsKey with a null strategy should NPE");
    }
}
