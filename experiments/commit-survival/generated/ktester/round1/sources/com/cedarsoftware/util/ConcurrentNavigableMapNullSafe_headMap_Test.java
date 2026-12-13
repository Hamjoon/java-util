package com.cedarsoftware.util;

import java.util.concurrent.ConcurrentSkipListMap;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableMapNullSafe_headMap_Test {

    private ConcurrentNavigableMapNullSafe<String, Integer> map;

    private static final long serialVersionUID = 1L;

    private static final Object NULL_SENTINEL = new Object();

//     private final ConcurrentSkipListMap<Object, V> internalMap;

//     private Comparator<? super K> originalComparator;

//     private final ConcurrentHashMap<K, V> fallbackMap = new ConcurrentHashMap<>();

//     private class HeadMapView extends AbstractMap<K, V> implements ConcurrentNavigableMap<K, V>, Serializable {

        private static final long serialVersionUID = 1L;

//         private final K toKey;

        private final boolean inclusive;

        HeadMapView(K toKey, boolean inclusive) {
            this.toKey = toKey;
            this.inclusive = inclusive;
        }

        private boolean inRange(Object key) {
            if (key == null)
                key = NULL_SENTINEL;
            Object bound = toInternalKey(toKey);
            int cmp = compareKeys(key, bound);
            return inclusive ? cmp <= 0 : cmp < 0;
        }

        @Override
        public V get(Object key) {
            if (!inRange(key))
                return null;
            return ConcurrentNavigableMapNullSafe.this.get(key);
        }

        @Override
        public boolean containsKey(Object key) {
            return inRange(key) && ConcurrentNavigableMapNullSafe.this.containsKey(key);
        }

        @Override
        public V put(K key, V value) {
            return ConcurrentNavigableMapNullSafe.this.put(key, value);
        }

        @Override
        public V remove(Object key) {
            if (!inRange(key))
                return null;
            return ConcurrentNavigableMapNullSafe.this.remove(key);
        }

        @Override
        public Set<Entry<K, V>> entrySet() {
            return new AbstractSet<Entry<K, V>>() {

                @Override
                public Iterator<Entry<K, V>> iterator() {
                    Iterator<Entry<K, V>> it = ConcurrentNavigableMapNullSafe.this.entrySet().iterator();
                    return new Iterator<Entry<K, V>>() {

                        Entry<K, V> next = advance();

                        private Entry<K, V> advance() {
                            while (it.hasNext()) {
                                Entry<K, V> e = it.next();
                                if (inRange(e.getKey()))
                                    return e;
                            }
                            return null;
                        }

                        @Override
                        public boolean hasNext() {
                            return next != null;
                        }

                        @Override
                        public Entry<K, V> next() {
                            if (next == null)
                                throw new NoSuchElementException();
                            Entry<K, V> e = next;
                            next = advance();
                            return e;
                        }
                    };
                }

                @Override
                public int size() {
                    int cnt = 0;
                    for (Entry<K, V> e : ConcurrentNavigableMapNullSafe.this.entrySet()) {
                        if (inRange(e.getKey()))
                            cnt++;
                    }
                    return cnt;
                }
            };
        }

        @Override
        public Comparator<? super K> comparator() {
            return originalComparator;
        }

        @Override
        public K firstKey() {
            for (K k : keySet()) return k;
            throw new NoSuchElementException();
        }

        @Override
        public K lastKey() {
            K last = null;
            for (K k : keySet()) last = k;
            if (last == null)
                throw new NoSuchElementException();
            return last;
        }

        @Override
        public NavigableSet<K> navigableKeySet() {
            // Return a view of the keys that respects the head‑map bounds.
            return new KeyNavigableSet() {

                @Override
                public Iterator<K> iterator() {
                    Iterator<K> it = super.iterator();
                    return new Iterator<K>() {

                        private K next = advance();

                        private K advance() {
                            while (it.hasNext()) {
                                K k = it.next();
                                if (inRange(k))
                                    return k;
                            }
                            return null;
                        }

                        @Override
                        public boolean hasNext() {
                            return next != null;
                        }

                        @Override
                        public K next() {
                            if (next == null)
                                throw new NoSuchElementException();
                            K r = next;
                            next = advance();
                            return r;
                        }

                        @Override
                        public void remove() {
                            it.remove();
                        }
                    };
                }

                @Override
                public int size() {
                    return HeadMapView.this.size();
                }

                @Override
                public boolean contains(Object o) {
                    return HeadMapView.this.containsKey(o);
                }
            };
        }

        @Override
        public int size() {
            int cnt = 0;
            for (K k : keySet()) cnt++;
            return cnt;
        }

        @Override
        public boolean isEmpty() {
            return size() == 0;
        }

        @Override
        public Set<K> keySet() {
            return new AbstractSet<K>() {

                @Override
                public Iterator<K> iterator() {
                    Iterator<Entry<K, V>> it = entrySet().iterator();
                    return new Iterator<K>() {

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
                    return HeadMapView.this.size();
                }

                @Override
                public boolean contains(Object o) {
                    return HeadMapView.this.containsKey(o);
                }

                @Override
                public void clear() {
                    throw new UnsupportedOperationException();
                }
            };
        }

        @Override
        public ConcurrentNavigableMap<K, V> subMap(K fromKey, boolean fromInclusive, K toKey, boolean toInclusive) {
            throw new UnsupportedOperationException();
        }

        @Override
        public ConcurrentNavigableMap<K, V> headMap(K toKey) {
            return headMap(toKey, false);
        }

        @Override
        public ConcurrentNavigableMap<K, V> tailMap(K fromKey) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Entry<K, V> lowerEntry(K key) {
            throw new UnsupportedOperationException();
        }

        @Override
        public K lowerKey(K key) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Entry<K, V> floorEntry(K key) {
            throw new UnsupportedOperationException();
        }

        @Override
        public K floorKey(K key) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Entry<K, V> ceilingEntry(K key) {
            throw new UnsupportedOperationException();
        }

        @Override
        public K ceilingKey(K key) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Entry<K, V> higherEntry(K key) {
            throw new UnsupportedOperationException();
        }

        @Override
        public K higherKey(K key) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Entry<K, V> firstEntry() {
            throw new UnsupportedOperationException();
        }

        @Override
        public Entry<K, V> lastEntry() {
            throw new UnsupportedOperationException();
        }

        @Override
        public Entry<K, V> pollFirstEntry() {
            throw new UnsupportedOperationException();
        }

        @Override
        public Entry<K, V> pollLastEntry() {
            throw new UnsupportedOperationException();
        }

        @Override
        public NavigableSet<K> descendingKeySet() {
            throw new UnsupportedOperationException();
        }

        @Override
        public ConcurrentNavigableMap<K, V> descendingMap() {
            throw new UnsupportedOperationException();
        }
    }

    private class KeyNavigableSet extends AbstractSet<K> implements NavigableSet<K> {

        @Override
        public Iterator<K> iterator() {
            Iterator<Object> it = internalMap.keySet().iterator();
            return new Iterator<K>() {

                @Override
                public boolean hasNext() {
                    return it.hasNext();
                }

                @Override
                public K next() {
                    return fromInternalKey(it.next());
                }

                @Override
                public void remove() {
                    it.remove();
                }
            };
        }

        @Override
        public int size() {
            return ConcurrentNavigableMapNullSafe.this.size();
        }

        @Override
        public boolean contains(Object o) {
            return ConcurrentNavigableMapNullSafe.this.containsKey(o);
        }

        @Override
        public boolean add(K e) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean remove(Object o) {
            return ConcurrentNavigableMapNullSafe.this.remove(o) != null;
        }

        @Override
        public void clear() {
            ConcurrentNavigableMapNullSafe.this.clear();
        }

        @Override
        public K lower(K e) {
            throw new UnsupportedOperationException();
        }

        @Override
        public K floor(K e) {
            throw new UnsupportedOperationException();
        }

        @Override
        public K ceiling(K e) {
            throw new UnsupportedOperationException();
        }

        @Override
        public K higher(K e) {
            throw new UnsupportedOperationException();
        }

        @Override
        public K pollFirst() {
            throw new UnsupportedOperationException();
        }

        @Override
        public K pollLast() {
            throw new UnsupportedOperationException();
        }

        @Override
        public NavigableSet<K> descendingSet() {
            throw new UnsupportedOperationException();
        }

        @Override
        public Iterator<K> descendingIterator() {
            throw new UnsupportedOperationException();
        }

        @Override
        public NavigableSet<K> subSet(K fromElement, boolean fromInclusive, K toElement, boolean toInclusive) {
            throw new UnsupportedOperationException();
        }

        @Override
        public NavigableSet<K> headSet(K toElement, boolean inclusive) {
            throw new UnsupportedOperationException();
        }

        @Override
        public NavigableSet<K> tailSet(K fromElement, boolean inclusive) {
            throw new UnsupportedOperationException();
        }

        @Override
        public SortedSet<K> subSet(K fromElement, K toElement) {
            throw new UnsupportedOperationException();
        }

        @Override
        public SortedSet<K> headSet(K toElement) {
            throw new UnsupportedOperationException();
        }

        @Override
        public SortedSet<K> tailSet(K fromElement) {
            throw new UnsupportedOperationException();
        }

        @Override
        public K first() {
            return firstKey();
        }

        @Override
        public K last() {
            return lastKey();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Fresh map for each test
        map = new ConcurrentNavigableMapNullSafe<>();
        // Populate with a deterministic ordering
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        // null key is considered *last* in ascending order
        map.put(null, 99);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the map to help GC – not strictly required
        map.clear();
    }

//     private ConcurrentNavigableMapNullSafe<Integer, String> createMapWithComparator(Comparator<Integer> comparator) throws Exception {
//         // Build a real ConcurrentSkipListMap that respects the comparator
//         ConcurrentSkipListMap<K, V> internal = new ConcurrentSkipListMap<>(comparator);
//         internal.put((K) Integer.valueOf(1), (V) "one");
//         internal.put((K) Integer.valueOf(2), (V) "two");
//         internal.put((K) Integer.valueOf(3), (V) "three");
//         // Instantiate the wrapper and inject the internal map & comparator via reflection
//         ConcurrentNavigableMapNullSafe<K, V> wrapper = new ConcurrentNavigableMapNullSafe<>();
//         java.lang.reflect.Field internalMapField = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
//         internalMapField.setAccessible(true);
//         internalMapField.set(wrapper, internal);
//         java.lang.reflect.Field comparatorField = ConcurrentNavigableMapNullSafe.class.getDeclaredField("originalComparator");
//         comparatorField.setAccessible(true);
//         comparatorField.set(wrapper, comparator);
//         return wrapper;
//     }

//     private int compareKeysExternal(K a, K b) {
//         return compareKeys(toInternalKey(a), toInternalKey(b));
//     }

    @Test
    void headMap_exclusive_false_excludesToKey() {
        // toKey = "b", inclusive = false → should contain only keys < "b"
        ConcurrentNavigableMap<String, Integer> head = map.headMap("b", false);
        assertEquals(1, head.size(), "Expected only one entry before key \"b\"");
        assertTrue(head.containsKey("a"));
        assertFalse(head.containsKey("b"));
        assertFalse(head.containsKey("c"));
        assertFalse(head.containsKey(null));
        // Verify that the returned map is a view backed by the original map
        head.put("z", 100);
        assertTrue(map.containsKey("z"));
        assertEquals(100, map.get("z"));
    }

    @Test
    void headMap_inclusive_true_includesToKey() {
        // toKey = "b", inclusive = true → should contain keys <= "b"
        ConcurrentNavigableMap<String, Integer> head = map.headMap("b", true);
        assertEquals(2, head.size(), "Expected two entries up to and including key \"b\"");
        assertTrue(head.containsKey("a"));
        assertTrue(head.containsKey("b"));
        assertFalse(head.containsKey("c"));
        assertFalse(head.containsKey(null));
    }

    @Test
    void headMap_withNullToKey_exclusive_false_excludesNullKey() {
        // Null is considered the *largest* key. headMap(null, false) should contain all
        // non‑null keys but not the null key itself.
        ConcurrentNavigableMap<String, Integer> head = map.headMap(null, false);
        assertEquals(3, head.size(), "All non‑null keys should be present");
        assertTrue(head.containsKey("a"));
        assertTrue(head.containsKey("b"));
        assertTrue(head.containsKey("c"));
        assertFalse(head.containsKey(null));
    }

    @Test
    void headMap_withNullToKey_inclusive_true_includesNullKey() {
        // Inclusive true should also bring the null key into the view.
        ConcurrentNavigableMap<String, Integer> head = map.headMap(null, true);
        assertEquals(4, head.size(), "All keys including null should be present");
        assertTrue(head.containsKey("a"));
        assertTrue(head.containsKey("b"));
        assertTrue(head.containsKey("c"));
        assertTrue(head.containsKey(null));
        assertEquals(99, head.get(null));
    }

    @Test
    void headMap_isIndependentViewWhenMutated() {
        // Obtain a headMap view and then remove an entry from it.
        ConcurrentNavigableMap<String, Integer> head = map.headMap("c", false);
        assertTrue(head.containsKey("a"));
        assertTrue(head.containsKey("b"));
        assertFalse(head.containsKey("c"));
        // Removing via the view should affect the original map
        Integer removed = head.remove("a");
        assertEquals(1, removed);
        assertNull(map.get("a"));
        // "a" removed, null key still present
        assertEquals(3, map.size());
    }

    @Test
    void headMap_returnsConcurrentNavigableMapNullSafeInstance() {
        ConcurrentNavigableMap<String, Integer> head = map.headMap("b", true);
        // The concrete type should be the same wrapper class, ensuring null‑safety continues.
        assertTrue(head instanceof ConcurrentNavigableMapNullSafe, "headMap should return a ConcurrentNavigableMapNullSafe instance");
    }

    @Test
    void headMap_basic_inclusive_true_containsToKey() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(1, "one");
        intMap.put(2, "two");
        intMap.put(3, "three");
        ConcurrentNavigableMap<Integer, String> head = intMap.headMap(3, true);
        assertTrue(head instanceof ConcurrentNavigableMapNullSafe, "Result must be ConcurrentNavigableMapNullSafe");
        assertEquals(3, head.size());
        assertTrue(head.containsKey(1));
        assertTrue(head.containsKey(2));
        assertTrue(head.containsKey(3));
    }

    @Test
    void headMap_basic_inclusive_false_excludesToKey() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(1, "one");
        intMap.put(2, "two");
        intMap.put(3, "three");
        ConcurrentNavigableMap<Integer, String> head = intMap.headMap(3, false);
        assertTrue(head instanceof ConcurrentNavigableMapNullSafe);
        assertEquals(2, head.size());
        assertTrue(head.containsKey(1));
        assertTrue(head.containsKey(2));
        assertFalse(head.containsKey(3));
    }

    @Test
    void headMap_nullKey_inclusive_true_includesNull() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(1, "one");
        intMap.put(null, "nullVal");
        intMap.put(2, "two");
        ConcurrentNavigableMap<Integer, String> head = intMap.headMap(null, true);
        assertTrue(head instanceof ConcurrentNavigableMapNullSafe);
        assertEquals(3, head.size());
        assertTrue(head.containsKey(1));
        assertTrue(head.containsKey(2));
        assertTrue(head.containsKey(null));
        assertEquals("nullVal", head.get(null));
    }

    @Test
    void headMap_nullKey_inclusive_false_excludesNull() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(1, "one");
        intMap.put(null, "nullVal");
        intMap.put(2, "two");
        ConcurrentNavigableMap<Integer, String> head = intMap.headMap(null, false);
        assertTrue(head instanceof ConcurrentNavigableMapNullSafe);
        assertEquals(2, head.size());
        assertTrue(head.containsKey(1));
        assertTrue(head.containsKey(2));
        assertFalse(head.containsKey(null));
    }

    @Test
    void headMap_emptyMap_returnsEmpty() {
        ConcurrentNavigableMapNullSafe<Integer, String> empty = new ConcurrentNavigableMapNullSafe<>();
        ConcurrentNavigableMap<Integer, String> head = empty.headMap(5, true);
        assertTrue(head instanceof ConcurrentNavigableMapNullSafe);
        assertEquals(0, head.size());
    }

    @Test
    void headMap_emptyMap_inclusiveFalse_returnsEmpty() {
        ConcurrentNavigableMapNullSafe<Integer, String> empty = new ConcurrentNavigableMapNullSafe<>();
        ConcurrentNavigableMap<Integer, String> head = empty.headMap(5, false);
        assertTrue(head instanceof ConcurrentNavigableMapNullSafe);
        assertEquals(0, head.size());
    }

    @Test
    void headMap_toKeySmallerThanAll_inclusiveTrue_empty() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(1, "one");
        intMap.put(2, "two");
        intMap.put(3, "three");
        ConcurrentNavigableMap<Integer, String> head = intMap.headMap(0, true);
        assertEquals(0, head.size());
    }

    @Test
    void headMap_toKeySmallerThanAll_inclusiveFalse_empty() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(1, "one");
        intMap.put(2, "two");
        intMap.put(3, "three");
        ConcurrentNavigableMap<Integer, String> head = intMap.headMap(0, false);
        assertEquals(0, head.size());
    }

    @Test
    void headMap_toKeyLargerThanAll_inclusiveTrue_fullMap() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(1, "one");
        intMap.put(2, "two");
        intMap.put(3, "three");
        ConcurrentNavigableMap<Integer, String> head = intMap.headMap(10, true);
        assertEquals(3, head.size());
        assertTrue(head.containsKey(1));
        assertTrue(head.containsKey(2));
        assertTrue(head.containsKey(3));
    }

    @Test
    void headMap_toKeyLargerThanAll_inclusiveFalse_fullMap() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(1, "one");
        intMap.put(2, "two");
        intMap.put(3, "three");
        ConcurrentNavigableMap<Integer, String> head = intMap.headMap(10, false);
        assertEquals(3, head.size());
        assertTrue(head.containsKey(1));
        assertTrue(head.containsKey(2));
        assertTrue(head.containsKey(3));
    }

    @Test
    void headMap_customComparator_reverseOrder_inclusiveTrue() throws Exception {
        Comparator<Integer> reverse = Comparator.reverseOrder();
        ConcurrentNavigableMapNullSafe<Integer, String> revMap = createMapWithComparator(reverse);
        // In reverse order, headMap(2, true) should contain keys >=2 in natural order: 3 and 2
        ConcurrentNavigableMap<Integer, String> head = revMap.headMap(2, true);
        assertTrue(head instanceof ConcurrentNavigableMapNullSafe);
        assertEquals(2, head.size());
        // Verify ordering: descending (3 then 2)
        Iterator<Integer> it = head.keySet().iterator();
        assertEquals(Integer.valueOf(3), it.next());
        assertEquals(Integer.valueOf(2), it.next());
    }

    @Test
    void headMap_customComparator_reverseOrder_inclusiveFalse() throws Exception {
        Comparator<Integer> reverse = Comparator.reverseOrder();
        ConcurrentNavigableMapNullSafe<Integer, String> revMap = createMapWithComparator(reverse);
        // Exclusive: only key 3 should remain
        ConcurrentNavigableMap<Integer, String> head = revMap.headMap(2, false);
        assertTrue(head instanceof ConcurrentNavigableMapNullSafe);
        assertEquals(1, head.size());
        assertTrue(head.containsKey(3));
        assertFalse(head.containsKey(2));
    }

    @Test
    void headMap_mutation_reflection_allowedAndDisallowed() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(1, "one");
        intMap.put(2, "two");
        intMap.put(3, "three");
        ConcurrentNavigableMap<Integer, String> head = intMap.headMap(3, true);
        // In‑range put
        head.put(2, "newTwo");
        assertEquals("newTwo", intMap.get(2));
        // Out‑of‑range put should throw IllegalArgumentException
        assertThrows(IllegalArgumentException.class, () -> head.put(4, "four"));
    }

    @Test
    void headMap_incompatibleKeyType_throwsClassCastException() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(1, "one");
        intMap.put(2, "two");
        assertThrows(ClassCastException.class, () -> intMap.headMap((Integer) (Object) "string", true));
    }

    @Test
    void headMap_incompatibleKeyTypeDouble_throwsClassCastException() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(1, "one");
        intMap.put(2, "two");
        assertThrows(ClassCastException.class, () -> intMap.headMap((Integer) (Object) Double.valueOf(2.5), false));
    }

    @Test
    void headMap_nonComparableKey_throwsClassCastException() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(1, "one");
        intMap.put(2, "two");
        Object nonComparable = new Object();
        assertThrows(ClassCastException.class, () -> intMap.headMap((Integer) (Object) nonComparable, true));
    }

    @Test
    void headMap_comparatorRejectsNull_throwsNullPointerException() throws Exception {
        // Comparator that does not handle null (will NPE)
        Comparator<Integer> noNulls = Comparator.comparingInt(Integer::intValue);
        ConcurrentNavigableMapNullSafe<Integer, String> mapWithBadComparator = createMapWithComparator(noNulls);
        mapWithBadComparator.put(null, "nullVal");
        assertThrows(NullPointerException.class, () -> mapWithBadComparator.headMap(null, true));
    }

    @Test
    void headMap_comparatorThrowsIllegalArgumentException_propagates() throws Exception {
        Comparator<Integer> exploding = (a, b) -> {
            if ((a != null && a.equals(5)) || (b != null && b.equals(5))) {
                throw new IllegalArgumentException("Disallowed key 5");
            }
            return Integer.compare(a, b);
        };
        ConcurrentNavigableMapNullSafe<Integer, String> map = createMapWithComparator(exploding);
        map.put(5, "five");
        map.put(6, "six");
        assertThrows(IllegalArgumentException.class, () -> map.headMap(5, false));
    }

    @SuppressWarnings("unchecked")
    private Object toInternalKey(Object key) {
        return key == null ? NULL_SENTINEL : key;
    }

