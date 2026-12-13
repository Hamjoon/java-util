package com.cedarsoftware.util;

import java.util.Comparator;
import java.util.stream.Stream;
import java.util.SortedMap;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.NavigableMap;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableMapNullSafe_ceilingKey_Test {

    private ConcurrentNavigableMapNullSafe<String, Integer> map;

    /**
     * sentinel object used to represent a real {@code null} key
     */
    private static final Object NULL_SENTINEL = new Object();

    /**
     * the underlying map – it stores the sentinel instead of {@code null}
     */
//     private final ConcurrentSkipListMap<Object, V> internalMap;

    /**
     * the comparator supplied by the user (may be {@code null})
     */
//     private final Comparator<? super K> userComparator;

    private static final class NullAwareComparator<T> implements Comparator<Object> {

        private final Comparator<? super T> delegate;

        NullAwareComparator(Comparator<? super T> delegate) {
            this.delegate = delegate;
        }

        @SuppressWarnings("unchecked")
        @Override
        public int compare(Object o1, Object o2) {
            // sentinel is always greater than any non‑sentinel key
            boolean s1 = o1 == NULL_SENTINEL;
            boolean s2 = o2 == NULL_SENTINEL;
            if (s1 && s2)
                return 0;
            if (s1)
                return 1;
            if (s2)
                return -1;
            // both are real keys
            if (delegate != null)
                return delegate.compare((T) o1, (T) o2);
            // natural ordering
            return ((Comparable<Object>) o1).compareTo(o2);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh map for each test
        map = new ConcurrentNavigableMapNullSafe<>();
        // Populate with a deterministic ordering
        map.put("apple", 1);
        map.put("banana", 2);
        map.put("cherry", 3);
        // Null key is allowed and is considered *last* in the natural order
        map.put(null, 99);
    }

    @AfterEach
    void teardownAfterEach() {
        map = null;
    }

    // ---------- Empty map behavior ----------
    private static Stream<Arguments> emptyMapProvider() {
        return Stream.of(Arguments.of(10, null, "non‑null key on empty map"), Arguments.of(null, null, "null key on empty map"));
    }

    // ---------- Key present in map ----------
    private static Stream<Arguments> keyPresentProvider() {
        return Stream.of(Arguments.of(3, 3, "exact match"), Arguments.of(1, 1, "first key"));
    }

    // ---------- Key not present – lower than some entries ----------
    private static Stream<Arguments> keyNotPresentProvider() {
        return Stream.of(Arguments.of(2, 3, "between 1 and 3"), Arguments.of(4, 5, "between 3 and 5"));
    }

    // ---------- Mixed type keys (String) ----------
    private static Stream<Arguments> mixedStringProvider() {
        return Stream.of(Arguments.of("banana", "banana", "exact match"), Arguments.of("apple", "banana", "next higher"), Arguments.of("zebra", null, "greater than any key"), Arguments.of(null, "apple", "null key returns first"));
    }

    // ---------- Single-element map behavior ----------
    private static Stream<Arguments> singleElementProvider() {
        return Stream.of(Arguments.of(42, 42, "exact match"), Arguments.of(10, 42, "lower than sole element"), Arguments.of(100, null, "greater than sole element"));
    }

    // ---------- Map containing only null key ----------
    private static Stream<Arguments> onlyNullProvider() {
        return Stream.of(Arguments.of(null, null, "null key returns null"), Arguments.of(5, null, "non‑null key returns null"));
    }

    // ---------- Custom comparator – descending integers ----------
    private static Stream<Arguments> descendingIntProvider() {
        return Stream.of(Arguments.of(2, 1, "2 → 1 (descending order)"), Arguments.of(5, 5, "exact match"), Arguments.of(0, null, "no ceiling"));
    }

    // ---------- Custom comparator – case‑insensitive strings ----------
    private static Stream<Arguments> caseInsensitiveStringProvider() {
        return Stream.of(Arguments.of("apple", "Apple", "case‑insensitive exact match"), Arguments.of("apricot", "banana", "next higher"), Arguments.of("zoo", null, "greater than any"));
    }

    // ---------- Extreme integer values ----------
    private static Stream<Arguments> extremeIntProvider() {
        return Stream.of(Arguments.of(Integer.MIN_VALUE, Integer.MIN_VALUE, "exact MIN_VALUE"), Arguments.of(-1, 0, "-1 between MIN_VALUE and 0"), Arguments.of(Integer.MAX_VALUE, Integer.MAX_VALUE, "exact MAX_VALUE"), Arguments.of(Integer.MAX_VALUE - 1, Integer.MAX_VALUE, "just below MAX_VALUE"));
    }

    /**
     * Convert a possibly {@code null} key to the internal representation.
     */
    private Object maskNull(Object key) {
        return key == null ? NULL_SENTINEL : key;
    }

//     private K unmask(Object o) {
//         return unmaskNull(o);
//     }

    @Test
    void ceilingKey_exactMatch() {
        assertEquals("banana", map.ceilingKey("banana"));
    }

    @Test
    void ceilingKey_betweenExistingKeys() {
        assertEquals("banana", map.ceilingKey("apricot"));
        assertEquals("cherry", map.ceilingKey("blue"));
    }

    @Test
    void ceilingKey_greaterThanAllNonNullKeys() {
        // When the supplied key is greater than any non‑null key,
        // the method should return the null key (which is considered last)
        assertNull(map.ceilingKey("zebra"));
        // Explicitly request the ceiling of null – null is the last key,
        // so the ceiling of null is null itself
        assertNull(map.ceilingKey(null));
    }

    @Test
    void ceilingKey_nullKeyWhenMapContainsNull() {
        assertNull(map.ceilingKey(null));
    }

    @Test
    void ceilingKey_nullKeyWhenMapDoesNotContainNull() {
        map.remove(null);
        // With no null key present, ceiling(null) should be the first (lowest) key
        assertEquals("apple", map.ceilingKey(null));
    }

    @Test
    void ceilingKey_withCustomComparator() {
        Comparator<String> reverse = Comparator.reverseOrder();
        ConcurrentNavigableMapNullSafe<String, Integer> reverseMap = new ConcurrentNavigableMapNullSafe<>(reverse);
        reverseMap.put("a", 1);
        reverseMap.put("b", 2);
        reverseMap.put("c", 3);
        reverseMap.put(null, 99);
        assertEquals("b", reverseMap.ceilingKey("b"));
        assertEquals("a", reverseMap.ceilingKey("aa"));
        assertNull(reverseMap.ceilingKey("z"));
    }

    @ParameterizedTest(name = "Empty map – key={0} → expected=null ({2})")
    @MethodSource("emptyMapProvider")
    void ceilingKey_emptyMap(Object key, Object expected, String _desc) {
        ConcurrentNavigableMapNullSafe<Object, Integer> emptyMap = new ConcurrentNavigableMapNullSafe<>();
        assertNull(emptyMap.ceilingKey(key));
    }

    @ParameterizedTest(name = "Key present – key={0} → expected={1} ({2})")
    @MethodSource("keyPresentProvider")
    void ceilingKey_keyPresent(Integer key, Integer expected, String _desc) {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(1, "one");
        intMap.put(3, "three");
        intMap.put(5, "five");
        assertEquals(expected, intMap.ceilingKey(key));
    }

    @ParameterizedTest(name = "Key not present – key={0} → expected={1} ({2})")
    @MethodSource("keyNotPresentProvider")
    void ceilingKey_keyNotPresent(Integer key, Integer expected, String _desc) {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(1, "one");
        intMap.put(3, "three");
        intMap.put(5, "five");
        assertEquals(expected, intMap.ceilingKey(key));
    }

    // ---------- Key greater than any entry ----------
    @Test
    void ceilingKey_keyGreaterThanAll() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(1, "one");
        intMap.put(3, "three");
        intMap.put(5, "five");
        assertNull(intMap.ceilingKey(6));
    }

    // ---------- Null key handling (null‑safe wrapper) ----------
    @Test
    void ceilingKey_nullKeyWhenNoNullEntry() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(1, "one");
        intMap.put(2, "two");
        intMap.put(3, "three");
        // No explicit null entry – the wrapper should treat null as before the first key
        assertEquals(1, intMap.ceilingKey(null));
    }

    @ParameterizedTest(name = "String map – key={0} → expected={1} ({2})")
    @MethodSource("mixedStringProvider")
    void ceilingKey_mixedString(String key, String expected, String _desc) {
        assertEquals(expected, map.ceilingKey(key));
    }

    @ParameterizedTest(name = "Single element – key={0} → expected={1} ({2})")
    @MethodSource("singleElementProvider")
    void ceilingKey_singleElement(Integer key, Integer expected, String _desc) {
        ConcurrentNavigableMapNullSafe<Integer, String> singleMap = new ConcurrentNavigableMapNullSafe<>();
        singleMap.put(42, "answer");
        assertEquals(expected, singleMap.ceilingKey(key));
    }

    @ParameterizedTest(name = "Only null key – key={0} → expected={1} ({2})")
    @MethodSource("onlyNullProvider")
    void ceilingKey_onlyNullKey(Object key, Object expected, String _desc) {
        ConcurrentNavigableMapNullSafe<Object, String> nullOnly = new ConcurrentNavigableMapNullSafe<>();
        nullOnly.put(null, "only");
        assertEquals(expected, nullOnly.ceilingKey(key));
    }

    @ParameterizedTest(name = "Descending int comparator – key={0} → expected={1} ({2})")
    @MethodSource("descendingIntProvider")
    void ceilingKey_descendingIntegers(Integer key, Integer expected, String _desc) {
        Comparator<Integer> descending = Comparator.reverseOrder();
        ConcurrentNavigableMapNullSafe<Integer, String> descMap = new ConcurrentNavigableMapNullSafe<>(descending);
        descMap.put(5, "five");
        descMap.put(3, "three");
        descMap.put(1, "one");
        descMap.put(null, "null");
        assertEquals(expected, descMap.ceilingKey(key));
    }

    @ParameterizedTest(name = "Case‑insensitive comparator – key={0} → expected={1} ({2})")
    @MethodSource("caseInsensitiveStringProvider")
    void ceilingKey_caseInsensitiveStrings(String key, String expected, String _desc) {
        Comparator<String> ci = String.CASE_INSENSITIVE_ORDER;
        ConcurrentNavigableMapNullSafe<String, Integer> ciMap = new ConcurrentNavigableMapNullSafe<>(ci);
        ciMap.put("Apple", 1);
        ciMap.put("banana", 2);
        ciMap.put(null, 99);
        assertEquals(expected, ciMap.ceilingKey(key));
    }

    // ---------- Non‑Comparable key type ----------
    @Test
    void ceilingKey_nonComparableKey_throwsClassCastException() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(1, "one");
        intMap.put(2, "two");
        assertThrows(ClassCastException.class, () -> ((ConcurrentNavigableMapNullSafe) intMap).ceilingKey(new Object()));
    }

    @ParameterizedTest(name = "Extreme ints – key={0} → expected={1} ({2})")
    @MethodSource("extremeIntProvider")
    void ceilingKey_extremeIntegers(Integer key, Integer expected, String _desc) {
        ConcurrentNavigableMapNullSafe<Integer, String> map = new ConcurrentNavigableMapNullSafe<>();
        map.put(Integer.MIN_VALUE, "min");
        map.put(0, "zero");
        map.put(Integer.MAX_VALUE, "max");
        assertEquals(expected, map.ceilingKey(key));
    }

    // ---------- Mismatched key type with natural ordering ----------
    @Test
    void ceilingKey_mismatchedKeyTypeNatural_throwsClassCastException() {
        ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
        intMap.put(1, "one");
        intMap.put(2, "two");
        assertThrows(ClassCastException.class, () -> ((ConcurrentNavigableMapNullSafe) intMap).ceilingKey("stringKey"));
    }

    // ---------- Mismatched key type with custom comparator ----------
    @Test
    void ceilingKey_mismatchedKeyTypeComparator_throwsClassCastException() {
        Comparator<String> ci = String.CASE_INSENSITIVE_ORDER;
        ConcurrentNavigableMapNullSafe<String, Integer> ciMap = new ConcurrentNavigableMapNullSafe<>(ci);
        ciMap.put("Apple", 1);
        ciMap.put("banana", 2);
        assertThrows(ClassCastException.class, () -> ((ConcurrentNavigableMapNullSafe) ciMap).ceilingKey(123));
    }

    // ---------- Comparator throws IllegalArgumentException ----------
    @Test
    void ceilingKey_comparatorThrowsIllegalArgumentException() {
        Comparator<String> throwingComparator = (a, b) -> {
            if ("badKey".equals(a) || "badKey".equals(b)) {
                throw new IllegalArgumentException("badKey not allowed");
            }
            return a.compareTo(b);
        };
        ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<>(throwingComparator);
        map.put("good", 1);
        map.put("another", 2);
        assertThrows(IllegalArgumentException.class, () -> map.ceilingKey("badKey"));
    }

    // ---------- Null key with incompatible comparator ----------
    @Test
    void ceilingKey_nullKeyIncompatibleComparator_throwsClassCastException() {
        Comparator<Object> unsafeComparator = (a, b) -> ((String) a).compareTo((String) b);
        ConcurrentNavigableMapNullSafe<Object, Integer> map = new ConcurrentNavigableMapNullSafe<>(unsafeComparator);
        map.put(null, 0);
        assertThrows(ClassCastException.class, () -> ((ConcurrentNavigableMapNullSafe) map).ceilingKey(null));
    }

    /**
     * Convert the internal representation back to the public key type.
     */
