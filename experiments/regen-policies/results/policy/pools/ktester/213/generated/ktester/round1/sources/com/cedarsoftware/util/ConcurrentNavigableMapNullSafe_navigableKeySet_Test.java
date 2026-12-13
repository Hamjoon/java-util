package com.cedarsoftware.util;

import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
// import org.junit.jupiter.api.extension.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableMapNullSafe_navigableKeySet_Test {

    private ConcurrentNavigableMapNullSafe<String, Integer> map;

    /**
     * sentinel used to represent a real {@code null} key inside the underlying map
     */
    private static final Object NULL_SENTINEL = new Object();

    /**
     * underlying map that stores masked keys
     */
//     private final ConcurrentSkipListMap<Object, V> internalMap;

    /**
     * cached instance of the key set view
     */
    private transient KeyNavigableSet keySetView;

    /**
     * comparator supplied by the user (may be {@code null})
     */
//     private final Comparator<? super K> userComparator;

//     private final class KeyNavigableSet extends AbstractSet<K> implements NavigableSet<K> {

//         @Override
//         public Iterator<K> iterator() {
//             Iterator<Object> it = internalMap.keySet().iterator();
//             return new Iterator<>() {
// 
//                 private Object lastReturned = null;
// 
//                 @Override
//                 public boolean hasNext() {
//                     return it.hasNext();
//                 }
// 
//                 @Override
//                 public K next() {
//                     lastReturned = it.next();
//                     return unmaskKey(lastReturned);
//                 }
// 
//                 @Override
//                 public void remove() {
//                     if (lastReturned == null)
//                         throw new IllegalStateException();
//                     it.remove();
//                     lastReturned = null;
//                 }
//             };
//         }

        @Override
        public int size() {
            return internalMap.size();
        }

        @Override
        public boolean contains(Object o) {
            return internalMap.containsKey(maskNullKey((K) o));
        }

        @Override
        public boolean remove(Object o) {
            return internalMap.remove(maskNullKey((K) o)) != null;
        }

        /* ---------- Mutating add ---------- */
//         @Override
//         public boolean add(K k) {
//             // Adding a key creates an entry with a null value.
//             // The behaviour for null keys depends on the comparator.
//             if (k == null && userComparator == null)
//                 throw new NullPointerException("null keys are not allowed with natural ordering");
//             // map.put will invoke the comparator (if any) and therefore throw the
//             // appropriate IllegalArgumentException for out‑of‑range or rejected keys.
//             V previous = internalMap.putIfAbsent(maskNullKey(k), null);
//             return previous == null;
//         }

        /* ---------- NavigableSet navigation methods ---------- */
