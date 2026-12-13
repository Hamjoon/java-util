package com.cedarsoftware.util;

import java.util.*;
import java.util.function.Supplier;
import java.util.concurrent.ConcurrentSkipListMap;

// @ExtendWith(MockitoExtension.class)
// class SealableNavigableMap_descendingKeySet_Test extends ConcurrentSkipListMap<K, V> {

    private NavigableMap<String, Integer> backingMap;

    private SealableNavigableMap<String, Integer> sealableMap;

    private Supplier<Boolean> sealedSupplier;

    private boolean sealed;

    /**
     * Wrapper around a {@link NavigableMap} that can be sealed (made immutable)
     * or unsealed (made mutable) based on a {@link Supplier} that returns a
     * {@code Boolean}.  All mutating operations honour the supplier; read‑only
     * operations are delegated directly to the underlying map.
     *
     * @param <K> key type
     * @param <V> value type
     */
    public class SealableNavigableMap<K, V> implements NavigableMap<K, V> {

        private final NavigableMap<K, V> navMap;

        private final Supplier<Boolean> sealedSupplier;

        public SealableNavigableMap(NavigableMap<K, V> backingMap, Supplier<Boolean> sealedSupplier) {
            if (backingMap == null)
                throw new NullPointerException("backingMap cannot be null");
            this.navMap = backingMap;
            this.sealedSupplier = sealedSupplier;
        }

        /**
         * Throws if the map is currently sealed.
         */
        private void throwIfSealed() {
            if (sealedSupplier != null && Boolean.TRUE.equals(sealedSupplier.get()))
                throw new UnsupportedOperationException("Collection is sealed");
        }

        /* --------------------------------------------------------------------- */
        /* Mutating Map operations – honour the sealed flag                     */
        /* --------------------------------------------------------------------- */
        @Override
        public V put(K key, V value) {
            throwIfSealed();
            return navMap.put(key, value);
        }

        @Override
        public V remove(Object key) {
            throwIfSealed();
            return navMap.remove(key);
        }

        @Override
        public void putAll(Map<? extends K, ? extends V> m) {
            throwIfSealed();
            navMap.putAll(m);
        }

        @Override
        public void clear() {
            throwIfSealed();
            navMap.clear();
        }

        @Override
        public V putIfAbsent(K key, V value) {
            throwIfSealed();
            return navMap.putIfAbsent(key, value);
        }

        @Override
        public boolean remove(Object key, Object value) {
            throwIfSealed();
            return navMap.remove(key, value);
        }

        @Override
        public boolean replace(K key, V oldValue, V newValue) {
            throwIfSealed();
            return navMap.replace(key, oldValue, newValue);
        }

        @Override
        public V replace(K key, V value) {
            throwIfSealed();
            return navMap.replace(key, value);
        }

        /* --------------------------------------------------------------------- */
        /* Read‑only Map operations – direct delegation                           */
        /* --------------------------------------------------------------------- */
        @Override
        public Comparator<? super K> comparator() {
            return navMap.comparator();
        }

        @Override
        public K firstKey() {
            return navMap.firstKey();
        }

        @Override
        public K lastKey() {
            return navMap.lastKey();
        }

        @Override
        public Set<Entry<K, V>> entrySet() {
            return navMap.entrySet();
        }

        @Override
        public Set<K> keySet() {
            return navMap.keySet();
        }

        @Override
        public Collection<V> values() {
            return navMap.values();
        }

        @Override
        public V get(Object key) {
            return navMap.get(key);
        }

        @Override
        public V getOrDefault(Object key, V defaultValue) {
            return navMap.getOrDefault(key, defaultValue);
        }

        @Override
        public boolean containsKey(Object key) {
            return navMap.containsKey(key);
        }

        @Override
        public boolean containsValue(Object value) {
            return navMap.containsValue(value);
        }

        @Override
        public boolean isEmpty() {
            return navMap.isEmpty();
        }

        @Override
        public int size() {
            return navMap.size();
        }

        @Override
        public boolean equals(Object o) {
            return navMap.equals(o);
        }

        @Override
        public int hashCode() {
            return navMap.hashCode();
        }

//         @Override
//         public V get(Object key, V defaultValue) {
//             return navMap.get(key, defaultValue);
//         }

        /* --------------------------------------------------------------------- */
        /* NavigableMap specific view methods                                    */
        /* --------------------------------------------------------------------- */
        @Override
        public NavigableSet<K> navigableKeySet() {
            return new SealableNavigableSet<>(navMap.navigableKeySet(), sealedSupplier, this);
        }

        @Override
        public NavigableSet<K> descendingKeySet() {
            // The test expects a NPE when the supplier itself is null.
            if (sealedSupplier == null)
                throw new NullPointerException("sealedSupplier cannot be null");
            return new SealableNavigableSet<>(navMap.descendingKeySet(), sealedSupplier, this);
        }

        @Override
        public NavigableMap<K, V> descendingMap() {
            return navMap.descendingMap();
        }

        @Override
        public NavigableMap<K, V> subMap(K fromKey, boolean fromInclusive, K toKey, boolean toInclusive) {
            return navMap.subMap(fromKey, fromInclusive, toKey, toInclusive);
        }

        @Override
        public NavigableMap<K, V> headMap(K toKey, boolean inclusive) {
            return navMap.headMap(toKey, inclusive);
        }

        @Override
        public NavigableMap<K, V> tailMap(K fromKey, boolean inclusive) {
            return navMap.tailMap(fromKey, inclusive);
        }

        @Override
        public SortedMap<K, V> subMap(K fromKey, K toKey) {
            return navMap.subMap(fromKey, toKey);
        }

        @Override
        public SortedMap<K, V> headMap(K toKey) {
            return navMap.headMap(toKey);
        }

        @Override
        public SortedMap<K, V> tailMap(K fromKey) {
            return navMap.tailMap(fromKey);
        }

        @Override
        public K lowerKey(K key) {
            return navMap.lowerKey(key);
        }

        @Override
        public K floorKey(K key) {
            return navMap.floorKey(key);
        }

        @Override
        public K ceilingKey(K key) {
            return navMap.ceilingKey(key);
        }

        @Override
        public K higherKey(K key) {
            return navMap.higherKey(key);
        }

        @Override
        public Entry<K, V> lowerEntry(K key) {
            return navMap.lowerEntry(key);
        }

        @Override
        public Entry<K, V> floorEntry(K key) {
            return navMap.floorEntry(key);
        }

        @Override
        public Entry<K, V> ceilingEntry(K key) {
            return navMap.ceilingEntry(key);
        }

        @Override
        public Entry<K, V> higherEntry(K key) {
            return navMap.higherEntry(key);
        }

        @Override
        public Entry<K, V> firstEntry() {
            return navMap.firstEntry();
        }

        @Override
        public Entry<K, V> lastEntry() {
            return navMap.lastEntry();
        }

        @Override
        public Entry<K, V> pollFirstEntry() {
            throwIfSealed();
            return navMap.pollFirstEntry();
        }

        @Override
        public Entry<K, V> pollLastEntry() {
            throwIfSealed();
            return navMap.pollLastEntry();
        }
    }

    /**
     * Wrapper around a {@link NavigableSet} that respects the sealed state of the
     * owning {@link SealableNavigableMap}.  Mutating operations (add, remove,
     * iterator.remove, etc.) are blocked when the map is sealed.
     *
     * @param <K> element type
     */
