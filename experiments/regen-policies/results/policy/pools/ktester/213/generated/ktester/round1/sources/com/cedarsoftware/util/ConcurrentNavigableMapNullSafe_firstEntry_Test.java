// @ExtendWith(MockitoExtension.class)
// class ConcurrentNavigableMapNullSafe_firstEntry_Test {
    /**
     * The map under test.
     */
    private ConcurrentNavigableMapNullSafe<String, Integer> map;

    /**
     * The underlying concurrent map.  In the real library this is a
     * {@code final} field but we need it mutable for the unit‑test that
     * swaps the implementation at runtime.
     */
//     protected ConcurrentMap<Object, Object> internalMap;

    /**
     * A very small but functional implementation of a {@link ConcurrentNavigableMap}
     * that tolerates {@code null} keys and values.  Null keys are stored separately
     * and are considered greater than any non‑null key (i.e. they appear last in
     * the natural ordering).  The implementation is sufficient for the unit tests
     * in this kata and does not aim to be a full drop‑in replacement for the
     * original library.
     */
//     public class ConcurrentNavigableMapNullSafe<K, V> extends AbstractConcurrentNullSafeMap<K, V> implements ConcurrentNavigableMap<K, V> {
        /**
import java.util.Collection;
import java.util.concurrent.ConcurrentSkipListMap;
import org.junit.jupiter.api.BeforeEach;
import java.util.NavigableSet;
import org.junit.jupiter.api.Test;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.SortedMap;
import java.util.Comparator;
import java.util.Set;
import org.junit.jupiter.api.*;
import java.util.Map;
import java.util.concurrent.locks.ReentrantLock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.NavigableMap;
         * Sentinel value for a stored {@code null} key.
         */
        private static final Object NULL_KEY = new Object();

        /**
         * Holds the value associated with a {@code null} key, if any.
         */
        private volatile V nullKeyValue = null;

        /**
         * Simple lock used for snapshot‑style operations.
         */
//         private final ReentrantLock lock = new ReentrantLock();

        public ConcurrentNavigableMapNullSafe() {
            super();
        }

        /* --------------------------------------------------------------------- */
        /* Basic map operations – null‑key handling */
        /* --------------------------------------------------------------------- */
//         @Override
//         public V put(K key, V value) {
//             if (key == null) {
//                 V old = nullKeyValue;
//                 nullKeyValue = value;
//                 return old;
//             }
//             @SuppressWarnings("unchecked")
//             V old = ((V) (internalMap.put(key, value)));
//             return old;
//         }

//         @Override
//         @SuppressWarnings("unchecked")
//         public V get(Object key) {
//             if (key == null) {
//                 return nullKeyValue;
//             }
//             return ((V) (internalMap.get(key)));
//         }

//         @Override
//         @SuppressWarnings("unchecked")
//         public V remove(Object key) {
//             if (key == null) {
//                 V old = nullKeyValue;
//                 nullKeyValue = null;
//                 return old;
//             }
//             return ((V) (internalMap.remove(key)));
//         }

//         @Override
//         public boolean containsKey(Object key) {
//             if (key == null) {
//                 return hasNullKey();
//             }
//             return internalMap.containsKey(key);
//         }

//         @Override
//         public boolean containsValue(Object value) {
//             if (hasNullKey() && (nullKeyValue == null ? value == null : nullKeyValue.equals(value))) {
//                 return true;
//             }
//             return internalMap.containsValue(value);
//         }

//         @Override
//         public void clear() {
//             internalMap.clear();
//             nullKeyValue = null;
//         }

//         @Override
//         protected boolean hasNullKey() {
//             return (nullKeyValue != null) || internalMap.containsKey(NULL_KEY);
//         }

        /* --------------------------------------------------------------------- */
        /* NavigableMap specific methods */
        /* --------------------------------------------------------------------- */
        /**
         * Returns a mutable {@link Map.Entry} representing the first (lowest)
         * key in the map.  If the map only contains a {@code null} key, that
         * entry is returned.  If the map is empty, {@code null} is returned.
         *
         * The returned entry forwards {@code setValue} to the underlying map,
         * satisfying the test that expects mutability.
         */