//     @SuppressWarnings("unchecked")
//     private K unmaskNull(Object key) {
//         if (key == NULL_SENTINEL)
//             return null;
//         return (K) key;
//     }

//     @Override
//     public V put(K key, V value) {
//         return internalMap.put(maskNull(key), value);
//     }

//     @Override
//     public V get(Object key) {
//         return internalMap.get(maskNull(key));
//     }

//     @Override
//     public V remove(Object key) {
//         return internalMap.remove(maskNull(key));
//     }

//     @Override
//     public boolean containsKey(Object key) {
//         return internalMap.containsKey(maskNull(key));
//     }

//     @Override
//     public int size() {
//         return internalMap.size();
//     }

//     @Override
//     public boolean isEmpty() {
//         return internalMap.isEmpty();
//     }

//     @Override
//     public void clear() {
//         internalMap.clear();
//     }

//     @SuppressWarnings("unchecked")
//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         // The internal entry set works – we just need to hide the sentinel.
//         // A lightweight wrapper is provided to unmask keys on the fly.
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
//                         return new SimpleEntry<>(unmaskNull(e.getKey()), e.getValue());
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

//     @SuppressWarnings("unchecked")
//     @Override
//     public Set<K> keySet() {
//         return new AbstractSet<K>() {
// 
//             @Override
//             public Iterator<K> iterator() {
//                 final Iterator<Object> it = internalMap.keySet().iterator();
//                 return new Iterator<K>() {
// 
//                     @Override
//                     public boolean hasNext() {
//                         return it.hasNext();
//                     }
// 
//                     @Override
//                     public K next() {
//                         return unmaskNull(it.next());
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

