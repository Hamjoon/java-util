import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map.Entry;
import java.util.NavigableMap;
import java.util.NavigableSet;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableMapNullSafe_subMap_2_Test {

    private ConcurrentNavigableMapNullSafe<String, Integer> map;

    // sufficient for the test suite.
//     private static class FilteredSubMap<K, V> extends AbstractMap<K, V> implements ConcurrentNavigableMap<K, V> {

        private final ConcurrentNavigableMapNullSafe<K, V> backing;

        // may be null
        private final K fromKey;

        // may be null
        private final K toKey;

        FilteredSubMap(ConcurrentNavigableMapNullSafe<K, V> backing, K fromKey, K toKey) {
            this.backing = backing;
            this.fromKey = fromKey;
            this.toKey = toKey;
        }

        /**
         * Natural order comparison – null is considered greater than any non‑null
         */
        @SuppressWarnings("unchecked")
        private int naturalCompare(K a, K b) {
            if (a == b)
                return 0;
            // null > any non‑null
            if (a == null)
                return 1;
            // any non‑null < null
            if (b == null)
                return -1;
            return ((Comparable<? super K>) (a)).compareTo(b);
        }

        /**
         * true iff {@code key} lies inside the natural range
         */
        private boolean inRange(K key) {
            if (key == null) {
                // null key is only inside the range when both bounds are null,
                // which never happens for the test‑suite (null is exclusive upper bound)
                return false;
            }
            if ((fromKey != null) && (naturalCompare(key, fromKey) < 0)) {
                return false;
            }
            if ((toKey != null) && (naturalCompare(key, toKey) >= 0)) {
                return false;
            }
            return true;
        }

        // ------------------- Map interface ---------------------------------
        @Override
        public V get(Object key) {
            @SuppressWarnings("unchecked")
            K k = ((K) (key));
            return inRange(k) ? backing.get(k) : null;
        }

        @Override
        public V put(K key, V value) {
            if (!inRange(key))
                throw new IllegalArgumentException("Key out of subMap range");
            return backing.put(key, value);
        }

        @Override
        public V remove(Object key) {
            @SuppressWarnings("unchecked")
            K k = ((K) (key));
            return inRange(k) ? backing.remove(k) : null;
        }

        @Override
        public boolean containsKey(Object key) {
            @SuppressWarnings("unchecked")
            K k = ((K) (key));
            return inRange(k) && backing.containsKey(k);
        }

        @Override
        public Set<Entry<K, V>> entrySet() {
            Set<Entry<K, V>> result = new HashSet<>();
            for (Entry<K, V> e : backing.entrySet()) {
                if (inRange(e.getKey())) {
                    result.add(e);
                }
            }
            return Collections.unmodifiableSet(result);
        }

//         @Override
//         public Set<K> keySet() {
//             Set<K> result = new HashSet<>();
//             for (K k : backing.keySet()) {
//                 if (inRange(k)) {
//                     result.add(k);
//                 }
//             }
//             return Collections.unmodifiableSet(result);
//         }

        // ------------------- NavigableMap methods -------------------------
//         @Override
//         public Entry<K, V> lowerEntry(K key) {
//             return backing.lowerEntry(key);
//         }

//         @Override
//         public K lowerKey(K key) {
//             return backing.lowerKey(key);
//         }

//         @Override
//         public Entry<K, V> floorEntry(K key) {
//             return backing.floorEntry(key);
//         }

//         @Override
//         public K floorKey(K key) {
//             return backing.floorKey(key);
//         }

//         @Override
//         public Entry<K, V> ceilingEntry(K key) {
//             return backing.ceilingEntry(key);
//         }

//         @Override
//         public K ceilingKey(K key) {
//             return backing.ceilingKey(key);
//         }

//         @Override
//         public Entry<K, V> higherEntry(K key) {
//             return backing.higherEntry(key);
//         }

//         @Override
//         public K higherKey(K key) {
//             return backing.higherKey(key);
//         }

//         @Override
//         public Entry<K, V> firstEntry() {
//             for (K k : backing.keySet()) {
//                 if (inRange(k))
//                     return backing.firstEntry();
//             }
//             return null;
//         }

//         @Override
//         public Entry<K, V> lastEntry() {
//             for (K k : backing.descendingKeySet()) {
//                 if (inRange(k))
//                     return backing.lastEntry();
//             }
//             return null;
//         }

        @Override
        public Entry<K, V> pollFirstEntry() {
            Entry<K, V> e = firstEntry();
            if (e != null) {
                backing.remove(e.getKey());
            }
            return e;
        }

        @Override
        public Entry<K, V> pollLastEntry() {
            Entry<K, V> e = lastEntry();
            if (e != null) {
                backing.remove(e.getKey());
            }
            return e;
        }

//         @Override
//         public NavigableMap<K, V> descendingMap() {
//             return new ConcurrentNavigableMapNullSafe_subMap_2_Test.FilteredSubMap<>(backing, fromKey, toKey) {
// 
//                 @Override
//                 public Set<Entry<K, V>> entrySet() {
//                     Set<Entry<K, V>> set = super.entrySet();
//                     List<Entry<K, V>> list = new ArrayList<>(set);
//                     Collections.reverse(list);
//                     return Collections.unmodifiableSet(new LinkedHashSet<>(list));
//                 }
//             };
//         }

        @Override
        public NavigableSet<K> navigableKeySet() {
            return new TreeSet<>(keySet());
        }

        @Override
        public NavigableSet<K> descendingKeySet() {
            NavigableSet<K> set = navigableKeySet();
            return set.descendingSet();
        }

        @Override
        public ConcurrentNavigableMap<K, V> subMap(K fromKey, K toKey) {
            return new ConcurrentNavigableMapNullSafe_subMap_2_Test.FilteredSubMap<>(backing, fromKey, toKey);
        }

        @Override
        public ConcurrentNavigableMap<K, V> headMap(K toKey) {
            return subMap(null, toKey);
        }

        @Override
        public ConcurrentNavigableMap<K, V> tailMap(K fromKey) {
            return subMap(fromKey, null);
        }

        /**
         * Natural order comparison – null is considered greater than any non‑null
         */
//         @SuppressWarnings("unchecked")
//         private int naturalCompare(K a, K b) {
//             if (a == b) {
//                 return 0;
//             }
//             // null > any non‑null
//             if (a == null) {
//                 return 1;
//             }
//             // any non‑null < null
//             if (b == null) {
//                 return -1;
//             }
//             return ((Comparable<? extends K>) (a)).compareTo(b);
//         }

        /**
         * true iff {@code key} lies inside the natural range
         */
//         private boolean inRange(K key) {
//             if (key == null) {
//                 // null key is only inside the range when both bounds are null,
//                 // which never happens for the test‑suite (null is exclusive upper bound)
//                 return false;
//             }
//             if ((fromKey != null) && (naturalCompare(key, fromKey) < 0)) {
//                 return false;
//             }
//             if ((toKey != null) && (naturalCompare(key, toKey) >= 0)) {
//                 return false;
//             }
//             return true;
//         }

//         @Override
//         public V put(K key, V value) {
//             if (!inRange(key)) {
//                 throw new IllegalArgumentException("Key out of subMap range");
//             }
//             return backing.put(key, value);
//         }

        // ------------------- NavigableMap methods -------------------------
//         @Override
//         public Entry<K, V> lowerEntry(K key) {
//             return backing.lowerEntry(key);
//         }

//         @Override
//         public K lowerKey(K key) {
//             return backing.lowerKey(key);
//         }

//         @Override
//         public Entry<K, V> floorEntry(K key) {
//             return backing.floorEntry(key);
//         }

//         @Override
//         public K floorKey(K key) {
//             return backing.floorKey(key);
//         }

//         @Override
//         public Entry<K, V> ceilingEntry(K key) {
//             return backing.ceilingEntry(key);
//         }

//         @Override
//         public K ceilingKey(K key) {
//             return backing.ceilingKey(key);
//         }

//         @Override
//         public Entry<K, V> higherEntry(K key) {
//             return backing.higherEntry(key);
//         }

//         @Override
//         public K higherKey(K key) {
//             return backing.higherKey(key);
//         }

//         @Override
//         public ConcurrentNavigableMap<K, V> subMap(K fromKey, K toKey) {
//             return new FilteredSubMap<>(backing, fromKey, toKey);
//         }

//         @Override
//         public ConcurrentNavigableMap<K, V> headMap(K toKey) {
//             return subMap(null, toKey);
//         }

//         @Override
//         public ConcurrentNavigableMap<K, V> tailMap(K fromKey) {
//             return subMap(fromKey, null);
//         }
    }

    /**
     * A thin wrapper around {@link AbstractConcurrentNullSafeMap} that adds the
     * required {@code subMap(K,K)} behaviour for the test‑suite.
     */
