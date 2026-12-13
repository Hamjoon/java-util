package com.cedarsoftware.util;

import java.util.Collection;
import java.util.Comparator;
import java.util.Map;
import java.util.NavigableMap;
import java.util.NavigableSet;
import java.util.Set;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import java.util.Collections;
import java.util.function.Supplier;

@ExtendWith(MockitoExtension.class)
class SealableNavigableMap_ceilingEntry_Test {

    private NavigableMap<String, Integer> backingMap;

    private SealableNavigableMap<String, Integer> sealableMap;

    private Supplier<Boolean> sealedSupplier;

    private boolean sealed;

    @BeforeEach
    void setupBeforeEach() {
        // start unsealed
        sealed = false;
        sealedSupplier = () -> sealed;
        // a simple backing map with a predictable order
        backingMap = new ConcurrentNavigableMapNullSafe<>();
        backingMap.put("one", 1);
        backingMap.put("two", 2);
        backingMap.put("three", 3);
        backingMap.put("four", 4);
        // also add a null key – the implementation of ConcurrentNavigableMapNullSafe
        // treats null as the lowest possible key
        backingMap.put(null, null);
        sealableMap = new SealableNavigableMap<>(backingMap, sealedSupplier);
    }

    private static Stream<Arguments> keyPresentProvider() {
        return Stream.of(Arguments.of(5, Map.entry(5, "five")));
    }

    private static Stream<Arguments> keyNotPresentHigherProvider() {
        return Stream.of(Arguments.of(4, Map.entry(5, "five")), Arguments.of(7, Map.entry(8, "eight")));
    }

    private static Stream<Arguments> reverseComparatorProvider() {
        // in reverse order 5 is the smallest ≥ 6
        return Stream.of(Arguments.of("5", Map.entry("5", 5)), // no key ≥ 9 in reverse order
        Arguments.of("6", Map.entry("5", 5)), Arguments.of("9", null));
    }

    private static Stream<Arguments> singleElementProvider() {
        return Stream.of(Arguments.of(3, Map.entry(5, "five")), Arguments.of(5, Map.entry(5, "five")), Arguments.of(7, null));
    }

    private static Stream<Arguments> extremeIntegerProvider() {
        // overflow leads to null expected
        return Stream.of(Arguments.of(Integer.MIN_VALUE, Map.entry(Integer.MIN_VALUE, "min")), Arguments.of(Integer.MAX_VALUE, Map.entry(Integer.MAX_VALUE, "max")), Arguments.of(0, Map.entry(Integer.MAX_VALUE, "max")), // use long to avoid compile‑time overflow
        Arguments.of(Integer.MAX_VALUE + 1L, null));
    }

    private static Stream<Arguments> caseInsensitiveComparatorProvider() {
        return Stream.of(Arguments.of("b", Map.entry("B", "beta")), Arguments.of("d", null));
    }

    @Test
    void ceilingEntryExactMatch() {
        Map.Entry<String, Integer> entry = sealableMap.ceilingEntry("two");
        assertNotNull(entry, "Ceiling entry for an existing key must not be null");
        assertEquals("two", entry.getKey(), "Key should be the exact match");
        assertEquals(Integer.valueOf(2), entry.getValue(), "Value should correspond to the key");
    }

    @Test
    void ceilingEntryNextHigherKey() {
        // "one-and-half" is not present; the next higher key is "two"
        Map.Entry<String, Integer> entry = sealableMap.ceilingEntry("one-and-half");
        assertNotNull(entry, "Ceiling entry for a non‑existent key must return the next higher entry");
        assertEquals("two", entry.getKey(), "Key should be the smallest key greater than the argument");
        assertEquals(Integer.valueOf(2), entry.getValue());
    }

    @Test
    void ceilingEntryWhenKeyGreaterThanAllReturnsNull() {
        Map.Entry<String, Integer> entry = sealableMap.ceilingEntry("zulu");
        assertNull(entry, "Ceiling entry for a key greater than any map entry must be null");
    }

    @Test
    void ceilingEntryNullKey() {
        // null is the lowest key in the backing map
        Map.Entry<String, Integer> entry = sealableMap.ceilingEntry(null);
        assertNotNull(entry);
        assertNull(entry.getKey());
        assertNull(entry.getValue());
    }

