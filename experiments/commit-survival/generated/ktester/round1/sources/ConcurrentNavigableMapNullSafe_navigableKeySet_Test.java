package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableMapNullSafe_navigableKeySet_Test {

    private ConcurrentNavigableMapNullSafe<String, Integer> map;

    @BeforeEach
    void setupBeforeEach() {
        map = new ConcurrentNavigableMapNullSafe<>();
        // Populate with a deterministic ordering
        map.put("alpha", 1);
        map.put("beta", 2);
        map.put("gamma", 3);
        // null key should be considered last in the ascending view
        map.put(null, 99);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC; not strictly required
        map.clear();
        map = null;
    }

    /**
     * Collection‑related bulk operations must reject null arguments
     */
    static Stream<String> bulkOperationMethods() {
        return Stream.of("addAll", "removeAll", "retainAll", "containsAll");
    }

    @Test
    void testNavigableKeySetContainsAllKeysInOrder() {
        NavigableSet<String> keySet = map.navigableKeySet();
        // Size must match the number of entries
        assertEquals(4, keySet.size(), "Key set size should reflect map size");
        // Verify that all expected keys are present
        assertTrue(keySet.contains("alpha"));
        assertTrue(keySet.contains("beta"));
        assertTrue(keySet.contains("gamma"));
        assertTrue(keySet.contains(null));
        // Verify ordering – null should be the last element in the ascending view
        Iterator<String> it = keySet.iterator();
        assertEquals("alpha", it.next());
        assertEquals("beta", it.next());
        assertEquals("gamma", it.next());
        assertNull(it.next(), "Null key should be the last element in the ascending key set");
        assertFalse(it.hasNext());
    }

    @Test
    void testNavigableKeySetReflectsMapMutations() {
        NavigableSet<String> keySet = map.navigableKeySet();
        // Add a new entry via the map and ensure the set sees it
        map.put("delta", 4);
        assertTrue(keySet.contains("delta"));
        assertEquals(5, keySet.size());
        // Remove a key via the set and ensure the map no longer contains it
        boolean removed = keySet.remove("beta");
        assertTrue(removed, "Removing an existing key via the set should succeed");
        assertFalse(map.containsKey("beta"));
        assertEquals(4, keySet.size());
        assertEquals(4, map.size());
    }

    @Test
    void testNavigableKeySetUnsupportedAddOperation() {
        NavigableSet<String> keySet = map.navigableKeySet();
        // According to the contract of Map.keySet() for concurrent maps, add is not supported.
        assertThrows(UnsupportedOperationException.class, () -> keySet.add("epsilon"));
    }

    @Test
    void testNavigableKeySetRemoveNullKey() {
        NavigableSet<String> keySet = map.navigableKeySet();
        // Removing the null key via the set should affect the map
        assertTrue(keySet.remove(null), "Null key should be removable via the key set");
        assertFalse(map.containsKey(null));
        assertEquals(3, keySet.size());
        assertEquals(3, map.size());
    }

    /**
     * Empty map should yield an empty NavigableSet
     */
    @Test
    void emptyMapReturnsEmptyNavigableKeySet() {
        ConcurrentNavigableMapNullSafe<Integer, String> emptyMap = new ConcurrentNavigableMapNullSafe<>();
        NavigableSet<Integer> set = emptyMap.navigableKeySet();
        assertTrue(set.isEmpty(), "NavigableSet should be empty for a newly created map");
        assertEquals(0, set.size());
        assertFalse(set.iterator().hasNext());
    }

    /**
     * Single entry – the set must contain exactly that key
     */
    @Test
    void singleEntryNavigableKeySetContainsOnlyKey() {
        ConcurrentNavigableMapNullSafe<Integer, String> singleMap = new ConcurrentNavigableMapNullSafe<>();
        singleMap.put(1, "one");
        NavigableSet<Integer> set = singleMap.navigableKeySet();
        assertEquals(1, set.size());
        assertTrue(set.contains(1));
        assertEquals(1, set.iterator().next());
    }

    /**
     * Multiple entries – natural ordering must be respected
     */
    @Test
    void multipleEntriesSortedNaturally() {
        ConcurrentNavigableMapNullSafe<Integer, String> m = new ConcurrentNavigableMapNullSafe<>();
        int[] keys = { 5, 2, 9, 1, 3 };
        for (int k : keys) {
            m.put(k, "v" + k);
        }
        NavigableSet<Integer> set = m.navigableKeySet();
        List<Integer> expected = List.of(1, 2, 3, 5, 9);
        assertEquals(expected, new ArrayList<>(set), "Keys must be sorted in natural ascending order");
    }

    /**
     * Modification via the set – add is unsupported, remove works
     */
    @Test
    void modificationViaSetAddUnsupportedRemoveWorks() {
        ConcurrentNavigableMapNullSafe<Integer, String> m = new ConcurrentNavigableMapNullSafe<>();
        m.put(10, "ten");
        m.put(20, "twenty");
        NavigableSet<Integer> set = m.navigableKeySet();
        // add should throw UnsupportedOperationException (consistent with ConcurrentMap.keySet())
        assertThrows(UnsupportedOperationException.class, () -> set.add(15));
        // remove should delete the entry from the map
        assertTrue(set.remove(10), "Removing existing key via set must succeed");
        assertFalse(m.containsKey(10));
        assertEquals(1, set.size());
        assertEquals(1, m.size());
    }

    /**
     * Adding a null key through the set should throw UnsupportedOperationException
     */
    @Test
    void addNullKeyThroughSetThrows() {
        ConcurrentNavigableMapNullSafe<String, Integer> m = new ConcurrentNavigableMapNullSafe<>();
        NavigableSet<String> set = m.navigableKeySet();
        assertThrows(UnsupportedOperationException.class, () -> set.add(null));
    }

    /**
     * navigableKeySet() must return the same instance as keySet()
     */
    @Test
    void navigableKeySetIsSameInstanceAsKeySet() {
        NavigableSet<String> ks = map.keySet();
        NavigableSet<String> nks = map.navigableKeySet();
        assertSame(ks, nks, "navigableKeySet() should return the same object as keySet()");
    }

    /**
     * Changes made directly to the map after obtaining the set are visible
     */
    @Test
    void concurrentModificationVisibilityMapToSet() {
        NavigableSet<String> set = map.navigableKeySet();
        map.put("delta", 4);
        assertTrue(set.contains("delta"));
        List<String> expected = List.of("alpha", "beta", "gamma", null, "delta");
        // iterator order must respect natural ordering (null last)
        List<String> actual = new ArrayList<>();
        set.forEach(actual::add);
        assertEquals(expected, actual);
    }

    /**
     * Changes made through the set are reflected in the map
     */
    @Test
    void concurrentModificationVisibilitySetToMap() {
        NavigableSet<String> set = map.navigableKeySet();
        assertTrue(set.remove("beta"));
        assertFalse(map.containsKey("beta"));
    }

    /**
     * Custom comparator (reverse order) – iteration order must follow comparator
     */
    @Test
    void customComparatorOrder() {
        // The class offers a constructor that accepts a Comparator (assumed)
        ConcurrentNavigableMapNullSafe<Integer, String> reverseMap = new ConcurrentNavigableMapNullSafe<>(Comparator.reverseOrder());
        reverseMap.put(1, "one");
        reverseMap.put(3, "three");
        reverseMap.put(5, "five");
        NavigableSet<Integer> set = reverseMap.navigableKeySet();
        List<Integer> expected = List.of(5, 3, 1);
        assertEquals(expected, new ArrayList<>(set), "Iterator must follow reverse comparator order");
        assertEquals(5, set.first());
        assertEquals(1, set.last());
    }

    /**
     * After map.clear() the previously obtained set becomes empty
     */
    @Test
    void setReflectsMapClear() {
        NavigableSet<String> set = map.navigableKeySet();
        assertFalse(set.isEmpty());
        map.clear();
        assertTrue(set.isEmpty(), "Set should be empty after underlying map is cleared");
        assertEquals(0, set.size());
        assertFalse(set.iterator().hasNext());
    }

    /**
     * Iterator.remove() must delete the entry from the map
     */
    @Test
    void iteratorRemovePropagation() {
        map.put("ten", 10);
        map.put("twenty", 20);
        NavigableSet<String> set = map.navigableKeySet();
        Iterator<String> it = set.iterator();
        // first element in our pre‑populated map
        assertEquals("alpha", it.next());
        // remove "alpha"
        it.remove();
        assertFalse(map.containsKey("alpha"));
        assertFalse(set.contains("alpha"));
        // one less than before
        assertEquals(3, set.size());
    }

    /**
     * first() and last() must reflect natural ordering
     */
    @Test
    void firstAndLastElementsConsistency() {
        ConcurrentNavigableMapNullSafe<Integer, String> m = new ConcurrentNavigableMapNullSafe<>();
        int[] keys = { 7, 2, 9, 4 };
        for (int k : keys) {
            m.put(k, "v" + k);
        }
        NavigableSet<Integer> set = m.navigableKeySet();
        assertEquals(2, set.first());
        assertEquals(9, set.last());
    }

    /**
     * first() on empty map should throw NoSuchElementException
     */
    @Test
    void firstOnEmptyMapThrows() {
        ConcurrentNavigableMapNullSafe<Integer, String> empty = new ConcurrentNavigableMapNullSafe<>();
        assertThrows(NoSuchElementException.class, empty.navigableKeySet()::first);
    }

    /**
     * last() on empty map should throw NoSuchElementException
     */
    @Test
    void lastOnEmptyMapThrows() {
        ConcurrentNavigableMapNullSafe<Integer, String> empty = new ConcurrentNavigableMapNullSafe<>();
        assertThrows(NoSuchElementException.class, empty.navigableKeySet()::last);
    }

    /**
     * Adding a key of incompatible type should throw ClassCastException
     */
    @Test
    @SuppressWarnings("unchecked")
    void typeSafetyAddIncompatibleKey() {
        // Use raw type to bypass compile‑time generic checks
        ConcurrentNavigableMapNullSafe rawMap = new ConcurrentNavigableMapNullSafe<Integer, String>();
        rawMap.put(1, "one");
        NavigableSet rawSet = rawMap.navigableKeySet();
        assertThrows(ClassCastException.class, () -> rawSet.add("stringKey"));
    }

    /**
     * contains() with wrong type should throw ClassCastException
     */
    @Test
    @SuppressWarnings("unchecked")
    void typeSafetyContainsIncompatibleKey() {
        ConcurrentNavigableMapNullSafe rawMap = new ConcurrentNavigableMapNullSafe<Integer, String>();
        rawMap.put(1, "one");
        NavigableSet rawSet = rawMap.navigableKeySet();
        assertThrows(ClassCastException.class, () -> rawSet.contains("stringKey"));
    }

    /**
     * iterator.remove() before next() must throw IllegalStateException
     */
    @Test
    void illegalStateIteratorRemoveBeforeNext() {
        NavigableSet<String> set = map.navigableKeySet();
        Iterator<String> it = set.iterator();
        assertThrows(IllegalStateException.class, it::remove);
    }

    @ParameterizedTest
    @MethodSource("bulkOperationMethods")
    void nullCollectionOperationsThrowNPE(String methodName) throws Exception {
        NavigableSet<String> set = map.navigableKeySet();
        // Use reflection to invoke the method with a null argument
        var method = set.getClass().getMethod(methodName, Collection.class);
        assertThrows(NullPointerException.class, () -> {
            try {
                method.invoke(set, (Object) null);
            } catch (java.lang.reflect.InvocationTargetException e) {
                // unwrap the underlying exception
                throw e.getCause();
            }
        });
    }

    /**
     * addAll with a collection containing a null element must throw NullPointerException
     */
    @Test
    void addAllCollectionContainingNullThrows() {
        NavigableSet<String> set = map.navigableKeySet();
        Collection<String> coll = Collections.singletonList(null);
        assertThrows(NullPointerException.class, () -> set.addAll(coll));
    }
}
