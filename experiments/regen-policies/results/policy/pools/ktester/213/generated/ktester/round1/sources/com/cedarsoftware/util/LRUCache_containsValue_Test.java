package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import java.util.function.Consumer;

@ExtendWith(MockitoExtension.class)
class LRUCache_containsValue_Test {

    /**
     * Cache instance used by the non‑parameterized tests.
     */
    private LRUCache<Integer, String> cache;

    /**
     * Simple holder to keep the per‑scenario setup logic.
     */
    private static class SetupHolder {

        private static final Map<String, Consumer<LRUCache<Integer, Object>>> map = new HashMap<>();

        static void register(String key, Consumer<LRUCache<Integer, Object>> setup) {
            map.put(key, setup);
        }

        static Consumer<LRUCache<Integer, Object>> get(String key) {
            return map.get(key);
        }
    }

    /**
     * Simple value object with proper equals/hashCode based on an internal field.
     */
    private static class CustomValue {

        private final String id;

        CustomValue(String id) {
            this.id = id;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof CustomValue))
                return false;
            CustomValue that = (CustomValue) o;
            return Objects.equals(id, that.id);
        }

        @Override
        public int hashCode() {
            return Objects.hash(id);
        }
    }

    /**
     * Value object whose equals method always throws.
     */
    private static class BadEquals {

        @Override
        public boolean equals(Object obj) {
            throw new IllegalStateException("Bad equals invoked");
        }
    }

    /**
     * -------------------------------------------------------------
     *  Per‑test fixtures
     *  -------------------------------------------------------------
     */
    @BeforeEach
    void setupBeforeEach() {
        // Use the locking strategy by default (capacity 3 is enough for the tests)
        cache = new LRUCache<>(3);
        // Retrieve the description from the test name and run the associated setup.
//         String displayName = testInfo.getDisplayName();
        // The display name format is: "{index}: {description}"
        int colon = displayName.indexOf(":");
        if (colon > 0) {
            String desc = displayName.substring(colon + 2);
            Consumer<LRUCache<Integer, Object>> setup = SetupHolder.get(desc);
            if (setup != null) {
//                 setup.accept(cache);
            }
        }
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly necessary but keeps the pattern clear
        cache = null;
    }

    /**
     * -------------------------------------------------------------
     *  Helper for parameterized tests – runs the same assertions for
     *  both supported strategies.
     *  -------------------------------------------------------------
     */
    static Collection<LRUCache.StrategyType> strategies() {
        return Arrays.asList(LRUCache.StrategyType.LOCKING, LRUCache.StrategyType.THREADED);
    }

    /**
     * Provides arguments for {@link #testContainsValueScenarios(String, Object, boolean)}.
     */
    static Stream<Arguments> normalScenarios() {
        // Build the raw scenario tuples (description, query, expected, setup)
        return Stream.of(// 1. value "apple" present
        Arguments.of("Cache contains a mapping with value \"apple\"; should return true.", "apple", true, (Consumer<LRUCache<Integer, Object>>) c -> c.put(1, "apple")), // 2. value "banana" absent
        Arguments.of("Cache does not contain any mapping with value \"banana\"; should return false.", "banana", false, (Consumer<LRUCache<Integer, Object>>) c -> c.put(1, "apple")), // 3. null present
        Arguments.of("Cache contains a mapping whose value is null; should return true.", null, true, (Consumer<LRUCache<Integer, Object>>) c -> c.put(1, null)), // 4. null absent
        Arguments.of("Cache has no null values; should return false.", null, false, (Consumer<LRUCache<Integer, Object>>) c -> c.put(1, "something")), // 5. empty cache
        Arguments.of("Cache is empty; any containsValue call should return false.", "any", false, (Consumer<LRUCache<Integer, Object>>) c -> {
        }), // 6. duplicate values
        Arguments.of("Cache contains multiple keys mapping to the same value \"duplicate\"; should return true.", "duplicate", true, (Consumer<LRUCache<Integer, Object>>) c -> {
            c.put(1, "duplicate");
            c.put(2, "duplicate");
        }), // 7. distinct String instance equal to "apple"
        Arguments.of("Cache contains \"apple\"; query uses a distinct but equal String instance; should return true.", new String("apple"), true, (Consumer<LRUCache<Integer, Object>>) c -> c.put(1, "apple")), // 8. Integer 123 against String values
        Arguments.of("Cache stores only String values; querying with Integer 123 should return false.", 123, false, (Consumer<LRUCache<Integer, Object>>) c -> c.put(1, "one")), // 9. putAll with value "merged"
        Arguments.of("After putAll with a map that includes the value \"merged\", containsValue should return true.", "merged", true, (Consumer<LRUCache<Integer, Object>>) c -> {
            Map<Integer, String> m = new HashMap<>();
            m.put(1, "merged");
            c.putAll(m);
        }), // 10. orphan values removed
        Arguments.of("All keys that mapped to \"orphan\" have been removed; should return false.", "orphan", false, (Consumer<LRUCache<Integer, Object>>) c -> {
            c.put(1, "orphan");
            c.put(2, "orphan");
            c.remove(1);
            c.remove(2);
        }), // 11. custom value equality
        Arguments.of("Cache stores a custom value; querying with an equal but distinct instance should return true.", new CustomValue("key1"), true, (Consumer<LRUCache<Integer, Object>>) c -> c.put(1, new CustomValue("key1"))), // 12. Double.NaN handling
        Arguments.of("Cache contains Double.NaN; containsValue(Double.NaN) should return true.", Double.NaN, true, (Consumer<LRUCache<Integer, Object>>) c -> c.put(1, Double.NaN)), // 13. Boolean true handling
        Arguments.of("Cache stores Boolean true; containsValue(true) should return true.", true, true, (Consumer<LRUCache<Integer, Object>>) c -> c.put(1, true)), // 14. eviction scenario
        Arguments.of("After LRU eviction, earliest entry with value \"evicted\" is removed; should return false.", "evicted", false, (Consumer<LRUCache<Integer, Object>>) c -> {
            c.put(1, "evicted");
            c.put(2, "a");
            c.put(3, "b");
            c.get(2);
            c.put(4, "c");
        })).// First mapping: keep the original tuple but expose the setup later
        map(arg -> {
            String desc = (String) arg.get()[0];
            Object query = arg.get()[1];
            boolean expected = (boolean) arg.get()[2];
            @SuppressWarnings("unchecked")
            Consumer<LRUCache<Integer, Object>> setup = (Consumer<LRUCache<Integer, Object>>) arg.get()[3];
            return Arguments.of(desc, query, expected, setup);
        }).// Second mapping: register the setup and provide only the three values needed by the test method
        map(arg -> {
            String desc = (String) arg.get()[0];
            Object query = arg.get()[1];
            boolean expected = (boolean) arg.get()[2];
            @SuppressWarnings("unchecked")
            Consumer<LRUCache<Integer, Object>> setup = (Consumer<LRUCache<Integer, Object>>) arg.get()[3];
            SetupHolder.register(desc, setup);
            return Arguments.of(desc, query, expected);
        });
    }

    /**
     * -------------------------------------------------------------
     *  Basic positive case – a value that has been put into the cache
     *  must be reported by {@code containsValue}.
     *  -------------------------------------------------------------
     */
    @Test
    void testContainsValueWhenPresent() {
        cache.put(1, "one");
        cache.put(2, "two");
        assertTrue(cache.containsValue("one"), "Cache should contain value \"one\"");
        assertTrue(cache.containsValue("two"), "Cache should contain value \"two\"");
    }

    /**
     * -------------------------------------------------------------
     *  Negative case – a value that has never been added must not be
     *  reported as present.
     *  -------------------------------------------------------------
     */
    @Test
    void testContainsValueWhenAbsent() {
        cache.put(1, "alpha");
        cache.put(2, "beta");
        assertFalse(cache.containsValue("gamma"), "Cache must not contain value \"gamma\"");
    }

    /**
     * -------------------------------------------------------------
     *  Null handling – the cache supports null values, and
     *  {@code containsValue(null)} should reflect their presence.
     *  -------------------------------------------------------------
     */
    @Test
    void testContainsNullValue() {
        cache.put(1, null);
        assertTrue(cache.containsValue(null), "Cache should report containing a null value");
        // also ensure that a non‑null value is still reported correctly
        cache.put(2, "not-null");
        assertTrue(cache.containsValue("not-null"));
    }

    /**
     * -------------------------------------------------------------
     *  Eviction scenario – after the cache exceeds its capacity, the
     *  evicted entry's value must no longer be reported.
     *  -------------------------------------------------------------
     */
    @Test
    void testContainsValueAfterEviction() {
        // capacity is 3
        cache.put(1, "A");
        cache.put(2, "B");
        cache.put(3, "C");
        // Access key 1 to make it most‑recently used
        cache.get(1);
        // Insert fourth entry – LRU (key 2) should be evicted
        cache.put(4, "D");
        // Give the threaded strategy a moment to clean up (if used)
        // (no‑op for locking strategy)
        try {
            Thread.sleep(50);
        } catch (InterruptedException ignored) {
        }
        assertFalse(cache.containsValue("B"), "Value \"B\" should have been evicted");
        assertTrue(cache.containsValue("A"));
        assertTrue(cache.containsValue("C"));
        assertTrue(cache.containsValue("D"));
    }

    /**
     * -------------------------------------------------------------
     *  Parameterized test – run the same basic checks for both
     *  strategies (LOCKING and THREADED) to guarantee identical
     *  behaviour of {@code containsValue}.
     *  -------------------------------------------------------------
     */
    @ParameterizedTest
    @MethodSource("strategies")
    void testContainsValueForAllStrategies(LRUCache.StrategyType strategy) {
        // Re‑create the cache with the supplied strategy
        LRUCache<Integer, Object> stratCache = new LRUCache<>(3, strategy);
        stratCache.put(10, "X");
        stratCache.put(20, "Y");
        stratCache.put(30, null);
        assertTrue(stratCache.containsValue("X"));
        assertTrue(stratCache.containsValue("Y"));
        assertTrue(stratCache.containsValue(null));
        assertFalse(stratCache.containsValue("Z"));
    }

    /* -----------------------------------------------------------------------
     *  Parameterized tests covering the exhaustive list of normal scenarios
     * ----------------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {1}")
    @MethodSource("normalScenarios")
    void testContainsValueScenarios(String description, Object queryValue, boolean expected) {
        // The cache instance is freshly created for each invocation (capacity 3)
        // The setup for each scenario is performed inside the provider.
        assertEquals(expected, cache.containsValue(queryValue), () -> "Scenario failed: " + description);
    }

    /* -----------------------------------------------------------------------
     *  Exception handling tests
     * ----------------------------------------------------------------------- */
    @Test
    void testContainsValueWhenStrategyIsNull_throwsNullPointerException() throws Exception {
        // Create a cache and then null‑out its internal strategy via reflection
        LRUCache<Integer, Object> brokenCache = new LRUCache<>(3);
        Field strategyField = LRUCache.class.getDeclaredField("strategy");
        strategyField.setAccessible(true);
        strategyField.set(brokenCache, null);
        assertThrows(NullPointerException.class, () -> brokenCache.containsValue("any"), "Expected NullPointerException when internal strategy map is null");
    }

    @Test
    void testContainsValueWhenStrategyThrowsUnsupportedOperationException_propagates() throws Exception {
        // Mock the internal map to throw on containsValue
        @SuppressWarnings("unchecked")
        Map<Integer, Object> mockMap = mock(Map.class);
        when(mockMap.containsValue(any())).thenThrow(new UnsupportedOperationException("mocked"));
        LRUCache<Integer, Object> cacheWithMock = new LRUCache<>(3);
        // Inject the mock via reflection
        Field strategyField = LRUCache.class.getDeclaredField("strategy");
        strategyField.setAccessible(true);
        strategyField.set(cacheWithMock, mockMap);
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> cacheWithMock.containsValue("trigger"), "Exception from underlying strategy should propagate");
        assertEquals("mocked", ex.getMessage());
    }

    @Test
    void testContainsValueWhenValueEqualsThrowsIllegalStateException_propagates() {
        // Store a benign entry; the problematic value is only used as the query argument.
        cache.put(1, "some");
        BadEquals bad = new BadEquals();
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> cache.containsValue(bad), "IllegalStateException from value.equals should propagate");
        assertEquals("Bad equals invoked", ex.getMessage());
    }

    @Test
    void testContainsValueWhenValueEqualsThrowsIllegalStateException_propagate() {
        // Store a benign entry; the problematic value is only used as the query argument.
        cache.put(1, "some");
        BadEquals bad = new BadEquals();
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> cache.containsValue(bad), "IllegalStateException from value.equals should propagate");
        assertEquals("Bad equals invoked", ex.getMessage());
    }
}