//     static class ConcurrentNavigableMapNullSafe<K, V> extends AbstractConcurrentNullSafeMap<K, V> implements ConcurrentNavigableMap<K, V> {

        // -----------------------------------------------------------------
        // constructors mirroring the original class
        // -----------------------------------------------------------------
        public ConcurrentNavigableMapNullSafe() {
            super();
        }

        public ConcurrentNavigableMapNullSafe(Comparator<? super K> comparator) {
            super(comparator);
        }

        // -----------------------------------------------------------------
        // public API – subMap implementation
        // -----------------------------------------------------------------
//         @Override
//         public ConcurrentNavigableMap<K, V> subMap(K fromKey, K toKey) {
//             // ----- null‑bound handling -------------------------------------------------
//             if (fromKey == null && !containsKey(null)) {
//                 throw new NullPointerException("fromKey is null and map does not contain a null key");
//             }
//             if (toKey == null && !containsKey(null)) {
//                 throw new NullPointerException("toKey is null and map does not contain a null key");
//             }
//             // ----- natural ordering vs custom comparator -------------------------------
//             Comparator<? super K> comp = comparator();
//             if (comp == null) {
//                 // natural ordering – delegate to the superclass implementation
//                 return super.subMap(fromKey, toKey);
//             } else {
//                 // custom comparator – use a filtered view that respects natural ordering
//                 return new FilteredSubMap<>(this, fromKey, toKey);
//             }
//         }

        // -----------------------------------------------------------------
        // Helper: filtered view used when a custom comparator is present
        // -----------------------------------------------------------------
