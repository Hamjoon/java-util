package com.cedarsoftware.util;

import java.util.Map;
import java.util.NavigableMap;
import java.util.function.Supplier;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Comparator;
import java.util.TreeMap;

@ExtendWith(MockitoExtension.class)
class SealableNavigableMap_lastEntry_Test {

    private NavigableMap<String, Integer> map;

    private SealableNavigableMap<String, Integer> sealableMap;

    private Supplier<Boolean> sealedSupplier;

    private boolean sealed;

    @BeforeEach
    void setupBeforeEach() {
        // start each test unsealed
        sealed = false;
        sealedSupplier = () -> sealed;
        // Populate a simple map with a clear ordering
        map = new ConcurrentNavigableMapNullSafe<>();
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        sealableMap = new SealableNavigableMap<>(map, sealedSupplier);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required
        map = null;
        sealableMap = null;
        sealedSupplier = null;
    }

    @Test
    void testLastEntryWhenUnsealed() {
        Map.Entry<String, Integer> last = sealableMap.lastEntry();
        assertNotNull(last, "lastEntry should not be null for a non‑empty map");
        assertEquals("c", last.getKey(), "The highest key should be 'c'");
        assertEquals(Integer.valueOf(3), last.getValue(), "Value associated with 'c' should be 3");
    }

    @Test
    void testLastEntryMutationThrowsWhenSealed() {
        // make the map immutable
        sealed = true;
        Map.Entry<String, Integer> last = sealableMap.lastEntry();
        assertNotNull(last, "lastEntry should still be returned when sealed");
        assertThrows(UnsupportedOperationException.class, () -> last.setValue(99), "Modifying the entry's value must throw when the map is sealed");
    }

    @Test
    void testLastEntryReturnsNullForEmptyMap() {
        // Create a fresh empty SealableNavigableMap
        NavigableMap<String, Integer> empty = new ConcurrentNavigableMapNullSafe<>();
        SealableNavigableMap<String, Integer> emptySealable = new SealableNavigableMap<>(empty, sealedSupplier);
        assertNull(emptySealable.lastEntry(), "lastEntry should return null for an empty map");
    }

    @Test
    void testLastEntryEmptyMap_ReturnsNull() {
        NavigableMap<String, Integer> empty = new ConcurrentNavigableMapNullSafe<>();
        SealableNavigableMap<String, Integer> emptySealable = new SealableNavigableMap<>(empty, sealedSupplier);
        assertNull(emptySealable.lastEntry(), "When the underlying map is empty, lastEntry() must return null");
    }

    @Test
    void testLastEntrySingleEntry_ReturnsThatEntry() {
        NavigableMap<String, Integer> single = new ConcurrentNavigableMapNullSafe<>();
        single.put("apple", 1);
        SealableNavigableMap<String, Integer> singleSealable = new SealableNavigableMap<>(single, sealedSupplier);
        Map.Entry<String, Integer> entry = singleSealable.lastEntry();
        assertNotNull(entry, "lastEntry should not be null for a single‑element map");
        assertEquals("apple", entry.getKey(), "Key should be 'apple'");
        assertEquals(Integer.valueOf(1), entry.getValue(), "Value should be 1");
    }

    @Test
    void testLastEntryMultipleEntries_NaturalOrder() {
        NavigableMap<String, Integer> natural = new ConcurrentNavigableMapNullSafe<>();
        natural.put("apple", 1);
        natural.put("banana", 2);
        natural.put("pear", 3);
        SealableNavigableMap<String, Integer> naturalSealable = new SealableNavigableMap<>(natural, sealedSupplier);
        Map.Entry<String, Integer> entry = naturalSealable.lastEntry();
        assertNotNull(entry, "lastEntry should not be null for a non‑empty map");
        assertEquals("pear", entry.getKey(), "With natural ordering, the greatest key is 'pear'");
        assertEquals(Integer.valueOf(3), entry.getValue(), "Corresponding value should be 3");
    }

    @Test
    void testLastEntryWithReversedComparator() {
        // Comparator that reverses natural order
        Comparator<String> reverse = Comparator.reverseOrder();
        NavigableMap<String, Integer> reversed = new TreeMap<>(reverse);
        reversed.put("apple", 1);
        reversed.put("banana", 2);
        reversed.put("pear", 3);
        SealableNavigableMap<String, Integer> reversedSealable = new SealableNavigableMap<>(reversed, sealedSupplier);
        Map.Entry<String, Integer> entry = reversedSealable.lastEntry();
        assertNotNull(entry, "lastEntry should still return an entry when a custom comparator is used");
        // In reversed order, the "last" entry is the smallest natural key
        assertEquals("apple", entry.getKey(), "With reversed comparator, lastEntry should be the smallest natural key");
        assertEquals(Integer.valueOf(1), entry.getValue(), "Value for 'apple' should be 1");
    }

    @Test
    void testLastEntryMutableEntryUpdatesUnderlyingMap() {
        // Use the map prepared in @BeforeEach (contains "c" → 3)
        Map.Entry<String, Integer> entry = sealableMap.lastEntry();
        assertNotNull(entry, "Entry must be non‑null before mutation");
        assertEquals("c", entry.getKey(), "Initial key should be 'c'");
        assertEquals(Integer.valueOf(3), entry.getValue(), "Initial value should be 3");
        // Mutate the entry
        entry.setValue(30);
        // Verify that the underlying map reflects the change
        assertEquals(Integer.valueOf(30), sealableMap.get("c"), "After setValue, get('c') must return the updated value 30");
        assertEquals(Integer.valueOf(30), map.get("c"), "The original delegate map must also reflect the updated value");
    }

    @Test
    void testLastEntryClassCastExceptionWhenKeysNotComparable() {
        // TreeMap without a comparator expects mutually comparable keys.
        @SuppressWarnings("unchecked")
        NavigableMap // raw type to allow mixed keys
        rawMap = new TreeMap();
        // Integer key
        rawMap.put(1, "one");
        // String key
        rawMap.put("b", "two");
        // The delegate map is raw, but we wrap it with the generic type to satisfy the constructor.
        @SuppressWarnings("unchecked")
        SealableNavigableMap<String, Integer> mixedSealable = new SealableNavigableMap<>(rawMap, sealedSupplier);
        assertThrows(ClassCastException.class, mixedSealable::lastEntry, "When keys are not mutually comparable, lastEntry() must throw ClassCastException");
    }

    @Test
    void testLastEntryNullInternalMapThrowsNullPointerException() {
        Supplier<Boolean> dummySupplier = () -> false;
        SealableNavigableMap<String, Integer> nullMapSealable = new SealableNavigableMap<>(null, dummySupplier);
        assertThrows(NullPointerException.class, nullMapSealable::lastEntry, "If the internal navMap is null, lastEntry() must throw NullPointerException");
    }
}
