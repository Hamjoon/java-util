package com.cedarsoftware.util;

import java.util.concurrent.ConcurrentNavigableMap;
import java.util.*;
import java.util.concurrent.ConcurrentSkipListMap;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableMapNullSafe_tailMap_2_Test {

    private ConcurrentNavigableMapNullSafe<String, Integer> map;

    private ConcurrentNavigableMapNullSafe<String, Integer> stringMap;

    /**
     * Sentinel used to represent a real {@code null} key inside the delegate map.
     */
    private static final Object NULL_KEY = new Object();

    /**
     * The underlying map that stores masked keys.
     */
//     private final ConcurrentSkipListMap<Object, V> delegate;

    /**
     * Comparator supplied by the user – may be {@code null}.
     */
//     private final Comparator<? super K> userComparator;

//     private class SubMap<X, Y> extends AbstractMap<K, V> implements ConcurrentNavigableMap<K, V> {

//         private final ConcurrentNavigableMap<Object, V> subDelegate;

//         SubMap(ConcurrentNavigableMap<Object, V> subDelegate) {
            this.subDelegate = subDelegate;
        }

//         @Override
//         public V put(K key, V value) {
//             return subDelegate.put(maskNullKey(key), value);
//         }

//         @Override
//         public V get(Object key) {
//             return subDelegate.get(maskNullKey((K) key));
//         }

        @Override
        public boolean containsKey(Object key) {
            return subDelegate.containsKey(maskNullKey((K) key));
        }

//         @Override
//         public V remove(Object key) {
//             return subDelegate.remove(maskNullKey((K) key));
//         }

        @Override
        public void clear() {
            subDelegate.clear();
        }

        @Override
        public int size() {
            return subDelegate.size();
        }

        @Override
        public boolean isEmpty() {
            return subDelegate.isEmpty();
        }

//         @Override
//         public Set<Entry<K, V>> entrySet() {
//             return new AbstractSet<>() {
// 
//                 @Override
//                 public Iterator<Entry<K, V>> iterator() {
//                     final Iterator<Entry<Object, V>> it = subDelegate.entrySet().iterator();
//                     return new Iterator<>() {
// 
//                         @Override
//                         public boolean hasNext() {
//                             return it.hasNext();
//                         }
// 
//                         @Override
//                         public Entry<K, V> next() {
//                             Entry<Object, V> e = it.next();
//                             return new SimpleEntry<>(unmaskKey(e.getKey()), e.getValue());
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
//                     return subDelegate.size();
//                 }
//             };
//         }

//         @Override
//         public Comparator<? super K> comparator() {
//             return userComparator;
//         }

//         @Override
//         public K firstKey() {
//             return unmaskKey(subDelegate.firstKey());
//         }

//         @Override
//         public K lastKey() {
//             return unmaskKey(subDelegate.lastKey());
//         }

//         @Override
//         public K lowerKey(K key) {
//             return unmaskKey(subDelegate.lowerKey(maskNullKey(key)));
//         }

//         @Override
//         public K floorKey(K key) {
//             return unmaskKey(subDelegate.floorKey(maskNullKey(key)));
//         }

//         @Override
//         public K ceilingKey(K key) {
//             return unmaskKey(subDelegate.ceilingKey(maskNullKey(key)));
//         }

//         @Override
//         public K higherKey(K key) {
//             return unmaskKey(subDelegate.higherKey(maskNullKey(key)));
//         }

//         @Override
//         public Entry<K, V> lowerEntry(K key) {
//             return wrap(subDelegate.lowerEntry(maskNullKey(key)));
//         }

//         @Override
//         public Entry<K, V> floorEntry(K key) {
//             return wrap(subDelegate.floorEntry(maskNullKey(key)));
//         }