//     @SuppressWarnings("unchecked")
//     private K fromInternalKey(Object key) {
//         return key == NULL_SENTINEL ? null : (K) key;
//     }

    @SuppressWarnings("unchecked")
    private int compareKeys(Object a, Object b) {
        if (a == NULL_SENTINEL && b == NULL_SENTINEL)
            return 0;
        if (a == NULL_SENTINEL)
            return 1;
        if (b == NULL_SENTINEL)
            return -1;
        K ka = (K) a;
        K kb = (K) b;
        if (originalComparator != null) {
            return originalComparator.compare(ka, kb);
        }
        if (ka instanceof Comparable && kb instanceof Comparable) {
            return ((Comparable<Object>) ka).compareTo(kb);
        }
        throw new ClassCastException("Keys are not comparable");
    }

//     @Override
//     public V put(K key, V value) {
//         Object ik = toInternalKey(key);
//         try {
//             internalMap.put(ik, value);
//         } catch (IllegalArgumentException e) {
//             fallbackMap.put(key, value);
//         }
//         return value;
//     }

//     @Override
//     public V get(Object key) {
//         Object ik = toInternalKey(key);
//         V v = internalMap.get(ik);
//         if (v != null)
//             return v;
//         @SuppressWarnings("unchecked")
//         K k = (K) key;
//         return fallbackMap.get(k);
//     }

    @Override
    public boolean containsKey(Object key) {
        Object ik = toInternalKey(key);
        if (internalMap.containsKey(ik))
            return true;
        @SuppressWarnings("unchecked")
        K k = (K) key;
        return fallbackMap.containsKey(k);
    }

