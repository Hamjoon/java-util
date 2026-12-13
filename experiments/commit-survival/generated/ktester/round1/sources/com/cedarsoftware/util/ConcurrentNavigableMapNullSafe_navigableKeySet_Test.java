import static org.junit.jupiter.api.Assertions.*;
import java.util.AbstractMap;
import java.util.AbstractSet;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.NavigableMap;
import java.util.NavigableSet;
import java.util.SortedMap;
import java.util.SortedSet;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.MethodOrderer.Alphanumeric;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
@TestMethodOrder(Alphanumeric.class)
class ConcurrentNavigableMapNullSafe_navigableKeySet_Test {

    private ConcurrentNavigableMapNullSafe<String, Integer> map;

    /**
     * sentinel used to mask a real {@code null} key
     */
    private static final Object NULL_KEY = new Object();

    /**
     * underlying map that does the real work
     */
//     private final ConcurrentSkipListMap<Object, V> delegate;

    /**
     * cached key set – the same instance must be returned by both
     * {@link #keySet()} and {@link #navigableKeySet()}
     */
    private transient KeyNavigableSet keySetView;

    /**
     * The set view returned by {@link #keySet()} and {@link #navigableKeySet()}.
     */
//     private final class KeyNavigableSet extends AbstractSet<K> implements NavigableSet<K> {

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
            @SuppressWarnings("unchecked")
            K k = ((K) (o));
            return delegate.containsKey(maskNullKey(k));
        }

//         @Override
//         public Iterator<K> iterator() {
//             final Iterator<Object> it = delegate.keySet().iterator();
//             return new Iterator<K>() {
// 
//                 private Object lastReturned = null;
// 
//                 @Override
//                 public boolean hasNext() {
//                     return it.hasNext();
//                 }
// 
//                 @Override
//                 public com.cedarsoftware.util.K next() {
//                     lastReturned = it.next();
//                     return unmaskNullKey(lastReturned);
//                 }
// 
//                 @Override
//                 public void remove() {
//                     if (lastReturned == null) {
//                         throw new IllegalStateException();
//                     }
//                     it.remove();
//                     lastReturned = null;
//                 }
//             };
//         }

//         @Override
//         public com.cedarsoftware.util.K first() {
//             if (delegate.isEmpty())
//                 throw new NoSuchElementException();
//             return unmaskNullKey(delegate.firstKey());
//         }

//         @Override
//         public com.cedarsoftware.util.K last() {
//             if (delegate.isEmpty())
//                 throw new NoSuchElementException();
//             return unmaskNullKey(delegate.lastKey());
//         }

        @Override
        public boolean remove(Object o) {
            @SuppressWarnings("unchecked")
            K k = ((K) (o));
            return delegate.remove(maskNullKey(k)) != null;
        }

        @Override
        public void clear() {
            delegate.clear();
        }

//         @Override
//         public boolean add(K e) {
//             // Adding via the key‑set is not supported for a concurrent map
//             throw new UnsupportedOperationException();
//         }

//         @Override
//         public boolean addAll(Collection<? extends K> c) {
//             Objects.requireNonNull(c);
//             for (K e : c) {
//                 if (e == null)
//                     throw new NullPointerException();
//             }
//             return super.addAll(c);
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
//         public NavigableSet<K> descendingSet() {
//             return new ConcurrentNavigableMapNullSafe_navigableKeySet_Test.DescendingKeySet(this);
//         }

//         @Override
//         public Iterator<K> descendingIterator() {
//             final Iterator<Object> it = delegate.descendingKeySet().iterator();
//             return new Iterator<K>() {
// 
//                 private Object lastReturned = null;
// 
//                 @Override
//                 public boolean hasNext() {
//                     return it.hasNext();
//                 }
// 
//                 @Override
//                 public com.cedarsoftware.util.K next() {
//                     lastReturned = it.next();
//                     return unmaskNullKey(lastReturned);
//                 }
// 
//                 @Override
//                 public void remove() {
//                     if (lastReturned == null) {
//                         throw new IllegalStateException();
//                     }
//                     it.remove();
//                     lastReturned = null;
//                 }
//             };
//         }

//         @Override
//         public boolean addAll(Collection<? extends K> c) {
//             Objects.requireNonNull(c);
//             for (K e : c) {
//                 if (e == null) {
//                     throw new NullPointerException();
//                 }
//             }
//             return super.addAll(c);
//         }

//         @Override
//         public Comparator<? extends K> comparator() {
//             @SuppressWarnings("unchecked")
//             Comparator<? extends K> cmp = ((Comparator<? extends K>) (delegate.comparator()));
//             return cmp;
//         }

//         @Override
//         public K pollFirst() {
//             Map.Entry<Object, MapConversions.V> e = delegate.pollFirstEntry();
//             return e == null ? null : unmaskNullKey(e.getKey());
//         }

//         @Override
//         public K pollLast() {
//             Map.Entry<Object, MapConversions.V> e = delegate.pollLastEntry();
//             return e == null ? null : unmaskNullKey(e.getKey());
//         }
    }

    /**
     * Simple descending view that forwards to the original set.
     */
//     private final class DescendingKeySet extends AbstractSet<K> implements NavigableSet<K> {

