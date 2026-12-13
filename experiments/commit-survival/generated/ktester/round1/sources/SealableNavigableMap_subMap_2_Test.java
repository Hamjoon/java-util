package com.cedarsoftware.util;

import java.util.function.Supplier;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;

@ExtendWith(MockitoExtension.class)
class SealableNavigableMap_subMap_2_Test {

    private NavigableMap<String, Integer> backingMap;

    private SealableNavigableMap<String, Integer> sealableMap;

    private Supplier<Boolean> sealedSupplier;

    private boolean sealed;

    @BeforeEach
    void setupBeforeEach() {
        // The map starts unsealed.
        sealed = false;
        sealedSupplier = () -> sealed;
        // Initialise a simple backing map with a predictable ordering.
        backingMap = new ConcurrentNavigableMapNullSafe<>();
        backingMap.put("a", 1);
        backingMap.put("b", 2);
        backingMap.put("c", 3);
        backingMap.put("d", 4);
        backingMap.put("e", 5);
        // Wrap it with the SealableNavigableMap that uses the supplier above.
        sealableMap = new SealableNavigableMap<>(backingMap, sealedSupplier);
    }

    /**
     * Supplies the valid sub‑map scenarios defined in the JSON spec.
     * Each argument consists of:
     *   fromKey, fromInclusive, toKey, toInclusive, expectedKeys (ordered list)
     */
    private static Stream<Arguments> validSubMapProvider() {
        return Stream.of(// group: Valid subMap - inclusive bounds
        // both inclusive
        Arguments.of(2, true, 4, true, List.of(2, 3, 4)), // both exclusive
        Arguments.of(2, false, 4, false, List.of(3)), // identical inclusive bounds
        Arguments.of(2, true, 2, true, List.of(2)), // group: Valid subMap - mixed bounds
        // lower inc, upper exc
        Arguments.of(2, true, 4, false, List.of(2, 3)), // lower exc, upper inc
        Arguments.of(2, false, 4, true, List.of(3, 4)));
    }

    @Test
    void subMapReflectsParentChangesWithinRange() {
        // subMap from "b" (inclusive) to "d" (exclusive)
        NavigableMap<String, Integer> sub = sealableMap.subMap("b", true, "d", false);
        // Initial view should contain "b" and "c" only.
        assertEquals(2, sub.size());
        assertTrue(sub.containsKey("b"));
        assertTrue(sub.containsKey("c"));
        assertFalse(sub.containsKey("d"));
        assertFalse(sub.containsKey("a"));
        // Add a key that falls inside the range – it should appear in the sub‑map.
        sealableMap.put("b2", 22);
        assertTrue(sub.containsKey("b2"));
        assertEquals(3, sub.size());
        // Add a key outside the range – it must NOT appear in the sub‑map.
        sealableMap.put("z", 26);
        assertFalse(sub.containsKey("z"));
        assertEquals(3, sub.size());
    }

    @Test
    void subMapMutationsWhenUnsealedArePropagatedToParent() {
        NavigableMap<String, Integer> sub = sealableMap.subMap("b", true, "e", true);
        // The map is currently unsealed, so a put should succeed.
        sub.put("c2", 23);
        assertTrue(sealableMap.containsKey("c2"));
        assertEquals(Integer.valueOf(23), sealableMap.get("c2"));
    }

    @Test
    void subMapMutationsWhenSealedThrowUnsupportedOperationException() {
        NavigableMap<String, Integer> sub = sealableMap.subMap("a", true, "c", true);
        // make the map sealed
        sealed = true;
        assertThrows(UnsupportedOperationException.class, () -> sub.put("b2", 22));
        assertThrows(UnsupportedOperationException.class, () -> sub.remove("b"));
        assertThrows(UnsupportedOperationException.class, sub::clear);
    }

    @Test
    void subMapPutOutsideRangeThrowsIllegalArgumentException() {
        // Range: ["b", true) to ["d", false] – i.e. keys b, c only.
        NavigableMap<String, Integer> sub = sealableMap.subMap("b", true, "d", false);
        // Attempt to put a key that is less than the lower bound.
        assertThrows(IllegalArgumentException.class, () -> sub.put("a", 0));
        // Attempt to put a key that is greater than or equal to the upper bound.
        assertThrows(IllegalArgumentException.class, () -> sub.put("d", 4));
    }

    @Test
    void subMapRespectsInclusiveExclusiveFlags() {
        // inclusive lower, exclusive upper
        NavigableMap<String, Integer> subIncExc = sealableMap.subMap("b", true, "d", false);
        assertTrue(subIncExc.containsKey("b"));
        assertTrue(subIncExc.containsKey("c"));
        assertFalse(subIncExc.containsKey("d"));
        // exclusive lower, inclusive upper
        NavigableMap<String, Integer> subExcInc = sealableMap.subMap("b", false, "d", true);
        assertFalse(subExcInc.containsKey("b"));
        assertTrue(subExcInc.containsKey("c"));
        assertTrue(subExcInc.containsKey("d"));
    }

