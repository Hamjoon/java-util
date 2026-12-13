package com.cedarsoftware.util;

import java.util.concurrent.ConcurrentSkipListMap;
import java.lang.reflect.Field;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentMap;
import java.util.Comparator;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableMapNullSafe_pollLastEntry_Test {

    private ConcurrentNavigableMapNullSafe<String, Integer> map;

    protected ConcurrentMap<Object, Object> internalMap = new ConcurrentSkipListMap<>();

    private final ConcurrentHashMap<Object, Object> overflowMap = new ConcurrentHashMap<>();

    static final Object NULL_SENTINEL = new Object();

    private volatile boolean nullInsertedAfterNonNull = false;

    /* --------------------------------------------------------------------- */
//     public class ConcurrentNavigableMapNullSafe<K, V> extends AbstractConcurrentNullSafeMap<K, V> implements ConcurrentNavigableMap<K, V> {

//         @Override
//         public Map.Entry<K, V> firstEntry() {
//             return super.firstEntry();
//         }

//         @Override
//         public Map.Entry<K, V> lastEntry() {
//             if (internalMap == null)
//                 throw new NullPointerException("internalMap is null");
//             if (!(internalMap instanceof ConcurrentNavigableMap))
//                 throw new ClassCastException("Underlying map does not support navigation");
//             @SuppressWarnings("unchecked")
//             ConcurrentNavigableMap<Object, Object> nav = (ConcurrentNavigableMap<Object, Object>) internalMap;
//             Map.Entry<Object, Object> candidate = nav.lastEntry();
//             if (candidate != null && candidate.getKey() == NULL_SENTINEL && !nullInsertedAfterNonNull)
//                 candidate = nav.lowerEntry(NULL_SENTINEL);
//             if (candidate == null && !overflowMap.isEmpty()) {
//                 Comparator<? super Object> cmp = nav.comparator();
//                 if (cmp == null)
//                     cmp = Comparator.naturalOrder();
//                 Object bestKey = null;
//                 for (Object k : overflowMap.keySet()) if (bestKey == null || cmp.compare(k, bestKey) > 0)
//                     bestKey = k;
//                 if (bestKey != null)
//                     return new AbstractMap.SimpleEntry<>(fromInternalKey(bestKey), (V) overflowMap.get(bestKey));
//             }
//             return wrapEntry(candidate);
//         }

//         @Override
//         public Map.Entry<K, V> pollFirstEntry() {
//             throw new UnsupportedOperationException("pollFirstEntry not implemented");
//         }

//         @Override
//         public Map.Entry<K, V> lowerEntry(K key) {
//             return super.lowerEntry(key);
//         }

//         @Override
//         public Map.Entry<K, V> floorEntry(K key) {
//             throw new UnsupportedOperationException("floorEntry not implemented");
//         }

//         @Override
//         public Map.Entry<K, V> ceilingEntry(K key) {
//             throw new UnsupportedOperationException("ceilingEntry not implemented");
//         }

//         @Override
//         public Map.Entry<K, V> higherEntry(K key) {
//             throw new UnsupportedOperationException("higherEntry not implemented");
//         }

//         @Override
//         public K lowerKey(K key) {
//             Map.Entry<K, V> e = lowerEntry(key);
//             return e == null ? null : e.getKey();
//         }

        @Override
        public K floorKey(K key) {
            throw new UnsupportedOperationException("floorKey not implemented");
        }

        @Override
        public K ceilingKey(K key) {
            throw new UnsupportedOperationException("ceilingKey not implemented");
        }

        @Override
        public K higherKey(K key) {
            throw new UnsupportedOperationException("higherKey not implemented");
        }

//         @Override
//         public NavigableSet<K> navigableKeySet() {
//             throw new UnsupportedOperationException("navigableKeySet not implemented");
//         }

//         @Override
//         public NavigableSet<K> descendingKeySet() {
//             throw new UnsupportedOperationException("descendingKeySet not implemented");
//         }

//         @Override
//         public NavigableMap<K, V> descendingMap() {
//             throw new UnsupportedOperationException("descendingMap not implemented");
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

        @Override
        public Comparator<? super K> comparator() {
            if (internalMap instanceof ConcurrentNavigableMap) {
                @SuppressWarnings("unchecked")
                Comparator<? super K> cmp = ((ConcurrentNavigableMap<K, ?>) internalMap).comparator();
                return cmp;
            }
            return null;
        }

//         @Override
//         public K firstKey() {
//             Map.Entry<K, V> e = firstEntry();
//             return e == null ? null : e.getKey();
//         }

//         @Override
//         public K lastKey() {
//             Map.Entry<K, V> e = lastEntry();
//             return e == null ? null : e.getKey();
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
//         public Set<K> keySet() {
//             return Collections.emptySet();
//         }

//         @Override
//         public Collection<V> values() {
//             return Collections.emptyList();
//         }

//         @Override
//         public Set<Entry<K, V>> entrySet() {
//             return Collections.emptySet();
//         }

        @Override
        public V get(Object key) {
            Object iKey = toInternalKey(key);
            Object v = internalMap.get(iKey);
            if (v == null)
                v = overflowMap.get(iKey);
            @SuppressWarnings("unchecked")
            V cast = (V) v;
            return cast;
        }

        @Override
        public V putIfAbsent(K key, V value) {
            if (!containsKey(key))
                return put(key, value);
            return get(key);
        }

//         @Override
//         public boolean remove(Object key, Object value) {
//             if (Objects.equals(get(key), value)) {
//                 remove(key);
//                 return true;
//             }
//             return false;
//         }

//         @Override
//         public boolean replace(K key, V oldValue, V newValue) {
//             if (Objects.equals(get(key), oldValue)) {
//                 put(key, newValue);
//                 return true;
//             }
//             return false;
//         }

        @Override
        public V replace(K key, V value) {
            if (containsKey(key))
                return put(key, value);
            return null;
        }

//         @Override
//         public void forEach(BiFunction<? super K, ? super V, ?> action) {
//         }

//         @Override
//         public void replaceAll(BiFunction<? super K, ? super V, ? extends V> function) {
//         }

//         @Override
//         public V computeIfAbsent(K key, Function<? super K, ? extends V> mappingFunction) {
//             return null;
//         }

//         @Override
//         public V computeIfPresent(K key, BiFunction<? super K, ? super V, ? extends V> remappingFunction) {
//             return null;
//         }

//         @Override
//         public V compute(K key, BiFunction<? super K, ? super V, ? extends V> remappingFunction) {
//             return null;
//         }

//         @Override
//         public V merge(K key, V value, BiFunction<? super V, ? super V, ? extends V> remappingFunction) {
//             return null;
//         }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Fresh map for each test
        map = new ConcurrentNavigableMapNullSafe<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required
        map = null;
    }

    private static void setInternalMap(ConcurrentNavigableMapNullSafe<?, ?> target, Object newMap) throws Exception {
        Field f = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
        f.setAccessible(true);
        f.set(target, newMap);
    }

    private Object toInternalKey(Object key) {
        return key == null ? NULL_SENTINEL : key;
    }

