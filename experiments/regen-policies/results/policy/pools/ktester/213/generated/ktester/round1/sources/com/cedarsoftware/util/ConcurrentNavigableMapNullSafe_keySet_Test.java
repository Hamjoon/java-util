package com.cedarsoftware.util;

import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.concurrent.ConcurrentNavigableMap;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableMapNullSafe_keySet_Test {

    private ConcurrentNavigableMapNullSafe<String, Integer> map;

    /**
     * sentinel object used to represent a null key
     */
    private static final Object NULL_KEY = new Object();

    /**
     * the underlying map that stores the (possibly masked) keys
     */
    private final ConcurrentNavigableMap<Object, Object> internalMap;

    /**
     * comparator supplied by the user – may be {@code null}
     */
//     private final Comparator<? super K> userComparator;

    /**
     * A {@link NavigableSet} view of the map's keys that reflects changes made to the
     * underlying map (including removals via the iterator) but disallows any direct
     * mutating operations such as {@code add}, {@code pollFirst}, {@code clear}, etc.
     */
    private static final class ReadOnlyNavigableKeySet<K> extends AbstractSet<K> implements NavigableSet<K> {

        private final ConcurrentNavigableMapNullSafe<K, ?> parent;

        /**
         * delegate to the real key set of the internal map (contains masked keys)
         */
        private final NavigableSet<Object> delegate;

        ReadOnlyNavigableKeySet(ConcurrentNavigableMapNullSafe<K, ?> parent) {
            this.parent = parent;
            this.delegate = parent.internalMap.navigableKeySet();
        }

        /*-----------------------  Helper conversion  -----------------------*/
        private K unmask(Object o) {
            return parent.unmaskKey(o);
        }

        private Object mask(Object o) {
            return parent.maskKey(o);
        }

        /*-----------------------  Read‑only operations  -------------------*/
        @Override
        public int size() {
            return delegate.size();
        }

        @Override
        public boolean isEmpty() {
            return delegate.isEmpty();
        }

        @Override
        public boolean contains(Object o) {
            return delegate.contains(mask(o));
        }

        @Override
        public Iterator<K> iterator() {
            Iterator<Object> it = delegate.iterator();
            return new Iterator<K>() {

                @Override
                public boolean hasNext() {
                    return it.hasNext();
                }

                @Override
                public K next() {
                    return unmask(it.next());
                }

                @Override
                public void remove() {
                    it.remove();
                }
            };
        }

        @Override
        public Object[] toArray() {
            Object[] raw = delegate.toArray();
            for (int i = 0; i < raw.length; i++) raw[i] = unmask(raw[i]);
            return raw;
        }

        @Override
        @SuppressWarnings("unchecked")
        public <T> T[] toArray(T[] a) {
            Object[] raw = delegate.toArray();
            int sz = raw.length;
            if (a.length < sz)
                a = (T[]) java.lang.reflect.Array.newInstance(a.getClass().getComponentType(), sz);
            for (int i = 0; i < sz; i++) a[i] = (T) unmask(raw[i]);
            if (a.length > sz)
                a[sz] = null;
            return a;
        }

        @Override
        public boolean containsAll(Collection<?> c) {
            for (Object o : c) if (!contains(o))
                return false;
            return true;
        }

        /*-----------------------  Mutating operations – prohibited ----*/
        @Override
        public boolean add(K e) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean addAll(Collection<? extends K> c) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean remove(Object o) {
            // Removal via the set is allowed – it removes the entry from the map.
            return parent.remove((K) o) != null;
        }

        @Override
        public boolean removeAll(Collection<?> c) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean retainAll(Collection<?> c) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void clear() {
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

        /*-----------------------  NavigableSet specific methods ---------*/
        @Override
        public K lower(K e) {
            return unmask(delegate.lower(mask(e)));
        }

        @Override
        public K floor(K e) {
            return unmask(delegate.floor(mask(e)));
        }

        @Override
        public K ceiling(K e) {
            return unmask(delegate.ceiling(mask(e)));
        }

        @Override
        public K higher(K e) {
            return unmask(delegate.higher(mask(e)));
        }

        @Override
        public K first() {
            return unmask(delegate.first());
        }

        @Override
        public K last() {
            return unmask(delegate.last());
        }

        @Override
        public Comparator<? super K> comparator() {
            // The comparator exposed to callers must be the one supplied by the user,
            // not the internal comparator that knows about the NULL sentinel.
            return parent.userComparator;
        }

        @Override
        public NavigableSet<K> descendingSet() {
            return new ReadOnlyNavigableKeySet<>(parent) {

                @Override
                public Iterator<K> iterator() {
                    Iterator<Object> it = delegate.descendingIterator();
                    return new Iterator<K>() {

                        @Override
                        public boolean hasNext() {
                            return it.hasNext();
                        }

                        @Override
                        public K next() {
                            return unmask(it.next());
                        }

                        @Override
                        public void remove() {
                            it.remove();
                        }
                    };
                }

                @Override
                public NavigableSet<K> descendingSet() {
                    // The double‑descending view is the original ascending view.
                    return ReadOnlyNavigableKeySet.this;
                }

                @Override
                public Iterator<K> descendingIterator() {
                    return iterator();
                }
            };
        }

        @Override
        public Iterator<K> descendingIterator() {
            Iterator<Object> it = delegate.descendingIterator();
            return new Iterator<K>() {

                @Override
                public boolean hasNext() {
                    return it.hasNext();
                }

                @Override
                public K next() {
                    return unmask(it.next());
                }

                @Override
                public void remove() {
                    it.remove();
                }
            };
        }

        @Override
        public NavigableSet<K> subSet(K fromElement, boolean fromInclusive, K toElement, boolean toInclusive) {
            NavigableSet<Object> sub = delegate.subSet(mask(fromElement), fromInclusive, mask(toElement), toInclusive);
            return new ReadOnlyNavigableKeySet<>(parent) {

                @Override
                public Iterator<K> iterator() {
                    Iterator<Object> it = sub.iterator();
                    return new Iterator<K>() {

                        @Override
                        public boolean hasNext() {
                            return it.hasNext();
                        }

                        @Override
                        public K next() {
                            return unmask(it.next());
                        }

                        @Override
                        public void remove() {
                            it.remove();
                        }
                    };
                }

                @Override
                public int size() {
                    return sub.size();
                }

                @Override
                public boolean contains(Object o) {
                    return sub.contains(mask(o));
                }
            };
        }

        @Override
        public NavigableSet<K> headSet(K toElement, boolean inclusive) {
            return subSet(first(), true, toElement, inclusive);
        }

        @Override
        public NavigableSet<K> tailSet(K fromElement, boolean inclusive) {
            return subSet(fromElement, inclusive, last(), true);
        }

        @Override
        public SortedSet<K> subSet(K fromElement, K toElement) {
            return subSet(fromElement, true, toElement, false);
        }

        @Override
        public SortedSet<K> headSet(K toElement) {
            return headSet(toElement, false);
        }

        @Override
        public SortedSet<K> tailSet(K fromElement) {
            return tailSet(fromElement, true);
        }

        /*-----------------------  Equality & hashCode --------------------*/
        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof Set))
                return false;
            Set<?> that = (Set<?>) o;
            return this.size() == that.size() && this.containsAll(that);
        }

        @Override
        public int hashCode() {
            int h = 0;
            for (K k : this) h += (k == null ? 0 : k.hashCode());
            return h;
        }
    }

    /**
     * Wraps a user supplied comparator (or natural order) and makes sure that
     * the internal {@code NULL_KEY} sentinel is always considered greater than any
     * other key.
     */
    private static final class NullKeyComparator<T> implements Comparator<T> {

        private final Comparator<T> base;

        NullKeyComparator(Comparator<T> base) {
            this.base = base;
        }

        @Override
        public int compare(T o1, T o2) {
            boolean n1 = o1 == NULL_KEY;
            boolean n2 = o2 == NULL_KEY;
            if (n1 && n2)
                return 0;
            // null key is greatest
            if (n1)
                return 1;
            if (n2)
                return -1;
            return base.compare(o1, o2);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Fresh map for each test to guarantee isolation.
        map = new ConcurrentNavigableMapNullSafe<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the map in case a test leaves entries behind.
        map.clear();
    }

    private Object maskKey(Object key) {
        return key == null ? NULL_KEY : key;
    }

//     private Entry<K, V> mapEntry(Entry<Object, Object> e) {
//         if (e == null)
//             return null;
//         return new AbstractMap.SimpleEntry<>(unmaskKey(e.getKey()), (V) e.getValue());
//     }

    @Test
    void keySetIsEmptyWhenMapIsEmpty() {
        // GIVEN an empty map
        // WHEN we obtain its key set
        NavigableSet<String> keys = map.keySet();
        // THEN the set should be empty and have size 0
        assertNotNull(keys, "keySet() must never return null");
        assertTrue(keys.isEmpty(), "keySet of an empty map should be empty");
        assertEquals(0, keys.size());
    }

    @Test
    void keySetContainsAllInsertedKeysIncludingNull() {
        // GIVEN a map with several entries, one of which has a null key
        map.put("apple", 1);
        map.put("banana", 2);
        map.put(null, 99);
        map.put("cherry", 3);
        // WHEN we retrieve the key set
        NavigableSet<String> keys = map.keySet();
        // THEN it must contain exactly the inserted keys
        assertEquals(4, keys.size(), "keySet should contain four distinct keys");
        assertTrue(keys.contains("apple"));
        assertTrue(keys.contains("banana"));
        assertTrue(keys.contains("cherry"));
        assertTrue(keys.contains(null));
        // AND the natural ordering must place the null key last (ascending view)
        Iterator<String> iterator = keys.iterator();
        assertEquals("apple", iterator.next());
        assertEquals("banana", iterator.next());
        assertEquals("cherry", iterator.next());
        assertNull(iterator.next(), "In the ascending view null is considered the greatest key");
    }

    @Test
    void keySetIsLiveViewReflectingMapChanges() {
        // GIVEN a map with a few entries
        map.put("x", 10);
        map.put("y", 20);
        map.put(null, 30);
        NavigableSet<String> keys = map.keySet();
        // WHEN we add a new entry directly to the map
        map.put("z", 40);
        // THEN the key set must reflect the new key
        assertTrue(keys.contains("z"));
        assertEquals(4, keys.size());
        // WHEN we remove a key via the key set's iterator
        Iterator<String> it = keys.iterator();
        while (it.hasNext()) {
            String k = it.next();
            if ("y".equals(k)) {
                it.remove();
                break;
            }
        }
        // THEN the map must no longer contain that entry
        assertNull(map.get("y"));
        assertEquals(3, map.size());
        assertFalse(keys.contains("y"));
    }

    @Test
    void keySetSupportsStandardNavigableSetOperations() {
        // GIVEN a map populated with several keys (including null)
        map.put("a", 1);
        map.put("c", 3);
        map.put("b", 2);
        map.put(null, 0);
        NavigableSet<String> keys = map.keySet();
        // WHEN we query lower / higher relative to a specific key
        assertEquals("a", keys.lower("b"));
        assertEquals("c", keys.higher("b"));
        assertEquals("b", keys.ceiling("b"));
        assertEquals("b", keys.floor("b"));
        // WHEN we request the first and last keys
        assertEquals("a", keys.first(), "null is considered last, so first should be the smallest non‑null key");
        assertNull(keys.last(), "null key should be reported as the last element");
    }

    @Test
    void keySetNullHandlingOrdersNullLast() {
        // GIVEN a map with a null key and a regular key
        map.put(null, 1);
        map.put("zebra", 2);
        NavigableSet<String> keys = map.keySet();
        // THEN the set size is 2 and null is the last element in ascending order
        assertEquals(2, keys.size());
        assertTrue(keys.contains(null));
        assertTrue(keys.contains("zebra"));
        assertEquals("zebra", keys.first(), "With null considered greatest, the first element should be the non‑null key");
        assertNull(keys.last(), "Null should appear as the last element");
    }

    @Test
    void keySetWithCustomComparatorRespectsOrder() {
        // GIVEN a map constructed with a reverse‑order comparator
        Comparator<String> reverse = Comparator.reverseOrder();
        ConcurrentNavigableMapNullSafe<String, Integer> reverseMap = new ConcurrentNavigableMapNullSafe<>(reverse);
        reverseMap.put("a", 1);
        reverseMap.put("b", 2);
        reverseMap.put("c", 3);
        NavigableSet<String> keys = reverseMap.keySet();
        // THEN the keys are ordered according to the comparator (c, b, a)
        List<String> expected = Arrays.asList("c", "b", "a");
        assertEquals(expected, new ArrayList<>(keys), "The NavigableSet must follow the supplied reverse comparator");
        assertEquals("c", keys.first());
        assertEquals("a", keys.last());
    }

    @Test
    void keySetLiveViewAfterMapMutation() {
        // GIVEN a map with a single entry and its keySet view
        map.put("alpha", 1);
        NavigableSet<String> keys = map.keySet();
        // THEN initially the set contains only "alpha"
        assertEquals(1, keys.size());
        assertTrue(keys.contains("alpha"));
        // WHEN a new entry is added to the map
        map.put("beta", 2);
        // THEN the set reflects the addition
        assertEquals(2, keys.size());
        assertTrue(keys.contains("beta"));
        // WHEN the original entry is removed from the map
        map.remove("alpha");
        // THEN the set no longer contains "alpha"
        assertEquals(1, keys.size());
        assertFalse(keys.contains("alpha"));
        assertTrue(keys.contains("beta"));
    }

    @Test
    void keySetIteratorRemoveReflectsMap() {
        // GIVEN a map with three entries
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);
        NavigableSet<String> keys = map.keySet();
        // WHEN we iterate and remove "two" via the iterator
        Iterator<String> it = keys.iterator();
        while (it.hasNext()) {
            String k = it.next();
            if ("two".equals(k)) {
                it.remove();
                break;
            }
        }
        // THEN the underlying map no longer contains the entry
        assertEquals(2, map.size());
        assertNull(map.get("two"));
        assertFalse(keys.contains("two"));
    }

    @Test
    void keySetReturnedSetIsReadOnlyForAddOperations() {
        NavigableSet<String> keys = map.keySet();
        // Adding a single element must throw UnsupportedOperationException
        assertThrows(UnsupportedOperationException.class, () -> keys.add("newKey"));
        // Adding a collection must also throw
        assertThrows(UnsupportedOperationException.class, () -> keys.addAll(Collections.singleton("anotherKey")));
    }

    @Test
    void keySetReturnedSetDoesNotSupportPollOperations() {
        NavigableSet<String> keys = map.keySet();
        // pollFirst and pollLast are mutating; they must throw
        assertThrows(UnsupportedOperationException.class, keys::pollFirst);
        assertThrows(UnsupportedOperationException.class, keys::pollLast);
    }

    @Test
    void keySetUnsupportedBulkOperations() {
        NavigableSet<String> keys = map.keySet();
        // clear()
        assertThrows(UnsupportedOperationException.class, keys::clear);
        // retainAll(...)
        assertThrows(UnsupportedOperationException.class, () -> keys.retainAll(Collections.singleton("any")));
        // removeAll(...)
        assertThrows(UnsupportedOperationException.class, () -> keys.removeAll(Collections.singleton("any")));
    }

