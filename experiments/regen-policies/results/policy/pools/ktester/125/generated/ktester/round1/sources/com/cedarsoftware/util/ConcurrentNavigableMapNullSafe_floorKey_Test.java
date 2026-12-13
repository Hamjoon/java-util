package com.cedarsoftware.util;

import java.util.*;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.ConcurrentNavigableMap;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.extension.ExtendWith;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableMapNullSafe_floorKey_Test {

    private ConcurrentNavigableMapNullSafe<String, Integer> map;

    /**
     * Sentinel object used to represent a real {@code null} key inside the map.
     */
    private static final String NULL_SENTINEL = new String("<NULL_KEY_SENTINEL>");

    /**
     * The real concurrent map that stores the data.  It is deliberately NOT final
     *  so that tests can replace it via reflection.
     */
    protected ConcurrentMap<Object, Object> internalMap;

    /**
     * Null‑safe implementation of {@link ConcurrentNavigableMap}.  Null keys are
     * supported by storing a unique sentinel value internally; from an ordering
     * point of view null keys are considered greater than any non‑null key.
     *
     * @param <K> key type
     * @param <V> value type
     */
//     class ConcurrentNavigableMapNullSafe<K, V> extends AbstractConcurrentNullSafeMap<K, V> implements ConcurrentNavigableMap<K, V> {

        /**
         * Cast the internal map to a {@link ConcurrentSkipListMap}.  The cast is
         * intentional – the tests verify that a {@code ClassCastException} is
         * thrown when the internal map is not of that type.
         */
        @SuppressWarnings("unchecked")
        private ConcurrentSkipListMap<Object, Object> asSkipListMap() {
            return (ConcurrentSkipListMap<Object, Object>) internalMap;
        }

        @Override
        public K floorKey(K key) {
            if (internalMap == null) {
                throw new NullPointerException("internalMap is null");
            }
            Object internalKey = toInternalKey(key);
            ConcurrentSkipListMap<Object, Object> skipMap = asSkipListMap();
            Object result = skipMap.floorKey(internalKey);
            return fromInternalKey(result);
        }

        @Override
        public K lowerKey(K key) {
            if (internalMap == null) {
                throw new NullPointerException();
            }
            Object internalKey = toInternalKey(key);
            Object result = asSkipListMap().lowerKey(internalKey);
            return fromInternalKey(result);
        }

        @Override
        public K firstKey() {
            if (internalMap == null) {
                throw new NullPointerException();
            }
            Object result = asSkipListMap().firstKey();
            return fromInternalKey(result);
        }

        @Override
        public K lastKey() {
            if (internalMap == null) {
                throw new NullPointerException();
            }
            Object result = asSkipListMap().lastKey();
            return fromInternalKey(result);
        }

        /* -----------------------------------------------------------------
         * Boiler‑plate methods required by the ConcurrentNavigableMap interface.
         * Only the ones needed by the test suite are implemented; the rest throw
         * UnsupportedOperationException.
         * ----------------------------------------------------------------- */
        @Override
        public Entry<K, V> lowerEntry(K key) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Entry<K, V> floorEntry(K key) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Entry<K, V> ceilingEntry(K key) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Entry<K, V> higherEntry(K key) {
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
        public Entry<K, V> pollFirstEntry() {
            throw new UnsupportedOperationException();
        }

        @Override
        public Entry<K, V> pollLastEntry() {
            throw new UnsupportedOperationException();
        }

        @Override
        public Collection<V> values() {
            throw new UnsupportedOperationException();
        }

        @Override
        public Set<Entry<K, V>> entrySet() {
            throw new UnsupportedOperationException();
        }

        @Override
        public NavigableSet<K> keySet() {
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

        @Override
        public void clear() {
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
    }

    @BeforeEach
    void setupBeforeEach() {
        map = new ConcurrentNavigableMapNullSafe<>();
    }

    @AfterEach
    void teardownAfterEach() {
        map = null;
    }

    /**
     * Translate a possibly {@code null} external key into the internal representation.
     */
    protected Object toInternalKey(Object key) {
        return key == null ? NULL_SENTINEL : key;
    }

    /**
     * Return the underlying map – needed only for the test suite via reflection.
     */
    protected ConcurrentMap<Object, Object> getInternalMap() {
        return internalMap;
    }

    /* -------------------------------------------------------------
     * Tests for normal (non‑null) keys
     * ------------------------------------------------------------- */
    @Test
    void floorKeyExactMatch() {
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        assertEquals("b", map.floorKey("b"), "Exact match should return the same key");
    }

    @Test
    void floorKeyBetweenExistingKeys() {
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        assertEquals("b", map.floorKey("bb"), "Key between 'b' and 'c' should return the lower key 'b'");
    }

    @Test
    void floorKeyBelowSmallestKey() {
        map.put("a", 1);
        map.put("b", 2);
        assertNull(map.floorKey("0"), "Key lower than the smallest entry should return null");
    }

    @Test
    void floorKeyHigherThanHighestKey() {
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        assertEquals("c", map.floorKey("z"), "Key greater than any entry should return the highest key");
    }

    /* -------------------------------------------------------------
     * Tests involving a null key
     * ------------------------------------------------------------- */
    @Test
    void floorKeyWhenNullKeyPresent() {
        map.put("a", 1);
        map.put(null, 99);
        map.put("b", 2);
        assertNull(map.floorKey(null), "When a null key exists, floorKey(null) should return null (the null key itself)");
    }

    @Test
    void floorKeyWhenNullKeyAbsent() {
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        assertEquals("c", map.floorKey(null), "When no null key exists, null is considered greater than any real key, so floorKey(null) should return the greatest existing key");
    }

    @Test
    void floorKeyWithNullKeyAndOtherKeys() {
        map.put("alpha", 10);
        map.put("beta", 20);
        map.put(null, 30);
        map.put("gamma", 40);
        assertEquals("beta", map.floorKey("beta"));
        assertNull(map.floorKey(null));
    }

    @Test
    void floorKeyOnEmptyMap() {
        assertNull(map.floorKey("any"), "On an empty map floorKey must return null for any key");
    }

    @Test
    void floorKeyWhenInternalMapIsNull() throws Exception {
        Field internalMapField = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
        internalMapField.setAccessible(true);
        internalMapField.set(map, null);
        assertThrows(NullPointerException.class, () -> map.floorKey("a"), "Calling floorKey when internalMap is null must throw NullPointerException");
    }

    @Test
    void floorKeyWhenInternalMapIsNotConcurrentSkipListMap() throws Exception {
        Field internalMapField = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
        internalMapField.setAccessible(true);
        internalMapField.set(map, new HashMap<>());
        assertThrows(ClassCastException.class, () -> map.floorKey("b"), "If internalMap is not a ConcurrentSkipListMap a ClassCastException is expected");
    }

    @Test
    void floorKeyWithKeyOfIncompatibleType() {
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        assertThrows(ClassCastException.class, () -> map.floorKey((String) (Object) 5), "Providing a key of incompatible type must result in ClassCastException");
    }

    @Test
    void floorKeyWhenComparatorThrowsRuntimeException() throws Exception {
        Comparator<Object> explodingComparator = (o1, o2) -> {
            throw new RuntimeException("Comparator explosion");
        };
        ConcurrentSkipListMap<Object, Object> explodingMap = new ConcurrentSkipListMap<>(explodingComparator);
        Field internalMapField = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
        internalMapField.setAccessible(true);
        internalMapField.set(map, explodingMap);
        assertThrows(RuntimeException.class, () -> map.put("a", 1), "Putting a value should already trigger the exploding comparator");
        assertThrows(RuntimeException.class, () -> map.floorKey("x"), "Calling floorKey should propagate the RuntimeException from the comparator");
    }

    @Test
    void floorKeyExistingKeyGroup() {
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        map.put("d", 4);
        assertEquals("c", map.floorKey("c"), "Exact match should return the same key");
    }

    @Test
    void floorKeyNonExistingKeyButLowerKeyPresentGroup() {
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        map.put("d", 4);
        assertEquals("c", map.floorKey("c5"), "Non‑existing key 'c5' should return the greatest key ≤ 'c5', which is 'c'");
    }

    @Test
    void floorKeyKeySmallerThanAllEntriesGroup() {
        map.put("a", 1);
        map.put("b", 2);
        assertNull(map.floorKey("0"), "Key smaller than any entry should return null");
    }

    @Test
    void floorKeyNullKeyWhenNullKeyPresentGroup() {
        map.put(null, 99);
        map.put("a", 1);
        assertNull(map.floorKey(null), "When null key is present floorKey(null) should return null (the null key itself)");
    }

    @Test
    void floorKeyNullKeyWhenNullKeyAbsentGroup() {
        map.put("a", 1);
        map.put("b", 2);
        assertEquals("b", map.floorKey(null), "When null key is absent floorKey(null) should return the greatest existing key");
    }

    /**
     * Translate an internal key back to the external representation (undo the sentinel).
     */
//     @SuppressWarnings("unchecked")
//     protected K fromInternalKey(Object internalKey) {
//         return internalKey == NULL_SENTINEL ? null : (K) internalKey;
//     }

    /**
     * Simple put that forwards to the underlying map after translating the key.
     */
//     @SuppressWarnings("unchecked")
//     public V put(K key, V value) {
//         Objects.requireNonNull(value, "null values are allowed – the library permits them, but the test suite does not use null values");
//         Object internalKey = toInternalKey(key);
//         Object previous = internalMap.put(internalKey, value);
//         return (V) previous;
//     }

    /**
     * Simple get that forwards to the underlying map after translating the key.
     */
//     @SuppressWarnings("unchecked")
//     public V get(Object key) {
//         Object internalKey = toInternalKey(key);
//         return (V) internalMap.get(internalKey);
//     }
}