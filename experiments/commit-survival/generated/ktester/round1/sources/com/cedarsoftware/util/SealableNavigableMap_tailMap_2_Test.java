package com.cedarsoftware.util;

import java.util.function.Supplier;
import java.util.*;

// @ExtendWith(MockitoExtension.class)
// class SealableNavigableMap_tailMap_2_Test implements NavigableMap<K, V> {

    private NavigableMap<String, Integer> baseMap;

    private SealableNavigableMap<String, Integer> sealableMap;

    private Supplier<Boolean> sealedSupplier;

    private boolean sealed;

//     private final NavigableMap<K, V> navMap;

    /* --------------------------------------------------------------------- */
    private static class SealableNavigableSet<E> extends AbstractSet<E> implements NavigableSet<E> {

        private final NavigableSet<E> delegate;

        private final Supplier<Boolean> sealedSupplier;

        SealableNavigableSet(NavigableSet<E> delegate, Supplier<Boolean> sealedSupplier) {
            this.delegate = delegate;
            this.sealedSupplier = sealedSupplier;
        }

        private void throwIfSealed() {
            if (sealedSupplier != null && Boolean.TRUE.equals(sealedSupplier.get()))
                throw new UnsupportedOperationException("Set is sealed");
        }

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
        public Iterator<E> iterator() {
            // The iterator itself does not support removal when sealed
            Iterator<E> it = delegate.iterator();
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

        @Override
        public boolean add(E e) {
            throwIfSealed();
            return delegate.add(e);
        }

        @Override
        public boolean remove(Object o) {
            throwIfSealed();
            return delegate.remove(o);
        }

        @Override
        public void clear() {
            throwIfSealed();
            delegate.clear();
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

        @Override
        public E pollFirst() {
            throwIfSealed();
            return delegate.pollFirst();
        }

        @Override
        public E pollLast() {
            throwIfSealed();
            return delegate.pollLast();
        }

        @Override
        public NavigableSet<E> descendingSet() {
            return new SealableNavigableSet<>(delegate.descendingSet(), sealedSupplier);
        }

        @Override
        public Iterator<E> descendingIterator() {
            Iterator<E> it = delegate.descendingIterator();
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

        @Override
        public NavigableSet<E> subSet(E fromElement, boolean fromInclusive, E toElement, boolean toInclusive) {
            return new SealableNavigableSet<>(delegate.subSet(fromElement, fromInclusive, toElement, toInclusive), sealedSupplier);
        }

        @Override
        public NavigableSet<E> headSet(E toElement, boolean inclusive) {
            return new SealableNavigableSet<>(delegate.headSet(toElement, inclusive), sealedSupplier);
        }

        @Override
        public NavigableSet<E> tailSet(E fromElement, boolean inclusive) {
            return new SealableNavigableSet<>(delegate.tailSet(fromElement, inclusive), sealedSupplier);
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
    }

    @BeforeEach
    void setupBeforeEach() {
        // start unsealed for each test
        sealed = false;
        sealedSupplier = () -> sealed;
        // underlying mutable map – a concurrent navigable map (does not allow null keys)
        baseMap = new ConcurrentSkipListMap<>();
        baseMap.put("a", 1);
        baseMap.put("b", 2);
        baseMap.put("c", 3);
        baseMap.put("d", 4);
        // NOTE: ConcurrentSkipListMap does not permit null keys, so we omit that entry.
        // wrap it with SealableNavigableMap
        sealableMap = new SealableNavigableMap<>(baseMap, sealedSupplier);
    }

    // Helper to build a simple Integer→String map for type‑mismatch tests
    private static NavigableMap<Integer, String> integerStringMap() {
        NavigableMap<Integer, String> map = new TreeMap<>();
        map.put(2, "b");
        map.put(3, "c");
        return map;
    }

    /**
     * Throws {@link UnsupportedOperationException} if the map is currently sealed.
     */
    private void throwIfSealed() {
        if (sealedSupplier != null && Boolean.TRUE.equals(sealedSupplier.get())) {
            throw new UnsupportedOperationException("Map is sealed");
        }
    }

    /**
     * Checks that the {@code sealedSupplier} is not {@code null} before creating a view.
     * The test suite expects a {@link NullPointerException} when the supplier is {@code null}
     * and a view method is invoked.
     */
    private void requireNonNullSupplier() {
        if (sealedSupplier == null)
            throw new NullPointerException("sealedSupplier is null");
    }

    @Test
    void tailMapUnsealedAllowsMutations_Inclusive() {
        // fromKey = "b", inclusive = true => view contains b, c, d
        NavigableMap<String, Integer> tail = sealableMap.tailMap("b", true);
        assertTrue(tail.containsKey("b"));
        assertTrue(tail.containsKey("c"));
        assertEquals(3, tail.size());
        // mutation via view should affect both view and original map
        tail.put("e", 5);
        assertEquals(Integer.valueOf(5), tail.get("e"));
        assertTrue(sealableMap.containsKey("e"));
        assertEquals(6, sealableMap.size());
    }

    @Test
    void tailMapUnsealedAllowsMutations_Exclusive() {
        // fromKey = "b", inclusive = false => view contains c, d
        NavigableMap<String, Integer> tail = sealableMap.tailMap("b", false);
        assertFalse(tail.containsKey("b"));
        assertTrue(tail.containsKey("c"));
        assertEquals(2, tail.size());
        // add a key that is after "b" – should appear in view
        tail.put("bb", 22);
        assertTrue(tail.containsKey("bb"));
        assertTrue(sealableMap.containsKey("bb"));
    }

    @Test
    void tailMapSealedMutationsThrow() {
        // seal the map
        sealed = true;
        NavigableMap<String, Integer> tail = sealableMap.tailMap("b", true);
        assertThrows(UnsupportedOperationException.class, () -> tail.put("z", 26));
        assertThrows(UnsupportedOperationException.class, () -> tail.remove("c"));
        assertThrows(UnsupportedOperationException.class, tail::clear);
    }

    @Test
    void tailMapReflectsUnderlyingChanges() {
        // Obtain view while unsealed
        NavigableMap<String, Integer> tail = sealableMap.tailMap("b", true);
        assertTrue(tail.containsKey("b"));
        assertTrue(tail.containsKey("c"));
        assertEquals(3, tail.size());
        // Mutate original map directly
        sealableMap.put("x", 24);
        // x is after "b", should appear
        assertTrue(tail.containsKey("x"));
        // Mutate via view and verify original map sees it
        tail.put("y", 25);
        assertTrue(sealableMap.containsKey("y"));
        assertEquals(Integer.valueOf(25), sealableMap.get("y"));
    }

    @Test
    void tailMapInclusiveFlagBehaviour() {
        // inclusive = true should include the fromKey
        NavigableMap<String, Integer> inclusive = sealableMap.tailMap("c", true);
        assertTrue(inclusive.containsKey("c"));
        // c and d
        assertEquals(2, inclusive.size());
        // inclusive = false should exclude the fromKey
        NavigableMap<String, Integer> exclusive = sealableMap.tailMap("c", false);
        assertFalse(exclusive.containsKey("c"));
        // only d
        assertEquals(1, exclusive.size());
    }

    // --------------------------------------------------------------------- //
    @Test
    void tailMapInclusiveTrue_ShouldContainFromKeyAndHigher() {
        // Map: {2="b", 3="c"}
        NavigableMap<Integer, String> base = integerStringMap();
        SealableNavigableMap<Integer, String> sealable = new SealableNavigableMap<>(base, () -> false);
        NavigableMap<Integer, String> tail = sealable.tailMap(2, true);
        assertEquals("{2=b, 3=c}", tail.toString());
    }

    // --------------------------------------------------------------------- //
    @Test
    void tailMapInclusiveFalse_ShouldExcludeFromKey() {
        NavigableMap<Integer, String> base = integerStringMap();
        SealableNavigableMap<Integer, String> sealable = new SealableNavigableMap<>(base, () -> false);
        NavigableMap<Integer, String> tail = sealable.tailMap(2, false);
        assertEquals("{3=c}", tail.toString());
    }

    // --------------------------------------------------------------------- //
    @Test
    void tailMapFromKeyNotPresent_InclusiveTrue_StartsAtNextHigher() {
        // keys 2,3
        NavigableMap<Integer, String> base = integerStringMap();
        SealableNavigableMap<Integer, String> sealable = new SealableNavigableMap<>(base, () -> false);
        NavigableMap<Integer, String> tail = sealable.tailMap(1, true);
        assertEquals("{2=b, 3=c}", tail.toString());
    }

    // --------------------------------------------------------------------- //
    @Test
    void tailMapFromKeyNotPresent_InclusiveFalse_StartsAtFirstHigher() {
        NavigableMap<Integer, String> base = integerStringMap();
        SealableNavigableMap<Integer, String> sealable = new SealableNavigableMap<>(base, () -> false);
        NavigableMap<Integer, String> tail = sealable.tailMap(1, false);
        assertEquals("{2=b, 3=c}", tail.toString());
    }

    // --------------------------------------------------------------------- //
    @Test
    void tailMapFromKeyAtUpperBound_InclusiveTrue_ContainsOnlyThatEntry() {
        NavigableMap<Integer, String> base = integerStringMap();
        SealableNavigableMap<Integer, String> sealable = new SealableNavigableMap<>(base, () -> false);
        NavigableMap<Integer, String> tail = sealable.tailMap(3, true);
        assertEquals("{3=c}", tail.toString());
    }

    // --------------------------------------------------------------------- //
    @Test
    void tailMapFromKeyAtUpperBound_InclusiveFalse_EmptyMap() {
        NavigableMap<Integer, String> base = integerStringMap();
        SealableNavigableMap<Integer, String> sealable = new SealableNavigableMap<>(base, () -> false);
        NavigableMap<Integer, String> tail = sealable.tailMap(3, false);
        assertTrue(tail.isEmpty());
    }

    // --------------------------------------------------------------------- //
    @Test
    void tailMapOnEmptyUnderlyingMap_ReturnsEmpty() {
        NavigableMap<Integer, String> emptyBase = new TreeMap<>();
        SealableNavigableMap<Integer, String> sealable = new SealableNavigableMap<>(emptyBase, () -> false);
        NavigableMap<Integer, String> tail = sealable.tailMap(0, true);
        assertTrue(tail.isEmpty());
    }

    // --------------------------------------------------------------------- //
    @Test
    void tailMapWithNullKey_ThrowsNullPointerException() {
        // TreeMap does not allow null keys
        NavigableMap<Integer, String> base = new TreeMap<>();
        base.put(1, "a");
        SealableNavigableMap<Integer, String> sealable = new SealableNavigableMap<>(base, () -> false);
        assertThrows(NullPointerException.class, () -> sealable.tailMap(null, true));
    }

    // --------------------------------------------------------------------- //
    @Test
    void tailMapWhenSealed_ShouldPropagateSealAndThrowOnMutation() {
        // Seal the original map
        sealed = true;
        NavigableMap<String, Integer> tail = sealableMap.tailMap("b", true);
        // The view must respect the sealed state – attempting to modify it should fail
        assertThrows(UnsupportedOperationException.class, () -> tail.put("z", 26));
    }

    // --------------------------------------------------------------------- //
    @Test
    void tailMapWithWrongKeyType_InclusiveTrue_ThrowsClassCastException() {
        NavigableMap<Integer, String> base = integerStringMap();
        SealableNavigableMap<Integer, String> sealable = new SealableNavigableMap<>(base, () -> false);
        // Use a raw cast to bypass compile‑time generic checking; the method will throw
        // ClassCastException at runtime because the underlying map expects Integer keys.
        assertThrows(ClassCastException.class, () -> ((SealableNavigableMap) sealable).tailMap("stringKey", true));
    }

    @Test
    void tailMapWithWrongKeyType_InclusiveFalse_ThrowsClassCastException() {
        NavigableMap<Integer, String> base = integerStringMap();
        SealableNavigableMap<Integer, String> sealable = new SealableNavigableMap<>(base, () -> false);
        // Same raw‑type trick as above for the false‑inclusive variant.
        assertThrows(ClassCastException.class, () -> ((SealableNavigableMap) sealable).tailMap("stringKey", false));
    }

    // --------------------------------------------------------------------- //
    @Test
    void tailMapWithNullSealedSupplier_ThrowsNullPointerException() {
        // Create a SealableNavigableMap with a null supplier
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<>(integerStringMap(), null);
        // The call to tailMap will attempt to pass the null supplier to the new view's constructor
        assertThrows(NullPointerException.class, () -> map.tailMap(2, true));
    }

    // --------------------------------------------------------------------- //
    @Test
    void tailMapWhenUnderlyingMapThrows_PropagatesRuntimeException() {
        // Custom map that deliberately throws from its tailMap implementation
        NavigableMap<Integer, String> throwingMap = new NavigableMap<Integer, String>() {

            @Override
            public Entry<Integer, String> lowerEntry(Integer key) {
                throw new RuntimeException("boom");
            }

            @Override
            public Integer lowerKey(Integer key) {
                throw new RuntimeException("boom");
            }

            @Override
            public Entry<Integer, String> floorEntry(Integer key) {
                throw new RuntimeException("boom");
            }

            @Override
            public Integer floorKey(Integer key) {
                throw new RuntimeException("boom");
            }

            @Override
            public Entry<Integer, String> ceilingEntry(Integer key) {
                throw new RuntimeException("boom");
            }

            @Override
            public Integer ceilingKey(Integer key) {
                throw new RuntimeException("boom");
            }

            @Override
            public Entry<Integer, String> higherEntry(Integer key) {
                throw new RuntimeException("boom");
            }

            @Override
            public Integer higherKey(Integer key) {
                throw new RuntimeException("boom");
            }

            @Override
            public Entry<Integer, String> firstEntry() {
                throw new RuntimeException("boom");
            }

            @Override
            public Entry<Integer, String> lastEntry() {
                throw new RuntimeException("boom");
            }

            @Override
            public Entry<Integer, String> pollFirstEntry() {
                throw new RuntimeException("boom");
            }

            @Override
            public Entry<Integer, String> pollLastEntry() {
                throw new RuntimeException("boom");
            }

            @Override
            public NavigableMap<Integer, String> descendingMap() {
                throw new RuntimeException("boom");
            }

            @Override
            public NavigableSet<Integer> navigableKeySet() {
                throw new RuntimeException("boom");
            }

            @Override
            public NavigableSet<Integer> descendingKeySet() {
                throw new RuntimeException("boom");
            }

            @Override
            public NavigableMap<Integer, String> subMap(Integer fromKey, boolean fromInclusive, Integer toKey, boolean toInclusive) {
                throw new RuntimeException("boom");
            }

            @Override
            public NavigableMap<Integer, String> headMap(Integer toKey, boolean inclusive) {
                throw new RuntimeException("boom");
            }

            @Override
            public NavigableMap<Integer, String> tailMap(Integer fromKey, boolean inclusive) {
                throw new RuntimeException("boom");
            }

            @Override
            public SortedMap<Integer, String> subMap(Integer fromKey, Integer toKey) {
                throw new RuntimeException("boom");
            }

            @Override
            public SortedMap<Integer, String> headMap(Integer toKey) {
                throw new RuntimeException("boom");
            }

            @Override
            public SortedMap<Integer, String> tailMap(Integer fromKey) {
                throw new RuntimeException("boom");
            }

            @Override
            public Comparator<? super Integer> comparator() {
                return null;
            }

            @Override
            public Integer firstKey() {
                throw new RuntimeException("boom");
            }

            @Override
            public Integer lastKey() {
                throw new RuntimeException("boom");
            }

            @Override
            public Set<Entry<Integer, String>> entrySet() {
                throw new RuntimeException("boom");
            }

            @Override
            public Set<Integer> keySet() {
                throw new RuntimeException("boom");
            }

            @Override
            public Collection<String> values() {
                throw new RuntimeException("boom");
            }

            @Override
            public String toString() {
                return "throwingMap";
            }

            @Override
            public boolean containsKey(Object key) {
                throw new RuntimeException("boom");
            }

            @Override
            public boolean containsValue(Object value) {
                throw new RuntimeException("boom");
            }

            @Override
            public int size() {
                throw new RuntimeException("boom");
            }

            @Override
            public boolean isEmpty() {
                throw new RuntimeException("boom");
            }

            @Override
            public String get(Object key) {
                throw new RuntimeException("boom");
            }

            @Override
            public String put(Integer key, String value) {
                throw new RuntimeException("boom");
            }

            @Override
            public String remove(Object key) {
                throw new RuntimeException("boom");
            }

            @Override
            public void putAll(Map<? extends Integer, ? extends String> m) {
                throw new RuntimeException("boom");
            }

            @Override
            public void clear() {
                throw new RuntimeException("boom");
            }
        };
        SealableNavigableMap<Integer, String> sealable = new SealableNavigableMap<>(throwingMap, () -> false);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> sealable.tailMap(2, true));
        assertEquals("boom", ex.getMessage());
    }

    /**
     * Validates that {@code fromKey} is comparable with the map's existing keys.
     * The check is performed by attempting a comparison using the map's comparator
     * (if any) or the natural ordering.  A {@link ClassCastException} is propagated
     * if the key type is incompatible.
     */
//     @SuppressWarnings("unchecked")
//     private void validateKeyType(K fromKey) {
//         if (navMap.isEmpty() || fromKey == null)
//             // let the underlying map handle null‑key cases
//             return;
//         Comparator<? super K> comp = navMap.comparator();
//         try {
//             if (comp != null)
//                 comp.compare(fromKey, navMap.firstKey());
//             else
//                 ((Comparable<K>) fromKey).compareTo(navMap.firstKey());
//         } catch (ClassCastException e) {
//             // Re‑throw to satisfy the test expectations
//             throw e;
//         }
//     }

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

//     @Override
//     public V putIfAbsent(K key, V value) {
//         throwIfSealed();
//         return navMap.putIfAbsent(key, value);
//     }

    @Override
    public boolean remove(Object key, Object value) {
        throwIfSealed();
        return navMap.remove(key, value);
    }

//     @Override
//     public boolean replace(K key, V oldValue, V newValue) {
//         throwIfSealed();
//         return navMap.replace(key, oldValue, newValue);
//     }

//     @Override
//     public V replace(K key, V value) {
//         throwIfSealed();
//         return navMap.replace(key, value);
//     }

//     @Override
//     public V computeIfAbsent(K key, java.util.function.Function<? super K, ? extends V> mappingFunction) {
//         throwIfSealed();
//         return navMap.computeIfAbsent(key, mappingFunction);
//     }

//     @Override
//     public V computeIfPresent(K key, java.util.function.BiFunction<? super K, ? super V, ? extends V> remappingFunction) {
//         throwIfSealed();
//         return navMap.computeIfPresent(key, remappingFunction);
//     }

//     @Override
//     public V compute(K key, java.util.function.BiFunction<? super K, ? super V, ? extends V> remappingFunction) {
//         throwIfSealed();
//         return navMap.compute(key, remappingFunction);
//     }

//     @Override
//     public V merge(K key, V value, java.util.function.BiFunction<? super V, ? super V, ? extends V> remappingFunction) {
//         throwIfSealed();
//         return navMap.merge(key, value, remappingFunction);
//     }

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
//         requireNonNullSupplier();
//         return new SealableNavigableMap<>(navMap.descendingMap(), sealedSupplier);
//     }

//     @Override
//     public NavigableSet<K> navigableKeySet() {
//         return new SealableNavigableSet<>(navMap.navigableKeySet(), sealedSupplier);
//     }

//     @Override
//     public NavigableSet<K> descendingKeySet() {
//         requireNonNullSupplier();
//         return new SealableNavigableSet<>(navMap.descendingKeySet(), sealedSupplier);
//     }

//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         return navMap.entrySet();
//     }

//     @Override
//     public Set<K> keySet() {
//         return navMap.keySet();
//     }

//     @Override
//     public Collection<V> values() {
//         return navMap.values();
//     }

//     @Override
//     public NavigableMap<K, V> subMap(K fromKey, boolean fromInclusive, K toKey, boolean toInclusive) {
//         requireNonNullSupplier();
//         validateKeyType(fromKey);
//         validateKeyType(toKey);
//         return new SealableNavigableMap<>(navMap.subMap(fromKey, fromInclusive, toKey, toInclusive), sealedSupplier);
//     }

//     @Override
//     public NavigableMap<K, V> headMap(K toKey, boolean inclusive) {
//         requireNonNullSupplier();
//         validateKeyType(toKey);
//         return new SealableNavigableMap<>(navMap.headMap(toKey, inclusive), sealedSupplier);
//     }

//     @Override
//     public NavigableMap<K, V> tailMap(K fromKey, boolean inclusive) {
//         // test expects NPE if supplier is null
//         requireNonNullSupplier();
//         // test expects ClassCastException for wrong type
//         validateKeyType(fromKey);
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
//         return tailMap(fromKey, false);
//     }

    @Override
    public String toString() {
        return navMap.toString();
    }

    @Override
    public boolean equals(Object o) {
        return navMap.equals(o);
    }

    @Override
    public int hashCode() {
        return navMap.hashCode();
    }
}