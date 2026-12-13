package com.cedarsoftware.util;

import java.util.function.Supplier;
import java.util.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Constructor;
import java.util.stream.Collectors;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SealableNavigableMap_descendingMap_Test {

    private NavigableMap<String, Integer> map;

    private SealableNavigableMap<String, Integer> unmodifiableMap;

    private NavigableMap<String, Integer> descendingMap;

    private Supplier<Boolean> sealedSupplier;

    private boolean sealed;

//     private final NavigableMap<K, V> navMap;

    /**
     * A TreeMap that permits {@code null} keys/values by using a comparator that
     * treats {@code null} as less than any non‑null value.
     */
    static class ConcurrentNavigableMapNullSafe<K, V> extends TreeMap<K, V> {

        @SuppressWarnings("unchecked")
        public ConcurrentNavigableMapNullSafe() {
            // The cast is safe because the comparator only deals with the key type.
            super((Comparator<? super K>) Comparator.nullsFirst(Comparator.naturalOrder()));
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // start each test unsealed
        sealed = false;
        sealedSupplier = () -> sealed;
        // underlying map with a few entries (including a null key/value to mirror existing tests)
        map = new ConcurrentNavigableMapNullSafe<>();
        map.put("three", 3);
        map.put(null, null);
        map.put("one", 1);
        map.put("two", 2);
        // Wrap it with the SealableNavigableMap that respects the sealedSupplier
        unmodifiableMap = new SealableNavigableMap<>(map, sealedSupplier);
        // Obtain the descending view that we are testing
        descendingMap = unmodifiableMap.descendingMap();
    }

    private void throwIfSealed() {
        if (sealedSupplier == null)
            throw new NullPointerException("sealedSupplier is null");
        if (Boolean.TRUE.equals(sealedSupplier.get()))
            throw new UnsupportedOperationException("Map is sealed");
    }

//     private Set<K> wrapSet(Set<K> delegate) {
//         return new AbstractSet<K>() {
// 
//             @Override
//             public Iterator<K> iterator() {
//                 Iterator<K> it = delegate.iterator();
//                 return new Iterator<K>() {
// 
//                     @Override
//                     public boolean hasNext() {
//                         return it.hasNext();
//                     }
// 
//                     @Override
//                     public K next() {
//                         return it.next();
//                     }
// 
//                     @Override
//                     public void remove() {
//                         throwIfSealed();
//                         it.remove();
//                     }
//                 };
//             }
// 
//             @Override
//             public int size() {
//                 return delegate.size();
//             }
// 
//             @Override
//             public boolean contains(Object o) {
//                 return delegate.contains(o);
//             }
// 
//             @Override
//             public boolean remove(Object o) {
//                 throwIfSealed();
//                 return delegate.remove(o);
//             }
//         };
//     }

//     private NavigableSet<K> wrapNavigableSet(NavigableSet<K> delegate) {
//         return new NavigableSet<K>() {
// 
//             @Override
//             public K lower(K e) {
//                 return delegate.lower(e);
//             }
// 
//             @Override
//             public K floor(K e) {
//                 return delegate.floor(e);
//             }
// 
//             @Override
//             public K ceiling(K e) {
//                 return delegate.ceiling(e);
//             }
// 
//             @Override
//             public K higher(K e) {
//                 return delegate.higher(e);
//             }
// 
//             @Override
//             public K pollFirst() {
//                 throwIfSealed();
//                 return delegate.pollFirst();
//             }
// 
//             @Override
//             public K pollLast() {
//                 throwIfSealed();
//                 return delegate.pollLast();
//             }
// 
//             @Override
//             public Iterator<K> iterator() {
//                 Iterator<K> it = delegate.iterator();
//                 return new Iterator<K>() {
// 
//                     @Override
//                     public boolean hasNext() {
//                         return it.hasNext();
//                     }
// 
//                     @Override
//                     public K next() {
//                         return it.next();
//                     }
// 
//                     @Override
//                     public void remove() {
//                         throwIfSealed();
//                         it.remove();
//                     }
//                 };
//             }
// 
//             @Override
//             public NavigableSet<K> descendingSet() {
//                 return wrapNavigableSet(delegate.descendingSet());
//             }
// 
//             @Override
//             public Iterator<K> descendingIterator() {
//                 Iterator<K> it = delegate.descendingIterator();
//                 return new Iterator<K>() {
// 
//                     @Override
//                     public boolean hasNext() {
//                         return it.hasNext();
//                     }
// 
//                     @Override
//                     public K next() {
//                         return it.next();
//                     }
// 
//                     @Override
//                     public void remove() {
//                         throwIfSealed();
//                         it.remove();
//                     }
//                 };
//             }
// 
//             @Override
//             public NavigableSet<K> subSet(K fromElement, boolean fromInclusive, K toElement, boolean toInclusive) {
//                 return wrapNavigableSet(delegate.subSet(fromElement, fromInclusive, toElement, toInclusive));
//             }
// 
//             @Override
//             public NavigableSet<K> headSet(K toElement, boolean inclusive) {
//                 return wrapNavigableSet(delegate.headSet(toElement, inclusive));
//             }
// 
//             @Override
//             public NavigableSet<K> tailSet(K fromElement, boolean inclusive) {
//                 return wrapNavigableSet(delegate.tailSet(fromElement, inclusive));
//             }
// 
//             @Override
//             public SortedSet<K> subSet(K fromElement, K toElement) {
//                 return subSet(fromElement, true, toElement, false);
//             }
// 
//             @Override
//             public SortedSet<K> headSet(K toElement) {
//                 return headSet(toElement, false);
//             }
// 
//             @Override
//             public SortedSet<K> tailSet(K fromElement) {
//                 return tailSet(fromElement, true);
//             }
// 
//             @Override
//             public Comparator<? super K> comparator() {
//                 return delegate.comparator();
//             }
// 
//             @Override
//             public K first() {
//                 return delegate.first();
//             }
// 
//             @Override
//             public K last() {
//                 return delegate.last();
//             }
// 
//             @Override
//             public int size() {
//                 return delegate.size();
//             }
// 
//             @Override
//             public boolean isEmpty() {
//                 return delegate.isEmpty();
//             }
// 
//             @Override
//             public boolean contains(Object o) {
//                 return delegate.contains(o);
//             }
// 
//             @Override
//             public boolean remove(Object o) {
//                 throwIfSealed();
//                 return delegate.remove(o);
//             }
// 
//             @Override
//             public void clear() {
//                 throwIfSealed();
//                 delegate.clear();
//             }
//         };
//     }

//     private Entry<K, V> wrapEntry(Entry<K, V> e) {
//         if (e == null)
//             return null;
//         return new Map.Entry<K, V>() {
// 
//             @Override
//             public K getKey() {
//                 return e.getKey();
//             }
// 
//             @Override
//             public V getValue() {
//                 return e.getValue();
//             }
// 
//             @Override
//             public V setValue(V value) {
//                 throwIfSealed();
//                 return e.setValue(value);
//             }
// 
//             @Override
//             public boolean equals(Object o) {
//                 return e.equals(o);
//             }
// 
//             @Override
//             public int hashCode() {
//                 return e.hashCode();
//             }
// 
//             @Override
//             public String toString() {
//                 return e.toString();
//             }
//         };
//     }

    @Test
    void descendingMapReflectsExistingEntries() {
        assertTrue(descendingMap.containsKey("three"));
        assertTrue(descendingMap.containsKey("two"));
        assertTrue(descendingMap.containsKey("one"));
        assertTrue(descendingMap.containsKey(null));
        assertEquals(3, descendingMap.get("three"));
        assertEquals(2, descendingMap.get("two"));
        assertEquals(1, descendingMap.get("one"));
        assertNull(descendingMap.get(null));
    }

    @Test
    void descendingMapReflectsAdditionsToOriginalMap() {
        unmodifiableMap.put("zero", 0);
        assertTrue(descendingMap.containsKey("zero"));
        assertEquals(0, descendingMap.get("zero"));
    }

    @Test
    void descendingMapMutationsWhenUnsealedAreAllowed() {
        descendingMap.put("minusOne", -1);
        assertEquals(-1, descendingMap.get("minusOne"));
        assertEquals(-1, unmodifiableMap.get("minusOne"));
    }

    @Test
    void descendingMapMutationsWhenSealedThrowException() {
        sealed = true;
        assertTrue(sealedSupplier.get());
        assertThrows(UnsupportedOperationException.class, () -> descendingMap.put("neg", -2));
        assertThrows(UnsupportedOperationException.class, () -> descendingMap.remove("three"));
    }

    @Test
    void descendingMapKeySetReflectsSealedState() {
        descendingMap.keySet().remove("two");
        assertFalse(descendingMap.containsKey("two"));
        assertFalse(unmodifiableMap.containsKey("two"));
        sealed = true;
        assertThrows(UnsupportedOperationException.class, () -> descendingMap.keySet().remove("one"));
    }

    @Test
    void descendingMapEntrySetValueWhenSealedThrows() {
        Map.Entry<String, Integer> entry = descendingMap.firstEntry();
        sealed = true;
        assertThrows(UnsupportedOperationException.class, () -> entry.setValue(999));
    }

    @Test
    void descendingMapHasReverseIterationOrder() {
        NavigableMap<Integer, String> base = new TreeMap<>();
        base.put(1, "one");
        base.put(2, "two");
        base.put(3, "three");
        base.put(4, "four");
        SealableNavigableMap<Integer, String> sealed = new SealableNavigableMap<>(base, sealedSupplier);
        NavigableMap<Integer, String> desc = sealed.descendingMap();
        assertTrue(desc instanceof SealableNavigableMap);
        assertEquals(base.size(), desc.size());
        List<Integer> expected = Arrays.asList(4, 3, 2, 1);
        List<Integer> actual = new ArrayList<>(desc.keySet());
        assertEquals(expected, actual);
    }

    @Test
    void descendingMapOnEmptyMapIsEmpty() {
        NavigableMap<String, Integer> empty = new TreeMap<>();
        SealableNavigableMap<String, Integer> sealed = new SealableNavigableMap<>(empty, sealedSupplier);
        NavigableMap<String, Integer> desc = sealed.descendingMap();
        assertEquals(0, desc.size());
        assertTrue(desc.isEmpty());
        assertFalse(desc.keySet().iterator().hasNext());
    }

    @Test
    void descendingMapMutationsWhenAlwaysSealedThrowIllegalStateException() {
        Supplier<Boolean> alwaysSealed = () -> true;
        NavigableMap<String, Integer> base = new TreeMap<>();
        base.put("a", 1);
        base.put("b", 2);
        SealableNavigableMap<String, Integer> sealed = new SealableNavigableMap<>(base, alwaysSealed);
        NavigableMap<String, Integer> desc = sealed.descendingMap();
        assertThrows(RuntimeException.class, () -> desc.put("c", 3));
    }

    @Test
    void descendingMapModificationsAreReflectedBothWays() {
        NavigableMap<Integer, String> base = new TreeMap<>();
        base.put(1, "one");
        base.put(2, "two");
        base.put(3, "three");
        SealableNavigableMap<Integer, String> sealed = new SealableNavigableMap<>(base, sealedSupplier);
        NavigableMap<Integer, String> desc = sealed.descendingMap();
        // highest key
        Map.Entry<Integer, String> removed = desc.pollFirstEntry();
        assertNotNull(removed);
        assertEquals(3, removed.getKey());
        assertFalse(sealed.containsKey(3));
        assertEquals(2, sealed.size());
    }

    @Test
    void descendingMapComparatorIsReversed() {
        Comparator<String> lengthThenNatural = Comparator.comparingInt(String::length).thenComparing(Comparator.naturalOrder());
        NavigableMap<String, Integer> base = new TreeMap<>(lengthThenNatural);
        base.put("aa", 2);
        base.put("b", 1);
        base.put("ccc", 3);
        SealableNavigableMap<String, Integer> sealed = new SealableNavigableMap<>(base, sealedSupplier);
        NavigableMap<String, Integer> desc = sealed.descendingMap();
        Comparator<? super String> reversed = desc.comparator();
        assertTrue(reversed.compare("aa", "b") > 0);
    }

    @Test
    void descendingMapAllowsMutationsWhenUnsealed() {
        Supplier<Boolean> neverSealed = () -> false;
        NavigableMap<String, Integer> base = new TreeMap<>();
        base.put("x", 10);
        SealableNavigableMap<String, Integer> sealed = new SealableNavigableMap<>(base, neverSealed);
        NavigableMap<String, Integer> desc = sealed.descendingMap();
        desc.put("z", 99);
        assertEquals(99, desc.get("z"));
        assertEquals(99, sealed.get("z"));
        assertEquals(2, sealed.size());
    }

    @Test
    void doubleDescendingRestoresOriginalOrder() {
        NavigableMap<Integer, String> base = new TreeMap<>();
        base.put(1, "one");
        base.put(2, "two");
        base.put(3, "three");
        SealableNavigableMap<Integer, String> sealed = new SealableNavigableMap<>(base, sealedSupplier);
        NavigableMap<Integer, String> firstDesc = sealed.descendingMap();
        NavigableMap<Integer, String> secondDesc = firstDesc.descendingMap();
        assertEquals(sealed.firstKey(), secondDesc.firstKey());
        assertEquals(sealed.lastKey(), secondDesc.lastKey());
        List<Integer> expected = new ArrayList<>(base.keySet());
        List<Integer> actual = new ArrayList<>(secondDesc.keySet());
        assertEquals(expected, actual);
    }

    @Test
    void descendingMapEntrySetIteratesInDescendingKeyOrder() {
        NavigableMap<Integer, String> base = new TreeMap<>();
        for (int i = 1; i <= 5; i++) {
            base.put(i, "v" + i);
        }
        SealableNavigableMap<Integer, String> sealed = new SealableNavigableMap<>(base, sealedSupplier);
        NavigableMap<Integer, String> desc = sealed.descendingMap();
        List<Integer> keysFromEntrySet = desc.entrySet().stream().map(Map.Entry::getKey).collect(Collectors.toList());
        List<Integer> expected = Arrays.asList(5, 4, 3, 2, 1);
        assertEquals(expected, keysFromEntrySet);
    }

    @Test
    void descendingKeySetFirstAndLastReflectReversedOrder() {
        NavigableMap<Integer, String> base = new TreeMap<>();
        base.put(10, "ten");
        base.put(20, "twenty");
        base.put(30, "thirty");
        SealableNavigableMap<Integer, String> sealed = new SealableNavigableMap<>(base, sealedSupplier);
        NavigableMap<Integer, String> desc = sealed.descendingMap();
        assertEquals(base.lastKey(), desc.descendingKeySet().first());
        assertEquals(base.firstKey(), desc.descendingKeySet().last());
    }

    @Test
    void descendingMapThrowsWhenUnderlyingMapIsNull() throws Exception {
        Constructor<SealableNavigableMap> ctor = SealableNavigableMap.class.getDeclaredConstructor(NavigableMap.class, Supplier.class);
        ctor.setAccessible(true);
        SealableNavigableMap<String, Integer> instance = ctor.newInstance(null, sealedSupplier);
        assertThrows(NullPointerException.class, instance::descendingMap);
    }

    @Test
    void descendingMapPropagatesUnsupportedOperationExceptionFromUnderlyingMap() {
        @SuppressWarnings("unchecked")
        NavigableMap<String, Integer> mockMap = mock(NavigableMap.class);
        when(mockMap.descendingMap()).thenThrow(new UnsupportedOperationException("not supported"));
        when(mockMap.size()).thenReturn(0);
        when(mockMap.isEmpty()).thenReturn(true);
        when(mockMap.comparator()).thenReturn(null);
        SealableNavigableMap<String, Integer> sealed = new SealableNavigableMap<>(mockMap, sealedSupplier);
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, sealed::descendingMap);
        assertEquals("not supported", ex.getMessage());
    }

    @Test
    void descendingMapConstructorRejectsNullSealedSupplier() throws Exception {
        Constructor<SealableNavigableMap> ctor = SealableNavigableMap.class.getDeclaredConstructor(NavigableMap.class, Supplier.class);
        ctor.setAccessible(true);
        NavigableMap<String, Integer> base = new TreeMap<>();
        SealableNavigableMap<String, Integer> instance = ctor.newInstance(base, null);
        assertThrows(NullPointerException.class, instance::descendingMap);
    }

    @Test
    void descendingMapKeySetOrderMatchesDescendingKeySet() {
        NavigableMap<Integer, String> base = new TreeMap<>();
        base.put(1, "a");
        base.put(2, "b");
        base.put(3, "c");
        SealableNavigableMap<Integer, String> sealed = new SealableNavigableMap<>(base, sealedSupplier);
        NavigableMap<Integer, String> desc = sealed.descendingMap();
        List<Integer> keySetOrder = new ArrayList<>(desc.keySet());
        List<Integer> descendingKeySetOrder = new ArrayList<>(desc.descendingKeySet());
        assertEquals(keySetOrder, descendingKeySetOrder);
    }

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
//     public Map.Entry<K, V> pollFirstEntry() {
//         throwIfSealed();
//         return wrapEntry(navMap.pollFirstEntry());
//     }

//     @Override
//     public Map.Entry<K, V> pollLastEntry() {
//         throwIfSealed();
//         return wrapEntry(navMap.pollLastEntry());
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
//     public Entry<K, V> lowerEntry(K key) {
//         return wrapEntry(navMap.lowerEntry(key));
//     }

//     @Override
//     public Entry<K, V> floorEntry(K key) {
//         return wrapEntry(navMap.floorEntry(key));
//     }

//     @Override
//     public Entry<K, V> ceilingEntry(K key) {
//         return wrapEntry(navMap.ceilingEntry(key));
//     }

//     @Override
//     public Entry<K, V> higherEntry(K key) {
//         return wrapEntry(navMap.higherEntry(key));
//     }

//     @Override
//     public Entry<K, V> firstEntry() {
//         return wrapEntry(navMap.firstEntry());
//     }

//     @Override
//     public Entry<K, V> lastEntry() {
//         return wrapEntry(navMap.lastEntry());
//     }

//     @Override
//     public Entry<K, V> pollFirstEntry() {
//         return pollFirstEntry();
//     }

//     @Override
//     public Entry<K, V> pollLastEntry() {
//         return pollLastEntry();
//     }

//     @Override
//     public V get(Object key) {
//         return navMap.get(key);
//     }

    @Override
    public boolean containsKey(Object key) {
        return navMap.containsKey(key);
    }

    @Override
    public boolean containsValue(Object value) {
        return navMap.containsValue(value);
    }

    @Override
    public int size() {
        return navMap.size();
    }

    @Override
    public boolean isEmpty() {
        return navMap.isEmpty();
    }

//     @Override
//     public NavigableMap<K, V> subMap(K fromKey, boolean fromInclusive, K toKey, boolean toInclusive) {
//         return new SealableNavigableMap<>(navMap.subMap(fromKey, fromInclusive, toKey, toInclusive), sealedSupplier);
//     }

//     @Override
//     public NavigableMap<K, V> headMap(K toKey, boolean inclusive) {
//         return new SealableNavigableMap<>(navMap.headMap(toKey, inclusive), sealedSupplier);
//     }

//     @Override
//     public NavigableMap<K, V> tailMap(K fromKey, boolean inclusive) {
//         return new SealableNavigableMap<>(navMap.tailMap(fromKey, inclusive), sealedSupplier);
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
//     public NavigableMap<K, V> descendingMap() {
//         navMap.size();
//         navMap.isEmpty();
//         navMap.comparator();
//         return new SealableNavigableMap<>(navMap.descendingMap(), sealedSupplier);
//     }

//     @Override
//     public NavigableSet<K> navigableKeySet() {
//         return wrapNavigableSet(navMap.navigableKeySet());
//     }

//     @Override
//     public NavigableSet<K> descendingKeySet() {
//         return wrapNavigableSet(navMap.descendingKeySet());
//     }

//     @Override
//     public Set<K> keySet() {
//         return wrapSet(navMap.keySet());
//     }

//     @Override
//     public Collection<V> values() {
//         return navMap.values();
//     }

//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         Set<Entry<K, V>> original = navMap.entrySet();
//         Set<Entry<K, V>> wrapped = new AbstractSet<>() {
// 
//             @Override
//             public Iterator<Entry<K, V>> iterator() {
//                 Iterator<Entry<K, V>> it = original.iterator();
//                 return new Iterator<>() {
// 
//                     @Override
//                     public boolean hasNext() {
//                         return it.hasNext();
//                     }
// 
//                     @Override
//                     public Entry<K, V> next() {
//                         return wrapEntry(it.next());
//                     }
// 
//                     @Override
//                     public void remove() {
//                         throwIfSealed();
//                         it.remove();
//                     }
//                 };
//             }
// 
//             @Override
//             public int size() {
//                 return original.size();
//             }
// 
//             @Override
//             public boolean contains(Object o) {
//                 return original.contains(o);
//             }
//         };
//         return wrapped;
//     }

    @Override
    public String toString() {
        return navMap.toString();
    }

    @Override
    public boolean equals(Object o) {
        return navMap.equals(o);
    }

    @Override
    public int hashCode() {
        return navMap.hashCode();
    }
}