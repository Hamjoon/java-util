package com.cedarsoftware.util;

import java.util.NavigableMap;
import java.util.SortedMap;
import java.util.Map;
import java.util.function.Supplier;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Collections;
import java.util.Comparator;
import java.util.TreeMap;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MockitoExtension.class)
class SealableNavigableMap_tailMap_Test {

    private NavigableMap<String, Integer> backingMap;

    private SealableNavigableMap<String, Integer> sealableMap;

    private Supplier<Boolean> sealedSupplier;

    private boolean sealed;

    @BeforeEach
    void setupBeforeEach() {
        // start each test unsealed
        sealed = false;
        sealedSupplier = () -> sealed;
        backingMap = new ConcurrentNavigableMapNullSafe<>();
        backingMap.put("a", 1);
        backingMap.put("b", 2);
        backingMap.put("c", 3);
        backingMap.put("d", 4);
        // include a null entry like the original tests
        backingMap.put(null, null);
        sealableMap = new SealableNavigableMap<>(backingMap, sealedSupplier);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the map is cleared for the next test
        sealableMap.clear();
    }

    @Test
    void tailMap_InclusiveDefault_IncludesFromKeyWhenUnsealed() {
        // tailMap(K) should be inclusive (delegates to tailMap(K, true))
        SortedMap<String, Integer> tail = sealableMap.tailMap("b");
        assertTrue(tail.containsKey("b"), "Inclusive tailMap should contain the fromKey");
        assertTrue(tail.containsKey("c"));
        assertTrue(tail.containsKey("d"));
        assertFalse(tail.containsKey("a"));
        // Mutate through the view – should affect the underlying map because we are unsealed
        tail.put("e", 5);
        assertEquals(Integer.valueOf(5), sealableMap.get("e"));
        assertTrue(sealableMap.tailMap("b").containsKey("e"));
    }

    @Test
    void tailMap_MutationThrowsWhenSealed() {
        SortedMap<String, Integer> tail = sealableMap.tailMap("b");
        // seal the map after the view has been obtained
        sealed = true;
        assertThrows(UnsupportedOperationException.class, () -> tail.put("e", 5), "Mutating a sealed tailMap view must throw");
    }

    @Test
    void tailMap_ReflectsChangesMadeDirectlyToUnderlyingMap() {
        SortedMap<String, Integer> tail = sealableMap.tailMap("b");
        // Add a new entry directly to the underlying map
        sealableMap.put("z", 26);
        assertTrue(tail.containsKey("z"), "Tail view should see keys added directly to the backing map");
        // Remove a key directly
        sealableMap.remove("c");
        assertFalse(tail.containsKey("c"), "Tail view should no longer see a key removed from the backing map");
    }

    @Test
    void tailMap_ViewHonorsSealStateChangesAfterCreation() {
        SortedMap<String, Integer> tail = sealableMap.tailMap("b");
        // Initially unsealed – mutation succeeds
        tail.put("x", 24);
        assertEquals(Integer.valueOf(24), sealableMap.get("x"));
        // Seal the map now; further mutations via the same view must fail
        sealed = true;
        assertThrows(UnsupportedOperationException.class, () -> tail.put("y", 25));
    }

    @Test
    void tailMap_EmptyWhenFromKeyIsGreaterThanAllKeys() {
        SortedMap<String, Integer> tail = sealableMap.tailMap("z");
        assertTrue(tail.isEmpty(), "Tail map from a key greater than any existing key should be empty");
    }

    @Test
    void tailMap_NullKeyHandledConsistently() {
        // The underlying map already contains a null key; tailMap(null) should include it
        SortedMap<String, Integer> tail = sealableMap.tailMap(null);
        assertTrue(tail.containsKey(null), "Tail map starting from null should contain the null entry");
        assertTrue(tail.containsKey("a"));
    }