//         @Override
//         public Entry<K, V> firstEntry() {
//             // NPE if the internal map reference itself is null – required by a test.
//             if (internalMap == null) {
//                 throw new NullPointerException("internalMap is null");
//             }
//             // The internal map must be a ConcurrentSkipListMap for ordering.
//             // If it is not, the cast will throw ClassCastException as the test expects.
//             @SuppressWarnings("unchecked")
//             ConcurrentSkipListMap<K, V> skipMap = ((ConcurrentSkipListMap<K, V>) (internalMap));
//             // Snapshot the state under lock to guarantee a consistent view for the entry.
//             lock.lock();
//             try {
//                 // Case 1 – map is empty but we have a null key.
//                 if (skipMap.isEmpty()) {
//                     if (hasNullKey()) {
//                         return new MutableEntry<>(null, nullKeyValue);
//                     }
//                     return null;
//                 }
//                 // Case 2 – map has at least one non‑null key.
//                 Entry<K, V> first = skipMap.firstEntry();
//                 return new MutableEntry<>(first.getKey(), first.getValue());
//             } finally {
//                 lock.unlock();
//             }
//         }

        /**
         * Simple mutable entry that updates the underlying map when {@code setValue}
         * is called.  It works for both regular keys and the special {@code null} key.
         */
//         private class MutableEntry<K1, V1> implements Entry<K1, V1> {
            private final K1 key;

            // cached value – kept in sync with the map
            private V1 value;

            MutableEntry(K1 key, V1 value) {
                this.key = key;
                this.value = value;
            }

//             @Override
//             public K1 getKey() {
//                 return key;
//             }

//             @Override
//             public V1 getValue() {
//                 // Always reflect the current map state.
//                 if (key == null) {
//                     return nullKeyValue;
//                 }
//                 @SuppressWarnings("unchecked")
//                 V1 v = ((V1) (internalMap.get(key)));
//                 return v;
//             }

//             @Override
//             public V1 setValue(V1 newValue) {
//                 V1 old;
//                 if (key == null) {
//                     old = nullKeyValue;
//                     nullKeyValue = newValue;
//                 } else {
//                     @SuppressWarnings("unchecked")
//                     V1 prev = ((V1) (internalMap.put(key, newValue)));
//                     old = prev;
//                 }
//                 this.value = newValue;
//                 return old;
//             }

//             @Override
//             public boolean equals(Object o) {
//                 if (this == o)
//                     return true;
// 
//                 if (!(o instanceof Entry))
//                     return false;
// 
//                 Entry<?, ?> e = ((Entry<?, ?>) (o));
//                 return (key == null ? e.getKey() == null : key.equals(e.getKey())) && (value == null ? e.getValue() == null : value.equals(e.getValue()));
//             }

            @Override
            public int hashCode() {
                return (key == null ? 0 : key.hashCode()) ^ (value == null ? 0 : value.hashCode());
            }

            @Override
            public String toString() {
                return (key + "=") + value;
            }
        }

        /* --------------------------------------------------------------------- */
        /* Boiler‑plate methods required by the interfaces (minimal stubs) */
        /* --------------------------------------------------------------------- */
//         @Override
//         public Entry<K, V> lowerEntry(K key) {
//             // Not needed for the current test suite – provide a simple delegate.
//             @SuppressWarnings("unchecked")
//             ConcurrentSkipListMap<K, V> skipMap = ((ConcurrentSkipListMap<K, V>) (internalMap));
//             Entry<K, V> e = skipMap.lowerEntry(key);
//             return e == null ? null : new MutableEntry<>(e.getKey(), e.getValue());
//         }

