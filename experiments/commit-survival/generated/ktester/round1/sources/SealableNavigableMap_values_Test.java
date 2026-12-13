package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;

@ExtendWith(MockitoExtension.class)
class SealableNavigableMap_values_Test {

    private NavigableMap<String, Integer> backingMap;

    private SealableNavigableMap<String, Integer> sealableMap;

    private Supplier<Boolean> sealedSupplier;

    private boolean sealed;

    @BeforeEach
    void setupBeforeEach() {
        sealed = false;
        sealedSupplier = () -> sealed;
        // Use the same concrete map type that the production code expects
        backingMap = new ConcurrentNavigableMapNullSafe<>();
        backingMap.put("one", 1);
        backingMap.put("two", 2);
        backingMap.put("three", 3);
        sealableMap = new SealableNavigableMap<>(backingMap, sealedSupplier);
    }

    @Test
    void valuesReflectAddedEntriesWhenUnsealed() {
        assertFalse(sealedSupplier.get(), "Map should start unsealed");
        Collection<Integer> values = sealableMap.values();
        // initial values present
        assertTrue(values.containsAll(java.util.List.of(1, 2, 3)));
        // add a new entry via the map and verify the view updates
        sealableMap.put("four", 4);
        assertTrue(values.contains(4), "Values view should reflect newly added entry");
        assertEquals(4, values.size());
    }

    @Test
    void valuesRemovalThrowsWhenSealed() {
        Collection<Integer> values = sealableMap.values();
        // Ensure the collection is mutable while unsealed
        assertTrue(values.remove(2), "Should be able to remove when unsealed");
        assertFalse(sealableMap.containsKey("two"));
        assertEquals(2, sealableMap.size());
        // Re‑add the entry for the sealed test
        sealableMap.put("two", 2);
        assertTrue(sealableMap.containsKey("two"));
        // Seal the map and verify removal via the values collection throws
        sealed = true;
        assertThrows(UnsupportedOperationException.class, () -> values.remove(2));
    }

    @Test
    void iteratorRemoveThrowsWhenSealed() {
        Collection<Integer> values = sealableMap.values();
        Iterator<Integer> it = values.iterator();
        // iterate once while unsealed – removal should work
        assertTrue(it.hasNext());
        Integer first = it.next();
        assertNotNull(first);
        // should succeed
        it.remove();
        assertFalse(sealableMap.containsValue(first));
        // add back a value to test sealed behaviour
        sealableMap.put("temp", first);
        assertTrue(sealableMap.containsValue(first));
        // now seal and attempt iterator.remove()
        sealed = true;
        Iterator<Integer> sealedIt = sealableMap.values().iterator();
        assertTrue(sealedIt.hasNext());
        sealedIt.next();
        assertThrows(UnsupportedOperationException.class, sealedIt::remove);
    }

    @Test
    void valuesReflectRemovalsFromMap() {
        Collection<Integer> values = sealableMap.values();
        // remove via map API and verify the view updates
        sealableMap.remove("three");
        assertFalse(values.contains(3), "Values view should reflect removal from the map");
        assertEquals(2, values.size());
        // seal the map and ensure the view is still read‑only
        sealed = true;
        assertThrows(UnsupportedOperationException.class, () -> values.add(99));
        assertThrows(UnsupportedOperationException.class, () -> values.clear());
    }

    @Test
    void valuesCollectionOnEmptyMap_isEmptyAndReadable() {
        // Arrange: empty underlying map
        NavigableMap<String, Integer> emptyMap = new ConcurrentNavigableMapNullSafe<>();
        SealableNavigableMap<String, Integer> emptySealable = new SealableNavigableMap<>(emptyMap, sealedSupplier);
        // Act
        Collection<Integer> values = emptySealable.values();
        // Assert
        assertEquals(0, values.size(), "Empty map should produce empty values collection");
        assertFalse(values.iterator().hasNext(), "Iterator over empty collection should have no elements");
    }

    @Test
    void valuesCollectionReflectsMapContentsSnapshot() {
        // Arrange: map already populated by @BeforeEach (A=1, B=2, C=3)
        // Use String values for easier verification
        NavigableMap<Integer, String> map = new ConcurrentNavigableMapNullSafe<>();
        map.put(1, "A");
        map.put(2, "B");
        map.put(3, "C");
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(map, sealedSupplier);
        // Act: obtain snapshot
        Collection<String> snapshot = sm.values();
        // Assert: snapshot contains the three values in iteration order
        assertEquals(List.of("A", "B", "C"), new ArrayList<>(snapshot));
        // Mutate underlying map after snapshot creation
        map.put(4, "D");
        // Snapshot must remain unchanged (snapshot semantics)
        assertEquals(List.of("A", "B", "C"), new ArrayList<>(snapshot));
    }

