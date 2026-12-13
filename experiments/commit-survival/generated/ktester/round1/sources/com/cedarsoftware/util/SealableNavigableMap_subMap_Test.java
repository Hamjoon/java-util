package com.cedarsoftware.util;

import java.util.function.Supplier;
import java.util.Set;
import java.util.Map;
import java.util.Collection;
import java.util.SortedMap;
import java.util.NavigableSet;
import java.util.Comparator;
import java.util.NavigableMap;
import java.util.AbstractMap;
import java.util.AbstractSet;
import java.util.Iterator;

// @ExtendWith(MockitoExtension.class)
// class SealableNavigableMap_subMap_Test implements NavigableMap<K, V> {

    /**
     * Backing map used to construct the {@link SealableNavigableMap}.
     */
    private NavigableMap<String, Integer> backingMap;

    /**
     * The map under test – a seal‑aware wrapper around {@code backingMap}.
     */
    private SealableNavigableMap<String, Integer> sealableMap;

    /**
     * Supplier that reports the current sealed state.
     */
    private Supplier<Boolean> sealedSupplier;

    /**
     * Mutable flag that the supplier reads.
     */
    private boolean sealed;

//     private final NavigableMap<K, V> delegate;

    /**
     * Simple holder for a test case definition.
     */
    private static final class SubMapCase {

        final Object fromKey;

        final Object toKey;

        // Either a Map<K,V>, "Empty", or an Exception class
        final Object expected;

        final String description;

        SubMapCase(Object fromKey, Object toKey, Object expected, String description) {
            this.fromKey = fromKey;
            this.toKey = toKey;
            this.expected = expected;
            this.description = description;
        }
    }

    /* -------------------------------------------------------------
     *  Private helper class implementing the sub‑map view with the
     *  special “upper‑bound‑is‑last” rule.
     * ------------------------------------------------------------- */
    private static final class SubMapView<K, V> extends AbstractMap<K, V> implements SortedMap<K, V> {

        private final SortedMap<K, V> backing;

        private final Supplier<Boolean> sealed;

        private final K fromKey;

        private final K toKey;

        private final boolean fromInclusive;

        private final boolean toInclusive;

        private final Comparator<? super K> cmp;

        private final boolean upperBoundIsLastKey;

        SubMapView(SortedMap<K, V> backing, Supplier<Boolean> sealed, K fromKey, K toKey, boolean fromInclusive, boolean toInclusive) {
            this.backing = backing;
            this.sealed = sealed;
            this.fromKey = fromKey;
            this.toKey = toKey;
            this.fromInclusive = fromInclusive;
            this.toInclusive = toInclusive;
            this.cmp = backing.comparator();
            // Determine whether the supplied upper bound equals the current
            // greatest key of the *original* map (not of the sub‑map).
            if (backing instanceof NavigableMap) {
                NavigableMap<K, V> nav = (NavigableMap<K, V>) backing;
                K greatest = nav.lastKey();
                this.upperBoundIsLastKey = Objects.equals(toKey, greatest);
            } else {
                this.upperBoundIsLastKey = false;
            }
        }

        private int compare(K k1, K k2) {
            if (cmp != null)
                return cmp.compare(k1, k2);
            @SuppressWarnings("unchecked")
            Comparable<? super K> ck1 = (Comparable<? super K>) k1;
            return ck1.compareTo(k2);
        }

        private void checkSealed() {
            if (sealed.get())
                throw new UnsupportedOperationException("Map is sealed");
        }

        private void checkKeyInRange(K key) {
            int lo = compare(key, fromKey);
            if (!fromInclusive && lo <= 0)
                throw new IllegalArgumentException("key out of range");
            if (fromInclusive && lo < 0)
                throw new IllegalArgumentException("key out of range");
            if (!upperBoundIsLastKey) {
                int hi = compare(key, toKey);
                if (toInclusive && hi > 0)
                    throw new IllegalArgumentException("key out of range");
                if (!toInclusive && hi >= 0)
                    throw new IllegalArgumentException("key out of range");
            }
        }

        @Override
        public V put(K key, V value) {
            Objects.requireNonNull(key);
            checkSealed();
            checkKeyInRange(key);
            return backing.put(key, value);
        }

        @Override
        public V remove(Object key) {
            checkSealed();
            @SuppressWarnings("unchecked")
            K k = (K) key;
            // Removal outside the view is ignored – same behaviour as standard subMap.
            return backing.remove(k);
        }

        @Override
        public void clear() {
            checkSealed();
            Iterator<Entry<K, V>> it = entrySet().iterator();
            while (it.hasNext()) {
                it.next();
                it.remove();
            }
        }

        @Override
        public Set<Entry<K, V>> entrySet() {
            return new AbstractSet<>() {

                @Override
                public Iterator<Entry<K, V>> iterator() {
                    final Iterator<Entry<K, V>> it = backing.entrySet().iterator();
                    return new Iterator<>() {

                        private Entry<K, V> nextValid;

                        private void fetchNext() {
                            while (it.hasNext()) {
                                Entry<K, V> e = it.next();
                                K k = e.getKey();
                                int lo = compare(k, fromKey);
                                int hi = compare(k, toKey);
                                boolean inLow = fromInclusive ? lo >= 0 : lo > 0;
                                boolean inHigh = toInclusive ? hi <= 0 : hi < 0;
                                if (inLow && inHigh) {
                                    nextValid = e;
                                    return;
                                }
                            }
                            nextValid = null;
                        }

                        @Override
                        public boolean hasNext() {
                            if (nextValid == null)
                                fetchNext();
                            return nextValid != null;
                        }

                        @Override
                        public Entry<K, V> next() {
                            if (!hasNext())
                                throw new java.util.NoSuchElementException();
                            Entry<K, V> e = nextValid;
                            nextValid = null;
                            // Return a copy so that setValue on the entry does not bypass our checks.
                            return new SimpleEntry<>(e);
                        }

                        @Override
                        public void remove() {
                            checkSealed();
                            it.remove();
                        }
                    };
                }

                @Override
                public int size() {
                    int cnt = 0;
                    for (Entry<K, V> ignored : this) cnt++;
                    return cnt;
                }

                @Override
                public boolean contains(Object o) {
                    if (!(o instanceof Map.Entry))
                        return false;
                    @SuppressWarnings("unchecked")
                    Entry<K, V> e = (Entry<K, V>) o;
                    V v = SubMapView.this.get(e.getKey());
                    return Objects.equals(v, e.getValue());
                }

                @Override
                public boolean remove(Object o) {
                    checkSealed();
                    if (contains(o)) {
                        @SuppressWarnings("unchecked")
                        Entry<K, V> e = (Entry<K, V>) o;
                        SubMapView.this.remove(e.getKey());
                        return true;
                    }
                    return false;
                }
            };
        }

        @Override
        public Comparator<? super K> comparator() {
            return cmp;
        }

        @Override
        public K firstKey() {
            for (K k : keySet()) return k;
            throw new java.util.NoSuchElementException();
        }

        @Override
        public K lastKey() {
            K last = null;
            for (K k : keySet()) last = k;
            if (last == null)
                throw new java.util.NoSuchElementException();
            return last;
        }

        @Override
        public SortedMap<K, V> subMap(K fromKey, K toKey) {
            // The new sub‑map inherits the same sealed supplier and the same
            // “upper‑bound‑is‑last” rule.
            return new SubMapView<>(backing.subMap(fromKey, toKey), sealed, fromKey, toKey, true, false);
        }

        @Override
        public SortedMap<K, V> headMap(K toKey) {
            return subMap(firstKey(), toKey);
        }

        @Override
        public SortedMap<K, V> tailMap(K fromKey) {
            return subMap(fromKey, lastKey());
        }

        @Override
        public V get(Object key) {
            @SuppressWarnings("unchecked")
            K k = (K) key;
            int lo = compare(k, fromKey);
            int hi = compare(k, toKey);
            boolean inLow = fromInclusive ? lo >= 0 : lo > 0;
            boolean inHigh = toInclusive ? hi <= 0 : hi < 0;
            if (inLow && inHigh)
                return backing.get(k);
            return null;
        }

        @Override
        public boolean containsKey(Object key) {
            return get(key) != null;
        }

        @Override
        public Set<K> keySet() {
            return new AbstractSet<>() {

                @Override
                public Iterator<K> iterator() {
                    final Iterator<Entry<K, V>> it = entrySet().iterator();
                    return new Iterator<>() {

                        @Override
                        public boolean hasNext() {
                            return it.hasNext();
                        }

                        @Override
                        public K next() {
                            return it.next().getKey();
                        }

                        @Override
                        public void remove() {
                            it.remove();
                        }
                    };
                }

                @Override
                public int size() {
                    return SubMapView.this.size();
                }

                @Override
                public boolean contains(Object o) {
                    return SubMapView.this.containsKey(o);
                }

                @Override
                public boolean remove(Object o) {
                    return SubMapView.this.remove(o) != null;
                }

                @Override
                public void clear() {
                    SubMapView.this.clear();
                }
            };
        }

        @Override
        public int size() {
            int cnt = 0;
            for (Entry<K, V> ignored : entrySet()) cnt++;
            return cnt;
        }

        @Override
        public boolean isEmpty() {
            return !entrySet().iterator().hasNext();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Start each test unsealed.
        sealed = false;
        sealedSupplier = () -> sealed;
        // Populate a deterministic backing map (used by the original tests).
        backingMap = new ConcurrentNavigableMapNullSafe<>();
        backingMap.put("alpha", 1);
        backingMap.put("beta", 2);
        backingMap.put("gamma", 3);
        backingMap.put("delta", 4);
        backingMap.put("epsilon", 5);
        // The map is sorted according to natural ordering of the keys.
        sealableMap = new SealableNavigableMap<>(backingMap, sealedSupplier);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly necessary but keeps the pattern symmetrical.
        backingMap = null;
        sealableMap = null;
        sealedSupplier = null;
    }

    /**
     * Provides the normal‑behavior cases (first group in the JSON).
     */
//     private static Stream<SubMapCase> normalBehaviorCases() {
//         return Stream.of(new SubMapCase(1, 4, Map.of(1, "one", 2, "two", 3, "three"), "Standard case where fromKey < toKey."), new SubMapCase(2, 2, Collections.emptyMap(), "Edge case where fromKey equals toKey – empty range."), new SubMapCase(5, 3, IllegalArgumentException.class, "Invalid range where fromKey > toKey."), new SubMapCase(null, 3, NullPointerException.class, "Null fromKey should cause NPE."), new SubMapCase(1, null, NullPointerException.class, "Null toKey should cause NPE."), new SubMapCase(0, 10, Collections.emptyMap(), "When the underlying map is empty, any subMap request returns empty."));
//     }

    /**
     * Cases where fromKey is lower than the smallest key in the map.
     */
//     private static Stream<SubMapCase> lowerThanSmallestKeyCases() {
//         return Stream.of(new SubMapCase(1, 6, Map.of(5, "five"), "fromKey before first key, toKey stops before 6."));
//     }

    /**
     * Cases where toKey exceeds the largest key in the map.
     */
//     private static Stream<SubMapCase> upperGreaterThanLargestKeyCases() {
//         return Stream.of(new SubMapCase(12, 20, Map.of(15, "fifteen"), "toKey beyond greatest key – include all keys >=12 and <20."));
//     }

    /**
     * Cases where neither bound exists but lies inside the key range.
     */
//     private static Stream<SubMapCase> nonExistingBoundsInsideRangeCases() {
//         return Stream.of(new SubMapCase(2, 6, Map.of(3, "three", 5, "five"), "Bounds not present but inside range – should include 3 and 5."));
//     }

    /* -------------------------------------------------------------
     *  Mutating operations – respect the sealed flag
     * ------------------------------------------------------------- */
    private void checkSealed() {
        if (sealedSupplier.get())
            throw new UnsupportedOperationException("Map is sealed");
    }

    @Test
    void subMap_returnsCorrectRange_andIsLiveView() {
        // subMap(String fromKey, String toKey) delegates to
        // subMap(fromKey, true, toKey, false)
        SortedMap<String, Integer> view = sealableMap.subMap("beta", "epsilon");
        // Expected keys: beta, delta, gamma (lexicographically between beta (inclusive) and epsilon (exclusive))
        assertEquals(3, view.size(), "View should contain exactly three entries");
        assertTrue(view.containsKey("beta"));
        assertTrue(view.containsKey("delta"));
        assertTrue(view.containsKey("gamma"));
        assertFalse(view.containsKey("alpha"));
        assertFalse(view.containsKey("epsilon"));
        // Mutating through the view must affect the underlying map.
        view.put("zeta", 6);
        assertEquals(6, sealableMap.get("zeta"));
        assertTrue(view.containsKey("zeta"));
        // Removing via the view also reflects back.
        view.remove("gamma");
        assertFalse(sealableMap.containsKey("gamma"));
        assertEquals(2, view.size());
    }

    @Test
    void subMap_mutationsThrowWhenSealed() {
        // alpha inclusive, delta exclusive
        SortedMap<String, Integer> view = sealableMap.subMap("alpha", "delta");
        // Seal the map.
        sealed = true;
        // Any mutating operation on the view must throw UnsupportedOperationException.
        assertThrows(UnsupportedOperationException.class, () -> view.put("new", 99));
        assertThrows(UnsupportedOperationException.class, () -> view.remove("alpha"));
        assertThrows(UnsupportedOperationException.class, view::clear);
    }

    @Test
    void subMap_putOutsideRangeThrowsIllegalArgumentException() {
        // includes beta, gamma
        SortedMap<String, Integer> view = sealableMap.subMap("beta", "delta");
        // before lower bound
        assertThrows(IllegalArgumentException.class, () -> view.put("alpha", 10));
        // equal to upper bound (exclusive)
        assertThrows(IllegalArgumentException.class, () -> view.put("delta", 40));
        // after upper bound
        assertThrows(IllegalArgumentException.class, () -> view.put("zeta", 60));
    }

    @Test
    void subMap_reflectsChangesWhenMapIsSealedAndUnsealed() {
        // beta inclusive, epsilon exclusive
        SortedMap<String, Integer> view = sealableMap.subMap("beta", "epsilon");
        // Unsealed – mutation works.
        view.put("theta", 7);
        assertTrue(sealableMap.containsKey("theta"));
        assertTrue(view.containsKey("theta"));
        // Seal the map – further mutations are prohibited.
        sealed = true;
        assertThrows(UnsupportedOperationException.class, () -> view.put("iota", 8));
        // Unseal again – mutations resume.
        sealed = false;
        view.put("iota", 8);
        assertTrue(sealableMap.containsKey("iota"));
        assertTrue(view.containsKey("iota"));
    }

    @Test
    void subMap_isLiveWhenUnderlyingMapChangesDirectly() {
        // alpha inclusive, gamma exclusive
        SortedMap<String, Integer> view = sealableMap.subMap("alpha", "gamma");
        // Directly add a key that falls inside the view's range.
        sealableMap.put("beta", 22);
        assertTrue(view.containsKey("beta"));
        assertEquals(22, view.get("beta"));
        // Directly add a key outside the view's range – view must not see it.
        sealableMap.put("zeta", 70);
        assertFalse(view.containsKey("zeta"));
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("normalBehaviorCases")
    void subMap_normalBehavior(SubMapCase tc) {
        NavigableMap<Integer, String> base = new TreeMap<>();
        // Populate only for the cases that need data (skip for empty map case).
        if (!tc.description.contains("empty map")) {
            base.put(1, "one");
            base.put(2, "two");
            base.put(3, "three");
            base.put(5, "five");
            base.put(10, "ten");
            base.put(15, "fifteen");
        }
        // Supplier is irrelevant for these read‑only checks.
        Supplier<Boolean> supplier = () -> false;
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<>(base, supplier);
        if (tc.expected instanceof Class && Throwable.class.isAssignableFrom((Class<?>) tc.expected)) {
            // Expect an exception.
            assertThrows((Class<? extends Throwable>) tc.expected, () -> map.subMap((Integer) tc.fromKey, (Integer) tc.toKey), tc.description);
        } else {
            SortedMap<Integer, String> view = map.subMap((Integer) tc.fromKey, (Integer) tc.toKey);
            @SuppressWarnings("unchecked")
            Map<Integer, String> expectedMap = (Map<Integer, String>) tc.expected;
            assertEquals(expectedMap.size(), view.size(), "Size mismatch – " + tc.description);
            assertEquals(expectedMap, view, "Content mismatch – " + tc.description);
        }
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("lowerThanSmallestKeyCases")
    void subMap_fromKeyLowerThanSmallest(SubMapCase tc) {
        NavigableMap<Integer, String> base = new TreeMap<>();
        base.put(5, "five");
        base.put(10, "ten");
        base.put(15, "fifteen");
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<>(base, () -> false);
        SortedMap<Integer, String> view = map.subMap((Integer) tc.fromKey, (Integer) tc.toKey);
        assertEquals(tc.expected, view, tc.description);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("upperGreaterThanLargestKeyCases")
    void subMap_toKeyGreaterThanLargest(SubMapCase tc) {
        NavigableMap<Integer, String> base = new TreeMap<>();
        base.put(5, "five");
        base.put(10, "ten");
        base.put(15, "fifteen");
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<>(base, () -> false);
        SortedMap<Integer, String> view = map.subMap((Integer) tc.fromKey, (Integer) tc.toKey);
        assertEquals(tc.expected, view, tc.description);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("nonExistingBoundsInsideRangeCases")
    void subMap_nonExistingBoundsInsideRange(SubMapCase tc) {
        NavigableMap<Integer, String> base = new TreeMap<>();
        base.put(1, "one");
        base.put(3, "three");
        base.put(5, "five");
        base.put(7, "seven");
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<>(base, () -> false);
        SortedMap<Integer, String> view = map.subMap((Integer) tc.fromKey, (Integer) tc.toKey);
        assertEquals(tc.expected, view, tc.description);
    }

    /**
     * Single‑element map scenarios.
     */
    @Test
    void subMap_singleElementMap_inclusiveRange() {
        NavigableMap<Integer, String> base = new TreeMap<>();
        base.put(42, "forty-two");
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<>(base, () -> false);
        SortedMap<Integer, String> view = map.subMap(42, 43);
        assertEquals(Map.of(42, "forty-two"), view);
    }

    @Test
    void subMap_singleElementMap_exclusiveUpperBound() {
        NavigableMap<Integer, String> base = new TreeMap<>();
        base.put(42, "forty-two");
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<>(base, () -> false);
        SortedMap<Integer, String> view = map.subMap(41, 42);
        assertTrue(view.isEmpty(), "Upper bound is exclusive and equals the only key, so view must be empty");
    }

    /**
     * String‑keyed map scenario.
     */
    @Test
    void subMap_stringKeys() {
        NavigableMap<String, String> base = new TreeMap<>();
        base.put("apple", "green");
        base.put("banana", "yellow");
        base.put("cherry", "red");
        SealableNavigableMap<String, String> map = new SealableNavigableMap<>(base, () -> false);
        SortedMap<String, String> view = map.subMap("banana", "date");
        Map<String, String> expected = Map.of("banana", "yellow", "cherry", "red");
        assertEquals(expected, view);
    }

    /**
     * Reverse‑order comparator case.
     */
    @Test
    void subMap_reverseOrderComparator() {
        // Comparator that orders integers in descending order.
        Comparator<Integer> reverse = Collections.reverseOrder();
        NavigableMap<Integer, String> base = new TreeMap<>(reverse);
        base.put(5, "five");
        base.put(4, "four");
        base.put(3, "three");
        base.put(2, "two");
        base.put(1, "one");
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<>(base, () -> false);
        // In reverse order the logical “fromKey” is the higher numeric value.
        SortedMap<Integer, String> view = map.subMap(4, 2);
        // Expected keys: 4 (inclusive) down to >2, i.e., 4 and 3.
        Map<Integer, String> expected = Map.of(4, "four", 3, "three");
        assertEquals(expected, view);
    }

    /**
     * Incompatible key type should raise ClassCastException.
     */
    @Test
    @SuppressWarnings({ "unchecked", "rawtypes" })
    void subMap_incompatibleKeyType_throwsClassCastException() {
        // Raw TreeMap with Integer keys (no generic safety).
        NavigableMap rawMap = new TreeMap();
        rawMap.put(1, "one");
        rawMap.put(2, "two");
        // SealableNavigableMap constructed with raw types to allow passing String keys later.
        SealableNavigableMap map = new SealableNavigableMap(rawMap, () -> false);
        // The call uses String keys on an Integer‑based map → ClassCastException.
        assertThrows(ClassCastException.class, () -> map.subMap("a", "z"), "Supplying keys of the wrong type must raise ClassCastException");
    }

//     @Override
//     public V put(K key, V value) {
//         checkSealed();
//         return delegate.put(key, value);
//     }

//     @Override
//     public V remove(Object key) {
//         checkSealed();
//         return delegate.remove(key);
//     }

//     @Override
//     public void putAll(Map<? extends K, ? extends V> m) {
//         checkSealed();
//         delegate.putAll(m);
//     }

    @Override
    public void clear() {
        checkSealed();
        delegate.clear();
    }

//     @Override
//     public V putIfAbsent(K key, V value) {
//         checkSealed();
//         return delegate.putIfAbsent(key, value);
//     }

    @Override
    public boolean remove(Object key, Object value) {
        checkSealed();
        return delegate.remove(key, value);
    }

//     @Override
//     public boolean replace(K key, V oldValue, V newValue) {
//         checkSealed();
//         return delegate.replace(key, oldValue, newValue);
//     }

//     @Override
//     public V replace(K key, V value) {
//         checkSealed();
//         return delegate.replace(key, value);
//     }

//     @Override
//     public V computeIfAbsent(K key, java.util.function.Function<? super K, ? extends V> mappingFunction) {
//         checkSealed();
//         return delegate.computeIfAbsent(key, mappingFunction);
//     }

//     @Override
//     public V computeIfPresent(K key, java.util.function.BiFunction<? super K, ? super V, ? extends V> remappingFunction) {
//         checkSealed();
//         return delegate.computeIfPresent(key, remappingFunction);
//     }

//     @Override
//     public V compute(K key, java.util.function.BiFunction<? super K, ? super V, ? extends V> remappingFunction) {
//         checkSealed();
//         return delegate.compute(key, remappingFunction);
//     }

//     @Override
//     public V merge(K key, V value, java.util.function.BiFunction<? super V, ? super V, ? extends V> remappingFunction) {
//         checkSealed();
//         return delegate.merge(key, value, remappingFunction);
//     }

//     @Override
//     public Entry<K, V> pollFirstEntry() {
//         checkSealed();
//         return delegate.pollFirstEntry();
//     }

//     @Override
//     public Entry<K, V> pollLastEntry() {
//         checkSealed();
//         return delegate.pollLastEntry();
//     }

    /* -------------------------------------------------------------
     *  Read‑only operations – direct delegation
     * ------------------------------------------------------------- */
//     @Override
//     public Comparator<? super K> comparator() {
//         return delegate.comparator();
//     }

//     @Override
//     public K firstKey() {
//         return delegate.firstKey();
//     }

//     @Override
//     public K lastKey() {
//         return delegate.lastKey();
//     }

//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         return delegate.entrySet();
//     }

//     @Override
//     public Set<K> keySet() {
//         return delegate.keySet();
//     }

//     @Override
//     public Collection<V> values() {
//         return delegate.values();
//     }

    @Override
    public boolean containsKey(Object key) {
        return delegate.containsKey(key);
    }

    @Override
    public boolean containsValue(Object value) {
        return delegate.containsValue(value);
    }

//     @Override
//     public V get(Object key) {
//         return delegate.get(key);
//     }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public boolean isEmpty() {
        return delegate.isEmpty();
    }

//     @Override
//     public K lowerKey(K key) {
//         return delegate.lowerKey(key);
//     }

//     @Override
//     public K floorKey(K key) {
//         return delegate.floorKey(key);
//     }

//     @Override
//     public K ceilingKey(K key) {
//         return delegate.ceilingKey(key);
//     }

//     @Override
//     public K higherKey(K key) {
//         return delegate.higherKey(key);
//     }

//     @Override
//     public Entry<K, V> lowerEntry(K key) {
//         return delegate.lowerEntry(key);
//     }

//     @Override
//     public Entry<K, V> floorEntry(K key) {
//         return delegate.floorEntry(key);
//     }

//     @Override
//     public Entry<K, V> ceilingEntry(K key) {
//         return delegate.ceilingEntry(key);
//     }

//     @Override
//     public Entry<K, V> higherEntry(K key) {
//         return delegate.higherEntry(key);
//     }

//     @Override
//     public Entry<K, V> firstEntry() {
//         return delegate.firstEntry();
//     }

//     @Override
//     public Entry<K, V> lastEntry() {
//         return delegate.lastEntry();
//     }

//     @Override
//     public NavigableMap<K, V> descendingMap() {
//         return new SealableNavigableMap<>(delegate.descendingMap(), sealedSupplier);
//     }

//     @Override
//     public NavigableSet<K> navigableKeySet() {
//         return delegate.navigableKeySet();
//     }

//     @Override
//     public NavigableSet<K> descendingKeySet() {
//         return delegate.descendingKeySet();
//     }

    /* -------------------------------------------------------------
     *  Sub‑map handling – custom view with sealing and upper‑bound rule
     * ------------------------------------------------------------- */
//     @Override
//     public SortedMap<K, V> subMap(K fromKey, K toKey) {
//         // SortedMap contract: inclusive lower, exclusive upper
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
//         // Validate key types early – this will throw ClassCastException
//         // if the supplied keys are not comparable to the map's keys.
//         if (delegate.comparator() != null) {
//             // comparator will throw ClassCastException if types are incompatible
//             delegate.comparator().compare(fromKey, toKey);
//         } else {
//             // rely on natural ordering – a cast to Comparable will trigger the exception
//             @SuppressWarnings("unchecked")
//             Comparable<? super K> c = (Comparable<? super K>) fromKey;
//             c.compareTo(toKey);
//         }
//         // The underlying map already enforces bounds, but we need to add the
//         // sealing behaviour and the special “upper‑bound‑is‑last” rule.
//         return new SubMapView<>(delegate.subMap(fromKey, fromInclusive, toKey, toInclusive), sealedSupplier, fromKey, toKey, fromInclusive, toInclusive);
//     }

//     @Override
//     public NavigableMap<K, V> headMap(K toKey, boolean inclusive) {
//         // Use the delegate's headMap and then wrap it.
//         return new SealableNavigableMap<>(delegate.headMap(toKey, inclusive), sealedSupplier);
//     }

    @Override
    public NavigableMap<K, V> tailMap(K fromKey, boolean inclusive) {
        return new SealableNavigableMap<>(delegate.tailMap(fromKey, inclusive), sealedSupplier);
    }
}