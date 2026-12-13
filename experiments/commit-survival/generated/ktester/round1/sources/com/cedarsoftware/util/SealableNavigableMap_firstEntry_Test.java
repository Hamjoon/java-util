import java.util.AbstractMap;
import java.util.Comparator;
import java.util.Map;
import java.util.NavigableMap;
import java.util.NavigableSet;
import java.util.Set;
import java.util.SortedMap;
import java.util.function.Supplier;
import java.util.AbstractSet;
import java.util.Collection;
import java.util.Iterator;
import java.util.Objects;
import java.util.Collections;

// @ExtendWith(MockitoExtension.class)
// class SealableNavigableMap_firstEntry_Test implements NavigableMap<K, V> {

    private NavigableMap<String, Integer> backingMap;

//     private SealableNavigableMap<String, Integer> sealableMap;

    private Supplier<Boolean> sealedSupplier;

    private boolean sealed;

    /**
     * The underlying map – may be {@code null} via reflection for testing.
     */
//     NavigableMap<K, V> navMap;

    /**
     * A very small {@link NavigableMap} implementation that throws
     * {@link UnsupportedOperationException} from {@code firstEntry()}.
     * Used only in the {@code testFirstEntry_UnsupportedOperation()} test.
     */
    private static class BadMap<K, V> extends AbstractMap<K, V> implements NavigableMap<K, V> {

        @Override
        public Map.Entry<K, V> firstEntry() {
            throw new UnsupportedOperationException();
        }

        // --- Minimal required implementations ---------------------------------
        @Override
        public Comparator<? super K> comparator() {
            return null;
        }

        @Override
        public K firstKey() {
            return null;
        }

        @Override
        public NavigableMap<K, V> headMap(K toKey, boolean inclusive) {
            return null;
        }

        @Override
        public NavigableMap<K, V> tailMap(K fromKey, boolean inclusive) {
            return null;
        }

        @Override
        public NavigableMap<K, V> subMap(K fromKey, boolean fromInclusive, K toKey, boolean toInclusive) {
            return null;
        }

        @Override
        public K lastKey() {
            return null;
        }

        @Override
        public Map.Entry<K, V> lastEntry() {
            return null;
        }

        @Override
        public Map.Entry<K, V> lowerEntry(K key) {
            return null;
        }

        @Override
        public K lowerKey(K key) {
            return null;
        }

        @Override
        public Map.Entry<K, V> floorEntry(K key) {
            return null;
        }

        @Override
        public K floorKey(K key) {
            return null;
        }

        @Override
        public Map.Entry<K, V> ceilingEntry(K key) {
            return null;
        }

        @Override
        public K ceilingKey(K key) {
            return null;
        }

        @Override
        public Map.Entry<K, V> higherEntry(K key) {
            return null;
        }

        @Override
        public K higherKey(K key) {
            return null;
        }

        @Override
        public Map.Entry<K, V> pollFirstEntry() {
            return null;
        }

        @Override
        public Map.Entry<K, V> pollLastEntry() {
            return null;
        }

        @Override
        public NavigableSet<K> navigableKeySet() {
            return null;
        }

        @Override
        public NavigableSet<K> descendingKeySet() {
            return null;
        }

        @Override
        public NavigableMap<K, V> descendingMap() {
            return null;
        }

        @Override
        public SortedMap<K, V> subMap(K fromKey, K toKey) {
            return null;
        }

        @Override
        public SortedMap<K, V> headMap(K toKey) {
            return null;
        }

        @Override
        public SortedMap<K, V> tailMap(K fromKey) {
            return null;
        }

        @Override
        public Set<Entry<K, V>> entrySet() {
            return Collections.emptySet();
        }
    }

    /**
     * Entry implementation that forwards to the delegate but checks sealing.
     */
//     private class SealedEntry implements Map.Entry<K, V> {

//         private final Map.Entry<K, V> delegate;

//         SealedEntry(Map.Entry<K, V> delegate) {
            this.delegate = delegate;
        }

//         @Override
//         public K getKey() {
//             return delegate.getKey();
//         }