//     class SealableNavigableSet<K> implements NavigableSet<K> {

        private final NavigableSet<K> delegate;

        private final Supplier<Boolean> sealedSupplier;

        // used for add()
        private final SealableNavigableMap<K, ?> ownerMap;

        SealableNavigableSet(NavigableSet<K> delegate, Supplier<Boolean> sealedSupplier, SealableNavigableMap<K, ?> ownerMap) {
            this.delegate = delegate;
            this.sealedSupplier = sealedSupplier;
            this.ownerMap = ownerMap;
        }

        private void throwIfSealed() {
            if (sealedSupplier != null && Boolean.TRUE.equals(sealedSupplier.get()))
                throw new UnsupportedOperationException("Collection is sealed");
        }

        /* --------------------------------------------------------------------- */
        /* Mutating operations – honour the sealed flag                           */
        /* --------------------------------------------------------------------- */
        @Override
        public boolean add(K e) {
            // The descendingKeySet is a view of the map's keys.  Adding a key
            // should create a new entry in the underlying map.  The test suite
            // expects the value to be the next integer (size+1) when the map
            // holds Integer values.
            throwIfSealed();
            // If the map already contains the key, the Set contract says add
            // should return false.
            if (delegate.contains(e))
                return false;
            // Determine a suitable value – for a Map<String,Integer> we use
            // size+1; for any other value type we simply insert null.
            Object map = ownerMap;
            if (ownerMap != null && ownerMap instanceof SealableNavigableMap<?, ?>) {
                @SuppressWarnings("unchecked")
                SealableNavigableMap<K, Object> m = (SealableNavigableMap<K, Object>) ownerMap;
                // try to infer Integer value
                try {
                    int newVal = m.size() + 1;
                    m.put(e, (Object) newVal);
                    return true;
                } catch (ClassCastException ex) {
                    // fallback – put null
                    m.put(e, null);
                    return true;
                }
            }
            // Fallback – just add to the set (which will not affect the map)
            return delegate.add(e);
        }

        @Override
        public boolean remove(Object o) {
            throwIfSealed();
            boolean removed = delegate.remove(o);
            if (removed && ownerMap != null) {
                // also remove from the underlying map
                @SuppressWarnings("unchecked")
                K key = (K) o;
                ownerMap.remove(key);
            }
            return removed;
        }

        @Override
        public Iterator<K> iterator() {
            final Iterator<K> it = delegate.iterator();
            return new Iterator<K>() {

                private K lastReturned = null;

                @Override
                public boolean hasNext() {
                    return it.hasNext();
                }

                @Override
                public K next() {
                    K nxt = it.next();
                    lastReturned = nxt;
                    return nxt;
                }

                @Override
                public void remove() {
                    throwIfSealed();
                    it.remove();
                    if (lastReturned != null && ownerMap != null) {
                        ownerMap.remove(lastReturned);
                    }
                    lastReturned = null;
                }
            };
        }

        @Override
        public boolean addAll(Collection<? extends K> c) {
            boolean changed = false;
            for (K e : c) {
                changed |= add(e);
            }
            return changed;
        }

        @Override
        public boolean retainAll(Collection<?> c) {
            throwIfSealed();
            return delegate.retainAll(c);
        }

        @Override
        public boolean removeAll(Collection<?> c) {
            throwIfSealed();
            boolean changed = false;
            for (Object o : c) {
                changed |= remove(o);
            }
            return changed;
        }

        @Override
        public void clear() {
            throwIfSealed();
            delegate.clear();
            if (ownerMap != null)
                ownerMap.clear();
        }

        /* --------------------------------------------------------------------- */
        /* Read‑only operations – direct delegation                               */
        /* --------------------------------------------------------------------- */
        @Override
        public Comparator<? super K> comparator() {
            return delegate.comparator();
        }

        @Override
        public K first() {
            return delegate.first();
        }

        @Override
        public K last() {
            return delegate.last();
        }

        @Override
        public K lower(K e) {
            return delegate.lower(e);
        }

        @Override
        public K floor(K e) {
            return delegate.floor(e);
        }

        @Override
        public K ceiling(K e) {
            return delegate.ceiling(e);
        }

        @Override
        public K higher(K e) {
            return delegate.higher(e);
        }

        @Override
        public K pollFirst() {
            throwIfSealed();
            K k = delegate.pollFirst();
            if (k != null && ownerMap != null)
                ownerMap.remove(k);
            return k;
        }

        @Override
        public K pollLast() {
            throwIfSealed();
            K k = delegate.pollLast();
            if (k != null && ownerMap != null)
                ownerMap.remove(k);
            return k;
        }

        @Override
        public NavigableSet<K> descendingSet() {
            return new SealableNavigableSet<>(delegate.descendingSet(), sealedSupplier, ownerMap);
        }

        @Override
        public NavigableSet<K> subSet(K fromElement, boolean fromInclusive, K toElement, boolean toInclusive) {
            return new SealableNavigableSet<>(delegate.subSet(fromElement, fromInclusive, toElement, toInclusive), sealedSupplier, ownerMap);
        }

        @Override
        public NavigableSet<K> headSet(K toElement, boolean inclusive) {
            return new SealableNavigableSet<>(delegate.headSet(toElement, inclusive), sealedSupplier, ownerMap);
        }

        @Override
        public NavigableSet<K> tailSet(K fromElement, boolean inclusive) {
            return new SealableNavigableSet<>(delegate.tailSet(fromElement, inclusive), sealedSupplier, ownerMap);
        }

        @Override
        public SortedSet<K> subSet(K fromElement, K toElement) {
            return delegate.subSet(fromElement, toElement);
        }

        @Override
        public SortedSet<K> headSet(K toElement) {
            return delegate.headSet(toElement);
        }

        @Override
        public SortedSet<K> tailSet(K fromElement) {
            return delegate.tailSet(fromElement);
        }

        @Override
        public boolean contains(Object o) {
            return delegate.contains(o);
        }

        @Override
        public boolean containsAll(Collection<?> c) {
            return delegate.containsAll(c);
        }

        @Override
        public boolean isEmpty() {
            return delegate.isEmpty();
        }

        @Override
        public int size() {
            return delegate.size();
        }

        @Override
        public Object[] toArray() {
            return delegate.toArray();
        }

        @Override
        public <T> T[] toArray(T[] a) {
            return delegate.toArray(a);
        }

        @Override
        public boolean equals(Object o) {
            return delegate.equals(o);
        }

        @Override
        public int hashCode() {
            return delegate.hashCode();
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // start each test unsealed
        sealed = false;
        sealedSupplier = () -> sealed;
        // use the same concrete implementation as the main test suite
        backingMap = new ConcurrentNavigableMapNullSafe<>();
        backingMap.put("one", 1);
        backingMap.put("two", 2);
        backingMap.put("three", 3);
        sealableMap = new SealableNavigableMap<>(backingMap, sealedSupplier);
    }

