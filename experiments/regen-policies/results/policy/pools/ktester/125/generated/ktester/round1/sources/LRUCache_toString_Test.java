package com.cedarsoftware.util;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.provider.Arguments;
import java.lang.reflect.Field;
import java.util.AbstractMap.SimpleEntry;
import java.util.function.Consumer;

@ExtendWith(MockitoExtension.class)
class LRUCache_toString_Test {

    private LRUCache<Integer, String> cache;

    @BeforeEach
    void setupBeforeEach() {
        // The cache is created inside each test (via setUpCache) so we start with a clean reference.
        cache = null;
    }

    @AfterEach
    void teardownAfterEach() {
        if (cache != null) {
            cache.clear();
        }
    }

    @AfterAll
    static void teardownAfterAll() {
        // Ensure the thread pool used by the threaded strategy is terminated.
        ThreadedLRUCacheStrategy.shutdown();
    }

    static Stream<LRUCache.StrategyType> strategies() {
        return Stream.of(LRUCache.StrategyType.LOCKING, LRUCache.StrategyType.THREADED);
    }

    private void setUpCache(LRUCache.StrategyType type) {
        // capacity 3 is enough for the tests that do not rely on eviction.
        cache = new LRUCache<>(3, type);
    }

    /**
     * Delegation test cases – each case provides a way to configure the
     * underlying {@code strategy} map and the expected result of {@code toString()}.
     */
    private static Stream<Arguments> delegationCases() {
        // 1. Empty standard HashMap
        Consumer<LRUCache<Integer, String>> emptyMapSetup = cache -> {
            try {
                setStrategy(cache, new HashMap<>());
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        };
        // 2. LinkedHashMap with two ordered entries
        Consumer<LRUCache<Integer, String>> linkedMapSetup = cache -> {
            try {
                Map<String, Integer> map = new LinkedHashMap<>();
                map.put("one", 1);
                map.put("two", 2);
                // Cast is safe because we only read via toString()
                setStrategy((LRUCache) cache, (Map) map);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        };
        // 3. Custom map that overrides toString()
        Consumer<LRUCache<Integer, String>> customMapSetup = cache -> {
            try {
                Map<String, Integer> custom = new AbstractMap<String, Integer>() {

                    private final Map<String, Integer> delegate = new LinkedHashMap<>();

                    @Override
                    public Set<Entry<String, Integer>> entrySet() {
                        return delegate.entrySet();
                    }

                    @Override
                    public String toString() {
                        return "CustomStrategy";
                    }
                };
                setStrategy((LRUCache) cache, (Map) custom);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        };
        // 4. Strategy set to null (expect NPE)
        Consumer<LRUCache<Integer, String>> nullStrategySetup = cache -> {
            try {
                setStrategy(cache, null);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        };
        return Stream.of(Arguments.of("empty HashMap", "{}", emptyMapSetup, false, null), Arguments.of("LinkedHashMap with two entries", "{one=1, two=2}", linkedMapSetup, false, null), Arguments.of("custom Map overriding toString()", "CustomStrategy", customMapSetup, false, null), Arguments.of("null strategy field", null, nullStrategySetup, true, NullPointerException.class));
    }

    /**
     * Dynamic delegation cases – start with a fresh cache (empty underlying map),
     * perform operations via the public API, then verify the string representation.
     */
    private static Stream<Arguments> dynamicCases() {
        // Case 1 – three puts, expect insertion order.
        Consumer<LRUCache<Integer, String>> threePuts = c -> {
            c.put(1, "alpha");
            c.put(2, "beta");
            c.put(3, "gamma");
        };
        // Expected string (LinkedHashMap preserves insertion order).
        String expectedThree = "{1=alpha, 2=beta, 3=gamma}";
        // Case 2 – null key and null value.
        Consumer<LRUCache<Integer, String>> nullKeyValue = c -> {
            c.put(null, "value");
            c.put(42, null);
        };
        String expectedNulls = "{null=value, 42=null}";
        return Stream.of(Arguments.of("three entries after puts", expectedThree, threePuts), Arguments.of("null key and null value handling", expectedNulls, nullKeyValue));
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void toStringReflectsCurrentEntries(LRUCache.StrategyType strategy) {
        setUpCache(strategy);
        // Populate the cache
        cache.put(1, "A");
        cache.put(2, "B");
        cache.put(3, "C");
        // Build an equivalent reference map (LinkedHashMap preserves insertion order)
        Map<Integer, String> reference = new LinkedHashMap<>();
        reference.put(1, "A");
        reference.put(2, "B");
        reference.put(3, "C");
        assertEquals(reference.toString(), cache.toString(), "LRUCache.toString() should delegate to the underlying strategy's map representation");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void toStringHandlesNullKeyAndValue(LRUCache.StrategyType strategy) {
        setUpCache(strategy);
        cache.put(null, null);
        cache.put(1, null);
        cache.put(null, "value");
        Map<Integer, String> reference = new LinkedHashMap<>();
        // last put for null key wins
        reference.put(null, "value");
        reference.put(1, null);
        assertEquals(reference.toString(), cache.toString(), "toString() must correctly represent null keys and values");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void toStringUpdatesAfterEviction(LRUCache.StrategyType strategy) {
        // Use a small capacity to force eviction
        cache = new LRUCache<>(2, strategy);
        // cache: 1
        cache.put(1, "A");
        // cache: 1,2
        cache.put(2, "B");
        // access 1 -> makes it most-recently used
        cache.get(1);
        // should evict 2
        cache.put(3, "C");
        // Build expected map after eviction
        Map<Integer, String> expected = new LinkedHashMap<>();
        expected.put(1, "A");
        expected.put(3, "C");
        // Because the threaded strategy evicts asynchronously, wait briefly for the cleanup thread.
        if (strategy == LRUCache.StrategyType.THREADED) {
            long deadline = System.currentTimeMillis() + 2000;
            while (System.currentTimeMillis() < deadline && cache.containsKey(2)) {
                try {
                    Thread.sleep(50);
                } catch (InterruptedException ignored) {
                }
            }
        }
        assertFalse(cache.containsKey(2), "Key 2 should have been evicted");
        assertEquals(expected.toString(), cache.toString(), "toString() must reflect the current state after eviction");
    }

    @ParameterizedTest
    @MethodSource("strategies")
    void toStringOnEmptyCache(LRUCache.StrategyType strategy) {
        setUpCache(strategy);
        assertEquals("{}", cache.toString(), "An empty LRUCache should produce an empty map representation");
    }

    @SuppressWarnings("unchecked")
    private static <K, V> void setStrategy(LRUCache<K, V> cache, Map<K, V> newStrategy) throws Exception {
        Field f = LRUCache.class.getDeclaredField("strategy");
        f.setAccessible(true);
        f.set(cache, newStrategy);
    }

    @ParameterizedTest(name = "[{index}] Delegation test – {0}")
    @MethodSource("delegationCases")
    void toStringDelegationTests(String description, String expected, Consumer<LRUCache<Integer, String>> strategySetup, boolean expectException, Class<? extends Throwable> exceptionClass) throws Exception {
        // Use LOCKING strategy for construction – the actual strategy will be replaced via reflection.
        setUpCache(LRUCache.StrategyType.LOCKING);
        assertNotNull(cache, "Cache must be instantiated before manipulation");
        // Apply the custom strategy configuration.
        strategySetup.accept(cache);
        if (expectException) {
            // When the internal strategy is null, toString() should throw NPE.
            assertThrows(exceptionClass, cache::toString, "Expected toString() to throw " + exceptionClass.getSimpleName());
        } else {
            // Normal delegation – the result must equal the expected string.
            assertEquals(expected, cache.toString(), "toString() did not delegate correctly for case: " + description);
        }
    }

    @ParameterizedTest(name = "[{index}] Dynamic delegation – {0}")
    @MethodSource("dynamicCases")
    void toStringDynamicDelegationTests(String description, String expected, Consumer<LRUCache<Integer, String>> mutator) {
        // Use LOCKING strategy (behaviour is identical for both strategies regarding toString()).
        setUpCache(LRUCache.StrategyType.LOCKING);
        assertNotNull(cache, "Cache must be instantiated before mutation");
        // Apply the mutations (puts, nulls, etc.).
        mutator.accept(cache);
        // Verify the string representation matches the expected map view.
        assertEquals(expected, cache.toString(), "toString() did not reflect the expected state for case: " + description);
    }
}