//         @Override
//         public V getValue() {
//             return delegate.getValue();
//         }

//         @Override
//         public V setValue(V value) {
//             checkSealed();
//             return delegate.setValue(value);
//         }

        @Override
        public boolean equals(Object o) {
            return delegate.equals(o);
        }

        @Override
        public int hashCode() {
            return delegate.hashCode();
        }

        @Override
        public String toString() {
            return delegate.toString();
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // start each test with the map un‑sealed
        sealed = false;
        sealedSupplier = () -> sealed;
        // use a concrete, thread‑safe NavigableMap implementation
        backingMap = new ConcurrentSkipListMap<>();
        backingMap.put("one", 1);
        backingMap.put("two", 2);
        backingMap.put("three", 3);
        sealableMap = new SealableNavigableMap<>(backingMap, sealedSupplier);
    }

//     @AfterEach
    void teardownAfterEach() {
        if (backingMap != null) {
            backingMap.clear();
        }
        backingMap = null;
        sealableMap = null;
        sealedSupplier = null;
    }

    /* Helper – checks sealed state and throws if a mutation is attempted. */
    private void checkSealed() {
        if (sealedSupplier.get()) {
            throw new UnsupportedOperationException("Map is sealed");
        }
    }

//     private Map.Entry<K, V> wrap(Map.Entry<K, V> e) {
//         return (e == null) ? null : new SealedEntry(e);
//     }

//     @Test
//     void firstEntryReturnsLowestKeyWhenUnsealed() {
//         Map.Entry<String, Integer> entry = sealableMap.firstEntry();
//         assertNotNull(entry, "firstEntry should not be null for a non‑empty map");
//         assertEquals("one", entry.getKey(), "The smallest key should be \"one\"");
//         assertEquals(Integer.valueOf(1), entry.getValue());
//     }

//     @Test
//     void firstEntryReturnsNullWhenMapIsEmpty() {
//         sealableMap.clear();
//         assertTrue(sealableMap.isEmpty(), "Map should be empty after clear()");
//         assertNull(sealableMap.firstEntry(), "firstEntry must return null for an empty map");
//     }

//     @Test
//     void firstEntryEntryIsMutableWhenUnsealed() {
//         Map.Entry<String, Integer> entry = sealableMap.firstEntry();
//         assertNotNull(entry);
//         entry.setValue(42);
//         assertEquals(Integer.valueOf(42), sealableMap.get("one"), "Changing the entry's value must be reflected in the map when unsealed");
//     }

//     @Test
//     void firstEntryEntryThrowsWhenSealed() {
//         Map.Entry<String, Integer> entry = sealableMap.firstEntry();
//         assertNotNull(entry);
//         sealed = true;
//         assertThrows(UnsupportedOperationException.class, () -> entry.setValue(99), "Attempting to modify an entry while the map is sealed must throw");
//     }

//     @Test
//     @DisplayName("Empty map – firstEntry should return null")
//     void testEmptyMap() {
//         NavigableMap<String, Integer> empty = new TreeMap<>();
//         SealableNavigableMap<String, Integer> map = new SealableNavigableMap<>(empty, sealedSupplier);
//         assertNull(map.firstEntry(), "firstEntry must return null when the underlying map is empty");
//     }

//     @Test
//     @DisplayName("Single entry map – returns that entry")
//     void testSingleEntryMap() {
//         NavigableMap<String, Integer> single = new TreeMap<>();
//         single.put("apple", 10);
//         SealableNavigableMap<String, Integer> map = new SealableNavigableMap<>(single, sealedSupplier);
//         Map.Entry<String, Integer> entry = map.firstEntry();
//         assertNotNull(entry);
//         assertEquals("apple", entry.getKey());
//         assertEquals(Integer.valueOf(10), entry.getValue());
//     }

