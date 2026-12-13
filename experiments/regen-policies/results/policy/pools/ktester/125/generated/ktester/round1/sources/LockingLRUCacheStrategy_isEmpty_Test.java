package com.cedarsoftware.util.cache;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;

class LockingLRUCacheStrategy_isEmpty_Test {

    /**
     * The cache instance used in each test.
     */
    private LockingLRUCacheStrategy<String, Integer> cache;

    /**
     * Helper subclass that overrides {@code size()} to throw a supplied
     * runtime exception. Used to verify that {@code isEmpty()} does not swallow
     * exceptions from {@code size()}.
     */
    static class ThrowingSizeCache<K, V> extends LockingLRUCacheStrategy<K, V> {

        private final RuntimeException toThrow;

        ThrowingSizeCache(int capacity, RuntimeException toThrow) {
            super(capacity);
            this.toThrow = toThrow;
        }

        @Override
        public int size() {
            throw toThrow;
        }
    }

    /**
     * Simple holder for a description, a preparation lambda and the expected
     * boolean result of {@code isEmpty()}.
     */
    private static class TestScenario {

        final String description;

        final Consumer<LockingLRUCacheStrategy<String, Integer>> preparation;

        final boolean expectedEmpty;

        TestScenario(String description, Consumer<LockingLRUCacheStrategy<String, Integer>> preparation, boolean expectedEmpty) {
            this.description = description;
            this.preparation = preparation;
            this.expectedEmpty = expectedEmpty;
        }

        void prepare(LockingLRUCacheStrategy<String, Integer> cache) {
            preparation.accept(cache);
        }

        @Override
        public String toString() {
            return description;
        }
    }

    // Functional interface import
    @FunctionalInterface
    private interface Consumer<T> {

        void accept(T t);
    }

    /**
     * Creates a fresh cache before each test. A small capacity (e.g., 3) is
     * sufficient for exercising the {@code isEmpty()} contract.
     */
    @BeforeEach
    void setupBeforeEach() {
        cache = new LockingLRUCacheStrategy<>(3);
    }

    /**
     * Clears the reference after each test to help the garbage collector.
     */
    @AfterEach
    void teardownAfterEach() {
        cache = null;
    }

    /**
     * Supplies the scenarios for {@link #testIsEmptyBooleanScenarios(TestScenario)}.
     */
    static Stream<TestScenario> provideBooleanScenarios() {
        return Stream.of(new TestScenario("After inserting multiple distinct entries, cache is non‑empty", c -> {
            c.put("k1", 1);
            c.put("k2", 2);
            c.put("k3", 3);
        }, false), new TestScenario("Removing the only entry leaves the cache empty", c -> {
            c.put("only", 99);
            c.remove("only");
        }, true), new TestScenario("Removing one entry from a cache that still holds others leaves it non‑empty", c -> {
            c.put("a", 1);
            c.put("b", 2);
            c.remove("a");
        }, false), new TestScenario("Putting a null key (null values are also allowed) counts as an entry", c -> c.put(null, 123), false), new TestScenario("Putting a null value counts as an entry", c -> c.put("nullValue", null), false), new TestScenario("putAll() with an empty map does not change emptiness", c -> c.putAll(Collections.emptyMap()), true), new TestScenario("putAll() with a non‑empty map adds entries, cache becomes non‑empty", c -> c.putAll(Map.of("x", 10, "y", 20)), false));
    }

    /**
     * Supplies the different exception types to be thrown from {@code size()}.
     */
    static Stream<RuntimeException> provideExceptionScenarios() {
        return Stream.of(new NullPointerException("size() NPE"), new IllegalStateException("size() illegal state"), new RuntimeException("generic runtime"));
    }

    /**
     * Verify that a newly‑created cache reports being empty.
     */
    @Test
    @DisplayName("isEmpty() returns true for a newly created cache")
    void testIsEmptyOnNewCache() {
        // given – cache is freshly instantiated in @BeforeEach
        // when
        boolean empty = cache.isEmpty();
        // then
        assertTrue(empty, "A new cache should be empty");
    }

    /**
     * Verify that after inserting at least one entry the cache no longer
     * reports being empty.
     */
    @Test
    @DisplayName("isEmpty() returns false after adding an entry")
    void testIsEmptyAfterPut() {
        // given
        cache.put("key1", 42);
        // when
        boolean empty = cache.isEmpty();
        // then
        assertFalse(empty, "Cache should not be empty after a put operation");
    }

    /**
     * Verify that clearing the cache restores the empty state.
     */
    @Test
    @DisplayName("isEmpty() returns true after clear()")
    void testIsEmptyAfterClear() {
        // given
        cache.put("a", 1);
        cache.put("b", 2);
        assertFalse(cache.isEmpty(), "Pre‑condition: cache should not be empty after puts");
        // when
        cache.clear();
        // then
        assertTrue(cache.isEmpty(), "Cache should be empty after clear()");
    }

    /**
     * Parameterized test covering several state‑change scenarios where the
     * expected emptiness can be expressed as a boolean.
     *
     * Each {@link TestScenario} encapsulates the preparation steps and the
     * expected result.
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideBooleanScenarios")
    void testIsEmptyBooleanScenarios(TestScenario scenario) {
        // given – the scenario prepares the cache
        scenario.prepare(cache);
        // when
        boolean empty = cache.isEmpty();
        // then
        assertEquals(scenario.expectedEmpty, empty, () -> "Unexpected isEmpty() result for scenario: " + scenario.description);
    }

    /**
     * Test that a cache constructed with capacity zero behaves as empty
     * regardless of any put attempts.
     */
    @Test
    @DisplayName("Zero‑capacity cache is always empty")
    void testZeroCapacityCacheIsAlwaysEmpty() {
        // A cache that cannot store any entries
        LockingLRUCacheStrategy<String, Integer> zeroCapCache = new LockingLRUCacheStrategy<>(0);
        // Attempt to put – implementation may ignore or reject; we only care about isEmpty()
        zeroCapCache.put("any", 1);
        assertTrue(zeroCapCache.isEmpty(), "Cache with capacity 0 should report empty even after put attempts");
    }

    @ParameterizedTest(name = "{index}: isEmpty() propagates {0}")
    @MethodSource("provideExceptionScenarios")
    void testIsEmptyExceptionPropagation(RuntimeException expected) {
        // given – a cache whose size() throws the expected exception
        ThrowingSizeCache<String, Integer> faultyCache = new ThrowingSizeCache<>(3, expected);
        // when / then – the exception should be re‑thrown by isEmpty()
        RuntimeException actual = assertThrows(expected.getClass(), faultyCache::isEmpty, "isEmpty() must propagate the exception thrown by size()");
        assertSame(expected, actual, "Propagated exception instance should be the same");
    }
}
