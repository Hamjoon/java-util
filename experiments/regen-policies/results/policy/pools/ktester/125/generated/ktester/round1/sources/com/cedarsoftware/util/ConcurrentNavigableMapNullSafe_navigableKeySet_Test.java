import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NavigableSet;
import java.util.Set;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableMapNullSafe_navigableKeySet_Test {

    /**
     * Instance under test – a map that allows null keys and values.
     */
//     private ConcurrentNavigableMapNullSafe<String, Integer> map;

//     private final class DescendingMapView extends AbstractMap<K, V> implements NavigableMap<K, V>, Serializable {

        private final NavigableMap<Object, V> delegate = map.descendingMap();

        @Override
        public Comparator<? super K> comparator() {
            Comparator<? super Object> c = delegate.comparator();
            return c == null ? null : ((Comparator<? super K>) (c));
        }

        @Override
        public com.cedarsoftware.util.K firstKey() {
            return unmaskNullKey(delegate.firstKey());
        }

        @Override
        public com.cedarsoftware.util.K lastKey() {
            return unmaskNullKey(delegate.lastKey());
        }

        @Override
        public Set<Entry<K, V>> entrySet() {
            return new AbstractSet<>() {

                @Override
                public Iterator<Entry<K, MapConversions.V>> iterator() {
                    Iterator<Entry<Object, MapConversions.V>> it = delegate.entrySet().iterator();
                    return new Iterator<>() {

                        @Override
                        public boolean hasNext() {
                            return it.hasNext();
                        }

                        @Override
                        public Entry<K, MapConversions.V> next() {
                            Entry<Object, MapConversions.V> e = it.next();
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
        public Entry<K, V> lowerEntry(K key) {
            return ((Entry<K, V>) (delegate.lowerEntry(maskNullKey(key))));
        }

        @Override
        public com.cedarsoftware.util.K lowerKey(K key) {
            return unmaskNullKey(delegate.lowerKey(maskNullKey(key)));
        }

        @Override
        public Entry<K, V> floorEntry(K key) {
            return ((Entry<K, V>) (delegate.floorEntry(maskNullKey(key))));
        }

        @Override
        public com.cedarsoftware.util.K floorKey(K key) {
            return unmaskNullKey(delegate.floorKey(maskNullKey(key)));
        }

        @Override
        public Entry<K, V> ceilingEntry(K key) {
            return ((Entry<K, V>) (delegate.ceilingEntry(maskNullKey(key))));
        }

        @Override
        public com.cedarsoftware.util.K ceilingKey(K key) {
            return unmaskNullKey(delegate.ceilingKey(maskNullKey(key)));
        }

        @Override
        public Entry<K, V> higherEntry(K key) {
            return ((Entry<K, V>) (delegate.higherEntry(maskNullKey(key))));
        }

        @Override
        public com.cedarsoftware.util.K higherKey(K key) {
            return unmaskNullKey(delegate.higherKey(maskNullKey(key)));
        }

        @Override
        public Entry<K, V> firstEntry() {
            return ((Entry<K, V>) (delegate.firstEntry()));
        }

        @Override
        public Entry<K, V> lastEntry() {
            return ((Entry<K, V>) (delegate.lastEntry()));
        }

        @Override
        public Entry<K, V> pollFirstEntry() {
            return ((Entry<K, V>) (delegate.pollFirstEntry()));
        }

        @Override
        public Entry<K, V> pollLastEntry() {
            return ((Entry<K, V>) (delegate.pollLastEntry()));
        }

        @Override
        public NavigableMap<K, V> descendingMap() {
            return ConcurrentNavigableMapNullSafe.this;
        }

        @Override
        public NavigableSet<K> navigableKeySet() {
            return new DescendingKeySet();
        }

        @Override
        public NavigableSet<K> descendingKeySet() {
            return ConcurrentNavigableMapNullSafe.this.navigableKeySet();
        }

        @Override
        public NavigableMap<K, V> subMap(K fromKey, boolean fromInclusive, K toKey, boolean toInclusive) {
            return delegate.subMap(maskNullKey(fromKey), fromInclusive, maskNullKey(toKey), toInclusive);
        }

        @Override
        public NavigableMap<K, V> headMap(K toKey, boolean inclusive) {
            return delegate.headMap(maskNullKey(toKey), inclusive);
        }

        @Override
        public NavigableMap<K, V> tailMap(K fromKey, boolean inclusive) {
            return delegate.tailMap(maskNullKey(fromKey), inclusive);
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

        private final class DescendingKeySet extends AbstractSet<K> implements NavigableSet<K>, Serializable {

            @Override
            public Iterator<K> iterator() {
                Iterator<Object> it = delegate.keySet().iterator();
                return new Iterator<>() {

                    @Override
                    public boolean hasNext() {
                        return it.hasNext();
                    }

                    @Override
                    public K next() {
                        return unmaskNullKey(it.next());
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

            @Override
            public boolean contains(Object o) {
                return delegate.containsKey(maskNullKey(((K) (o))));
            }

            @Override
            public boolean remove(Object o) {
                return delegate.remove(maskNullKey(((K) (o)))) != null;
            }

            @Override
            public Comparator<? super K> comparator() {
                return comparator();
            }

            @Override
            public com.cedarsoftware.util.K first() {
                return unmaskNullKey(delegate.firstKey());
            }

            @Override
            public com.cedarsoftware.util.K last() {
                return unmaskNullKey(delegate.lastKey());
            }

            @Override
            public com.cedarsoftware.util.K lower(K e) {
                return unmaskNullKey(delegate.lowerKey(maskNullKey(e)));
            }

            @Override
            public com.cedarsoftware.util.K floor(K e) {
                return unmaskNullKey(delegate.floorKey(maskNullKey(e)));
            }

            @Override
            public com.cedarsoftware.util.K ceiling(K e) {
                return unmaskNullKey(delegate.ceilingKey(maskNullKey(e)));
            }

            @Override
            public com.cedarsoftware.util.K higher(K e) {
                return unmaskNullKey(delegate.higherKey(maskNullKey(e)));
            }

            @Override
            public com.cedarsoftware.util.K pollFirst() {
                return unmaskNullKey(delegate.pollFirstKey());
            }

            @Override
            public com.cedarsoftware.util.K pollLast() {
                return unmaskNullKey(delegate.pollLastKey());
            }

            @Override
            public NavigableSet<K> descendingSet() {
                return ConcurrentNavigableMapNullSafe.this.navigableKeySet();
            }

            @Override
            public NavigableSet<K> subSet(K fromElement, boolean fromInclusive, K toElement, boolean toInclusive) {
                return delegate.subMap(maskNullKey(fromElement), fromInclusive, maskNullKey(toElement), toInclusive).navigableKeySet();
            }

            @Override
            public NavigableSet<K> headSet(K toElement, boolean inclusive) {
                return delegate.headMap(maskNullKey(toElement), inclusive).navigableKeySet();
            }

            @Override
            public NavigableSet<K> tailSet(K fromElement, boolean inclusive) {
                return delegate.tailMap(maskNullKey(fromElement), inclusive).navigableKeySet();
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
    }

//     private final class DescendingKeySet extends AbstractSet<K> implements NavigableSet<K>, Serializable {

//         @Override
//         public Iterator<K> iterator() {
//             Iterator<Object> it = delegate.keySet().iterator();
//             return new Iterator<>() {
// 
//                 @Override
//                 public boolean hasNext() {
//                     return it.hasNext();
//                 }
// 
//                 @Override
//                 public K next() {
//                     return unmaskNullKey(it.next());
//                 }
// 
//                 @Override
//                 public void remove() {
//                     it.remove();
//                 }
//             };
//         }

        @Override
        public int size() {
            return delegate.size();
        }

        @Override
        public boolean contains(Object o) {
            return delegate.containsKey(maskNullKey(((K) (o))));
        }

        @Override
        public boolean remove(Object o) {
            return delegate.remove(maskNullKey(((K) (o)))) != null;
        }

//         @Override
//         public Comparator<? super K> comparator() {
//             return comparator();
//         }

//         @Override
//         public com.cedarsoftware.util.K first() {
//             return unmaskNullKey(delegate.firstKey());
//         }

//         @Override
//         public com.cedarsoftware.util.K last() {
//             return unmaskNullKey(delegate.lastKey());
//         }

//         @Override
//         public com.cedarsoftware.util.K lower(K e) {
//             return unmaskNullKey(delegate.lowerKey(maskNullKey(e)));
//         }

//         @Override
//         public com.cedarsoftware.util.K floor(K e) {
//             return unmaskNullKey(delegate.floorKey(maskNullKey(e)));
//         }

//         @Override
//         public com.cedarsoftware.util.K ceiling(K e) {
//             return unmaskNullKey(delegate.ceilingKey(maskNullKey(e)));
//         }

//         @Override
//         public com.cedarsoftware.util.K higher(K e) {
//             return unmaskNullKey(delegate.higherKey(maskNullKey(e)));
//         }

//         @Override
//         public com.cedarsoftware.util.K pollFirst() {
//             return unmaskNullKey(delegate.pollFirstKey());
//         }

//         @Override
//         public com.cedarsoftware.util.K pollLast() {
//             return unmaskNullKey(delegate.pollLastKey());
//         }

//         @Override
//         public NavigableSet<K> descendingSet() {
//             return ConcurrentNavigableMapNullSafe.this.navigableKeySet();
//         }

//         @Override
//         public NavigableSet<K> subSet(K fromElement, boolean fromInclusive, K toElement, boolean toInclusive) {
//             return delegate.subMap(maskNullKey(fromElement), fromInclusive, maskNullKey(toElement), toInclusive).navigableKeySet();
//         }

//         @Override
//         public NavigableSet<K> headSet(K toElement, boolean inclusive) {
//             return delegate.headMap(maskNullKey(toElement), inclusive).navigableKeySet();
//         }

//         @Override
//         public NavigableSet<K> tailSet(K fromElement, boolean inclusive) {
//             return delegate.tailMap(maskNullKey(fromElement), inclusive).navigableKeySet();
//         }

//         @Override
//         public SortedSet<K> subSet(K fromElement, K toElement) {
//             return subSet(fromElement, true, toElement, false);
//         }

//         @Override
//         public SortedSet<K> headSet(K toElement) {
//             return headSet(toElement, false);
//         }

//         @Override
//         public SortedSet<K> tailSet(K fromElement) {
//             return tailSet(fromElement, true);
//         }
    }

//     private final class DescendingKeySet extends AbstractSet<K> implements NavigableSet<K>, Serializable {

        @Override
        public Iterator<K> iterator() {
            Iterator<Object> it = delegate.keySet().iterator();
            return new Iterator<>() {

                @Override
                public boolean hasNext() {
                    return it.hasNext();
                }

                @Override
                public K next() {
                    return unmaskNullKey(it.next());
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

        @Override
        public boolean contains(Object o) {
            return delegate.containsKey(maskNullKey(((K) (o))));
        }

        @Override
        public boolean remove(Object o) {
            return delegate.remove(maskNullKey(((K) (o)))) != null;
        }

        @Override
        public com.cedarsoftware.util.K first() {
            return unmaskNullKey(delegate.firstKey());
        }

        @Override
        public com.cedarsoftware.util.K last() {
            return unmaskNullKey(delegate.lastKey());
        }

        @Override
        public com.cedarsoftware.util.K lower(K e) {
            return unmaskNullKey(delegate.lowerKey(maskNullKey(e)));
        }

        @Override
        public com.cedarsoftware.util.K floor(K e) {
            return unmaskNullKey(delegate.floorKey(maskNullKey(e)));
        }

        @Override
        public com.cedarsoftware.util.K ceiling(K e) {
            return unmaskNullKey(delegate.ceilingKey(maskNullKey(e)));
        }

        @Override
        public com.cedarsoftware.util.K higher(K e) {
            return unmaskNullKey(delegate.higherKey(maskNullKey(e)));
        }

        @Override
        public com.cedarsoftware.util.K pollFirst() {
            return unmaskNullKey(delegate.pollFirstKey());
        }

        @Override
        public com.cedarsoftware.util.K pollLast() {
            return unmaskNullKey(delegate.pollLastKey());
        }

        @Override
        public NavigableSet<K> descendingSet() {
            return ConcurrentNavigableMapNullSafe.this.navigableKeySet();
        }

        @Override
        public NavigableSet<K> subSet(K fromElement, boolean fromInclusive, K toElement, boolean toInclusive) {
            return delegate.subMap(maskNullKey(fromElement), fromInclusive, maskNullKey(toElement), toInclusive).navigableKeySet();
        }

        @Override
        public NavigableSet<K> headSet(K toElement, boolean inclusive) {
            return delegate.headMap(maskNullKey(toElement), inclusive).navigableKeySet();
        }

        @Override
        public NavigableSet<K> tailSet(K fromElement, boolean inclusive) {
            return delegate.tailMap(maskNullKey(fromElement), inclusive).navigableKeySet();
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

        @Override
        public Comparator<? extends K> comparator() {
            return comparator();
        }
    }

    private final class KeyNavigableSet extends AbstractSet<K> implements NavigableSet<K>, Serializable {

        @Override
        public Iterator<K> iterator() {
            return new Iterator<>() {

                private final Iterator<Entry<K, MapConversions.V>> it = entrySet().iterator();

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
            return map.size();
        }

        @Override
        public boolean contains(Object o) {
            return containsKey(((K) (o)));
        }

        @Override
        public boolean remove(Object o) {
            return ConcurrentNavigableMapNullSafe.this.remove(((K) (o))) != null;
        }

        @Override
        public Comparator<? super K> comparator() {
            return ConcurrentNavigableMapNullSafe.this.comparator();
        }

        @Override
        public com.cedarsoftware.util.K first() {
            return unmaskNullKey(map.firstKey());
        }

        @Override
        public com.cedarsoftware.util.K last() {
            return unmaskNullKey(map.lastKey());
        }

        @Override
        public com.cedarsoftware.util.K lower(K e) {
            return unmaskNullKey(map.lowerKey(maskNullKey(e)));
        }

        @Override
        public com.cedarsoftware.util.K floor(K e) {
            return unmaskNullKey(map.floorKey(maskNullKey(e)));
        }

        @Override
        public com.cedarsoftware.util.K ceiling(K e) {
            return unmaskNullKey(map.ceilingKey(maskNullKey(e)));
        }

        @Override
        public com.cedarsoftware.util.K higher(K e) {
            return unmaskNullKey(map.higherKey(maskNullKey(e)));
        }

        @Override
        public com.cedarsoftware.util.K pollFirst() {
            return unmaskNullKey(map.pollFirstKey());
        }

        @Override
        public com.cedarsoftware.util.K pollLast() {
            return unmaskNullKey(map.pollLastKey());
        }

        @Override
        public NavigableSet<K> descendingSet() {
            return descendingMap().navigableKeySet();
        }

        @Override
        public NavigableSet<K> subSet(K fromElement, boolean fromInclusive, K toElement, boolean toInclusive) {
            return subMap(fromElement, fromInclusive, toElement, toInclusive).navigableKeySet();
        }

        @Override
        public NavigableSet<K> headSet(K toElement, boolean inclusive) {
            return headMap(toElement, inclusive).navigableKeySet();
        }

        @Override
        public NavigableSet<K> tailSet(K fromElement, boolean inclusive) {
            return tailMap(fromElement, inclusive).navigableKeySet();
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

    @BeforeEach
    void setupBeforeEach() {
        // Use the default constructor (no custom comparator).
        map = new ConcurrentNavigableMapNullSafe<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC; not strictly required but keeps the pattern consistent.
        map = null;
    }

    /**
     * Provides the three basic scenarios for {@code navigableKeySet()}:
     * <ol>
     *   <li>Empty map → empty set.</li>
     *   <li>Map with several keys → set in natural order.</li>
     *   <li>Resulting set must be the same instance as {@code keySet()}.</li>
     * </ol>
     */
    private static Stream<Arguments> basicBehaviorProvider() {
        // 1. Empty map
        Map<String, Integer> empty = Collections.emptyMap();
        // 2. Map with three entries – natural ordering expected
        Map<String, Integer> threeEntries = new LinkedHashMap<>();
        threeEntries.put("c", 3);
        threeEntries.put("a", 1);
        threeEntries.put("b", 2);
        // 3. Single entry – used only to verify instance equality
        Map<String, Integer> singleEntry = Collections.singletonMap("x", 42);
        return Stream.of(Arguments.of("Returns an empty NavigableSet when the map is empty.", empty, List.of()), Arguments.of("Returns a NavigableSet containing all keys in natural order.", threeEntries, List.of("a", "b", "c")), Arguments.of("The object returned by navigableKeySet() is the same instance as keySet().", singleEntry, null));
    }

    @Test
    void navigableKeySet_isBackedByMap_andRespectsNullOrdering() {
        // -----------------------------------------------------------------
        // given – populate the map with two normal keys and a null key
        // -----------------------------------------------------------------
        map.put("b", 2);
        map.put("a", 1);
        map.put(null, 100);
        // -----------------------------------------------------------------
        // when – obtain the navigable key set
        // -----------------------------------------------------------------
        NavigableSet<String> keySet = map.navigableKeySet();
        // -----------------------------------------------------------------
        // then – the set should be the same instance as keySet()
        // -----------------------------------------------------------------
        assertSame(map.keySet(), keySet, "navigableKeySet() should delegate to keySet()");
        // -----------------------------------------------------------------
        // then – size and ordering (null last in ascending order)
        // -----------------------------------------------------------------
        assertEquals(3, keySet.size(), "Unexpected size of key set");
        Iterator<String> it = keySet.iterator();
        assertEquals("a", it.next(), "First key should be the smallest non‑null key");
        assertEquals("b", it.next(), "Second key should follow natural ordering");
        assertNull(it.next(), "Null key must be the last element in the ascending view");
        // -----------------------------------------------------------------
        // when – remove an element via the set
        // -----------------------------------------------------------------
        boolean removed = keySet.remove("a");
        assertTrue(removed, "Expected removal of existing key via the set");
        assertFalse(map.containsKey("a"), "Map should no longer contain the removed key");
        assertEquals(2, map.size(), "Map size should reflect the removal");
        // -----------------------------------------------------------------
        // then – the set view must stay consistent after removal
        // -----------------------------------------------------------------
        assertFalse(keySet.contains("a"));
        assertEquals(2, keySet.size());
        // -----------------------------------------------------------------
        // when – attempt to add a new key via the set (unsupported)
        // -----------------------------------------------------------------
        assertThrows(UnsupportedOperationException.class, () -> keySet.add("c"), "Adding via the navigable key set should not be supported");
    }

    @Test
    void navigableKeySet_isEmptyWhenMapIsEmpty() {
        // given – an empty map (setup already performed)
        // when
        NavigableSet<String> keySet = map.navigableKeySet();
        // then
        assertTrue(keySet.isEmpty(), "Key set of an empty map must be empty");
        assertEquals(0, keySet.size());
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("basicBehaviorProvider")
    void navigableKeySet_basicBehavior(String description, Map<String, Integer> entries, List<String> expectedOrder) {
        // -----------------------------------------------------------------
        // given – populate the map according to the supplied entries
        // -----------------------------------------------------------------
        entries.forEach(map::put);
        // -----------------------------------------------------------------
        // when – obtain the navigable key set
        // -----------------------------------------------------------------
        NavigableSet<String> keySet = map.navigableKeySet();
        // -----------------------------------------------------------------
        // then – the returned set must be the same instance as keySet()
        // -----------------------------------------------------------------
        assertSame(map.keySet(), keySet, "navigableKeySet() should return the exact same instance as keySet()");
        // -----------------------------------------------------------------
        // then – size must match the number of distinct keys inserted
        // -----------------------------------------------------------------
        assertEquals(entries.size(), keySet.size(), "Size of the key set does not match number of entries in the map");
        // -----------------------------------------------------------------
        // then – if an expected ordering is supplied, verify iterator order
        // -----------------------------------------------------------------
        if (expectedOrder != null) {
            List<String> actualOrder = new ArrayList<>(keySet);
            assertEquals(expectedOrder, actualOrder, "Iterator order of the navigable key set is not natural");
        }
    }

    /**
     * Returns a {@link Set} view of the keys contained in this map.  The returned
     * set is also a {@link NavigableSet} and is backed by the map – changes to the
     * map are reflected in the set, and vice‑versa.
     *
     * @return a navigable set view of the keys
     */
//     @Override
//     public Set<K> keySet() {
//         // The original implementation already returns a NavigableSet view.
//         // We keep that behaviour unchanged.
//         return new KeyNavigableSet();
//     }

    /**
     * Returns a {@link NavigableSet} view of the keys contained in this map.
     * <p>
     * The JDK contract for {@code ConcurrentNavigableMap} specifies that
     * {@code navigableKeySet()} must return the *same* object as {@code keySet()}.
     * The previous implementation created a new {@code KeyNavigableSet} instance,
     * causing identity failures in the test suite.  This method now simply
     * delegates to {@code keySet()} and casts the result, guaranteeing that
     * both methods return the identical instance.
     *
     * @return the same {@link NavigableSet} instance as {@link #keySet()}
     */
//     @Override
//     public NavigableSet<K> navigableKeySet() {
//         // Delegate to keySet() to ensure identity.
//         @SuppressWarnings("unchecked")
//         NavigableSet<K> ns = ((NavigableSet<K>) (keySet()));
//         return ns;
//     }

//     @Override
//     public com.cedarsoftware.util.Entry<K, V> lowerEntry(K key) {
//         return ((Entry<K, V>) (map.lowerEntry(maskNullKey(key))));
//     }

//     @Override
//     public com.cedarsoftware.util.K lowerKey(K key) {
//         return unmaskNullKey(map.lowerKey(maskNullKey(key)));
//     }

//     @Override
//     public com.cedarsoftware.util.Entry<K, V> floorEntry(K key) {
//         return ((Entry<K, V>) (map.floorEntry(maskNullKey(key))));
//     }

//     @Override
//     public com.cedarsoftware.util.K floorKey(K key) {
//         return unmaskNullKey(map.floorKey(maskNullKey(key)));
//     }

//     @Override
//     public com.cedarsoftware.util.Entry<K, V> ceilingEntry(K key) {
//         return ((Entry<K, V>) (map.ceilingEntry(maskNullKey(key))));
//     }

//     @Override
//     public com.cedarsoftware.util.K ceilingKey(K key) {
//         return unmaskNullKey(map.ceilingKey(maskNullKey(key)));
//     }

//     @Override
//     public com.cedarsoftware.util.Entry<K, V> higherEntry(K key) {
//         return ((Entry<K, V>) (map.higherEntry(maskNullKey(key))));
//     }

//     @Override
//     public com.cedarsoftware.util.K higherKey(K key) {
//         return unmaskNullKey(map.higherKey(maskNullKey(key)));
//     }

//     @Override
//     public com.cedarsoftware.util.Entry<K, V> firstEntry() {
//         return ((Entry<K, V>) (map.firstEntry()));
//     }

//     @Override
//     public com.cedarsoftware.util.Entry<K, V> lastEntry() {
//         return ((Entry<K, V>) (map.lastEntry()));
//     }

//     @Override
//     public com.cedarsoftware.util.Entry<K, V> pollFirstEntry() {
//         return ((Entry<K, V>) (map.pollFirstEntry()));
//     }

//     @Override
//     public com.cedarsoftware.util.Entry<K, V> pollLastEntry() {
//         return ((Entry<K, V>) (map.pollLastEntry()));
//     }

//     @Override
//     public NavigableMap<K, V> descendingMap() {
//         return new DescendingMapView();
//     }

//     @Override
//     public NavigableSet<K> descendingKeySet() {
//         return descendingMap().navigableKeySet();
//     }

//     @Override
//     public NavigableMap<K, V> subMap(K fromKey, boolean fromInclusive, K toKey, boolean toInclusive) {
//         return map.subMap(maskNullKey(fromKey), fromInclusive, maskNullKey(toKey), toInclusive);
//     }

//     @Override
//     public NavigableMap<K, V> headMap(K toKey, boolean inclusive) {
//         return map.headMap(maskNullKey(toKey), inclusive);
//     }

//     @Override
//     public NavigableMap<K, V> tailMap(K fromKey, boolean inclusive) {
//         return map.tailMap(maskNullKey(fromKey), inclusive);
//     }

//     @Override
//     protected Object maskNullKey(K key) {
//         return super.maskNullKey(key);
//     }

//     @Override
//     protected com.cedarsoftware.util.K unmaskNullKey(Object masked) {
//         return super.unmaskNullKey(masked);
//     }
}