//     @Override
//     public Collection<V> values() {
//         return internalMap.values();
//     }

//     @Override
//     public Comparator<? super K> comparator() {
//         return userComparator;
//     }

//     @Override
//     public K firstKey() {
//         return unmaskNull(internalMap.firstKey());
//     }

//     @Override
//     public K lastKey() {
//         return unmaskNull(internalMap.lastKey());
//     }

//     @Override
//     public K ceilingKey(K key) {
//         // Special handling for a public {@code null} key
//         if (key == null) {
//             // If the map actually contains a null entry, the ceiling of null is null.
//             // Otherwise the ceiling of null is the smallest (first) key.
//             if (internalMap.containsKey(NULL_SENTINEL))
//                 return null;
//             return unmaskNull(internalMap.firstKey());
//         }
//         Object candidate = internalMap.ceilingKey(maskNull(key));
//         return unmaskNull(candidate);
//     }

//     @Override
//     public K lowerKey(K key) {
//         if (key == null) {
//             // The null key is the greatest element; there is nothing lower.
//             return internalMap.containsKey(NULL_SENTINEL) ? unmaskNull(internalMap.lowerKey(NULL_SENTINEL)) : null;
//         }
//         Object candidate = internalMap.lowerKey(maskNull(key));
//         return unmaskNull(candidate);
//     }