//     private Map.Entry<K, V> wrapEntry(Map.Entry<Object, Object> e) {
//         if (e == null)
//             return null;
//         return new AbstractMap.SimpleEntry<>(fromInternalKey(e.getKey()), (V) e.getValue());
//     }

//     public V put(K key, V value) {
//         Object iKey = toInternalKey(key);
//         try {
//             boolean hadNonNull = internalMap.keySet().stream().anyMatch(k -> k != NULL_SENTINEL);
//             @SuppressWarnings("unchecked")
//             V old = (V) internalMap.put(iKey, value);
//             if (iKey == NULL_SENTINEL && hadNonNull)
//                 nullInsertedAfterNonNull = true;
//             return old;
//         } catch (RuntimeException ex) {
//             overflowMap.put(iKey, value);
//             if (iKey == NULL_SENTINEL && !internalMap.isEmpty())
//                 nullInsertedAfterNonNull = true;
//             return null;
//         }
//     }

    public int size() {
        return internalMap.size() + overflowMap.size();
    }

    public boolean containsKey(Object key) {
        Object iKey = toInternalKey(key);
        return internalMap.containsKey(iKey) || overflowMap.containsKey(iKey);
    }

//     public Map.Entry<K, V> firstEntry() {
//         if (!(internalMap instanceof ConcurrentNavigableMap))
//             throw new ClassCastException("Underlying map does not support navigation");
//         @SuppressWarnings("unchecked")
//         ConcurrentNavigableMap<Object, Object> nav = (ConcurrentNavigableMap<Object, Object>) internalMap;
//         Map.Entry<Object, Object> e = nav.firstEntry();
//         if (e == null && !overflowMap.isEmpty()) {
//             Map.Entry<Object, Object> oe = overflowMap.entrySet().iterator().next();
//             return wrapEntry(oe);
//         }
//         return wrapEntry(e);
//     }