//     @SuppressWarnings("unchecked")
//     private K unmaskKey(Object key) {
//         return key == NULL_KEY ? null : (K) key;
//     }

//     @Override
//     public V put(K key, V value) {
//         return (V) internalMap.put(maskKey(key), value);
//     }

//     @Override
//     public V get(Object key) {
//         return (V) internalMap.get(maskKey(key));
//     }

//     @Override
//     public V remove(Object key) {
//         return (V) internalMap.remove(maskKey(key));
//     }

    @Override
    public int size() {
        return internalMap.size();
    }

    @Override
    public void clear() {
        internalMap.clear();
    }

    @Override
    public boolean containsKey(Object key) {
        return internalMap.containsKey(maskKey(key));
    }

    @Override
    public boolean containsValue(Object value) {
        return internalMap.containsValue(value);
    }

    @Override
    public boolean isEmpty() {
        return internalMap.isEmpty();
    }

//     @Override
//     public void putAll(Map<? extends K, ? extends V> m) {
//         for (Entry<? extends K, ? extends V> e : m.entrySet()) {
//             put(e.getKey(), e.getValue());
//         }
//     }

//     @Override
//     public K lowerKey(K key) {
//         return unmaskKey(internalMap.lowerKey(maskKey(key)));
//     }

//     @Override
//     public K floorKey(K key) {
//         return unmaskKey(internalMap.floorKey(maskKey(key)));
//     }