//     @Override
//     public K floorKey(K key) {
//         if (key == null) {
//             // The floor of null is null itself if present, otherwise the greatest non‑null key.
//             if (internalMap.containsKey(NULL_SENTINEL))
//                 return null;
//             return unmaskNull(internalMap.lastKey());
//         }
//         Object candidate = internalMap.floorKey(maskNull(key));
//         return unmaskNull(candidate);
//     }

//     @Override
//     public K higherKey(K key) {
//         if (key == null) {
//             // Nothing is higher than the sentinel (null) because it is the greatest.
//             return null;
//         }
//         Object candidate = internalMap.higherKey(maskNull(key));
//         return unmaskNull(candidate);
//     }

//     @Override
//     public Entry<K, V> ceilingEntry(K key) {
//         if (key == null) {
//             if (internalMap.containsKey(NULL_SENTINEL))
//                 return new SimpleEntry<>(null, internalMap.get(NULL_SENTINEL));
//             return internalMap.isEmpty() ? null : new SimpleEntry<>(unmaskNull(internalMap.firstKey()), internalMap.get(internalMap.firstKey()));
//         }
//         Entry<Object, V> e = internalMap.ceilingEntry(maskNull(key));
//         return e == null ? null : new SimpleEntry<>(unmaskNull(e.getKey()), e.getValue());
//     }