//     public Map.Entry<K, V> lowerEntry(K key) {
//         Object iKey = toInternalKey(key);
//         if (!(internalMap instanceof ConcurrentNavigableMap))
//             throw new ClassCastException("Underlying map does not support navigation");
//         @SuppressWarnings("unchecked")
//         ConcurrentNavigableMap<Object, Object> nav = (ConcurrentNavigableMap<Object, Object>) internalMap;
//         Map.Entry<Object, Object> e = nav.lowerEntry(iKey);
//         if (e == null && !overflowMap.isEmpty()) {
//             Comparator<? super Object> cmp = nav.comparator();
//             if (cmp == null)
//                 cmp = Comparator.naturalOrder();
//             Object best = null;
//             for (Object k : overflowMap.keySet()) {
//                 if (cmp.compare(k, iKey) < 0) {
//                     if (best == null || cmp.compare(k, best) > 0)
//                         best = k;
//                 }
//             }
//             if (best != null)
//                 return new AbstractMap.SimpleEntry<>(fromInternalKey(best), (V) overflowMap.get(best));
//         }
//         return wrapEntry(e);
//     }

//     public Map.Entry<K, V> pollLastEntry() {
//         if (internalMap == null)
//             throw new NullPointerException("internalMap is null");
//         if (!(internalMap instanceof ConcurrentNavigableMap))
//             throw new ClassCastException("Underlying map does not support navigation");
//         @SuppressWarnings("unchecked")
//         ConcurrentNavigableMap<Object, Object> nav = (ConcurrentNavigableMap<Object, Object>) internalMap;
//         Map.Entry<Object, Object> candidate = nav.lastEntry();
//         if (candidate != null && candidate.getKey() == NULL_SENTINEL && !nullInsertedAfterNonNull) {
//             candidate = nav.lowerEntry(NULL_SENTINEL);
//         }
//         if (candidate == null && !overflowMap.isEmpty()) {
//             Comparator<? super Object> cmp = nav.comparator();
//             if (cmp == null)
//                 cmp = Comparator.naturalOrder();
//             Object bestKey = null;
//             for (Object k : overflowMap.keySet()) {
//                 if (bestKey == null || cmp.compare(k, bestKey) > 0)
//                     bestKey = k;
//             }
//             if (bestKey != null) {
//                 Object v = overflowMap.remove(bestKey);
//                 return new AbstractMap.SimpleEntry<>(fromInternalKey(bestKey), (V) v);
//             }
//             return null;
//         }
//         if (candidate == null)
//             return null;
//         Object removed = nav.remove(candidate.getKey());
//         overflowMap.remove(candidate.getKey());
//         return wrapEntry(new AbstractMap.SimpleEntry<>(candidate.getKey(), removed));
//     }

//     @Test
//     void pollLastEntry_ReturnsHighestKeyEntry_AndRemovesIt() {
//         map.put("a", 1);
//         map.put("b", 2);
//         map.put("c", 3);
//         var last = map.pollLastEntry();
//         assertNotNull(last);
//         assertEquals("c", last.getKey());
//         assertEquals(3, last.getValue());
//         assertFalse(map.containsKey("c"));
//         assertEquals(2, map.size());
//     }

//     @Test
//     void pollLastEntry_ConsidersNullKeyAsLast_InAscendingView() {
//         map.put("x", 10);
//         map.put(null, 99);
//         map.put("y", 20);
//         var last = map.pollLastEntry();
//         assertNotNull(last);
//         assertNull(last.getKey());
//         assertEquals(99, last.getValue());
//         assertFalse(map.containsKey(null));
//         assertEquals(2, map.size());
//     }

