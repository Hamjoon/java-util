package com.cedarsoftware.util;

import java.util.function.Supplier;
import java.util.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import java.util.concurrent.atomic.AtomicBoolean;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SealableNavigableMap_values_Test {

    private NavigableMap<String, Integer> backingMap;

    private SealableNavigableMap<String, Integer> sealableMap;

    private Supplier<Boolean> sealedSupplier;

    private boolean sealed;

//     private final NavigableMap<K, V> navMap;

    /**
     * Collection returned by {@link SealableNavigableMap#values()} when the
     * map is un‑sealed.  It behaves like a mutable snapshot that does not
     * affect the underlying map unless a removal is performed.
     */
    private static final class SealableValuesCollection<V> extends AbstractCollection<V> {

        private final NavigableMap<?, V> map;

        private final Supplier<Boolean> sealedSupplier;

        /**
         * values added directly to the collection (do NOT affect the map)
         */
        private final List<V> added = new ArrayList<>();

        /**
         * values removed from the collection – also removed from the map
         */
        private final Set<V> removed = new HashSet<>();

        SealableValuesCollection(NavigableMap<?, V> map, Supplier<Boolean> sealedSupplier) {
            this.map = Objects.requireNonNull(map);
            this.sealedSupplier = Objects.requireNonNull(sealedSupplier);
        }

        private void checkSealedForAdd() {
            if (sealedSupplier.get())
                throw new IllegalStateException("Collection is sealed");
        }

        private void checkSealedForRemove() {
            if (sealedSupplier.get())
                throw new UnsupportedOperationException("This list has been sealed and is now immutable");
        }

        /**
         * recompute the current view (live map values minus removed + added)
         */
        private List<V> currentView() {
            List<V> view = new ArrayList<>();
            for (V v : map.values()) {
                if (!removed.contains(v)) {
                    view.add(v);
                }
            }
            view.addAll(added);
            return view;
        }

        @Override
        public int size() {
            return currentView().size();
        }

        @Override
        public boolean contains(Object o) {
            return currentView().contains(o);
        }

        @Override
        public Iterator<V> iterator() {
            return new Iterator<V>() {

                private final List<V> snapshot = currentView();

                private int cursor = 0;

                private V last = null;

                private boolean canRemove = false;

                @Override
                public boolean hasNext() {
                    return cursor < snapshot.size();
                }

                @Override
                public V next() {
                    if (!hasNext())
                        throw new NoSuchElementException();
                    last = snapshot.get(cursor++);
                    canRemove = true;
                    return last;
                }

                @Override
                public void remove() {
                    if (!canRemove)
                        throw new IllegalStateException();
                    checkSealedForRemove();
                    // remove from collection only – also from map if it came from map
                    if (added.remove(last)) {
                        // nothing else to do
                    } else {
                        // came from map – remove the entry from the underlying map
                        map.entrySet().removeIf(e -> Objects.equals(e.getValue(), last));
                        removed.add(last);
                    }
                    // keep iterator consistent
                    cursor--;
                    canRemove = false;
                }
            };
        }

        @Override
        public boolean add(V v) {
            checkSealedForAdd();
            added.add(v);
            return true;
        }

        @Override
        public boolean remove(Object o) {
            checkSealedForRemove();
            @SuppressWarnings("unchecked")
            V v = (V) o;
            // first try to remove from the “added” list
            if (added.remove(v))
                return true;
            // then try to remove from the underlying map
            boolean removedFromMap = false;
            for (Map.Entry<?, V> e : map.entrySet()) {
                if (Objects.equals(e.getValue(), v)) {
                    // remove the entry via iterator of entrySet
                    map.entrySet().remove(e);
                    removedFromMap = true;
                    break;
                }
            }
            if (removedFromMap)
                removed.add(v);
            return removedFromMap;
        }

        @Override
        public void clear() {
            if (sealedSupplier.get())
                throw new IllegalStateException("Collection is sealed");
            added.clear();
            // make the view empty without touching the map
            for (V v : map.values()) removed.add(v);
        }

        @Override
        public Object[] toArray() {
            return currentView().toArray();
        }

        @Override
        public <T> T[] toArray(T[] a) {
            return currentView().toArray(a);
        }

        @Override
        public boolean addAll(Collection<? extends V> c) {
            checkSealedForAdd();
            return added.addAll(c);
        }

        @Override
        public boolean retainAll(Collection<?> c) {
            if (sealedSupplier.get())
                throw new IllegalStateException("Collection is sealed");
            boolean changed = false;
            // retain in added list
            changed |= added.retainAll(c);
            // compute which map values should stay
            for (V v : new ArrayList<>(map.values())) {
                if (!c.contains(v) && !removed.contains(v)) {
                    map.entrySet().removeIf(e -> Objects.equals(e.getValue(), v));
                    removed.add(v);
                    changed = true;
                }
            }
            return changed;
        }

        @Override
        public boolean removeAll(Collection<?> c) {
            if (sealedSupplier.get())
                throw new IllegalStateException("Collection is sealed");
            boolean changed = false;
            for (Object o : c) changed |= remove(o);
            return changed;
        }

        /* ----------------------------------------------------------------- */
        /*  List‑like behaviour – only the operations used by the tests are  */
        /*  implemented.                                                  */
        /* ----------------------------------------------------------------- */
        public V get(int index) {
            return currentView().get(index);
        }

        public V set(int index, V element) {
            // treat as a mutating operation
            checkSealedForAdd();
            List<V> view = currentView();
            V old = view.get(index);
            // if old was from added list, replace there
            int addedIdx = added.indexOf(old);
            if (addedIdx >= 0) {
                added.set(addedIdx, element);
            } else {
                // old came from map – we must not touch the map
                // so we record the replacement in the added list and hide the old value
                added.add(element);
                removed.add(old);
            }
            return old;
        }
    }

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

    /* --------------------------------------------------------------------- */
    private void checkSealed() {
        if (sealedSupplier.get())
            throw new IllegalStateException("Map is sealed");
    }

    @Test
    void valuesReflectAddedEntriesWhenUnsealed() {
        assertFalse(sealedSupplier.get(), "Map should start unsealed");
        Collection<Integer> values = sealableMap.values();
        // initial values present
        assertTrue(values.containsAll(List.of(1, 2, 3)));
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
        assertThrows(IllegalStateException.class, () -> values.add(99));
        assertThrows(IllegalStateException.class, () -> values.clear());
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

    /* --------------------------------------------------------------------- */
//     @Override
//     public int size() {
//         return navMap.size();
//     }

//     @Override
//     public boolean isEmpty() {
//         return navMap.isEmpty();
//     }

//     @Override
//     public boolean containsKey(Object k) {
//         return navMap.containsKey(k);
//     }

//     @Override
//     public boolean containsValue(Object v) {
//         return navMap.containsValue(v);
//     }

//     @Override
//     public V get(Object k) {
//         return navMap.get(k);
//     }

//     @Override
//     public Comparator<? super K> comparator() {
//         return navMap.comparator();
//     }

//     @Override
//     public K firstKey() {
//         return navMap.firstKey();
//     }

//     @Override
//     public K lastKey() {
//         return navMap.lastKey();
//     }

//     @Override
//     public Entry<K, V> lowerEntry(K key) {
//         return navMap.lowerEntry(key);
//     }

//     @Override
//     public K lowerKey(K key) {
//         return navMap.lowerKey(key);
//     }

//     @Override
//     public Entry<K, V> floorEntry(K key) {
//         return navMap.floorEntry(key);
//     }

//     @Override
//     public K floorKey(K key) {
//         return navMap.floorKey(key);
//     }

//     @Override
//     public Entry<K, V> ceilingEntry(K key) {
//         return navMap.ceilingEntry(key);
//     }

//     @Override
//     public K ceilingKey(K key) {
//         return navMap.ceilingKey(key);
//     }

//     @Override
//     public Entry<K, V> higherEntry(K key) {
//         return navMap.higherEntry(key);
//     }

//     @Override
//     public K higherKey(K key) {
//         return navMap.higherKey(key);
//     }

//     @Override
//     public Entry<K, V> firstEntry() {
//         return navMap.firstEntry();
//     }

//     @Override
//     public Entry<K, V> lastEntry() {
//         return navMap.lastEntry();
//     }

//     @Override
//     public Entry<K, V> pollFirstEntry() {
//         return navMap.pollFirstEntry();
//     }

//     @Override
//     public Entry<K, V> pollLastEntry() {
//         return navMap.pollLastEntry();
//     }

//     @Override
//     public NavigableMap<K, V> descendingMap() {
//         return navMap.descendingMap();
//     }

//     @Override
//     public NavigableSet<K> navigableKeySet() {
//         return navMap.navigableKeySet();
//     }

//     @Override
//     public NavigableSet<K> descendingKeySet() {
//         return navMap.descendingKeySet();
//     }

//     @Override
//     public NavigableMap<K, V> subMap(K fromKey, boolean fromInclusive, K toKey, boolean toInclusive) {
//         return navMap.subMap(fromKey, fromInclusive, toKey, toInclusive);
//     }

//     @Override
//     public NavigableMap<K, V> headMap(K toKey, boolean inclusive) {
//         return navMap.headMap(toKey, inclusive);
//     }

//     @Override
//     public NavigableMap<K, V> tailMap(K fromKey, boolean inclusive) {
//         return navMap.tailMap(fromKey, inclusive);
//     }

//     @Override
//     public SortedMap<K, V> subMap(K fromKey, K toKey) {
//         return navMap.subMap(fromKey, toKey);
//     }

//     @Override
//     public SortedMap<K, V> headMap(K toKey) {
//         return navMap.headMap(toKey);
//     }

//     @Override
//     public SortedMap<K, V> tailMap(K fromKey) {
//         return navMap.tailMap(fromKey);
//     }

//     @Override
//     public Set<K> keySet() {
//         return navMap.keySet();
//     }

//     @Override
//     public Collection<V> values() {
//         return new SealableValuesCollection<>(navMap, sealedSupplier);
//     }

//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         return navMap.entrySet();
//     }

//     @Override
//     public V put(K k, V v) {
//         checkSealed();
//         return navMap.put(k, v);
//     }

//     @Override
//     public V remove(Object k) {
//         checkSealed();
//         return navMap.remove(k);
//     }

//     @Override
//     public void putAll(Map<? extends K, ? extends V> m) {
//         checkSealed();
//         navMap.putAll(m);
//     }

    @Override
    public void clear() {
        checkSealed();
        navMap.clear();
    }
}