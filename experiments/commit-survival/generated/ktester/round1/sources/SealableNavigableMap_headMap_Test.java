package com.cedarsoftware.util;

import java.util.function.Supplier;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.concurrent.ConcurrentNavigableMap;

@ExtendWith(MockitoExtension.class)
class SealableNavigableMap_headMap_Test {

    private NavigableMap<String, Integer> baseMap;

    private SealableNavigableMap<String, Integer> sealableMap;

    private Supplier<Boolean> sealedSupplier;

    private boolean sealed;

    @BeforeEach
    void setupBeforeEach() {
        sealed = false;
        sealedSupplier = () -> sealed;
        // Default map used by the original tests – a simple mutable NavigableMap.
        baseMap = new ConcurrentNavigableMapNullSafe<>();
        baseMap.put("a", 1);
        baseMap.put("b", 2);
        baseMap.put("c", 3);
        baseMap.put("d", 4);
        // keep parity with other tests
        baseMap.put(null, null);
        sealableMap = new SealableNavigableMap<>(baseMap, sealedSupplier);
    }

    @Test
    void headMapExcludesUpperBound() {
        SortedMap<String, Integer> head = sealableMap.headMap("c");
        assertEquals(2, head.size(), "headMap should contain only keys less than 'c'");
        assertTrue(head.containsKey("a"));
        assertTrue(head.containsKey("b"));
        assertFalse(head.containsKey("c"));
        assertFalse(head.containsKey("d"));
    }

    @Test
    void headMapMutationsWhenUnsealed() {
        SortedMap<String, Integer> head = sealableMap.headMap("c");
        // Insert a key that belongs to the view (lexicographically before "c")
        head.put("bb", 22);
        assertEquals(Integer.valueOf(22), sealableMap.get("bb"));
        assertTrue(head.containsKey("bb"));
        assertEquals(5, sealableMap.size());
    }

    @Test
    void headMapMutationsWhenSealedThrow() {
        // make the map read‑only
        sealed = true;
        SortedMap<String, Integer> head = sealableMap.headMap("c");
        assertThrows(UnsupportedOperationException.class, () -> head.put("bb", 22));
        assertThrows(UnsupportedOperationException.class, () -> head.remove("a"));
        assertThrows(UnsupportedOperationException.class, head::clear);
    }

    @Test
    void headMapReflectsChangesFromBaseMap() {
        SortedMap<String, Integer> head = sealableMap.headMap("c");
        // Add a key directly to the underlying map that falls within the headMap range
        sealableMap.put("bb", 22);
        assertTrue(head.containsKey("bb"));
        assertEquals(Integer.valueOf(22), head.get("bb"));
    }

    @Test
    void headMapRejectsOutOfRangeInsert() {
        SortedMap<String, Integer> head = sealableMap.headMap("c");
        // "z" is greater than the exclusive upper bound "c"
        assertThrows(IllegalArgumentException.class, () -> head.put("z", 99));
    }

    @Test
    void headMapNullKeyThrowsNPE() {
        // Passing null to headMap must raise NullPointerException as per SortedMap contract.
        assertThrows(NullPointerException.class, () -> sealableMap.headMap(null));
    }

    @Test
    void headMapOnEmptyMapReturnsEmpty() {
        // Create an empty underlying map.
        NavigableMap<Integer, String> emptyBase = new ConcurrentNavigableMapNullSafe<>();
        SealableNavigableMap<Integer, String> emptySealable = new SealableNavigableMap<>(emptyBase, sealedSupplier);
        SortedMap<Integer, String> head = emptySealable.headMap(10);
        assertTrue(head.isEmpty(), "headMap on an empty map should be empty");
    }

    @Test
    void headMapToKeySmallerThanSmallestReturnsEmpty() {
        NavigableMap<Integer, String> map = new ConcurrentNavigableMapNullSafe<>();
        map.putAll(Map.of(1, "one", 2, "two", 4, "four", 5, "five"));
        SealableNavigableMap<Integer, String> snm = new SealableNavigableMap<>(map, sealedSupplier);
        SortedMap<Integer, String> head = snm.headMap(0);
        assertTrue(head.isEmpty(), "toKey smaller than the smallest key must yield an empty view");
    }

    @Test
    void headMapToKeyEqualsSmallestReturnsEmpty() {
        NavigableMap<Integer, String> map = new ConcurrentNavigableMapNullSafe<>();
        map.putAll(Map.of(1, "one", 2, "two", 4, "four", 5, "five"));
        SealableNavigableMap<Integer, String> snm = new SealableNavigableMap<>(map, sealedSupplier);
        SortedMap<Integer, String> head = snm.headMap(1);
        assertTrue(head.isEmpty(), "exclusive headMap with toKey equal to smallest key must be empty");
    }

    @Test
    void headMapToKeyBetweenExistingKeys() {
        NavigableMap<Integer, String> map = new ConcurrentNavigableMapNullSafe<>();
        map.putAll(Map.of(1, "one", 2, "two", 4, "four", 5, "five"));
        SealableNavigableMap<Integer, String> snm = new SealableNavigableMap<>(map, sealedSupplier);
        SortedMap<Integer, String> head = snm.headMap(3);
        Map<Integer, String> expected = new LinkedHashMap<>();
        expected.put(1, "one");
        expected.put(2, "two");
        assertEquals(expected, head);
    }