    @Test
    void ceilingEntryEntryIsImmutableWhenSealed() {
        // Obtain a ceiling entry while the map is unsealed – mutation is allowed
        Map.Entry<String, Integer> mutableEntry = sealableMap.ceilingEntry("one");
        mutableEntry.setValue(42);
        assertEquals(Integer.valueOf(42), sealableMap.get("one"));
        // Seal the map and obtain a new entry; attempts to modify must fail
        sealed = true;
        Map.Entry<String, Integer> sealedEntry = sealableMap.ceilingEntry("two");
        assertNotNull(sealedEntry);
        assertThrows(UnsupportedOperationException.class, () -> sealedEntry.setValue(99), "Modifying the value of an entry from a sealed map must throw");
    }

    @ParameterizedTest(name = "[{index}] key={0}")
    @MethodSource("keyPresentProvider")
    void ceilingEntry_keyPresent(Object key, Map.Entry<Integer, String> expected) {
        NavigableMap<Integer, String> map = new TreeMap<>();
        map.put(5, "five");
        map.put(1, "one");
        map.put(10, "ten");
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(map, () -> false);
        Map.Entry<Integer, String> result = sm.ceilingEntry((Integer) key);
        assertNotNull(result);
        assertEquals(expected.getKey(), result.getKey());
        assertEquals(expected.getValue(), result.getValue());
    }

    @ParameterizedTest(name = "[{index}] key={0}")
    @MethodSource("keyNotPresentHigherProvider")
    void ceilingEntry_keyNotPresentHigher(Object key, Map.Entry<Integer, String> expected) {
        NavigableMap<Integer, String> map = new TreeMap<>();
        map.put(5, "five");
        map.put(8, "eight");
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(map, () -> false);
        Map.Entry<Integer, String> result = sm.ceilingEntry((Integer) key);
        assertNotNull(result);
        assertEquals(expected.getKey(), result.getKey());
        assertEquals(expected.getValue(), result.getValue());
    }

    @Test
    void ceilingEntry_keyGreaterThanAll() {
        NavigableMap<Integer, String> map = new TreeMap<>();
        map.put(1, "one");
        map.put(3, "three");
        map.put(5, "five");
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(map, () -> false);
        assertNull(sm.ceilingEntry(10), "Ceiling of a key larger than any entry must be null");
    }

    @Test
    void ceilingEntry_emptyMap() {
        NavigableMap<Integer, String> empty = new TreeMap<>();
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(empty, () -> false);
        assertNull(sm.ceilingEntry(1), "Empty map should always return null");
    }

    @Test
    void ceilingEntry_nullKey_NPE() {
        NavigableMap<Integer, String> map = new TreeMap<>();
        map.put(1, "one");
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(map, () -> false);
        assertThrows(NullPointerException.class, () -> sm.ceilingEntry(null));
    }

    @ParameterizedTest(name = "[{index}] key={0}")
    @MethodSource("reverseComparatorProvider")
    void ceilingEntry_reverseComparator(String key, Map.Entry<String, Integer> expected) {
        Comparator<String> reverse = Collections.reverseOrder();
        NavigableMap<String, Integer> map = new TreeMap<>(reverse);
        map.put("5", 5);
        map.put("3", 3);
        map.put("1", 1);
        map.put("8", 8);
        SealableNavigableMap<String, Integer> sm = new SealableNavigableMap<>(map, () -> false);
        Map.Entry<String, Integer> result = sm.ceilingEntry(key);
        if (expected == null) {
            assertNull(result);
        } else {
            assertNotNull(result);
            assertEquals(expected.getKey(), result.getKey());
            assertEquals(expected.getValue(), result.getValue());
        }
    }

    @Test
    void ceilingEntry_keyLowerThanSmallest() {
        NavigableMap<Integer, String> map = new TreeMap<>();
        map.put(1, "one");
        map.put(3, "three");
        map.put(5, "five");
        map.put(7, "seven");
        map.put(8, "eight");
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(map, () -> false);
        Map.Entry<Integer, String> result = sm.ceilingEntry(0);
        assertNotNull(result);
        assertEquals(1, result.getKey());
        assertEquals("one", result.getValue());
    }

