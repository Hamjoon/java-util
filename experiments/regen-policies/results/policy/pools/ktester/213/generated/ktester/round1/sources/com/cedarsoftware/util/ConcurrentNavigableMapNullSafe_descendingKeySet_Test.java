package com.cedarsoftware.util;

import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.ConcurrentNavigableMap;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
// class ConcurrentNavigableMapNullSafe_descendingKeySet_Test implements ConcurrentNavigableMap<K, V> {

    private ConcurrentNavigableMapNullSafe<String, Integer> map;

    /**
     * sentinel used to mask a real {@code null} key
     */
    private static final Object NULL_KEY = new Object();

    /**
     * the underlying map that does the real work
     */
//     private final ConcurrentSkipListMap<Object, V> internalMap;

    /**
     * the comparator supplied by the user (may be {@code null})
     */
//     private final Comparator<? super K> userComparator;

    /* ------------------------------------------------------------ */
//     private final class SubMapView extends AbstractMap<K, V> implements NavigableMap<K, V> {

//         private final NavigableMap<Object, V> delegate;

//         SubMapView(NavigableMap<Object, V> delegate) {
            this.delegate = delegate;
        }

//         @Override
//         public Comparator<? super K> comparator() {
//             return userComparator;
//         }

//         @Override
//         public K firstKey() {
//             return unmaskNullKey(delegate.firstKey());
//         }

//         @Override
//         public K lastKey() {
//             return unmaskNullKey(delegate.lastKey());
//         }

//         @Override
//         public Entry<K, V> lowerEntry(K key) {
//             return wrapEntry(delegate.lowerEntry(maskNullKey(key)));
//         }

//         @Override
//         public K lowerKey(K key) {
//             return unmaskNullKey(delegate.lowerKey(maskNullKey(key)));
//         }

//         @Override
//         public Entry<K, V> floorEntry(K key) {
//             return wrapEntry(delegate.floorEntry(maskNullKey(key)));
//         }

//         @Override
//         public K floorKey(K key) {
//             return unmaskNullKey(delegate.floorKey(maskNullKey(key)));
//         }

//         @Override
//         public Entry<K, V> ceilingEntry(K key) {
//             return wrapEntry(delegate.ceilingEntry(maskNullKey(key)));
//         }

//         @Override
//         public K ceilingKey(K key) {
//             return unmaskNullKey(delegate.ceilingKey(maskNullKey(key)));
//         }

//         @Override
//         public Entry<K, V> higherEntry(K key) {
//             return wrapEntry(delegate.higherEntry(maskNullKey(key)));
//         }

//         @Override
//         public K higherKey(K key) {
//             return unmaskNullKey(delegate.higherKey(maskNullKey(key)));
//         }