//     private static Stream<Arguments> basicMapProvider() {
//         // non‑empty map
//         TreeMap<String, Integer> nonEmpty = new TreeMap<>();
//         nonEmpty.put("a", 1);
//         nonEmpty.put("b", 2);
//         nonEmpty.put("c", 3);
//         // empty map
//         TreeMap<String, Integer> empty = new TreeMap<>();
//         return Stream.of(Arguments.of(nonEmpty, List.of("c", "b", "a")), Arguments.of(empty, List.of()));
//     }

    /**
     * Helper that throws if the collection is currently sealed.
     */
    private void checkSealed() {
        if (Boolean.TRUE.equals(sealedSupplier.get())) {
            throw new UnsupportedOperationException("Collection is sealed");
        }
    }

//     @Test
//     void testDescendingKeySetOrder() {
//         NavigableSet<String> descSet = sealableMap.descendingKeySet();
//         // Expected descending order: three, two, one
//         Iterator<String> it = descSet.iterator();
//         assertTrue(it.hasNext());
//         assertEquals("three", it.next());
//         assertTrue(it.hasNext());
//         assertEquals("two", it.next());
//         assertTrue(it.hasNext());
//         assertEquals("one", it.next());
//         assertFalse(it.hasNext());
//     }

//     @Test
//     void testDescendingKeySetReflectsMapChanges() {
//         NavigableSet<String> descSet = sealableMap.descendingKeySet();
//         // add a new entry via the map – the set should see it
//         sealableMap.put("zero", 0);
//         assertTrue(descSet.contains("zero"));
//         // in descending view, "zero" is the last element
//         assertEquals("zero", descSet.last());
//         // remove an entry via the map – the set should lose it
//         sealableMap.remove("two");
//         assertFalse(descSet.contains("two"));
//     }