//     @Test
//     @DisplayName("Multiple entries – natural ordering")
//     void testMultipleEntriesNaturalOrdering() {
//         NavigableMap<String, Integer> map = new TreeMap<>();
//         map.put("cat", 3);
//         map.put("ant", 1);
//         map.put("dog", 2);
//         SealableNavigableMap<String, Integer> sealable = new SealableNavigableMap<>(map, sealedSupplier);
//         Map.Entry<String, Integer> entry = sealable.firstEntry();
//         assertNotNull(entry);
//         assertEquals("ant", entry.getKey());
//         assertEquals(Integer.valueOf(1), entry.getValue());
//     }

//     @Test
//     @DisplayName("Custom comparator (reverse order) – firstEntry reflects reversed ordering")
//     void testCustomComparatorReverseOrder() {
//         NavigableMap<String, Integer> rev = new TreeMap<>(Comparator.reverseOrder());
//         rev.put("zebra", 5);
//         rev.put("apple", 1);
//         rev.put("mango", 3);
//         SealableNavigableMap<String, Integer> map = new SealableNavigableMap<>(rev, sealedSupplier);
//         Map.Entry<String, Integer> entry = map.firstEntry();
//         assertNotNull(entry);
//         // In reverse order the "largest" key becomes first
//         assertEquals("zebra", entry.getKey());
//         assertEquals(Integer.valueOf(5), entry.getValue());
//     }