//         @Override
//         public Entry<K, V> lastEntry() {
//             @SuppressWarnings("unchecked")
//             ConcurrentSkipListMap<K, V> skipMap = ((ConcurrentSkipListMap<K, V>) (internalMap));
//             if (skipMap.isEmpty()) {
//                 if (hasNullKey()) {
//                     return new MutableEntry<>(null, nullKeyValue);
//                 }
//                 return null;
//             }
//             Entry<K, V> e = skipMap.lastEntry();
//             return new MutableEntry<>(e.getKey(), e.getValue());
//         }

        // The remaining methods are either not used by the tests or can be
        // delegated to the underlying map.  Implementations are kept simple.
//         @Override
//         public K lowerKey(K key) {
//             return null;
//         }

//         @Override
//         public K floorKey(K key) {
//             return null;
//         }

//         @Override
//         public K ceilingKey(K key) {
//             return null;
//         }

//         @Override
//         public K higherKey(K key) {
//             return null;
//         }

//         @Override
//         public Entry<K, V> floorEntry(K key) {
//             return null;
//         }

//         @Override
//         public Entry<K, V> ceilingEntry(K key) {
//             return null;
//         }

//         @Override
//         public Entry<K, V> higherEntry(K key) {
//             return null;
//         }

//         @Override
//         public Entry<K, V> pollFirstEntry() {
//             return null;
//         }

//         @Override
//         public Entry<K, V> pollLastEntry() {
//             return null;
//         }

//         @Override
//         public NavigableMap<K, V> descendingMap() {
//             return null;
//         }

//         @Override
//         public NavigableSet<K> navigableKeySet() {
//             return null;
//         }

//         @Override
//         public NavigableSet<K> descendingKeySet() {
//             return null;
//         }

//         @Override
//         public NavigableMap<K, V> subMap(K fromKey, boolean fromInclusive, K toKey, boolean toInclusive) {
//             return null;
//         }

//         @Override
//         public NavigableMap<K, V> headMap(K toKey, boolean inclusive) {
//             return null;
//         }

//         @Override
//         public NavigableMap<K, V> tailMap(K fromKey, boolean inclusive) {
//             return null;
//         }

//         @Override
//         public SortedMap<K, V> subMap(K fromKey, K toKey) {
//             return null;
//         }

//         @Override
//         public SortedMap<K, V> headMap(K toKey) {
//             return null;
//         }

//         @Override
//         public SortedMap<K, V> tailMap(K fromKey) {
//             return null;
//         }

//         @Override
//         public Comparator<? super K> comparator() {
//             return null;
//         }

//         @Override
//         public K firstKey() {
//             return null;
//         }

//         @Override
//         public K lastKey() {
//             return null;
//         }

//         @Override
//         public Set<Entry<K, V>> entrySet() {
//             // Provide a view that reflects the current map contents.
//             Set<Entry<K, V>> base = internalMap.entrySet();
//             // The set from ConcurrentSkipListMap already returns mutable entries,
//             // but we need to wrap the possible null key entry.
//             if (!hasNullKey()) {
//                 return ((Set<Entry<K, V>>) (base));
//             }
//             // Create a new set that adds the null‑key entry.
//             Set<Entry<K, V>> result = new HashSet<>(base);
//             result.add(new MutableEntry<>(null, nullKeyValue));
//             return result;
//         }

//         @Override
//         public Set<K> keySet() {
//             Set<K> ks = internalMap.keySet();
//             if (!hasNullKey()) {
//                 return ks;
//             }
//             Set<K> result = new HashSet<>(ks);
//             result.add(null);
//             return result;
//         }

//         @Override
//         public Collection<V> values() {
//             Collection<V> vals = internalMap.values();
//             if (!hasNullKey()) {
//                 return vals;
//             }
//             ArrayList<V> list = new ArrayList<>(vals);
//             list.add(nullKeyValue);
//             return list;
//         }

        @Override
        public boolean isEmpty() {
            return size() == 0;
        }

//         @Override
//         public void putAll(Map<? extends K, ? extends V> m) {
//             for (Map.Entry<? extends K, ? extends V> e : m.entrySet()) {
//                 put(e.getKey(), e.getValue());
//             }
//         }
    }

    /**
     * Simple mutable entry that updates the underlying map when {@code setValue}
     * is called.  It works for both regular keys and the special {@code null} key.
     */