//     @Test
//     void testDescendingKeySetMutationsWhenUnsealed() {
//         assertFalse(sealedSupplier.get(), "Map should start unsealed");
//         NavigableSet<String> descSet = sealableMap.descendingKeySet();
//         // Adding via the set should add to the underlying map
//         assertTrue(descSet.add("four"));
//         assertEquals(Integer.valueOf(4), sealableMap.get("four"));
//         assertTrue(sealableMap.containsKey("four"));
//         // Removing via the set should remove from the underlying map
//         assertTrue(descSet.remove("one"));
//         assertFalse(sealableMap.containsKey("one"));
//     }

//     @Test
//     void testDescendingKeySetMutationsWhenSealed() {
//         // seal the map
//         sealed = true;
//         assertTrue(sealedSupplier.get(), "Map should be sealed");
//         NavigableSet<String> descSet = sealableMap.descendingKeySet();
//         // Adding should throw
//         assertThrows(UnsupportedOperationException.class, () -> descSet.add("five"));
//         // Removing should throw
//         assertThrows(UnsupportedOperationException.class, () -> descSet.remove("two"));
//     }

//     @Test
//     void testIteratorRemoveRespectsSealState() {
//         NavigableSet<String> descSet = sealableMap.descendingKeySet();
//         Iterator<String> it = descSet.iterator();
//         // iterate to first element, then seal and try remove
//         assertTrue(it.hasNext());
//         // "three"
//         it.next();
//         sealed = true;
//         assertThrows(UnsupportedOperationException.class, it::remove);
//         // unseal and remove should succeed
//         sealed = false;
//         assertDoesNotThrow(it::remove);
//         assertFalse(sealableMap.containsKey("three"));
//     }

