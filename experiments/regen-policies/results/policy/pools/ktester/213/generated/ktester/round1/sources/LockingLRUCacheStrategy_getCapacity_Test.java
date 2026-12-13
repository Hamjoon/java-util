package com.cedarsoftware.util.cache;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;

class LockingLRUCacheStrategy_getCapacity_Test {

    /**
     * The cache strategy instance used in each test.
     */
    private LockingLRUCacheStrategy<String, String> strategy;

    /**
     * Simple holder for arguments used in the {@link #basicCapacityProvider()} stream.
     */
    private static final class ArgumentsHolder {

        final int capacity;

        final String description;

        ArgumentsHolder(int capacity, String description) {
            this.capacity = capacity;
            this.description = description;
        }

        @Override
        public String toString() {
            return description + " (capacity=" + capacity + ")";
        }
    }

    /**
     * Create a fresh strategy instance before each test.
     */
    @BeforeEach
    void setupBeforeEach() {
        // The concrete capacity will be set inside each test method
        // to keep the tests independent.
        strategy = null;
        // strategy will be instantiated inside each test method.
        strategy = null;
    }

    /**
     * Clean up after each test.
     */
    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse.
        strategy = null;
        strategy = null;
    }

    /**
     * Supplies a stream of (capacity, description) pairs for the basic
     * construction tests.
     */
    private static Stream<ArgumentsHolder> basicCapacityProvider() {
        return Stream.of(new ArgumentsHolder(10, "When the cache is created with a positive capacity (10)"), new ArgumentsHolder(0, "When the cache is created with a zero capacity"), new ArgumentsHolder(Integer.MAX_VALUE, "When the cache is created with the maximum integer capacity"));
    }

    /**
     * Verify that a positive capacity value is returned unchanged.
     */
    @Test
    void getCapacity_returnsPositiveValue() {
        int expectedCapacity = 42;
        strategy = new LockingLRUCacheStrategy<>(expectedCapacity);
        assertEquals(expectedCapacity, strategy.getCapacity(), "getCapacity() should return the capacity supplied to the constructor");
    }

    /**
     * Verify that a capacity of zero is handled correctly.
     */
    @Test
    void getCapacity_returnsZeroWhenCapacityIsZero() {
        int expectedCapacity = 0;
        strategy = new LockingLRUCacheStrategy<>(expectedCapacity);
        assertEquals(expectedCapacity, strategy.getCapacity(), "getCapacity() should correctly return zero when the cache is created with capacity 0");
    }

    /**
     * Verify that a negative capacity value is returned as‑is.
     * The class does not enforce validation, so the accessor should simply echo the value.
     */
    @Test
    void getCapacity_returnsNegativeValueWhenCapacityIsNegative() {
        int expectedCapacity = -5;
        strategy = new LockingLRUCacheStrategy<>(expectedCapacity);
        assertEquals(expectedCapacity, strategy.getCapacity(), "getCapacity() should return the negative capacity value supplied to the constructor");
    }

    @ParameterizedTest(name = "{index}: {1}")
    @MethodSource("basicCapacityProvider")
    void getCapacity_returnsSuppliedValue(ArgumentsHolder args) {
        strategy = new LockingLRUCacheStrategy<>(args.capacity);
        assertEquals(args.capacity, strategy.getCapacity(), "getCapacity() should return the capacity supplied to the constructor");
    }

    @Test
    @DisplayName("Capacity remains unchanged after a single put()")
    void getCapacity_afterSinglePut() {
        int capacity = 5;
        strategy = new LockingLRUCacheStrategy<>(capacity);
        strategy.put("key1", "value1");
        assertEquals(capacity, strategy.getCapacity(), "Capacity should stay at 5 after a single put operation");
    }

    @Test
    @DisplayName("Capacity remains unchanged after reaching the limit with multiple put() calls")
    void getCapacity_afterMultiplePuts() {
        int capacity = 3;
        strategy = new LockingLRUCacheStrategy<>(capacity);
        strategy.put("k1", "v1");
        strategy.put("k2", "v2");
        strategy.put("k3", "v3");
        assertEquals(capacity, strategy.getCapacity(), "Capacity should stay at 3 after inserting three entries");
    }

    @Test
    @DisplayName("Capacity remains unchanged after clear()")
    void getCapacity_afterClear() {
        int capacity = 7;
        strategy = new LockingLRUCacheStrategy<>(capacity);
        // Populate with a few entries
        strategy.put("a", "A");
        strategy.put("b", "B");
        strategy.put("c", "C");
        strategy.clear();
        assertEquals(capacity, strategy.getCapacity(), "Capacity should remain 7 after clearing the cache");
    }

    @Test
    @DisplayName("Capacity remains unchanged after remove()")
    void getCapacity_afterRemove() {
        int capacity = 4;
        strategy = new LockingLRUCacheStrategy<>(capacity);
        strategy.put("x", "X");
        strategy.put("y", "Y");
        strategy.remove("x");
        assertEquals(capacity, strategy.getCapacity(), "Capacity should stay at 4 after removing an entry");
    }

    @Test
    @DisplayName("Capacity remains unchanged after putAll()")
    void getCapacity_afterPutAll() {
        int capacity = 6;
        strategy = new LockingLRUCacheStrategy<>(capacity);
        Map<String, String> bulk = new HashMap<>();
        bulk.put("k1", "v1");
        bulk.put("k2", "v2");
        bulk.put("k3", "v3");
        strategy.putAll(bulk);
        assertEquals(capacity, strategy.getCapacity(), "Capacity should stay at 6 after bulk insertion via putAll");
    }

    @Test
    @DisplayName("Constructor throws IllegalArgumentException for negative capacity")
    void constructor_throwsExceptionWhenCapacityNegative() {
        int negativeCapacity = -1;
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> new LockingLRUCacheStrategy<>(negativeCapacity), "Constructor should reject negative capacities");
        assertTrue(ex.getMessage().toLowerCase().contains("capacity"), "Exception message should mention capacity");
    }
}
