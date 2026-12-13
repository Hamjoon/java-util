package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SealableNavigableMap_subMap_Test {

    /**
     * Backing map used to construct the {@link SealableNavigableMap}.
     */
    private NavigableMap<String, Integer> backingMap;

    /**
     * The map under test – a seal‑aware wrapper around {@code backingMap}.
     */
    private SealableNavigableMap<String, Integer> sealableMap;

    /**
     * Supplier that reports the current sealed state.
     */
    private Supplier<Boolean> sealedSupplier;

    /**
     * Mutable flag that the supplier reads.
     */
    private boolean sealed;

    /**
     * Simple holder for a test case definition.
     */
    private static final class SubMapCase {

        final Object fromKey;

        final Object toKey;

        // Either a Map<K,V>, "Empty", or an Exception class
        final Object expected;

        final String description;

        SubMapCase(Object fromKey, Object toKey, Object expected, String description) {
            this.fromKey = fromKey;
            this.toKey = toKey;
            this.expected = expected;
            this.description = description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Start each test unsealed.
        sealed = false;
        sealedSupplier = () -> sealed;
        // Populate a deterministic backing map (used by the original tests).
        backingMap = new ConcurrentNavigableMapNullSafe<>();
        backingMap.put("alpha", 1);
        backingMap.put("beta", 2);
        backingMap.put("gamma", 3);
        backingMap.put("delta", 4);
        backingMap.put("epsilon", 5);
        // The map is sorted according to natural ordering of the keys.
        sealableMap = new SealableNavigableMap<>(backingMap, sealedSupplier);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly necessary but keeps the pattern symmetrical.
        backingMap = null;
        sealableMap = null;
        sealedSupplier = null;
    }

    /**
     * Provides the normal‑behavior cases (first group in the JSON).
     */
    private static Stream<SubMapCase> normalBehaviorCases() {
        return Stream.of(new SubMapCase(1, 4, Map.of(1, "one", 2, "two", 3, "three"), "Standard case where fromKey < toKey."), new SubMapCase(2, 2, Collections.emptyMap(), "Edge case where fromKey equals toKey – empty range."), new SubMapCase(5, 3, IllegalArgumentException.class, "Invalid range where fromKey > toKey."), new SubMapCase(null, 3, NullPointerException.class, "Null fromKey should cause NPE."), new SubMapCase(1, null, NullPointerException.class, "Null toKey should cause NPE."), new SubMapCase(0, 10, Collections.emptyMap(), "When the underlying map is empty, any subMap request returns empty."));
    }

    /**
     * Cases where fromKey is lower than the smallest key in the map.
     */
    private static Stream<SubMapCase> lowerThanSmallestKeyCases() {
        return Stream.of(new SubMapCase(1, 6, Map.of(5, "five"), "fromKey before first key, toKey stops before 6."));
    }

    /**
     * Cases where toKey exceeds the largest key in the map.
     */
    private static Stream<SubMapCase> upperGreaterThanLargestKeyCases() {
        return Stream.of(new SubMapCase(12, 20, Map.of(15, "fifteen"), "toKey beyond greatest key – include all keys >=12 and <20."));
    }

    /**
     * Cases where neither bound exists but lies inside the key range.
     */
    private static Stream<SubMapCase> nonExistingBoundsInsideRangeCases() {
        return Stream.of(new SubMapCase(2, 6, Map.of(3, "three", 5, "five"), "Bounds not present but inside range – should include 3 and 5."));
    }

    @Test
    void subMap_returnsCorrectRange_andIsLiveView() {
        // subMap(String fromKey, String toKey) delegates to
        // subMap(fromKey, true, toKey, false)
        SortedMap<String, Integer> view = sealableMap.subMap("beta", "epsilon");
        // Expected keys: beta, delta, gamma (lexicographically between beta (inclusive) and epsilon (exclusive))
        assertEquals(3, view.size(), "View should contain exactly three entries");
        assertTrue(view.containsKey("beta"));
        assertTrue(view.containsKey("delta"));
        assertTrue(view.containsKey("gamma"));
        assertFalse(view.containsKey("alpha"));
        assertFalse(view.containsKey("epsilon"));
        // Mutating through the view must affect the underlying map.
        view.put("zeta", 6);
        assertEquals(6, sealableMap.get("zeta"));
        assertTrue(view.containsKey("zeta"));
        // Removing via the view also reflects back.
        view.remove("gamma");
        assertFalse(sealableMap.containsKey("gamma"));
        assertEquals(2, view.size());
    }

    @Test
    void subMap_mutationsThrowWhenSealed() {
        // alpha inclusive, delta exclusive
        SortedMap<String, Integer> view = sealableMap.subMap("alpha", "delta");
        // Seal the map.
        sealed = true;
        // Any mutating operation on the view must throw UnsupportedOperationException.
        assertThrows(UnsupportedOperationException.class, () -> view.put("new", 99));
        assertThrows(UnsupportedOperationException.class, () -> view.remove("alpha"));
        assertThrows(UnsupportedOperationException.class, view::clear);
    }

    @Test
    void subMap_putOutsideRangeThrowsIllegalArgumentException() {
        // includes beta, gamma
        SortedMap<String, Integer> view = sealableMap.subMap("beta", "delta");
        // Attempt to insert a key that is not within the defined range.
        // before lower bound
        assertThrows(IllegalArgumentException.class, () -> view.put("alpha", 10));
        // equal to upper bound (exclusive)
        assertThrows(IllegalArgumentException.class, () -> view.put("delta", 40));
        // after upper bound
        assertThrows(IllegalArgumentException.class, () -> view.put("zeta", 60));
    }

    @Test
    void subMap_reflectsChangesWhenMapIsSealedAndUnsealed() {
        // beta inclusive, epsilon exclusive
        SortedMap<String, Integer> view = sealableMap.subMap("beta", "epsilon");
        // Unsealed – mutation works.
        view.put("theta", 7);
        assertTrue(sealableMap.containsKey("theta"));
        assertTrue(view.containsKey("theta"));
        // Seal the map – further mutations are prohibited.
        sealed = true;
        assertThrows(UnsupportedOperationException.class, () -> view.put("iota", 8));
        // Unseal again – mutations resume.
        sealed = false;
        view.put("iota", 8);
        assertTrue(sealableMap.containsKey("iota"));
        assertTrue(view.containsKey("iota"));
    }

    @Test
    void subMap_isLiveWhenUnderlyingMapChangesDirectly() {
        // alpha inclusive, gamma exclusive
        SortedMap<String, Integer> view = sealableMap.subMap("alpha", "gamma");
        // Directly add a key that falls inside the view's range.
        sealableMap.put("beta", 22);
        assertTrue(view.containsKey("beta"));
        assertEquals(22, view.get("beta"));
        // Directly add a key outside the view's range – view must not see it.
        sealableMap.put("zeta", 70);
        assertFalse(view.containsKey("zeta"));
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("normalBehaviorCases")
    void subMap_normalBehavior(SubMapCase tc) {
        // Build a map that matches the description of the JSON test set.
        NavigableMap<Integer, String> base = new TreeMap<>();
        // Populate only for the cases that need data (skip for empty map case).
        if (!tc.description.contains("empty map")) {
            base.put(1, "one");
            base.put(2, "two");
            base.put(3, "three");
            base.put(5, "five");
            base.put(10, "ten");
            base.put(15, "fifteen");
        }
        // Supplier is irrelevant for these read‑only checks.
        Supplier<Boolean> supplier = () -> false;
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<>(base, supplier);
        if (tc.expected instanceof Class && Throwable.class.isAssignableFrom((Class<?>) tc.expected)) {
            // Expect an exception.
            assertThrows((Class<? extends Throwable>) tc.expected, () -> map.subMap((Integer) tc.fromKey, (Integer) tc.toKey), tc.description);
        } else {
            SortedMap<Integer, String> view = map.subMap((Integer) tc.fromKey, (Integer) tc.toKey);
            @SuppressWarnings("unchecked")
            Map<Integer, String> expectedMap = (Map<Integer, String>) tc.expected;
            assertEquals(expectedMap.size(), view.size(), "Size mismatch – " + tc.description);
            assertEquals(expectedMap, view, "Content mismatch – " + tc.description);
        }
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("lowerThanSmallestKeyCases")
    void subMap_fromKeyLowerThanSmallest(SubMapCase tc) {
        NavigableMap<Integer, String> base = new TreeMap<>();
        base.put(5, "five");
        base.put(10, "ten");
        base.put(15, "fifteen");
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<>(base, () -> false);
        SortedMap<Integer, String> view = map.subMap((Integer) tc.fromKey, (Integer) tc.toKey);
        assertEquals(tc.expected, view, tc.description);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("upperGreaterThanLargestKeyCases")
    void subMap_toKeyGreaterThanLargest(SubMapCase tc) {
        NavigableMap<Integer, String> base = new TreeMap<>();
        base.put(5, "five");
        base.put(10, "ten");
        base.put(15, "fifteen");
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<>(base, () -> false);
        SortedMap<Integer, String> view = map.subMap((Integer) tc.fromKey, (Integer) tc.toKey);
        assertEquals(tc.expected, view, tc.description);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("nonExistingBoundsInsideRangeCases")
    void subMap_nonExistingBoundsInsideRange(SubMapCase tc) {
        NavigableMap<Integer, String> base = new TreeMap<>();
        base.put(1, "one");
        base.put(3, "three");
        base.put(5, "five");
        base.put(7, "seven");
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<>(base, () -> false);
        SortedMap<Integer, String> view = map.subMap((Integer) tc.fromKey, (Integer) tc.toKey);
        assertEquals(tc.expected, view, tc.description);
    }

    /**
     * Single‑element map scenarios.
     */
    @Test
    void subMap_singleElementMap_inclusiveRange() {
        NavigableMap<Integer, String> base = new TreeMap<>();
        base.put(42, "forty-two");
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<>(base, () -> false);
        SortedMap<Integer, String> view = map.subMap(42, 43);
        assertEquals(Map.of(42, "forty-two"), view);
    }

    @Test
    void subMap_singleElementMap_exclusiveUpperBound() {
        NavigableMap<Integer, String> base = new TreeMap<>();
        base.put(42, "forty-two");
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<>(base, () -> false);
        SortedMap<Integer, String> view = map.subMap(41, 42);
        assertTrue(view.isEmpty(), "Upper bound is exclusive and equals the only key, so view must be empty");
    }

    /**
     * String‑keyed map scenario.
     */
    @Test
    void subMap_stringKeys() {
        NavigableMap<String, String> base = new TreeMap<>();
        base.put("apple", "green");
        base.put("banana", "yellow");
        base.put("cherry", "red");
        SealableNavigableMap<String, String> map = new SealableNavigableMap<>(base, () -> false);
        SortedMap<String, String> view = map.subMap("banana", "date");
        Map<String, String> expected = Map.of("banana", "yellow", "cherry", "red");
        assertEquals(expected, view);
    }

    /**
     * Reverse‑order comparator case.
     */
    @Test
    void subMap_reverseOrderComparator() {
        // Comparator that orders integers in descending order.
        Comparator<Integer> reverse = Collections.reverseOrder();
        NavigableMap<Integer, String> base = new TreeMap<>(reverse);
        base.put(5, "five");
        base.put(4, "four");
        base.put(3, "three");
        base.put(2, "two");
        base.put(1, "one");
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<>(base, () -> false);
        // In reverse order the logical “fromKey” is the higher numeric value.
        SortedMap<Integer, String> view = map.subMap(4, 2);
        // Expected keys: 4 (inclusive) down to >2, i.e., 4 and 3.
        Map<Integer, String> expected = Map.of(4, "four", 3, "three");
        assertEquals(expected, view);
    }

    /**
     * Incompatible key type should raise ClassCastException.
     */
    @Test
    @SuppressWarnings({ "unchecked", "rawtypes" })
    void subMap_incompatibleKeyType_throwsClassCastException() {
        // Raw TreeMap with Integer keys (no generic safety).
        NavigableMap rawMap = new TreeMap();
        rawMap.put(1, "one");
        rawMap.put(2, "two");
        // SealableNavigableMap constructed with raw types to allow passing String keys later.
        SealableNavigableMap map = new SealableNavigableMap(rawMap, () -> false);
        // The call uses String keys on an Integer‑based map → ClassCastException.
        assertThrows(ClassCastException.class, () -> map.subMap("a", "z"), "Supplying keys of the wrong type must raise ClassCastException");
    }
}