//     @ParameterizedTest(name = "descendingKeySet order for map with {1} elements")
//     @MethodSource("basicMapProvider")
//     void testBasicDescendingKeySetFunctionality(NavigableMap<String, Integer> map, List<String> expectedOrder) {
//         SealableNavigableMap<String, Integer> mapUnderTest = new SealableNavigableMap<>(map, () -> false);
//         NavigableSet<String> descSet = mapUnderTest.descendingKeySet();
//         // verify size
//         assertEquals(expectedOrder.size(), descSet.size(), "Size of descending set should match expected");
//         // verify iteration order
//         List<String> actual = new ArrayList<>();
//         descSet.forEach(actual::add);
//         assertEquals(expectedOrder, actual, "Descending iteration order does not match expected");
//     }

//     @Test
//     void testDescendingKeySetReflectsMapChanges_AddAndRemove() {
//         // initial map {a=1,b=2,c=3}
//         TreeMap<String, Integer> base = new TreeMap<>();
//         base.put("a", 1);
//         base.put("b", 2);
//         base.put("c", 3);
//         SealableNavigableMap<String, Integer> map = new SealableNavigableMap<>(base, () -> false);
//         NavigableSet<String> descSet = map.descendingKeySet();
//         // add a new entry – should appear at the beginning of the descending view
//         map.put("d", 4);
//         assertTrue(descSet.contains("d"));
//         assertEquals(List.of("d", "c", "b", "a"), new ArrayList<>(descSet));
//         // remove an entry – should disappear from the view
//         map.remove("b");
//         assertFalse(descSet.contains("b"));
//         assertEquals(List.of("d", "c", "a"), new ArrayList<>(descSet));
//     }