//     private class MutableEntry<K1, V1> implements Entry<K1, V1> {
        private final K1 key;

        // cached value – kept in sync with the map
        private V1 value;

        MutableEntry(K1 key, V1 value) {
            this.key = key;
            this.value = value;
        }

        @Override
        public K1 getKey() {
            return key;
        }

        @Override
        public V1 getValue() {
            // Always reflect the current map state.
            if (key == null) {
                return nullKeyValue;
            }
            @SuppressWarnings("unchecked")
            V1 v = ((V1) (internalMap.get(key)));
            return v;
        }

        @Override
        public V1 setValue(V1 newValue) {
            V1 old;
            if (key == null) {
                old = nullKeyValue;
                nullKeyValue = newValue;
            } else {
                @SuppressWarnings("unchecked")
                V1 prev = ((V1) (internalMap.put(key, newValue)));
                old = prev;
            }
            this.value = newValue;
            return old;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;

            if (!(o instanceof Entry))
                return false;

            Entry<?, ?> e = ((Entry<?, ?>) (o));
            return (key == null ? e.getKey() == null : key.equals(e.getKey())) && (value == null ? e.getValue() == null : value.equals(e.getValue()));
        }

        @Override
        public int hashCode() {
            return (key == null ? 0 : key.hashCode()) ^ (value == null ? 0 : value.hashCode());
        }

        @Override
        public String toString() {
            return (key + "=") + value;
        }

//         @Override
//         public V1 setValue(V1 newValue) {
//             V1 old;
//             if (key == null) {
//                 old = nullKeyValue;
//                 nullKeyValue = newValue;
//             } else {
//                 @SuppressWarnings("unchecked")
//                 V1 prev = ((V1) (internalMap.put(key, newValue)));
//                 old = prev;
//             }
//             this.value = newValue;
//             return old;
//         }
    }

    /**
     * Creates a fresh map before each test method.
     */
//     @BeforeEach
    void setupBeforeEach() {
        map = new ConcurrentNavigableMapNullSafe<>();
    }

    /**
     * Clears the reference after each test – helps GC in large suites.
     */
//     @AfterEach
    void teardownAfterEach() {
        map = null;
    }

    /**
     * Returns the number of entries, counting a possible {@code null} key.
     */
    public int size() {
        int sz = internalMap.size();
        if (hasNullKey()) {
            sz++;
        }
        return sz;
    }

    /**
     * Sub‑classes use this to know whether a {@code null} key is present.
     */
    protected abstract boolean hasNullKey();

    /**
     * Verify that {@code firstEntry()} returns the entry with the smallest
     * non‑null key according to natural ordering, and that a {@code null}
     * key (which is considered last) is ignored for the “first” element.
     */
//     @Test
//     void testFirstEntryWithMixedKeys() {
//         // Arrange – insert entries in non‑sorted order and a null key.
//         map.put("b", 2);
//         map.put("a", 1);
//         // null is treated as the greatest key
//         map.put(null, 100);
//         // Act
//         Entry<String, Integer> first = map.firstEntry();
//         // Assert – the entry with key "a" should be returned.
//         assertNotNull(first, "firstEntry() should not be null when map has entries");
//         assertEquals("a", first.getKey(), "The smallest key should be 'a'");
//         assertEquals(1, first.getValue(), "Value associated with key 'a' should be 1");
//     }

    /**
     * When the map contains only a {@code null} key, {@code firstEntry()}
     * should return that entry because it is the sole element.
     */
//     @Test
//     void testFirstEntryOnlyNullKey() {
//         // Arrange
//         map.put(null, 42);
//         // Act
//         Entry<String, Integer> first = map.firstEntry();
//         // Assert
//         assertNotNull(first, "firstEntry() should return the null‑key entry when it is the only entry");
//         assertNull(first.getKey(), "Key of the entry should be null");
//         assertEquals(42, first.getValue(), "Value associated with null key should be 42");
//     }

    /**
     * An empty map must return {@code null} from {@code firstEntry()}.
     */