    @Test
    void tailMap_InclusiveWhenKeyExists_IntegerMap() {
        // Setup a map with Integer keys 1,2,3
        NavigableMap<Integer, String> map = new TreeMap<>();
        map.put(1, "a");
        map.put(2, "b");
        map.put(3, "c");
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(map, () -> false);
        SortedMap<Integer, String> tail = sm.tailMap(2);
        assertEquals(2, tail.size());
        assertEquals("b", tail.get(2));
        assertEquals("c", tail.get(3));
        // Verify order (TreeMap natural order)
        assertArrayEquals(new Integer[] { 2, 3 }, tail.keySet().toArray());
    }

    @Test
    void tailMap_FromKeyLowerThanSmallest_IntegerMap() {
        NavigableMap<Integer, String> map = new TreeMap<>();
        map.put(1, "a");
        map.put(2, "b");
        map.put(3, "c");
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(map, () -> false);
        SortedMap<Integer, String> tail = sm.tailMap(0);
        assertEquals(3, tail.size());
        assertTrue(tail.keySet().containsAll(java.util.List.of(1, 2, 3)));
    }

    @Test
    void tailMap_FromKeyGreaterThanGreatest_IntegerMap_Empty() {
        NavigableMap<Integer, String> map = new TreeMap<>();
        map.put(1, "a");
        map.put(2, "b");
        map.put(3, "c");
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(map, () -> false);
        SortedMap<Integer, String> tail = sm.tailMap(4);
        assertTrue(tail.isEmpty(), "TailMap should be empty when fromKey > greatest key");
    }

    @Test
    void tailMap_NullKey_ThrowsNPE() {
        // Remove the null entry from the default backing map to provoke NPE
        sealableMap.remove(null);
        assertThrows(NullPointerException.class, () -> sealableMap.tailMap(null));
    }

    @Test
    void tailMap_ViewReflectsRemovalFromUnderlyingMap() {
        // Map with keys 1,2,3
        NavigableMap<Integer, String> map = new TreeMap<>();
        map.put(1, "a");
        map.put(2, "b");
        map.put(3, "c");
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(map, () -> false);
        SortedMap<Integer, String> tail = sm.tailMap(2);
        // Remove key 2 directly from the underlying map
        sm.remove(2);
        assertFalse(tail.containsKey(2), "Tail view must reflect removal of a key it previously contained");
        assertTrue(tail.containsKey(3));
    }

    @Test
    void tailMap_EmptyWhenUnderlyingMapIsEmpty() {
        NavigableMap<Integer, String> empty = new TreeMap<>();
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(empty, () -> false);
        SortedMap<Integer, String> tail = sm.tailMap(1);
        assertTrue(tail.isEmpty(), "TailMap of an empty backing map must be empty");
    }

    @Test
    void tailMap_SingleEntry_InclusiveAndExclusiveScenarios() {
        NavigableMap<Integer, String> map = new TreeMap<>();
        map.put(5, "x");
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(map, () -> false);
        // fromKey == existing key
        SortedMap<Integer, String> tailExact = sm.tailMap(5);
        assertEquals(1, tailExact.size());
        assertEquals("x", tailExact.get(5));
        // fromKey lower than the only key
        SortedMap<Integer, String> tailLower = sm.tailMap(4);
        assertEquals(1, tailLower.size());
        assertEquals("x", tailLower.get(5));
        // fromKey greater than the only key
        SortedMap<Integer, String> tailHigher = sm.tailMap(6);
        assertTrue(tailHigher.isEmpty());
    }

    @Test
    void tailMap_NonExistingKey_StartsAtNextHigher() {
        NavigableMap<Integer, String> map = new TreeMap<>();
        map.put(1, "a");
        map.put(3, "c");
        map.put(5, "e");
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(map, () -> false);
        SortedMap<Integer, String> tail = sm.tailMap(2);
        assertEquals(2, tail.size());
        assertTrue(tail.containsKey(3));
        assertTrue(tail.containsKey(5));
        assertFalse(tail.containsKey(1));
    }