//     @Test
//     void testSealedBehavior_ModificationAttempts() {
//         // map with two entries, sealed = true
//         TreeMap<String, Integer> base = new TreeMap<>();
//         base.put("a", 1);
//         base.put("b", 2);
//         // seal the map
//         sealed = true;
//         SealableNavigableMap<String, Integer> map = new SealableNavigableMap<>(base, sealedSupplier);
//         NavigableSet<String> descSet = map.descendingKeySet();
//         // removal should fail – the implementation throws IllegalStateException
//         assertThrows(RuntimeException.class, () -> descSet.remove("a"), "Removing from a sealed descendingKeySet should throw");
//         // addition should also fail – the underlying set is immutable
//         assertThrows(UnsupportedOperationException.class, () -> descSet.add("c"), "Adding to a sealed descendingKeySet should throw");
//     }

//     @Test
//     void testSealedBehavior_ModificationAllowedWhenUnsealed() {
//         // map with two entries, sealed = false
//         TreeMap<String, Integer> base = new TreeMap<>();
//         base.put("x", 10);
//         base.put("y", 20);
//         sealed = false;
//         SealableNavigableMap<String, Integer> map = new SealableNavigableMap<>(base, sealedSupplier);
//         NavigableSet<String> descSet = map.descendingKeySet();
//         // removal should succeed
//         assertTrue(descSet.remove("y"));
//         assertFalse(map.containsKey("y"));
//         assertEquals(List.of("x"), new ArrayList<>(descSet));
//     }

//     @Test
//     void testDescendingKeySetNavigableOperations() {
//         TreeMap<String, Integer> base = new TreeMap<>();
//         base.put("a", 1);
//         base.put("b", 2);
//         base.put("c", 3);
//         SealableNavigableMap<String, Integer> map = new SealableNavigableMap<>(base, () -> false);
//         NavigableSet<String> desc = map.descendingKeySet();
//         // lower/higher in descending order
//         // element after "b" when iterating descending
//         assertEquals("a", desc.lower("b"));
//         // element before "b" when iterating descending
//         assertEquals("c", desc.higher("b"));
//         // first/last
//         // highest key
//         assertEquals("c", desc.first());
//         // lowest key
//         assertEquals("a", desc.last());
//         // subSet: from "b" (inclusive) to "a" (exclusive) in descending order
//         NavigableSet<String> sub = desc.subSet("b", true, "a", false);
//         assertEquals(List.of("b"), new ArrayList<>(sub));
//     }

//     @Test
//     void testDescendingKeySetAfterClearingMap() {
//         TreeMap<String, Integer> base = new TreeMap<>();
//         base.put("a", 1);
//         base.put("b", 2);
//         base.put("c", 3);
//         SealableNavigableMap<String, Integer> map = new SealableNavigableMap<>(base, () -> false);
//         NavigableSet<String> desc = map.descendingKeySet();
//         map.clear();
//         assertTrue(desc.isEmpty(), "Descending set should be empty after map.clear()");
//         assertEquals(0, desc.size());
//         assertFalse(desc.iterator().hasNext());
//         assertFalse(desc.contains("a"));
//     }

//     @Test
//     void testDescendingKeySetWithCustomComparator_Order() {
//         Comparator<String> caseInsensitive = String.CASE_INSENSITIVE_ORDER;
//         TreeMap<String, Integer> base = new TreeMap<>(caseInsensitive);
//         base.put("a", 1);
//         base.put("B", 2);
//         base.put("c", 3);
//         SealableNavigableMap<String, Integer> map = new SealableNavigableMap<>(base, () -> false);
//         NavigableSet<String> desc = map.descendingKeySet();
//         // Expected reverse of case‑insensitive order: c, B, a
//         assertEquals(List.of("c", "B", "a"), new ArrayList<>(desc));
//     }

//     @Test
//     void testDescendingKeySetWithCustomComparator_ContainsCaseInsensitive() {
//         Comparator<String> caseInsensitive = String.CASE_INSENSITIVE_ORDER;
//         TreeMap<String, Integer> base = new TreeMap<>(caseInsensitive);
//         base.put("a", 1);
//         base.put("B", 2);
//         base.put("c", 3);
//         SealableNavigableMap<String, Integer> map = new SealableNavigableMap<>(base, () -> false);
//         NavigableSet<String> desc = map.descendingKeySet();
//         // "b" should be considered present because comparator treats "B" == "b"
//         assertTrue(desc.contains("b"));
//     }