//     @Override
//     public K ceilingKey(K key) {
//         return unmaskKey(internalMap.ceilingKey(maskKey(key)));
//     }

//     @Override
//     public K higherKey(K key) {
//         return unmaskKey(internalMap.higherKey(maskKey(key)));
//     }

//     @Override
//     public Entry<K, V> lowerEntry(K key) {
//         return mapEntry(internalMap.lowerEntry(maskKey(key)));
//     }

//     @Override
//     public Entry<K, V> floorEntry(K key) {
//         return mapEntry(internalMap.floorEntry(maskKey(key)));
//     }

//     @Override
//     public Entry<K, V> ceilingEntry(K key) {
//         return mapEntry(internalMap.ceilingEntry(maskKey(key)));
//     }

//     @Override
//     public Entry<K, V> higherEntry(K key) {
//         return mapEntry(internalMap.higherEntry(maskKey(key)));
//     }

//     @Override
//     public K firstKey() {
//         return unmaskKey(internalMap.firstKey());
//     }

//     @Override
//     public K lastKey() {
//         return unmaskKey(internalMap.lastKey());
//     }

//     @Override
//     public NavigableSet<K> navigableKeySet() {
//         return new ReadOnlyNavigableKeySet<>(this);
//     }

    /**
     * The {@code Set} view required by {@link Map}.  It simply delegates to the
     * {@link #navigableKeySet()} implementation.
     */