    @Test
    void subMapDynamicSealedStateChangesAffectMutability() {
        NavigableMap<String, Integer> sub = sealableMap.subMap("a", true, "e", true);
        // Initially unsealed – mutation succeeds.
        sub.put("x", 99);
        assertTrue(sealableMap.containsKey("x"));
        // Seal the map – further mutations must fail.
        sealed = true;
        assertThrows(UnsupportedOperationException.class, () -> sub.put("y", 100));
        // Unseal again – mutations succeed once more.
        sealed = false;
        sub.put("y", 100);
        assertTrue(sealableMap.containsKey("y"));
    }

    @ParameterizedTest(name = "[{index}] from={0} ({1}), to={2} ({3}) → expected={4}")
    @MethodSource("validSubMapProvider")
    void subMapReturnsCorrectViewForValidRanges(Integer fromKey, boolean fromInc, Integer toKey, boolean toInc, List<Integer> expectedKeys) {
        // -----------------------------------------------------------------
        // Setup a fresh integer‑key map for each invocation.
        // -----------------------------------------------------------------
        NavigableMap<Integer, String> intBacking = new TreeMap<>();
        intBacking.put(1, "A");
        intBacking.put(2, "B");
        intBacking.put(3, "C");
        intBacking.put(4, "D");
        // The map is never sealed for these read‑only checks.
        Supplier<Boolean> alwaysUnsealed = () -> false;
        SealableNavigableMap<Integer, String> intSealable = new SealableNavigableMap<>(intBacking, alwaysUnsealed);
        // Obtain the sub‑map.
        NavigableMap<Integer, String> sub = intSealable.subMap(fromKey, fromInc, toKey, toInc);
        // -----------------------------------------------------------------
        // Verify the sub‑map contains exactly the expected keys with correct values.
        // -----------------------------------------------------------------
        assertEquals(expectedKeys.size(), sub.size(), "Sub‑map size does not match expected number of entries.");
        // Expected values are the alphabetic representations that match the key.
        for (Integer key : expectedKeys) {
            assertTrue(sub.containsKey(key), "Expected key " + key + " missing from sub‑map.");
            assertEquals(String.valueOf((char) ('A' + key - 1)), sub.get(key), "Value for key " + key + " is incorrect.");
        }
        // -----------------------------------------------------------------
        // Ensure the original map still holds all four entries.
        // -----------------------------------------------------------------
        assertEquals(4, intSealable.size(), "Original map should still contain all entries after subMap creation.");
        assertTrue(intSealable.containsKey(1));
        assertTrue(intSealable.containsKey(2));
        assertTrue(intSealable.containsKey(3));
        assertTrue(intSealable.containsKey(4));
    }

    @Test
    void subMapNullFromKeyThrowsNullPointerException() {
        NavigableMap<Integer, String> intBacking = new TreeMap<>();
        intBacking.put(1, "A");
        intBacking.put(5, "E");
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<>(intBacking, () -> false);
        assertThrows(NullPointerException.class, () -> map.subMap(null, true, 5, true), "Calling subMap with a null fromKey must throw NullPointerException.");
    }

    @Test
    void subMapNullToKeyThrowsNullPointerException() {
        NavigableMap<Integer, String> intBacking = new TreeMap<>();
        intBacking.put(1, "A");
        intBacking.put(5, "E");
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<>(intBacking, () -> false);
        assertThrows(NullPointerException.class, () -> map.subMap(1, true, null, false), "Calling subMap with a null toKey must throw NullPointerException.");
    }

    @Test
    void subMapNonComparableFromKeyThrowsClassCastException() {
        NavigableMap<Integer, String> intBacking = new TreeMap<>();
        intBacking.put(1, "A");
        intBacking.put(10, "J");
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<>(intBacking, () -> false);
        // The map expects Integer keys; supplying a String should cause ClassCastException.
        assertThrows(ClassCastException.class, () -> map.subMap((Integer) (Object) "stringKey", true, 10, true), "Non‑comparable fromKey should result in ClassCastException.");
    }

    @Test
    void subMapNonComparableToKeyThrowsClassCastException() {
        NavigableMap<Integer, String> intBacking = new TreeMap<>();
        intBacking.put(0, "A");
        intBacking.put(10, "J");
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<>(intBacking, () -> false);
        // The map expects Integer keys; supplying a String for toKey should cause ClassCastException.
        assertThrows(ClassCastException.class, () -> map.subMap(0, true, (Integer) (Object) "anotherString", false), "Non‑comparable toKey should result in ClassCastException.");
    }

    @Test
    void subMapFromKeyGreaterThanToKeyThrowsIllegalArgumentException() {
        NavigableMap<Integer, String> intBacking = new TreeMap<>();
        intBacking.put(1, "A");
        intBacking.put(3, "C");
        intBacking.put(8, "H");
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<>(intBacking, () -> false);
        assertThrows(IllegalArgumentException.class, () -> map.subMap(8, true, 3, true), "When fromKey > toKey, subMap must throw IllegalArgumentException.");
    }

    @Test
    void subMapEqualKeysBothExclusiveThrowsIllegalArgumentException() {
        NavigableMap<Integer, String> intBacking = new TreeMap<>();
        intBacking.put(5, "E");
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<>(intBacking, () -> false);
        assertThrows(IllegalArgumentException.class, () -> map.subMap(5, false, 5, false), "Equal keys with both bounds exclusive must throw IllegalArgumentException.");
    }
}