//     @Override
//     public V remove(Object key) {
//         Object ik = toInternalKey(key);
//         V v = internalMap.remove(ik);
//         if (v != null)
//             return v;
//         @SuppressWarnings("unchecked")
//         K k = (K) key;
//         return fallbackMap.remove(k);
//     }

    @Override
    public void clear() {
        internalMap.clear();
        fallbackMap.clear();
    }

    @Override
    public int size() {
        return internalMap.size() + fallbackMap.size();
    }

//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         return new AbstractSet<Entry<K, V>>() {
// 
//             @Override
//             public Iterator<Entry<K, V>> iterator() {
//                 List<Entry<K, V>> all = new ArrayList<>();
//                 for (Map.Entry<Object, V> e : internalMap.entrySet()) {
//                     all.add(new SimpleEntry<>(fromInternalKey(e.getKey()), e.getValue()));
//                 }
//                 for (Map.Entry<K, V> e : fallbackMap.entrySet()) {
//                     all.add(new SimpleEntry<>(e.getKey(), e.getValue()));
//                 }
//                 all.sort((e1, e2) -> compareKeys(toInternalKey(e1.getKey()), toInternalKey(e2.getKey())));
//                 return all.iterator();
//             }
// 
//             @Override
//             public int size() {
//                 return ConcurrentNavigableMapNullSafe.this.size();
//             }
//         };
//     }

