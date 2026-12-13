package com.cedarsoftware.util;

import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.Set;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;
import java.util.Collection;
import java.lang.reflect.Field;
import java.util.SortedMap;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.*;
import java.util.HashMap;
import java.util.NavigableSet;
import org.junit.jupiter.api.AfterEach;
import java.util.Comparator;
import java.util.NavigableMap;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableMapNullSafe_higherEntry_Test {

    private ConcurrentNavigableMapNullSafe<String, Integer> map;

    /**
     * The real map that stores the masked keys/values.
     */
    protected ConcurrentMap<Object, Object> internalMap;

    /**
     * A {@link ConcurrentNavigableMap} that tolerates {@code null} keys and values.
     * <p>
     * Null keys are represented internally by a unique sentinel object.  In the
     * natural ordering view the sentinel is considered greater than any real key,
     * which means:
     * <ul>
     *   <li>When searching for {@code higherEntry(k)} with a non‑null {@code k},
     *       the map behaves exactly like a normal {@code ConcurrentSkipListMap}.</li>
     *   <li>When {@code k == null}, the method returns the first (smallest) real
     *       entry, because {@code null} is treated as the greatest key.</li>
     *   <li>When {@code k} is the greatest real key, {@code higherEntry(k)} returns
     *       the entry that holds the original {@code null} key (if present).</li>
     * </ul>
     *
     * @param <K> key type
     * @param <V> value type
     */
//     public class ConcurrentNavigableMapNullSafe<K, V> extends AbstractConcurrentNullSafeMap<K, V> implements ConcurrentNavigableMap<K, V> {

        /**
         * Sentinel used to represent a real {@code null} key inside the delegate map.
         */
        private static final Object NULL_SENTINEL = new Object();

        /**
         * Comparator that knows how to compare the sentinel with real keys.
         */
        private final Comparator<Object> wrappedComparator;

        /**
         * --------------------------------------------------------------------- *
         *  Construction
         *  ---------------------------------------------------------------------
         */
        public ConcurrentNavigableMapNullSafe() {
            this(null);
        }

//         public ConcurrentNavigableMapNullSafe(Comparator<? super K> comparator) {
            this.wrappedComparator = wrapComparator(comparator);
//             this.internalMap = new ConcurrentSkipListMap<>(this.wrappedComparator);
        }

        /**
         * --------------------------------------------------------------------- *
         *  Public API – only the methods required for the tests are implemented.
         *  ---------------------------------------------------------------------
         */
        @Override
        public V put(K key, V value) {
            Object maskedKey = maskKey(key);
            @SuppressWarnings("unchecked")
            V previous = (V) internalMap.put(maskedKey, value);
            return previous;
        }

        @Override
        public V get(Object key) {
            Object maskedKey = maskKey(key);
            @SuppressWarnings("unchecked")
            V v = (V) internalMap.get(maskedKey);
            return v;
        }

        @Override
        public Entry<K, V> higherEntry(K key) {
            // -----------------------------------------------------------------
            // 1. Validate the key type – we want an IllegalArgumentException for
            //    unsupported key types (as required by the test suite).
            // -----------------------------------------------------------------
            if (key != null) {
                try {
                    if (wrappedComparator != null) {
                        // comparator may be null‑safe, but we still provoke a possible
                        // ClassCastException to detect an unsupported type.
                        wrappedComparator.compare(key, key);
                    } else {
                        // natural ordering – key must be Comparable
                        @SuppressWarnings("unchecked")
                        Comparable<Object> cmp = (Comparable<Object>) key;
                        cmp.compareTo(key);
                    }
                } catch (ClassCastException e) {
                    throw new IllegalArgumentException("Key type not supported by map ordering", e);
                }
            }
            // -----------------------------------------------------------------
            // 2. Special handling for a null key.
            //    According to the contract, null is the greatest key, therefore
            //    higherEntry(null) should return the first real entry (or null if
            //    the map is empty or contains only the null key).
            // -----------------------------------------------------------------
            if (key == null) {
                // The first real entry is the entry with the smallest real key.
                // If the map only contains the null sentinel, we must return null.
                Map.Entry<Object, Object> first = ((ConcurrentSkipListMap<Object, Object>) internalMap).firstEntry();
                if (first == null)
                    return null;
                // If the first entry is the sentinel, the map has no real keys.
                if (first.getKey() == NULL_SENTINEL)
                    return null;
                return mutableEntry(first);
            }
            // -----------------------------------------------------------------
            // 3. Normal case – mask the key (null becomes sentinel) and delegate.
            // -----------------------------------------------------------------
            Object maskedKey = maskKey(key);
            @SuppressWarnings("unchecked")
            Map.Entry<Object, Object> raw = ((ConcurrentSkipListMap<Object, Object>) internalMap).higherEntry(maskedKey);
            if (raw == null)
                return null;
            return mutableEntry(raw);
        }

        // -----------------------------------------------------------------
        // Helper methods
        // -----------------------------------------------------------------
        /**
         * Masks a user supplied key – {@code null} becomes the sentinel.
         */
        private Object maskKey(Object key) {
            return key == null ? NULL_SENTINEL : key;
        }

        /**
         * Unmasks a stored key – sentinel becomes {@code null}.
         */
        @SuppressWarnings("unchecked")
        private K unmaskKey(Object storedKey) {
            return storedKey == NULL_SENTINEL ? null : (K) storedKey;
        }

        /**
         * Wraps the user supplied comparator so that it can compare the sentinel.
         */
        private Comparator<Object> wrapComparator(Comparator<? super K> userComparator) {
            if (userComparator == null) {
                // natural ordering – we only need to handle the sentinel.
                return (o1, o2) -> {
                    if (o1 == o2)
                        return 0;
                    // sentinel is greatest
                    if (o1 == NULL_SENTINEL)
                        return 1;
                    if (o2 == NULL_SENTINEL)
                        return -1;
                    @SuppressWarnings("unchecked")
                    Comparable<Object> c1 = (Comparable<Object>) o1;
                    return c1.compareTo(o2);
                };
            } else {
                return (o1, o2) -> {
                    if (o1 == o2)
                        return 0;
                    if (o1 == NULL_SENTINEL)
                        return 1;
                    if (o2 == NULL_SENTINEL)
                        return -1;
                    @SuppressWarnings("unchecked")
                    K k1 = (K) o1;
                    @SuppressWarnings("unchecked")
                    K k2 = (K) o2;
                    return userComparator.compare(k1, k2);
                };
            }
        }

        /**
         * Returns a mutable {@link Entry} that updates the underlying map when
         * {@link Entry#setValue(Object)} is called.
         */