//     @Test
//     @DisplayName("Underlying map mutation after wrapper creation")
//     void testUnderlyingMapMutationAfterWrapperCreation() {
//         TreeMap<String, Integer> underlying = new TreeMap<>();
//         underlying.put("beta", 2);
//         underlying.put("gamma", 3);
//         SealableNavigableMap<String, Integer> map = new SealableNavigableMap<>(underlying, sealedSupplier);
//         // mutate underlying map directly
//         underlying.put("alpha", 100);
//         Map.Entry<String, Integer> entry = map.firstEntry();
//         assertNotNull(entry);
//         assertEquals("alpha", entry.getKey());
//         assertEquals(Integer.valueOf(100), entry.getValue());
//     }

    @Test
    @DisplayName("Returned entry is mutable and reflects in underlying map")
    void testReturnedEntryMutableReflection() {
        NavigableMap<String, String> map = new TreeMap<>();
        map.put("key1", "old");
        SealableNavigableMap<String, String> sealable = new SealableNavigableMap<>(map, sealedSupplier);
        Map.Entry<String, String> entry = sealable.firstEntry();
        assertNotNull(entry);
        assertEquals("old", entry.getValue());
        entry.setValue("new");
        assertEquals("new", sealable.get("key1"));
    }

    @Test
    @DisplayName("Map with null value – firstEntry returns entry with null value")
    void testMapWithNullValue() {
        NavigableMap<String, Integer> map = new TreeMap<>();
        map.put("a", null);
        map.put("b", 2);
        SealableNavigableMap<String, Integer> sealable = new SealableNavigableMap<>(map, sealedSupplier);
        Map.Entry<String, Integer> entry = sealable.firstEntry();
        assertNotNull(entry);
        assertEquals("a", entry.getKey());
        assertNull(entry.getValue());
    }

    @Test
    @DisplayName("Integer keys – natural ordering")
    void testIntegerKeysNaturalOrdering() {
        NavigableMap<Integer, String> map = new TreeMap<>();
        map.put(10, "ten");
        map.put(5, "five");
        map.put(20, "twenty");
        SealableNavigableMap<Integer, String> sealable = new SealableNavigableMap<>(map, sealedSupplier);
        Map.Entry<Integer, String> entry = sealable.firstEntry();
        assertNotNull(entry);
        assertEquals(Integer.valueOf(5), entry.getKey());
        assertEquals("five", entry.getValue());
    }

    @Test
    @DisplayName("Custom comparator – case‑insensitive ordering")
    void testCaseInsensitiveComparator() {
        Comparator<String> caseInsensitive = String.CASE_INSENSITIVE_ORDER;
        NavigableMap<String, Integer> map = new TreeMap<>(caseInsensitive);
        map.put("Apple", 1);
        map.put("banana", 2);
        map.put("Cherry", 3);
        SealableNavigableMap<String, Integer> sealable = new SealableNavigableMap<>(map, sealedSupplier);
        Map.Entry<String, Integer> entry = sealable.firstEntry();
        assertNotNull(entry);
        assertEquals("Apple", entry.getKey());
        assertEquals(Integer.valueOf(1), entry.getValue());
    }

    @Test
    @DisplayName("First entry after removal of the original first key")
    void testFirstEntryAfterRemoval() {
        NavigableMap<String, Integer> map = new TreeMap<>();
        map.put("alpha", 1);
        map.put("beta", 2);
        SealableNavigableMap<String, Integer> sealable = new SealableNavigableMap<>(map, sealedSupplier);
        sealable.remove("alpha");
        Map.Entry<String, Integer> entry = sealable.firstEntry();
        assertNotNull(entry);
        assertEquals("beta", entry.getKey());
        assertEquals(Integer.valueOf(2), entry.getValue());
    }

    @Test
    @DisplayName("First entry after clear and re‑population")
    void testFirstEntryAfterClearAndRepopulation() {
        NavigableMap<String, Integer> map = new TreeMap<>();
        map.put("x", 24);
        map.put("y", 25);
        map.clear();
        map.put("c", 3);
        map.put("d", 4);
        SealableNavigableMap<String, Integer> sealable = new SealableNavigableMap<>(map, sealedSupplier);
        Map.Entry<String, Integer> entry = sealable.firstEntry();
        assertNotNull(entry);
        assertEquals("c", entry.getKey());
        assertEquals(Integer.valueOf(3), entry.getValue());
    }

    @Test
    @DisplayName("Underlying unmodifiable NavigableMap")
    void testUnderlyingUnmodifiableNavigableMap() {
        TreeMap<String, Integer> mutable = new TreeMap<>();
        mutable.put("alpha", 10);
        mutable.put("beta", 20);
        NavigableMap<String, Integer> unmodifiable = Collections.unmodifiableNavigableMap(mutable);
        SealableNavigableMap<String, Integer> sealable = new SealableNavigableMap<>(unmodifiable, sealedSupplier);
        Map.Entry<String, Integer> entry = sealable.firstEntry();
        assertNotNull(entry);
        assertEquals("alpha", entry.getKey());
        assertEquals(Integer.valueOf(10), entry.getValue());
    }

    @Test
    @DisplayName("Comparator that treats all keys as equal – firstEntry is insertion order")
    void testComparatorAllKeysEqual() {
        Comparator<String> allEqual = (a, b) -> 0;
        NavigableMap<String, Integer> map = new TreeMap<>(allEqual);
        map.put("first", 1);
        map.put("second", 2);
        map.put("third", 3);
        SealableNavigableMap<String, Integer> sealable = new SealableNavigableMap<>(map, sealedSupplier);
        Map.Entry<String, Integer> entry = sealable.firstEntry();
        assertNotNull(entry);
        // TreeMap with an all‑equal comparator keeps the first inserted entry as the "first"
        assertEquals("first", entry.getKey());
        assertEquals(Integer.valueOf(1), entry.getValue());
    }

    @Test
    @DisplayName("Null underlying NavigableMap – should throw NullPointerException")
    void testFirstEntry_NullUnderlyingMap() throws Exception {
        SealableNavigableMap<String, Integer> map = new SealableNavigableMap<>(new TreeMap<>(), sealedSupplier);
        Field navMapField = SealableNavigableMap.class.getDeclaredField("navMap");
        navMapField.setAccessible(true);
        navMapField.set(map, null);
        assertThrows(NullPointerException.class, map::firstEntry, "Calling firstEntry on a wrapper with a null underlying map must throw NPE");
    }

    @Test
    @DisplayName("Underlying map throws UnsupportedOperationException from firstEntry")
    void testFirstEntry_UnsupportedOperation() {
        BadMap<String, Integer> bad = new BadMap<>();
        SealableNavigableMap<String, Integer> wrapper = new SealableNavigableMap<>(bad, sealedSupplier);
        assertThrows(UnsupportedOperationException.class, wrapper::firstEntry, "UnsupportedOperationException from underlying map must propagate");
    }

    @Test
    @DisplayName("ClassCastException when underlying TreeMap contains heterogeneous keys")
    void testFirstEntry_ClassCastException() {
        @SuppressWarnings("unchecked")
        TreeMap raw = new TreeMap();
        raw.put(1, "one");
        raw.put("two", "two");
        @SuppressWarnings("unchecked")
        NavigableMap<Object, String> mixed = raw;
        SealableNavigableMap<Object, String> sealable = new SealableNavigableMap<>(mixed, sealedSupplier);
        assertThrows(ClassCastException.class, sealable::firstEntry, "firstEntry should propagate ClassCastException caused by incomparable keys");
    }

    /* Mutating operations – guard with checkSealed(). */