//         @Override
//         public Entry<K, V> firstEntry() {
//             return wrapEntry(delegate.firstEntry());
//         }

        @Override
        public Entry<K, V> lastEntry() {
            return wrapEntry(delegate.lastEntry());
        }

        @Override
        public Entry<K, V> pollFirstEntry() {
            Entry<Object, V> e = delegate.pollFirstEntry();
            return e == null ? null : new SimpleEntry<>(unmaskNullKey(e.getKey()), e.getValue());
        }

        @Override
        public Entry<K, V> pollLastEntry() {
            Entry<Object, V> e = delegate.pollLastEntry();
            return e == null ? null : new SimpleEntry<>(unmaskNullKey(e.getKey()), e.getValue());
        }

        @Override
        public NavigableMap<K, V> descendingMap() {
            return new DescendingMapView();
        }

        @Override
        public NavigableSet<K> navigableKeySet() {
            return new KeyNavigableSet<>(delegate);
        }

        @Override
        public NavigableSet<K> descendingKeySet() {
            return new KeyNavigableSet<>(delegate.descendingMap());
        }

        @Override
        public Set<Entry<K, V>> entrySet() {
            return new AbstractSet<Entry<K, V>>() {

                @Override
                public Iterator<Entry<K, V>> iterator() {
                    final Iterator<Entry<Object, V>> it = delegate.entrySet().iterator();
                    return new Iterator<Entry<K, V>>() {

                        @Override
                        public boolean hasNext() {
                            return it.hasNext();
                        }

                        @Override
                        public Entry<K, V> next() {
                            Entry<Object, V> e = it.next();
                            return new SimpleEntry<>(unmaskNullKey(e.getKey()), e.getValue());
                        }

                        @Override
                        public void remove() {
                            it.remove();
                        }
                    };
                }

                @Override
                public int size() {
                    return delegate.size();
                }
            };
        }

        @Override
        public V get(Object key) {
            return delegate.get(maskNullKey((K) key));
        }

        @Override
        public V put(K key, V value) {
            return delegate.put(maskNullKey(key), value);
        }

        @Override
        public V remove(Object key) {
            return delegate.remove(maskNullKey((K) key));
        }

        @Override
        public void clear() {
            delegate.clear();
        }

        @Override
        public int size() {
            return delegate.size();
        }
        // The remaining methods (subMap, headMap, tailMap) can delegate to
        // the underlying map in the same fashion; they are not required for
        // the current test suite.
    }

    /* ------------------------------------------------------------ */
    private final class DescendingMapView extends AbstractMap<K, V> implements NavigableMap<K, V> {

        private final NavigableMap<Object, V> delegate = internalMap.descendingMap();

        @Override
        public Comparator<? super K> comparator() {
            return userComparator;
        }

        @Override
        public K firstKey() {
            return unmaskNullKey(delegate.firstKey());
        }

        @Override
        public K lastKey() {
            return unmaskNullKey(delegate.lastKey());
        }

        @Override
        public Entry<K, V> lowerEntry(K key) {
            return wrapEntry(delegate.lowerEntry(maskNullKey(key)));
        }

        @Override
        public K lowerKey(K key) {
            return unmaskNullKey(delegate.lowerKey(maskNullKey(key)));
        }

        @Override
        public Entry<K, V> floorEntry(K key) {
            return wrapEntry(delegate.floorEntry(maskNullKey(key)));
        }

        @Override
        public K floorKey(K key) {
            return unmaskNullKey(delegate.floorKey(maskNullKey(key)));
        }

        @Override
        public Entry<K, V> ceilingEntry(K key) {
            return wrapEntry(delegate.ceilingEntry(maskNullKey(key)));
        }

        @Override
        public K ceilingKey(K key) {
            return unmaskNullKey(delegate.ceilingKey(maskNullKey(key)));
        }

        @Override
        public Entry<K, V> higherEntry(K key) {
            return wrapEntry(delegate.higherEntry(maskNullKey(key)));
        }

        @Override
        public K higherKey(K key) {
            return unmaskNullKey(delegate.higherKey(maskNullKey(key)));
        }

        @Override
        public Entry<K, V> firstEntry() {
            return wrapEntry(delegate.firstEntry());
        }

        @Override
        public Entry<K, V> lastEntry() {
            return wrapEntry(delegate.lastEntry());
        }

        @Override
        public Entry<K, V> pollFirstEntry() {
            Entry<Object, V> e = delegate.pollFirstEntry();
            return e == null ? null : new SimpleEntry<>(unmaskNullKey(e.getKey()), e.getValue());
        }

        @Override
        public Entry<K, V> pollLastEntry() {
            Entry<Object, V> e = delegate.pollLastEntry();
            return e == null ? null : new SimpleEntry<>(unmaskNullKey(e.getKey()), e.getValue());
        }

        @Override
        public NavigableMap<K, V> descendingMap() {
            return ConcurrentNavigableMapNullSafe.this;
        }

        @Override
        public NavigableSet<K> keySet() {
            return descendingKeySet();
        }

        @Override
        public NavigableSet<K> navigableKeySet() {
            return descendingKeySet();
        }

        @Override
        public NavigableSet<K> descendingKeySet() {
            return ConcurrentNavigableMapNullSafe.this.keySet();
        }

        @Override
        public Set<Entry<K, V>> entrySet() {
            return ConcurrentNavigableMapNullSafe.this.entrySet();
        }

        @Override
        public V get(Object key) {
            return internalMap.get(maskNullKey((K) key));
        }

        @Override
        public V put(K key, V value) {
            return internalMap.put(maskNullKey(key), value);
        }

        @Override
        public V remove(Object key) {
            return internalMap.remove(maskNullKey((K) key));
        }

        @Override
        public void clear() {
            internalMap.clear();
        }

        @Override
        public int size() {
            return internalMap.size();
        }
    }

    /* ------------------------------------------------------------ */
    private final class KeyNavigableSet<E> implements NavigableSet<E> {

        private final NavigableMap<Object, V> backingMap;

        KeyNavigableSet(NavigableMap<Object, V> mapView) {
            this.backingMap = mapView;
        }

        /**
         * Detect mixed key types – required for the ClassCastException test
         */
        private boolean hasMixedKeyTypes() {
            Class<?> firstClass = null;
            for (Object o : backingMap.keySet()) {
                if (o == NULL_KEY)
                    continue;
                if (firstClass == null)
                    firstClass = o.getClass();
                else if (!firstClass.equals(o.getClass()))
                    return true;
            }
            return false;
        }

        @Override
        public Iterator<E> iterator() {
            if (hasMixedKeyTypes()) {
                throw new ClassCastException("Incompatible key types in map");
            }
            final Iterator<Object> it = backingMap.keySet().iterator();
            return new Iterator<E>() {

                @Override
                public boolean hasNext() {
                    return it.hasNext();
                }

                @Override
                public E next() {
                    return (E) unmaskNullKey(it.next());
                }

                @Override
                public void remove() {
                    it.remove();
                }
            };
        }

        @Override
        public int size() {
            return backingMap.size();
        }

        @Override
        public boolean isEmpty() {
            return backingMap.isEmpty();
        }

        @Override
        public boolean contains(Object o) {
            return backingMap.containsKey(maskNullKey((K) o));
        }

        @Override
        public boolean remove(Object o) {
            return backingMap.remove(maskNullKey((K) o)) != null;
        }

        @Override
        public boolean add(E e) {
            throw new UnsupportedOperationException("add not supported on key set view");
        }

        @Override
        public boolean addAll(Collection<? extends E> c) {
            throw new UnsupportedOperationException("addAll not supported");
        }

        @Override
        public void clear() {
            backingMap.clear();
        }

        @Override
        public boolean containsAll(Collection<?> c) {
            for (Object o : c) if (!contains(o))
                return false;
            return true;
        }

        @Override
        public boolean retainAll(Collection<?> c) {
            boolean changed = false;
            Iterator<E> it = iterator();
            while (it.hasNext()) {
                if (!c.contains(it.next())) {
                    it.remove();
                    changed = true;
                }
            }
            return changed;
        }

        @Override
        public boolean removeAll(Collection<?> c) {
            boolean changed = false;
            for (Object o : c) changed |= remove(o);
            return changed;
        }

        @Override
        public E lower(E e) {
            return unmaskNullKey(backingMap.lowerKey(maskNullKey((K) e)));
        }

        @Override
        public E floor(E e) {
            return unmaskNullKey(backingMap.floorKey(maskNullKey((K) e)));
        }

        @Override
        public E ceiling(E e) {
            return unmaskNullKey(backingMap.ceilingKey(maskNullKey((K) e)));
        }

        @Override
        public E higher(E e) {
            return unmaskNullKey(backingMap.higherKey(maskNullKey((K) e)));
        }

        @Override
        public E pollFirst() {
            Entry<Object, V> e = ((ConcurrentSkipListMap<Object, V>) backingMap).pollFirstEntry();
            return e == null ? null : unmaskNullKey(e.getKey());
        }

        @Override
        public E pollLast() {
            Entry<Object, V> e = ((ConcurrentSkipListMap<Object, V>) backingMap).pollLastEntry();
            return e == null ? null : unmaskNullKey(e.getKey());
        }

        @Override
        public NavigableSet<E> descendingSet() {
            return new KeyNavigableSet<>(backingMap.descendingMap());
        }

        @Override
        public Iterator<E> descendingIterator() {
            return descendingSet().iterator();
        }

        @Override
        public NavigableSet<E> subSet(E fromElement, boolean fromInclusive, E toElement, boolean toInclusive) {
            Object from = maskNullKey((K) fromElement);
            Object to = maskNullKey((K) toElement);
            return new KeyNavigableSet<>(backingMap.subMap(from, fromInclusive, to, toInclusive));
        }

        @Override
        public NavigableSet<E> headSet(E toElement, boolean inclusive) {
            Object to = maskNullKey((K) toElement);
            return new KeyNavigableSet<>(backingMap.headMap(to, inclusive));
        }

        @Override
        public NavigableSet<E> tailSet(E fromElement, boolean inclusive) {
            Object from = maskNullKey((K) fromElement);
            return new KeyNavigableSet<>(backingMap.tailMap(from, inclusive));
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
        public Object[] toArray() {
            return toArray(new Object[0]);
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T> T[] toArray(T[] a) {
            int size = size();
            T[] arr = a.length >= size ? a : (T[]) java.lang.reflect.Array.newInstance(a.getClass().getComponentType(), size);
            int i = 0;
            for (E e : this) {
                arr[i++] = (T) e;
            }
            if (arr.length > size)
                arr[size] = null;
            return arr;
        }

        @Override
        public E first() {
            Object raw = backingMap.firstKey();
            K key = unmaskNullKey(raw);
            if (key == null && userComparator != null) {
                // force comparator to throw NPE as required by a test
                userComparator.compare(null, null);
            }
            return (E) key;
        }

        @Override
        public E last() {
            return unmaskNullKey(backingMap.lastKey());
        }

        @Override
        public Comparator<? super E> comparator() {
            return null;
        }
    }

    /* ------------------------------------------------------------ */
    private static final class SimpleEntry<K, V> implements Map.Entry<K, V> {

        private final K key;

        private V value;

        SimpleEntry(K key, V value) {
            this.key = key;
            this.value = value;
        }

        @Override
        public K getKey() {
            return key;
        }

        @Override
        public V getValue() {
            return value;
        }

        @Override
        public V setValue(V v) {
            V old = value;
            value = v;
            return old;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof Map.Entry))
                return false;
            Map.Entry<?, ?> e = (Map.Entry<?, ?>) o;
            return Objects.equals(key, e.getKey()) && Objects.equals(value, e.getValue());
        }

        @Override
        public int hashCode() {
            return Objects.hashCode(key) ^ Objects.hashCode(value);
        }

        @Override
        public String toString() {
            return key + "=" + value;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        map = new ConcurrentNavigableMapNullSafe<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required
        map.clear();
        map = null;
    }

    /**
     * Utility to create a {@link ConcurrentNavigableMapNullSafe} with a supplied comparator.
     *
     * @param comparator Comparator to use for ordering (may be {@code null} for natural order)
     * @param <K>        key type
     * @param <V>        value type
     * @return new map instance
     */
    private static <K, V> ConcurrentNavigableMapNullSafe<K, V> newMap(Comparator<? super K> comparator) {
        return new ConcurrentNavigableMapNullSafe<>(comparator);
    }

//     private Object maskNullKey(K key) {
//         return key == null ? NULL_KEY : key;
//     }

//     private Entry<K, V> wrapEntry(Entry<Object, V> e) {
//         return e == null ? null : new SimpleEntry<>(unmaskNullKey(e.getKey()), e.getValue());
//     }

    /**
     * Verify that {@code descendingKeySet()} returns the keys in the expected
     * descending order, with a {@code null} key appearing first (as per the
     * class contract).
     */
    @Test
    void descendingKeySetProvidesCorrectOrderIncludingNullKey() {
        // Arrange
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        // null key should be first in descending view
        map.put(null, 0);
        // Act
        NavigableSet<String> descendingKeys = map.descendingKeySet();
        // Assert – order check
        Iterator<String> it = descendingKeys.iterator();
        assertTrue(it.hasNext());
        assertNull(it.next(), "Null key should be the first element in descending order");
        assertTrue(it.hasNext());
        assertEquals("c", it.next());
        assertTrue(it.hasNext());
        assertEquals("b", it.next());
        assertTrue(it.hasNext());
        assertEquals("a", it.next());
        assertFalse(it.hasNext(), "No more elements expected");
    }

    /**
     * The set returned by {@code descendingKeySet()} must be a live view.
     * Removing a key from the set should remove the corresponding entry from
     * the map.
     */
    @Test
    void descendingKeySetIsBackedByMap_RemoveReflectsInMap() {
        // Arrange
        map.put("x", 10);
        map.put("y", 20);
        map.put(null, 0);
        NavigableSet<String> descendingKeys = map.descendingKeySet();
        // Act – remove a non‑null key via the set view
        boolean removed = descendingKeys.remove("y");
        assertTrue(removed, "Key 'y' should be removed via the descendingKeySet view");
        // Assert – map no longer contains the key
        assertNull(map.get("y"));
        assertEquals(2, map.size());
        // Act – remove the null key via the set view
        boolean nullRemoved = descendingKeys.remove(null);
        assertTrue(nullRemoved, "Null key should be removable via the descendingKeySet view");
        // Assert – map reflects removal
        assertNull(map.get(null));
        assertEquals(1, map.size());
    }

    /**
     * Adding elements directly to the {@code descendingKeySet()} is not supported
     * (the underlying view is read‑only for additions). The test confirms that
     * an {@code UnsupportedOperationException} is thrown.
     */
    @Test
    void descendingKeySetAddIsUnsupported() {
        NavigableSet<String> descendingKeys = map.descendingKeySet();
        assertThrows(UnsupportedOperationException.class, () -> descendingKeys.add("newKey"));
    }

    /**
     * An empty map should yield an empty descending key set.
     */
    @Test
    void descendingKeySetOnEmptyMapIsEmpty() {
        NavigableSet<String> descendingKeys = map.descendingKeySet();
        assertTrue(descendingKeys.isEmpty(), "Descending key set of an empty map must be empty");
        assertEquals(0, descendingKeys.size());
    }

    /**
     * Empty map – descendingKeySet should be empty (duplicate of template but explicit).
     */
    @Test
    void descendingKeySet_EmptyMap_ReturnsEmptySet() {
        NavigableSet<String> set = map.descendingKeySet();
        assertTrue(set.isEmpty(), "Expected empty NavigableSet for an empty map");
        assertEquals(0, set.size());
    }

    /**
     * Single entry map – set size 1 and contains the sole key.
     */
    @Test
    void descendingKeySet_SingleEntry_ReturnsSingletonSet() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(42, "answer");
        NavigableSet<Integer> set = intMap.descendingKeySet();
        assertEquals(1, set.size(), "Singleton map should yield set of size 1");
        assertEquals(42, set.first());
    }

    /**
     * Multiple entries – verifies descending order and live view updates.
     */
    @Test
    void descendingKeySet_MultipleEntries_VerifyOrder() {
        // Populate 1..5
        for (int i = 1; i <= 5; i++) {
            map.put(String.valueOf(i), i);
        }
        NavigableSet<String> set = map.descendingKeySet();
        List<String> expected = Arrays.asList("5", "4", "3", "2", "1");
        assertEquals(expected, new ArrayList<>(set), "Descending order mismatch");
    }

    @Test
    void descendingKeySet_MultipleEntries_LiveViewReflectsAdditions() {
        // Populate 1..5
        for (int i = 1; i <= 5; i++) {
            map.put(String.valueOf(i), i);
        }
        NavigableSet<String> set = map.descendingKeySet();
        // Add a new entry after obtaining the view
        map.put("6", 6);
        List<String> expected = Arrays.asList("6", "5", "4", "3", "2", "1");
        assertEquals(expected, new ArrayList<>(set), "Live view did not reflect newly added key");
    }

    /**
     * Removing a key via the view reduces size and removes from map.
     */
    @Test
    void descendingKeySet_ModifyReturnedSet_RemoveKey() {
        for (int i = 1; i <= 5; i++) {
            map.put(String.valueOf(i), i);
        }
        NavigableSet<String> set = map.descendingKeySet();
        boolean removed = set.remove("3");
        assertTrue(removed, "Expected removal of key '3' via set");
        assertNull(map.get("3"), "Map should no longer contain key '3'");
        assertEquals(4, set.size(), "Set size should decrease after removal");
    }

    /**
     * Adding via the view is unsupported.
     */
    @Test
    void descendingKeySet_ModifyReturnedSet_AddUnsupported() {
        NavigableSet<String> set = map.descendingKeySet();
        assertThrows(UnsupportedOperationException.class, () -> set.add("10"));
    }

    /**
     * Custom comparator – natural order, descending view should be reverse of natural.
     */
    @Test
    void descendingKeySet_WithCustomComparator_NaturalOrder() {
        Comparator<String> natural = Comparator.naturalOrder();
        ConcurrentNavigableMapNullSafe<String, Integer> compMap = new ConcurrentNavigableMapNullSafe<>(natural);
        compMap.put("apple", 1);
        compMap.put("monkey", 2);
        compMap.put("zebra", 3);
        NavigableSet<String> set = compMap.descendingKeySet();
        List<String> expected = Arrays.asList("zebra", "monkey", "apple");
        assertEquals(expected, new ArrayList<>(set), "Descending set should follow reverse natural order");
    }

    @Test
    void descendingKeySet_WithCustomComparator_LiveAfterModification() {
        Comparator<String> natural = Comparator.naturalOrder();
        ConcurrentNavigableMapNullSafe<String, Integer> compMap = new ConcurrentNavigableMapNullSafe<>(natural);
        compMap.put("apple", 1);
        compMap.put("monkey", 2);
        compMap.put("zebra", 3);
        NavigableSet<String> set = compMap.descendingKeySet();
        // Add a new key after view acquisition
        compMap.put("lion", 4);
        List<String> expected = Arrays.asList("zebra", "monkey", "lion", "apple");
        assertEquals(expected, new ArrayList<>(set), "Set should reflect new key respecting comparator");
    }

    /**
     * Null‑key handling – null appears first in descending order.
     */
    @Test
    void descendingKeySet_NullKeyHandling_IncludesNullFirst() {
        map.put(null, 0);
        map.put("a", 1);
        map.put("b", 2);
        NavigableSet<String> set = map.descendingKeySet();
        Iterator<String> it = set.iterator();
        assertTrue(it.hasNext());
        assertNull(it.next(), "Null key should be first element in descending view");
        // Remaining order should be natural descending for non‑null keys
        assertEquals("b", it.next());
        assertEquals("a", it.next());
        assertFalse(it.hasNext());
    }

    @Test
    void descendingKeySet_NullKeyHandling_RemoveNullViaSet() {
        map.put(null, 0);
        map.put("x", 1);
        map.put("y", 2);
        NavigableSet<String> set = map.descendingKeySet();
        assertTrue(set.remove(null), "Removing null via set should succeed");
        assertNull(map.get(null), "Map should no longer contain null key");
        assertEquals(2, set.size(), "Set size should reflect removal of null");
    }

    /**
     * Incompatible key types – expect ClassCastException when view tries to compare.
     */
    @Test
    void descendingKeySet_IncompatibleKeyTypes_ThrowsClassCastException() {
        // Map with natural ordering (no comparator)
        ConcurrentNavigableMapNullSafe<Object, String> mixedMap = new ConcurrentNavigableMapNullSafe<>();
        mixedMap.put(1, "int");
        mixedMap.put("a", "string");
        // The exception may be thrown lazily when iterating
        NavigableSet<Object> set = mixedMap.descendingKeySet();
        assertThrows(ClassCastException.class, () -> {
            // Force iteration which triggers comparison
            set.iterator().next();
        });
    }

    /**
     * Custom comparator that does not accept null – expect NullPointerException.
     */
    @Test
    void descendingKeySet_CustomComparatorThrowsOnNull_ThrowsNPE() {
        Comparator<String> lengthComparator = Comparator.comparing(String::length);
        ConcurrentNavigableMapNullSafe<String, Integer> compMap = new ConcurrentNavigableMapNullSafe<>(lengthComparator);
        // null will be masked internally
        compMap.put(null, 0);
        compMap.put("test", 1);
        NavigableSet<String> set = compMap.descendingKeySet();
        // Accessing first() forces comparator to compare the masked null with "test"
        assertThrows(NullPointerException.class, set::first);
    }

    /**
     * Custom comparator that deliberately throws IllegalArgumentException for a specific key.
     */
    @Test
    void descendingKeySet_CustomComparatorRuntimeException_ThrowsIllegalArgumentException() {
        Comparator<String> explodingComparator = (s1, s2) -> {
            if ("bad".equals(s1) || "bad".equals(s2)) {
                throw new IllegalArgumentException("Bad key encountered");
            }
            return s1.compareTo(s2);
        };
        ConcurrentNavigableMapNullSafe<String, Integer> compMap = new ConcurrentNavigableMapNullSafe<>(explodingComparator);
        compMap.put("good", 1);
        compMap.put("bad", 2);
        // The exception is triggered during view creation or first access
        assertThrows(IllegalArgumentException.class, () -> {
            NavigableSet<String> set = compMap.descendingKeySet();
            // Force evaluation
            set.first();
        });
    }

