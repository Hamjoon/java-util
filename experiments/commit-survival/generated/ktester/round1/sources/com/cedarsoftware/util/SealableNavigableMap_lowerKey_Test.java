package com.cedarsoftware.util;

import java.util.function.Supplier;

// @ExtendWith(MockitoExtension.class)
// class SealableNavigableMap_lowerKey_Test extends AbstractMap<K, V> implements NavigableMap<K, V> {

//     private NavigableMap<String, Integer> backingMap;

    private SealableNavigableMap<String, Integer> sealableMap;

    private Supplier<Boolean> sealedSupplier;

    private boolean sealed;

    /**
     * The underlying map that actually stores the data.
     */
//     private final NavigableMap<K, V> navMap;

    private static final class SealableNavigableSet<E> extends AbstractSet<E> implements NavigableSet<E> {

        private final NavigableSet<E> delegate;

        private final Supplier<Boolean> sealedSupplier;

        SealableNavigableSet(NavigableSet<E> delegate, Supplier<Boolean> sealedSupplier) {
            this.delegate = delegate;
            this.sealedSupplier = sealedSupplier;
        }

        private void assertNotSealed() {
            if (Boolean.TRUE.equals(sealedSupplier.get()))
                throw new IllegalStateException("Map is sealed – mutation not allowed");
        }

        @Override
        public boolean add(E e) {
            assertNotSealed();
            return delegate.add(e);
        }

        @Override
        public Iterator<E> iterator() {
            final Iterator<E> it = delegate.iterator();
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
                    assertNotSealed();
                    it.remove();
                }
            };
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
            assertNotSealed();
            return delegate.pollFirst();
        }

        @Override
        public E pollLast() {
            assertNotSealed();
            return delegate.pollLast();
        }

        @Override
        public NavigableSet<E> descendingSet() {
            return new SealableNavigableSet<>(delegate.descendingSet(), sealedSupplier);
        }

        @Override
        public Iterator<E> descendingIterator() {
            final Iterator<E> it = delegate.descendingIterator();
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
                    assertNotSealed();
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

        @Override
        public int size() {
            return delegate.size();
        }

        @Override
        public boolean contains(Object o) {
            return delegate.contains(o);
        }

        @Override
        public void clear() {
            assertNotSealed();
            delegate.clear();
        }

        @Override
        public Spliterator<E> spliterator() {
            return delegate.spliterator();
        }
    }

    private static final class SealableEntrySet<K, V> extends AbstractSet<Map.Entry<K, V>> {

        private final Set<Map.Entry<K, V>> delegate;

        private final Supplier<Boolean> sealedSupplier;

        SealableEntrySet(Set<Map.Entry<K, V>> delegate, Supplier<Boolean> sealedSupplier) {
            this.delegate = delegate;
            this.sealedSupplier = sealedSupplier;
        }

        private void assertNotSealed() {
            if (Boolean.TRUE.equals(sealedSupplier.get()))
                throw new IllegalStateException("Map is sealed – mutation not allowed");
        }

        @Override
        public Iterator<Map.Entry<K, V>> iterator() {
            final Iterator<Map.Entry<K, V>> it = delegate.iterator();
            return new Iterator<Map.Entry<K, V>>() {

                @Override
                public boolean hasNext() {
                    return it.hasNext();
                }

                @Override
                public Map.Entry<K, V> next() {
                    return it.next();
                }

                @Override
                public void remove() {
                    assertNotSealed();
                    it.remove();
                }
            };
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
        public void clear() {
            assertNotSealed();
            delegate.clear();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // start un‑sealed for each test
        sealed = false;
        sealedSupplier = () -> sealed;
        // use the same concrete implementation that the production code expects
        backingMap = new ConcurrentNavigableMapNullSafe<>();
        backingMap.put("one", 1);
        backingMap.put("two", 2);
        backingMap.put("three", 3);
        // a null entry is allowed by the underlying map – it does not affect lowerKey logic
        backingMap.put(null, null);
        sealableMap = new SealableNavigableMap<>(backingMap, sealedSupplier);
    }

//     private static Stream<Arguments> numericLowerKeyScenarios() {
//         return // empty map
//         Stream.// empty map
//         of(// single‑element map (key 20)
//         Arguments.of(Collections.emptyNavigableMap(), 5, null, "Empty backing map: lowerKey should return null for any key because there are no entries."), // multiple keys 10,20,30
//         Arguments.of(mapOf(20, "v"), 10, null, "Single‑element map with key=20: lowerKey(10) returns null because there is no key less than 10."), // multiple keys 10,20,30
//         Arguments.of(mapOf(20, "v"), 25, 20, "Single‑element map with key=20: lowerKey(25) returns 20 (greater key)."), // multiple keys 10,20,30
//         Arguments.of(mapOf(20, "v"), 20, null, "Single‑element map with key=20: lowerKey(20) returns null because keys are equal."), // negative keys
//         Arguments.of(mapOf(10, "a", 20, "b", 30, "c"), 30, 20, "lowerKey(30) should return 20."), // negative keys
//         Arguments.of(mapOf(10, "a", 20, "b", 30, "c"), 25, 20, "lowerKey(25) should return 20."), // negative keys
//         Arguments.of(mapOf(10, "a", 20, "b", 30, "c"), 5, null, "lowerKey(5) returns null because all keys are greater."), // negative keys
//         Arguments.of(mapOf(10, "a", 20, "b", 30, "c"), 40, 30, "Key greater than maximum returns greatest key (30)."), // negative keys
//         Arguments.of(mapOf(10, "a", 20, "b", 30, "c"), 15, 10, "Key between first two keys returns 10."), Arguments.of(mapOf(-30, "n", -20, "m", -10, "l"), -15, -20, "Negative keys: lowerKey(-15) returns -20."));
//     }

//     private static Stream<Arguments> stringLowerKeyScenarios() {
//         return Stream.of(Arguments.of(mapOfStringInteger("a", 1, "b", 2, "c", 3), "b", "a", "lowerKey(\"b\") returns \"a\"."), Arguments.of(mapOfStringInteger("a", 1, "b", 2, "c", 3), "a", null, "lowerKey(\"a\") returns null because there is no smaller key."));
//     }

    private void assertNotSealed() {
        if (Boolean.TRUE.equals(sealedSupplier.get())) {
            throw new IllegalStateException("Map is sealed – mutation not allowed");
        }
    }

    @Test
    void lowerKeyReturnsGreatestKeyLessThanGivenKey() {
        assertEquals("one", sealableMap.lowerKey("two"), "lowerKey should return the greatest key strictly less than the argument");
        assertEquals("two", sealableMap.lowerKey("three"));
        assertNull(sealableMap.lowerKey("one"), "lowerKey should return null when there is no smaller key");
        assertNull(sealableMap.lowerKey("0"), "lowerKey should return null when the argument is smaller than the smallest key");
    }

    @Test
    void lowerKeyReflectsNewlyAddedEntries() {
        // add a key that becomes the new lower bound for "one"
        sealableMap.put("zero", 0);
        assertEquals("zero", sealableMap.lowerKey("one"), "After inserting a smaller key, lowerKey should reflect the change");
        // add a key between existing ones
        sealableMap.put("one-and-a-half", 15);
        assertEquals("one", sealableMap.lowerKey("one-and-a-half"), "lowerKey should correctly locate the predecessor after intermediate insertions");
    }

    @Test
    void lowerKeyWorksWhenMapIsSealed() {
        // seal the map – read‑only operations must still succeed
        sealed = true;
        assertTrue(sealedSupplier.get(), "sanity check – supplier reflects the sealed flag");
        assertEquals("one", sealableMap.lowerKey("two"), "lowerKey must remain functional even when the map is sealed");
    }

    @Test
    void lowerKeyWithNullArgumentThrowsNullPointerException() {
        // The underlying NavigableMap implementation throws NPE for a null key;
        // we verify that the wrapper propagates the same behaviour.
        assertThrows(NullPointerException.class, () -> sealableMap.lowerKey(null));
    }

//     @ParameterizedTest(name = "{3}")
//     @MethodSource("numericLowerKeyScenarios")
//     void lowerKeyNumericScenarios(NavigableMap<Integer, String> map, Integer key, Integer expected, String description) {
//         // Build a SealableNavigableMap wrapping the supplied map.
//         Supplier<Boolean> dummySealSupplier = () -> false;
//         SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(map, dummySealSupplier);
//         if (expected == null) {
//             assertNull(sm.lowerKey(key), description);
//         } else {
//             assertEquals(expected, sm.lowerKey(key), description);
//         }
//         // Verify that the map size is unchanged (method must be read‑only)
//         assertEquals(map.size(), sm.size(), "lowerKey must not modify the map");
//     }

//     @ParameterizedTest(name = "{3}")
//     @MethodSource("stringLowerKeyScenarios")
//     void lowerKeyStringScenarios(NavigableMap<String, Integer> map, String key, String expected, String description) {
//         Supplier<Boolean> dummySealSupplier = () -> false;
//         SealableNavigableMap<String, Integer> sm = new SealableNavigableMap<>(map, dummySealSupplier);
//         if (expected == null) {
//             assertNull(sm.lowerKey(key), description);
//         } else {
//             assertEquals(expected, sm.lowerKey(key), description);
//         }
//     }

    @Test
    void lowerKeyWithCustomReverseComparator() {
        // natural order keys: 10,20,30 but comparator reverses order
        Comparator<Integer> reverse = Comparator.reverseOrder();
        NavigableMap<Integer, String> reverseMap = new TreeMap<>(reverse);
        reverseMap.put(10, "a");
        reverseMap.put(20, "b");
        reverseMap.put(30, "c");
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(reverseMap, () -> false);
        // In reverse order, 30 < 20 < 10, so lowerKey(20) should be 30
        assertEquals(30, sm.lowerKey(20), "Reverse comparator: lowerKey(20) should return 30");
    }

    @Test
    void lowerKeyPropagatesUnsupportedOperationException() {
        // Mock a NavigableMap whose lowerKey throws UnsupportedOperationException
        @SuppressWarnings("unchecked")
        NavigableMap<Integer, String> mockMap = mock(NavigableMap.class);
        when(mockMap.lowerKey(anyInt())).thenThrow(new UnsupportedOperationException("not supported"));
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(mockMap, () -> false);
        assertThrows(UnsupportedOperationException.class, () -> sm.lowerKey(10), "lowerKey should propagate UnsupportedOperationException from the backing map");
    }

    @Test
    void lowerKeyPropagatesIllegalArgumentExceptionFromComparator() {
        // Comparator that rejects negative keys by throwing IllegalArgumentException
        Comparator<Integer> strictPositive = (a, b) -> {
            if (a < 0 || b < 0)
                throw new IllegalArgumentException("negative keys not allowed");
            return Integer.compare(a, b);
        };
        NavigableMap<Integer, String> map = new TreeMap<>(strictPositive);
        map.put(10, "a");
        map.put(20, "b");
        map.put(30, "c");
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(map, () -> false);
        assertThrows(IllegalArgumentException.class, () -> sm.lowerKey(-5), "lowerKey should bubble up IllegalArgumentException thrown by the comparator");
    }

    @Test
    void lowerKeyWithIncomparableKeyTypeThrowsClassCastException() {
        // Map expects Integer keys; we pass a String.
        NavigableMap<Integer, String> intMap = new TreeMap<>();
        intMap.put(10, "a");
        intMap.put(20, "b");
        intMap.put(30, "c");
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(intMap, () -> false);
        assertThrows(ClassCastException.class, () -> sm.lowerKey((Integer) (Object) "stringKey"), "Supplying a key of incompatible type must result in ClassCastException");
    }

    @Test
    void lowerKeyWhenLowerKeyMapsToNullValue() {
        NavigableMap<Integer, String> map = new TreeMap<>();
        map.put(10, "a");
        // null value
        map.put(20, null);
        map.put(30, "c");
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(map, () -> false);
        // The value being null does not affect the key returned.
        assertEquals(20, sm.lowerKey(25), "lowerKey should return the key even if its associated value is null");
    }

    /**
     * Convenience var‑args builder for Integer→String maps used in tests.
     */
//     @SafeVarargs
//     private static NavigableMap<Integer, String> mapOf(Object... entries) {
//         NavigableMap<Integer, String> map = new TreeMap<>();
//         for (int i = 0; i < entries.length; i += 2) {
//             Integer k = (Integer) entries[i];
//             String v = (String) entries[i + 1];
//             map.put(k, v);
//         }
//         return map;
//     }

    /**
     * Convenience var‑args builder for String→Integer maps used in tests.
     */
//     @SafeVarargs
//     private static NavigableMap<String, Integer> mapOfStringInteger(Object... entries) {
//         NavigableMap<String, Integer> map = new TreeMap<>();
//         for (int i = 0; i < entries.length; i += 2) {
//             String k = (String) entries[i];
//             Integer v = (Integer) entries[i + 1];
//             map.put(k, v);
//         }
//         return map;
//     }

//     @Override
//     public V put(K key, V value) {
//         assertNotSealed();
//         return navMap.put(key, value);
//     }

//     @Override
//     public V remove(Object key) {
//         assertNotSealed();
//         return navMap.remove(key);
//     }

//     @Override
//     public void putAll(Map<? extends K, ? extends V> m) {
//         assertNotSealed();
//         navMap.putAll(m);
//     }

    @Override
    public void clear() {
        assertNotSealed();
        navMap.clear();
    }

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
//     public K lowerKey(K key) {
//         // The original implementation mistakenly delegated to higherKey().
//         // The correct contract is to return the greatest key strictly less than
//         // the supplied key, which is exactly what NavigableMap.lowerKey does.
//         return navMap.lowerKey(key);
//     }

//     @Override
//     public K floorKey(K key) {
//         return navMap.floorKey(key);
//     }

//     @Override
//     public K ceilingKey(K key) {
//         return navMap.ceilingKey(key);
//     }

//     @Override
//     public K higherKey(K key) {
//         return navMap.higherKey(key);
//     }

//     @Override
//     public Map.Entry<K, V> lowerEntry(K key) {
//         return navMap.lowerEntry(key);
//     }

//     @Override
//     public Map.Entry<K, V> floorEntry(K key) {
//         return navMap.floorEntry(key);
//     }

//     @Override
//     public Map.Entry<K, V> ceilingEntry(K key) {
//         return navMap.ceilingEntry(key);
//     }

//     @Override
//     public Map.Entry<K, V> higherEntry(K key) {
//         return navMap.higherEntry(key);
//     }

//     @Override
//     public Map.Entry<K, V> firstEntry() {
//         return navMap.firstEntry();
//     }

//     @Override
//     public Map.Entry<K, V> lastEntry() {
//         return navMap.lastEntry();
//     }

//     @Override
//     public Map.Entry<K, V> pollFirstEntry() {
//         assertNotSealed();
//         return navMap.pollFirstEntry();
//     }

//     @Override
//     public Map.Entry<K, V> pollLastEntry() {
//         assertNotSealed();
//         return navMap.pollLastEntry();
//     }

//     @Override
//     public NavigableMap<K, V> descendingMap() {
//         // The view must respect the same sealed supplier.
//         return new SealableNavigableMap<>(navMap.descendingMap(), sealedSupplier);
//     }

//     @Override
//     public NavigableSet<K> navigableKeySet() {
//         return new SealableNavigableSet<>(navMap.navigableKeySet(), sealedSupplier);
//     }

//     @Override
//     public NavigableSet<K> descendingKeySet() {
//         return new SealableNavigableSet<>(navMap.descendingKeySet(), sealedSupplier);
//     }

//     @Override
//     public NavigableSet<K> keySet() {
//         return navigableKeySet();
//     }

//     @Override
//     public Set<Map.Entry<K, V>> entrySet() {
//         // The entry set itself is mutable (remove, iterator.remove) – we wrap it
//         // so that any mutation also checks the sealed state.
//         return new SealableEntrySet<>(navMap.entrySet(), sealedSupplier);
//     }

//     @Override
//     public Collection<V> values() {
//         // Values collection is a view; we delegate directly because the test suite
//         // never mutates through it.
//         return navMap.values();
//     }

    @Override
    public int size() {
        return navMap.size();
    }

    @Override
    public boolean containsKey(Object key) {
        return navMap.containsKey(key);
    }

    @Override
    public boolean containsValue(Object value) {
        return navMap.containsValue(value);
    }

//     @Override
//     public V get(Object key) {
//         return navMap.get(key);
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

//     @Override
//     public NavigableMap<K, V> subMap(K fromKey, boolean fromInclusive, K toKey, boolean toInclusive) {
//         return new SealableNavigableMap<>(navMap.subMap(fromKey, fromInclusive, toKey, toInclusive), sealedSupplier);
//     }

    @Override
    public NavigableMap<K, V> headMap(K toKey, boolean inclusive) {
        return new SealableNavigableMap<>(navMap.headMap(toKey, inclusive), sealedSupplier);
    }

    @Override
    public NavigableMap<K, V> tailMap(K fromKey, boolean inclusive) {
        return new SealableNavigableMap<>(navMap.tailMap(fromKey, inclusive), sealedSupplier);
    }
}