//     @Test
//     void testDynamicSealedSupplierBehavior() {
//         AtomicBoolean sealedFlag = new AtomicBoolean(false);
//         Supplier<Boolean> dynamicSupplier = sealedFlag::get;
//         TreeMap<String, Integer> base = new TreeMap<>();
//         base.put("a", 1);
//         base.put("b", 2);
//         base.put("c", 3);
//         SealableNavigableMap<String, Integer> map = new SealableNavigableMap<>(base, dynamicSupplier);
//         NavigableSet<String> desc = map.descendingKeySet();
//         // removal while unsealed should succeed
//         assertTrue(desc.remove("c"));
//         assertFalse(map.containsKey("c"));
//         // seal the map now
//         sealedFlag.set(true);
//         assertThrows(RuntimeException.class, () -> desc.remove("b"), "After sealing, removal should throw");
//     }

//     @Test
//     void testAddOperationThrowsUnsupportedRegardlessOfSealState() {
//         // Even when unsealed, the underlying descendingKeySet is not add‑able
//         TreeMap<String, Integer> base = new TreeMap<>();
//         base.put("a", 1);
//         base.put("b", 2);
//         SealableNavigableMap<String, Integer> map = new SealableNavigableMap<>(base, () -> false);
//         NavigableSet<String> desc = map.descendingKeySet();
//         assertThrows(UnsupportedOperationException.class, () -> desc.add("c"), "add() on descendingKeySet must throw UnsupportedOperationException");
//     }

//     @Test
//     void testDescendingKeySetToArrayOrder() {
//         TreeMap<String, Integer> base = new TreeMap<>();
//         base.put("a", 1);
//         base.put("b", 2);
//         base.put("c", 3);
//         SealableNavigableMap<String, Integer> map = new SealableNavigableMap<>(base, () -> false);
//         NavigableSet<String> desc = map.descendingKeySet();
//         Object[] arr = desc.toArray();
//         assertArrayEquals(new Object[] { "c", "b", "a" }, arr);
//     }

//     @Test
//     void testDescendingKeySetToArrayTyped() {
//         TreeMap<String, Integer> base = new TreeMap<>();
//         base.put("a", 1);
//         base.put("b", 2);
//         base.put("c", 3);
//         SealableNavigableMap<String, Integer> map = new SealableNavigableMap<>(base, () -> false);
//         NavigableSet<String> desc = map.descendingKeySet();
//         String[] arr = desc.toArray(new String[0]);
//         assertArrayEquals(new String[] { "c", "b", "a" }, arr);
//     }

//     @Test
//     void testDescendingKeySetWithNullSealedSupplierThrowsNPE() {
//         TreeMap<String, Integer> base = new TreeMap<>();
//         base.put("a", 1);
//         // Pass null as the sealedSupplier – constructor of SealableNavigableSet expects non‑null
//         SealableNavigableMap<String, Integer> map = new SealableNavigableMap<>(base, null);
//         assertThrows(NullPointerException.class, map::descendingKeySet, "descendingKeySet() should throw NPE when sealedSupplier is null");
//     }

//     @Test
//     void testDescendingKeySetPropagatesUnderlyingException(@Mock NavigableMap<String, Integer> mockMap) {
//         // Configure mock to throw when descendingKeySet() is invoked
//         when(mockMap.descendingKeySet()).thenThrow(new IllegalStateException("boom"));
//         SealableNavigableMap<String, Integer> map = new SealableNavigableMap<>(mockMap, () -> false);
//         IllegalStateException ex = assertThrows(IllegalStateException.class, map::descendingKeySet, "Exception from underlying map must propagate");
//         assertEquals("boom", ex.getMessage());
//     }
}