    @Test
    void ceilingEntry_keyEqualToHighest() {
        NavigableMap<Integer, String> map = new TreeMap<>();
        map.put(1, "one");
        map.put(3, "three");
        map.put(5, "five");
        map.put(8, "eight");
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(map, () -> false);
        Map.Entry<Integer, String> result = sm.ceilingEntry(8);
        assertNotNull(result);
        assertEquals(8, result.getKey());
        assertEquals("eight", result.getValue());
    }

    @ParameterizedTest(name = "[{index}] key={0}")
    @MethodSource("singleElementProvider")
    void ceilingEntry_singleElement(Integer key, Map.Entry<Integer, String> expected) {
        NavigableMap<Integer, String> map = new TreeMap<>();
        map.put(5, "five");
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(map, () -> false);
        Map.Entry<Integer, String> result = sm.ceilingEntry(key);
        if (expected == null) {
            assertNull(result);
        } else {
            assertNotNull(result);
            assertEquals(expected.getKey(), result.getKey());
            assertEquals(expected.getValue(), result.getValue());
        }
    }

    @Test
    void ceilingEntry_incompatibleKeyType() {
        NavigableMap<Integer, String> map = new TreeMap<>();
        map.put(1, "one");
        map.put(2, "two");
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(map, () -> false);
        assertThrows(ClassCastException.class, () -> sm.ceilingEntry((Integer) (Object) "stringKey"));
    }

    @Test
    void ceilingEntry_nullValue() {
        NavigableMap<Integer, String> map = new TreeMap<>();
        map.put(5, null);
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(map, () -> false);
        Map.Entry<Integer, String> result = sm.ceilingEntry(5);
        assertNotNull(result);
        assertEquals(5, result.getKey());
        assertNull(result.getValue());
    }

    @ParameterizedTest(name = "[{index}] key={0}")
    @MethodSource("extremeIntegerProvider")
    void ceilingEntry_extremeIntegers(Integer key, Map.Entry<Integer, String> expected) {
        NavigableMap<Integer, String> map = new TreeMap<>();
        map.put(Integer.MIN_VALUE, "min");
        map.put(Integer.MAX_VALUE, "max");
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(map, () -> false);
        Map.Entry<Integer, String> result = sm.ceilingEntry(key);
        if (expected == null) {
            assertNull(result);
        } else {
            assertNotNull(result);
            assertEquals(expected.getKey(), result.getKey());
            assertEquals(expected.getValue(), result.getValue());
        }
    }

    @Test
    void ceilingEntry_mapMutationAfterCreation() {
        NavigableMap<Integer, String> map = new TreeMap<>();
        map.put(1, "one");
        map.put(3, "three");
        map.put(5, "five");
        map.put(8, "eight");
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(map, () -> false);
        // mutate backing map after SealableNavigableMap has been constructed
        map.put(7, "seven");
        Map.Entry<Integer, String> result = sm.ceilingEntry(6);
        assertNotNull(result);
        assertEquals(7, result.getKey());
        assertEquals("seven", result.getValue());
    }

    @ParameterizedTest(name = "[{index}] key={0}")
    @MethodSource("caseInsensitiveComparatorProvider")
    void ceilingEntry_caseInsensitiveComparator(String key, Map.Entry<String, String> expected) {
        Comparator<String> ci = String.CASE_INSENSITIVE_ORDER;
        NavigableMap<String, String> map = new TreeMap<>(ci);
        map.put("A", "alpha");
        map.put("B", "beta");
        map.put("C", "gamma");
        SealableNavigableMap<String, String> sm = new SealableNavigableMap<>(map, () -> false);
        Map.Entry<String, String> result = sm.ceilingEntry(key);
        if (expected == null) {
            assertNull(result);
        } else {
            assertNotNull(result);
            assertEquals(expected.getKey(), result.getKey());
            assertEquals(expected.getValue(), result.getValue());
        }
    }

    @Test
    void ceilingEntry_nullBackingMap() {
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(null, () -> false);
        assertThrows(NullPointerException.class, () -> sm.ceilingEntry(1));
    }

    @Test
    void ceilingEntry_backingMapThrowsException(@Mock NavigableMap<String, Integer> mockedMap) {
        when(mockedMap.ceilingEntry(anyString())).thenThrow(new IllegalStateException("boom"));
        SealableNavigableMap<String, Integer> sm = new SealableNavigableMap<>(mockedMap, () -> false);
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> sm.ceilingEntry("anyKey"));
        assertEquals("boom", ex.getMessage());
    }
}
