package com.cedarsoftware.util;

import java.util.function.Supplier;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;

@ExtendWith(MockitoExtension.class)
class SealableNavigableMap_lastKey_Test {

    private NavigableMap<String, Integer> backingMap;

    private SealableNavigableMap<String, Integer> sealableMap;

    private Supplier<Boolean> sealedSupplier;

    private boolean sealed;

    @BeforeEach
    void setupBeforeEach() {
        sealed = false;
        sealedSupplier = () -> sealed;
        // Use the same concrete implementation that the library uses for the internal map
        backingMap = new ConcurrentNavigableMapNullSafe<>();
        backingMap.put("one", 1);
        backingMap.put("two", 2);
        backingMap.put("three", 3);
        sealableMap = new SealableNavigableMap<>(backingMap, sealedSupplier);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern consistent
        backingMap = null;
        sealableMap = null;
        sealedSupplier = null;
    }

    /**
     * Provides maps with natural ordering and the expected last key.
     */
    private static Stream<Arguments> naturalOrderingProvider() {
        // Single‑element map
        NavigableMap<String, Integer> map1 = new TreeMap<>();
        map1.put("A", 1);
        // Three‑element map
        NavigableMap<String, Integer> map2 = new TreeMap<>();
        map2.put("A", 1);
        map2.put("B", 2);
        map2.put("C", 3);
        return Stream.of(Arguments.of(map1, "A", "Map contains a single entry {\"A\"=1}."), Arguments.of(map2, "C", "Map contains entries {\"A\"=1, \"B\"=2, \"C\"=3}."));
    }

    @Test
    void testLastKeyReturnsHighestKeyWhenUnsealed() {
        assertFalse(sealedSupplier.get(), "Map should start unsealed.");
        assertEquals("two", sealableMap.lastKey(), "The highest key according to natural ordering should be returned.");
    }

    @Test
    void testLastKeyReturnsHighestKeyWhenSealed() {
        // switch to sealed mode
        sealed = true;
        assertTrue(sealedSupplier.get(), "Map should be sealed.");
        // The underlying map is unchanged; lastKey should still work
        assertEquals("two", sealableMap.lastKey(), "lastKey must return the same result regardless of sealed state.");
    }

    @Test
    void testLastKeyThrowsWhenMapIsEmpty() {
        // Create a fresh empty SealableNavigableMap
        NavigableMap<String, Integer> emptyBacking = new ConcurrentNavigableMapNullSafe<>();
        SealableNavigableMap<String, Integer> emptyMap = new SealableNavigableMap<>(emptyBacking, sealedSupplier);
        assertThrows(NoSuchElementException.class, emptyMap::lastKey, "Calling lastKey on an empty map should throw NoSuchElementException.");
    }

    @Test
    void testLastKeyReflectsDynamicChanges() {
        // Add a new key that is higher than the current last key
        sealableMap.put("zulu", 26);
        assertEquals("zulu", sealableMap.lastKey(), "After adding a higher key, lastKey should reflect the new highest key.");
        // Remove the highest key and verify the new last key
        sealableMap.remove("zulu");
        assertEquals("two", sealableMap.lastKey(), "After removing the highest key, lastKey should revert to the previous highest key.");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("naturalOrderingProvider")
    void testLastKey_NaturalOrdering(NavigableMap<String, Integer> map, String expectedLastKey, String description) {
        SealableNavigableMap<String, Integer> snm = new SealableNavigableMap<>(map, () -> false);
        assertEquals(expectedLastKey, snm.lastKey(), "lastKey() should return the greatest key according to natural ordering.");
    }

    @Test
    void testLastKey_EmptyMap() {
        NavigableMap<String, Integer> empty = new TreeMap<>();
        SealableNavigableMap<String, Integer> snm = new SealableNavigableMap<>(empty, () -> false);
        assertThrows(NoSuchElementException.class, snm::lastKey, "Calling lastKey() on an empty map must throw NoSuchElementException.");
    }

    @Test
    void testLastKey_CustomComparator_ByLength() {
        Comparator<String> byLength = Comparator.comparingInt(String::length);
        NavigableMap<String, Integer> map = new TreeMap<>(byLength);
        map.put("aa", 1);
        map.put("b", 2);
        // longest string, therefore greatest
        map.put("ccc", 3);
        SealableNavigableMap<String, Integer> snm = new SealableNavigableMap<>(map, () -> false);
        assertEquals("ccc", snm.lastKey(), "With a length‑based comparator the greatest key should be the longest string.");
    }

    @Test
    void testLastKey_ReverseOrderComparator() {
        Comparator<String> reverse = Collections.reverseOrder();
        NavigableMap<String, Integer> map = new TreeMap<>(reverse);
        map.put("A", 1);
        map.put("B", 2);
        // natural order C > B > A, reversed order A > B > C
        map.put("C", 3);
        SealableNavigableMap<String, Integer> snm = new SealableNavigableMap<>(map, () -> false);
        assertEquals("A", snm.lastKey(), "In reverse order the greatest key should be the smallest natural key.");
    }

    @Test
    void testLastKey_Comparator_TreatsNullAsGreatest() {
        Comparator<String> nullGreatest = (o1, o2) -> {
            if (o1 == null && o2 == null)
                return 0;
            // null > any non‑null
            if (o1 == null)
                return 1;
            if (o2 == null)
                return -1;
            return o1.compareTo(o2);
        };
        NavigableMap<String, Integer> map = new TreeMap<>(nullGreatest);
        map.put(null, 0);
        map.put("A", 1);
        map.put("B", 2);
        SealableNavigableMap<String, Integer> snm = new SealableNavigableMap<>(map, () -> false);
        assertNull(snm.lastKey(), "Comparator treats null as greatest, therefore lastKey() must return null.");
    }

    @Test
    void testLastKey_AfterRemovalOfLastEntry() {
        // Natural ordering map with three entries.
        NavigableMap<String, Integer> map = new TreeMap<>();
        map.put("A", 1);
        map.put("B", 2);
        map.put("C", 3);
        SealableNavigableMap<String, Integer> snm = new SealableNavigableMap<>(map, () -> false);
        // Remove the current greatest entry ("C").
        Map.Entry<String, Integer> removed = snm.pollLastEntry();
        assertNotNull(removed, "pollLastEntry() should return the removed entry.");
        assertEquals("C", removed.getKey(), "Removed entry must be the greatest key before removal.");
        // Now the greatest key should be "B".
        assertEquals("B", snm.lastKey(), "After removing the previous greatest entry, lastKey() must return the new greatest key.");
    }

    @Test
    void testLastKey_SealedStateDoesNotAffectResult() {
        // Use the map prepared in @BeforeEach (keys: one, two, three).
        // switch to sealed mode
        sealed = true;
        assertTrue(sealedSupplier.get(), "Map should be sealed.");
        // The underlying data is unchanged; lastKey() must still return "two".
        assertEquals("two", sealableMap.lastKey(), "lastKey() must return the same result regardless of sealed state.");
    }
}