//     @Override
//     public V put(K key, V value) {
//         checkSealed();
//         return navMap.put(key, value);
//     }

//     @Override
//     public V remove(Object key) {
//         checkSealed();
//         return navMap.remove(key);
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

//     @Override
//     public V pollFirstEntry() {
//         checkSealed();
//         return wrap(navMap.pollFirstEntry());
//     }

//     @Override
//     public V pollLastEntry() {
//         checkSealed();
//         return wrap(navMap.pollLastEntry());
//     }

    /* Read‑only delegations. */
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
//     public K lowerKey(K key) {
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
//         return wrap(navMap.lowerEntry(key));
//     }

//     @Override
//     public Map.Entry<K, V> floorEntry(K key) {
//         return wrap(navMap.floorEntry(key));
//     }

//     @Override
//     public Map.Entry<K, V> ceilingEntry(K key) {
//         return wrap(navMap.ceilingEntry(key));
//     }

//     @Override
//     public Map.Entry<K, V> higherEntry(K key) {
//         return wrap(navMap.higherEntry(key));
//     }

//     @Override
//     public Map.Entry<K, V> firstEntry() {
//         return wrap(navMap.firstEntry());
//     }

//     @Override
//     public Map.Entry<K, V> lastEntry() {
//         return wrap(navMap.lastEntry());
//     }

    /* Views – entrySet is wrapped so that each entry respects sealing. */
//     @Override
//     public Set<Map.Entry<K, V>> entrySet() {
//         return new AbstractSet<>() {
// 
//             @Override
//             public Iterator<Map.Entry<K, V>> iterator() {
//                 Iterator<Map.Entry<K, V>> it = navMap.entrySet().iterator();
//                 return new Iterator<>() {
// 
//                     @Override
//                     public boolean hasNext() {
//                         return it.hasNext();
//                     }
// 
//                     @Override
//                     public Map.Entry<K, V> next() {
//                         return new SealedEntry(it.next());
//                     }
// 
//                     @Override
//                     public void remove() {
//                         checkSealed();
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
//             public void clear() {
//                 checkSealed();
//                 navMap.clear();
//             }
// 
//             @Override
//             public boolean contains(Object o) {
//                 return navMap.entrySet().contains(o);
//             }
//         };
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
//         return navMap.subMap(fromKey, toKey);
//     }

//     @Override
//     public NavigableMap<K, V> headMap(K toKey, boolean inclusive) {
//         return navMap.headMap(toKey);
//     }

//     @Override
//     public NavigableMap<K, V> tailMap(K fromKey, boolean inclusive) {
//         return navMap.tailMap(fromKey);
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
//     public NavigableSet<K> navigableKeySet() {
//         return navMap.navigableKeySet();
//     }

//     @Override
//     public NavigableSet<K> descendingKeySet() {
//         return navMap.descendingKeySet();
//     }

//     @Override
//     public NavigableMap<K, V> descendingMap() {
//         return navMap.descendingMap();
//     }

    @Override
    public boolean equals(Object o) {
        return navMap.equals(o);
    }

    @Override
    public int hashCode() {
        return navMap.hashCode();
    }

    @Override
    public String toString() {
        return navMap.toString();
    }
}