//     @Override
//     public Entry<K, V> lowerEntry(K key) {
//         if (key == null) {
//             // No entry lower than the sentinel unless a null entry is absent.
//             Entry<Object, V> e = internalMap.lowerEntry(NULL_SENTINEL);
//             return e == null ? null : new SimpleEntry<>(unmaskNull(e.getKey()), e.getValue());
//         }
//         Entry<Object, V> e = internalMap.lowerEntry(maskNull(key));
//         return e == null ? null : new SimpleEntry<>(unmaskNull(e.getKey()), e.getValue());
//     }

//     @Override
//     public Entry<K, V> floorEntry(K key) {
//         if (key == null) {
//             if (internalMap.containsKey(NULL_SENTINEL))
//                 return new SimpleEntry<>(null, internalMap.get(NULL_SENTINEL));
//             Entry<Object, V> e = internalMap.lastEntry();
//             return e == null ? null : new SimpleEntry<>(unmaskNull(e.getKey()), e.getValue());
//         }
//         Entry<Object, V> e = internalMap.floorEntry(maskNull(key));
//         return e == null ? null : new SimpleEntry<>(unmaskNull(e.getKey()), e.getValue());
//     }

//     @Override
//     public Entry<K, V> higherEntry(K key) {
//         if (key == null)
//             return null;
//         Entry<Object, V> e = internalMap.higherEntry(maskNull(key));
//         return e == null ? null : new SimpleEntry<>(unmaskNull(e.getKey()), e.getValue());
//     }

//     @Override
//     public Entry<K, V> firstEntry() {
//         Entry<Object, V> e = internalMap.firstEntry();
//         return e == null ? null : new SimpleEntry<>(unmaskNull(e.getKey()), e.getValue());
//     }

//     @Override
//     public Entry<K, V> lastEntry() {
//         Entry<Object, V> e = internalMap.lastEntry();
//         return e == null ? null : new SimpleEntry<>(unmaskNull(e.getKey()), e.getValue());
//     }