//         @Override
//         public Entry<K, V> ceilingEntry(K key) {
//             return wrap(subDelegate.ceilingEntry(maskNullKey(key)));
//         }

        @Override
        public Entry<K, V> higherEntry(K key) {
            return wrap(subDelegate.higherEntry(maskNullKey(key)));
        }

        @Override
        public Entry<K, V> firstEntry() {
            return wrap(subDelegate.firstEntry());
        }

        @Override
        public Entry<K, V> lastEntry() {
            return wrap(subDelegate.lastEntry());
        }

        @Override
        public Entry<K, V> pollFirstEntry() {
            return wrap(subDelegate.pollFirstEntry());
        }

        @Override
        public Entry<K, V> pollLastEntry() {
            return wrap(subDelegate.pollLastEntry());
        }

        private Entry<K, V> wrap(Entry<Object, V> e) {
            return e == null ? null : new SimpleEntry<>(unmaskKey(e.getKey()), e.getValue());
        }

        @Override
        public NavigableMap<K, V> descendingMap() {
            return new SubMap<>(subDelegate.descendingMap());
        }

        @Override
        public NavigableSet<K> navigableKeySet() {
            return new AbstractSet<>() {

                @Override
                public Iterator<K> iterator() {
                    final Iterator<Object> it = subDelegate.navigableKeySet().iterator();
                    return new Iterator<>() {

                        @Override
                        public boolean hasNext() {
                            return it.hasNext();
                        }

                        @Override
                        public K next() {
                            return unmaskKey(it.next());
                        }

                        @Override
                        public void remove() {
                            it.remove();
                        }
                    };
                }

                @Override
                public int size() {
                    return subDelegate.size();
                }
            };
        }

        @Override
        public NavigableSet<K> descendingKeySet() {
            return descendingMap().navigableKeySet();
        }

        @Override
        public ConcurrentNavigableMap<K, V> subMap(K fromKey, boolean fromInclusive, K toKey, boolean toInclusive) {
            Object from = maskNullKey(fromKey);
            Object to = maskNullKey(toKey);
            return new SubMap<>(subDelegate.subMap(from, fromInclusive, to, toInclusive));
        }

        @Override
        public ConcurrentNavigableMap<K, V> headMap(K toKey, boolean inclusive) {
            Object to = maskNullKey(toKey);
            return new SubMap<>(subDelegate.headMap(to, inclusive));
        }

        @Override
        public ConcurrentNavigableMap<K, V> tailMap(K fromKey, boolean inclusive) {
            Object from = maskNullKey(fromKey);
            return new SubMap<>(subDelegate.tailMap(from, inclusive));
        }

        @Override
        public SortedMap<K, V> subMap(K fromKey, K toKey) {
            return subMap(fromKey, true, toKey, false);
        }

        @Override
        public SortedMap<K, V> headMap(K toKey) {
            return headMap(toKey, false);
        }

        @Override
        public SortedMap<K, V> tailMap(K fromKey) {
            return tailMap(fromKey, true);
        }
    }

    private static class MaskedComparator<K> implements Comparator<Object> {

        private final Comparator<? super K> userComp;

        MaskedComparator(Comparator<? super K> userComp) {
            this.userComp = userComp;
        }

        @SuppressWarnings("unchecked")
        @Override
        public int compare(Object o1, Object o2) {
            // sentinel is always greater than any real key
            boolean n1 = o1 == NULL_KEY;
            boolean n2 = o2 == NULL_KEY;
            if (n1 && n2)
                return 0;
            if (n1)
                return 1;
            if (n2)
                return -1;
            // both are real keys – delegate to the user comparator or natural order
            if (userComp != null)
                return userComp.compare((K) o1, (K) o2);
            else
                return ((Comparable<? super K>) o1).compareTo((K) o2);
        }
    }

    // -----------------------------------------------------------------
    static class Foo {

        final int id;

        Foo(int id) {
            this.id = id;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Fresh map for each test to guarantee isolation.
        stringMap = new ConcurrentNavigableMapNullSafe<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern consistent.
        stringMap = null;
    }

    /**
     * Replace {@code null} with the internal sentinel.
     */
//     private Object maskNullKey(K key) {
//         return key == null ? NULL_KEY : key;
//     }

    @Test
    void tailMap_InclusiveFromExistingKey_IncludesKeyAndHigher() {
        // Arrange – populate map with a few keys and a null key.
        stringMap.put("a", 1);
        stringMap.put("b", 2);
        stringMap.put("c", 3);
        // null is considered the greatest key
        stringMap.put(null, 99);
        // Act – obtain a tail map starting at "b".
        ConcurrentNavigableMap<String, Integer> tail = stringMap.tailMap("b");
        // Assert – the view must contain "b", "c" and the null key, in order.
        assertEquals(3, tail.size(), "Tail map should contain three entries");
        assertTrue(tail.containsKey("b"));
        assertTrue(tail.containsKey("c"));
        assertTrue(tail.containsKey(null));
        // The first key in the tail view should be "b".
        assertEquals("b", tail.firstKey());
        // Verify that modifications on the view affect the original map.
        tail.put("d", 4);
        assertEquals(4, stringMap.get("d"));
        assertTrue(stringMap.containsKey("d"));
    }

    @Test
    void tailMap_InclusiveFromNullKey_ReturnsOnlyNullKey() {
        // Arrange – map with normal keys and a null key.
        stringMap.put("x", 10);
        stringMap.put("y", 20);
        stringMap.put(null, 30);
        // Act – tail map starting at null (null is the greatest key).
        ConcurrentNavigableMap<String, Integer> tail = stringMap.tailMap(null);
        // Assert – only the null entry should be present.
        assertEquals(1, tail.size());
        assertTrue(tail.containsKey(null));
        assertEquals(30, tail.get(null));
        // The first (and only) key must be null.
        assertNull(tail.firstKey());
    }

    @Test
    void tailMap_FromKeyGreaterThanAllExisting_ReturnsEmptyMap() {
        // Arrange – simple map without null.
        stringMap.put("a", 1);
        stringMap.put("b", 2);
        // Act – request a tail map from a key that is greater than any present key.
        ConcurrentNavigableMap<String, Integer> tail = stringMap.tailMap("z");
        // Assert – the view should be empty but still be a valid map instance.
        assertTrue(tail.isEmpty(), "Tail map from a key beyond the greatest should be empty");
        assertEquals(0, tail.size());
    }

    @Test
    void tailMap_IsAConcurrentNavigableMapAndRespectsComparator() {
        // Arrange – use a custom comparator that orders strings in reverse.
        Comparator<String> reverse = Comparator.reverseOrder();
        ConcurrentNavigableMapNullSafe<String, Integer> reverseMap = new ConcurrentNavigableMapNullSafe<>(reverse);
        reverseMap.put("a", 1);
        reverseMap.put("b", 2);
        // null is still considered last (greatest) irrespective of comparator
        reverseMap.put(null, 99);
        // Act – tail map from "b". With reverse ordering, "b" is actually *smaller* than "a".
        NavigableMap<String, Integer> tail = reverseMap.tailMap("b");
        // Assert – because of reverse ordering, the tail should contain "b", "a" and null.
        assertEquals(3, tail.size());
        assertTrue(tail.containsKey("b"));
        assertTrue(tail.containsKey("a"));
        assertTrue(tail.containsKey(null));
        // The first key according to the reverse comparator should be "b".
        assertEquals("b", tail.firstKey());
    }

    @Test
    void tailMap_ModificationsDoNotAffectUnrelatedEntries() {
        // Arrange – populate map.
        stringMap.put("one", 1);
        stringMap.put("two", 2);
        stringMap.put("three", 3);
        stringMap.put(null, 100);
        // Act – obtain tail map from "two".
        ConcurrentNavigableMap<String, Integer> tail = stringMap.tailMap("two");
        // Remove an entry via the tail view.
        tail.remove("two");
        // Assert – original map reflects the removal, but entries before "two" stay untouched.
        assertFalse(stringMap.containsKey("two"));
        assertTrue(stringMap.containsKey("one"));
        // "one", "three", null remain
        assertEquals(3, stringMap.size());
    }

    // -----------------------------------------------------------------
    @Test
    void tailMap_NullFromKey_ThrowsNullPointerException() {
        // According to the contract of this implementation, asking for a tail map
        // from a null key when the map does not contain a null key should throw NPE.
        assertThrows(NullPointerException.class, () -> stringMap.tailMap(null), "Calling tailMap(null) should throw NullPointerException");
    }

    // -----------------------------------------------------------------
    @Test
    void tailMap_EmptyMap_ReturnsEmptyView() {
        // map is freshly created and therefore empty
        ConcurrentNavigableMap<String, Integer> tail = stringMap.tailMap("anyKey");
        assertEquals(0, tail.size(), "Tail map of an empty map must be empty");
        assertTrue(tail.isEmpty());
        assertThrows(NoSuchElementException.class, tail::firstKey, "firstKey on an empty view should throw NoSuchElementException");
    }

    // -----------------------------------------------------------------
    @Test
    void tailMap_IntegerKeys_BasicInclusiveRange() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(1, "a");
        intMap.put(2, "b");
        intMap.put(3, "c");
        ConcurrentNavigableMap<Integer, String> tail = intMap.tailMap(2);
        assertEquals(2, tail.size(), "Expected keys 2 and 3");
        assertEquals(2, tail.firstKey());
        assertEquals(3, tail.lastKey());
        assertTrue(tail.containsKey(2));
        assertTrue(tail.containsKey(3));
    }

    // -----------------------------------------------------------------
    @Test
    void tailMap_IntegerKeys_LiveViewAfterAddition() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(2, "b");
        intMap.put(3, "c");
        ConcurrentNavigableMap<Integer, String> tail = intMap.tailMap(2);
        assertEquals(2, tail.size());
        // add a new entry that belongs to the tail view
        intMap.put(4, "d");
        assertEquals(3, tail.size(), "Tail view should reflect the newly added key 4");
        assertTrue(tail.containsKey(4));
    }

    // -----------------------------------------------------------------
    @Test
    void tailMap_FromKeyBeyondGreatest_ReturnsEmpty() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(1, "a");
        intMap.put(2, "b");
        intMap.put(3, "c");
        ConcurrentNavigableMap<Integer, String> tail = intMap.tailMap(5);
        assertEquals(0, tail.size());
        assertTrue(tail.isEmpty());
        assertThrows(NoSuchElementException.class, tail::firstKey, "firstKey on an empty view should throw NoSuchElementException");
    }

    // -----------------------------------------------------------------
    @Test
    void tailMap_IntegerKeys_LiveViewAfterRemoval() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(2, "b");
        intMap.put(3, "c");
        intMap.put(4, "d");
        ConcurrentNavigableMap<Integer, String> tail = intMap.tailMap(2);
        assertEquals(3, tail.size());
        assertEquals(2, tail.firstKey());
        // remove the first key from the original map
        intMap.remove(2);
        // view must shrink and its new firstKey must be 3
        assertEquals(2, tail.size());
        assertEquals(3, tail.firstKey());
        assertFalse(tail.containsKey(2));
    }

    // -----------------------------------------------------------------
    @Test
    void tailMap_ReverseComparator_IntegerKeys() {
        Comparator<Integer> reverse = Comparator.reverseOrder();
        ConcurrentNavigableMapNullSafe<Integer, String> revMap = new ConcurrentNavigableMapNullSafe<>(reverse);
        revMap.put(1, "a");
        revMap.put(2, "b");
        revMap.put(3, "c");
        // In reverse order, keys >= 2 are 2 and 1
        NavigableMap<Integer, String> tail = revMap.tailMap(2);
        assertEquals(2, tail.size());
        // according to reverse ordering
        assertEquals(2, tail.firstKey());
        assertTrue(tail.containsKey(2));
        assertTrue(tail.containsKey(1));
    }

    // -----------------------------------------------------------------
    @Test
    void tailMap_IncompatibleKeyType_StringAgainstIntegerMap() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(1, "a");
        intMap.put(2, "b");
        // Use a raw type cast to bypass compile‑time generics checking.
        assertThrows(ClassCastException.class, () -> ((ConcurrentNavigableMap) intMap).tailMap("string"), "Supplying a String key to an Integer‑keyed map must throw ClassCastException");
    }

    // -----------------------------------------------------------------
    @Test
    void tailMap_IncompatibleKeyType_IntegerAgainstStringMap() {
        ConcurrentNavigableMapNullSafe<String, Integer> strMap = new ConcurrentNavigableMapNullSafe<>();
        strMap.put("a", 1);
        strMap.put("b", 2);
        // Use a raw type cast to bypass compile‑time generics checking.
        assertThrows(ClassCastException.class, () -> ((ConcurrentNavigableMap) strMap).tailMap(123), "Supplying an Integer key to a String‑keyed map must throw ClassCastException");
    }

    @Test
    void tailMap_NonComparableKey_ThrowsClassCastException() {
        ConcurrentNavigableMapNullSafe<Foo, String> fooMap = new ConcurrentNavigableMapNullSafe<>();
        fooMap.put(new Foo(1), "one");
        fooMap.put(new Foo(2), "two");
        // The map has no comparator and Foo does not implement Comparable
        assertThrows(ClassCastException.class, () -> fooMap.tailMap(new Foo(3)), "Calling tailMap with a non‑Comparable key on a map without a comparator must throw ClassCastException");
    }

    /**
     * Convert the sentinel back to {@code null}.
     */