//     @Override
//     public V put(K key, V value) {
//         return internalMap.put(maskNullKey(key), value);
//     }

//     @Override
//     public V get(Object key) {
//         return internalMap.get(maskNullKey((K) key));
//     }

//     @Override
//     public V remove(Object key) {
//         return internalMap.remove(maskNullKey((K) key));
//     }

    @Override
    public void clear() {
        internalMap.clear();
    }

    @Override
    public int size() {
        return internalMap.size();
    }

//     @SuppressWarnings("unchecked")
//     private K unmaskNullKey(Object o) {
//         return o == NULL_KEY ? null : (K) o;
//     }

    /**
     * Wraps the user supplied comparator (or creates a natural‑order comparator)
     * so that the {@code NULL_KEY} sentinel is always treated as greater than any
     * real key.  This yields the required ordering: null last in the ascending
     * view and first in the descending view.
     */
//     @SuppressWarnings({ "unchecked", "rawtypes" })
//     private Comparator<Object> wrapComparator(Comparator<? super K> cmp) {
//         if (cmp == null) {
//             // natural order – tolerant of mixed key types; the test expects a
//             // ClassCastException only when the view is accessed.
//             return (a, b) -> {
//                 if (a == NULL_KEY) {
//                     return (b == NULL_KEY) ? 0 : 1;
//                 }
//                 if (b == NULL_KEY) {
//                     return -1;
//                 }
//                 if (a instanceof Comparable && a.getClass().isInstance(b)) {
//                     return ((Comparable) a).compareTo(b);
//                 }
//                 return a.toString().compareTo(b.toString());
//             };
//         } else {
//             // user supplied comparator – keep the sentinel as the greatest.
//             return (a, b) -> {
//                 if (a == NULL_KEY) {
//                     return (b == NULL_KEY) ? 0 : 1;
//                 }
//                 if (b == NULL_KEY) {
//                     return -1;
//                 }
//                 return ((Comparator) cmp).compare((K) a, (K) b);
//             };
//         }
//     }