//     @Override
//     public Entry<K, V> pollFirstEntry() {
//         Entry<Object, V> e = internalMap.pollFirstEntry();
//         return e == null ? null : new SimpleEntry<>(unmaskNull(e.getKey()), e.getValue());
//     }

//     @Override
//     public Entry<K, V> pollLastEntry() {
//         Entry<Object, V> e = internalMap.pollLastEntry();
//         return e == null ? null : new SimpleEntry<>(unmaskNull(e.getKey()), e.getValue());
//     }

//     @Override
//     public NavigableMap<K, V> subMap(K fromKey, boolean fromInclusive, K toKey, boolean toInclusive) {
//         Object f = maskNull(fromKey);
//         Object t = maskNull(toKey);
//         NavigableMap<Object, V> sub = internalMap.subMap(f, fromInclusive, t, toInclusive);
//         return new ConcurrentNavigableMapNullSafe<>(userComparator) {
// 
//             {
//                 this.internalMap.clear();
//                 this.internalMap.putAll(sub);
//             }
//         };
//     }

//     @Override
//     public NavigableMap<K, V> headMap(K toKey, boolean inclusive) {
//         Object t = maskNull(toKey);
//         NavigableMap<Object, V> sub = internalMap.headMap(t, inclusive);
//         return new ConcurrentNavigableMapNullSafe<>(userComparator) {
// 
//             {
//                 this.internalMap.clear();
//                 this.internalMap.putAll(sub);
//             }
//         };
//     }

//     @Override
//     public NavigableMap<K, V> tailMap(K fromKey, boolean inclusive) {
//         Object f = maskNull(fromKey);
//         NavigableMap<Object, V> sub = internalMap.tailMap(f, inclusive);
//         return new ConcurrentNavigableMapNullSafe<>(userComparator) {
// 
//             {
//                 this.internalMap.clear();
//                 this.internalMap.putAll(sub);
//             }
//         };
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
//     public NavigableSet<K> navigableKeySet() {
//         return new AbstractSet<K>() {
// 
//             @Override
//             public Iterator<K> iterator() {
//                 final Iterator<Object> it = internalMap.navigableKeySet().iterator();
//                 return new Iterator<K>() {
// 
//                     @Override
//                     public boolean hasNext() {
//                         return it.hasNext();
//                     }
// 
//                     @Override
//                     public K next() {
//                         return unmaskNull(it.next());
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

//     @Override
//     public NavigableSet<K> descendingKeySet() {
//         // descending view also respects the sentinel‑as‑last rule because the
//         // internal comparator treats the sentinel as greater than everything.
//         return new AbstractSet<K>() {
// 
//             @Override
//             public Iterator<K> iterator() {
//                 final Iterator<Object> it = internalMap.descendingKeySet().iterator();
//                 return new Iterator<K>() {
// 
//                     @Override
//                     public boolean hasNext() {
//                         return it.hasNext();
//                     }
// 
//                     @Override
//                     public K next() {
//                         return unmaskNull(it.next());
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

//     @Override
//     public NavigableMap<K, V> descendingMap() {
//         // The descending map must also mask/unmask keys.
//         NavigableMap<Object, V> d = internalMap.descendingMap();
//         return new ConcurrentNavigableMapNullSafe<>(userComparator) {
// 
//             {
//                 this.internalMap.clear();
//                 this.internalMap.putAll(d);
//             }
//         };
//     }

//     @Override
//     public V putIfAbsent(K key, V value) {
//         return internalMap.putIfAbsent(maskNull(key), value);
//     }

    @Override
    public boolean remove(Object key, Object value) {
        return internalMap.remove(maskNull(key), value);
    }

//     @Override
//     public boolean replace(K key, V oldValue, V newValue) {
//         return internalMap.replace(maskNull(key), oldValue, newValue);
//     }

//     @Override
//     public V replace(K key, V value) {
//         return internalMap.replace(maskNull(key), value);
//     }
}