//     @SuppressWarnings("unchecked")
//     private K unmaskKey(Object masked) {
//         return masked == NULL_KEY ? null : (K) masked;
//     }

//     @Override
//     public V put(K key, V value) {
//         return delegate.put(maskNullKey(key), value);
//     }

//     @Override
//     public V get(Object key) {
//         return delegate.get(maskNullKey((K) key));
//     }

    @Override
    public boolean containsKey(Object key) {
        return delegate.containsKey(maskNullKey((K) key));
    }

//     @Override
//     public V remove(Object key) {
//         return delegate.remove(maskNullKey((K) key));
//     }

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

//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         return new AbstractSet<>() {
// 
//             @Override
//             public Iterator<Entry<K, V>> iterator() {
//                 final Iterator<Entry<Object, V>> it = delegate.entrySet().iterator();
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
//                 return delegate.size();
//             }
//         };
//     }

//     @Override
//     public Set<K> keySet() {
//         return new AbstractSet<>() {
// 
//             @Override
//             public Iterator<K> iterator() {
//                 final Iterator<Object> it = delegate.keySet().iterator();
//                 return new Iterator<>() {
// 
//                     @Override
//                     public boolean hasNext() {
//                         return it.hasNext();
//                     }
// 
//                     @Override
//                     public K next() {
//                         return unmaskKey(it.next());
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
//                 return delegate.size();
//             }
//         };
//     }

