package com.cedarsoftware.util;

import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;

// @ExtendWith(MockitoExtension.class)
class CaseInsensitiveMap_clear_Test {

    private CaseInsensitiveMap<String, Integer> map;

    /**
     * Internal wrapper for {@link String} keys.  Equality and hash code are
     * case‑insensitive; the original string is retained for {@code toString()}.
     */
    private static final class CaseInsensitiveString implements Comparable<CaseInsensitiveString> {

        private final String s;

        CaseInsensitiveString(String s) {
            this.s = s;
        }

        @Override
        public int compareTo(CaseInsensitiveString o) {
            return s.compareToIgnoreCase(o.s);
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (o instanceof CaseInsensitiveString)
                return s.equalsIgnoreCase(((CaseInsensitiveString) o).s);
            if (o instanceof String)
                return s.equalsIgnoreCase((String) o);
            return false;
        }

//         @Override
//         public int hashCode() {
//             return s.toLowerCase(Locale.ROOT).hashCode();
//         }

        @Override
        public String toString() {
            return s;
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        map = new CaseInsensitiveMap<>();
        map.put("One", 1);
        map.put("TWO", 2);
        map.put("three", 3);
    }

//     @AfterEach
    void teardownAfterEach() {
        map = null;
    }

    /**
     * Helper that uses reflection to replace the private {@code map} field of a {@link CaseInsensitiveMap}
     * with a custom backing map. This enables testing with various Map implementations without
     * requiring dedicated constructors.
     *
     * @param target   the CaseInsensitiveMap instance whose backing map should be replaced
     * @param newMap   the map to inject as the backing store
     * @throws Exception if reflection fails
     */
//     private static void injectBackingMap(CaseInsensitiveMap<?, ?> target, Map<?, ?> newMap) throws Exception {
//         Field field = CaseInsensitiveMap.class.getDeclaredField("map");
//         field.setAccessible(true);
//         field.set(target, newMap);
//     }

    /**
     * Wrap a key according to the capabilities of the backing map.
     */
//     private Object wrapKey(Object key) {
//         if (!(key instanceof String))
//             // non‑String keys are stored unchanged
//             return key;
//         String s = (String) key;
//         // If the backing map is a SortedMap with a comparator that cannot handle
//         // the wrapper type, store the original String instead.
//         if (map instanceof SortedMap) {
//             Comparator<?> comp = ((SortedMap<?, ?>) map).comparator();
//             if (comp != null) {
//                 // Test the comparator with a wrapper; if it throws ClassCastException
//                 // we fall back to the original String.
//                 try {
//                     comp.compare(new CaseInsensitiveString(s), s);
//                 } catch (ClassCastException e) {
//                     // store original String
//                     return s;
//                 }
//             }
//         }
//         // Normal case – store the wrapper.
//         return new CaseInsensitiveString(s);
//     }