    @Test
    void headMapToKeyEqualsExistingKey() {
        NavigableMap<Integer, String> map = new ConcurrentNavigableMapNullSafe<>();
        map.putAll(Map.of(1, "one", 2, "two", 4, "four", 5, "five"));
        SealableNavigableMap<Integer, String> snm = new SealableNavigableMap<>(map, sealedSupplier);
        SortedMap<Integer, String> head = snm.headMap(5);
        Map<Integer, String> expected = new LinkedHashMap<>();
        expected.put(1, "one");
        expected.put(2, "two");
        expected.put(4, "four");
        assertEquals(expected, head);
    }

    @Test
    void headMapToKeyGreaterThanGreatestReturnsWholeMap() {
        NavigableMap<Integer, String> map = new ConcurrentNavigableMapNullSafe<>();
        map.putAll(Map.of(1, "one", 2, "two", 4, "four", 5, "five"));
        SealableNavigableMap<Integer, String> snm = new SealableNavigableMap<>(map, sealedSupplier);
        SortedMap<Integer, String> head = snm.headMap(10);
        Map<Integer, String> expected = new LinkedHashMap<>();
        expected.put(1, "one");
        expected.put(2, "two");
        expected.put(4, "four");
        expected.put(5, "five");
        assertEquals(expected, head);
    }

    @Test
    void headMapLiveViewReflectsAdditionsToUnderlyingMap() {
        NavigableMap<Integer, String> map = new ConcurrentNavigableMapNullSafe<>();
        map.putAll(Map.of(1, "one", 2, "two", 5, "five"));
        SealableNavigableMap<Integer, String> snm = new SealableNavigableMap<>(map, sealedSupplier);
        // view should contain 1 and 2
        SortedMap<Integer, String> head = snm.headMap(4);
        assertEquals(Set.of(1, 2), head.keySet());
        // Add a new key that falls inside the view range.
        snm.put(3, "three");
        assertTrue(head.containsKey(3));
        assertEquals("three", head.get(3));
    }

    @Test
    void headMapWithIncompatibleKeyTypeThrowsClassCastException() {
        // Underlying map expects Integer keys.
        NavigableMap<Integer, String> intKeyMap = new ConcurrentNavigableMapNullSafe<>();
        intKeyMap.putAll(Map.of(1, "one", 2, "two"));
        SealableNavigableMap<Integer, String> snm = new SealableNavigableMap<>(intKeyMap, sealedSupplier);
        // Passing a String as toKey must result in ClassCastException.
        assertThrows(ClassCastException.class, () -> snm.headMap((Integer) (Object) "stringKey"));
    }

    @Test
    void headMapLiveViewRemovalAffectsUnderlyingMap() {
        NavigableMap<Integer, String> map = new ConcurrentNavigableMapNullSafe<>();
        map.putAll(Map.of(1, "one", 2, "two", 5, "five"));
        SealableNavigableMap<Integer, String> snm = new SealableNavigableMap<>(map, sealedSupplier);
        // contains 1 and 2
        SortedMap<Integer, String> head = snm.headMap(4);
        assertEquals(2, head.size());
        // Remove via the view.
        head.remove(2);
        assertFalse(head.containsKey(2));
        assertEquals(1, head.size());
        assertFalse(snm.containsKey(2), "Removal through view must affect the underlying map");
        assertEquals(2, snm.size(), "Underlying map size must reflect the removal");
    }

    @Test
    void headMapWithDescendingComparator() {
        // Create a NavigableMap with reverse order comparator.
        NavigableMap<Integer, String> reverseMap = new ConcurrentNavigableMapNullSafe<>(Collections.reverseOrder());
        reverseMap.putAll(Map.of(1, "one", 2, "two", 3, "three", 4, "four", 5, "five"));
        SealableNavigableMap<Integer, String> snm = new SealableNavigableMap<>(reverseMap, sealedSupplier);
        // In reverse order, keys greater than 3 are 5 and 4.
        SortedMap<Integer, String> head = snm.headMap(3);
        Map<Integer, String> expected = new LinkedHashMap<>();
        expected.put(5, "five");
        expected.put(4, "four");
        assertEquals(expected, head);
    }

    @Test
    void headMapSingleElementMapExclusiveReturnsEmpty() {
        NavigableMap<Integer, String> map = new ConcurrentNavigableMapNullSafe<>();
        map.put(10, "ten");
        SealableNavigableMap<Integer, String> snm = new SealableNavigableMap<>(map, sealedSupplier);
        SortedMap<Integer, String> head = snm.headMap(10);
        assertTrue(head.isEmpty(), "Exclusive headMap on a single‑element map must be empty");
    }

    @Test
    void headMapSingleElementMapInclusiveRange() {
        NavigableMap<Integer, String> map = new ConcurrentNavigableMapNullSafe<>();
        map.put(10, "ten");
        SealableNavigableMap<Integer, String> snm = new SealableNavigableMap<>(map, sealedSupplier);
        SortedMap<Integer, String> head = snm.headMap(11);
        Map<Integer, String> expected = new LinkedHashMap<>();
        expected.put(10, "ten");
        assertEquals(expected, head);
    }

    @Test
    void headMapPreservesNullValues() {
        NavigableMap<Integer, String> map = new ConcurrentNavigableMapNullSafe<>();
        map.put(1, null);
        map.put(2, "two");
        map.put(3, "three");
        SealableNavigableMap<Integer, String> snm = new SealableNavigableMap<>(map, sealedSupplier);
        SortedMap<Integer, String> head = snm.headMap(3);
        Map<Integer, String> expected = new LinkedHashMap<>();
        expected.put(1, null);
        expected.put(2, "two");
        assertEquals(expected, head);
    }
}