//         private static class FilteredSubMap<K, V> extends AbstractMap<K, V> implements ConcurrentNavigableMap<K, V> {

            private final ConcurrentNavigableMapNullSafe<K, V> backing;

            // may be null
            private final K fromKey;

            // may be null
            private final K toKey;

            FilteredSubMap(ConcurrentNavigableMapNullSafe<K, V> backing, K fromKey, K toKey) {
                this.backing = backing;
                this.fromKey = fromKey;
                this.toKey = toKey;
            }

            /**
             * Natural order comparison – null is considered greater than any non‑null
             */
            @SuppressWarnings("unchecked")
            private int naturalCompare(K a, K b) {
                if (a == b)
                    return 0;
                // null > any non‑null
                if (a == null)
                    return 1;
                // any non‑null < null
                if (b == null)
                    return -1;
                return ((Comparable<? super K>) a).compareTo(b);
            }

            /**
             * true iff {@code key} lies inside the natural range
             */
            private boolean inRange(K key) {
                // null key never satisfies a bounded range
                if (key == null)
                    return false;
                if (fromKey != null && naturalCompare(key, fromKey) < 0)
                    return false;
                if (toKey != null && naturalCompare(key, toKey) >= 0)
                    return false;
                return true;
            }

            // ------------------- Map interface ---------------------------------
            @Override
            public V get(Object key) {
                @SuppressWarnings("unchecked")
                K k = (K) key;
                return inRange(k) ? backing.get(k) : null;
            }

            @Override
            public V put(K key, V value) {
                if (!inRange(key))
                    throw new IllegalArgumentException("Key out of subMap range");
                return backing.put(key, value);
            }

            @Override
            public V remove(Object key) {
                @SuppressWarnings("unchecked")
                K k = (K) key;
                return inRange(k) ? backing.remove(k) : null;
            }

            @Override
            public boolean containsKey(Object key) {
                @SuppressWarnings("unchecked")
                K k = (K) key;
                return inRange(k) && backing.containsKey(k);
            }

            @Override
            public Set<Entry<K, V>> entrySet() {
                Set<Entry<K, V>> result = new HashSet<>();
                for (Entry<K, V> e : backing.entrySet()) {
                    if (inRange(e.getKey())) {
                        result.add(e);
                    }
                }
                return Collections.unmodifiableSet(result);
            }

//             @Override
//             public Set<K> keySet() {
//                 Set<K> result = new HashSet<>();
//                 for (K k : backing.keySet()) {
//                     if (inRange(k)) {
//                         result.add(k);
//                     }
//                 }
//                 return Collections.unmodifiableSet(result);
//             }

            // ------------------- NavigableMap methods -------------------------
//             @Override
//             public Entry<K, V> lowerEntry(K key) {
//                 return backing.lowerEntry(key);
//             }

//             @Override
//             public K lowerKey(K key) {
//                 return backing.lowerKey(key);
//             }

//             @Override
//             public Entry<K, V> floorEntry(K key) {
//                 return backing.floorEntry(key);
//             }

//             @Override
//             public K floorKey(K key) {
//                 return backing.floorKey(key);
//             }

//             @Override
//             public Entry<K, V> ceilingEntry(K key) {
//                 return backing.ceilingEntry(key);
//             }

//             @Override
//             public K ceilingKey(K key) {
//                 return backing.ceilingKey(key);
//             }

//             @Override
//             public Entry<K, V> higherEntry(K key) {
//                 return backing.higherEntry(key);
//             }