    @Test
    void modificationsToReturnedCollectionDoNotAffectUnderlyingMapWhenUnsealed() {
        // Arrange: map with three entries (1->"A", 2->"B", 3->"C")
        NavigableMap<Integer, String> map = new ConcurrentNavigableMapNullSafe<>();
        map.put(1, "A");
        map.put(2, "B");
        map.put(3, "C");
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(map, sealedSupplier);
        // Act: obtain collection and modify it
        Collection<String> coll = sm.values();
        assertTrue(coll.add("X"), "add should succeed when unsealed");
        // Assert: underlying map unchanged
        assertEquals(3, map.size(), "Underlying map size must stay unchanged");
        assertFalse(map.containsValue("X"), "Map must not contain the added value");
        // Remove an existing element from the collection
        assertTrue(coll.remove("B"), "remove should succeed when unsealed");
        assertEquals(2, coll.size(), "Collection size should reflect removal");
        // Map still contains "B"
        assertTrue(map.containsValue("B"));
    }

    @Test
    void sealedValuesCollectionModificationAttemptsThrowIllegalStateException() {
        // Arrange: sealed supplier always true
        AtomicBoolean sealedFlag = new AtomicBoolean(true);
        Supplier<Boolean> alwaysSealed = sealedFlag::get;
        NavigableMap<Integer, String> map = new ConcurrentNavigableMapNullSafe<>();
        map.put(1, "A");
        map.put(2, "B");
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(map, alwaysSealed);
        Collection<String> coll = sm.values();
        // Act & Assert
        assertThrows(IllegalStateException.class, () -> coll.add("X"));
        assertThrows(IllegalStateException.class, () -> coll.remove("A"));
        assertThrows(IllegalStateException.class, coll::clear);
    }

    @Test
    void returnedCollectionIsMutableListWhenUnsealed_setOperationSucceeds() {
        // Arrange
        Collection<Integer> coll = sealableMap.values();
        // SealableList implements List, so safe cast
        @SuppressWarnings("unchecked")
        List<Integer> list = (List<Integer>) coll;
        // Act
        list.set(0, 99);
        // Assert
        assertEquals(99, list.get(0));
        // Underlying map must still hold original value (1)
        assertEquals(1, backingMap.get("one"));
    }

    @Test
    void valuesCollectionContainsNullValuesInCorrectOrder() {
        // Arrange: map with null and "X"
        NavigableMap<Integer, String> map = new ConcurrentNavigableMapNullSafe<>();
        map.put(1, null);
        map.put(2, "X");
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(map, sealedSupplier);
        // Act
        Collection<String> values = sm.values();
        // Assert order matches map iteration order
        assertEquals(Arrays.asList(null, "X"), new ArrayList<>(values));
        // Seal and attempt to remove null – should throw IllegalStateException
        sealed = true;
        assertThrows(IllegalStateException.class, () -> values.remove(null));
    }

    @Test
    void iteratorRemoveOnUnsealedCollectionDoesNotAffectUnderlyingMap() {
        // Arrange
        NavigableMap<Integer, String> map = new ConcurrentNavigableMapNullSafe<>();
        map.put(1, "A");
        map.put(2, "B");
        map.put(3, "C");
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(map, sealedSupplier);
        Collection<String> coll = sm.values();
        // Act
        Iterator<String> it = coll.iterator();
        assertTrue(it.hasNext());
        // "A"
        it.next();
        // remove from collection only
        it.remove();
        // Assert collection size decreased, map unchanged
        assertEquals(2, coll.size());
        assertEquals(3, map.size());
        assertTrue(map.containsValue("A"));
    }

    @Test
    void iteratorRemoveOnSealedCollectionThrowsIllegalStateException() {
        // Arrange
        AtomicBoolean sealedFlag = new AtomicBoolean(true);
        NavigableMap<Integer, String> map = new ConcurrentNavigableMapNullSafe<>();
        map.put(1, "A");
        map.put(2, "B");
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(map, sealedFlag::get);
        Collection<String> coll = sm.values();
        // Act
        Iterator<String> it = coll.iterator();
        assertTrue(it.hasNext());
        // advance
        it.next();
        // Assert
        assertThrows(IllegalStateException.class, it::remove);
    }