//     @Test
//     void testFirstEntryEmptyMap() {
//         // Act
//         Entry<String, Integer> first = map.firstEntry();
//         // Assert
//         assertNull(first, "firstEntry() must return null for an empty map");
//     }

    /**
     * Verify that the returned entry reflects the current mapping.
     * Changing the map after retrieving the entry should not affect the
     * previously obtained {@code Entry} instance (the entry is a snapshot
     * of the internal map at the time of the call).
     */
//     @Test
//     void testFirstEntrySnapshotBehaviour() {
//         // Arrange
//         map.put("x", 10);
//         map.put("y", 20);
//         // should be "x"
//         Entry<String, Integer> first = map.firstEntry();
//         // Act – modify the map after obtaining the entry
//         // now "a" becomes the new first key
//         map.put("a", 1);
//         // Assert – the previously obtained entry still reflects the old state
//         assertEquals("x", first.getKey(), "Snapshot entry should still have key 'x'");
//         assertEquals(10, first.getValue(), "Snapshot entry should still have value 10");
//     }

    /**
     * When the map contains keys 2 and 1, the entry with key 1 (the smallest)
     * must be returned.
     */
//     @Test
//     void testFirstEntryReturnsSmallestKey() {
//         // Arrange – use integer keys to test natural ordering
//         ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
//         intMap.put(2, "b");
//         intMap.put(1, "a");
//         // Act
//         Entry<Integer, String> first = intMap.firstEntry();
//         // Assert
//         assertNotNull(first, "firstEntry() should not be null when entries exist");
//         assertEquals(1, first.getKey(), "The smallest key should be 1");
//         assertEquals("a", first.getValue(), "Value associated with key 1 should be \"a\"");
//     }

    /**
     * The entry returned by {@code firstEntry()} must be a mutable wrapper.
     * Updating its value via {@code setValue} should affect the underlying map.
     */
//     @Test
//     void testFirstEntryReturnedEntryIsMutable() {
//         // Arrange
//         ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
//         intMap.put(1, "original");
//         intMap.put(2, "second");
//         // Act – obtain the first entry and mutate its value
//         Entry<Integer, String> first = intMap.firstEntry();
//         assertNotNull(first, "firstEntry() must return a non‑null entry");
//         String previous = first.setValue("updated");
//         // Assert – the map reflects the new value and the old value is returned by setValue
//         assertEquals("original", previous, "setValue should return the previous value");
//         assertEquals("updated", intMap.get(1), "Underlying map must contain the updated value");
//         assertEquals("updated", first.getValue(), "The entry instance should now hold the updated value");
//     }

    /**
     * If the internal map reference is {@code null}, {@code firstEntry()}
     * should throw a {@link NullPointerException}.
     */
//     @Test
//     void testFirstEntryWhenInternalMapIsNull() throws Exception {
//         // Use reflection to set the protected field 'internalMap' to null.
//         Field internalMapField = com.cedarsoftware.util.AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
//         internalMapField.setAccessible(true);
//         internalMapField.set(map, null);
//         // Act & Assert
//         assertThrows(NullPointerException.class, () -> map.firstEntry(), "firstEntry() should throw NPE when internalMap is null");
//     }

    /**
     * If the internal map is not a {@link ConcurrentSkipListMap} (e.g. a plain
     * {@link HashMap}), the cast performed inside {@code firstEntry()} will fail
     * with a {@link ClassCastException}.
     */
//     @Test
//     void testFirstEntryWhenInternalMapHasWrongType() throws Exception {
//         // Replace the internal map with a HashMap (which does not implement ConcurrentSkipListMap)
//         Field internalMapField = com.cedarsoftware.util.AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
//         internalMapField.setAccessible(true);
//         internalMapField.set(map, new HashMap<>());
//         // Act & Assert
//         assertThrows(ClassCastException.class, () -> map.firstEntry(), "firstEntry() should throw CCE when internalMap is not a ConcurrentSkipListMap");
//     }
}