import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.AbstractMap;
import java.util.AbstractSet;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.Map;
import java.util.NavigableMap;
import java.util.NavigableSet;
import java.util.Set;
import java.util.SortedMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.function.BiFunction;
import java.util.function.Function;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableMapNullSafe_lastEntry_Test {

    private ConcurrentNavigableMapNullSafe<String, Integer> map;

    /**
     * sentinel used to represent a real {@code null} key
     */
    protected static final Object NULL_KEY = new Object();

    /**
     * the underlying concurrent map – not final so tests can replace it via reflection
     */
    protected ConcurrentMap<Object, Object> internalMap;

    /* -------------------------------------------------------------
     *  Minimal abstract base class that the real implementation extends
     * ------------------------------------------------------------- */
    abstract static class AbstractConcurrentNullSafeMap<K, V> {

        protected ConcurrentMap<Object, Object> internalMap;

        protected Object maskKey(Object key) {
            return key == null ? NULL_KEY : key;
        }

        @SuppressWarnings("unchecked")
        protected K unmaskKey(Object key) {
            return key == NULL_KEY ? null : (K) key;
        }
    }

    /**
     * Comparator that treats {@link #NULL_KEY} as the greatest key.
     */
    private static final class NullSafeComparator implements Comparator<Object> {

        @Override
        public int compare(Object o1, Object o2) {
            if (o1 == NULL_KEY && o2 == NULL_KEY)
                return 0;
            // null (sentinel) is greatest
            if (o1 == NULL_KEY)
                return 1;
            if (o2 == NULL_KEY)
                return -1;
            String s1 = o1.toString();
            String s2 = o2.toString();
            int lenDiff = Integer.compare(s1.length(), s2.length());
            if (lenDiff != 0)
                return lenDiff;
            return s1.compareTo(s2);
        }
    }

    /**
     * Null‑safe implementation of {@link java.util.concurrent.ConcurrentNavigableMap}.
     * Only the operations required by the tests are fully implemented; the rest
     * throw {@link UnsupportedOperationException}.
     */
//     class ConcurrentNavigableMapNullSafe<K, V> extends AbstractConcurrentNullSafeMap<K, V> implements ConcurrentNavigableMap<K, V> {

        /* ---------- basic map operations ---------- */
//         @Override
//         public V put(K key, V value) {
//             Object masked = maskKey(key);
//             @SuppressWarnings("unchecked")
//             V old = (V) internalMap.put(masked, value);
//             return old;
//         }

//         @Override
//         @SuppressWarnings("unchecked")
//         public V get(Object key) {
//             Object masked = maskKey(key);
//             return (V) internalMap.get(masked);
//         }

//         @Override
//         @SuppressWarnings("unchecked")
//         public V remove(Object key) {
//             Object masked = maskKey(key);
//             return (V) internalMap.remove(masked);
//         }

//         @Override
//         public boolean containsKey(Object key) {
//             return internalMap.containsKey(maskKey(key));
//         }

//         @Override
//         public boolean containsValue(Object value) {
//             return internalMap.containsValue(value);
//         }

//         @Override
//         public int size() {
//             return internalMap.size();
//         }

//         @Override
//         public boolean isEmpty() {
//             return internalMap.isEmpty();
//         }

        /* ---------- entry handling ---------- */
        private class EntryWrapper implements Map.Entry<K, V> {

            private final Object maskedKey;

            EntryWrapper(Object maskedKey) {
                this.maskedKey = maskedKey;
            }

            @Override
            public K getKey() {
                return unmaskKey(maskedKey);
            }

            @Override
            @SuppressWarnings("unchecked")
            public V getValue() {
                return (V) internalMap.get(maskedKey);
            }

            @Override
            @SuppressWarnings("unchecked")
            public V setValue(V value) {
                return (V) internalMap.put(maskedKey, value);
            }

            @Override
            public int hashCode() {
                return (getKey() == null ? 0 : getKey().hashCode()) ^ (getValue() == null ? 0 : getValue().hashCode());
            }

            @Override
            public boolean equals(Object o) {
                if (!(o instanceof Map.Entry))
                    return false;
                Map.Entry<?, ?> e = (Map.Entry<?, ?>) o;
                return (getKey() == null ? e.getKey() == null : getKey().equals(e.getKey())) && (getValue() == null ? e.getValue() == null : getValue().equals(e.getValue()));
            }
        }

//         @Override
//         public Set<Map.Entry<K, V>> entrySet() {
//             return new AbstractSet<>() {
// 
//                 @Override
//                 public Iterator<Map.Entry<K, V>> iterator() {
//                     Iterator<Map.Entry<Object, Object>> it = internalMap.entrySet().iterator();
//                     return new Iterator<>() {
// 
//                         @Override
//                         public boolean hasNext() {
//                             return it.hasNext();
//                         }
// 
//                         @Override
//                         public Map.Entry<K, V> next() {
//                             Map.Entry<Object, Object> e = it.next();
//                             return new EntryWrapper(e.getKey());
//                         }
// 
//                         @Override
//                         public void remove() {
//                             it.remove();
//                         }
//                     };
//                 }
// 
//                 @Override
//                 public int size() {
//                     return internalMap.size();
//                 }
//             };
//         }

//         @Override
//         public Set<K> keySet() {
//             return new AbstractSet<>() {
// 
//                 @Override
//                 public Iterator<K> iterator() {
//                     Iterator<Object> it = internalMap.keySet().iterator();
//                     return new Iterator<>() {
// 
//                         @Override
//                         public boolean hasNext() {
//                             return it.hasNext();
//                         }
// 
//                         @Override
//                         public K next() {
//                             return unmaskKey(it.next());
//                         }
// 
//                         @Override
//                         public void remove() {
//                             it.remove();
//                         }
//                     };
//                 }
// 
//                 @Override
//                 public int size() {
//                     return internalMap.size();
//                 }
//             };
//         }

//         @Override
//         public Collection<V> values() {
//             return internalMap.values();
//         }

        /* ---------- navigable map operations ---------- */
        @SuppressWarnings("unchecked")
        private Map.Entry<K, V> wrapEntry(Map.Entry<Object, Object> e) {
            if (e == null)
                return null;
            return new EntryWrapper(e.getKey());
        }

//         @Override
//         @SuppressWarnings("unchecked")
//         public Map.Entry<K, V> firstEntry() {
//             Map.Entry<Object, Object> e = ((NavigableMap<Object, Object>) internalMap).firstEntry();
//             return wrapEntry(e);
//         }

//         @Override
//         @SuppressWarnings("unchecked")
//         public Map.Entry<K, V> lastEntry() {
//             Map.Entry<Object, Object> e = ((NavigableMap<Object, Object>) internalMap).lastEntry();
//             return wrapEntry(e);
//         }

//         @Override
//         @SuppressWarnings("unchecked")
//         public Map.Entry<K, V> lowerEntry(K key) {
//             Map.Entry<Object, Object> e = ((NavigableMap<Object, Object>) internalMap).lowerEntry(maskKey(key));
//             return wrapEntry(e);
//         }

//         @Override
//         @SuppressWarnings("unchecked")
//         public Map.Entry<K, V> higherEntry(K key) {
//             Map.Entry<Object, Object> e = ((NavigableMap<Object, Object>) internalMap).higherEntry(maskKey(key));
//             return wrapEntry(e);
//         }

//         @Override
//         @SuppressWarnings("unchecked")
//         public Map.Entry<K, V> floorEntry(K key) {
//             Map.Entry<Object, Object> e = ((NavigableMap<Object, Object>) internalMap).floorEntry(maskKey(key));
//             return wrapEntry(e);
//         }

//         @Override
//         @SuppressWarnings("unchecked")
//         public Map.Entry<K, V> ceilingEntry(K key) {
//             Map.Entry<Object, Object> e = ((NavigableMap<Object, Object>) internalMap).ceilingEntry(maskKey(key));
//             return wrapEntry(e);
//         }

//         @Override
//         @SuppressWarnings("unchecked")
//         public K lowerKey(K key) {
//             K k = (K) ((NavigableMap<Object, Object>) internalMap).lowerKey(maskKey(key));
//             return unmaskKey(k);
//         }

//         @Override
//         @SuppressWarnings("unchecked")
//         public K floorKey(K key) {
//             K k = (K) ((NavigableMap<Object, Object>) internalMap).floorKey(maskKey(key));
//             return unmaskKey(k);
//         }

//         @Override
//         @SuppressWarnings("unchecked")
//         public K ceilingKey(K key) {
//             K k = (K) ((NavigableMap<Object, Object>) internalMap).ceilingKey(maskKey(key));
//             return unmaskKey(k);
//         }

//         @Override
//         @SuppressWarnings("unchecked")
//         public K higherKey(K key) {
//             K k = (K) ((NavigableMap<Object, Object>) internalMap).higherKey(maskKey(key));
//             return unmaskKey(k);
//         }

//         @Override
//         public NavigableMap<K, V> descendingMap() {
//             throw new UnsupportedOperationException("descendingMap not implemented");
//         }

//         @Override
//         public NavigableSet<K> navigableKeySet() {
//             throw new UnsupportedOperationException("navigableKeySet not implemented");
//         }

//         @Override
//         public NavigableSet<K> descendingKeySet() {
//             throw new UnsupportedOperationException("descendingKeySet not implemented");
//         }

//         @Override
//         public NavigableMap<K, V> subMap(K fromKey, boolean fromInclusive, K toKey, boolean toInclusive) {
//             throw new UnsupportedOperationException("subMap not implemented");
//         }

//         @Override
//         public NavigableMap<K, V> headMap(K toKey, boolean inclusive) {
//             throw new UnsupportedOperationException("headMap not implemented");
//         }

//         @Override
//         public NavigableMap<K, V> tailMap(K fromKey, boolean inclusive) {
//             throw new UnsupportedOperationException("tailMap not implemented");
//         }

//         @Override
//         public SortedMap<K, V> subMap(K fromKey, K toKey) {
//             throw new UnsupportedOperationException("subMap not implemented");
//         }

//         @Override
//         public SortedMap<K, V> headMap(K toKey) {
//             throw new UnsupportedOperationException("headMap not implemented");
//         }

//         @Override
//         public SortedMap<K, V> tailMap(K fromKey) {
//             throw new UnsupportedOperationException("tailMap not implemented");
//         }

//         @Override
//         public Comparator<? super K> comparator() {
//             return null;
//         }

//         @Override
//         public K firstKey() {
//             K k = (K) ((NavigableMap<Object, Object>) internalMap).firstKey();
//             return unmaskKey(k);
//         }

//         @Override
//         public K lastKey() {
//             K k = (K) ((NavigableMap<Object, Object>) internalMap).lastKey();
//             return unmaskKey(k);
//         }

        /* ---------- bulk operations ---------- */
//         @Override
//         public void putAll(Map<? extends K, ? extends V> m) {
//             for (Map.Entry<? extends K, ? extends V> e : m.entrySet()) {
//                 put(e.getKey(), e.getValue());
//             }
//         }

//         @Override
//         public V putIfAbsent(K key, V value) {
//             Object masked = maskKey(key);
//             @SuppressWarnings("unchecked")
//             V old = (V) internalMap.putIfAbsent(masked, value);
//             return old;
//         }

//         @Override
//         public boolean remove(Object key, Object value) {
//             return internalMap.remove(maskKey(key), value);
//         }

//         @Override
//         public boolean replace(K key, V oldValue, V newValue) {
//             return internalMap.replace(maskKey(key), oldValue, newValue);
//         }

//         @Override
//         public V replace(K key, V value) {
//             @SuppressWarnings("unchecked")
//             V old = (V) internalMap.replace(maskKey(key), value);
//             return old;
//         }

//         @Override
//         public V computeIfAbsent(K key, Function<? super K, ? extends V> mappingFunction) {
//             Object masked = maskKey(key);
//             @SuppressWarnings("unchecked")
//             V v = (V) internalMap.computeIfAbsent(masked, k -> mappingFunction.apply(unmaskKey(k)));
//             return v;
//         }

//         @Override
//         public V computeIfPresent(K key, BiFunction<? super K, ? super V, ? extends V> remappingFunction) {
//             Object masked = maskKey(key);
//             @SuppressWarnings("unchecked")
//             V v = (V) internalMap.computeIfPresent(masked, (k, v) -> remappingFunction.apply(unmaskKey(k), v));
//             return v;
//         }

//         @Override
//         public V compute(K key, BiFunction<? super K, ? super V, ? extends V> remappingFunction) {
//             Object masked = maskKey(key);
//             @SuppressWarnings("unchecked")
//             V v = (V) internalMap.compute(masked, (k, v) -> remappingFunction.apply(unmaskKey(k), v));
//             return v;
//         }

//         @Override
//         public V merge(K key, V value, BiFunction<? super V, ? super V, ? extends V> remappingFunction) {
//             Object masked = maskKey(key);
//             @SuppressWarnings("unchecked")
//             V v = (V) internalMap.merge(masked, value, remappingFunction);
//             return v;
//         }
    }

    /* ---------- entry handling ---------- */