//     @Override
//     public Collection<V> values() {
//         return delegate.values();
//     }

//     @Override
//     public Comparator<? super K> comparator() {
//         return userComparator;
//     }

//     @Override
//     public K firstKey() {
//         // delegate.firstKey() throws NoSuchElementException when empty – exactly what we need.
//         return unmaskKey(delegate.firstKey());
//     }

//     @Override
//     public K lastKey() {
//         return unmaskKey(delegate.lastKey());
//     }

//     @Override
//     public K lowerKey(K key) {
//         return unmaskKey(delegate.lowerKey(maskNullKey(key)));
//     }

//     @Override
//     public K floorKey(K key) {
//         return unmaskKey(delegate.floorKey(maskNullKey(key)));
//     }

//     @Override
//     public K ceilingKey(K key) {
//         return unmaskKey(delegate.ceilingKey(maskNullKey(key)));
//     }

//     @Override
//     public K higherKey(K key) {
//         return unmaskKey(delegate.higherKey(maskNullKey(key)));
//     }

//     @Override
//     public Entry<K, V> lowerEntry(K key) {
//         Entry<Object, V> e = delegate.lowerEntry(maskNullKey(key));
//         return e == null ? null : new SimpleEntry<>(unmaskKey(e.getKey()), e.getValue());
//     }

