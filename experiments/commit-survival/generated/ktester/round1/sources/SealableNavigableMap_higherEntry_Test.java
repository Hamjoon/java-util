package com.cedarsoftware.util;

import java.util.function.Supplier;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SealableNavigableMap_higherEntry_Test {

    private NavigableMap<String, Integer> backingMap;

    private SealableNavigableMap<String, Integer> sealableMap;

    private Supplier<Boolean> sealedSupplier;

    private boolean sealed;

    @BeforeEach
    void setupBeforeEach() {
        // The map starts unsealed.
        sealed = false;
        sealedSupplier = () -> sealed;
        // Populate a simple ordered map (String keys, Integer values).
        backingMap = new TreeMap<>();
        backingMap.put("one", 1);
        backingMap.put("two", 2);
        backingMap.put("three", 3);
        backingMap.put("four", 4);
        // Create the SealableNavigableMap wrapper.
        sealableMap = new SealableNavigableMap<>(backingMap, sealedSupplier);
    }

    private static Stream<Arguments> normalKeyProvider() {
        return Stream.of(Arguments.of(1, new AbstractMap.SimpleEntry<>(2, "two")), Arguments.of(2, new AbstractMap.SimpleEntry<>(3, "three")), Arguments.of(3, null), Arguments.of(0, new AbstractMap.SimpleEntry<>(1, "one")));
    }

    private static Stream<Arguments> reverseComparatorProvider() {
        return Stream.of(Arguments.of(2, new AbstractMap.SimpleEntry<>(1, "one")), Arguments.of(3, null));
    }

    private static Stream<Arguments> gappedKeysProvider() {
        return Stream.of(Arguments.of(2, new AbstractMap.SimpleEntry<>(3, "three")), Arguments.of(4, new AbstractMap.SimpleEntry<>(5, "five")));
    }

    private static Stream<Arguments> singleElementProvider() {
        return Stream.of(Arguments.of(5, new AbstractMap.SimpleEntry<>(10, "ten")), Arguments.of(10, null));
    }

    private static Stream<Arguments> nullValuesProvider() {
        return Stream.of(Arguments.of(1, new AbstractMap.SimpleEntry<>(2, "two")), Arguments.of(0, new AbstractMap.SimpleEntry<>(1, null)));
    }

    private static Stream<Arguments> negativeKeysProvider() {
        return Stream.of(Arguments.of(-7, new AbstractMap.SimpleEntry<>(-5, "minusFive")), Arguments.of(0, null));
    }

    private static Stream<Arguments> lengthComparatorProvider() {
        return Stream.of(Arguments.of("a", new AbstractMap.SimpleEntry<>("cc", "ccVal")), Arguments.of("cc", new AbstractMap.SimpleEntry<>("bbb", "bbbVal")), Arguments.of("bbb", null));
    }

    @Test
    void higherEntryReturnsNextHigherKeyWhenUnsealed() {
        Map.Entry<String, Integer> entry = sealableMap.higherEntry("one");
        assertNotNull(entry, "higherEntry should return a non‑null entry for an existing lower key");
        assertEquals("two", entry.getKey(), "The next higher key after \"one\" should be \"two\"");
        assertEquals(Integer.valueOf(2), entry.getValue());
    }

    @Test
    void higherEntryReturnsNullWhenNoHigherKeyExists() {
        // "four" is the highest key in the map.
        assertNull(sealableMap.higherEntry("four"), "higherEntry should return null when the supplied key is the greatest key");
    }

    @Test
    void higherEntryWorksForNonExistingKey() {
        // "one-and-a-half" falls between "one" and "two".
        Map.Entry<String, Integer> entry = sealableMap.higherEntry("one-and-a-half");
        assertNotNull(entry);
        assertEquals("two", entry.getKey(), "higherEntry should return the smallest key greater than the supplied key even if the key is absent");
    }

    @Test
    void higherEntryIsReadOnlyWhenMapIsSealed() {
        // switch the map into sealed (read‑only) mode
        sealed = true;
        Map.Entry<String, Integer> entry = sealableMap.higherEntry("two");
        assertNotNull(entry);
        assertEquals("three", entry.getKey());
        // Attempting to modify the returned entry must fail.
        assertThrows(UnsupportedOperationException.class, () -> entry.setValue(999), "Modifying an entry returned from a sealed map should throw UnsupportedOperationException");
    }

    @Test
    void higherEntryDoesNotAffectMapStateWhenSealed() {
        // Ensure that calling higherEntry while sealed does not change the map.
        sealed = true;
        int sizeBefore = sealableMap.size();
        Map.Entry<String, Integer> entry = sealableMap.higherEntry("one");
        assertNotNull(entry);
        assertEquals(sizeBefore, sealableMap.size(), "Calling higherEntry on a sealed map must not alter its size");
    }

    /* ---------- 1. HigherEntry with normal keys (Integer keys) -------------- */
    @ParameterizedTest(name = "{index}: higherEntry({0}) → {1}")
    @MethodSource("normalKeyProvider")
    void higherEntryWithNormalKeys(Integer key, Map.Entry<Integer, String> expected) {
        NavigableMap<Integer, String> map = new TreeMap<>();
        map.put(1, "one");
        map.put(2, "two");
        map.put(3, "three");
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(map, () -> false);
        Map.Entry<Integer, String> result = sm.higherEntry(key);
        if (expected == null) {
            assertNull(result);
        } else {
            assertNotNull(result);
            assertEquals(expected.getKey(), result.getKey());
            assertEquals(expected.getValue(), result.getValue());
        }
    }

    /* ---------- 2. HigherEntry on empty map -------------------------------- */
    @Test
    void higherEntryOnEmptyMapReturnsNull() {
        NavigableMap<Integer, String> empty = new TreeMap<>();
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(empty, () -> false);
        assertNull(sm.higherEntry(42), "higherEntry on an empty map must return null");
    }

    /* ---------- 3. HigherEntry with null key (TreeMap natural order) ------- */
    @Test
    void higherEntryWithNullKeyThrowsNPE() {
        NavigableMap<Integer, String> map = new TreeMap<>();
        map.put(1, "one");
        map.put(2, "two");
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(map, () -> false);
        assertThrows(NullPointerException.class, () -> sm.higherEntry(null), "TreeMap with natural ordering should throw NPE for null key");
    }

    /* ---------- 4. HigherEntry with reverse‑order comparator ---------------- */
    @ParameterizedTest(name = "reverseComparator: higherEntry({0}) → {1}")
    @MethodSource("reverseComparatorProvider")
    void higherEntryWithReverseComparator(Integer key, Map.Entry<Integer, String> expected) {
        NavigableMap<Integer, String> map = new TreeMap<>(Comparator.reverseOrder());
        map.put(3, "three");
        map.put(2, "two");
        map.put(1, "one");
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(map, () -> false);
        Map.Entry<Integer, String> result = sm.higherEntry(key);
        if (expected == null) {
            assertNull(result);
        } else {
            assertNotNull(result);
            assertEquals(expected.getKey(), result.getKey());
            assertEquals(expected.getValue(), result.getValue());
        }
    }

    /* ---------- 5. HigherEntry with non‑existent intermediate key ------------ */
    @ParameterizedTest(name = "gappedKeys: higherEntry({0}) → {1}")
    @MethodSource("gappedKeysProvider")
    void higherEntryWithGappedKeys(Integer key, Map.Entry<Integer, String> expected) {
        NavigableMap<Integer, String> map = new TreeMap<>();
        map.put(1, "one");
        map.put(3, "three");
        map.put(5, "five");
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(map, () -> false);
        Map.Entry<Integer, String> result = sm.higherEntry(key);
        if (expected == null) {
            assertNull(result);
        } else {
            assertNotNull(result);
            assertEquals(expected.getKey(), result.getKey());
            assertEquals(expected.getValue(), result.getValue());
        }
    }

    /* ---------- 6. HigherEntry with single‑element map ---------------------- */
    @ParameterizedTest(name = "singleElement: higherEntry({0}) → {1}")
    @MethodSource("singleElementProvider")
    void higherEntrySingleElementMap(Integer key, Map.Entry<Integer, String> expected) {
        NavigableMap<Integer, String> map = new TreeMap<>();
        map.put(10, "ten");
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(map, () -> false);
        Map.Entry<Integer, String> result = sm.higherEntry(key);
        if (expected == null) {
            assertNull(result);
        } else {
            assertNotNull(result);
            assertEquals(expected.getKey(), result.getKey());
            assertEquals(expected.getValue(), result.getValue());
        }
    }

    /* ---------- 7. Comparator allowing null keys -------------------------- */
    @Test
    void higherEntryWithNullsFirstComparator() {
        Comparator<Integer> nullsFirst = Comparator.nullsFirst(Integer::compareTo);
        NavigableMap<Integer, String> map = new TreeMap<>(nullsFirst);
        map.put(null, "nullVal");
        map.put(1, "one");
        map.put(2, "two");
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(map, () -> false);
        Map.Entry<Integer, String> result = sm.higherEntry(null);
        assertNotNull(result);
        assertEquals(Integer.valueOf(1), result.getKey());
        assertEquals("one", result.getValue());
    }

    /* ---------- 8. Incompatible key type ----------------------------------- */
    @Test
    void higherEntryWithIncompatibleKeyTypeThrowsClassCastException() {
        NavigableMap<Integer, String> map = new TreeMap<>();
        map.put(1, "one");
        map.put(2, "two");
        // Use a raw type to bypass compile‑time generic checking.
        @SuppressWarnings({ "rawtypes", "unchecked" })
        SealableNavigableMap rawMap = new SealableNavigableMap<>(map, () -> false);
        assertThrows(ClassCastException.class, () -> rawMap.higherEntry("stringKey"), "Passing a key of the wrong type must result in ClassCastException");
    }

    /* ---------- 9. HigherEntry with null values ----------------------------- */
    @ParameterizedTest(name = "nullValues: higherEntry({0}) → {1}")
    @MethodSource("nullValuesProvider")
    void higherEntryWithNullValues(Integer key, Map.Entry<Integer, String> expected) {
        NavigableMap<Integer, String> map = new TreeMap<>();
        map.put(1, null);
        map.put(2, "two");
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(map, () -> false);
        Map.Entry<Integer, String> result = sm.higherEntry(key);
        if (expected == null) {
            assertNull(result);
        } else {
            assertNotNull(result);
            assertEquals(expected.getKey(), result.getKey());
            assertEquals(expected.getValue(), result.getValue());
        }
    }

    /* ---------- 10. HigherEntry with negative keys -------------------------- */
    @ParameterizedTest(name = "negativeKeys: higherEntry({0}) → {1}")
    @MethodSource("negativeKeysProvider")
    void higherEntryWithNegativeKeys(Integer key, Map.Entry<Integer, String> expected) {
        NavigableMap<Integer, String> map = new TreeMap<>();
        map.put(-10, "minusTen");
        map.put(-5, "minusFive");
        map.put(0, "zero");
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(map, () -> false);
        Map.Entry<Integer, String> result = sm.higherEntry(key);
        if (expected == null) {
            assertNull(result);
        } else {
            assertNotNull(result);
            assertEquals(expected.getKey(), result.getKey());
            assertEquals(expected.getValue(), result.getValue());
        }
    }

    /* ---------- 11. Custom string‑length comparator -------------------------- */
    @ParameterizedTest(name = "lengthComparator: higherEntry({0}) → {1}")
    @MethodSource("lengthComparatorProvider")
    void higherEntryWithStringLengthComparator(String key, Map.Entry<String, String> expected) {
        Comparator<String> byLength = Comparator.comparingInt(String::length);
        NavigableMap<String, String> map = new TreeMap<>(byLength);
        map.put("a", "aVal");
        map.put("cc", "ccVal");
        map.put("bbb", "bbbVal");
        SealableNavigableMap<String, String> sm = new SealableNavigableMap<>(map, () -> false);
        Map.Entry<String, String> result = sm.higherEntry(key);
        if (expected == null) {
            assertNull(result);
        } else {
            assertNotNull(result);
            assertEquals(expected.getKey(), result.getKey());
            assertEquals(expected.getValue(), result.getValue());
        }
    }

    /* ---------- 12. Null underlying map ------------------------------------ */
    @Test
    void higherEntryWithNullUnderlyingMapThrowsNPE() {
        // The constructor accepts a null delegate; any operation should NPE.
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(null, () -> false);
        assertThrows(NullPointerException.class, () -> sm.higherEntry(1), "Calling higherEntry when the wrapped map is null must throw NPE");
    }

    /* ---------- 13. Underlying map throws UnsupportedOperationException ----- */
    @Test
    void higherEntryPropagatesUnsupportedOperationExceptionFromDelegate() {
        @SuppressWarnings("unchecked")
        NavigableMap<String, Integer> mockMap = mock(NavigableMap.class);
        when(mockMap.higherEntry(anyString())).thenThrow(new UnsupportedOperationException("not supported"));
        SealableNavigableMap<String, Integer> sm = new SealableNavigableMap<>(mockMap, () -> false);
        assertThrows(UnsupportedOperationException.class, () -> sm.higherEntry("anyKey"), "Exception from the underlying map must be propagated unchanged");
    }

    /* ---------- 14. Comparator that throws IllegalArgumentException -------- */
    @Test
    void higherEntryComparatorThrowsIllegalArgumentException() {
        Comparator<Integer> throwingComparator = (a, b) -> {
            if (a == 0 || b == 0) {
                throw new IllegalArgumentException("Zero is not allowed");
            }
            return Integer.compare(a, b);
        };
        NavigableMap<Integer, String> map = new TreeMap<>(throwingComparator);
        map.put(1, "one");
        map.put(2, "two");
        map.put(3, "three");
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(map, () -> false);
        assertThrows(IllegalArgumentException.class, () -> sm.higherEntry(0), "Comparator‑induced IllegalArgumentException must be propagated");
    }
}