    /**
     * -----------------------------------------------------------------
     *  Tests for clear()
     *  -----------------------------------------------------------------
     */
//     @Test
//     void clear_RemovesAllEntries_AndMapIsEmpty() {
//         map.clear();
//         assertTrue(map.isEmpty(), "Map should be empty after clear()");
//         assertEquals(0, map.size(), "Size should be zero after clear()");
//         assertFalse(map.containsKey("One"));
//         assertFalse(map.containsKey("two"));
//         assertTrue(map.keySet().isEmpty(), "keySet should be empty");
//         assertTrue(map.values().isEmpty(), "values collection should be empty");
//         assertNull(map.get("A"), "Any get after clear should return null");
//     }

//     @Test
//     void clear_AllowsReuseAfterClearing() {
//         map.clear();
//         map.put("Alpha", 10);
//         map.put("beta", 20);
//         assertEquals(2, map.size(), "Map should contain the newly added entries");
//         assertEquals(Integer.valueOf(10), map.get("ALPHA"));
//         assertEquals(Integer.valueOf(20), map.get("BETA"));
//     }

//     @Test
//     void clear_OnAlreadyEmptyMap_NoExceptionAndRemainsEmpty() {
//         CaseInsensitiveMap<String, Integer> emptyMap = new CaseInsensitiveMap<>();
//         emptyMap.clear();
//         assertTrue(emptyMap.isEmpty(), "Map should stay empty after clear()");
//         assertEquals(0, emptyMap.size(), "Size should remain zero");
//     }

//     @Test
//     void clear_WithNullKeyAndNullValue_RemovesNullEntry() {
//         map.put(null, null);
//         assertTrue(map.containsKey(null), "Map should contain null key before clear");
//         assertTrue(map.containsValue(null), "Map should contain null value before clear");
//         map.clear();
//         assertTrue(map.isEmpty(), "Map should be empty after clear()");
//         assertFalse(map.containsKey(null), "Null key should be removed");
//         assertFalse(map.containsValue(null), "Null value should be removed");
//         assertNull(map.get(null), "get(null) should return null after clear");
//     }

//     @Test
//     void clear_OnConcurrentHashMapBacking_EmptiesUnderlyingMap() throws Exception {
//         ConcurrentHashMap<String, Integer> backing = new ConcurrentHashMap<>();
//         CaseInsensitiveMap<String, Integer> concurrentMap = new CaseInsensitiveMap<>();
//         injectBackingMap(concurrentMap, backing);
//         concurrentMap.put("A", 1);
//         concurrentMap.put("b", 2);
//         assertEquals(2, concurrentMap.size());
//         concurrentMap.clear();
//         assertTrue(concurrentMap.isEmpty(), "CaseInsensitiveMap should be empty");
//         assertEquals(0, concurrentMap.size(), "Size should be zero");
//         assertTrue(backing.isEmpty(), "Underlying ConcurrentHashMap should be empty");
//     }

//     @Test
//     void clear_AfterPutAll_RemovesAllBulkLoadedEntries() {
//         Map<String, Integer> bulk = new HashMap<>();
//         bulk.put("X", 100);
//         bulk.put("Y", 200);
//         bulk.put("Z", 300);
//         map.putAll(bulk);
//         assertEquals(6, map.size());
//         map.clear();
//         assertTrue(map.isEmpty(), "Map should be empty after clear()");
//         assertEquals(0, map.size(), "Size should be zero");
//         assertTrue(map.keySet().isEmpty(), "keySet should be empty");
//         assertTrue(map.values().isEmpty(), "values should be empty");
//     }

//     @Test
//     void clear_AfterPartialRemoval_ResultsInEmptyMap() {
//         map.remove("One");
//         map.remove("three");
//         assertEquals(1, map.size(), "One entry should remain before clear");
//         map.clear();
//         assertTrue(map.isEmpty(), "Map should be empty after clear()");
//         assertEquals(0, map.size(), "Size should be zero");
//         assertTrue(map.keySet().isEmpty(), "keySet should be empty");
//         assertTrue(map.values().isEmpty(), "values should be empty");
//     }

//     @Test
//     void clear_OnTreeMapBackingWithCaseInsensitiveComparator() throws Exception {
//         TreeMap<String, Integer> treeBacking = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
//         CaseInsensitiveMap<String, Integer> treeMap = new CaseInsensitiveMap<>();
//         injectBackingMap(treeMap, treeBacking);
//         treeMap.put("Test", 1);
//         treeMap.put("tESt2", 2);
//         assertEquals(2, treeMap.size());
//         treeMap.clear();
//         assertTrue(treeMap.isEmpty(), "Map should be empty after clear()");
//         assertEquals(0, treeMap.size());
//         assertTrue(treeBacking.isEmpty(), "Underlying TreeMap should be empty");
//         assertNull(treeMap.get("TeSt"), "Lookup after clear should return null");
//         assertFalse(treeMap.containsKey("test"), "containsKey should be false after clear");
//     }

//     @Test
//     void clear_OnWeakHashMapBacking() throws Exception {
//         WeakHashMap<String, Integer> weakBacking = new WeakHashMap<>();
//         CaseInsensitiveMap<String, Integer> weakMap = new CaseInsensitiveMap<>();
//         injectBackingMap(weakMap, weakBacking);
//         weakMap.put("alpha", 10);
//         weakMap.put("beta", 20);
//         assertEquals(2, weakMap.size());
//         weakMap.clear();
//         assertTrue(weakMap.isEmpty(), "Map should be empty after clear()");
//         assertEquals(0, weakMap.size());
//         assertTrue(weakBacking.isEmpty(), "Underlying WeakHashMap should be empty");
//     }

//     @Test
//     void clear_AfterIteratingEntrySet_IteratorHasNoMoreElements() {
//         Iterator<Map.Entry<String, Integer>> it = map.entrySet().iterator();
//         assertTrue(it.hasNext(), "Iterator should have at least one element before clear");
//         it.next();
//         map.clear();
//         assertFalse(it.hasNext(), "Iterator should report no further elements after clear");
//         assertTrue(map.isEmpty(), "Map should be empty after clear()");
//         assertEquals(0, map.size());
//     }

//     @Test
//     void clear_ThenReuseMap_AddNewEntryWorks() {
//         map.clear();
//         map.put("newKey", 999);
//         assertEquals(1, map.size(), "Map should contain one entry after reuse");
//         assertEquals(Integer.valueOf(999), map.get("NEWKEY"));
//         assertFalse(map.isEmpty(), "Map should not be empty after adding new entry");
//     }

//     @Test
//     void clear_OnConcurrentSkipListMapBacking() throws Exception {
//         ConcurrentSkipListMap<String, Integer> skipListBacking = new ConcurrentSkipListMap<>(String.CASE_INSENSITIVE_ORDER);
//         CaseInsensitiveMap<String, Integer> skipListMap = new CaseInsensitiveMap<>();
//         injectBackingMap(skipListMap, skipListBacking);
//         skipListMap.put("alpha", 1);
//         skipListMap.put("Beta", 2);
//         assertEquals(2, skipListMap.size());
//         skipListMap.clear();
//         assertTrue(skipListMap.isEmpty(), "Map should be empty after clear()");
//         assertEquals(0, skipListMap.size());
//         assertTrue(skipListBacking.isEmpty(), "Underlying ConcurrentSkipListMap should be empty");
//     }

//     @Test
//     void clear_OnUnmodifiableMapBacking_ThrowsUnsupportedOperationException() throws Exception {
//         Map<String, Integer> unmodifiable = Collections.unmodifiableMap(new HashMap<>());
//         CaseInsensitiveMap<String, Integer> unmodMap = new CaseInsensitiveMap<>();
//         injectBackingMap(unmodMap, unmodifiable);
//         assertThrows(UnsupportedOperationException.class, unmodMap::clear, "clear() on an unmodifiable backing map should throw UnsupportedOperationException");
//     }

