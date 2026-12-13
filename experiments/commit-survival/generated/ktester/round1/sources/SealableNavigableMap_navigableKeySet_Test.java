package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import java.util.*;
import java.util.concurrent.ConcurrentSkipListMap;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SealableNavigableMap_navigableKeySet_Test {

    private NavigableMap<String, Integer> backingMap;

    private SealableNavigableMap<String, Integer> sealableMap;

    private Supplier<Boolean> sealedSupplier;

    // mutable flag used by the supplier
    private boolean sealed;

    @BeforeEach
    void setupBeforeEach() {
        sealed = false;
        sealedSupplier = () -> sealed;
        // Use the same concrete implementation that the library uses internally.
        backingMap = new ConcurrentNavigableMapNullSafe<>();
        backingMap.put("a", 1);
        backingMap.put("b", 2);
        backingMap.put("c", 3);
        sealableMap = new SealableNavigableMap<>(backingMap, sealedSupplier);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure no state leaks between tests.
        backingMap.clear();
    }

    @Test
    void navigableKeySetReflectsAdditionsAndRemovals() {
        NavigableSet<String> keySet = sealableMap.navigableKeySet();
        // Initial keys are present
        assertTrue(keySet.containsAll(java.util.List.of("a", "b", "c")));
        // Add a new entry via the map – the set view must see it.
        sealableMap.put("d", 4);
        assertTrue(keySet.contains("d"));
        assertEquals(4, keySet.size());
        // Remove an entry via the map – the set view must reflect removal.
        sealableMap.remove("b");
        assertFalse(keySet.contains("b"));
        assertEquals(3, keySet.size());
    }

    @Test
    void navigableKeySetIteratorRemoveRespectsSealedState() {
        NavigableSet<String> keySet = sealableMap.navigableKeySet();
        Iterator<String> iterator = keySet.iterator();
        // Move to first element.
        assertTrue(iterator.hasNext());
        String first = iterator.next();
        // Removal while unsealed should succeed.
        iterator.remove();
        assertFalse(sealableMap.containsKey(first));
        assertFalse(keySet.contains(first));
        // Add back the element for the next part of the test.
        sealableMap.put(first, 99);
        assertTrue(keySet.contains(first));
        // Now seal the map.
        sealed = true;
        iterator = keySet.iterator();
        assertTrue(iterator.hasNext());
        // advance to any element
        iterator.next();
        // Attempt to remove while sealed – must throw.
        assertThrows(UnsupportedOperationException.class, iterator::remove);
    }

    @Test
    void navigableKeySetDirectMutationsRespectSealedFlag() {
        NavigableSet<String> keySet = sealableMap.navigableKeySet();
        // Unsealed – add should work.
        assertTrue(keySet.add("z"));
        assertTrue(sealableMap.containsKey("z"));
        assertTrue(keySet.contains("z"));
        // Remove while still unsealed.
        assertTrue(keySet.remove("z"));
        assertFalse(sealableMap.containsKey("z"));
        // Seal the map.
        sealed = true;
        // Adding when sealed must fail.
        assertThrows(UnsupportedOperationException.class, () -> keySet.add("y"));
        // Removing when sealed must also fail.
        assertThrows(UnsupportedOperationException.class, () -> keySet.remove("a"));
    }

    @Test
    void navigableKeySetIteratorHasCorrectOrderAndSupportsNavigableOperations() {
        // The underlying map is a ConcurrentNavigableMapNullSafe which orders keys naturally.
        NavigableSet<String> keySet = sealableMap.navigableKeySet();
        // Verify natural ordering.
        Iterator<String> it = keySet.iterator();
        assertEquals("a", it.next());
        assertEquals("b", it.next());
        assertEquals("c", it.next());
        assertFalse(it.hasNext());
        // Verify higher/lower operations via the set view.
        assertEquals("b", keySet.higher("a"));
        assertEquals("c", keySet.higher("b"));
        assertNull(keySet.higher("c"));
        assertEquals("b", keySet.lower("c"));
        assertEquals("a", keySet.lower("b"));
        assertNull(keySet.lower("a"));
    }

    @Test
    void emptyMapReturnsEmptyNavigableSet() {
        // Create a SealableNavigableMap with no entries.
        NavigableMap<String, Integer> emptyBacking = new ConcurrentNavigableMapNullSafe<>();
        SealableNavigableMap<String, Integer> emptySealable = new SealableNavigableMap<>(emptyBacking, () -> false);
        NavigableSet<String> keySet = emptySealable.navigableKeySet();
        assertEquals(0, keySet.size());
        assertFalse(keySet.iterator().hasNext());
    }

    @Test
    void populatedMapContainsKeysInNaturalOrder() {
        NavigableSet<String> keySet = sealableMap.navigableKeySet();
        List<String> expected = List.of("a", "b", "c");
        // order matters
        assertEquals(expected, new ArrayList<>(keySet));
    }

    @Test
    void mutationWhenNotSealedAddsNullValueAndRemovesKey() {
        NavigableSet<String> keySet = sealableMap.navigableKeySet();
        // add a new key – value should be null in the backing map
        assertTrue(keySet.add("d"));
        assertTrue(sealableMap.containsKey("d"));
        assertNull(sealableMap.get("d"));
        assertEquals(4, keySet.size());
        // remove an existing key
        assertTrue(keySet.remove("b"));
        assertFalse(sealableMap.containsKey("b"));
        assertEquals(3, keySet.size());
    }

    @Test
    void mutationWhenSealedThrowsExceptionAndLeavesMapUntouched() {
        // seal before obtaining the view
        sealed = true;
        NavigableSet<String> keySet = sealableMap.navigableKeySet();
        assertThrows(UnsupportedOperationException.class, () -> keySet.add("x"));
        assertThrows(UnsupportedOperationException.class, () -> keySet.remove("a"));
        // map must remain unchanged
        assertTrue(sealableMap.containsKey("a"));
        assertEquals(3, sealableMap.size());
    }

    @Test
    void viewConsistencyAfterExternalModifications() {
        NavigableSet<String> keySet = sealableMap.navigableKeySet();
        // Direct map mutation should be visible in the set view.
        sealableMap.put("y", 99);
        assertTrue(keySet.contains("y"));
        assertEquals(4, keySet.size());
        // Clearing the map clears the set view as well.
        sealableMap.clear();
        assertTrue(keySet.isEmpty());
        assertEquals(0, keySet.size());
    }

    @Test
    void customComparatorProducesReverseOrderSet() {
        // TreeMap with a reverse comparator.
        NavigableMap<String, Integer> reverseMap = new TreeMap<>(Comparator.reverseOrder());
        reverseMap.put("a", 1);
        reverseMap.put("b", 2);
        reverseMap.put("c", 3);
        SealableNavigableMap<String, Integer> reverseSealable = new SealableNavigableMap<>(reverseMap, () -> false);
        NavigableSet<String> keySet = reverseSealable.navigableKeySet();
        List<String> expected = List.of("c", "b", "a");
        assertEquals(expected, new ArrayList<>(keySet));
    }

    @Test
    void iteratorRemoveWhenNotSealedDeletesFromMapAndSet() {
        NavigableSet<String> keySet = sealableMap.navigableKeySet();
        Iterator<String> it = keySet.iterator();
        // Advance to "b"
        assertEquals("a", it.next());
        assertEquals("b", it.next());
        // remove "b"
        it.remove();
        assertFalse(keySet.contains("b"));
        assertFalse(sealableMap.containsKey("b"));
        assertEquals(2, keySet.size());
    }

    @Test
    void iteratorRemoveWhenSealedThrowsException() {
        // seal before obtaining iterator
        sealed = true;
        NavigableSet<String> keySet = sealableMap.navigableKeySet();
        Iterator<String> it = keySet.iterator();
        assertTrue(it.hasNext());
        // move to first element
        it.next();
        assertThrows(UnsupportedOperationException.class, it::remove);
        // ensure map unchanged
        assertTrue(sealableMap.containsKey("a"));
        assertEquals(3, sealableMap.size());
    }

    @Test
    void bulkOperationsWhenNotSealedWorkAsExpected() {
        NavigableSet<String> keySet = sealableMap.navigableKeySet();
        // removeAll
        assertTrue(keySet.removeAll(Set.of("a", "c")));
        assertEquals(Set.of("b"), keySet);
        assertEquals(Set.of("b"), sealableMap.keySet());
        // retainAll (add back missing keys first)
        sealableMap.put("a", 1);
        sealableMap.put("c", 3);
        // refresh view
        keySet = sealableMap.navigableKeySet();
        // "d" not present
        assertTrue(keySet.retainAll(Set.of("b", "d")));
        assertEquals(Set.of("b"), keySet);
        assertEquals(Set.of("b"), sealableMap.keySet());
    }

    @Test
    void bulkOperationsWhenSealedThrowExceptionAndLeaveMapUntouched() {
        sealed = true;
        NavigableSet<String> keySet = sealableMap.navigableKeySet();
        assertThrows(UnsupportedOperationException.class, () -> keySet.removeAll(Set.of("a", "c")));
        assertThrows(UnsupportedOperationException.class, () -> keySet.retainAll(Set.of("b")));
        // map must still contain original keys
        assertEquals(Set.of("a", "b", "c"), sealableMap.keySet());
    }

    @Test
    void addNullKeyOnTreeMapThrowsNullPointerException() {
        // TreeMap does not allow null keys.
        NavigableMap<String, Integer> treeMap = new TreeMap<>();
        treeMap.put("a", 1);
        treeMap.put("b", 2);
        SealableNavigableMap<String, Integer> map = new SealableNavigableMap<>(treeMap, () -> false);
        NavigableSet<String> keySet = map.navigableKeySet();
        assertThrows(NullPointerException.class, () -> keySet.add(null));
        // size unchanged
        assertEquals(2, map.size());
    }

    @Test
    void sealedStateChangeAfterSetCreationAffectsSubsequentMutations() {
        // Initially unsealed.
        NavigableSet<String> keySet = sealableMap.navigableKeySet();
        // Mutate before sealing.
        assertTrue(keySet.add("x"));
        assertTrue(sealableMap.containsKey("x"));
        // Seal the map now.
        sealed = true;
        // Subsequent mutating calls must fail.
        assertThrows(UnsupportedOperationException.class, () -> keySet.add("y"));
        assertThrows(UnsupportedOperationException.class, () -> keySet.remove("a"));
        // Verify map state: original entries + "x"
        assertEquals(Set.of("a", "b", "c", "x"), sealableMap.keySet());
    }

    @Test
    void toArrayReturnsElementsInNaturalOrder() {
        NavigableSet<String> keySet = sealableMap.navigableKeySet();
        Object[] objArray = keySet.toArray();
        assertArrayEquals(new Object[] { "a", "b", "c" }, objArray);
        String[] strArray = keySet.toArray(new String[0]);
        assertArrayEquals(new String[] { "a", "b", "c" }, strArray);
    }

    @Test
    void containsBehavior() {
        NavigableSet<String> keySet = sealableMap.navigableKeySet();
        assertTrue(keySet.contains("b"));
        assertFalse(keySet.contains("z"));
        // TreeMap/ConcurrentNavigableMap returns false for null (no NPE)
        assertFalse(keySet.contains(null));
    }

    @Test
    void nullUnderlyingMapThrowsNullPointerException() {
        // Construct with a null backing map.
        SealableNavigableMap<String, Integer> map = new SealableNavigableMap<>(null, () -> false);
        assertThrows(NullPointerException.class, map::navigableKeySet);
    }

    @Test
    void nullSealedSupplierThrowsNullPointerException() {
        // Valid map but null supplier.
        NavigableMap<String, Integer> map = new ConcurrentNavigableMapNullSafe<>();
        map.put("a", 1);
        SealableNavigableMap<String, Integer> sealable = new SealableNavigableMap<>(map, null);
        assertThrows(NullPointerException.class, sealable::navigableKeySet);
    }

    @Test
    void underlyingMapThrowsUnsupportedOperationExceptionPropagates() {
        @SuppressWarnings("unchecked")
        NavigableMap<String, Integer> mockMap = mock(NavigableMap.class);
        when(mockMap.navigableKeySet()).thenThrow(new UnsupportedOperationException("not supported"));
        SealableNavigableMap<String, Integer> sealable = new SealableNavigableMap<>(mockMap, () -> false);
        assertThrows(UnsupportedOperationException.class, sealable::navigableKeySet);
    }
}