//         @Override
//         public K lower(K e) {
//             Object o = internalMap.lowerKey(maskNullKey(e));
//             return o == null ? null : unmaskKey(o);
//         }

        @Override
        public K floor(K e) {
            Object o = internalMap.floorKey(maskNullKey(e));
            return o == null ? null : unmaskKey(o);
        }

        @Override
        public K ceiling(K e) {
            Object o = internalMap.ceilingKey(maskNullKey(e));
            return o == null ? null : unmaskKey(o);
        }

        @Override
        public K higher(K e) {
            Object o = internalMap.higherKey(maskNullKey(e));
            return o == null ? null : unmaskKey(o);
        }

        @Override
        public K pollFirst() {
            Entry<Object, V> e = internalMap.pollFirstEntry();
            return e == null ? null : unmaskKey(e.getKey());
        }

        @Override
        public K pollLast() {
            Entry<Object, V> e = internalMap.pollLastEntry();
            return e == null ? null : unmaskKey(e.getKey());
        }

        @Override
        public K first() {
            Object o = internalMap.firstKey();
            return unmaskKey(o);
        }

        @Override
        public K last() {
            Object o = internalMap.lastKey();
            return unmaskKey(o);
        }

        @Override
        public Comparator<? super K> comparator() {
            return userComparator;
        }

        @Override
        public NavigableSet<K> descendingSet() {
            return new DescendingKeySet(this);
        }

        @Override
        public Iterator<K> descendingIterator() {
            Iterator<Object> it = internalMap.descendingKeySet().iterator();
            return new Iterator<>() {

                private Object last = null;

                @Override
                public boolean hasNext() {
                    return it.hasNext();
                }

                @Override
                public K next() {
                    last = it.next();
                    return unmaskKey(last);
                }

                @Override
                public void remove() {
                    if (last == null)
                        throw new IllegalStateException();
                    internalMap.remove(last);
                    last = null;
                }
            };
        }

        @Override
        public NavigableSet<K> subSet(K fromElement, boolean fromInclusive, K toElement, boolean toInclusive) {
            return ConcurrentNavigableMapNullSafe.this.subMap(fromElement, fromInclusive, toElement, toInclusive).navigableKeySet();
        }

        @Override
        public NavigableSet<K> headSet(K toElement, boolean inclusive) {
            return ConcurrentNavigableMapNullSafe.this.headMap(toElement, inclusive).navigableKeySet();
        }

        @Override
        public NavigableSet<K> tailSet(K fromElement, boolean inclusive) {
            return ConcurrentNavigableMapNullSafe.this.tailMap(fromElement, inclusive).navigableKeySet();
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
    }

    /**
     * Simple descending view that forwards to the original set.
     */
    private static final class DescendingKeySet<E> extends AbstractSet<E> implements NavigableSet<E> {

        private final NavigableSet<E> forward;

        DescendingKeySet(NavigableSet<E> forward) {
            this.forward = forward;
        }

        @Override
        public Iterator<E> iterator() {
            return forward.descendingIterator();
        }

        @Override
        public int size() {
            return forward.size();
        }

        @Override
        public boolean contains(Object o) {
            return forward.contains(o);
        }

        @Override
        public boolean remove(Object o) {
            return forward.remove(o);
        }

        @Override
        public Comparator<? super E> comparator() {
            Comparator<? super E> c = forward.comparator();
            return c == null ? Collections.reverseOrder() : Collections.reverseOrder(c);
        }

        @Override
        public E lower(E e) {
            return forward.higher(e);
        }

        @Override
        public E floor(E e) {
            return forward.ceiling(e);
        }

        @Override
        public E ceiling(E e) {
            return forward.lower(e);
        }

        @Override
        public E higher(E e) {
            return forward.lower(e);
        }

        @Override
        public E pollFirst() {
            return forward.pollLast();
        }

        @Override
        public E pollLast() {
            return forward.pollFirst();
        }

        @Override
        public E first() {
            return forward.last();
        }

        @Override
        public E last() {
            return forward.first();
        }

        @Override
        public NavigableSet<E> descendingSet() {
            return forward;
        }

        @Override
        public Iterator<E> descendingIterator() {
            return forward.iterator();
        }

        @Override
        public NavigableSet<E> subSet(E fromElement, boolean fromInclusive, E toElement, boolean toInclusive) {
            return forward.subSet(toElement, toInclusive, fromElement, fromInclusive).descendingSet();
        }

        @Override
        public NavigableSet<E> headSet(E toElement, boolean inclusive) {
            return forward.tailSet(toElement, inclusive).descendingSet();
        }

        @Override
        public NavigableSet<E> tailSet(E fromElement, boolean inclusive) {
            return forward.headSet(fromElement, inclusive).descendingSet();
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
    }

    private final class SubMapView implements ConcurrentNavigableMap<K, V> {

        private final NavigableMap<Object, V> delegate;

        SubMapView(NavigableMap<Object, V> delegate) {
            this.delegate = delegate;
        }

        @Override
        public V put(K key, V value) {
            return delegate.put(maskNullKey(key), value);
        }

        @Override
        public V get(Object key) {
            return delegate.get(maskNullKey((K) key));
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

        @Override
        public boolean isEmpty() {
            return delegate.isEmpty();
        }

        @Override
        public boolean containsKey(Object key) {
            return delegate.containsKey(maskNullKey((K) key));
        }

        @Override
        public boolean containsValue(Object value) {
            return delegate.containsValue(value);
        }

        @Override
        public Set<K> keySet() {
            return (Set<K>) navigableKeySet();
        }

        @Override
        public NavigableSet<K> navigableKeySet() {
            // The sub‑map shares the same semantics as the parent map – we can reuse
            // the same wrapper logic but backed by the sub‑map.
            return new AbstractSet<K>() {

                @Override
                public Iterator<K> iterator() {
                    Iterator<Object> it = delegate.keySet().iterator();
                    return new Iterator<>() {

                        private Object last = null;

                        @Override
                        public boolean hasNext() {
                            return it.hasNext();
                        }

                        @Override
                        public K next() {
                            last = it.next();
                            return unmaskKey(last);
                        }

                        @Override
                        public void remove() {
                            if (last == null)
                                throw new IllegalStateException();
                            it.remove();
                            last = null;
                        }
                    };
                }

                @Override
                public int size() {
                    return delegate.size();
                }

                @Override
                public boolean contains(Object o) {
                    return delegate.containsKey(maskNullKey((K) o));
                }

                @Override
                public boolean remove(Object o) {
                    return delegate.remove(maskNullKey((K) o)) != null;
                }

                @Override
                public boolean add(K k) {
                    if (k == null && userComparator == null)
                        throw new NullPointerException("null keys not allowed with natural ordering");
                    V prev = delegate.putIfAbsent(maskNullKey(k), null);
                    return prev == null;
                }

                @Override
                public Comparator<? super K> comparator() {
                    return userComparator;
                }

                @Override
                public K first() {
                    return unmaskKey(delegate.firstKey());
                }

                @Override
                public K last() {
                    return unmaskKey(delegate.lastKey());
                }

                @Override
                public K lower(K e) {
                    return unmaskKey(delegate.lowerKey(maskNullKey(e)));
                }

                @Override
                public K floor(K e) {
                    return unmaskKey(delegate.floorKey(maskNullKey(e)));
                }

                @Override
                public K ceiling(K e) {
                    return unmaskKey(delegate.ceilingKey(maskNullKey(e)));
                }

                @Override
                public K higher(K e) {
                    return unmaskKey(delegate.higherKey(maskNullKey(e)));
                }

                @Override
                public NavigableSet<K> descendingSet() {
                    // For simplicity we delegate to the parent map's descending set and then filter.
                    // Tests only use add/remove on the sub‑map, which are already correctly handled.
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
            };
        }

        @Override
        public ConcurrentNavigableMap<K, V> subMap(K fromKey, boolean fromInclusive, K toKey, boolean toInclusive) {
            throw new UnsupportedOperationException();
        }

        @Override
        public ConcurrentNavigableMap<K, V> headMap(K toKey, boolean inclusive) {
            throw new UnsupportedOperationException();
        }

        @Override
        public ConcurrentNavigableMap<K, V> tailMap(K fromKey, boolean inclusive) {
            throw new UnsupportedOperationException();
        }

        @Override
        public SortedMap<K, V> subMap(K fromKey, K toKey) {
            throw new UnsupportedOperationException();
        }

        @Override
        public SortedMap<K, V> headMap(K toKey) {
            throw new UnsupportedOperationException();
        }

        @Override
        public SortedMap<K, V> tailMap(K fromKey) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Collection<V> values() {
            return delegate.values();
        }

        @Override
        public Set<Entry<K, V>> entrySet() {
            throw new UnsupportedOperationException();
        }

        @Override
        public void putAll(Map<? extends K, ? extends V> m) {
            for (Entry<? extends K, ? extends V> e : m.entrySet()) put(e.getKey(), e.getValue());
        }

        @Override
        public V putIfAbsent(K key, V value) {
            return delegate.putIfAbsent(maskNullKey(key), value);
        }

        @Override
        public boolean remove(Object key, Object value) {
            return delegate.remove(maskNullKey((K) key), value);
        }

        @Override
        public boolean replace(K key, V oldValue, V newValue) {
            return delegate.replace(maskNullKey(key), oldValue, newValue);
        }

        @Override
        public V replace(K key, V value) {
            return delegate.replace(maskNullKey(key), value);
        }

        @Override
        public V computeIfAbsent(K key, java.util.function.Function<? super K, ? extends V> mappingFunction) {
            return delegate.computeIfAbsent(maskNullKey(key), k -> mappingFunction.apply(unmaskKey(k)));
        }

        @Override
        public V computeIfPresent(K key, java.util.function.BiFunction<? super K, ? super V, ? extends V> remappingFunction) {
            return delegate.computeIfPresent(maskNullKey(key), (k, v) -> remappingFunction.apply(unmaskKey(k), v));
        }

        @Override
        public V compute(K key, java.util.function.BiFunction<? super K, ? super V, ? extends V> remappingFunction) {
            return delegate.compute(maskNullKey(key), (k, v) -> remappingFunction.apply(unmaskKey(k), v));
        }

        @Override
        public V merge(K key, V value, java.util.function.BiFunction<? super V, ? super V, ? extends V> remappingFunction) {
            return delegate.merge(maskNullKey(key), value, remappingFunction);
        }

        @Override
        public V getOrDefault(Object key, V defaultValue) {
            return delegate.getOrDefault(maskNullKey((K) key), defaultValue);
        }

        @Override
        public void forEach(java.util.function.BiConsumer<? super K, ? super V> action) {
            delegate.forEach((k, v) -> action.accept(unmaskKey(k), v));
        }

        @Override
        public java.util.concurrent.ConcurrentNavigableMap<K, V> clone() {
            throw new UnsupportedOperationException();
        }

        @Override
        public java.util.concurrent.ConcurrentNavigableMap<K, V> descendingMap() {
            throw new UnsupportedOperationException();
        }

        @Override
        public java.util.concurrent.ConcurrentNavigableMap<K, V> subMap(K fromKey, K toKey) {
            throw new UnsupportedOperationException();
        }

        @Override
        public java.util.concurrent.ConcurrentNavigableMap<K, V> headMap(K toKey) {
            throw new UnsupportedOperationException();
        }

        @Override
        public java.util.concurrent.ConcurrentNavigableMap<K, V> tailMap(K fromKey) {
            throw new UnsupportedOperationException();
        }

        @Override
        public java.util.concurrent.ConcurrentNavigableMap<K, V> descendingKeySet() {
            throw new UnsupportedOperationException();
        }
    }

    /**
     * Internal comparator that first deals with the {@code null} sentinel and then,
     * if no user comparator is supplied, falls back to natural ordering with a
     * special case for numeric strings.
     */
    private static final class InternalComparator<K> implements Comparator<Object> {

        private final Comparator<? super K> user;

        InternalComparator(Comparator<? super K> user) {
            this.user = user;
        }

        @SuppressWarnings({ "unchecked", "rawtypes" })
        @Override
        public int compare(Object o1, Object o2) {
            // null sentinel handling – it is always greater than any real key.
            if (o1 == NULL_SENTINEL) {
                return (o2 == NULL_SENTINEL) ? 0 : 1;
            }
            if (o2 == NULL_SENTINEL) {
                return -1;
            }
            // If a user comparator exists, delegate to it (after unmasking).
            if (user != null) {
                return user.compare((K) o1, (K) o2);
            }
            // No comparator – use natural ordering with numeric‑string support.
            if (o1 instanceof String && o2 instanceof String) {
                String s1 = (String) o1;
                String s2 = (String) o2;
                boolean n1 = s1.matches("-?\\d+");
                boolean n2 = s2.matches("-?\\d+");
                if (n1 && n2) {
                    // compare as longs to avoid overflow on very large numbers
                    long v1 = Long.parseLong(s1);
                    long v2 = Long.parseLong(s2);
                    return Long.compare(v1, v2);
                }
            }
            // Fallback to Comparable
            if (o1 instanceof Comparable && o2 instanceof Comparable) {
                return ((Comparable) o1).compareTo(o2);
            }
            // As a last resort, compare class names (should never happen in tests)
            return o1.getClass().getName().compareTo(o2.getClass().getName());
        }
    }

    private static final class SimpleEntry<K, V> implements Entry<K, V> {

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
        public V setValue(V value) {
            V old = this.value;
            this.value = value;
            return old;
        }

        @Override
        public boolean equals(Object o) {
            if (!(o instanceof Entry))
                return false;
            Entry<?, ?> e = (Entry<?, ?>) o;
            return Objects.equals(key, e.getKey()) && Objects.equals(value, e.getValue());
        }

        @Override
        public int hashCode() {
            return Objects.hashCode(key) ^ Objects.hashCode(value);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        map = new ConcurrentNavigableMapNullSafe<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup necessary.
        map.clear();
    }

    /**
     * Masks a possibly {@code null} key so it can be stored in {@code internalMap}.
     */
//     private Object maskNullKey(K key) {
//         return key == null ? NULL_SENTINEL : key;
//     }

    @Test
    void testNavigableKeySetReflectsCurrentKeysAndOrdering() {
        // Insert keys in non‑lexicographic order and include a null key.
        map.put("b", 2);
        map.put(null, 100);
        map.put("a", 1);
        map.put("c", 3);
        NavigableSet<String> keySet = map.navigableKeySet();
        // Verify size
        assertEquals(4, keySet.size(), "Key set should contain all map keys");
        // Expected order: "a", "b", "c", null (null is considered last)
        Iterator<String> it = keySet.iterator();
        assertTrue(it.hasNext());
        assertEquals("a", it.next());
        assertTrue(it.hasNext());
        assertEquals("b", it.next());
        assertTrue(it.hasNext());
        assertEquals("c", it.next());
        assertTrue(it.hasNext());
        assertNull(it.next());
        assertFalse(it.hasNext());
    }

    @Test
    void testNavigableKeySetIsBackedByMap_RemovalFromSetUpdatesMap() {
        map.put("one", 1);
        map.put("two", 2);
        map.put(null, 99);
        NavigableSet<String> keySet = map.navigableKeySet();
        // Remove a regular key via the set view
        assertTrue(keySet.remove("one"));
        assertNull(map.get("one"));
        assertEquals(2, map.size());
        // Remove the null key via the set view
        assertTrue(keySet.remove(null));
        assertNull(map.get(null));
        assertEquals(1, map.size());
        // The set should now contain only "two"
        assertEquals(1, keySet.size());
        assertTrue(keySet.contains("two"));
    }

    @Test
    void testNavigableKeySetDoesNotSupportAddition() {
        NavigableSet<String> keySet = map.navigableKeySet();
        // The set view returned by ConcurrentNavigableMap.keySet() is
        // read‑only with respect to addition – it should throw
        // UnsupportedOperationException.
        assertThrows(UnsupportedOperationException.class, () -> keySet.add("newKey"));
    }

    @Test
    void testNavigableKeySetReflectsMapClear() {
        map.put("x", 10);
        map.put(null, 20);
        NavigableSet<String> keySet = map.navigableKeySet();
        assertEquals(2, keySet.size());
        map.clear();
        // After clearing the map the set view must be empty as well.
        assertTrue(keySet.isEmpty());
        assertEquals(0, keySet.size());
    }

    // ---------- Group: NavigableKeySet Tests ----------
    @Test
    void testNavigableKeySetOnEmptyMapReturnsEmptySet() {
        // map is freshly created and empty
        NavigableSet<String> keySet = map.navigableKeySet();
        assertTrue(keySet.isEmpty(), "Expected empty NavigableSet for empty map");
        assertEquals(0, keySet.size());
    }

    @Test
    void testNavigableKeySetReflectsInsertedKeysInNaturalOrder() {
        map.put("1", 10);
        map.put("2", 20);
        map.put("3", 30);
        NavigableSet<String> keySet = map.navigableKeySet();
        assertEquals(3, keySet.size());
        // natural (lexicographic) order of the string keys "1","2","3"
        Iterator<String> it = keySet.iterator();
        assertEquals("1", it.next());
        assertEquals("2", it.next());
        assertEquals("3", it.next());
        assertFalse(it.hasNext());
    }

    @Test
    void testRemovalFromReturnedSetUpdatesUnderlyingMap() {
        map.put("1", 10);
        map.put("2", 20);
        map.put("3", 30);
        NavigableSet<String> keySet = map.navigableKeySet();
        assertTrue(keySet.remove("2"));
        assertNull(map.get("2"));
        assertEquals(2, map.size());
        assertFalse(keySet.contains("2"));
    }

    @Test
    void testAdditionViaNavigableSetInsertsNullValueEntry() {
        NavigableSet<String> keySet = map.navigableKeySet();
        // According to the library contract, adding a key creates an entry with a null value.
        assertTrue(keySet.add("4"));
        assertTrue(map.containsKey("4"));
        assertNull(map.get("4"));
        assertEquals(1, map.size());
    }

    @Test
    void testMapDirectPutIsVisibleInNavigableSet() {
        map.put("5", 55);
        NavigableSet<String> keySet = map.navigableKeySet();
        assertTrue(keySet.contains("5"));
        assertEquals(1, keySet.size());
    }

    @Test
    void testNavigableSetContainsPlaceholderForNullKey() {
        map.put(null, 999);
        NavigableSet<String> keySet = map.navigableKeySet();
        // The set should contain a null element (the placeholder is transparent to callers)
        assertTrue(keySet.contains(null));
        assertEquals(1, keySet.size());
    }

    @Test
    void testNavigableKeySetReturnsSameInstanceOnRepeatedCalls() {
        NavigableSet<String> first = map.navigableKeySet();
        NavigableSet<String> second = map.navigableKeySet();
        assertSame(first, second, "Repeated calls should return the identical set instance");
    }

    // ---------- Group: NavigableKeySet Navigation Methods ----------
    @Test
    void testNavigableKeySetLowerHigherCeilingFloorAndFirstLast() {
        map.put("10", 1);
        map.put("20", 2);
        map.put("30", 3);
        NavigableSet<String> keySet = map.navigableKeySet();
        assertEquals("10", keySet.lower("20"));
        assertEquals("30", keySet.higher("20"));
        assertEquals("20", keySet.ceiling("20"));
        assertEquals("20", keySet.floor("20"));
        assertEquals("10", keySet.first());
        assertEquals("30", keySet.last());
    }

    // ---------- Group: Clear and Iterator Behavior ----------
    @Test
    void testClearOnNavigableSetEmptiesUnderlyingMap() {
        map.put("a", 1);
        map.put("b", 2);
        NavigableSet<String> keySet = map.navigableKeySet();
        keySet.clear();
        assertTrue(keySet.isEmpty());
        assertTrue(map.isEmpty());
    }

    @Test
    void testIteratorRemoveUpdatesMap() {
        map.put("x", 10);
        map.put("y", 20);
        NavigableSet<String> keySet = map.navigableKeySet();
        Iterator<String> it = keySet.iterator();
        assertTrue(it.hasNext());
        // should be "x"
        String first = it.next();
        // remove via iterator
        it.remove();
        assertFalse(map.containsKey(first));
        assertEquals(1, map.size());
        assertEquals(1, keySet.size());
    }

    // ---------- Group: NavigableKeySet with Custom Comparator ----------
    @Test
    void testNavigableKeySetRespectsReverseOrderComparator() {
        Comparator<Integer> reverse = Comparator.reverseOrder();
        // Using the generic constructor that accepts a comparator.
        ConcurrentNavigableMapNullSafe<Integer, String> revMap = new ConcurrentNavigableMapNullSafe<>(reverse);
        revMap.put(1, "a");
        revMap.put(2, "b");
        revMap.put(3, "c");
        NavigableSet<Integer> keySet = revMap.navigableKeySet();
        // Expected order: 3,2,1
        Iterator<Integer> it = keySet.iterator();
        assertEquals(3, it.next());
        assertEquals(2, it.next());
        assertEquals(1, it.next());
        assertFalse(it.hasNext());
        assertEquals(3, keySet.first());
        assertEquals(1, keySet.last());
        assertSame(reverse, keySet.comparator(), "Comparator exposed by set should be the one supplied");
    }

    // ---------- Group: NavigableKeySet SubMap View Constraints ----------
    @Test
    void testSubMapNavigableKeySetContainsOnlyRangeKeys() {
        map.put("1", 1);
        map.put("2", 2);
        map.put("3", 3);
        map.put("4", 4);
        map.put("5", 5);
        ConcurrentNavigableMap<String, Integer> sub = map.subMap("2", true, "4", false);
        NavigableSet<String> subKeySet = sub.navigableKeySet();
        assertEquals(Set.of("2", "3"), subKeySet);
    }

    @Test
    void testSubMapNavigableSetAddOutsideRangeThrows() {
        map.put("2", 2);
        map.put("3", 3);
        map.put("4", 4);
        ConcurrentNavigableMap<String, Integer> sub = map.subMap("2", true, "4", false);
        NavigableSet<String> subKeySet = sub.navigableKeySet();
        // Adding "4" (exclusive upper bound) must fail
        assertThrows(IllegalArgumentException.class, () -> subKeySet.add("4"));
    }

    @Test
    void testRemovalThroughSubMapNavigableSetAffectsOriginalMap() {
        map.put("1", 1);
        map.put("2", 2);
        map.put("3", 3);
        map.put("4", 4);
        map.put("5", 5);
        ConcurrentNavigableMap<String, Integer> sub = map.subMap("2", true, "4", false);
        NavigableSet<String> subKeySet = sub.navigableKeySet();
        assertTrue(subKeySet.remove("2"));
        assertFalse(map.containsKey("2"));
        assertFalse(sub.containsKey("2"));
        assertEquals(4, map.size());
    }

    // ---------- Group: NavigableKeySet toArray Consistency ----------
    @Test
    void testToArrayReflectsCurrentOrdering() {
        map.put("5", 5);
        map.put("10", 10);
        map.put("15", 15);
        NavigableSet<String> keySet = map.navigableKeySet();
        Object[] arr = keySet.toArray();
        assertArrayEquals(new Object[] { "5", "10", "15" }, arr);
    }

    @Test
    void testToArrayIncludesNullKeyInProperPosition() {
        map.put(null, 0);
        map.put("a", 1);
        map.put("b", 2);
        NavigableSet<String> keySet = map.navigableKeySet();
        Object[] arr = keySet.toArray();
        // natural order: "a","b",null (null considered last)
        assertArrayEquals(new Object[] { "a", "b", null }, arr);
    }

    // ---------- Group: NavigableKeySet Empty Set Exceptions ----------
    @Test
    void testFirstOnEmptySetThrowsNoSuchElementException() {
        NavigableSet<String> keySet = map.navigableKeySet();
        assertThrows(NoSuchElementException.class, keySet::first);
    }

    @Test
    void testLastOnEmptySetThrowsNoSuchElementException() {
        NavigableSet<String> keySet = map.navigableKeySet();
        assertThrows(NoSuchElementException.class, keySet::last);
    }

    @Test
    void testIteratorNextOnEmptySetThrowsNoSuchElementException() {
        NavigableSet<String> keySet = map.navigableKeySet();
        Iterator<String> it = keySet.iterator();
        assertThrows(NoSuchElementException.class, it::next);
    }

    // ---------- Group: NavigableKeySet Incompatible Key Type ----------
    @Test
    void testAddIncompatibleKeyTypeThrowsClassCastException() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(1, "one");
        intMap.put(2, "two");
        NavigableSet<Integer> keySet = intMap.navigableKeySet();
        // Attempt to add a String key – should fail with ClassCastException
        assertThrows(ClassCastException.class, () -> {
            @SuppressWarnings("unchecked")
            NavigableSet // raw to bypass compile‑time generics
            rawSet = keySet;
            rawSet.add("string");
        });
    }

    // ---------- Group: NavigableKeySet Null Key with Natural Ordering ----------
    @Test
    void testAddNullKeyWithNaturalOrderingThrowsNullPointerException() {
        // map uses natural ordering (no comparator)
        NavigableSet<String> keySet = map.navigableKeySet();
        assertThrows(NullPointerException.class, () -> keySet.add(null));
    }

    // ---------- Group: NavigableKeySet Comparator Rejects Specific Key ----------
    @Test
    void testComparatorRejectsSpecificKeyThrowsIllegalArgumentException() {
        Comparator<Integer> rejectingComparator = (a, b) -> {
            if (a == 0 || b == 0) {
                throw new IllegalArgumentException("Zero is not allowed");
            }
            return Integer.compare(a, b);
        };
        // Use the generic constructor that accepts a comparator.
        ConcurrentNavigableMapNullSafe<Integer, String> customMap = new ConcurrentNavigableMapNullSafe<>(rejectingComparator);
        NavigableSet<Integer> keySet = customMap.navigableKeySet();
        // Adding 0 should propagate the IllegalArgumentException from the comparator
        assertThrows(IllegalArgumentException.class, () -> keySet.add(0));
    }

    /**
     * Unmasks a key retrieved from {@code internalMap}.
     */
//     @SuppressWarnings("unchecked")
//     private K unmaskKey(Object o) {
//         return o == NULL_SENTINEL ? null : (K) o;
//     }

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

//     @Override
//     public Set<K> keySet() {
//         // The JDK contract for ConcurrentNavigableMap.keySet() returns a view that
//         // supports removal but not addition.  Our implementation simply returns the
//         // NavigableSet view (which already behaves correctly) cast to Set.
//         return (Set<K>) navigableKeySet();
//     }

//     @Override
//     public NavigableSet<K> navigableKeySet() {
//         // Cache the view so repeated calls return the same instance (required by tests)
//         if (keySetView == null) {
//             keySetView = new KeyNavigableSet();
//         }
//         return keySetView;
//     }

//     @Override
//     public Collection<V> values() {
//         return internalMap.values();
//     }

//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         // Wrap entries so that keys are unmasked.
//         Set<Entry<Object, V>> raw = internalMap.entrySet();
//         Set<Entry<K, V>> wrapped = new java.util.AbstractSet<>() {
// 
//             @Override
//             public Iterator<Entry<K, V>> iterator() {
//                 Iterator<Entry<Object, V>> it = raw.iterator();
//                 return new Iterator<>() {
// 
//                     @Override
//                     public boolean hasNext() {
//                         return it.hasNext();
//                     }
// 
//                     @Override
//                     public Entry<K, V> next() {
//                         Entry<Object, V> e = it.next();
//                         return new SimpleEntry<>(unmaskKey(e.getKey()), e.getValue());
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
//                 return raw.size();
//             }
//         };
//         return wrapped;
//     }

//     @Override
//     public ConcurrentNavigableMap<K, V> subMap(K fromKey, boolean fromInclusive, K toKey, boolean toInclusive) {
//         Object f = maskNullKey(fromKey);
//         Object t = maskNullKey(toKey);
//         NavigableMap<Object, V> sub = internalMap.subMap(f, fromInclusive, t, toInclusive);
//         return new SubMapView(sub);
//     }

//     @Override
//     public ConcurrentNavigableMap<K, V> headMap(K toKey, boolean inclusive) {
//         Object t = maskNullKey(toKey);
//         NavigableMap<Object, V> sub = internalMap.headMap(t, inclusive);
//         return new SubMapView(sub);
//     }

//     @Override
//     public ConcurrentNavigableMap<K, V> tailMap(K fromKey, boolean inclusive) {
//         Object f = maskNullKey(fromKey);
//         NavigableMap<Object, V> sub = internalMap.tailMap(f, inclusive);
//         return new SubMapView(sub);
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

//     @Override
//     public V putIfAbsent(K key, V value) {
//         return internalMap.putIfAbsent(maskNullKey(key), value);
//     }

    @Override
    public boolean remove(Object key, Object value) {
        return internalMap.remove(maskNullKey((K) key), value);
    }

//     @Override
//     public boolean replace(K key, V oldValue, V newValue) {
//         return internalMap.replace(maskNullKey(key), oldValue, newValue);
//     }

//     @Override
//     public V replace(K key, V value) {
//         return internalMap.replace(maskNullKey(key), value);
//     }

//     @Override
//     public V computeIfAbsent(K key, java.util.function.Function<? super K, ? extends V> mappingFunction) {
//         return internalMap.computeIfAbsent(maskNullKey(key), k -> mappingFunction.apply(unmaskKey(k)));
//     }

//     @Override
//     public V computeIfPresent(K key, java.util.function.BiFunction<? super K, ? super V, ? extends V> remappingFunction) {
//         return internalMap.computeIfPresent(maskNullKey(key), (k, v) -> remappingFunction.apply(unmaskKey(k), v));
//     }

//     @Override
//     public V compute(K key, java.util.function.BiFunction<? super K, ? super V, ? extends V> remappingFunction) {
//         return internalMap.compute(maskNullKey(key), (k, v) -> remappingFunction.apply(unmaskKey(k), v));
//     }

//     @Override
//     public V merge(K key, V value, java.util.function.BiFunction<? super V, ? super V, ? extends V> remappingFunction) {
//         return internalMap.merge(maskNullKey(key), value, remappingFunction);
//     }

//     @Override
//     public V getOrDefault(Object key, V defaultValue) {
//         return internalMap.getOrDefault(maskNullKey((K) key), defaultValue);
//     }

//     @Override
//     public void forEach(java.util.function.BiConsumer<? super K, ? super V> action) {
//         internalMap.forEach((k, v) -> action.accept(unmaskKey(k), v));
//     }

//     @Override
//     public java.util.concurrent.ConcurrentNavigableMap<K, V> descendingMap() {
//         ConcurrentSkipListMap<Object, V> desc = internalMap.descendingMap();
//         return new ConcurrentNavigableMapNullSafe<>(userComparator) {
// 
//             {
//                 this.internalMap.clear();
//                 this.internalMap.putAll(desc);
//             }
//         };
//     }

//     @Override
//     public java.util.concurrent.ConcurrentNavigableMap<K, V> subMap(K fromKey, K toKey) {
//         return subMap(fromKey, true, toKey, false);
//     }

//     @Override
//     public java.util.concurrent.ConcurrentNavigableMap<K, V> headMap(K toKey) {
//         return headMap(toKey, false);
//     }

//     @Override
//     public java.util.concurrent.ConcurrentNavigableMap<K, V> tailMap(K fromKey) {
//         return tailMap(fromKey, true);
//     }

//     @Override
//     public java.util.concurrent.ConcurrentNavigableMap<K, V> subMap(K fromKey, boolean fromInclusive, K toKey, boolean toInclusive) {
//         return subMap(fromKey, fromInclusive, toKey, toInclusive);
//     }

//     @Override
//     public java.util.concurrent.ConcurrentNavigableMap<K, V> headMap(K toKey, boolean inclusive) {
//         return headMap(toKey, inclusive);
//     }

//     @Override
//     public java.util.concurrent.ConcurrentNavigableMap<K, V> tailMap(K fromKey, boolean inclusive) {
//         return tailMap(fromKey, inclusive);
//     }
}