package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;

class CompactLinkedMap_getNewMap_Test {

    /**
     * Exposes protected members of {@link CompactLinkedMap} for testing.
     */
    private static class TestableCompactLinkedMap<K, V> extends CompactLinkedMap<K, V> {

        TestableCompactLinkedMap() {
            super();
        }

        TestableCompactLinkedMap(Map<K, V> other) {
            super(other);
        }

        /**
         * Expose the protected {@code getNewMap()} method.
         */
        Map<K, V> exposeGetNewMap() {
            return super.getNewMap();
        }

        @Override
        protected int compactSize() {
            return super.compactSize();
        }
    }

    /**
     * Allows us to control the value returned by {@code compactSize()}.
     * <p>
     * The constructor sets a {@link ThreadLocal} value that is read by the
     * overridden {@code compactSize()} method during the execution of the
     * {@link CompactLinkedMap} constructor. The {@code ThreadLocal} is set
     * to a safe value (2) that satisfies the {@code CompactMap} constructor's
     * minimum requirement (>= 2). After construction the {@code ThreadLocal}
     * is cleared, causing {@code compactSize()} to return the original size
     * supplied to the test, which is then used by {@code getNewMap()} to create
     * the underlying {@link LinkedHashMap}.
     * </p>
     */
    private static class CompactSizeOverrideMap<K, V> extends TestableCompactLinkedMap<K, V> {

        /**
         * Holds the size that {@code compactSize()} should return after construction.
         */
        private static final ThreadLocal<Integer> SIZE_HOLDER = new ThreadLocal<>();

        /**
         * The size requested by the test case.
         */
        private final int size;

        CompactSizeOverrideMap(int size) {
            super(initialMapForConstruction(size));
            this.size = size;
            // Clear the thread‑local – subsequent calls to compactSize() will use the field.
            SIZE_HOLDER.remove();
        }

        /**
         * Supplies a dummy map to the super‑constructor while also priming the
         * {@code ThreadLocal} with a safe value (2) that satisfies the constructor's
         * validation (must be ≥ 2). The map itself is never used.
         */
        private static <K, V> Map<K, V> initialMapForConstruction(int requestedSize) {
            // Use a constant safe value; the actual requested size will be applied later.
            SIZE_HOLDER.set(2);
            return Collections.emptyMap();
        }

        @Override
        protected int compactSize() {
            Integer tl = SIZE_HOLDER.get();
            return (tl != null) ? tl : size;
        }
    }

    private static Stream<Integer> positiveCompactSizeProvider() {
        return Stream.of(5, 100);
    }

    /**
     * Verify that a newly created map is a {@link LinkedHashMap} and is empty.
     */
    @Test
    void getNewMap_returnsEmptyLinkedHashMap() {
        TestableCompactLinkedMap<String, Integer> map = new TestableCompactLinkedMap<>();
        Map<String, Integer> newMap = map.exposeGetNewMap();
        assertNotNull(newMap, "The returned map should not be null");
        assertTrue(newMap instanceof LinkedHashMap, "The returned map should be a LinkedHashMap");
        assertTrue(newMap.isEmpty(), "The returned map should be empty");
    }

    /**
     * Verify that the map returned by {@code getNewMap()} is independent from the
     * original {@code CompactLinkedMap} instance – mutating one does not affect the other.
     */
    @Test
    void getNewMap_isIndependentFromOriginalMap() {
        Map<String, String> initial = Map.of("a", "1", "b", "2");
        TestableCompactLinkedMap<String, String> original = new TestableCompactLinkedMap<>(initial);
        Map<String, String> fresh = original.exposeGetNewMap();
        assertTrue(fresh.isEmpty(), "Fresh map should start empty");
        fresh.put("c", "3");
        assertEquals(2, original.size(), "Original map should retain its original size");
        assertFalse(original.containsKey("c"), "Original map should not contain keys added to the fresh map");
    }

    /**
     * Verify that the map returned preserves insertion order, a characteristic of {@link LinkedHashMap}.
     */
    @Test
    void getNewMap_preservesInsertionOrder() {
        TestableCompactLinkedMap<Integer, String> map = new TestableCompactLinkedMap<>();
        Map<Integer, String> newMap = map.exposeGetNewMap();
        newMap.put(1, "one");
        newMap.put(2, "two");
        newMap.put(3, "three");
        Integer[] expectedOrder = { 1, 2, 3 };
        int idx = 0;
        for (Integer key : newMap.keySet()) {
            assertEquals(expectedOrder[idx], key, "Insertion order should be preserved in the returned LinkedHashMap");
            idx++;
        }
    }

    /**
     * Default compactSize (zero) – the map should be mutable and accept puts.
     */
    @Test
    void defaultCompactSize_createsMutableMap() {
        TestableCompactLinkedMap<String, Integer> map = new TestableCompactLinkedMap<>();
        Map<String, Integer> newMap = map.exposeGetNewMap();
        assertTrue(newMap instanceof LinkedHashMap);
        assertTrue(newMap.isEmpty());
        newMap.put("key", 42);
        assertEquals(1, newMap.size());
        assertEquals(42, newMap.get("key"));
    }