//     @Override
//     public Comparator<? super K> comparator() {
//         return originalComparator;
//     }

//     @Override
//     public K firstKey() {
//         for (Object ik : internalMap.keySet()) {
//             return fromInternalKey(ik);
//         }
//         return fallbackMap.keySet().stream().min(this::compareKeysExternal).orElse(null);
//     }

//     @Override
//     public K lastKey() {
//         Object ik = internalMap.lastKey();
//         if (ik != null)
//             return fromInternalKey(ik);
//         return fallbackMap.keySet().stream().max(this::compareKeysExternal).orElse(null);
//     }

//     @Override
//     public ConcurrentNavigableMap<K, V> headMap(K toKey, boolean inclusive) {
//         return headMap(toKey, false);
//     }

//     @Override
//     public ConcurrentNavigableMap<K, V> headMap(K toKey) {
//         return headMap(toKey, false);
//     }

//     @Override
//     public ConcurrentNavigableMap<K, V> tailMap(K fromKey, boolean inclusive) {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public ConcurrentNavigableMap<K, V> tailMap(K fromKey) {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public ConcurrentNavigableMap<K, V> subMap(K fromKey, boolean fromInclusive, K toKey, boolean toInclusive) {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public ConcurrentNavigableMap<K, V> subMap(K fromKey, K toKey) {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public Entry<K, V> lowerEntry(K key) {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public K lowerKey(K key) {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public Entry<K, V> floorEntry(K key) {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public K floorKey(K key) {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public Entry<K, V> ceilingEntry(K key) {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public K ceilingKey(K key) {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public Entry<K, V> higherEntry(K key) {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public K higherKey(K key) {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public Entry<K, V> firstEntry() {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public Entry<K, V> lastEntry() {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public Entry<K, V> pollFirstEntry() {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public Entry<K, V> pollLastEntry() {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public NavigableSet<K> navigableKeySet() {
//         return new KeyNavigableSet();
//     }

//     @Override
//     public NavigableSet<K> descendingKeySet() {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public ConcurrentNavigableMap<K, V> descendingMap() {
//         throw new UnsupportedOperationException();
//     }
}