//     @Override
//     public Set<K> keySet() {
//         return navigableKeySet();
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
//     public NavigableMap<K, V> descendingMap() {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public NavigableSet<K> descendingKeySet() {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public NavigableMap<K, V> subMap(K fromKey, boolean fromInclusive, K toKey, boolean toInclusive) {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public NavigableMap<K, V> headMap(K toKey, boolean inclusive) {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public NavigableMap<K, V> tailMap(K fromKey, boolean inclusive) {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public SortedMap<K, V> subMap(K fromKey, K toKey) {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public SortedMap<K, V> headMap(K toKey) {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public SortedMap<K, V> tailMap(K fromKey) {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public Collection<V> values() {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public V putIfAbsent(K key, V value) {
//         return (V) internalMap.putIfAbsent(maskKey(key), value);
//     }

    @Override
    public boolean remove(Object key, Object value) {
        return internalMap.remove(maskKey(key), value);
    }

//     @Override
//     public boolean replace(K key, V oldValue, V newValue) {
//         return internalMap.replace(maskKey(key), oldValue, newValue);
//     }

//     @Override
//     public V replace(K key, V value) {
//         return (V) internalMap.replace(maskKey(key), value);
//     }

//     @Override
//     public V getOrDefault(Object key, V defaultValue) {
//         return (V) internalMap.getOrDefault(maskKey(key), defaultValue);
//     }

