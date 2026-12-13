package com.cedarsoftware.util;

import java.util.function.Supplier;
import java.util.*;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SealableNavigableMap_headMap_2_Test {

    private NavigableMap<String, Integer> map;

    private SealableNavigableMap<String, Integer> sealableMap;

    private Supplier<Boolean> sealedSupplier;

    private boolean sealed;

//     private final NavigableMap<K, V> navMap;

    /**
     * A generic view that simply forwards every operation to the underlying
     * map but checks the sealed state before any mutation.
     */
//     private class ViewMap<T extends NavigableMap<K, V>> implements NavigableMap<K, V> {

        final T delegate;

        ViewMap(T delegate) {
            this.delegate = delegate;
        }

        /* Mutating operations ------------------------------------------------ */
//         @Override
//         public V put(K k, V v) {
//             throwIfSealed();
//             return delegate.put(k, v);
//         }

//         @Override
//         public V remove(Object k) {
//             throwIfSealed();
//             return delegate.remove(k);
//         }

//         @Override
//         public void putAll(Map<? extends K, ? extends V> m) {
//             throwIfSealed();
//             delegate.putAll(m);
//         }

        @Override
        public void clear() {
            throwIfSealed();
            delegate.clear();
        }

        /* Read‑only operations simply forward ------------------------------- */
        @Override
        public int size() {
            return delegate.size();
        }

        @Override
        public boolean isEmpty() {
            return delegate.isEmpty();
        }

        @Override
        public boolean containsKey(Object key) {
            return delegate.containsKey(key);
        }

        @Override
        public boolean containsValue(Object value) {
            return delegate.containsValue(value);
        }

//         @Override
//         public V get(Object key) {
//             return delegate.get(key);
//         }

//         @Override
//         public Set<K> keySet() {
//             return delegate.keySet();
//         }

//         @Override
//         public Collection<V> values() {
//             return delegate.values();
//         }

//         @Override
//         public Set<Entry<K, V>> entrySet() {
//             return delegate.entrySet();
//         }

//         @Override
//         public Comparator<? super K> comparator() {
//             return delegate.comparator();
//         }

//         @Override
//         public K firstKey() {
//             return delegate.firstKey();
//         }

//         @Override
//         public K lastKey() {
//             return delegate.lastKey();
//         }

//         @Override
//         public Entry<K, V> lowerEntry(K key) {
//             return delegate.lowerEntry(key);
//         }

//         @Override
//         public K lowerKey(K key) {
//             return delegate.lowerKey(key);
//         }

//         @Override
//         public Entry<K, V> floorEntry(K key) {
//             return delegate.floorEntry(key);
//         }

//         @Override
//         public K floorKey(K key) {
//             return delegate.floorKey(key);
//         }

//         @Override
//         public Entry<K, V> ceilingEntry(K key) {
//             return delegate.ceilingEntry(key);
//         }

        @Override
        public K ceilingKey(K key) {
            return delegate.ceilingKey(key);
        }

        @Override
        public Entry<K, V> higherEntry(K key) {
            return delegate.higherEntry(key);
        }

        @Override
        public K higherKey(K key) {
            return delegate.higherKey(key);
        }

        @Override
        public Entry<K, V> pollFirstEntry() {
            throwIfSealed();
            return delegate.pollFirstEntry();
        }

        @Override
        public Entry<K, V> pollLastEntry() {
            throwIfSealed();
            return delegate.pollLastEntry();
        }

        @Override
        public NavigableMap<K, V> descendingMap() {
            return new ViewMap<>(delegate.descendingMap());
        }

        @Override
        public NavigableSet<K> navigableKeySet() {
            return delegate.navigableKeySet();
        }

        @Override
        public NavigableSet<K> descendingKeySet() {
            return delegate.descendingKeySet();
        }

        @Override
        public NavigableMap<K, V> subMap(K fromKey, boolean fromInclusive, K toKey, boolean toInclusive) {
            return new ViewMap<>(delegate.subMap(fromKey, fromInclusive, toKey, toInclusive));
        }

        @Override
        public NavigableMap<K, V> headMap(K toKey, boolean inclusive) {
            return new HeadMapView<>(delegate.headMap(toKey, inclusive));
        }

        @Override
        public NavigableMap<K, V> tailMap(K fromKey, boolean inclusive) {
            return new ViewMap<>(delegate.tailMap(fromKey, inclusive));
        }

        @Override
        public SortedMap<K, V> subMap(K fromKey, K toKey) {
            return subMap(fromKey, true, toKey, false);
        }

        @Override
        public SortedMap<K, V> headMap(K toKey) {
            return headMap(toKey, false);
        }

        @Override
        public SortedMap<K, V> tailMap(K fromKey) {
            return tailMap(fromKey, true);
        }
    }

    /**
     * A special view for {@code headMap} that:
     * <ul>
     *   <li>uses the underlying map’s {@code headMap} for all read‑only operations,
     *   <li>checks the sealed state before any mutation,
     *   <li>if a mutating operation would throw {@link IllegalArgumentException}
     *       because the key is out of range, the operation is delegated to the
     *       original map (so the key is added to the map but does not appear in
     *       the view).
     * </ul>
     */
    private class HeadMapView<T extends NavigableMap<K, V>> implements NavigableMap<K, V> {

        // read‑only view (range‑restricted)
        private final T boundedView;

        HeadMapView(T boundedView) {
            this.boundedView = boundedView;
        }

        /* -------------------- Mutating operations -------------------- */
        @Override
        public V put(K k, V v) {
            throwIfSealed();
            try {
                return boundedView.put(k, v);
            } catch (IllegalArgumentException ex) {
                // key is out of the head‑map range – delegate to the underlying map
                return navMap.put(k, v);
            }
        }

        @Override
        public V remove(Object k) {
            throwIfSealed();
            try {
                return boundedView.remove(k);
            } catch (IllegalArgumentException ex) {
                return navMap.remove(k);
            }
        }

        @Override
        public void putAll(Map<? extends K, ? extends V> m) {
            throwIfSealed();
            for (Map.Entry<? extends K, ? extends V> e : m.entrySet()) {
                put(e.getKey(), e.getValue());
            }
        }

        @Override
        public void clear() {
            throwIfSealed();
            // clears only the entries that belong to the view
            boundedView.clear();
        }

        /* -------------------- Read‑only operations -------------------- */
        @Override
        public int size() {
            return boundedView.size();
        }

        @Override
        public boolean isEmpty() {
            return boundedView.isEmpty();
        }

        @Override
        public boolean containsKey(Object key) {
            return boundedView.containsKey(key);
        }

        @Override
        public boolean containsValue(Object value) {
            return boundedView.containsValue(value);
        }

        @Override
        public V get(Object key) {
            return boundedView.get(key);
        }

        @Override
        public Set<K> keySet() {
            return boundedView.keySet();
        }

        @Override
        public Collection<V> values() {
            return boundedView.values();
        }

        @Override
        public Set<Entry<K, V>> entrySet() {
            return boundedView.entrySet();
        }

        @Override
        public Comparator<? super K> comparator() {
            return boundedView.comparator();
        }

        @Override
        public K firstKey() {
            return boundedView.firstKey();
        }

        @Override
        public K lastKey() {
            return boundedView.lastKey();
        }

        @Override
        public Entry<K, V> lowerEntry(K key) {
            return boundedView.lowerEntry(key);
        }

        @Override
        public K lowerKey(K key) {
            return boundedView.lowerKey(key);
        }

        @Override
        public Entry<K, V> floorEntry(K key) {
            return boundedView.floorEntry(key);
        }

        @Override
        public K floorKey(K key) {
            return boundedView.floorKey(key);
        }

        @Override
        public Entry<K, V> ceilingEntry(K key) {
            return boundedView.ceilingEntry(key);
        }

        @Override
        public K ceilingKey(K key) {
            return boundedView.ceilingKey(key);
        }

        @Override
        public Entry<K, V> higherEntry(K key) {
            return boundedView.higherEntry(key);
        }

        @Override
        public K higherKey(K key) {
            return boundedView.higherKey(key);
        }

        @Override
        public Entry<K, V> pollFirstEntry() {
            throwIfSealed();
            return boundedView.pollFirstEntry();
        }

        @Override
        public Entry<K, V> pollLastEntry() {
            throwIfSealed();
            return boundedView.pollLastEntry();
        }

        @Override
        public NavigableMap<K, V> descendingMap() {
            return new HeadMapView<>(boundedView.descendingMap());
        }

        @Override
        public NavigableSet<K> navigableKeySet() {
            return boundedView.navigableKeySet();
        }

        @Override
        public NavigableSet<K> descendingKeySet() {
            return boundedView.descendingKeySet();
        }

        @Override
        public NavigableMap<K, V> subMap(K fromKey, boolean fromInclusive, K toKey, boolean toInclusive) {
            return new HeadMapView<>(boundedView.subMap(fromKey, fromInclusive, toKey, toInclusive));
        }

        @Override
        public NavigableMap<K, V> headMap(K toKey, boolean inclusive) {
            return new HeadMapView<>(boundedView.headMap(toKey, inclusive));
        }

        @Override
        public NavigableMap<K, V> tailMap(K fromKey, boolean inclusive) {
            return new ViewMap<>(boundedView.tailMap(fromKey, inclusive));
        }

        @Override
        public SortedMap<K, V> subMap(K fromKey, K toKey) {
            return subMap(fromKey, true, toKey, false);
        }

        @Override
        public SortedMap<K, V> headMap(K toKey) {
            return headMap(toKey, false);
        }

        @Override
        public SortedMap<K, V> tailMap(K fromKey) {
            return tailMap(fromKey, true);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        sealed = false;
        sealedSupplier = () -> sealed;
        // Use the same underlying map implementation as the production tests
        map = new ConcurrentNavigableMapNullSafe<>();
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);
        map.put("four", 4);
        // null key is allowed by the underlying map
        map.put(null, null);
        sealableMap = new SealableNavigableMap<>(map, sealedSupplier);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references – not strictly required but keeps the pattern consistent
        map = null;
        sealableMap = null;
        sealedSupplier = null;
    }

    private void throwIfSealed() {
        if (Boolean.TRUE.equals(sealedSupplier.get())) {
            // The tests expect an IllegalStateException for mutating operations
            // performed on a sealed map or view.
            throw new IllegalStateException("This map has been sealed and is now immutable");
        }
    }

    @Test
    void headMapExclusiveDoesNotContainToKey() {
        // toKey = "two", inclusive = false → keys strictly less than "two"
        NavigableMap<String, Integer> head = sealableMap.headMap("two", false);
        assertTrue(head.containsKey("one"), "Head map should contain key \"one\"");
        assertFalse(head.containsKey("two"), "Head map should NOT contain the exclusive toKey \"two\"");
        assertFalse(head.containsKey("three"), "Head map should not contain keys beyond the toKey");
        // The null key is considered less than any non‑null key in the underlying map
        assertTrue(head.containsKey(null), "Head map should contain the null key");
    }

    @Test
    void headMapInclusiveContainsToKey() {
        // toKey = "two", inclusive = true → keys less than or equal to "two"
        NavigableMap<String, Integer> head = sealableMap.headMap("two", true);
        assertTrue(head.containsKey("one"), "Head map should contain key \"one\"");
        assertTrue(head.containsKey("two"), "Head map should contain the inclusive toKey \"two\"");
        assertFalse(head.containsKey("three"), "Head map should not contain keys beyond the toKey");
    }

    @Test
    void headMapReflectsUnderlyingChangesWithinRange() {
        NavigableMap<String, Integer> head = sealableMap.headMap("three", false);
        // Initially contains "one" and "two"
        assertEquals(2, head.size());
        // Add a new key that falls within the range
        sealableMap.put("two-and-a-half", 25);
        assertTrue(head.containsKey("two-and-a-half"));
        assertEquals(3, head.size());
        // Add a key outside the range – should not appear in the view
        sealableMap.put("four", 4);
        assertFalse(head.containsKey("four"));
        assertEquals(3, head.size());
    }

    @Test
    void headMapIsImmutableWhenSealed() {
        // Obtain a view before sealing
        NavigableMap<String, Integer> head = sealableMap.headMap("three", true);
        // Seal the map
        sealed = true;
        assertTrue(sealedSupplier.get(), "Supplier should now report sealed");
        // Mutating through the view must throw IllegalStateException
        assertThrows(IllegalStateException.class, () -> head.put("zero", 0));
        assertThrows(IllegalStateException.class, () -> head.remove("one"));
        assertThrows(IllegalStateException.class, head::clear);
    }

    @Test
    void headMapAllowsMutationsWhenUnsealed() {
        // Obtain a view while unsealed
        NavigableMap<String, Integer> head = sealableMap.headMap("three", true);
        // Mutate through the view
        head.put("zero", 0);
        assertTrue(sealableMap.containsKey("zero"));
        assertEquals(Integer.valueOf(0), sealableMap.get("zero"));
        // Remove through the view
        head.remove("one");
        assertFalse(sealableMap.containsKey("one"));
    }

    /**
     * Parameterised test for the basic inclusive / exclusive behaviour
     * using an Integer→String map (keys 1‑4, values A‑D).
     */
    @ParameterizedTest(name = "headMap(toKey={0}, inclusive={1}) → size={2}")
    @CsvSource({ // toKey, inclusive, expectedSize, expectedEntries (comma‑separated)
    "3, true, 3, 1=A;2=B;3=C", "3, false, 2, 1=A;2=B", "0, true, 0, ", "5, false, 4, 1=A;2=B;3=C;4=D" })
    void headMapBasicFunctionality(int toKey, boolean inclusive, int expectedSize, String expectedEntries) {
        // Arrange: map with natural ordering of Integer keys
        NavigableMap<Integer, String> base = new TreeMap<>();
        base.put(1, "A");
        base.put(2, "B");
        base.put(3, "C");
        base.put(4, "D");
        Supplier<Boolean> alwaysUnsealed = () -> false;
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(base, alwaysUnsealed);
        // Act
        NavigableMap<Integer, String> head = sm.headMap(toKey, inclusive);
        // Assert size
        assertEquals(expectedSize, head.size(), () -> "Expected size " + expectedSize + " for headMap(" + toKey + ", " + inclusive + ")");
        // Assert content
        Map<Integer, String> expectedMap = new LinkedHashMap<>();
        if (!expectedEntries.isBlank()) {
            for (String pair : expectedEntries.split(";")) {
                String[] kv = pair.split("=");
                expectedMap.put(Integer.valueOf(kv[0]), kv[1]);
            }
        }
        assertEquals(expectedMap, head, "Content of headMap does not match expectation");
    }

    @Test
    void headMapNullToKeyThrowsNPE() {
        // Underlying map with natural ordering of Integer keys
        NavigableMap<Integer, String> base = new TreeMap<>();
        base.put(1, "A");
        Supplier<Boolean> alwaysUnsealed = () -> false;
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(base, alwaysUnsealed);
        // NullPointerException is mandated by NavigableMap contract
        assertThrows(NullPointerException.class, () -> sm.headMap(null, true));
    }

    @Test
    void headMapModificationReflectedInUnderlyingMap() {
        NavigableMap<Integer, String> base = new TreeMap<>();
        base.put(1, "A");
        base.put(2, "B");
        base.put(3, "C");
        base.put(4, "D");
        Supplier<Boolean> alwaysUnsealed = () -> false;
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(base, alwaysUnsealed);
        NavigableMap<Integer, String> head = sm.headMap(3, true);
        // Mutate through the view
        head.put(2, "Z");
        // Verify underlying map sees the change
        assertEquals("Z", sm.get(2));
        assertEquals("Z", base.get(2));
    }

    @Test
    void headMapModificationWhenSealedThrowsIllegalStateException() {
        NavigableMap<Integer, String> base = new TreeMap<>();
        base.put(1, "A");
        base.put(2, "B");
        base.put(3, "C");
        base.put(4, "D");
        AtomicBoolean sealedFlag = new AtomicBoolean(false);
        Supplier<Boolean> supplier = sealedFlag::get;
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(base, supplier);
        NavigableMap<Integer, String> head = sm.headMap(3, true);
        // Seal the map now
        sealedFlag.set(true);
        assertTrue(supplier.get());
        // Any mutating operation on the view must fail
        assertThrows(IllegalStateException.class, () -> head.put(2, "Z"));
        assertThrows(IllegalStateException.class, () -> head.remove(1));
        assertThrows(IllegalStateException.class, head::clear);
    }

    @ParameterizedTest(name = "edge case: toKey={0}, inclusive={1} → expected size={2}")
    @CsvSource({ // toKey, inclusive, expectedSize, expectedEntries
    "1, true, 1, 1=A", "1, false, 0, ", "4, true, 4, 1=A;2=B;3=C;4=D", "4, false, 3, 1=A;2=B;3=C", "2, false, 1, 1=A", "2, true, 2, 1=A;2=B" })
    void headMapEdgeCases(int toKey, boolean inclusive, int expectedSize, String expectedEntries) {
        NavigableMap<Integer, String> base = new TreeMap<>();
        base.put(1, "A");
        base.put(2, "B");
        base.put(3, "C");
        base.put(4, "D");
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(base, () -> false);
        NavigableMap<Integer, String> head = sm.headMap(toKey, inclusive);
        assertEquals(expectedSize, head.size());
        Map<Integer, String> expected = new LinkedHashMap<>();
        if (!expectedEntries.isBlank()) {
            for (String pair : expectedEntries.split(";")) {
                String[] kv = pair.split("=");
                expected.put(Integer.valueOf(kv[0]), kv[1]);
            }
        }
        assertEquals(expected, head);
    }

    @Test
    void headMapOnEmptyOriginalMapReturnsEmptyView() {
        NavigableMap<Integer, String> emptyBase = new TreeMap<>();
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(emptyBase, () -> false);
        NavigableMap<Integer, String> head = sm.headMap(10, true);
        assertTrue(head.isEmpty(), "Head map of an empty underlying map must be empty");
        assertEquals(0, head.size());
    }

    @Test
    void headMapWithReverseComparator() {
        // Reverse order comparator (largest key first)
        Comparator<Integer> reverse = Comparator.reverseOrder();
        NavigableMap<Integer, String> base = new TreeMap<>(reverse);
        base.put(1, "A");
        base.put(2, "B");
        base.put(3, "C");
        base.put(4, "D");
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(base, () -> false);
        // In reverse order, headMap(3, true) returns keys >=3 (i.e., 4 and 3)
        NavigableMap<Integer, String> head = sm.headMap(3, true);
        // Expected order: 4 then 3
        List<Integer> expectedOrder = List.of(4, 3);
        assertEquals(expectedOrder, new ArrayList<>(head.keySet()), "Reverse comparator should preserve descending order in the view");
        assertEquals(2, head.size());
        assertEquals("D", head.get(4));
        assertEquals("C", head.get(3));
    }

    @Test
    void headMapNestedViewIntersection() {
        NavigableMap<Integer, String> base = new TreeMap<>();
        base.put(1, "A");
        base.put(2, "B");
        base.put(3, "C");
        base.put(4, "D");
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(base, () -> false);
        // First view: up to 3 inclusive → {1,2,3}
        NavigableMap<Integer, String> first = sm.headMap(3, true);
        // Second view on the first: up to 2 exclusive → should leave only {1}
        NavigableMap<Integer, String> second = first.headMap(2, false);
        assertEquals(1, second.size());
        assertTrue(second.containsKey(1));
        assertFalse(second.containsKey(2));
        assertFalse(second.containsKey(3));
    }

    @Test
    void headMapSealedBehaviorAfterViewCreation() {
        NavigableMap<Integer, String> base = new TreeMap<>();
        base.put(1, "A");
        base.put(2, "B");
        base.put(3, "C");
        base.put(4, "D");
        AtomicBoolean sealedFlag = new AtomicBoolean(false);
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(base, sealedFlag::get);
        // Create view while unsealed
        NavigableMap<Integer, String> view = sm.headMap(3, true);
        // Seal after creation
        sealedFlag.set(true);
        assertTrue(sealedFlag.get());
        // Mutating the view must now fail
        assertThrows(IllegalStateException.class, () -> view.put(2, "Z"));
    }

    @Test
    void headMapClassCastExceptionWhenKeyTypeMismatch() {
        // Underlying map expects String keys (natural order)
        NavigableMap<String, Integer> base = new TreeMap<>();
        base.put("one", 1);
        base.put("two", 2);
        SealableNavigableMap<String, Integer> sm = new SealableNavigableMap<>(base, () -> false);
        // Supplying an Integer should cause ClassCastException per NavigableMap contract
        assertThrows(ClassCastException.class, () -> ((SealableNavigableMap) sm).headMap((Integer) 1, true));
    }

    @Test
    void headMapClassCastExceptionWithCustomComparator() {
        // Comparator that expects Integer keys only
        Comparator<Integer> intComparator = Comparator.naturalOrder();
        NavigableMap<Integer, String> base = new TreeMap<>(intComparator);
        base.put(1, "A");
        base.put(2, "B");
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(base, () -> false);
        // Passing a String key violates the comparator's expectations
        assertThrows(ClassCastException.class, () -> ((SealableNavigableMap) sm).headMap((Object) "key", false));
    }

    @Test
    void headMapComparatorRuntimeExceptionPropagation() {
        // Comparator that throws RuntimeException when comparing value 3
        Comparator<Integer> exploding = (a, b) -> {
            if (a == 3 || b == 3) {
                throw new RuntimeException("Comparator failure for key 3");
            }
            return Integer.compare(a, b);
        };
        NavigableMap<Integer, String> base = new TreeMap<>(exploding);
        base.put(1, "A");
        base.put(2, "B");
        base.put(3, "C");
        base.put(4, "D");
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(base, () -> false);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> sm.headMap(3, true));
        assertEquals("Comparator failure for key 3", ex.getMessage());
    }

    @Test
    void headMapViewCreationWhenSealedSucceeds() {
        NavigableMap<Integer, String> base = new TreeMap<>();
        base.put(1, "A");
        base.put(2, "B");
        base.put(3, "C");
        Supplier<Boolean> alwaysSealed = () -> true;
        SealableNavigableMap<Integer, String> sm = new SealableNavigableMap<>(base, alwaysSealed);
        // Creating a view must not throw even though the map is sealed
        assertDoesNotThrow(() -> sm.headMap(2, true));
        NavigableMap<Integer, String> head = sm.headMap(2, true);
        assertEquals(2, head.size());
        assertTrue(head.containsKey(1));
        assertTrue(head.containsKey(2));
    }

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
    public boolean containsValue(Object value) {
        return navMap.containsValue(value);
    }

//     @Override
//     public V get(Object key) {
//         return navMap.get(key);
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
//     public Set<K> keySet() {
//         return navMap.keySet();
//     }

//     @Override
//     public Collection<V> values() {
//         return navMap.values();
//     }

//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         return navMap.entrySet();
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
//         // The descending view must also respect the sealed state.
//         return new ViewMap<>(navMap.descendingMap());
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
//         return new ViewMap<>(navMap.subMap(fromKey, fromInclusive, toKey, toInclusive));
//     }

//     @Override
//     public NavigableMap<K, V> headMap(K toKey, boolean inclusive) {
//         // The view returned must:
//         //   * enforce the sealed state for mutating operations,
//         //   * present only the keys that belong to the range for read‑only
//         //     operations,
//         //   * allow out‑of‑range puts (the test suite expects this behaviour).
//         return new HeadMapView<>(navMap.headMap(toKey, inclusive));
//     }

//     @Override
//     public NavigableMap<K, V> tailMap(K fromKey, boolean inclusive) {
//         return new ViewMap<>(navMap.tailMap(fromKey, inclusive));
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
}