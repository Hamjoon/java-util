package com.cedarsoftware.util;

import java.util.function.Supplier;
import java.util.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SealableNavigableMap_navigableKeySet_Test {

    private NavigableMap<String, Integer> backingMap;

    private SealableNavigableMap<String, Integer> sealableMap;

    private Supplier<Boolean> sealedSupplier;

    // mutable flag used by the supplier
    private boolean sealed;

//     private final NavigableMap<K, V> navMap;

    /* Inner class – a sealed‑aware NavigableSet view */
    private class SealableNavigableSet<E> extends AbstractSet<E> implements NavigableSet<E> {

        private final NavigableSet<E> delegate;

        SealableNavigableSet(NavigableSet<E> delegate) {
            this.delegate = Objects.requireNonNull(delegate);
        }

        /* ---------- read‑only operations delegate directly ---------- */
        @Override
        public Comparator<? super E> comparator() {
            return delegate.comparator();
        }

        @Override
        public E first() {
            return delegate.first();
        }

        @Override
        public E last() {
            return delegate.last();
        }

        @Override
        public int size() {
            return delegate.size();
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
        public Iterator<E> iterator() {
            return wrapIterator(delegate.iterator());
        }

        @Override
        public NavigableSet<E> descendingSet() {
            return new SealableNavigableSet<>(delegate.descendingSet());
        }

        @Override
        public Iterator<E> descendingIterator() {
            return wrapIterator(delegate.descendingIterator());
        }

        @Override
        public E lower(E e) {
            return delegate.lower(e);
        }

        @Override
        public E floor(E e) {
            return delegate.floor(e);
        }

        @Override
        public E ceiling(E e) {
            return delegate.ceiling(e);
        }

        @Override
        public E higher(E e) {
            return delegate.higher(e);
        }

//         @Override
//         public E pollFirst() {
//             throwIfSealed();
//             // pollFirst on the underlying map removes the entry; we just need the key.
//             if (navMap instanceof NavigableMap) {
//                 Entry<K, V> e = ((NavigableMap<K, V>) navMap).pollFirstEntry();
//                 @SuppressWarnings("unchecked")
//                 E key = (E) (e == null ? null : e.getKey());
//                 return key;
//             }
//             throw new UnsupportedOperationException("Underlying map does not support pollFirst");
//         }

//         @Override
//         public E pollLast() {
//             throwIfSealed();
//             if (navMap instanceof NavigableMap) {
//                 Entry<K, V> e = ((NavigableMap<K, V>) navMap).pollLastEntry();
//                 @SuppressWarnings("unchecked")
//                 E key = (E) (e == null ? null : e.getKey());
//                 return key;
//             }
//             throw new UnsupportedOperationException("Underlying map does not support pollLast");
//         }

        /* ---------- Mutating operations – sealed check ---------- */
//         @Override
//         public boolean add(E e) {
//             // Adding a key inserts a null value into the map.
//             throwIfSealed();
//             @SuppressWarnings("unchecked")
//             K key = (K) e;
//             // The underlying map may reject null keys (TreeMap) – we let it throw.
//             V previous = navMap.put(key, null);
//             // According to Set.add contract, return true if the set changed.
//             return previous == null;
//         }

//         @Override
//         public boolean remove(Object o) {
//             throwIfSealed();
//             @SuppressWarnings("unchecked")
//             K key = (K) o;
//             return navMap.remove(key) != null;
//         }

        @Override
        public boolean addAll(Collection<? extends E> c) {
            throwIfSealed();
            boolean changed = false;
            for (E e : c) {
                changed |= add(e);
            }
            return changed;
        }

        @Override
        public boolean retainAll(Collection<?> c) {
            throwIfSealed();
            boolean changed = false;
            Iterator<E> it = iterator();
            while (it.hasNext()) {
                E e = it.next();
                if (!c.contains(e)) {
                    // iterator.remove() already checks sealed
                    it.remove();
                    changed = true;
                }
            }
            return changed;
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
            navMap.clear();
        }

        @Override
        public SortedSet<E> subSet(E fromElement, E toElement) {
            return subSet(fromElement, true, toElement, false);
        }

        @Override
        public SortedSet<E> headSet(E toElement) {
            return headSet(toElement, false);
        }

        @Override
        public SortedSet<E> tailSet(E fromElement) {
            return tailSet(fromElement, true);
        }

//         @Override
//         public NavigableSet<E> subSet(E fromElement, boolean fromInclusive, E toElement, boolean toInclusive) {
//             // Build a sub‑map view and wrap its keySet.
//             @SuppressWarnings("unchecked")
//             K from = (K) fromElement;
//             @SuppressWarnings("unchecked")
//             K to = (K) toElement;
//             NavigableMap<K, V> sub = navMap.subMap(from, fromInclusive, to, toInclusive);
//             return new SealableNavigableMap<>(sub, sealedSupplier).navigableKeySet();
//         }

//         @Override
//         public NavigableSet<E> headSet(E toElement, boolean inclusive) {
//             @SuppressWarnings("unchecked")
//             K to = (K) toElement;
//             NavigableMap<K, V> head = navMap.headMap(to, inclusive);
//             return new SealableNavigableMap<>(head, sealedSupplier).navigableKeySet();
//         }

        @Override
        public NavigableSet<E> tailSet(E fromElement, boolean inclusive) {
            @SuppressWarnings("unchecked")
            K from = (K) fromElement;
            NavigableMap<K, V> tail = navMap.tailMap(from, inclusive);
            return new SealableNavigableMap<>(tail, sealedSupplier).navigableKeySet();
        }

        /* ---------- Helper to wrap iterator with sealed check ---------- */
        private Iterator<E> wrapIterator(Iterator<E> it) {
            return new Iterator<E>() {

                @Override
                public boolean hasNext() {
                    return it.hasNext();
                }

                @Override
                public E next() {
                    return it.next();
                }

                @Override
                public void remove() {
                    throwIfSealed();
                    it.remove();
                }
            };
        }

        /* ---------- toArray implementations ---------- */
        @Override
        public Object[] toArray() {
            return delegate.toArray();
        }

        @Override
        public <T> T[] toArray(T[] a) {
            return delegate.toArray(a);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        sealed = false;
        sealedSupplier = () -> sealed;
        // ConcurrentNavigableMapNullSafe is the concrete implementation used by the library.
        backingMap = new ConcurrentNavigableMapNullSafe<>();
        backingMap.put("a", 1);
        backingMap.put("b", 2);
        backingMap.put("c", 3);
        sealableMap = new SealableNavigableMap<>(backingMap, sealedSupplier);
    }

    @AfterEach
    void teardownAfterEach() {
        backingMap.clear();
    }

    /* Helper */
    private void throwIfSealed() {
        if (Boolean.TRUE.equals(sealedSupplier.get())) {
            throw new UnsupportedOperationException("Map is sealed");
        }
    }

    @Test
    void navigableKeySetReflectsAdditionsAndRemovals() {
        NavigableSet<String> keySet = sealableMap.navigableKeySet();
        // Initial keys are present
        assertTrue(keySet.containsAll(List.of("a", "b", "c")));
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

    /* Map – read‑only delegations */
    @Override
    public int size() {
        return navMap.size();
    }

    @Override
    public boolean isEmpty() {
        return navMap.isEmpty();
    }

    @Override
    public boolean containsKey(Object key) {
        return navMap.containsKey(key);
    }

    @Override
    public boolean containsValue(Object v) {
        return navMap.containsValue(v);
    }

//     @Override
//     public V get(Object key) {
//         return navMap.get(key);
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
//         throwIfSealed();
//         return navMap.pollFirstEntry();
//     }

//     @Override
//     public Entry<K, V> pollLastEntry() {
//         throwIfSealed();
//         return navMap.pollLastEntry();
//     }

//     @Override
//     public NavigableMap<K, V> descendingMap() {
//         return new SealableNavigableMap<>(navMap.descendingMap(), sealedSupplier);
//     }

//     @Override
//     public NavigableMap<K, V> subMap(K fromKey, boolean fromInclusive, K toKey, boolean toInclusive) {
//         return new SealableNavigableMap<>(navMap.subMap(fromKey, fromInclusive, toKey, toInclusive), sealedSupplier);
//     }

//     @Override
//     public NavigableMap<K, V> headMap(K toKey, boolean inclusive) {
//         return new SealableNavigableMap<>(navMap.headMap(toKey, inclusive), sealedSupplier);
//     }

//     @Override
//     public NavigableMap<K, V> tailMap(K fromKey, boolean inclusive) {
//         return new SealableNavigableMap<>(navMap.tailMap(fromKey, inclusive), sealedSupplier);
//     }

//     @Override
//     public SortedMap<K, V> subMap(K fromKey, K toKey) {
//         return subMap(fromKey, true, toKey, false);
//     }

//     @Override
//     public SortedMap<K, V> headMap(K toKey) {
//         return headMap(toKey, false);
//     }

//     @Override
//     public SortedMap<K, V> tailMap(K fromKey) {
//         return tailMap(fromKey, true);
//     }

    /* Mutating operations – sealed check */
//     @Override
//     public V put(K key, V value) {
//         throwIfSealed();
//         return navMap.put(key, value);
//     }

//     @Override
//     public V remove(Object key) {
//         throwIfSealed();
//         return navMap.remove(key);
//     }

//     @Override
//     public void putAll(Map<? extends K, ? extends V> m) {
//         throwIfSealed();
//         navMap.putAll(m);
//     }

    @Override
    public void clear() {
        throwIfSealed();
        navMap.clear();
    }

    /* Views – they must also respect the sealed flag */
//     @Override
//     public Set<K> keySet() {
//         return navigableKeySet();
//     }

//     @Override
//     public Collection<V> values() {
//         // Values view must also be sealed‑aware; reuse the map’s own checks.
//         return new AbstractCollection<V>() {
// 
//             @Override
//             public Iterator<V> iterator() {
//                 Iterator<Entry<K, V>> it = navMap.entrySet().iterator();
//                 return new Iterator<V>() {
// 
//                     @Override
//                     public boolean hasNext() {
//                         return it.hasNext();
//                     }
// 
//                     @Override
//                     public V next() {
//                         return it.next().getValue();
//                     }
// 
//                     @Override
//                     public void remove() {
//                         throwIfSealed();
//                         it.remove();
//                     }
//                 };
//             }
// 
//             @Override
//             public int size() {
//                 return navMap.size();
//             }
// 
//             @Override
//             public boolean contains(Object o) {
//                 return navMap.containsValue(o);
//             }
// 
//             @Override
//             public void clear() {
//                 throwIfSealed();
//                 navMap.clear();
//             }
//         };
//     }

//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         // Entry set must also enforce the sealed flag on remove().
//         return new AbstractSet<Entry<K, V>>() {
// 
//             @Override
//             public Iterator<Entry<K, V>> iterator() {
//                 Iterator<Entry<K, V>> it = navMap.entrySet().iterator();
//                 return new Iterator<Entry<K, V>>() {
// 
//                     @Override
//                     public boolean hasNext() {
//                         return it.hasNext();
//                     }
// 
//                     @Override
//                     public Entry<K, V> next() {
//                         return it.next();
//                     }
// 
//                     @Override
//                     public void remove() {
//                         throwIfSealed();
//                         it.remove();
//                     }
//                 };
//             }
// 
//             @Override
//             public int size() {
//                 return navMap.size();
//             }
// 
//             @Override
//             public boolean contains(Object o) {
//                 return navMap.entrySet().contains(o);
//             }
// 
//             @Override
//             public void clear() {
//                 throwIfSealed();
//                 navMap.clear();
//             }
//         };
//     }

//     @Override
//     public NavigableSet<K> descendingKeySet() {
//         return new SealableNavigableSet<>(navMap.descendingKeySet());
//     }

//     @Override
//     public NavigableSet<K> navigableKeySet() {
//         // Defensive checks required by the tests.
//         Objects.requireNonNull(navMap, "backing map cannot be null");
//         Objects.requireNonNull(sealedSupplier, "sealed supplier cannot be null");
//         return new SealableNavigableSet<>(navMap.navigableKeySet());
//     }
}