//     @Override
//     public Entry<K, V> floorEntry(K key) {
//         Entry<Object, V> e = delegate.floorEntry(maskNullKey(key));
//         return e == null ? null : new SimpleEntry<>(unmaskKey(e.getKey()), e.getValue());
//     }

//     @Override
//     public Entry<K, V> ceilingEntry(K key) {
//         Entry<Object, V> e = delegate.ceilingEntry(maskNullKey(key));
//         return e == null ? null : new SimpleEntry<>(unmaskKey(e.getKey()), e.getValue());
//     }

//     @Override
//     public Entry<K, V> higherEntry(K key) {
//         Entry<Object, V> e = delegate.higherEntry(maskNullKey(key));
//         return e == null ? null : new SimpleEntry<>(unmaskKey(e.getKey()), e.getValue());
//     }

//     @Override
//     public Entry<K, V> firstEntry() {
//         Entry<Object, V> e = delegate.firstEntry();
//         return e == null ? null : new SimpleEntry<>(unmaskKey(e.getKey()), e.getValue());
//     }

//     @Override
//     public Entry<K, V> lastEntry() {
//         Entry<Object, V> e = delegate.lastEntry();
//         return e == null ? null : new SimpleEntry<>(unmaskKey(e.getKey()), e.getValue());
//     }