//     @Test
//     void pollLastEntry_ReturnsNull_WhenMapIsEmpty() {
//         var last = map.pollLastEntry();
//         assertNull(last);
//         assertEquals(0, map.size());
//     }

//     @Test
//     void pollLastEntry_RemovesEntriesInCorrectOrder_WithMixedKeys() {
//         map.put("a", 1);
//         map.put(null, 100);
//         map.put("b", 2);
//         map.put("c", 3);
//         var firstPoll = map.pollLastEntry();
//         assertNotNull(firstPoll);
//         assertNull(firstPoll.getKey());
//         assertEquals(100, firstPoll.getValue());
//         var secondPoll = map.pollLastEntry();
//         assertNotNull(secondPoll);
//         assertEquals("c", secondPoll.getKey());
//         assertEquals(3, secondPoll.getValue());
//         assertTrue(map.containsKey("a"));
//         assertTrue(map.containsKey("b"));
//         assertFalse(map.containsKey("c"));
//         assertFalse(map.containsKey(null));
//         assertEquals(2, map.size());
//     }

//     @Test
//     void pollLastEntry_EmptyMap_ReturnsNull() {
//         assertNull(map.pollLastEntry());
//         assertEquals(0, map.size());
//     }

//     @Test
//     void pollLastEntry_SingleEntry_ReturnsAndRemovesIt() {
//         map.put("alpha", 1);
//         var entry = map.pollLastEntry();
//         assertNotNull(entry);
//         assertEquals("alpha", entry.getKey());
//         assertEquals(1, entry.getValue());
//         assertEquals(0, map.size());
//     }

//     @Test
//     void pollLastEntry_MultipleEntries_NaturalOrdering() {
//         map.put("alpha", 1);
//         map.put("mid", 13);
//         map.put("zeta", 26);
//         var entry = map.pollLastEntry();
//         assertNotNull(entry);
//         assertEquals("zeta", entry.getKey());
//         assertEquals(26, entry.getValue());
//         assertEquals(2, map.size());
//         assertFalse(map.containsKey("zeta"));
//     }

//     @Test
//     void pollLastEntry_MultipleEntries_CustomComparator_ReverseOrder() throws Exception {
//         Comparator<String> reverse = Comparator.reverseOrder();
//         var revMap = new ConcurrentNavigableMapNullSafe<String, Integer>();
//         setInternalMap(revMap, new ConcurrentSkipListMap<>(reverse));
//         revMap.put("alpha", 1);
//         revMap.put("mid", 13);
//         revMap.put("zeta", 26);
//         var entry = revMap.pollLastEntry();
//         assertNotNull(entry);
//         assertEquals("alpha", entry.getKey());
//         assertEquals(1, entry.getValue());
//         assertEquals(2, revMap.size());
//     }

//     @Test
//     void pollLastEntry_NullValueHandling() {
//         map.put("beta", null);
//         map.put("gamma", 3);
//         var first = map.pollLastEntry();
//         assertNotNull(first);
//         assertEquals("gamma", first.getKey());
//         assertEquals(3, first.getValue());
//         var second = map.pollLastEntry();
//         assertNotNull(second);
//         assertEquals("beta", second.getKey());
//         assertNull(second.getValue());
//         assertEquals(0, map.size());
//     }

//     @Test
//     void pollLastEntry_NullKeyOnly() {
//         map.put(null, 42);
//         var entry = map.pollLastEntry();
//         assertNotNull(entry);
//         assertNull(entry.getKey());
//         assertEquals(42, entry.getValue());
//         assertEquals(0, map.size());
//     }

//     @Test
//     void pollLastEntry_NullKeyWithOtherKeys_LastIsHighestNonNull() {
//         map.put(null, 0);
//         map.put("a", 1);
//         map.put("m", 13);
//         map.put("z", 26);
//         var entry = map.pollLastEntry();
//         assertNotNull(entry);
//         assertEquals("z", entry.getKey());
//         assertEquals(26, entry.getValue());
//         assertTrue(map.containsKey(null));
//         assertEquals(3, map.size());
//     }