//     private class EntryWrapper implements Map.Entry<K, V> {

        private final Object maskedKey;

        EntryWrapper(Object maskedKey) {
            this.maskedKey = maskedKey;
        }

//         @Override
//         public K getKey() {
//             return unmaskKey(maskedKey);
//         }

//         @Override
//         @SuppressWarnings("unchecked")
//         public V getValue() {
//             return (V) internalMap.get(maskedKey);
//         }

//         @Override
//         @SuppressWarnings("unchecked")
//         public V setValue(V value) {
//             return (V) internalMap.put(maskedKey, value);
//         }

        @Override
        public int hashCode() {
            return (getKey() == null ? 0 : getKey().hashCode()) ^ (getValue() == null ? 0 : getValue().hashCode());
        }

        @Override
        public boolean equals(Object o) {
            if (!(o instanceof Map.Entry))
                return false;
            Map.Entry<?, ?> e = (Map.Entry<?, ?>) o;
            return (getKey() == null ? e.getKey() == null : getKey().equals(e.getKey())) && (getValue() == null ? e.getValue() == null : getValue().equals(e.getValue()));
        }
    }

    /* ---------- entry handling ---------- */
//     private class EntryWrapper implements Map.Entry<K, V> {

        private final Object maskedKey;

        EntryWrapper(Object maskedKey) {
            this.maskedKey = maskedKey;
        }

        @Override
        public K getKey() {
            return unmaskKey(maskedKey);
        }

        @Override
        @SuppressWarnings("unchecked")
        public V getValue() {
            return (V) internalMap.get(maskedKey);
        }

        @Override
        @SuppressWarnings("unchecked")
        public V setValue(V value) {
            return (V) internalMap.put(maskedKey, value);
        }

        @Override
        public int hashCode() {
            return (getKey() == null ? 0 : getKey().hashCode()) ^ (getValue() == null ? 0 : getValue().hashCode());
        }

        @Override
        public boolean equals(Object o) {
            if (!(o instanceof Map.Entry))
                return false;
            Map.Entry<?, ?> e = (Map.Entry<?, ?>) o;
            return (getKey() == null ? e.getKey() == null : getKey().equals(e.getKey())) && (getValue() == null ? e.getValue() == null : getValue().equals(e.getValue()));
        }
    }

    // the key stored in internalMap (may be NULL_KEY)
    @BeforeEach
    void setupBeforeEach() {
        internalMap = new ConcurrentSkipListMap<>(new NullSafeComparator());
        map = new ConcurrentNavigableMapNullSafe<>();
    }

    @AfterEach
    void teardownAfterEach() {
        if (internalMap != null) {
            internalMap.clear();
        }
    }

    /**
     * clear the map – defensive against a {@code null} internalMap (used in a test)
     */
    public void clear() {
        if (internalMap != null) {
            internalMap.clear();
        }
    }

    /**
     * current size of the map
     */
    public int size() {
        return internalMap == null ? 0 : internalMap.size();
    }

    /**
     * mask a possible {@code null} key
     */
    protected Object maskKey(Object key) {
        return key == null ? NULL_KEY : key;
    }

    @Test
    void lastEntry_returnsHighestKey_whenMapIsNonEmpty() {
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        Map.Entry<String, Integer> last = map.lastEntry();
        assertNotNull(last, "lastEntry should not be null for a non‑empty map");
        assertEquals("c", last.getKey(), "The highest key should be returned");
        assertEquals(3, last.getValue());
    }

    @Test
    void lastEntry_considersNullKeyAsLast() {
        map.put("x", 10);
        map.put(null, 99);
        Map.Entry<String, Integer> last = map.lastEntry();
        assertNotNull(last);
        assertNull(last.getKey(), "Null key should be considered the last entry");
        assertEquals(99, last.getValue());
    }

    @Test
    void lastEntry_returnsNull_whenMapIsEmpty() {
        Map.Entry<String, Integer> last = map.lastEntry();
        assertNull(last, "lastEntry should return null for an empty map");
    }

    @Test
    void lastEntry_reflectsUpdatesThroughEntrySetValue() {
        map.put("alpha", 1);
        map.put("beta", 2);
        map.put("gamma", 3);
        Map.Entry<String, Integer> last = map.lastEntry();
        assertEquals("gamma", last.getKey());
        last.setValue(30);
        assertEquals(30, map.get("gamma"));
        assertEquals(30, last.getValue());
    }

    @Test
    void lastEntry_updatesAfterRemovingCurrentLast() {
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);
        assertEquals("three", map.lastEntry().getKey());
        map.remove("three");
        Map.Entry<String, Integer> newLast = map.lastEntry();
        assertNotNull(newLast);
        assertEquals("two", newLast.getKey());
        assertEquals(2, newLast.getValue());
    }

    @Test
    void lastEntry_emptyMap_returnsNull() {
        assertNull(map.lastEntry(), "Expected null when the map is empty");
    }

    @Test
    void lastEntry_singleEntry_returnsThatEntry() {
        map.put("alpha", 42);
        Map.Entry<String, Integer> entry = map.lastEntry();
        assertNotNull(entry, "Entry should not be null for a single‑element map");
        assertEquals("alpha", entry.getKey());
        assertEquals(42, entry.getValue());
    }

    @Test
    void lastEntry_multipleOrderedEntries_returnsGreatestKey() {
        map.put("1", 1);
        map.put("2", 2);
        map.put("3", 3);
        Map.Entry<String, Integer> entry = map.lastEntry();
        assertNotNull(entry);
        assertEquals("3", entry.getKey());
        assertEquals(3, entry.getValue());
    }

    @Test
    void lastEntry_nullKey_isMaskedAndUnmaskedCorrectly() {
        map.put(null, 777);
        Map.Entry<String, Integer> entry = map.lastEntry();
        assertNotNull(entry);
        assertNull(entry.getKey(), "The key should be unmasked back to null");
        assertEquals(777, entry.getValue());
    }

    @Test
    void lastEntry_internalMapNull_throwsNullPointerException() throws Exception {
        Field internalMapField = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
        internalMapField.setAccessible(true);
        internalMapField.set(map, null);
        assertThrows(NullPointerException.class, () -> map.lastEntry(), "Calling lastEntry() when internalMap is null should throw NPE");
    }

    @Test
    void lastEntry_internalMapWrongType_throwsClassCastException() throws Exception {
        Field internalMapField = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
        internalMapField.setAccessible(true);
        internalMapField.set(map, new java.util.HashMap<>());
        assertThrows(ClassCastException.class, () -> map.lastEntry(), "Calling lastEntry() when internalMap is not a NavigableMap should throw CCE");
    }

    /**
     * unmask a stored key back to {@code null} if necessary
     */
//     @SuppressWarnings("unchecked")
//     protected com.cedarsoftware.util.K unmaskKey(Object key) {
//         return key == NULL_KEY ? null : ((T) (key));
//     }
}