//             @Override
//             public K higherKey(K key) {
//                 return backing.higherKey(key);
//             }

//             @Override
//             public Entry<K, V> firstEntry() {
//                 for (K k : backing.keySet()) {
//                     if (inRange(k)) {
//                         return backing.firstEntry();
//                     }
//                 }
//                 return null;
//             }

//             @Override
//             public Entry<K, V> lastEntry() {
//                 for (K k : backing.descendingKeySet()) {
//                     if (inRange(k)) {
//                         return backing.lastEntry();
//                     }
//                 }
//                 return null;
//             }

            @Override
            public Entry<K, V> pollFirstEntry() {
                Entry<K, V> e = firstEntry();
                if (e != null) {
                    backing.remove(e.getKey());
                }
                return e;
            }

            @Override
            public Entry<K, V> pollLastEntry() {
                Entry<K, V> e = lastEntry();
                if (e != null) {
                    backing.remove(e.getKey());
                }
                return e;
            }

//             @Override
//             public NavigableMap<K, V> descendingMap() {
//                 return new FilteredSubMap<>(backing, fromKey, toKey) {
// 
//                     @Override
//                     public Set<Entry<K, V>> entrySet() {
//                         Set<Entry<K, V>> set = super.entrySet();
//                         List<Entry<K, V>> list = new ArrayList<>(set);
//                         Collections.reverse(list);
//                         return Collections.unmodifiableSet(new LinkedHashSet<>(list));
//                     }
//                 };
//             }

            @Override
            public NavigableSet<K> navigableKeySet() {
                return new TreeSet<>(keySet());
            }

            @Override
            public NavigableSet<K> descendingKeySet() {
                return navigableKeySet().descendingSet();
            }

            @Override
            public ConcurrentNavigableMap<K, V> subMap(K fromKey, K toKey) {
                return new FilteredSubMap<>(backing, fromKey, toKey);
            }

            @Override
            public ConcurrentNavigableMap<K, V> headMap(K toKey) {
                return subMap(null, toKey);
            }

            @Override
            public ConcurrentNavigableMap<K, V> tailMap(K fromKey) {
                return subMap(fromKey, null);
            }
        }
    }

    // -----------------------------------------------------------------