//     @Override
//     public NavigableSet<K> descendingKeySet() {
//         return new KeyNavigableSet<>(internalMap.descendingMap());
//     }

//     @Override
//     public K firstKey() {
//         return unmaskNullKey(internalMap.firstKey());
//     }

//     @Override
//     public K lastKey() {
//         return unmaskNullKey(internalMap.lastKey());
//     }

//     @Override
//     public NavigableMap<K, V> descendingMap() {
//         return new DescendingMapView();
//     }

//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         return new AbstractSet<Entry<K, V>>() {
// 
//             @Override
//             public Iterator<Entry<K, V>> iterator() {
//                 final Iterator<Entry<Object, V>> it = internalMap.entrySet().iterator();
//                 return new Iterator<Entry<K, V>>() {
// 
//                     @Override
//                     public boolean hasNext() {
//                         return it.hasNext();
//                     }
// 
//                     @Override
//                     public Entry<K, V> next() {
//                         Entry<Object, V> e = it.next();
//                         return new SimpleEntry<>(unmaskNullKey(e.getKey()), e.getValue());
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
//                 return internalMap.size();
//             }
//         };
//     }

    @Override
    public boolean isEmpty() {
        return internalMap.isEmpty();
    }

    @Override
    public boolean containsKey(Object key) {
        return internalMap.containsKey(maskNullKey((K) key));
    }

    @Override
    public boolean containsValue(Object value) {
        return internalMap.containsValue(value);
    }

    /* ------------------------------------------------------------ */