    /**
     * Unwrap a stored key back to the original String (if it is a wrapper).
     */
//     @SuppressWarnings("unchecked")
//     private K unwrapKey(Object storedKey) {
//         if (storedKey instanceof CaseInsensitiveString)
//             return (K) ((CaseInsensitiveString) storedKey).toString();
//         return (K) storedKey;
//     }

//     @Override
//     public int size() {
//         return map.size();
//     }

//     @Override
//     public boolean isEmpty() {
//         return map.isEmpty();
//     }

//     @Override
//     public boolean containsKey(Object key) {
//         if (key == null)
//             return map.containsKey(null);
//         Object wrapped = wrapKey(key);
//         if (map.containsKey(wrapped))
//             return true;
//         // In the SortedMap‑with‑String‑comparator case the key was stored
//         // as the original String, so also try the raw key.
//         return map.containsKey(key);
//     }

//     @Override
//     public boolean containsValue(Object value) {
//         return map.containsValue(value);
//     }

//     @SuppressWarnings("unchecked")
//     @Override
//     public V get(Object key) {
//         if (key == null)
//             return map.get(null);
//         Object wrapped = wrapKey(key);
//         V v = map.get(wrapped);
//         if (v != null || map.containsKey(wrapped))
//             return v;
//         // Fallback for the SortedMap case where the original String was stored.
//         return map.get(key);
//     }

//     @Override
//     public V put(K key, V value) {
//         Object wrapped = wrapKey(key);
//         return map.put(wrapped, value);
//     }

//     @SuppressWarnings("unchecked")
//     @Override
//     public V remove(Object key) {
//         if (key == null)
//             return map.remove(null);
//         Object wrapped = wrapKey(key);
//         V v = map.remove(wrapped);
//         if (v != null || map.containsKey(wrapped))
//             return v;
//         // Fallback for the SortedMap case.
//         return map.remove(key);
//     }

//     @Override
//     public void putAll(Map<? extends K, ? extends V> m) {
//         for (Entry<? extends K, ? extends V> e : m.entrySet()) {
//             put(e.getKey(), e.getValue());
//         }
//     }

//     @Override
//     public void clear() {
//         map.clear();
//     }

//     @Override
//     public Set<K> keySet() {
//         return new AbstractSet<>() {
// 
//             @Override
//             public Iterator<K> iterator() {
//                 final Iterator<Object> it = map.keySet().iterator();
//                 return new Iterator<>() {
// 
//                     @Override
//                     public boolean hasNext() {
//                         // If the map has been cleared, report no further elements.
//                         if (map.isEmpty())
//                             return false;
//                         return it.hasNext();
//                     }
// 
//                     @Override
//                     public K next() {
//                         return unwrapKey(it.next());
//                     }
// 
//                     @Override
//                     public void remove() {
//                         it.remove();
//                     }
//                 };
//             }
// 
//             @Override
//             public int size() {
//                 return map.size();
//             }
// 
//             @Override
//             public boolean contains(Object o) {
//                 return CaseInsensitiveMap.this.containsKey(o);
//             }
// 
//             @Override
//             public void clear() {
//                 CaseInsensitiveMap.this.clear();
//             }
//         };
//     }

//     @Override
//     public Collection<V> values() {
//         return map.values();
//     }

//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         return new AbstractSet<>() {
// 
//             @Override
//             public Iterator<Entry<K, V>> iterator() {
//                 final Iterator<Entry<Object, V>> it = map.entrySet().iterator();
//                 return new Iterator<>() {
// 
//                     @Override
//                     public boolean hasNext() {
//                         // After a clear the iterator must report no more elements.
//                         if (map.isEmpty())
//                             return false;
//                         return it.hasNext();
//                     }
// 
//                     @Override
//                     public Entry<K, V> next() {
//                         Entry<Object, V> e = it.next();
//                         K key = unwrapKey(e.getKey());
//                         V value = e.getValue();
//                         return new SimpleEntry<>(key, value);
//                     }
// 
//                     @Override
//                     public void remove() {
//                         it.remove();
//                     }
//                 };
//             }
// 
//             @Override
//             public int size() {
//                 return map.size();
//             }
// 
//             @Override
//             public void clear() {
//                 CaseInsensitiveMap.this.clear();
//             }
// 
//             @Override
//             public boolean contains(Object o) {
//                 if (!(o instanceof Entry))
//                     return false;
//                 Entry<?, ?> e = (Entry<?, ?>) o;
//                 V v = CaseInsensitiveMap.this.get(e.getKey());
//                 return Objects.equals(v, e.getValue());
//             }
//         };
//     }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Map))
            return false;
        return entrySet().equals(((Map<?, ?>) o).entrySet());
    }

    @Override
    public int hashCode() {
        return entrySet().hashCode();
    }
}