    /**
     * Parameterized test for positive compactSize values (e.g., 5 and 100).
     */
    @ParameterizedTest
    @MethodSource("positiveCompactSizeProvider")
    void positiveCompactSize_createsMutableMap(int compactSize) {
        CompactSizeOverrideMap<String, Integer> map = new CompactSizeOverrideMap<>(compactSize);
        Map<String, Integer> newMap = map.exposeGetNewMap();
        assertTrue(newMap instanceof LinkedHashMap, "Should be a LinkedHashMap");
        assertTrue(newMap.isEmpty(), "Map must start empty");
        newMap.put("k", 1);
        assertEquals(1, newMap.size());
        assertEquals(1, newMap.get("k"));
    }

    /**
     * Negative compactSize should result in IllegalArgumentException from LinkedHashMap ctor.
     */
    @Test
    void negativeCompactSize_throwsIllegalArgumentException() {
        CompactSizeOverrideMap<String, String> map = new CompactSizeOverrideMap<>(-3);
        assertThrows(IllegalArgumentException.class, map::exposeGetNewMap, "Negative initial capacity must cause IllegalArgumentException");
    }

    /**
     * Integer.MAX_VALUE compactSize causes overflow when +1 is applied,
     * leading to a negative capacity and thus an exception.
     */
    @Test
    void overflowCompactSize_throwsIllegalArgumentException() {
        CompactSizeOverrideMap<String, String> map = new CompactSizeOverrideMap<>(Integer.MAX_VALUE);
        assertThrows(IllegalArgumentException.class, map::exposeGetNewMap, "Overflowed capacity should trigger IllegalArgumentException");
    }

    /**
     * Maximum non‑overflow compactSize (Integer.MAX_VALUE‑1) should succeed,
     * yielding a LinkedHashMap with capacity Integer.MAX_VALUE.
     */
    @Test
    void maxNonOverflowCompactSize_createsMutableMap() {
        int maxNonOverflow = Integer.MAX_VALUE - 1;
        CompactSizeOverrideMap<String, Integer> map = new CompactSizeOverrideMap<>(maxNonOverflow);
        Map<String, Integer> newMap = map.exposeGetNewMap();
        assertTrue(newMap instanceof LinkedHashMap);
        assertTrue(newMap.isEmpty());
        newMap.put("one", 1);
        assertEquals(1, newMap.size());
        assertEquals(1, newMap.get("one"));
    }

    /**
     * Verify that two successive calls to {@code getNewMap()} return distinct objects.
     */
    @Test
    void distinctMapInstances_perCall() {
        TestableCompactLinkedMap<String, Integer> map = new TestableCompactLinkedMap<>();
        Map<String, Integer> first = map.exposeGetNewMap();
        Map<String, Integer> second = map.exposeGetNewMap();
        assertNotSame(first, second, "Each call should produce a new LinkedHashMap instance");
    }

    /**
     * Generic type safety – the returned map should accept the declared generic types.
     * Compile‑time incompatibility cannot be asserted at runtime, but we verify that
     * valid entries can be stored and retrieved.
     */
    @Test
    void genericTypeSafety_allowsCorrectTypes() {
        TestableCompactLinkedMap<String, Integer> map = new TestableCompactLinkedMap<>();
        Map<String, Integer> newMap = map.exposeGetNewMap();
        newMap.put("answer", 42);
        assertEquals(42, newMap.get("answer"));
    }

    /**
     * Minimum int compactSize (Integer.MIN_VALUE) should also cause an exception
     * because the resulting capacity remains negative.
     */
    @Test
    void minimumIntCompactSize_throwsIllegalArgumentException() {
        CompactSizeOverrideMap<String, String> map = new CompactSizeOverrideMap<>(Integer.MIN_VALUE);
        assertThrows(IllegalArgumentException.class, map::exposeGetNewMap, "Integer.MIN_VALUE leads to negative capacity and should throw");
    }

    /**
     * Additional sanity check: ensure that the initial capacity passed to the
     * LinkedHashMap constructor matches {@code compactSize()+1}. This uses reflection
     * to access the private field {@code loadFactor} indirectly via the map's
     * internal capacity (not part of the public API). The test confirms that no
     * unexpected transformation occurs.
     */
    @Test
    void internalCapacityMatchesCompactSize() throws Exception {
        int compactSize = 7;
        CompactSizeOverrideMap<String, String> map = new CompactSizeOverrideMap<>(compactSize);
        Map<String, String> newMap = map.exposeGetNewMap();
        java.lang.reflect.Field thresholdField = HashMap.class.getDeclaredField("threshold");
        thresholdField.setAccessible(true);
        int threshold = (int) thresholdField.get(newMap);
        assertTrue(threshold >= (compactSize + 1) * 0.75, "Threshold should be based on an initial capacity of compactSize+1");
    }
}