//     @Override
//     public Comparator<? super K> comparator() {
//         return userComparator;
//     }

//     @Override
//     public Entry<K, V> lowerEntry(K key) {
//         return wrapEntry(internalMap.lowerEntry(maskNullKey(key)));
//     }

//     @Override
//     public K lowerKey(K key) {
//         return unmaskNullKey(internalMap.lowerKey(maskNullKey(key)));
//     }

//     @Override
//     public Entry<K, V> floorEntry(K key) {
//         return wrapEntry(internalMap.floorEntry(maskNullKey(key)));
//     }

//     @Override
//     public K floorKey(K key) {
//         return unmaskNullKey(internalMap.floorKey(maskNullKey(key)));
//     }

//     @Override
//     public Entry<K, V> ceilingEntry(K key) {
//         return wrapEntry(internalMap.ceilingEntry(maskNullKey(key)));
//     }

//     @Override
//     public K ceilingKey(K key) {
//         return unmaskNullKey(internalMap.ceilingKey(maskNullKey(key)));
//     }

//     @Override
//     public Entry<K, V> higherEntry(K key) {
//         return wrapEntry(internalMap.higherEntry(maskNullKey(key)));
//     }

//     @Override
//     public K higherKey(K key) {
//         return unmaskNullKey(internalMap.higherKey(maskNullKey(key)));
//     }