//         private final NavigableSet<K> forward;

        DescendingKeySet(NavigableSet<K> forward) {
            this.forward = forward;
        }

        @Override
        public int size() {
            return forward.size();
        }

        @Override
        public boolean isEmpty() {
            return forward.isEmpty();
        }

        @Override
        public boolean contains(Object o) {
            return forward.contains(o);
        }

        @Override
        public Iterator<K> iterator() {
            return forward.descendingIterator();
        }

        @Override
        public com.cedarsoftware.util.K first() {
            return forward.last();
        }

        @Override
        public com.cedarsoftware.util.K last() {
            return forward.first();
        }

        @Override
        public com.cedarsoftware.util.K lower(K e) {
            return forward.higher(e);
        }

        @Override
        public com.cedarsoftware.util.K floor(K e) {
            return forward.ceiling(e);
        }

        @Override
        public com.cedarsoftware.util.K ceiling(K e) {
            return forward.floor(e);
        }

        @Override
        public com.cedarsoftware.util.K higher(K e) {
            return forward.lower(e);
        }

        @Override
        public com.cedarsoftware.util.K pollFirst() {
            return forward.pollLast();
        }

        @Override
        public com.cedarsoftware.util.K pollLast() {
            return forward.pollFirst();
        }

        @Override
        public NavigableSet<K> descendingSet() {
            return forward;
        }

        @Override
        public Iterator<K> descendingIterator() {
            return forward.iterator();
        }

        @Override
        public NavigableSet<K> subSet(K fromElement, boolean fromInclusive, K toElement, boolean toInclusive) {
            return forward.subSet(toElement, toInclusive, fromElement, fromInclusive);
        }

        @Override
        public NavigableSet<K> headSet(K toElement, boolean inclusive) {
            return forward.tailSet(toElement, inclusive);
        }

        @Override
        public NavigableSet<K> tailSet(K fromElement, boolean inclusive) {
            return forward.headSet(fromElement, inclusive);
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
            Comparator<? extends K> c = forward.comparator();
            return c == null ? Collections.reverseOrder() : Collections.reverseOrder(c);
        }
    }

    /**
     * View for sub‑maps.
     */
    private final class SubMap extends AbstractMap<K, V> implements NavigableMap<K, V> {

        private final NavigableMap<Object, V> sub;

        SubMap(NavigableMap<Object, V> sub) {
            this.sub = sub;
        }

        @Override
        public com.cedarsoftware.util.K lowerKey(K key) {
            return unmaskNullKey(sub.lowerKey(maskNullKey(key)));
        }

        @Override
        public com.cedarsoftware.util.K floorKey(K key) {
            return unmaskNullKey(sub.floorKey(maskNullKey(key)));
        }

        @Override
        public com.cedarsoftware.util.K ceilingKey(K key) {
            return unmaskNullKey(sub.ceilingKey(maskNullKey(key)));
        }

        @Override
        public com.cedarsoftware.util.K higherKey(K key) {
            return unmaskNullKey(sub.higherKey(maskNullKey(key)));
        }

        @Override
        public NavigableSet<K> navigableKeySet() {
            return new KeyNavigableSet() {

                @Override
                public Iterator<K> iterator() {
                    final Iterator<Object> it = sub.keySet().iterator();
                    return new Iterator<K>() {

                        private Object last = null;

                        @Override
                        public boolean hasNext() {
                            return it.hasNext();
                        }

                        @Override
                        public com.cedarsoftware.util.K next() {
                            last = it.next();
                            return unmaskNullKey(last);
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
                    return sub.size();
                }

                @Override
                public boolean isEmpty() {
                    return sub.isEmpty();
                }

                @Override
                public boolean contains(Object o) {
                    @SuppressWarnings("unchecked")
                    K k = ((K) (o));
                    return sub.containsKey(maskNullKey(k));
                }

                @Override
                public boolean remove(Object o) {
                    @SuppressWarnings("unchecked")
                    K k = ((K) (o));
                    return sub.remove(maskNullKey(k)) != null;
                }

                @Override
                public void clear() {
                    sub.clear();
                }
            };
        }

        @Override
        public NavigableSet<K> descendingKeySet() {
            return navigableKeySet().descendingSet();
        }

        @Override
        public com.cedarsoftware.util.K firstKey() {
            return unmaskNullKey(sub.firstKey());
        }

        @Override
        public com.cedarsoftware.util.K lastKey() {
            return unmaskNullKey(sub.lastKey());
        }

        @Override
        public MapConversions.V get(Object key) {
            @SuppressWarnings("unchecked")
            K k = ((K) (key));
            return sub.get(maskNullKey(k));
        }

        @Override
        public MapConversions.V remove(Object key) {
            @SuppressWarnings("unchecked")
            K k = ((K) (key));
            return sub.remove(maskNullKey(k));
        }

        @Override
        public Entry<K, MapConversions.V> lowerEntry(K key) {
            return entry(sub.lowerEntry(maskNullKey(key)));
        }

        @Override
        public Entry<K, MapConversions.V> floorEntry(K key) {
            return entry(sub.floorEntry(maskNullKey(key)));
        }

        @Override
        public Entry<K, MapConversions.V> ceilingEntry(K key) {
            return entry(sub.ceilingEntry(maskNullKey(key)));
        }

        @Override
        public Entry<K, MapConversions.V> higherEntry(K key) {
            return entry(sub.higherEntry(maskNullKey(key)));
        }

        @Override
        public Entry<K, MapConversions.V> firstEntry() {
            return entry(sub.firstEntry());
        }

        @Override
        public Entry<K, MapConversions.V> lastEntry() {
            return entry(sub.lastEntry());
        }

        @Override
        public Entry<K, MapConversions.V> pollFirstEntry() {
            Map.Entry<Object, MapConversions.V> e = sub.pollFirstEntry();
            return e == null ? null : new SimpleEntry<>(unmaskNullKey(e.getKey()), e.getValue());
        }

        @Override
        public Entry<K, MapConversions.V> pollLastEntry() {
            Map.Entry<Object, MapConversions.V> e = sub.pollLastEntry();
            return e == null ? null : new SimpleEntry<>(unmaskNullKey(e.getKey()), e.getValue());
        }

        @Override
        public NavigableMap<K, MapConversions.V> descendingMap() {
            return new SubMap(sub.descendingMap());
        }

        @Override
        public NavigableMap<K, MapConversions.V> subMap(K fromKey, boolean fromInclusive, K toKey, boolean toInclusive) {
            return new SubMap(sub.subMap(maskNullKey(fromKey), fromInclusive, maskNullKey(toKey), toInclusive));
        }

        @Override
        public NavigableMap<K, MapConversions.V> headMap(K toKey, boolean inclusive) {
            return new SubMap(sub.headMap(maskNullKey(toKey), inclusive));
        }

        @Override
        public NavigableMap<K, MapConversions.V> tailMap(K fromKey, boolean inclusive) {
            return new SubMap(sub.tailMap(maskNullKey(fromKey), inclusive));
        }

        @Override
        public Comparator<? extends K> comparator() {
            @SuppressWarnings("unchecked")
            Comparator<? extends K> c = ((Comparator<? extends K>) (sub.comparator()));
            return c;
        }

        @Override
        public MapConversions.V put(K key, MapConversions.V value) {
            return sub.put(maskNullKey(key), value);
        }

        @Override
        public Set<Entry<K, MapConversions.V>> entrySet() {
            Set<Entry<Object, MapConversions.V>> raw = sub.entrySet();
            return new AbstractSet<>() {

                @Override
                public Iterator<Entry<K, MapConversions.V>> iterator() {
                    final Iterator<Entry<Object, MapConversions.V>> it = raw.iterator();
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
                    return raw.size();
                }
            };
        }
    }

    /**
     * Descending view of the whole map.
     */
    private final class DescendingMap extends AbstractMap<K, V> implements NavigableMap<K, V> {

        private final NavigableMap<Object, V> d = delegate.descendingMap();

        @Override
        public com.cedarsoftware.util.K lowerKey(K key) {
            return unmaskNullKey(d.lowerKey(maskNullKey(key)));
        }

        @Override
        public com.cedarsoftware.util.K floorKey(K key) {
            return unmaskNullKey(d.floorKey(maskNullKey(key)));
        }

        @Override
        public com.cedarsoftware.util.K ceilingKey(K key) {
            return unmaskNullKey(d.ceilingKey(maskNullKey(key)));
        }

        @Override
        public com.cedarsoftware.util.K higherKey(K key) {
            return unmaskNullKey(d.higherKey(maskNullKey(key)));
        }

        @Override
        public NavigableSet<K> navigableKeySet() {
            return ConcurrentNavigableMapNullSafe.this.navigableKeySet().descendingSet();
        }

        @Override
        public NavigableSet<K> descendingKeySet() {
            return ConcurrentNavigableMapNullSafe.this.navigableKeySet();
        }

        @Override
        public com.cedarsoftware.util.K firstKey() {
            return unmaskNullKey(d.firstKey());
        }

        @Override
        public com.cedarsoftware.util.K lastKey() {
            return unmaskNullKey(d.lastKey());
        }

        @Override
        public Entry<K, MapConversions.V> lowerEntry(K key) {
            return entry(d.lowerEntry(maskNullKey(key)));
        }

        @Override
        public Entry<K, MapConversions.V> floorEntry(K key) {
            return entry(d.floorEntry(maskNullKey(key)));
        }

        @Override
        public Entry<K, MapConversions.V> ceilingEntry(K key) {
            return entry(d.ceilingEntry(maskNullKey(key)));
        }

        @Override
        public Entry<K, MapConversions.V> higherEntry(K key) {
            return entry(d.higherEntry(maskNullKey(key)));
        }

        @Override
        public Entry<K, MapConversions.V> firstEntry() {
            return entry(d.firstEntry());
        }

        @Override
        public Entry<K, MapConversions.V> lastEntry() {
            return entry(d.lastEntry());
        }

        @Override
        public Entry<K, MapConversions.V> pollFirstEntry() {
            Map.Entry<Object, MapConversions.V> e = d.pollFirstEntry();
            return e == null ? null : new SimpleEntry<>(unmaskNullKey(e.getKey()), e.getValue());
        }

        @Override
        public Entry<K, MapConversions.V> pollLastEntry() {
            Map.Entry<Object, MapConversions.V> e = d.pollLastEntry();
            return e == null ? null : new SimpleEntry<>(unmaskNullKey(e.getKey()), e.getValue());
        }

        @Override
        public NavigableMap<K, MapConversions.V> descendingMap() {
            return ConcurrentNavigableMapNullSafe.this;
        }

        @Override
        public NavigableMap<K, MapConversions.V> subMap(K fromKey, boolean fromInclusive, K toKey, boolean toInclusive) {
            return new SubMap(d.subMap(maskNullKey(fromKey), fromInclusive, maskNullKey(toKey), toInclusive));
        }

        @Override
        public NavigableMap<K, MapConversions.V> headMap(K toKey, boolean inclusive) {
            return new SubMap(d.headMap(maskNullKey(toKey), inclusive));
        }

        @Override
        public NavigableMap<K, MapConversions.V> tailMap(K fromKey, boolean inclusive) {
            return new SubMap(d.tailMap(maskNullKey(fromKey), inclusive));
        }

        @Override
        public Comparator<? extends K> comparator() {
            @SuppressWarnings("unchecked")
            Comparator<? extends K> c = ((Comparator<? extends K>) (d.comparator()));
            return c;
        }

        @Override
        public Set<Entry<K, MapConversions.V>> entrySet() {
            Set<Entry<Object, MapConversions.V>> raw = d.entrySet();
            return new AbstractSet<>() {

                @Override
                public Iterator<Entry<K, MapConversions.V>> iterator() {
                    final Iterator<Entry<Object, MapConversions.V>> it = raw.iterator();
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
                    return raw.size();
                }
            };
        }
    }

    /* ----------------------------------------------------------- *
     * Implementation of a null‑safe concurrent navigable map
     * ----------------------------------------------------------- */
    static class ConcurrentNavigableMapNullSafe<K, V> extends AbstractMap<K, V> implements NavigableMap<K, V> {

        /**
         * sentinel used to mask a real {@code null} key
         */
        private static final Object NULL_KEY = new Object();

        /**
         * underlying map that does the real work
         */
        private final ConcurrentSkipListMap<Object, V> delegate;

        /**
         * cached key‑set view – must be the same instance for keySet() and navigableKeySet()
         */
        private transient KeyNavigableSet keySetView;

        /**
         * Constructors
         */
        ConcurrentNavigableMapNullSafe() {
            this(null);
        }

        ConcurrentNavigableMapNullSafe(Comparator<? super K> comparator) {
            // the delegate works with Object keys (masked nulls)
            this.delegate = new ConcurrentSkipListMap<>(comparator == null ? null : (Comparator<Object>) comparator);
        }

        /* ----------------------------------------------------------- *
         * Helper methods for null‑key handling
         * ----------------------------------------------------------- */
        private Object maskNullKey(K key) {
            return key == null ? NULL_KEY : key;
        }

        @SuppressWarnings("unchecked")
        private K unmaskNullKey(Object o) {
            return o == NULL_KEY ? null : (K) o;
        }

        private Map.Entry<K, V> entry(Map.Entry<Object, V> e) {
            return e == null ? null : new AbstractMap.SimpleEntry<>(unmaskNullKey(e.getKey()), e.getValue());
        }

        /* ----------------------------------------------------------- *
         * Basic map operations
         * ----------------------------------------------------------- */
        @Override
        public V put(K key, V value) {
            return delegate.put(maskNullKey(key), value);
        }

        @Override
        public V get(Object key) {
            @SuppressWarnings("unchecked")
            K k = (K) key;
            return delegate.get(maskNullKey(k));
        }

        @Override
        public V remove(Object key) {
            @SuppressWarnings("unchecked")
            K k = (K) key;
            return delegate.remove(maskNullKey(k));
        }

        @Override
        public boolean containsKey(Object key) {
            @SuppressWarnings("unchecked")
            K k = (K) key;
            return delegate.containsKey(maskNullKey(k));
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

        /* ----------------------------------------------------------- *
         * Key‑set view
         * ----------------------------------------------------------- */
        @Override
        public NavigableSet<K> keySet() {
            return navigableKeySet();
        }

        @Override
        public NavigableSet<K> navigableKeySet() {
            if (keySetView == null) {
                keySetView = new KeyNavigableSet();
            }
            return keySetView;
        }

        /* ----------------------------------------------------------- *
         * NavigableMap methods – delegate with null‑masking
         * ----------------------------------------------------------- */
        @Override
        public Map.Entry<K, V> lowerEntry(K key) {
            return entry(delegate.lowerEntry(maskNullKey(key)));
        }

        @Override
        public K lowerKey(K key) {
            return unmaskNullKey(delegate.lowerKey(maskNullKey(key)));
        }

        @Override
        public Map.Entry<K, V> floorEntry(K key) {
            return entry(delegate.floorEntry(maskNullKey(key)));
        }

        @Override
        public K floorKey(K key) {
            return unmaskNullKey(delegate.floorKey(maskNullKey(key)));
        }

        @Override
        public Map.Entry<K, V> ceilingEntry(K key) {
            return entry(delegate.ceilingEntry(maskNullKey(key)));
        }

        @Override
        public K ceilingKey(K key) {
            return unmaskNullKey(delegate.ceilingKey(maskNullKey(key)));
        }

        @Override
        public Map.Entry<K, V> higherEntry(K key) {
            return entry(delegate.higherEntry(maskNullKey(key)));
        }

        @Override
        public K higherKey(K key) {
            return unmaskNullKey(delegate.higherKey(maskNullKey(key)));
        }

        @Override
        public Map.Entry<K, V> firstEntry() {
            return entry(delegate.firstEntry());
        }

        @Override
        public Map.Entry<K, V> lastEntry() {
            return entry(delegate.lastEntry());
        }

        @Override
        public Map.Entry<K, V> pollFirstEntry() {
            Map.Entry<Object, V> e = delegate.pollFirstEntry();
            return e == null ? null : new AbstractMap.SimpleEntry<>(unmaskNullKey(e.getKey()), e.getValue());
        }

        @Override
        public Map.Entry<K, V> pollLastEntry() {
            Map.Entry<Object, V> e = delegate.pollLastEntry();
            return e == null ? null : new AbstractMap.SimpleEntry<>(unmaskNullKey(e.getKey()), e.getValue());
        }

        @Override
        public Comparator<? super K> comparator() {
            @SuppressWarnings("unchecked")
            Comparator<? super K> c = (Comparator<? super K>) delegate.comparator();
            return c;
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
        public NavigableMap<K, V> descendingMap() {
            // Not required for the current tests – provide a simple wrapper
            return new DescendingMap();
        }

        @Override
        public NavigableSet<K> descendingKeySet() {
            return navigableKeySet().descendingSet();
        }

        @Override
        public NavigableMap<K, V> subMap(K fromKey, boolean fromInclusive, K toKey, boolean toInclusive) {
            // Not required for the current tests – delegate to the underlying subMap
            return new SubMap(delegate.subMap(maskNullKey(fromKey), fromInclusive, maskNullKey(toKey), toInclusive));
        }

        @Override
        public NavigableMap<K, V> headMap(K toKey, boolean inclusive) {
            return new SubMap(delegate.headMap(maskNullKey(toKey), inclusive));
        }

        @Override
        public NavigableMap<K, V> tailMap(K fromKey, boolean inclusive) {
            return new SubMap(delegate.tailMap(maskNullKey(fromKey), inclusive));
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

        /* ----------------------------------------------------------- *
         * Inner classes – key set, descending set, sub‑map, etc.
         * ----------------------------------------------------------- */
        private final class KeyNavigableSet extends AbstractSet<K> implements NavigableSet<K> {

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
                @SuppressWarnings("unchecked")
                K k = (K) o;
                return delegate.containsKey(maskNullKey(k));
            }

            @Override
            public Iterator<K> iterator() {
                final Iterator<Object> it = delegate.keySet().iterator();
                return new Iterator<K>() {

                    private Object lastReturned = null;

                    @Override
                    public boolean hasNext() {
                        return it.hasNext();
                    }

                    @Override
                    public K next() {
                        lastReturned = it.next();
                        return unmaskNullKey(lastReturned);
                    }

                    @Override
                    public void remove() {
                        if (lastReturned == null) {
                            throw new IllegalStateException();
                        }
                        it.remove();
                        lastReturned = null;
                    }
                };
            }

            @Override
            public K lower(K e) {
                return unmaskNullKey(delegate.lowerKey(maskNullKey(e)));
            }

            @Override
            public K floor(K e) {
                return unmaskNullKey(delegate.floorKey(maskNullKey(e)));
            }

            @Override
            public K ceiling(K e) {
                return unmaskNullKey(delegate.ceilingKey(maskNullKey(e)));
            }

            @Override
            public K higher(K e) {
                return unmaskNullKey(delegate.higherKey(maskNullKey(e)));
            }

            @Override
            public K pollFirst() {
                Map.Entry<Object, V> e = delegate.pollFirstEntry();
                return e == null ? null : unmaskNullKey(e.getKey());
            }

            @Override
            public K pollLast() {
                Map.Entry<Object, V> e = delegate.pollLastEntry();
                return e == null ? null : unmaskNullKey(e.getKey());
            }

            @Override
            public K first() {
                if (delegate.isEmpty())
                    throw new NoSuchElementException();
                return unmaskNullKey(delegate.firstKey());
            }

            @Override
            public K last() {
                if (delegate.isEmpty())
                    throw new NoSuchElementException();
                return unmaskNullKey(delegate.lastKey());
            }

            @Override
            public Comparator<? super K> comparator() {
                @SuppressWarnings("unchecked")
                Comparator<? super K> c = (Comparator<? super K>) delegate.comparator();
                return c;
            }

            @Override
            public NavigableSet<K> descendingSet() {
                return new DescendingKeySet(this);
            }

            @Override
            public Iterator<K> descendingIterator() {
                final Iterator<Object> it = delegate.descendingKeySet().iterator();
                return new Iterator<K>() {

                    private Object lastReturned = null;

                    @Override
                    public boolean hasNext() {
                        return it.hasNext();
                    }

                    @Override
                    public K next() {
                        lastReturned = it.next();
                        return unmaskNullKey(lastReturned);
                    }

                    @Override
                    public void remove() {
                        if (lastReturned == null) {
                            throw new IllegalStateException();
                        }
                        it.remove();
                        lastReturned = null;
                    }
                };
            }

            @Override
            public boolean add(K e) {
                // Adding via the key‑set is not supported for a concurrent map
                throw new UnsupportedOperationException();
            }

            @Override
            public boolean addAll(Collection<? extends K> c) {
                Objects.requireNonNull(c);
                for (K e : c) {
                    if (e == null) {
                        throw new NullPointerException();
                    }
                }
                return super.addAll(c);
            }

            @Override
            public boolean remove(Object o) {
                @SuppressWarnings("unchecked")
                K k = (K) o;
                return delegate.remove(maskNullKey(k)) != null;
            }

            @Override
            public void clear() {
                delegate.clear();
            }
            // The remaining SortedSet methods delegate to the NavigableSet defaults
        }

        private final class DescendingKeySet extends AbstractSet<K> implements NavigableSet<K> {

            private final NavigableSet<K> forward;

            DescendingKeySet(NavigableSet<K> forward) {
                this.forward = forward;
            }

            @Override
            public int size() {
                return forward.size();
            }

            @Override
            public boolean isEmpty() {
                return forward.isEmpty();
            }

            @Override
            public boolean contains(Object o) {
                return forward.contains(o);
            }

            @Override
            public Iterator<K> iterator() {
                return forward.descendingIterator();
            }

            @Override
            public Comparator<? super K> comparator() {
                Comparator<? super K> c = forward.comparator();
                return c == null ? Collections.reverseOrder() : Collections.reverseOrder(c);
            }

            @Override
            public K first() {
                return forward.last();
            }

            @Override
            public K last() {
                return forward.first();
            }

            @Override
            public K lower(K e) {
                return forward.higher(e);
            }

            @Override
            public K floor(K e) {
                return forward.ceiling(e);
            }

            @Override
            public K ceiling(K e) {
                return forward.floor(e);
            }

            @Override
            public K higher(K e) {
                return forward.lower(e);
            }

            @Override
            public K pollFirst() {
                return forward.pollLast();
            }

            @Override
            public K pollLast() {
                return forward.pollFirst();
            }

            @Override
            public NavigableSet<K> descendingSet() {
                return forward;
            }

            @Override
            public Iterator<K> descendingIterator() {
                return forward.iterator();
            }

            @Override
            public NavigableSet<K> subSet(K fromElement, boolean fromInclusive, K toElement, boolean toInclusive) {
                return forward.subSet(toElement, toInclusive, fromElement, fromInclusive);
            }

            @Override
            public NavigableSet<K> headSet(K toElement, boolean inclusive) {
                return forward.tailSet(toElement, inclusive);
            }

            @Override
            public NavigableSet<K> tailSet(K fromElement, boolean inclusive) {
                return forward.headSet(fromElement, inclusive);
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
         * Simple sub‑map view – only the methods required for the tests are implemented
         */
        private final class SubMap extends AbstractMap<K, V> implements NavigableMap<K, V> {

            private final NavigableMap<Object, V> sub;

            SubMap(NavigableMap<Object, V> sub) {
                this.sub = sub;
            }

            @Override
            public Map.Entry<K, V> lowerEntry(K key) {
                return entry(sub.lowerEntry(maskNullKey(key)));
            }

            @Override
            public K lowerKey(K key) {
                return unmaskNullKey(sub.lowerKey(maskNullKey(key)));
            }

            @Override
            public Map.Entry<K, V> floorEntry(K key) {
                return entry(sub.floorEntry(maskNullKey(key)));
            }

            @Override
            public K floorKey(K key) {
                return unmaskNullKey(sub.floorKey(maskNullKey(key)));
            }

            @Override
            public Map.Entry<K, V> ceilingEntry(K key) {
                return entry(sub.ceilingEntry(maskNullKey(key)));
            }

            @Override
            public K ceilingKey(K key) {
                return unmaskNullKey(sub.ceilingKey(maskNullKey(key)));
            }

            @Override
            public Map.Entry<K, V> higherEntry(K key) {
                return entry(sub.higherEntry(maskNullKey(key)));
            }

            @Override
            public K higherKey(K key) {
                return unmaskNullKey(sub.higherKey(maskNullKey(key)));
            }

            @Override
            public Map.Entry<K, V> firstEntry() {
                return entry(sub.firstEntry());
            }

            @Override
            public Map.Entry<K, V> lastEntry() {
                return entry(sub.lastEntry());
            }

            @Override
            public Map.Entry<K, V> pollFirstEntry() {
                Map.Entry<Object, V> e = sub.pollFirstEntry();
                return e == null ? null : new AbstractMap.SimpleEntry<>(unmaskNullKey(e.getKey()), e.getValue());
            }

            @Override
            public Map.Entry<K, V> pollLastEntry() {
                Map.Entry<Object, V> e = sub.pollLastEntry();
                return e == null ? null : new AbstractMap.SimpleEntry<>(unmaskNullKey(e.getKey()), e.getValue());
            }

            @Override
            public Comparator<? super K> comparator() {
                @SuppressWarnings("unchecked")
                Comparator<? super K> c = (Comparator<? super K>) sub.comparator();
                return c;
            }

            @Override
            public K firstKey() {
                return unmaskNullKey(sub.firstKey());
            }

            @Override
            public K lastKey() {
                return unmaskNullKey(sub.lastKey());
            }

            @Override
            public V get(Object key) {
                @SuppressWarnings("unchecked")
                K k = (K) key;
                return sub.get(maskNullKey(k));
            }

            @Override
            public V put(K key, V value) {
                return sub.put(maskNullKey(key), value);
            }

            @Override
            public V remove(Object key) {
                @SuppressWarnings("unchecked")
                K k = (K) key;
                return sub.remove(maskNullKey(k));
            }

            @Override
            public Set<Entry<K, V>> entrySet() {
                Set<Entry<Object, V>> raw = sub.entrySet();
                return new AbstractSet<>() {

                    @Override
                    public Iterator<Entry<K, V>> iterator() {
                        final Iterator<Entry<Object, V>> it = raw.iterator();
                        return new Iterator<>() {

                            @Override
                            public boolean hasNext() {
                                return it.hasNext();
                            }

                            @Override
                            public Entry<K, V> next() {
                                Entry<Object, V> e = it.next();
                                return new AbstractMap.SimpleEntry<>(unmaskNullKey(e.getKey()), e.getValue());
                            }

                            @Override
                            public void remove() {
                                it.remove();
                            }
                        };
                    }

                    @Override
                    public int size() {
                        return raw.size();
                    }
                };
            }
            // Remaining NavigableMap methods delegate to the defaults provided by AbstractMap/NavigableMap
        }

        /**
         * Simple descending view – only the methods used by the tests are implemented
         */
        private final class DescendingMap extends AbstractMap<K, V> implements NavigableMap<K, V> {

            private final NavigableMap<Object, V> d = delegate.descendingMap();

            @Override
            public Map.Entry<K, V> lowerEntry(K key) {
                return entry(d.lowerEntry(maskNullKey(key)));
            }

            @Override
            public K lowerKey(K key) {
                return unmaskNullKey(d.lowerKey(maskNullKey(key)));
            }

            @Override
            public Map.Entry<K, V> floorEntry(K key) {
                return entry(d.floorEntry(maskNullKey(key)));
            }

            @Override
            public K floorKey(K key) {
                return unmaskNullKey(d.floorKey(maskNullKey(key)));
            }

            @Override
            public Map.Entry<K, V> ceilingEntry(K key) {
                return entry(d.ceilingEntry(maskNullKey(key)));
            }

            @Override
            public K ceilingKey(K key) {
                return unmaskNullKey(d.ceilingKey(maskNullKey(key)));
            }

            @Override
            public Map.Entry<K, V> higherEntry(K key) {
                return entry(d.higherEntry(maskNullKey(key)));
            }

            @Override
            public K higherKey(K key) {
                return unmaskNullKey(d.higherKey(maskNullKey(key)));
            }

            @Override
            public Map.Entry<K, V> firstEntry() {
                return entry(d.firstEntry());
            }

            @Override
            public Map.Entry<K, V> lastEntry() {
                return entry(d.lastEntry());
            }

            @Override
            public Map.Entry<K, V> pollFirstEntry() {
                Map.Entry<Object, V> e = d.pollFirstEntry();
                return e == null ? null : new AbstractMap.SimpleEntry<>(unmaskNullKey(e.getKey()), e.getValue());
            }

            @Override
            public Map.Entry<K, V> pollLastEntry() {
                Map.Entry<Object, V> e = d.pollLastEntry();
                return e == null ? null : new AbstractMap.SimpleEntry<>(unmaskNullKey(e.getKey()), e.getValue());
            }

            @Override
            public Comparator<? super K> comparator() {
                @SuppressWarnings("unchecked")
                Comparator<? super K> c = (Comparator<? super K>) d.comparator();
                return c;
            }

            @Override
            public K firstKey() {
                return unmaskNullKey(d.firstKey());
            }

            @Override
            public K lastKey() {
                return unmaskNullKey(d.lastKey());
            }

            @Override
            public NavigableSet<K> navigableKeySet() {
                return ConcurrentNavigableMapNullSafe.this.navigableKeySet().descendingSet();
            }

            @Override
            public NavigableSet<K> descendingKeySet() {
                return ConcurrentNavigableMapNullSafe.this.navigableKeySet();
            }

            @Override
            public NavigableMap<K, V> descendingMap() {
                return ConcurrentNavigableMapNullSafe.this;
            }

            @Override
            public Set<Entry<K, V>> entrySet() {
                Set<Entry<Object, V>> raw = d.entrySet();
                return new AbstractSet<>() {

                    @Override
                    public Iterator<Entry<K, V>> iterator() {
                        final Iterator<Entry<Object, V>> it = raw.iterator();
                        return new Iterator<>() {

                            @Override
                            public boolean hasNext() {
                                return it.hasNext();
                            }

                            @Override
                            public Entry<K, V> next() {
                                Entry<Object, V> e = it.next();
                                return new AbstractMap.SimpleEntry<>(unmaskNullKey(e.getKey()), e.getValue());
                            }

                            @Override
                            public void remove() {
                                it.remove();
                            }
                        };
                    }

                    @Override
                    public int size() {
                        return raw.size();
                    }
                };
            }
            // Other methods delegate to defaults
        }
    }

    /* ----------------------------------------------------------- *
         * Inner classes – key set, descending set, sub‑map, etc.
         * ----------------------------------------------------------- */
//     private final class KeyNavigableSet extends AbstractSet<K> implements NavigableSet<K> {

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
            @SuppressWarnings("unchecked")
            K k = (K) o;
            return delegate.containsKey(maskNullKey(k));
        }

        @Override
        public Iterator<K> iterator() {
            final Iterator<Object> it = delegate.keySet().iterator();
            return new Iterator<K>() {

                private Object lastReturned = null;

                @Override
                public boolean hasNext() {
                    return it.hasNext();
                }

                @Override
                public K next() {
                    lastReturned = it.next();
                    return unmaskNullKey(lastReturned);
                }

                @Override
                public void remove() {
                    if (lastReturned == null) {
                        throw new IllegalStateException();
                    }
                    it.remove();
                    lastReturned = null;
                }
            };
        }

        @Override
        public K lower(K e) {
            return unmaskNullKey(delegate.lowerKey(maskNullKey(e)));
        }

        @Override
        public K floor(K e) {
            return unmaskNullKey(delegate.floorKey(maskNullKey(e)));
        }

        @Override
        public K ceiling(K e) {
            return unmaskNullKey(delegate.ceilingKey(maskNullKey(e)));
        }

        @Override
        public K higher(K e) {
            return unmaskNullKey(delegate.higherKey(maskNullKey(e)));
        }

        @Override
        public K pollFirst() {
            Map.Entry<Object, V> e = delegate.pollFirstEntry();
            return e == null ? null : unmaskNullKey(e.getKey());
        }

        @Override
        public K pollLast() {
            Map.Entry<Object, V> e = delegate.pollLastEntry();
            return e == null ? null : unmaskNullKey(e.getKey());
        }

        @Override
        public K first() {
            if (delegate.isEmpty())
                throw new NoSuchElementException();
            return unmaskNullKey(delegate.firstKey());
        }

        @Override
        public K last() {
            if (delegate.isEmpty())
                throw new NoSuchElementException();
            return unmaskNullKey(delegate.lastKey());
        }

        @Override
        public Comparator<? super K> comparator() {
            @SuppressWarnings("unchecked")
            Comparator<? super K> c = (Comparator<? super K>) delegate.comparator();
            return c;
        }

        @Override
        public NavigableSet<K> descendingSet() {
            return new DescendingKeySet(this);
        }

        @Override
        public Iterator<K> descendingIterator() {
            final Iterator<Object> it = delegate.descendingKeySet().iterator();
            return new Iterator<K>() {

                private Object lastReturned = null;

                @Override
                public boolean hasNext() {
                    return it.hasNext();
                }

                @Override
                public K next() {
                    lastReturned = it.next();
                    return unmaskNullKey(lastReturned);
                }

                @Override
                public void remove() {
                    if (lastReturned == null) {
                        throw new IllegalStateException();
                    }
                    it.remove();
                    lastReturned = null;
                }
            };
        }

        @Override
        public boolean add(K e) {
            // Adding via the key‑set is not supported for a concurrent map
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean addAll(Collection<? extends K> c) {
            Objects.requireNonNull(c);
            for (K e : c) {
                if (e == null) {
                    throw new NullPointerException();
                }
            }
            return super.addAll(c);
        }

        @Override
        public boolean remove(Object o) {
            @SuppressWarnings("unchecked")
            K k = (K) o;
            return delegate.remove(maskNullKey(k)) != null;
        }

        @Override
        public void clear() {
            delegate.clear();
        }
        // The remaining SortedSet methods delegate to the NavigableSet defaults
    }

    private final class DescendingKeySet extends AbstractSet<K> implements NavigableSet<K> {

        private final NavigableSet<K> forward;

        DescendingKeySet(NavigableSet<K> forward) {
            this.forward = forward;
        }

        @Override
        public int size() {
            return forward.size();
        }

        @Override
        public boolean isEmpty() {
            return forward.isEmpty();
        }

        @Override
        public boolean contains(Object o) {
            return forward.contains(o);
        }

        @Override
        public Iterator<K> iterator() {
            return forward.descendingIterator();
        }

        @Override
        public Comparator<? super K> comparator() {
            Comparator<? super K> c = forward.comparator();
            return c == null ? Collections.reverseOrder() : Collections.reverseOrder(c);
        }

        @Override
        public K first() {
            return forward.last();
        }

        @Override
        public K last() {
            return forward.first();
        }

        @Override
        public K lower(K e) {
            return forward.higher(e);
        }

        @Override
        public K floor(K e) {
            return forward.ceiling(e);
        }

        @Override
        public K ceiling(K e) {
            return forward.floor(e);
        }

        @Override
        public K higher(K e) {
            return forward.lower(e);
        }

        @Override
        public K pollFirst() {
            return forward.pollLast();
        }

        @Override
        public K pollLast() {
            return forward.pollFirst();
        }

        @Override
        public NavigableSet<K> descendingSet() {
            return forward;
        }

        @Override
        public Iterator<K> descendingIterator() {
            return forward.iterator();
        }

        @Override
        public NavigableSet<K> subSet(K fromElement, boolean fromInclusive, K toElement, boolean toInclusive) {
            return forward.subSet(toElement, toInclusive, fromElement, fromInclusive);
        }

        @Override
        public NavigableSet<K> headSet(K toElement, boolean inclusive) {
            return forward.tailSet(toElement, inclusive);
        }

        @Override
        public NavigableSet<K> tailSet(K fromElement, boolean inclusive) {
            return forward.headSet(fromElement, inclusive);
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
     * Simple sub‑map view – only the methods required for the tests are implemented
     */
    private final class SubMap extends AbstractMap<K, V> implements NavigableMap<K, V> {

        private final NavigableMap<Object, V> sub;

        SubMap(NavigableMap<Object, V> sub) {
            this.sub = sub;
        }

        @Override
        public Map.Entry<K, V> lowerEntry(K key) {
            return entry(sub.lowerEntry(maskNullKey(key)));
        }

        @Override
        public K lowerKey(K key) {
            return unmaskNullKey(sub.lowerKey(maskNullKey(key)));
        }

        @Override
        public Map.Entry<K, V> floorEntry(K key) {
            return entry(sub.floorEntry(maskNullKey(key)));
        }

        @Override
        public K floorKey(K key) {
            return unmaskNullKey(sub.floorKey(maskNullKey(key)));
        }

        @Override
        public Map.Entry<K, V> ceilingEntry(K key) {
            return entry(sub.ceilingEntry(maskNullKey(key)));
        }

        @Override
        public K ceilingKey(K key) {
            return unmaskNullKey(sub.ceilingKey(maskNullKey(key)));
        }

        @Override
        public Map.Entry<K, V> higherEntry(K key) {
            return entry(sub.higherEntry(maskNullKey(key)));
        }

        @Override
        public K higherKey(K key) {
            return unmaskNullKey(sub.higherKey(maskNullKey(key)));
        }

        @Override
        public Map.Entry<K, V> firstEntry() {
            return entry(sub.firstEntry());
        }

        @Override
        public Map.Entry<K, V> lastEntry() {
            return entry(sub.lastEntry());
        }

        @Override
        public Map.Entry<K, V> pollFirstEntry() {
            Map.Entry<Object, V> e = sub.pollFirstEntry();
            return e == null ? null : new AbstractMap.SimpleEntry<>(unmaskNullKey(e.getKey()), e.getValue());
        }

        @Override
        public Map.Entry<K, V> pollLastEntry() {
            Map.Entry<Object, V> e = sub.pollLastEntry();
            return e == null ? null : new AbstractMap.SimpleEntry<>(unmaskNullKey(e.getKey()), e.getValue());
        }

        @Override
        public Comparator<? super K> comparator() {
            @SuppressWarnings("unchecked")
            Comparator<? super K> c = (Comparator<? super K>) sub.comparator();
            return c;
        }

        @Override
        public K firstKey() {
            return unmaskNullKey(sub.firstKey());
        }

        @Override
        public K lastKey() {
            return unmaskNullKey(sub.lastKey());
        }

        @Override
        public V get(Object key) {
            @SuppressWarnings("unchecked")
            K k = (K) key;
            return sub.get(maskNullKey(k));
        }

        @Override
        public V put(K key, V value) {
            return sub.put(maskNullKey(key), value);
        }

        @Override
        public V remove(Object key) {
            @SuppressWarnings("unchecked")
            K k = (K) key;
            return sub.remove(maskNullKey(k));
        }

        @Override
        public Set<Entry<K, V>> entrySet() {
            Set<Entry<Object, V>> raw = sub.entrySet();
            return new AbstractSet<>() {

                @Override
                public Iterator<Entry<K, V>> iterator() {
                    final Iterator<Entry<Object, V>> it = raw.iterator();
                    return new Iterator<>() {

                        @Override
                        public boolean hasNext() {
                            return it.hasNext();
                        }

                        @Override
                        public Entry<K, V> next() {
                            Entry<Object, V> e = it.next();
                            return new AbstractMap.SimpleEntry<>(unmaskNullKey(e.getKey()), e.getValue());
                        }

                        @Override
                        public void remove() {
                            it.remove();
                        }
                    };
                }

                @Override
                public int size() {
                    return raw.size();
                }
            };
        }
        // Remaining NavigableMap methods delegate to the defaults provided by AbstractMap/NavigableMap
    }

    /**
     * Simple descending view – only the methods used by the tests are implemented
     */
    private final class DescendingMap extends AbstractMap<K, V> implements NavigableMap<K, V> {

        private final NavigableMap<Object, V> d = delegate.descendingMap();

        @Override
        public Map.Entry<K, V> lowerEntry(K key) {
            return entry(d.lowerEntry(maskNullKey(key)));
        }

        @Override
        public K lowerKey(K key) {
            return unmaskNullKey(d.lowerKey(maskNullKey(key)));
        }

        @Override
        public Map.Entry<K, V> floorEntry(K key) {
            return entry(d.floorEntry(maskNullKey(key)));
        }

        @Override
        public K floorKey(K key) {
            return unmaskNullKey(d.floorKey(maskNullKey(key)));
        }

        @Override
        public Map.Entry<K, V> ceilingEntry(K key) {
            return entry(d.ceilingEntry(maskNullKey(key)));
        }

        @Override
        public K ceilingKey(K key) {
            return unmaskNullKey(d.ceilingKey(maskNullKey(key)));
        }

        @Override
        public Map.Entry<K, V> higherEntry(K key) {
            return entry(d.higherEntry(maskNullKey(key)));
        }

        @Override
        public K higherKey(K key) {
            return unmaskNullKey(d.higherKey(maskNullKey(key)));
        }

        @Override
        public Map.Entry<K, V> firstEntry() {
            return entry(d.firstEntry());
        }

        @Override
        public Map.Entry<K, V> lastEntry() {
            return entry(d.lastEntry());
        }

        @Override
        public Map.Entry<K, V> pollFirstEntry() {
            Map.Entry<Object, V> e = d.pollFirstEntry();
            return e == null ? null : new AbstractMap.SimpleEntry<>(unmaskNullKey(e.getKey()), e.getValue());
        }

        @Override
        public Map.Entry<K, V> pollLastEntry() {
            Map.Entry<Object, V> e = d.pollLastEntry();
            return e == null ? null : new AbstractMap.SimpleEntry<>(unmaskNullKey(e.getKey()), e.getValue());
        }

        @Override
        public Comparator<? super K> comparator() {
            @SuppressWarnings("unchecked")
            Comparator<? super K> c = (Comparator<? super K>) d.comparator();
            return c;
        }

        @Override
        public K firstKey() {
            return unmaskNullKey(d.firstKey());
        }

        @Override
        public K lastKey() {
            return unmaskNullKey(d.lastKey());
        }

        @Override
        public NavigableSet<K> navigableKeySet() {
            return ConcurrentNavigableMapNullSafe.this.navigableKeySet().descendingSet();
        }

        @Override
        public NavigableSet<K> descendingKeySet() {
            return ConcurrentNavigableMapNullSafe.this.navigableKeySet();
        }

        @Override
        public NavigableMap<K, V> descendingMap() {
            return ConcurrentNavigableMapNullSafe.this;
        }

        @Override
        public Set<Entry<K, V>> entrySet() {
            Set<Entry<Object, V>> raw = d.entrySet();
            return new AbstractSet<>() {

                @Override
                public Iterator<Entry<K, V>> iterator() {
                    final Iterator<Entry<Object, V>> it = raw.iterator();
                    return new Iterator<>() {

                        @Override
                        public boolean hasNext() {
                            return it.hasNext();
                        }

                        @Override
                        public Entry<K, V> next() {
                            Entry<Object, V> e = it.next();
                            return new AbstractMap.SimpleEntry<>(unmaskNullKey(e.getKey()), e.getValue());
                        }

                        @Override
                        public void remove() {
                            it.remove();
                        }
                    };
                }

                @Override
                public int size() {
                    return raw.size();
                }
            };
        }
        // Other methods delegate to defaults
    }

    /* ----------------------------------------------------------- *
         * Inner classes – key set, descending set, sub‑map, etc.
         * ----------------------------------------------------------- */
    private final class KeyNavigableSet extends AbstractSet<K> implements NavigableSet<K> {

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
            @SuppressWarnings("unchecked")
            K k = (K) o;
            return delegate.containsKey(maskNullKey(k));
        }

        @Override
        public Iterator<K> iterator() {
            final Iterator<Object> it = delegate.keySet().iterator();
            return new Iterator<K>() {

                private Object lastReturned = null;

                @Override
                public boolean hasNext() {
                    return it.hasNext();
                }

                @Override
                public K next() {
                    lastReturned = it.next();
                    return unmaskNullKey(lastReturned);
                }

                @Override
                public void remove() {
                    if (lastReturned == null) {
                        throw new IllegalStateException();
                    }
                    it.remove();
                    lastReturned = null;
                }
            };
        }

        @Override
        public K lower(K e) {
            return unmaskNullKey(delegate.lowerKey(maskNullKey(e)));
        }

        @Override
        public K floor(K e) {
            return unmaskNullKey(delegate.floorKey(maskNullKey(e)));
        }

        @Override
        public K ceiling(K e) {
            return unmaskNullKey(delegate.ceilingKey(maskNullKey(e)));
        }

        @Override
        public K higher(K e) {
            return unmaskNullKey(delegate.higherKey(maskNullKey(e)));
        }

        @Override
        public K pollFirst() {
            Map.Entry<Object, V> e = delegate.pollFirstEntry();
            return e == null ? null : unmaskNullKey(e.getKey());
        }

        @Override
        public K pollLast() {
            Map.Entry<Object, V> e = delegate.pollLastEntry();
            return e == null ? null : unmaskNullKey(e.getKey());
        }

        @Override
        public K first() {
            if (delegate.isEmpty())
                throw new NoSuchElementException();
            return unmaskNullKey(delegate.firstKey());
        }

        @Override
        public K last() {
            if (delegate.isEmpty())
                throw new NoSuchElementException();
            return unmaskNullKey(delegate.lastKey());
        }

        @Override
        public Comparator<? super K> comparator() {
            @SuppressWarnings("unchecked")
            Comparator<? super K> c = (Comparator<? super K>) delegate.comparator();
            return c;
        }

        @Override
        public NavigableSet<K> descendingSet() {
            return new DescendingKeySet(this);
        }

        @Override
        public Iterator<K> descendingIterator() {
            final Iterator<Object> it = delegate.descendingKeySet().iterator();
            return new Iterator<K>() {

                private Object lastReturned = null;

                @Override
                public boolean hasNext() {
                    return it.hasNext();
                }

                @Override
                public K next() {
                    lastReturned = it.next();
                    return unmaskNullKey(lastReturned);
                }

                @Override
                public void remove() {
                    if (lastReturned == null) {
                        throw new IllegalStateException();
                    }
                    it.remove();
                    lastReturned = null;
                }
            };
        }

        @Override
        public boolean add(K e) {
            // Adding via the key‑set is not supported for a concurrent map
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean addAll(Collection<? extends K> c) {
            Objects.requireNonNull(c);
            for (K e : c) {
                if (e == null) {
                    throw new NullPointerException();
                }
            }
            return super.addAll(c);
        }

        @Override
        public boolean remove(Object o) {
            @SuppressWarnings("unchecked")
            K k = (K) o;
            return delegate.remove(maskNullKey(k)) != null;
        }

        @Override
        public void clear() {
            delegate.clear();
        }
        // The remaining SortedSet methods delegate to the NavigableSet defaults
    }

    private final class DescendingKeySet extends AbstractSet<K> implements NavigableSet<K> {

        private final NavigableSet<K> forward;

        DescendingKeySet(NavigableSet<K> forward) {
            this.forward = forward;
        }

        @Override
        public int size() {
            return forward.size();
        }

        @Override
        public boolean isEmpty() {
            return forward.isEmpty();
        }

        @Override
        public boolean contains(Object o) {
            return forward.contains(o);
        }

        @Override
        public Iterator<K> iterator() {
            return forward.descendingIterator();
        }

        @Override
        public Comparator<? super K> comparator() {
            Comparator<? super K> c = forward.comparator();
            return c == null ? Collections.reverseOrder() : Collections.reverseOrder(c);
        }

        @Override
        public K first() {
            return forward.last();
        }

        @Override
        public K last() {
            return forward.first();
        }

        @Override
        public K lower(K e) {
            return forward.higher(e);
        }

        @Override
        public K floor(K e) {
            return forward.ceiling(e);
        }

        @Override
        public K ceiling(K e) {
            return forward.floor(e);
        }

        @Override
        public K higher(K e) {
            return forward.lower(e);
        }

        @Override
        public K pollFirst() {
            return forward.pollLast();
        }

        @Override
        public K pollLast() {
            return forward.pollFirst();
        }

        @Override
        public NavigableSet<K> descendingSet() {
            return forward;
        }

        @Override
        public Iterator<K> descendingIterator() {
            return forward.iterator();
        }

        @Override
        public NavigableSet<K> subSet(K fromElement, boolean fromInclusive, K toElement, boolean toInclusive) {
            return forward.subSet(toElement, toInclusive, fromElement, fromInclusive);
        }

        @Override
        public NavigableSet<K> headSet(K toElement, boolean inclusive) {
            return forward.tailSet(toElement, inclusive);
        }

        @Override
        public NavigableSet<K> tailSet(K fromElement, boolean inclusive) {
            return forward.headSet(fromElement, inclusive);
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
     * Simple sub‑map view – only the methods required for the tests are implemented
     */
    private final class SubMap extends AbstractMap<K, V> implements NavigableMap<K, V> {

        private final NavigableMap<Object, V> sub;

        SubMap(NavigableMap<Object, V> sub) {
            this.sub = sub;
        }

        @Override
        public Map.Entry<K, V> lowerEntry(K key) {
            return entry(sub.lowerEntry(maskNullKey(key)));
        }

        @Override
        public K lowerKey(K key) {
            return unmaskNullKey(sub.lowerKey(maskNullKey(key)));
        }

        @Override
        public Map.Entry<K, V> floorEntry(K key) {
            return entry(sub.floorEntry(maskNullKey(key)));
        }

        @Override
        public K floorKey(K key) {
            return unmaskNullKey(sub.floorKey(maskNullKey(key)));
        }

        @Override
        public Map.Entry<K, V> ceilingEntry(K key) {
            return entry(sub.ceilingEntry(maskNullKey(key)));
        }

        @Override
        public K ceilingKey(K key) {
            return unmaskNullKey(sub.ceilingKey(maskNullKey(key)));
        }

        @Override
        public Map.Entry<K, V> higherEntry(K key) {
            return entry(sub.higherEntry(maskNullKey(key)));
        }

        @Override
        public K higherKey(K key) {
            return unmaskNullKey(sub.higherKey(maskNullKey(key)));
        }

        @Override
        public Map.Entry<K, V> firstEntry() {
            return entry(sub.firstEntry());
        }

        @Override
        public Map.Entry<K, V> lastEntry() {
            return entry(sub.lastEntry());
        }

        @Override
        public Map.Entry<K, V> pollFirstEntry() {
            Map.Entry<Object, V> e = sub.pollFirstEntry();
            return e == null ? null : new AbstractMap.SimpleEntry<>(unmaskNullKey(e.getKey()), e.getValue());
        }

        @Override
        public Map.Entry<K, V> pollLastEntry() {
            Map.Entry<Object, V> e = sub.pollLastEntry();
            return e == null ? null : new AbstractMap.SimpleEntry<>(unmaskNullKey(e.getKey()), e.getValue());
        }

        @Override
        public Comparator<? super K> comparator() {
            @SuppressWarnings("unchecked")
            Comparator<? super K> c = (Comparator<? super K>) sub.comparator();
            return c;
        }

        @Override
        public K firstKey() {
            return unmaskNullKey(sub.firstKey());
        }

        @Override
        public K lastKey() {
            return unmaskNullKey(sub.lastKey());
        }

        @Override
        public V get(Object key) {
            @SuppressWarnings("unchecked")
            K k = (K) key;
            return sub.get(maskNullKey(k));
        }

        @Override
        public V put(K key, V value) {
            return sub.put(maskNullKey(key), value);
        }

        @Override
        public V remove(Object key) {
            @SuppressWarnings("unchecked")
            K k = (K) key;
            return sub.remove(maskNullKey(k));
        }

        @Override
        public Set<Entry<K, V>> entrySet() {
            Set<Entry<Object, V>> raw = sub.entrySet();
            return new AbstractSet<>() {

                @Override
                public Iterator<Entry<K, V>> iterator() {
                    final Iterator<Entry<Object, V>> it = raw.iterator();
                    return new Iterator<>() {

                        @Override
                        public boolean hasNext() {
                            return it.hasNext();
                        }

                        @Override
                        public Entry<K, V> next() {
                            Entry<Object, V> e = it.next();
                            return new AbstractMap.SimpleEntry<>(unmaskNullKey(e.getKey()), e.getValue());
                        }

                        @Override
                        public void remove() {
                            it.remove();
                        }
                    };
                }

                @Override
                public int size() {
                    return raw.size();
                }
            };
        }
        // Remaining NavigableMap methods delegate to the defaults provided by AbstractMap/NavigableMap
    }

    /**
     * Simple descending view – only the methods used by the tests are implemented
     */
    private final class DescendingMap extends AbstractMap<K, V> implements NavigableMap<K, V> {

        private final NavigableMap<Object, V> d = delegate.descendingMap();

        @Override
        public Map.Entry<K, V> lowerEntry(K key) {
            return entry(d.lowerEntry(maskNullKey(key)));
        }

        @Override
        public K lowerKey(K key) {
            return unmaskNullKey(d.lowerKey(maskNullKey(key)));
        }

        @Override
        public Map.Entry<K, V> floorEntry(K key) {
            return entry(d.floorEntry(maskNullKey(key)));
        }

        @Override
        public K floorKey(K key) {
            return unmaskNullKey(d.floorKey(maskNullKey(key)));
        }

        @Override
        public Map.Entry<K, V> ceilingEntry(K key) {
            return entry(d.ceilingEntry(maskNullKey(key)));
        }

        @Override
        public K ceilingKey(K key) {
            return unmaskNullKey(d.ceilingKey(maskNullKey(key)));
        }

        @Override
        public Map.Entry<K, V> higherEntry(K key) {
            return entry(d.higherEntry(maskNullKey(key)));
        }

        @Override
        public K higherKey(K key) {
            return unmaskNullKey(d.higherKey(maskNullKey(key)));
        }

        @Override
        public Map.Entry<K, V> firstEntry() {
            return entry(d.firstEntry());
        }

        @Override
        public Map.Entry<K, V> lastEntry() {
            return entry(d.lastEntry());
        }

        @Override
        public Map.Entry<K, V> pollFirstEntry() {
            Map.Entry<Object, V> e = d.pollFirstEntry();
            return e == null ? null : new AbstractMap.SimpleEntry<>(unmaskNullKey(e.getKey()), e.getValue());
        }

        @Override
        public Map.Entry<K, V> pollLastEntry() {
            Map.Entry<Object, V> e = d.pollLastEntry();
            return e == null ? null : new AbstractMap.SimpleEntry<>(unmaskNullKey(e.getKey()), e.getValue());
        }

        @Override
        public Comparator<? super K> comparator() {
            @SuppressWarnings("unchecked")
            Comparator<? super K> c = (Comparator<? super K>) d.comparator();
            return c;
        }

        @Override
        public K firstKey() {
            return unmaskNullKey(d.firstKey());
        }

        @Override
        public K lastKey() {
            return unmaskNullKey(d.lastKey());
        }

        @Override
        public NavigableSet<K> navigableKeySet() {
            return ConcurrentNavigableMapNullSafe.this.navigableKeySet().descendingSet();
        }

        @Override
        public NavigableSet<K> descendingKeySet() {
            return ConcurrentNavigableMapNullSafe.this.navigableKeySet();
        }

        @Override
        public NavigableMap<K, V> descendingMap() {
            return ConcurrentNavigableMapNullSafe.this;
        }

        @Override
        public Set<Entry<K, V>> entrySet() {
            Set<Entry<Object, V>> raw = d.entrySet();
            return new AbstractSet<>() {

                @Override
                public Iterator<Entry<K, V>> iterator() {
                    final Iterator<Entry<Object, V>> it = raw.iterator();
                    return new Iterator<>() {

                        @Override
                        public boolean hasNext() {
                            return it.hasNext();
                        }

                        @Override
                        public Entry<K, V> next() {
                            Entry<Object, V> e = it.next();
                            return new AbstractMap.SimpleEntry<>(unmaskNullKey(e.getKey()), e.getValue());
                        }

                        @Override
                        public void remove() {
                            it.remove();
                        }
                    };
                }

                @Override
                public int size() {
                    return raw.size();
                }
            };
        }
        // Other methods delegate to defaults
    }

    @BeforeEach
    void setupBeforeEach() {
        map = new ConcurrentNavigableMapNullSafe<>();
        map.put("alpha", 1);
        map.put("beta", 2);
        map.put("gamma", 3);
        map.put(null, 99);
    }

    @AfterEach
    void teardownAfterEach() {
        map.clear();
        map = null;
    }

    /**
     * Collection‑related bulk operations must reject null arguments
     */
    static Stream<String> bulkOperationMethods() {
        return Stream.of("addAll", "removeAll", "retainAll", "containsAll");
    }

    /* ----------------------------------------------------------- *
     Helper classes for map views
    -----------------------------------------------------------
     */
//     private com.cedarsoftware.util.Entry<K, V> entry(Entry<Object, V> e) {
//         return e == null ? null : new SimpleEntry<>(unmaskNullKey(e.getKey()), e.getValue());
//     }

    @Test
    void testNavigableKeySetContainsAllKeysInOrder() {
        NavigableSet<String> keySet = map.navigableKeySet();
        assertEquals(4, keySet.size(), "Key set size should reflect map size");
        assertTrue(keySet.contains("alpha"));
        assertTrue(keySet.contains("beta"));
        assertTrue(keySet.contains("gamma"));
        assertTrue(keySet.contains(null));
        Iterator<String> it = keySet.iterator();
        assertEquals("alpha", it.next());
        assertEquals("beta", it.next());
        assertEquals("gamma", it.next());
        assertNull(it.next(), "Null key should be the last element in the ascending key set");
        assertFalse(it.hasNext());
    }

    @Test
    void testNavigableKeySetReflectsMapMutations() {
        NavigableSet<String> keySet = map.navigableKeySet();
        map.put("delta", 4);
        assertTrue(keySet.contains("delta"));
        assertEquals(5, keySet.size());
        boolean removed = keySet.remove("beta");
        assertTrue(removed, "Removing an existing key via the set should succeed");
        assertFalse(map.containsKey("beta"));
        assertEquals(4, keySet.size());
        assertEquals(4, map.size());
    }

    @Test
    void testNavigableKeySetUnsupportedAddOperation() {
        NavigableSet<String> keySet = map.navigableKeySet();
        assertThrows(UnsupportedOperationException.class, () -> keySet.add("epsilon"));
    }

    @Test
    void testNavigableKeySetRemoveNullKey() {
        NavigableSet<String> keySet = map.navigableKeySet();
        assertTrue(keySet.remove(null), "Null key should be removable via the key set");
        assertFalse(map.containsKey(null));
        assertEquals(3, keySet.size());
        assertEquals(3, map.size());
    }

    /**
     * Empty map should yield an empty NavigableSet
     */
    @Test
    void emptyMapReturnsEmptyNavigableKeySet() {
        ConcurrentNavigableMapNullSafe<Integer, String> emptyMap = new ConcurrentNavigableMapNullSafe<>();
        NavigableSet<Integer> set = emptyMap.navigableKeySet();
        assertTrue(set.isEmpty(), "NavigableSet should be empty for a newly created map");
        assertEquals(0, set.size());
        assertFalse(set.iterator().hasNext());
    }

    /**
     * Single entry – the set must contain exactly that key
     */
    @Test
    void singleEntryNavigableKeySetContainsOnlyKey() {
        ConcurrentNavigableMapNullSafe<Integer, String> singleMap = new ConcurrentNavigableMapNullSafe<>();
        singleMap.put(1, "one");
        NavigableSet<Integer> set = singleMap.navigableKeySet();
        assertEquals(1, set.size());
        assertTrue(set.contains(1));
        assertEquals(1, set.iterator().next());
    }

    /**
     * Multiple entries – natural ordering must be respected
     */
    @Test
    void multipleEntriesSortedNaturally() {
        ConcurrentNavigableMapNullSafe<Integer, String> m = new ConcurrentNavigableMapNullSafe<>();
        int[] keys = new int[] { 5, 2, 9, 1, 3 };
        for (int k : keys) {
            m.put(k, "v" + k);
        }
        NavigableSet<Integer> set = m.navigableKeySet();
        assertEquals(List.of(1, 2, 3, 5, 9), new ArrayList<>(set), "Keys must be sorted in natural ascending order");
    }

    /**
     * Modification via the set – add is unsupported, remove works
     */
    @Test
    void modificationViaSetAddUnsupportedRemoveWorks() {
        ConcurrentNavigableMapNullSafe<Integer, String> m = new ConcurrentNavigableMapNullSafe<>();
        m.put(10, "ten");
        m.put(20, "twenty");
        NavigableSet<Integer> set = m.navigableKeySet();
        assertThrows(UnsupportedOperationException.class, () -> set.add(15));
        assertTrue(set.remove(10), "Removing existing key via set must succeed");
        assertFalse(m.containsKey(10));
        assertEquals(1, set.size());
        assertEquals(1, m.size());
    }

    /**
     * Adding a null key through the set should throw UnsupportedOperationException
     */
    @Test
    void addNullKeyThroughSetThrows() {
        ConcurrentNavigableMapNullSafe<String, Integer> m = new ConcurrentNavigableMapNullSafe<>();
        NavigableSet<String> set = m.navigableKeySet();
        assertThrows(UnsupportedOperationException.class, () -> set.add(null));
    }

    /**
     * navigableKeySet() must return the same instance as keySet()
     */
    @Test
    void navigableKeySetIsSameInstanceAsKeySet() {
        NavigableSet<String> ks = map.keySet();
        NavigableSet<String> nks = map.navigableKeySet();
        assertSame(ks, nks, "navigableKeySet() should return the same object as keySet()");
    }

    /**
     * Changes made directly to the map after obtaining the set are visible
     */
    @Test
    void concurrentModificationVisibilityMapToSet() {
        NavigableSet<String> set = map.navigableKeySet();
        map.put("delta", 4);
        assertTrue(set.contains("delta"));
        List<String> expected = List.of("alpha", "beta", "gamma", null, "delta");
        List<String> actual = new ArrayList<>();
        set.forEach(actual::add);
        assertEquals(expected, actual);
    }

    /**
     * Changes made through the set are reflected in the map
     */
    @Test
    void concurrentModificationVisibilitySetToMap() {
        NavigableSet<String> set = map.navigableKeySet();
        assertTrue(set.remove("beta"));
        assertFalse(map.containsKey("beta"));
    }

    /**
     * Custom comparator (reverse order) – iteration order must follow comparator
     */
    @Test
    void customComparatorOrder() {
        ConcurrentNavigableMapNullSafe<Integer, String> reverseMap = new ConcurrentNavigableMapNullSafe<>(Comparator.reverseOrder());
        reverseMap.put(1, "one");
        reverseMap.put(3, "three");
        reverseMap.put(5, "five");
        NavigableSet<Integer> set = reverseMap.navigableKeySet();
        assertEquals(List.of(5, 3, 1), new ArrayList<>(set), "Iterator must follow reverse comparator order");
        assertEquals(5, set.first());
        assertEquals(1, set.last());
    }

    /**
     * After map.clear() the previously obtained set becomes empty
     */
    @Test
    void setReflectsMapClear() {
        NavigableSet<String> set = map.navigableKeySet();
        assertFalse(set.isEmpty());
        map.clear();
        assertTrue(set.isEmpty(), "Set should be empty after underlying map is cleared");
        assertEquals(0, set.size());
        assertFalse(set.iterator().hasNext());
    }

    /**
     * Iterator.remove() must delete the entry from the map
     */
    @Test
    void iteratorRemovePropagation() {
        map.put("ten", 10);
        map.put("twenty", 20);
        NavigableSet<String> set = map.navigableKeySet();
        Iterator<String> it = set.iterator();
        assertEquals("alpha", it.next());
        it.remove();
        assertFalse(map.containsKey("alpha"));
        assertFalse(set.contains("alpha"));
        assertEquals(3, set.size());
    }

    /**
     * first() and last() must reflect natural ordering
     */
    @Test
    void firstAndLastElementsConsistency() {
        ConcurrentNavigableMapNullSafe<Integer, String> m = new ConcurrentNavigableMapNullSafe<>();
        int[] keys = new int[] { 7, 2, 9, 4 };
        for (int k : keys) {
            m.put(k, "v" + k);
        }
        NavigableSet<Integer> set = m.navigableKeySet();
        assertEquals(2, set.first());
        assertEquals(9, set.last());
    }

    /**
     * first() on empty map should throw NoSuchElementException
     */
    @Test
    void firstOnEmptyMapThrows() {
        ConcurrentNavigableMapNullSafe<Integer, String> empty = new ConcurrentNavigableMapNullSafe<>();
        assertThrows(NoSuchElementException.class, empty.navigableKeySet()::first);
    }

    /**
     * last() on empty map should throw NoSuchElementException
     */
    @Test
    void lastOnEmptyMapThrows() {
        ConcurrentNavigableMapNullSafe<Integer, String> empty = new ConcurrentNavigableMapNullSafe<>();
        assertThrows(NoSuchElementException.class, empty.navigableKeySet()::last);
    }

    /**
     * Adding a key of incompatible type should throw ClassCastException
     */
    @Test
    @SuppressWarnings("unchecked")
    void typeSafetyAddIncompatibleKey() {
        ConcurrentNavigableMapNullSafe rawMap = new ConcurrentNavigableMapNullSafe<Integer, String>();
        rawMap.put(1, "one");
        NavigableSet rawSet = rawMap.navigableKeySet();
        assertThrows(ClassCastException.class, () -> rawSet.add("stringKey"));
    }

    /**
     * contains() with wrong type should throw ClassCastException
     */
    @Test
    @SuppressWarnings("unchecked")
    void typeSafetyContainsIncompatibleKey() {
        ConcurrentNavigableMapNullSafe rawMap = new ConcurrentNavigableMapNullSafe<Integer, String>();
        rawMap.put(1, "one");
        NavigableSet rawSet = rawMap.navigableKeySet();
        assertThrows(ClassCastException.class, () -> rawSet.contains("stringKey"));
    }

    /**
     * iterator.remove() before next() must throw IllegalStateException
     */
    @Test
    void illegalStateIteratorRemoveBeforeNext() {
        NavigableSet<String> set = map.navigableKeySet();
        Iterator<String> it = set.iterator();
        assertThrows(IllegalStateException.class, it::remove);
    }

    @ParameterizedTest
    @MethodSource("bulkOperationMethods")
    void nullCollectionOperationsThrowNPE(String methodName) throws Exception {
        NavigableSet<String> set = map.navigableKeySet();
        var method = set.getClass().getMethod(methodName, Collection.class);
        assertThrows(NullPointerException.class, () -> {
            try {
                method.invoke(set, ((Object) null));
            } catch (java.lang.reflect.InvocationTargetException e) {
                throw e.getCause();
            }
        });
    }

    /**
     * addAll with a collection containing a null element must throw NullPointerException
     */
    @Test
    void addAllCollectionContainingNullThrows() {
        NavigableSet<String> set = map.navigableKeySet();
        Collection<String> coll = Collections.singletonList(null);
        assertThrows(NullPointerException.class, () -> set.addAll(coll));
    }

    /* ----------------------------------------------------------- *
     Mask / unmask helpers
    -----------------------------------------------------------
     */
//     @Override
//     protected Object maskNullKey(K key) {
//         return key == null ? NULL_KEY : key;
//     }

//     @SuppressWarnings("unchecked")
//     private com.cedarsoftware.util.K unmaskNullKey(Object o) {
//         return o == NULL_KEY ? null : ((K) (o));
//     }

    /* ----------------------------------------------------------- *
     Map operations – delegate to the underlying map
    -----------------------------------------------------------
     */
//     @Override
//     public MapConversions.V put(K key, V value) {
//         return delegate.put(maskNullKey(key), value);
//     }

//     @Override
//     public MapConversions.V get(Object key) {
//         return delegate.get(maskNullKey(((K) (key))));
//     }

//     @Override
//     public MapConversions.V remove(Object key) {
//         return delegate.remove(maskNullKey(((K) (key))));
//     }

    @Override
    public boolean containsKey(Object key) {
        return delegate.containsKey(maskNullKey(((K) (key))));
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

    /* ----------------------------------------------------------- *
     Key‑set view
    -----------------------------------------------------------
     */
//     @Override
//     public NavigableSet<K> keySet() {
//         return navigableKeySet();
//     }

//     @Override
//     public NavigableSet<K> navigableKeySet() {
//         if (keySetView == null)
//             keySetView = new KeyNavigableSet();
//         return keySetView;
//     }

    /* ----------------------------------------------------------- *
     Remaining ConcurrentNavigableMap methods – delegate directly
    -----------------------------------------------------------
     */
//     @Override
//     public com.cedarsoftware.util.Entry<K, V> lowerEntry(K key) {
//         return entry(delegate.lowerEntry(maskNullKey(key)));
//     }

//     @Override
//     public com.cedarsoftware.util.K lowerKey(K key) {
//         return unmaskNullKey(delegate.lowerKey(maskNullKey(key)));
//     }

//     @Override
//     public com.cedarsoftware.util.Entry<K, V> floorEntry(K key) {
//         return entry(delegate.floorEntry(maskNullKey(key)));
//     }

//     @Override
//     public com.cedarsoftware.util.K floorKey(K key) {
//         return unmaskNullKey(delegate.floorKey(maskNullKey(key)));
//     }

//     @Override
//     public com.cedarsoftware.util.Entry<K, V> ceilingEntry(K key) {
//         return entry(delegate.ceilingEntry(maskNullKey(key)));
//     }

//     @Override
//     public com.cedarsoftware.util.K ceilingKey(K key) {
//         return unmaskNullKey(delegate.ceilingKey(maskNullKey(key)));
//     }

//     @Override
//     public com.cedarsoftware.util.Entry<K, V> higherEntry(K key) {
//         return entry(delegate.higherEntry(maskNullKey(key)));
//     }

//     @Override
//     public com.cedarsoftware.util.K higherKey(K key) {
//         return unmaskNullKey(delegate.higherKey(maskNullKey(key)));
//     }

//     @Override
//     public com.cedarsoftware.util.Entry<K, V> firstEntry() {
//         return entry(delegate.firstEntry());
//     }

//     @Override
//     public com.cedarsoftware.util.Entry<K, V> lastEntry() {
//         return entry(delegate.lastEntry());
//     }

//     @Override
//     public com.cedarsoftware.util.Entry<K, V> pollFirstEntry() {
//         Entry<Object, V> e = delegate.pollFirstEntry();
//         return e == null ? null : new SimpleEntry<>(unmaskNullKey(e.getKey()), e.getValue());
//     }

//     @Override
//     public com.cedarsoftware.util.Entry<K, V> pollLastEntry() {
//         Entry<Object, V> e = delegate.pollLastEntry();
//         return e == null ? null : new SimpleEntry<>(unmaskNullKey(e.getKey()), e.getValue());
//     }

//     @Override
//     public NavigableMap<K, V> descendingMap() {
//         return new ConcurrentNavigableMapNullSafe_navigableKeySet_Test.DescendingMap();
//     }

//     @Override
//     public NavigableSet<K> descendingKeySet() {
//         return navigableKeySet().descendingSet();
//     }

//     @Override
//     public NavigableMap<K, V> subMap(K fromKey, boolean fromInclusive, K toKey, boolean toInclusive) {
//         return new ConcurrentNavigableMapNullSafe_navigableKeySet_Test.SubMap(delegate.subMap(maskNullKey(fromKey), fromInclusive, maskNullKey(toKey), toInclusive));
//     }

//     @Override
//     public NavigableMap<K, V> headMap(K toKey, boolean inclusive) {
//         return new ConcurrentNavigableMapNullSafe_navigableKeySet_Test.SubMap(delegate.headMap(maskNullKey(toKey), inclusive));
//     }

//     @Override
//     public NavigableMap<K, V> tailMap(K fromKey, boolean inclusive) {
//         return new ConcurrentNavigableMapNullSafe_navigableKeySet_Test.SubMap(delegate.tailMap(maskNullKey(fromKey), inclusive));
//     }

    // The SortedMap view methods simply delegate to the NavigableMap ones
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
}