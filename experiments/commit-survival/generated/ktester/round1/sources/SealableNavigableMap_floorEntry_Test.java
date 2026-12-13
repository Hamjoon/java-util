package com.cedarsoftware.util;

import java.util.Map;
import java.util.NavigableMap;
import java.util.function.Supplier;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.AbstractMap;
import java.util.Collections;
import java.util.Comparator;
import java.util.TreeMap;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class SealableNavigableMap_floorEntry_Test {

    private NavigableMap<String, Integer> backingMap;

    private SealableNavigableMap<String, Integer> sealableMap;

    private Supplier<Boolean> sealedSupplier;

    private boolean sealed;

    @BeforeEach
    void setupBeforeEach() {
        // start each test un‑sealed
        sealed = false;
        sealedSupplier = () -> sealed;
        // natural ordering – null keys are NOT permitted (used for most tests)
        backingMap = new TreeMap<>();
        backingMap.put("one", 1);
        backingMap.put("two", 2);
        backingMap.put("three", 3);
        backingMap.put("four", 4);
        backingMap.put("five", 5);
        sealableMap = new SealableNavigableMap<>(backingMap, sealedSupplier);
    }

    private static Stream<Arguments> normalScenariosProvider() {
        return Stream.of(// exact match
        Arguments.of(5, new AbstractMap.SimpleEntry<>(5, "five"), "Key exactly matches an existing entry; floorEntry should return that entry."), // between existing keys (4 is between 3 and 5)
        Arguments.of(4, new AbstractMap.SimpleEntry<>(3, "three"), "Key does not exist but there is a lower key (3); floorEntry should return the greatest key less than the supplied key."), // below first key
        Arguments.of(0, null, "Key is smaller than the smallest key in the map; floorEntry should return null."), // above greatest key
        Arguments.of(10, new AbstractMap.SimpleEntry<>(9, "nine"), "Key is larger than the greatest key; floorEntry should return the highest entry."));
    }

    private static Stream<Arguments> singleElementProvider() {
        return Stream.of(Arguments.of(5, new AbstractMap.SimpleEntry<>(5, "five")), Arguments.of(4, null), Arguments.of(6, new AbstractMap.SimpleEntry<>(5, "five")));
    }

    private static Stream<Arguments> reverseComparatorProvider() {
        return Stream.of(// In reverse order, floor of 4 is 5 (the greatest key ≤ 4 according to reverse ordering)
        Arguments.of(4, new AbstractMap.SimpleEntry<>(5, "five")), // Smallest natural key (1) becomes the greatest element; nothing ≤ 1 in reverse order
        Arguments.of(1, null), Arguments.of(6, new AbstractMap.SimpleEntry<>(5, "five")));
    }

    @Test
    void floorEntryExactKeyReturnsCorrespondingEntry() {
        Map.Entry<String, Integer> entry = sealableMap.floorEntry("two");
        assertNotNull(entry, "floorEntry should return an entry when the key exists");
        assertEquals("two", entry.getKey());
        assertEquals(Integer.valueOf(2), entry.getValue());
    }

    @Test
    void floorEntryBetweenExistingKeysReturnsLowerEntry() {
        // "two-and-half" is lexicographically between "two" and "three"
        Map.Entry<String, Integer> entry = sealableMap.floorEntry("two-and-half");
        assertNotNull(entry, "floorEntry should return the greatest key less than the supplied key");
        assertEquals("two", entry.getKey());
        assertEquals(Integer.valueOf(2), entry.getValue());
    }

    @Test
    void floorEntryBelowFirstKeyReturnsNull() {
        // "a" sorts before "one"
        Map.Entry<String, Integer> entry = sealableMap.floorEntry("a");
        assertNull(entry, "floorEntry should return null when no key is less than or equal to the supplied key");
    }

    @Test
    void floorEntryWhenSealedReturnsEntryButModificationIsForbidden() {
        // make the map read‑only
        sealed = true;
        Map.Entry<String, Integer> entry = sealableMap.floorEntry("two");
        assertNotNull(entry);
        assertEquals("two", entry.getKey());
        // The entry itself must respect the sealed state
        assertThrows(UnsupportedOperationException.class, () -> entry.setValue(99), "Modifying the value of an entry from a sealed map must throw");
    }

    @Test
    void floorEntryWithNullKeyReturnsNullEntryIfAbsent() {
        // Build a map that *does* allow a null key (nullsFirst comparator)
        Comparator<String> nullFriendly = Comparator.nullsFirst(String::compareTo);
        NavigableMap<String, Integer> mapWithNull = new TreeMap<>(nullFriendly);
        // the entry we are interested in
        mapWithNull.put(null, null);
        mapWithNull.put("alpha", 1);
        SealableNavigableMap<String, Integer> sealableWithNull = new SealableNavigableMap<>(mapWithNull, sealedSupplier);
        Map.Entry<String, Integer> entry = sealableWithNull.floorEntry(null);
        assertNotNull(entry);
        assertNull(entry.getKey());
        assertNull(entry.getValue());
    }

    /* -------------------------------------------------------------
     *  Normal scenarios – exact match, between keys, below first, above last
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: floorEntry({0}) → {2}")
    @MethodSource("normalScenariosProvider")
    void floorEntryNormalScenarios(Integer key, Map.Entry<Integer, String> expectedEntry, String description) {
        // Build a fresh integer‑key map for this test
        NavigableMap<Integer, String> intMap = new TreeMap<>();
        intMap.put(1, "one");
        intMap.put(3, "three");
        intMap.put(5, "five");
        intMap.put(7, "seven");
        intMap.put(9, "nine");
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<>(intMap, sealedSupplier);
        Map.Entry<Integer, String> actual = map.floorEntry(key);
        if (expectedEntry == null) {
            assertNull(actual, description);
        } else {
            assertNotNull(actual, description);
            assertEquals(expectedEntry.getKey(), actual.getKey(), description);
            assertEquals(expectedEntry.getValue(), actual.getValue(), description);
        }
    }

    /* -------------------------------------------------------------
     *  Empty map scenario
     * ------------------------------------------------------------- */
    @Test
    void floorEntryEmptyMapReturnsNull() {
        NavigableMap<Integer, String> empty = new TreeMap<>();
        SealableNavigableMap<Integer, String> emptySealable = new SealableNavigableMap<>(empty, sealedSupplier);
        assertNull(emptySealable.floorEntry(0), "Empty underlying map must always return null.");
    }

    /* -------------------------------------------------------------
     *  Single‑element map scenarios
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: floorEntry({0}) → {1}")
    @MethodSource("singleElementProvider")
    void floorEntrySingleElementMap(Integer key, Map.Entry<Integer, String> expected) {
        NavigableMap<Integer, String> single = new TreeMap<>();
        single.put(5, "five");
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<>(single, sealedSupplier);
        Map.Entry<Integer, String> actual = map.floorEntry(key);
        if (expected == null) {
            assertNull(actual);
        } else {
            assertNotNull(actual);
            assertEquals(expected.getKey(), actual.getKey());
            assertEquals(expected.getValue(), actual.getValue());
        }
    }

    /* -------------------------------------------------------------
     *  Null key handling – TreeMap does not permit null keys, so we
     *  expect a NullPointerException.
     * ------------------------------------------------------------- */
    @Test
    void floorEntryNullKeyThrowsNPE() {
        // The class‑level map does NOT allow null keys, so a NPE is expected.
        assertThrows(NullPointerException.class, () -> sealableMap.floorEntry(null), "Calling floorEntry with a null key on a map that disallows null keys must throw NPE.");
    }

    /* -------------------------------------------------------------
     *  Incompatible key type – the map holds Integer keys, passing a
     *  String should cause a ClassCastException.
     * ------------------------------------------------------------- */
    @Test
    void floorEntryIncompatibleKeyTypeThrowsClassCastException() {
        // Build an integer‑key map
        NavigableMap<Integer, String> intMap = new TreeMap<>();
        intMap.put(1, "one");
        SealableNavigableMap<Integer, String> intSealable = new SealableNavigableMap<>(intMap, sealedSupplier);
        @SuppressWarnings("unchecked")
        SealableNavigableMap // raw to bypass compile‑time generics
        rawMap = intSealable;
        assertThrows(ClassCastException.class, () -> rawMap.floorEntry("stringKey"), "Passing a key of the wrong type must result in ClassCastException.");
    }

    /* -------------------------------------------------------------
     *  Null value stored – verify that the entry preserves the null value.
     * ------------------------------------------------------------- */
    @Test
    void floorEntryNullValuePreserved() {
        NavigableMap<Integer, String> mapWithNull = new TreeMap<>();
        mapWithNull.put(2, null);
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<>(mapWithNull, sealedSupplier);
        Map.Entry<Integer, String> entry = map.floorEntry(2);
        assertNotNull(entry);
        assertEquals(Integer.valueOf(2), entry.getKey());
        assertNull(entry.getValue(), "The entry must preserve the stored null value.");
    }

    /* -------------------------------------------------------------
     *  Reverse order comparator – floorEntry semantics are defined by the
     *  comparator, not natural ordering.
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: reverseComparator floorEntry({0}) → {1}")
    @MethodSource("reverseComparatorProvider")
    void floorEntryReverseComparator(Integer key, Map.Entry<Integer, String> expected) {
        Comparator<Integer> reverse = Collections.reverseOrder();
        NavigableMap<Integer, String> reverseMap = new TreeMap<>(reverse);
        reverseMap.put(5, "five");
        reverseMap.put(3, "three");
        reverseMap.put(1, "one");
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<>(reverseMap, sealedSupplier);
        Map.Entry<Integer, String> actual = map.floorEntry(key);
        if (expected == null) {
            assertNull(actual);
        } else {
            assertNotNull(actual);
            assertEquals(expected.getKey(), actual.getKey());
            assertEquals(expected.getValue(), actual.getValue());
        }
    }

    /* -------------------------------------------------------------
     *  Underlying map is null – construction succeeds but any call must
     *  propagate the NPE from the delegate.
     * ------------------------------------------------------------- */
    @Test
    void floorEntryUnderlyingMapNullPropagatesNPE() {
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<>(null, sealedSupplier);
        assertThrows(NullPointerException.class, () -> map.floorEntry(5), "When the internal map is null, floorEntry must throw NullPointerException.");
    }

    /* -------------------------------------------------------------
     *  Underlying map throws UnsupportedOperationException – ensure it is
     *  propagated unchanged.
     * ------------------------------------------------------------- */
    @Test
    void floorEntryUnderlyingMapUnsupportedOperationPropagated() {
        @SuppressWarnings("unchecked")
        NavigableMap<Integer, String> mockMap = mock(NavigableMap.class);
        when(mockMap.floorEntry(10)).thenThrow(new UnsupportedOperationException("not supported"));
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<>(mockMap, sealedSupplier);
        assertThrows(UnsupportedOperationException.class, () -> map.floorEntry(10), "UnsupportedOperationException from the delegate must be propagated.");
    }

    /* -------------------------------------------------------------
     *  Comparator that throws IllegalArgumentException for a specific key.
     * ------------------------------------------------------------- */
    @Test
    void floorEntryComparatorThrowsIllegalArgumentException() {
        Comparator<Integer> badComparator = (a, b) -> {
            if (a != null && a == 3) {
                throw new IllegalArgumentException("key 3 is illegal");
            }
            return Integer.compare(a, b);
        };
        NavigableMap<Integer, String> map = new TreeMap<>(badComparator);
        map.put(1, "one");
        map.put(2, "two");
        map.put(4, "four");
        SealableNavigableMap<Integer, String> sealable = new SealableNavigableMap<>(map, sealedSupplier);
        assertThrows(IllegalArgumentException.class, () -> sealable.floorEntry(3), "Comparator‑thrown IllegalArgumentException must propagate.");
    }

    /* -------------------------------------------------------------
     *  Sealed map – entry set must be immutable (setValue throws).
     * ------------------------------------------------------------- */
    @Test
    void floorEntryWhenSealedReturnsImmutableEntry() {
        // Build a sealed integer‑key map
        NavigableMap<Integer, String> intMap = new TreeMap<>();
        intMap.put(5, "five");
        sealed = true;
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<>(intMap, sealedSupplier);
        Map.Entry<Integer, String> entry = map.floorEntry(5);
        assertNotNull(entry);
        assertEquals(Integer.valueOf(5), entry.getKey());
        // The entry returned from a sealed map must reject mutation
        assertThrows(UnsupportedOperationException.class, () -> entry.setValue("newValue"), "Modifying the value of an entry from a sealed map must throw UnsupportedOperationException.");
    }
}
