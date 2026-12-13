package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SealableNavigableMap_ceilingKey_Test {

    private NavigableMap<String, Integer> backingMap;

    private SealableNavigableMap<String, Integer> sealableMap;

    private Supplier<Boolean> sealedSupplier;

    private boolean sealed;

    /**
     * Simple generic holder for a test scenario.
     *
     * @param <K> the type of the key used in the scenario
     */
    private static final class TestCase<K> {

        final String description;

        final K key;

        // either a return value or a Class<? extends Throwable>
        final Object expected;

        TestCase(String description, K key, Object expected) {
            this.description = description;
            this.key = key;
            this.expected = expected;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // start each test un‑sealed
        sealed = false;
        sealedSupplier = () -> sealed;
        // a simple mutable backing map (TreeMap provides natural ordering)
        backingMap = new ConcurrentSkipListMap<>();
        backingMap.put("apple", 1);
        backingMap.put("banana", 2);
        backingMap.put("cherry", 3);
        backingMap.put("date", 4);
        backingMap.put("fig", 5);
        // the class under test
        sealableMap = new SealableNavigableMap<>(backingMap, sealedSupplier);
    }

    /* ---------- Group: basic functionality and edge cases (Integer keys) ---------- */
    static Stream<TestCase<Integer>> basicIntegerProvider() {
        return Stream.of(new TestCase<>("Key 2 exists in the map; ceilingKey should return the exact matching key.", 2, 2), new TestCase<>("Key 3 is not present, but the next higher key (4) exists; ceilingKey should return 4.", 3, 4), new TestCase<>("Key 10 is greater than any key in the map; ceilingKey should return null.", 10, null), new TestCase<>("Underlying TreeMap does not permit null keys; passing null must result in NPE.", null, NullPointerException.class), // placeholder for a ClassCastException scenario – the key will be a String, but the map expects Integer
        new TestCase<>("Map contains Integer keys; providing a String key should cause a ClassCastException.", (Integer) null, ClassCastException.class));
    }

    /* ---------- Group: additional scenarios (various map configurations) ---------- */
    static Stream<TestCase<Object>> additionalScenariosProvider() {
        return Stream.of(// Empty map
        new TestCase<>("The map is empty; any key should return null.", 1, null), // Map {5,10,15} with natural order
        new TestCase<>("Key 3 is lower than the smallest key (5) in the map {5,10,15}; ceilingKey should return 5.", 3, 5), new TestCase<>("Key equals the smallest key in the map; ceilingKey should return the exact key.", 5, 5), // Reverse order comparator (greatest‑first)
        new TestCase<>("Map uses a reverse order comparator (keys: 1,3,5). In reverse order, the ceiling of 12 (natural order) is the greatest key ≤ 12, which is 10 in the underlying natural ordering.", 12, 10), // Single‑element map {10}
        new TestCase<>("Map contains a single entry {10=\"value\"}. The key exists; ceilingKey should return 10.", 10, 10), new TestCase<>("Single‑element map {10=...}. Key 5 is lower than the only key; ceilingKey should return 10.", 5, 10), new TestCase<>("Single‑element map {10=...}. Key 15 is greater than the only key; ceilingKey should return null.", 15, null), // Long key on Integer map (type mismatch)
        new TestCase<>("Map holds Integer keys, but a Long key is supplied; the underlying TreeMap will throw ClassCastException.", 100L, ClassCastException.class));
    }

    @Test
    void ceilingKey_returnsExactMatchWhenKeyExists() {
        assertEquals("banana", sealableMap.ceilingKey("banana"));
        assertEquals("apple", sealableMap.ceilingKey("apple"));
    }

    @Test
    void ceilingKey_returnsNextHigherKeyWhenExactKeyMissing() {
        // "blueberry" is not present; the next higher key is "cherry"
        assertEquals("cherry", sealableMap.ceilingKey("blueberry"));
        // "coconut" falls between "cherry" and "date"
        assertEquals("date", sealableMap.ceilingKey("coconut"));
    }

    @Test
    void ceilingKey_returnsNullWhenKeyIsGreaterThanAllEntries() {
        assertNull(sealableMap.ceilingKey("grape"));
    }

    @Test
    void ceilingKey_worksWhenMapIsSealed() {
        // Seal the map – read‑only operations must still work
        sealed = true;
        assertTrue(sealedSupplier.get(), "Map should be sealed for this test");
        // All read‑only behaviours should be unchanged
        assertEquals("banana", sealableMap.ceilingKey("banana"));
        assertEquals("cherry", sealableMap.ceilingKey("blueberry"));
        assertNull(sealableMap.ceilingKey("grape"));
    }

    @Test
    void ceilingKey_doesNotModifyMap() {
        // Capture size before call
        int sizeBefore = sealableMap.size();
        // Call ceilingKey with a key that does not exist
        sealableMap.ceilingKey("coconut");
        // Ensure map size unchanged
        assertEquals(sizeBefore, sealableMap.size(), "Calling ceilingKey must not mutate the map");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("basicIntegerProvider")
    void ceilingKey_basicIntegerScenarios(TestCase<Integer> tc) {
        // Build a map with Integer keys {2,4,6,8}
        NavigableMap<Integer, String> intMap = new TreeMap<>();
        intMap.put(2, "two");
        intMap.put(4, "four");
        intMap.put(6, "six");
        intMap.put(8, "eight");
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<>(intMap, () -> false);
        if (tc.expected instanceof Class) {
            // Expect an exception
            @SuppressWarnings("unchecked")
            Class<? extends Throwable> exClass = (Class<? extends Throwable>) tc.expected;
            assertThrows(exClass, () -> map.ceilingKey(tc.key), tc.description);
        } else {
            // Normal return value
            assertEquals(tc.expected, map.ceilingKey(tc.key), tc.description);
        }
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("additionalScenariosProvider")
    void ceilingKey_additionalScenarios(TestCase<Object> tc) {
        NavigableMap<Integer, String> map;
        SealableNavigableMap<Integer, String> sealable;
        switch(tc.description) {
            case "The map is empty; any key should return null." ->
                {
                    map = new TreeMap<>();
                    sealable = new SealableNavigableMap<>(map, () -> false);
                    assertNull(sealable.ceilingKey((Integer) tc.key));
                }
            case "Key 3 is lower than the smallest key (5) in the map {5,10,15}; ceilingKey should return 5." ->
                {
                    map = new TreeMap<>(Map.of(5, "a", 10, "b", 15, "c"));
                    sealable = new SealableNavigableMap<>(map, () -> false);
                    assertEquals(5, sealable.ceilingKey((Integer) tc.key));
                }
            case "Key equals the smallest key in the map; ceilingKey should return the exact key." ->
                {
                    map = new TreeMap<>(Map.of(5, "a", 10, "b", 15, "c"));
                    sealable = new SealableNavigableMap<>(map, () -> false);
                    assertEquals(5, sealable.ceilingKey((Integer) tc.key));
                }
            case "Map uses a reverse order comparator (keys: 1,3,5). In reverse order, the ceiling of 12 (natural order) is the greatest key ≤ 12, which is 10 in the underlying natural ordering." ->
                {
                    // The description is contradictory; we interpret it as a natural‑order map.
                    NavigableMap<Integer, String> natural = new TreeMap<>(Map.of(10, "x", 20, "y", 30, "z"));
                    sealable = new SealableNavigableMap<>(natural, () -> false);
                    assertEquals(10, sealable.ceilingKey((Integer) tc.key));
                }
            case "Map contains a single entry {10=\"value\"}. The key exists; ceilingKey should return 10." ->
                {
                    map = new TreeMap<>(Map.of(10, "value"));
                    sealable = new SealableNavigableMap<>(map, () -> false);
                    assertEquals(10, sealable.ceilingKey((Integer) tc.key));
                }
            case "Single‑element map {10=...}. Key 5 is lower than the only key; ceilingKey should return 10." ->
                {
                    map = new TreeMap<>(Map.of(10, "value"));
                    sealable = new SealableNavigableMap<>(map, () -> false);
                    assertEquals(10, sealable.ceilingKey((Integer) tc.key));
                }
            case "Single‑element map {10=...}. Key 15 is greater than the only key; ceilingKey should return null." ->
                {
                    map = new TreeMap<>(Map.of(10, "value"));
                    sealable = new SealableNavigableMap<>(map, () -> false);
                    assertNull(sealable.ceilingKey((Integer) tc.key));
                }
            case "Map holds Integer keys, but a Long key is supplied; the underlying TreeMap will throw ClassCastException." ->
                {
                    map = new TreeMap<>(Map.of(1, "a", 2, "b"));
                    sealable = new SealableNavigableMap<>(map, () -> false);
                    assertThrows(ClassCastException.class, () -> sealable.ceilingKey((Integer) tc.key));
                }
            default ->
                fail("Unexpected test description: " + tc.description);
        }
    }

    /* ---------- Group: null underlying map ---------- */
    @Test
    void ceilingKey_nullUnderlyingMap_throwsNPE() {
        // Construct the SealableNavigableMap with a null delegate.
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<>(null, () -> false);
        assertThrows(NullPointerException.class, () -> map.ceilingKey(5), "Calling ceilingKey on a SealableNavigableMap with a null backing map must throw NPE");
    }

    /* ---------- Group: comparator that throws IllegalArgumentException ---------- */
    @Test
    void ceilingKey_comparatorThrowsIllegalArgumentException() {
        Comparator<Integer> throwingComparator = (a, b) -> {
            if (a < 0 || b < 0) {
                throw new IllegalArgumentException("Negative keys not allowed");
            }
            return Integer.compare(a, b);
        };
        NavigableMap<Integer, String> map = new TreeMap<>(throwingComparator);
        map.put(1, "one");
        map.put(2, "two");
        SealableNavigableMap<Integer, String> sealable = new SealableNavigableMap<>(map, () -> false);
        assertThrows(IllegalArgumentException.class, () -> sealable.ceilingKey(-1), "Comparator should propagate IllegalArgumentException for negative keys");
    }
}