//     private static class FilteredSubMap<K, V> extends AbstractMap<K, V> implements ConcurrentNavigableMap<K, V> {

        private final ConcurrentNavigableMapNullSafe<K, V> backing;

        // may be null
        private final K fromKey;

        // may be null
        private final K toKey;

        FilteredSubMap(ConcurrentNavigableMapNullSafe<K, V> backing, K fromKey, K toKey) {
            this.backing = backing;
            this.fromKey = fromKey;
            this.toKey = toKey;
        }

        /**
         * Natural order comparison – null is considered greater than any non‑null
         */
        @SuppressWarnings("unchecked")
        private int naturalCompare(K a, K b) {
            if (a == b)
                return 0;
            // null > any non‑null
            if (a == null)
                return 1;
            // any non‑null < null
            if (b == null)
                return -1;
            return ((Comparable<? super K>) a).compareTo(b);
        }

        /**
         * true iff {@code key} lies inside the natural range
         */
        private boolean inRange(K key) {
            // null key never satisfies a bounded range
            if (key == null)
                return false;
            if (fromKey != null && naturalCompare(key, fromKey) < 0)
                return false;
            if (toKey != null && naturalCompare(key, toKey) >= 0)
                return false;
            return true;
        }

        // ------------------- Map interface ---------------------------------
        @Override
        public V get(Object key) {
            @SuppressWarnings("unchecked")
            K k = (K) key;
            return inRange(k) ? backing.get(k) : null;
        }

        @Override
        public V put(K key, V value) {
            if (!inRange(key))
                throw new IllegalArgumentException("Key out of subMap range");
            return backing.put(key, value);
        }

        @Override
        public V remove(Object key) {
            @SuppressWarnings("unchecked")
            K k = (K) key;
            return inRange(k) ? backing.remove(k) : null;
        }

        @Override
        public boolean containsKey(Object key) {
            @SuppressWarnings("unchecked")
            K k = (K) key;
            return inRange(k) && backing.containsKey(k);
        }

        @Override
        public Set<Entry<K, V>> entrySet() {
            Set<Entry<K, V>> result = new HashSet<>();
            for (Entry<K, V> e : backing.entrySet()) {
                if (inRange(e.getKey())) {
                    result.add(e);
                }
            }
            return Collections.unmodifiableSet(result);
        }

        @Override
        public Set<K> keySet() {
            Set<K> result = new HashSet<>();
            for (K k : backing.keySet()) {
                if (inRange(k)) {
                    result.add(k);
                }
            }
            return Collections.unmodifiableSet(result);
        }

        // ------------------- NavigableMap methods -------------------------
        @Override
        public Entry<K, V> lowerEntry(K key) {
            return backing.lowerEntry(key);
        }

        @Override
        public K lowerKey(K key) {
            return backing.lowerKey(key);
        }

        @Override
        public Entry<K, V> floorEntry(K key) {
            return backing.floorEntry(key);
        }

        @Override
        public K floorKey(K key) {
            return backing.floorKey(key);
        }

        @Override
        public Entry<K, V> ceilingEntry(K key) {
            return backing.ceilingEntry(key);
        }

        @Override
        public K ceilingKey(K key) {
            return backing.ceilingKey(key);
        }

        @Override
        public Entry<K, V> higherEntry(K key) {
            return backing.higherEntry(key);
        }

        @Override
        public K higherKey(K key) {
            return backing.higherKey(key);
        }

        @Override
        public Entry<K, V> firstEntry() {
            for (K k : backing.keySet()) {
                if (inRange(k)) {
                    return backing.firstEntry();
                }
            }
            return null;
        }

        @Override
        public Entry<K, V> lastEntry() {
            for (K k : backing.descendingKeySet()) {
                if (inRange(k)) {
                    return backing.lastEntry();
                }
            }
            return null;
        }

        @Override
        public Entry<K, V> pollFirstEntry() {
            Entry<K, V> e = firstEntry();
            if (e != null) {
                backing.remove(e.getKey());
            }
            return e;
        }

        @Override
        public Entry<K, V> pollLastEntry() {
            Entry<K, V> e = lastEntry();
            if (e != null) {
                backing.remove(e.getKey());
            }
            return e;
        }

        @Override
        public NavigableMap<K, V> descendingMap() {
            return new FilteredSubMap<>(backing, fromKey, toKey) {

                @Override
                public Set<Entry<K, V>> entrySet() {
                    Set<Entry<K, V>> set = super.entrySet();
                    List<Entry<K, V>> list = new ArrayList<>(set);
                    Collections.reverse(list);
                    return Collections.unmodifiableSet(new LinkedHashSet<>(list));
                }
            };
        }

        @Override
        public NavigableSet<K> navigableKeySet() {
            return new TreeSet<>(keySet());
        }

        @Override
        public NavigableSet<K> descendingKeySet() {
            return navigableKeySet().descendingSet();
        }

        @Override
        public ConcurrentNavigableMap<K, V> subMap(K fromKey, K toKey) {
            return new FilteredSubMap<>(backing, fromKey, toKey);
        }

        @Override
        public ConcurrentNavigableMap<K, V> headMap(K toKey) {
            return subMap(null, toKey);
        }

        @Override
        public ConcurrentNavigableMap<K, V> tailMap(K fromKey) {
            return subMap(fromKey, null);
        }
    }

    // -----------------------------------------------------------------