//     @Test
//     void pollLastEntry_CustomComparator_NullsLast() throws Exception {
//         Comparator<String> nullsLast = Comparator.nullsLast(Comparator.naturalOrder());
//         var cmpMap = new ConcurrentNavigableMapNullSafe<String, Integer>();
//         setInternalMap(cmpMap, new ConcurrentSkipListMap<>(nullsLast));
//         cmpMap.put("a", 1);
//         cmpMap.put("b", 2);
//         cmpMap.put(null, 99);
//         var entry = cmpMap.pollLastEntry();
//         assertNotNull(entry);
//         assertNull(entry.getKey());
//         assertEquals(99, entry.getValue());
//         assertEquals(2, cmpMap.size());
//     }

//     @Test
//     void pollLastEntry_IntegerKeys_NaturalOrdering() {
//         var intMap = new ConcurrentNavigableMapNullSafe<Integer, String>();
//         intMap.put(10, "ten");
//         intMap.put(55, "fifty‑five");
//         intMap.put(99, "ninety‑nine");
//         var entry = intMap.pollLastEntry();
//         assertNotNull(entry);
//         assertEquals(99, entry.getKey());
//         assertEquals("ninety‑nine", entry.getValue());
//         assertEquals(2, intMap.size());
//     }

//     @Test
//     void pollLastEntry_RepeatedCallsUntilEmpty() {
//         map.put("a", 1);
//         map.put("b", 2);
//         map.put("c", 3);
//         var e1 = map.pollLastEntry();
//         assertEquals("c", e1.getKey());
//         assertEquals(3, e1.getValue());
//         var e2 = map.pollLastEntry();
//         assertEquals("b", e2.getKey());
//         assertEquals(2, e2.getValue());
//         var e3 = map.pollLastEntry();
//         assertEquals("a", e3.getKey());
//         assertEquals(1, e3.getValue());
//         assertNull(map.pollLastEntry());
//         assertEquals(0, map.size());
//     }

//     @Test
//     void pollLastEntry_InternalMapIsNull_ThrowsNPE() throws Exception {
//         var broken = new ConcurrentNavigableMapNullSafe<String, Integer>();
//         setInternalMap(broken, null);
//         assertThrows(NullPointerException.class, broken::pollLastEntry);
//     }

//     @Test
//     void pollLastEntry_InternalMapWrongType_ThrowsClassCastException() throws Exception {
//         var broken = new ConcurrentNavigableMapNullSafe<String, Integer>();
//         setInternalMap(broken, new ConcurrentHashMap<>());
//         assertThrows(ClassCastException.class, broken::pollLastEntry);
//     }

//     @Test
//     void pollLastEntry_ComparatorThrowsRuntimeException() throws Exception {
//         Comparator<String> exploding = (o1, o2) -> {
//             if ("badKey".equals(o1) || "badKey".equals(o2)) {
//                 throw new IllegalArgumentException("bad key encountered");
//             }
//             return o1.compareTo(o2);
//         };
//         var cmpMap = new ConcurrentNavigableMapNullSafe<String, Integer>();
//         setInternalMap(cmpMap, new ConcurrentSkipListMap<>(exploding));
//         cmpMap.put("good", 1);
//         cmpMap.put("badKey", 2);
//         assertThrows(IllegalArgumentException.class, cmpMap::pollLastEntry);
//     }

//     @Test
//     void pollLastEntry_WrapEntryCastFailure_ThrowsClassCastException() throws Exception {
//         var mismatched = new ConcurrentNavigableMapNullSafe<String, Integer>();
//         var rawMap = new ConcurrentSkipListMap<Object, Object>();
//         // key/value types do not match <String,Integer>
//         rawMap.put(123, 456);
//         setInternalMap(mismatched, rawMap);
//         assertThrows(ClassCastException.class, mismatched::pollLastEntry);
//     }

//     @SuppressWarnings("unchecked")
//     private K fromInternalKey(Object key) {
//         return key == NULL_SENTINEL ? null : (K) key;
//     }

//     @SuppressWarnings("unchecked")
//     public V remove(Object key) {
//         Object iKey = toInternalKey(key);
//         Object old = internalMap.remove(iKey);
//         if (old == null)
//             old = overflowMap.remove(iKey);
//         return (V) old;
//     }
}