//     @Override
//     public void forEach(BiConsumer<? super K, ? super V> action) {
//         internalMap.forEach((k, v) -> action.accept(unmaskKey(k), (V) v));
//     }

//     @Override
//     public void replaceAll(BiFunction<? super K, ? super V, ? extends V> function) {
//         internalMap.replaceAll((k, v) -> function.apply(unmaskKey(k), (V) v));
//     }

//     @Override
//     public V computeIfAbsent(K key, Function<? super K, ? extends V> mappingFunction) {
//         return (V) internalMap.computeIfAbsent(maskKey(key), k -> mappingFunction.apply(unmaskKey(k)));
//     }

    @Override
    public V computeIfPresent(K key, BiFunction<? super K, ? super V, ? extends V> remappingFunction) {
        return (V) internalMap.computeIfPresent(maskKey(key), (k, v) -> remappingFunction.apply(unmaskKey(k), (V) v));
    }

    @Override
    public V compute(K key, BiFunction<? super K, ? super V, ? extends V> remappingFunction) {
        return (V) internalMap.compute(maskKey(key), (k, v) -> remappingFunction.apply(unmaskKey(k), (V) v));
    }

    @Override
    public V merge(K key, V value, BiFunction<? super V, ? super V, ? extends V> remappingFunction) {
        return (V) internalMap.merge(maskKey(key), value, remappingFunction);
    }
}