    @Test
    void clearOnUnsealedCollectionDoesNotAffectUnderlyingMap() {
        // Arrange
        NavigableMap<Integer, String> map = new ConcurrentNavigableMapNullSafe<>();
        map.put(1, "A");
        map.put(2, "B");
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(map, sealedSupplier);
        Collection<String> coll = sm.values();
        // Act
        coll.clear();
        // Assert
        assertEquals(0, coll.size());
        assertEquals(2, map.size(), "Underlying map must remain unchanged after clear on collection");
        assertTrue(map.containsKey(1));
        assertTrue(map.containsKey(2));
    }

    @Test
    void dynamicSealingAfterCollectionCreationPreventsFurtherModifications() {
        // Arrange: mutable supplier initially false
        AtomicBoolean sealedFlag = new AtomicBoolean(false);
        NavigableMap<Integer, String> map = new ConcurrentNavigableMapNullSafe<>();
        map.put(1, "A");
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(map, sealedFlag::get);
        Collection<String> coll = sm.values();
        // Verify we can add while unsealed
        assertTrue(coll.add("Z"));
        assertEquals(2, coll.size());
        // Switch to sealed
        sealedFlag.set(true);
        // Subsequent modifications must fail
        assertThrows(IllegalStateException.class, () -> coll.add("Y"));
        assertThrows(IllegalStateException.class, () -> coll.remove("A"));
        // Collection should still contain original snapshot ("A","Z")
        assertEquals(List.of("A", "Z"), new ArrayList<>(coll));
    }

    @Test
    void snapshotSemanticsAfterMapEntryRemoval() {
        // Arrange
        NavigableMap<Integer, String> map = new ConcurrentNavigableMapNullSafe<>();
        map.put(1, "A");
        map.put(2, "B");
        map.put(3, "C");
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(map, sealedSupplier);
        Collection<String> snapshot = sm.values();
        // Act: remove entry from underlying map
        map.remove(2);
        // Assert: snapshot unchanged
        assertEquals(List.of("A", "B", "C"), new ArrayList<>(snapshot));
    }

    @Test
    void addAllAndRetainAllBehaveCorrectlyOnUnsealedCollection() {
        // ---- addAll scenario ----
        NavigableMap<Integer, String> map1 = new ConcurrentNavigableMapNullSafe<>();
        map1.put(1, "A");
        map1.put(2, "B");
        SealableNavigableMap<Integer, String> sm1 = new SealableNavigableMap<>(map1, sealedSupplier);
        Collection<String> coll1 = sm1.values();
        assertTrue(coll1.addAll(Arrays.asList("D", "E")));
        assertEquals(4, coll1.size());
        assertEquals(2, map1.size(), "Underlying map must stay unchanged after addAll");
        // ---- retainAll scenario ----
        NavigableMap<Integer, String> map2 = new ConcurrentNavigableMapNullSafe<>();
        map2.put(1, "A");
        map2.put(2, "B");
        map2.put(3, "C");
        SealableNavigableMap<Integer, String> sm2 = new SealableNavigableMap<>(map2, sealedSupplier);
        Collection<String> coll2 = sm2.values();
        assertTrue(coll2.retainAll(Arrays.asList("A", "C")));
        assertEquals(2, coll2.size());
        assertTrue(coll2.containsAll(Arrays.asList("A", "C")));
        assertEquals(3, map2.size(), "Underlying map must stay unchanged after retainAll");
    }

    @Test
    void toArrayReturnsCorrectOrderAndContent() {
        // Arrange
        NavigableMap<Integer, String> map = new ConcurrentNavigableMapNullSafe<>();
        map.put(1, "A");
        map.put(2, "B");
        map.put(3, "C");
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(map, sealedSupplier);
        Collection<String> coll = sm.values();
        // Act & Assert: Object[] version
        Object[] arr = coll.toArray();
        assertArrayEquals(new Object[] { "A", "B", "C" }, arr);
        // Act & Assert: typed array version
        String[] strArr = coll.toArray(new String[0]);
        assertArrayEquals(new String[] { "A", "B", "C" }, strArr);
    }

    @Test
    void nullUnderlyingMapCausesNullPointerException() {
        // Arrange: pass null as the underlying map
        SealableNavigableMap<String, Integer> sm = new SealableNavigableMap<>(null, sealedSupplier);
        // Act & Assert
        assertThrows(NullPointerException.class, sm::values);
    }

    @Test
    void nullSealedSupplierCausesNullPointerException() {
        // Arrange: valid map but null supplier
        NavigableMap<String, Integer> map = new ConcurrentNavigableMapNullSafe<>();
        map.put("one", 1);
        SealableNavigableMap<String, Integer> sm = new SealableNavigableMap<>(map, null);
        // Act & Assert
        assertThrows(NullPointerException.class, sm::values);
    }
}