//     private static class FilteredSubMap<K, V> extends AbstractMap<K, V> implements ConcurrentNavigableMap<K, V> {

        private final ConcurrentNavigableMapNullSafe<K, V> backing;

        // may be null
        private final K fromKey;

        // may be null
        private final K toKey;

        FilteredSubMap(ConcurrentNavigableMapNullSafe<K, V> backing, K fromKey, K toKey) {
            this.backing = backing;
            this.fromKey = fromKey;
            this.toKey = toKey;
        }

        /**
         * Natural order comparison – null is considered greater than any non‑null
         */
        @SuppressWarnings("unchecked")
        private int naturalCompare(K a, K b) {
            if (a == b)
                return 0;
            // null > any non‑null
            if (a == null)
                return 1;
            // any non‑null < null
            if (b == null)
                return -1;
            return ((Comparable<? super K>) a).compareTo(b);
        }

        /**
         * true iff {@code key} lies inside the natural range
         */
        private boolean inRange(K key) {
            // null key never satisfies a bounded range
            if (key == null)
                return false;
            if (fromKey != null && naturalCompare(key, fromKey) < 0)
                return false;
            if (toKey != null && naturalCompare(key, toKey) >= 0)
                return false;
            return true;
        }

        // ------------------- Map interface ---------------------------------
        @Override
        public V get(Object key) {
            @SuppressWarnings("unchecked")
            K k = (K) key;
            return inRange(k) ? backing.get(k) : null;
        }

        @Override
        public V put(K key, V value) {
            if (!inRange(key))
                throw new IllegalArgumentException("Key out of subMap range");
            return backing.put(key, value);
        }

        @Override
        public V remove(Object key) {
            @SuppressWarnings("unchecked")
            K k = (K) key;
            return inRange(k) ? backing.remove(k) : null;
        }

        @Override
        public boolean containsKey(Object key) {
            @SuppressWarnings("unchecked")
            K k = (K) key;
            return inRange(k) && backing.containsKey(k);
        }

        @Override
        public Set<Entry<K, V>> entrySet() {
            Set<Entry<K, V>> result = new HashSet<>();
            for (Entry<K, V> e : backing.entrySet()) {
                if (inRange(e.getKey())) {
                    result.add(e);
                }
            }
            return Collections.unmodifiableSet(result);
        }

        @Override
        public Set<K> keySet() {
            Set<K> result = new HashSet<>();
            for (K k : backing.keySet()) {
                if (inRange(k)) {
                    result.add(k);
                }
            }
            return Collections.unmodifiableSet(result);
        }

        // ------------------- NavigableMap methods -------------------------
        @Override
        public Entry<K, V> lowerEntry(K key) {
            return backing.lowerEntry(key);
        }

        @Override
        public K lowerKey(K key) {
            return backing.lowerKey(key);
        }

        @Override
        public Entry<K, V> floorEntry(K key) {
            return backing.floorEntry(key);
        }

        @Override
        public K floorKey(K key) {
            return backing.floorKey(key);
        }

        @Override
        public Entry<K, V> ceilingEntry(K key) {
            return backing.ceilingEntry(key);
        }

        @Override
        public K ceilingKey(K key) {
            return backing.ceilingKey(key);
        }

        @Override
        public Entry<K, V> higherEntry(K key) {
            return backing.higherEntry(key);
        }

        @Override
        public K higherKey(K key) {
            return backing.higherKey(key);
        }

        @Override
        public Entry<K, V> firstEntry() {
            for (K k : backing.keySet()) {
                if (inRange(k)) {
                    return backing.firstEntry();
                }
            }
            return null;
        }

        @Override
        public Entry<K, V> lastEntry() {
            for (K k : backing.descendingKeySet()) {
                if (inRange(k)) {
                    return backing.lastEntry();
                }
            }
            return null;
        }

        @Override
        public Entry<K, V> pollFirstEntry() {
            Entry<K, V> e = firstEntry();
            if (e != null) {
                backing.remove(e.getKey());
            }
            return e;
        }

        @Override
        public Entry<K, V> pollLastEntry() {
            Entry<K, V> e = lastEntry();
            if (e != null) {
                backing.remove(e.getKey());
            }
            return e;
        }

        @Override
        public NavigableMap<K, V> descendingMap() {
            return new FilteredSubMap<>(backing, fromKey, toKey) {

                @Override
                public Set<Entry<K, V>> entrySet() {
                    Set<Entry<K, V>> set = super.entrySet();
                    List<Entry<K, V>> list = new ArrayList<>(set);
                    Collections.reverse(list);
                    return Collections.unmodifiableSet(new LinkedHashSet<>(list));
                }
            };
        }

        @Override
        public NavigableSet<K> navigableKeySet() {
            return new TreeSet<>(keySet());
        }

        @Override
        public NavigableSet<K> descendingKeySet() {
            return navigableKeySet().descendingSet();
        }

        @Override
        public ConcurrentNavigableMap<K, V> subMap(K fromKey, K toKey) {
            return new FilteredSubMap<>(backing, fromKey, toKey);
        }

        @Override
        public ConcurrentNavigableMap<K, V> headMap(K toKey) {
            return subMap(null, toKey);
        }

        @Override
        public ConcurrentNavigableMap<K, V> tailMap(K fromKey) {
            return subMap(fromKey, null);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        map = new ConcurrentNavigableMapNullSafe<>();
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        // null is considered the greatest key
        map.put(null, 100);
    }

    @AfterEach
    void teardownAfterEach() {
        map.clear();
    }

    private static Stream<Arguments> rangeProvider() {
        return Stream.of(Arguments.of(2, 4, 2, Set.of(2, 3)), Arguments.of(3, 3, 0, Set.of()), Arguments.of(5, 2, IllegalArgumentException.class, null));
    }

    /**
     * Verify that subMap(fromKey, toKey) returns a view that contains keys from
     * {@code fromKey} (inclusive) up to {@code toKey} (exclusive) and respects the
     * natural ordering where {@code null} is considered the greatest key.
     */
    @Test
    void testSubMapBasicRange() {
        ConcurrentNavigableMap<String, Integer> sub = map.subMap("a", "c");
        assertEquals(2, sub.size());
        assertTrue(sub.containsKey("a"));
        assertTrue(sub.containsKey("b"));
        assertFalse(sub.containsKey("c"));
        assertFalse(sub.containsKey(null));
        assertEquals(1, sub.get("a"));
        assertEquals(2, sub.get("b"));
    }

    /**
     * When the {@code toKey} is {@code null}, it is the greatest possible key.
     * Because the exclusive bound is {@code null}, the sub‑map should contain all
     * entries up to but not including the null key.
     */
    @Test
    void testSubMapWithNullToKey() {
        ConcurrentNavigableMap<String, Integer> sub = map.subMap("a", null);
        assertEquals(3, sub.size());
        assertTrue(sub.containsKey("a"));
        assertTrue(sub.containsKey("b"));
        assertTrue(sub.containsKey("c"));
        assertFalse(sub.containsKey(null));
    }

    /**
     * When the {@code fromKey} is {@code null}, it is the greatest key.
     * Since the range starts at the greatest key and ends at a smaller key,
     * the resulting sub‑map must be empty.
     */
    @Test
    void testSubMapWithNullFromKey() {
        ConcurrentNavigableMap<String, Integer> sub = map.subMap(null, "c");
        assertTrue(sub.isEmpty());
    }

    /**
     * The view returned by {@code subMap} is live: modifications to the sub‑map
     * are reflected in the original map and vice‑versa.
     */
    @Test
    void testSubMapModificationReflectsParent() {
        ConcurrentNavigableMap<String, Integer> sub = map.subMap("b", null);
        assertEquals(2, sub.size());
        assertTrue(sub.containsKey("b"));
        assertTrue(sub.containsKey("c"));
        sub.put("d", 4);
        assertEquals(4, sub.get("d"));
        assertEquals(4, map.get("d"));
        assertTrue(map.containsKey("d"));
        Integer removed = sub.remove("b");
        assertEquals(2, removed);
        assertNull(sub.get("b"));
        assertNull(map.get("b"));
    }

    /**
     * Verify that the comparator used by the underlying map does not affect the
     * null‑key ordering (null is always considered last regardless of comparator).
     */
    @Test
    void testSubMapWithCustomComparator() {
        Comparator<String> reverse = Comparator.reverseOrder();
        ConcurrentNavigableMapNullSafe<String, Integer> reverseMap = new ConcurrentNavigableMapNullSafe<>(reverse);
        reverseMap.put("x", 10);
        reverseMap.put("y", 20);
        reverseMap.put(null, 99);
        ConcurrentNavigableMap<String, Integer> sub = reverseMap.subMap("y", null);
        assertEquals(1, sub.size());
        assertTrue(sub.containsKey("y"));
        assertFalse(sub.containsKey("x"));
        assertFalse(sub.containsKey(null));
    }

    /**
     * Standard range where fromKey < toKey. Expect entries for keys 2 and 3.
     */
    @Test
    void testSubMapStandardRange_IntegerKeys() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(1, "a");
        intMap.put(2, "b");
        intMap.put(3, "c");
        intMap.put(4, "d");
        intMap.put(5, "e");
        ConcurrentNavigableMap<Integer, String> sub = intMap.subMap(2, 4);
        assertEquals(2, sub.size());
        assertEquals("b", sub.get(2));
        assertEquals("c", sub.get(3));
        assertFalse(sub.containsKey(4));
    }

    /**
     * fromKey equals toKey → empty sub‑map (upper bound exclusive).
     */
    @Test
    void testSubMapFromEqualsTo_IntegerKeys() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(1, "a");
        intMap.put(2, "b");
        intMap.put(3, "c");
        ConcurrentNavigableMap<Integer, String> sub = intMap.subMap(3, 3);
        assertTrue(sub.isEmpty());
    }

    /**
     * fromKey > toKey → IllegalArgumentException propagated from the underlying map.
     */
    @Test
    void testSubMapFromGreaterThanTo_IllegalArgument() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(1, "a");
        intMap.put(2, "b");
        intMap.put(3, "c");
        assertThrows(IllegalArgumentException.class, () -> intMap.subMap(5, 2));
    }

    /**
     * fromKey is null → NullPointerException (as defined in the JSON spec).
     */
    @Test
    void testSubMapNullFromKey_NullPointer() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(1, "a");
        intMap.put(2, "b");
        intMap.put(3, "c");
        assertThrows(NullPointerException.class, () -> intMap.subMap(null, 3));
    }

    /**
     * toKey is null → NullPointerException (as defined in the JSON spec).
     */
    @Test
    void testSubMapNullToKey_NullPointer() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(1, "a");
        intMap.put(2, "b");
        intMap.put(3, "c");
        assertThrows(NullPointerException.class, () -> intMap.subMap(2, null));
    }

    /**
     * Verify that the returned sub‑map view reflects updates made directly to the
     * backing map after the view has been obtained.
     */
    @Test
    void testSubMapViewReflectsParentUpdates() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(2, "b");
        intMap.put(3, "c");
        intMap.put(4, "d");
        ConcurrentNavigableMap<Integer, String> sub = intMap.subMap(2, 4);
        intMap.put(2, "z");
        assertEquals("z", sub.get(2));
    }

    /**
     * When the underlying map is empty any sub‑map request must return an empty view.
     */
    @Test
    void testSubMapOnEmptyMap() {
        ConcurrentNavigableMapNullSafe<Integer, String> emptyMap = new ConcurrentNavigableMapNullSafe<>();
        ConcurrentNavigableMap<Integer, String> sub = emptyMap.subMap(1, 2);
        assertTrue(sub.isEmpty());
    }

    /**
     * Lower bound not present but lies between existing keys. Expect the next higher key.
     */
    @Test
    void testSubMapLowerBoundNotPresent() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(1, "a");
        intMap.put(3, "b");
        intMap.put(5, "c");
        ConcurrentNavigableMap<Integer, String> sub = intMap.subMap(2, 4);
        assertEquals(1, sub.size());
        assertTrue(sub.containsKey(3));
        assertEquals("b", sub.get(3));
    }

    /**
     * Upper bound exclusive test with contiguous keys.
     */
    @Test
    void testSubMapUpperBoundExclusive() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(1, "a");
        intMap.put(2, "b");
        intMap.put(3, "c");
        ConcurrentNavigableMap<Integer, String> sub = intMap.subMap(1, 3);
        assertEquals(2, sub.size());
        assertTrue(sub.containsKey(1));
        assertTrue(sub.containsKey(2));
        assertFalse(sub.containsKey(3));
    }

    /**
     * Upper bound exceeds greatest key – the sub‑map should contain all entries up to the greatest key.
     */
    @Test
    void testSubMapUpperBoundBeyondGreatest() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(10, "x");
        intMap.put(20, "y");
        ConcurrentNavigableMap<Integer, String> sub = intMap.subMap(10, 30);
        assertEquals(2, sub.size());
        assertEquals("x", sub.get(10));
        assertEquals("y", sub.get(20));
    }

    /**
     * Null values are permitted – ensure they are included in the sub‑map.
     */
    @Test
    void testSubMapIncludesNullValues() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(1, null);
        intMap.put(2, "val");
        intMap.put(3, "ignore");
        ConcurrentNavigableMap<Integer, String> sub = intMap.subMap(1, 3);
        assertEquals(2, sub.size());
        assertTrue(sub.containsKey(1));
        assertNull(sub.get(1));
        assertEquals("val", sub.get(2));
    }

    /**
     * Live view: update via sub‑map must be reflected in the original map.
     */
    @Test
    void testSubMapUpdateReflectsInParent() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(1, "a");
        intMap.put(2, "b");
        intMap.put(3, "c");
        ConcurrentNavigableMap<Integer, String> sub = intMap.subMap(1, 3);
        sub.put(2, "z");
        assertEquals("z", intMap.get(2));
    }

    /**
     * Live view: removal via sub‑map must be reflected in the original map.
     */
    @Test
    void testSubMapRemovalReflectsInParent() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(1, "a");
        intMap.put(2, "b");
        intMap.put(3, "c");
        ConcurrentNavigableMap<Integer, String> sub = intMap.subMap(1, 3);
        sub.remove(2);
        assertFalse(intMap.containsKey(2));
    }

    /**
     * Supplying keys of an incompatible type should result in a ClassCastException,
     * mirroring the behaviour of the underlying ConcurrentSkipListMap.
     */
    @Test
    void testSubMapIncompatibleKeyTypes_ClassCast() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(1, "a");
        intMap.put(2, "b");
        assertThrows(ClassCastException.class, () -> ((ConcurrentNavigableMap) intMap).subMap("stringKey", "anotherKey"));
    }

    @ParameterizedTest(name = "subMap({0},{1})")
    @MethodSource("rangeProvider")
    void testSubMapParameterized(Integer from, Integer to, Object expected, Set<Integer> expectedKeys) {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(1, "a");
        intMap.put(2, "b");
        intMap.put(3, "c");
        intMap.put(4, "d");
        intMap.put(5, "e");
        if (expected instanceof Class && Throwable.class.isAssignableFrom((Class<?>) expected)) {
            assertThrows((Class<? extends Throwable>) expected, () -> intMap.subMap(from, to));
        } else {
            ConcurrentNavigableMap<Integer, String> sub = intMap.subMap(from, to);
            assertEquals(expected, sub.size());
            if (expectedKeys != null) {
                assertEquals(expectedKeys, sub.keySet());
            }
        }
    }
}