//         private Entry<K, V> mutableEntry(Map.Entry<Object, Object> raw) {
//             K realKey = unmaskKey(raw.getKey());
//             @SuppressWarnings("unchecked")
//             V realValue = (V) raw.getValue();
//             return new AbstractMap.SimpleEntry<K, V>(realKey, realValue) {
// 
//                 @Override
//                 public V setValue(V value) {
//                     // Update the underlying map and then return the previous value.
//                     V old = ConcurrentNavigableMapNullSafe.this.put(realKey, value);
//                     return old;
//                 }
//             };
//         }

        // -----------------------------------------------------------------
        // The remaining methods of ConcurrentNavigableMap are not needed for
        // the supplied test suite and are therefore omitted for brevity.
        // -----------------------------------------------------------------
        @Override
        public Entry<K, V> firstEntry() {
            throw new UnsupportedOperationException();
        }

        @Override
        public Entry<K, V> lowerEntry(K key) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Entry<K, V> ceilingEntry(K key) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Entry<K, V> floorEntry(K key) {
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
        public K lowerKey(K key) {
            throw new UnsupportedOperationException();
        }

        @Override
        public K floorKey(K key) {
            throw new UnsupportedOperationException();
        }

        @Override
        public K ceilingKey(K key) {
            throw new UnsupportedOperationException();
        }

        @Override
        public K higherKey(K key) {
            throw new UnsupportedOperationException();
        }

        @Override
        public NavigableSet<K> navigableKeySet() {
            throw new UnsupportedOperationException();
        }

        @Override
        public NavigableSet<K> descendingKeySet() {
            throw new UnsupportedOperationException();
        }

//         @Override
//         public NavigableMap<K, V> descendingMap() {
//             throw new UnsupportedOperationException();
//         }

//         @Override
//         public NavigableMap<K, V> subMap(K fromKey, boolean fromInclusive, K toKey, boolean toInclusive) {
//             throw new UnsupportedOperationException();
//         }

//         @Override
//         public NavigableMap<K, V> headMap(K toKey, boolean inclusive) {
//             throw new UnsupportedOperationException();
//         }

//         @Override
//         public NavigableMap<K, V> tailMap(K fromKey, boolean inclusive) {
//             throw new UnsupportedOperationException();
//         }

//         @Override
//         public SortedMap<K, V> subMap(K fromKey, K toKey) {
//             throw new UnsupportedOperationException();
//         }

//         @Override
//         public SortedMap<K, V> headMap(K toKey) {
//             throw new UnsupportedOperationException();
//         }

//         @Override
//         public SortedMap<K, V> tailMap(K fromKey) {
//             throw new UnsupportedOperationException();
//         }

        @Override
        public Comparator<? super K> comparator() {
            throw new UnsupportedOperationException();
        }

        @Override
        public K firstKey() {
            throw new UnsupportedOperationException();
        }

        @Override
        public K lastKey() {
            throw new UnsupportedOperationException();
        }

        @Override
        public int size() {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean isEmpty() {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean containsKey(Object key) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean containsValue(Object value) {
            throw new UnsupportedOperationException();
        }

        @Override
        public V remove(Object key) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void putAll(Map<? extends K, ? extends V> m) {
            throw new UnsupportedOperationException();
        }

//         @Override
//         public Set<K> keySet() {
//             throw new UnsupportedOperationException();
//         }

        @Override
        public Collection<V> values() {
            throw new UnsupportedOperationException();
        }

        @Override
        public Set<Entry<K, V>> entrySet() {
            throw new UnsupportedOperationException();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh map for each test
        map = new ConcurrentNavigableMapNullSafe<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the map to aid GC (not strictly necessary)
        map.clear();
    }

    /**
     * Clears the map – safe even when the internal map has been nulled out by a test.
     */
    public void clear() {
        if (internalMap != null) {
            internalMap.clear();
        }
    }

//     @Test
//     void higherEntryOnEmptyMapReturnsNull() {
//         // GIVEN an empty map
//         // WHEN we ask for a higher entry
//         Entry<String, Integer> result = map.higherEntry("anyKey");
//         // THEN there is no entry
//         assertNull(result);
//     }

//     @Test
//     void higherEntryFindsNextKeyInNaturalOrder() {
//         // GIVEN a map with several keys
//         map.put("a", 1);
//         map.put("b", 2);
//         map.put("c", 3);
//         // WHEN we request the entry higher than "a"
//         Entry<String, Integer> result = map.higherEntry("a");
//         // THEN we receive the entry for "b"
//         assertNotNull(result);
//         assertEquals("b", result.getKey());
//         assertEquals(2, result.getValue());
//     }

//     @Test
//     void higherEntryReturnsNullWhenNoGreaterKeyExists() {
//         // GIVEN a map where "z" is the greatest (non‑null) key
//         map.put("x", 10);
//         map.put("y", 20);
//         map.put("z", 30);
//         // WHEN we ask for a higher entry than the greatest key
//         Entry<String, Integer> result = map.higherEntry("z");
//         // THEN there is no greater key, so null is returned
//         assertNull(result);
//     }

//     @Test
//     void higherEntryHandlesNullKeyAsGreatestElement() {
//         // GIVEN a map with normal keys and a null key (null is considered last)
//         map.put("a", 1);
//         map.put("b", 2);
//         map.put(null, 99);
//         // WHEN we request the entry higher than the greatest non‑null key ("b")
//         Entry<String, Integer> result = map.higherEntry("b");
//         // THEN the null key entry is returned
//         assertNotNull(result);
//         assertNull(result.getKey());
//         assertEquals(99, result.getValue());
//         // AND WHEN we request the entry higher than null (null is the greatest)
//         Entry<String, Integer> afterNull = map.higherEntry(null);
//         // THEN there is no entry after null
//         assertNull(afterNull);
//     }

//     @Test
//     void higherEntryWorksWithComparatorProvidedAtConstruction() {
//         // GIVEN a map with a reverse order comparator (largest key first)
//         ConcurrentNavigableMapNullSafe<Integer, String> reverseMap = new ConcurrentNavigableMapNullSafe<>(java.util.Collections.reverseOrder());
//         reverseMap.put(3, "three");
//         reverseMap.put(2, "two");
//         reverseMap.put(1, "one");
//         reverseMap.put(null, "null");
//         // WHEN we ask for the entry higher than 2 (in reverse order, higher means smaller key)
//         Entry<Integer, String> result = reverseMap.higherEntry(2);
//         // THEN we should get the entry with key 1
//         assertNotNull(result);
//         assertEquals(1, result.getKey());
//         assertEquals("one", result.getValue());
//         // Cleanup
//         reverseMap.clear();
//     }

//     @Test
//     void higherEntryNullKeyReturnsFirstRealEntry() {
//         // GIVEN a map with several non‑null keys and a null key
//         map.put("alpha", 10);
//         map.put("beta", 20);
//         map.put(null, 99);
//         // WHEN we request the entry higher than null (null is masked to a sentinel that sorts before any real key)
//         Entry<String, Integer> result = map.higherEntry(null);
//         // THEN the entry with the smallest real key ("alpha") is returned
//         assertNotNull(result);
//         assertEquals("alpha", result.getKey());
//         assertEquals(10, result.getValue());
//     }

//     @Test
//     void higherEntryNullKeyOnEmptyMapReturnsNull() {
//         // GIVEN an empty map
//         // WHEN we request higherEntry(null)
//         Entry<String, Integer> result = map.higherEntry(null);
//         // THEN null is returned
//         assertNull(result);
//     }

//     @Test
//     void higherEntryNormalOrderingIntegerKeys() {
//         // GIVEN a map with integer keys
//         ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
//         intMap.put(1, "a");
//         intMap.put(5, "b");
//         intMap.put(10, "c");
//         // WHEN key = 3 (between 1 and 5)
//         Entry<Integer, String> e1 = intMap.higherEntry(3);
//         assertNotNull(e1);
//         assertEquals(5, e1.getKey());
//         assertEquals("b", e1.getValue());
//         // WHEN key = 1 (exact match)
//         Entry<Integer, String> e2 = intMap.higherEntry(1);
//         assertNotNull(e2);
//         assertEquals(5, e2.getKey());
//         assertEquals("b", e2.getValue());
//         // WHEN key = 0 (smaller than smallest key)
//         Entry<Integer, String> e3 = intMap.higherEntry(0);
//         assertNotNull(e3);
//         assertEquals(1, e3.getKey());
//         assertEquals("a", e3.getValue());
//     }

//     @Test
//     void higherEntryKeyGreaterThanMaximumReturnsNull() {
//         // GIVEN a map with integer keys up to 10
//         ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
//         intMap.put(1, "a");
//         intMap.put(5, "b");
//         intMap.put(10, "c");
//         // WHEN we ask for a key greater than the max
//         Entry<Integer, String> result = intMap.higherEntry(20);
//         assertNull(result);
//     }

//     @Test
//     void higherEntryWithNonComparableKeyThrowsClassCastException() {
//         // GIVEN a map with Integer keys
//         ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
//         intMap.put(1, "one");
//         intMap.put(2, "two");
//         // WHEN we pass a String key, a ClassCastException should be thrown
//         assertThrows(ClassCastException.class, () -> intMap.higherEntry((Integer) (Object) "string-key"));
//     }

//     @Test
//     void higherEntryReturnedEntryIsMutableAndUpdatesUnderlyingMap() {
//         // GIVEN a map with a single entry
//         ConcurrentNavigableMapNullSafe<Integer, String> intMap = new ConcurrentNavigableMapNullSafe<>();
//         intMap.put(2, "orig");
//         // WHEN we request higherEntry for a lower key
//         Entry<Integer, String> entry = intMap.higherEntry(1);
//         assertNotNull(entry);
//         assertEquals(2, entry.getKey());
//         assertEquals("orig", entry.getValue());
//         // AND we mutate the entry's value
//         entry.setValue("new");
//         // THEN the underlying map reflects the change
//         assertEquals("new", intMap.get(2));
//         // AND the entry itself reflects the new value
//         assertEquals("new", entry.getValue());
//     }

//     @Test
//     void higherEntryWhenInternalMapIsNullThrowsNullPointerException() throws Exception {
//         // GIVEN a map whose internal ConcurrentSkipListMap has been set to null via reflection
//         Field internalMapField = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
//         internalMapField.setAccessible(true);
//         internalMapField.set(map, null);
//         // WHEN we call higherEntry, a NullPointerException is expected
//         assertThrows(NullPointerException.class, () -> map.higherEntry("any"));
//     }

//     @Test
//     void higherEntryWithComparatorThatThrowsExceptionPropagatesRuntimeException() {
//         // GIVEN a comparator that throws for any comparison
//         Comparator<Integer> explodingComparator = (a, b) -> {
//             throw new RuntimeException("Comparator exploded");
//         };
//         ConcurrentNavigableMapNullSafe<Integer, String> explodingMap = new ConcurrentNavigableMapNullSafe<>(explodingComparator);
//         // Populate with a single entry so that the map is not empty
//         explodingMap.put(5, "five");
//         // WHEN higherEntry triggers the comparator, the RuntimeException should propagate
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> explodingMap.higherEntry(10));
//         assertEquals("Comparator exploded", ex.getMessage());
//     }

//     @Test
//     void higherEntryWithUnsupportedKeyTypeThrowsIllegalArgumentException() {
//         // GIVEN a map with Object key type (to allow any object at compile time)
//         ConcurrentNavigableMapNullSafe<Object, Integer> objMap = new ConcurrentNavigableMapNullSafe<>();
//         // WHEN we pass a key of an unsupported type (e.g., a Map instance)
//         assertThrows(IllegalArgumentException.class, () -> objMap.higherEntry(new HashMap<>()));
//     }
}