    @Test
    void tailMap_ViewMutability_PutThroughView() {
        NavigableMap<Integer, String> map = new TreeMap<>();
        map.put(1, "a");
        map.put(2, "b");
        map.put(3, "c");
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(map, () -> false);
        SortedMap<Integer, String> tail = sm.tailMap(2);
        tail.put(4, "d");
        assertEquals("d", sm.get(4));
        assertTrue(sm.tailMap(2).containsKey(4));
    }

    @Test
    void tailMap_ViewReflectsDirectPutIntoOriginalMap() {
        NavigableMap<Integer, String> map = new TreeMap<>();
        map.put(1, "a");
        map.put(2, "b");
        map.put(3, "c");
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(map, () -> false);
        SortedMap<Integer, String> tail = sm.tailMap(2);
        sm.put(4, "d");
        assertTrue(tail.containsKey(4));
        assertEquals("d", tail.get(4));
    }

    @Test
    void tailMap_CustomComparator_DescendingOrder() {
        Comparator<Integer> reverse = Collections.reverseOrder();
        NavigableMap<Integer, String> map = new TreeMap<>(reverse);
        map.put(1, "a");
        map.put(2, "b");
        map.put(3, "c");
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(map, () -> false);
        // In descending order, keys >=2 are 2 then 1
        SortedMap<Integer, String> tail = sm.tailMap(2);
        assertEquals(2, tail.size());
        assertArrayEquals(new Integer[] { 2, 1 }, tail.keySet().toArray());
        assertEquals("b", tail.get(2));
        assertEquals("a", tail.get(1));
    }

    @Test
    void tailMap_CustomComparator_FromKeyLowerThanAll() {
        Comparator<Integer> reverse = Collections.reverseOrder();
        NavigableMap<Integer, String> map = new TreeMap<>(reverse);
        map.put(1, "a");
        map.put(2, "b");
        map.put(3, "c");
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(map, () -> false);
        SortedMap<Integer, String> tail = sm.tailMap(0);
        assertEquals(3, tail.size());
        assertArrayEquals(new Integer[] { 3, 2, 1 }, tail.keySet().toArray());
    }

    @Test
    void tailMap_CustomComparator_FromKeyGreaterThanGreatest() {
        Comparator<Integer> reverse = Collections.reverseOrder();
        NavigableMap<Integer, String> map = new TreeMap<>(reverse);
        map.put(1, "a");
        map.put(2, "b");
        map.put(3, "c");
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(map, () -> false);
        SortedMap<Integer, String> tail = sm.tailMap(4);
        assertTrue(tail.isEmpty(), "Descending comparator: fromKey > greatest key yields empty tailMap");
    }

    @Test
    void tailMap_ClassCastExceptionWhenKeyTypeMismatched() {
        // Map expects Integer keys
        NavigableMap<Integer, String> map = new TreeMap<>();
        map.put(1, "a");
        map.put(2, "b");
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(map, () -> false);
        assertThrows(ClassCastException.class, () -> sm.tailMap((Integer) (Object) "string"));
    }

    @Test
    void tailMap_IllegalArgumentExceptionFromComparator() {
        Comparator<Integer> badComparator = (o1, o2) -> {
            throw new IllegalArgumentException("Comparator refuses to compare");
        };
        NavigableMap<Integer, String> map = new TreeMap<>(badComparator);
        map.put(2, "b");
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(map, () -> false);
        assertThrows(IllegalArgumentException.class, () -> sm.tailMap(2));
    }

    @ParameterizedTest(name = "tailMap({0}) on map {1,2,3} yields size {2}")
    @CsvSource({ "1, 3, 3", "2, 3, 2", "3, 3, 1", "0, 3, 3", "4, 3, 0" })
    void tailMap_Parameterized_IntegerScenarios(int fromKey, int expectedSize, int mapSize) {
        NavigableMap<Integer, String> map = new TreeMap<>();
        map.put(1, "a");
        map.put(2, "b");
        map.put(3, "c");
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(map, () -> false);
        SortedMap<Integer, String> tail = sm.tailMap(fromKey);
        assertEquals(expectedSize, tail.size(), () -> "Expected tailMap size " + expectedSize + " for fromKey=" + fromKey);
    }
}