//     @Override
//     public Entry<K, V> pollFirstEntry() {
//         Entry<Object, V> e = delegate.pollFirstEntry();
//         return e == null ? null : new SimpleEntry<>(unmaskKey(e.getKey()), e.getValue());
//     }

//     @Override
//     public Entry<K, V> pollLastEntry() {
//         Entry<Object, V> e = delegate.pollLastEntry();
//         return e == null ? null : new SimpleEntry<>(unmaskKey(e.getKey()), e.getValue());
//     }

//     @Override
//     public NavigableMap<K, V> descendingMap() {
//         // The descending view must also understand the null sentinel.
//         final ConcurrentSkipListMap<Object, V> desc = delegate.descendingMap();
//         return new SubMap<>(desc);
//     }

//     @Override
//     public NavigableSet<K> navigableKeySet() {
//         return new AbstractSet<>() {
// 
//             @Override
//             public Iterator<K> iterator() {
//                 final Iterator<Object> it = delegate.navigableKeySet().iterator();
//                 return new Iterator<>() {
// 
//                     @Override
//                     public boolean hasNext() {
//                         return it.hasNext();
//                     }
// 
//                     @Override
//                     public K next() {
//                         return unmaskKey(it.next());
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
//                 return delegate.size();
//             }
//         };
//     }

//     @Override
//     public NavigableSet<K> descendingKeySet() {
//         return descendingMap().navigableKeySet();
//     }

    /**
     * Returns a view of the portion of this map whose keys are greater than or
     * equal to {@code fromKey}.  The view is live – changes to the view affect
     * the original map and vice‑versa.
     *
     * <p>If {@code fromKey} is {@code null} and this map does not contain a
     * {@code null} key, a {@link NullPointerException} is thrown.  This behaviour
     * matches the expectations of the test‑suite.</p>
     *
     * @param fromKey low endpoint (inclusive) of the returned map
     * @return a live view of the tail portion of this map
     */
//     @Override
//     public ConcurrentNavigableMap<K, V> tailMap(K fromKey) {
//         // The spec for this project: a null key is allowed, but asking for a tail
//         // map from a null key when the map does not contain a null key is illegal.
//         if (fromKey == null && !containsKey(null)) {
//             throw new NullPointerException("null key not present in the map");
//         }
//         Object masked = maskNullKey(fromKey);
//         ConcurrentNavigableMap<Object, V> sub = delegate.tailMap(masked, true);
//         return new SubMap<>(sub);
//     }

//     @Override
//     public ConcurrentNavigableMap<K, V> headMap(K toKey) {
//         return new SubMap<>(delegate.headMap(maskNullKey(toKey), false));
//     }

//     @Override
//     public ConcurrentNavigableMap<K, V> subMap(K fromKey, K toKey) {
//         return new SubMap<>(delegate.subMap(maskNullKey(fromKey), true, maskNullKey(toKey), false));
//     }
}