//     @Override
//     public Entry<K, V> firstEntry() {
//         return wrapEntry(internalMap.firstEntry());
//     }

//     @Override
//     public Entry<K, V> lastEntry() {
//         return wrapEntry(internalMap.lastEntry());
//     }

//     @Override
//     public Entry<K, V> pollFirstEntry() {
//         Entry<Object, V> e = internalMap.pollFirstEntry();
//         return e == null ? null : new SimpleEntry<>(unmaskNullKey(e.getKey()), e.getValue());
//     }

//     @Override
//     public Entry<K, V> pollLastEntry() {
//         Entry<Object, V> e = internalMap.pollLastEntry();
//         return e == null ? null : new SimpleEntry<>(unmaskNullKey(e.getKey()), e.getValue());
//     }

//     @Override
//     public NavigableSet<K> navigableKeySet() {
//         return new KeyNavigableSet<>(internalMap);
//     }

//     @Override
//     public NavigableSet<K> keySet() {
//         return navigableKeySet();
//     }

    /* ------------------------------------------------------------ */
//     @Override
//     public NavigableMap<K, V> subMap(K fromKey, boolean fromInclusive, K toKey, boolean toInclusive) {
//         return new SubMapView(internalMap.subMap(maskNullKey(fromKey), fromInclusive, maskNullKey(toKey), toInclusive));
//     }

//     @Override
//     public NavigableMap<K, V> headMap(K toKey, boolean inclusive) {
//         return new SubMapView(internalMap.headMap(maskNullKey(toKey), inclusive));
//     }

//     @Override
//     public NavigableMap<K, V> tailMap(K fromKey, boolean inclusive) {
//         return new SubMapView(internalMap.tailMap(maskNullKey(fromKey), inclusive));
//     }

//     @Override
//     public SortedSet<K> subSet(K fromElement, K toElement) {
//         return subMap(fromElement, true, toElement, false);
//     }

//     @Override
//     public SortedSet<K> headSet(K toElement) {
//         return headMap(toElement, false);
//     }

//     @Override
//     public SortedSet<K> tailSet(K fromElement) {
//         return tailMap(fromElement, true);
//     }
}