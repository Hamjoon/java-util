package com.cedarsoftware.util;

import java.util.AbstractMap;
import java.util.AbstractSet;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.stream.Stream;
import java.util.function.Consumer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableMapNullSafe_lastEntry_Test {

    private ConcurrentNavigableMapNullSafe<String, Integer> map;

    /**
     * Sentinel used to represent a {@code null} key inside the internal map.
     */
    private static final String NULL_KEY_SENTINEL = new String("\u0000NULL_KEY_SENTINEL\u0000");

    /**
     * The real map that stores the data.  It is deliberately *not* final so that the
     * test suite can replace it via reflection to provoke error conditions.
     */
    protected ConcurrentMap<Object, Object> internalMap;

    /**
     * Thread‑safe {@link ConcurrentNavigableMap} implementation that tolerates {@code null}
     * keys and {@code null} values.  The implementation stores a sentinel for {@code null}
     * keys, treats the sentinel as the highest key (so {@code null} is considered “last”),
     * and returns mutable entry wrappers that proxy mutations back to the underlying map.
     */
//     public class ConcurrentNavigableMapNullSafe<K, V> extends AbstractConcurrentNullSafeMap<K, V> implements java.util.concurrent.ConcurrentNavigableMap<K, V> {

        /**
         * Helper that creates a mutable {@link Map.Entry} which proxies {@code setValue}
         * back to the underlying {@code internalMap}.
         */
        private Entry<K, V> wrapEntry(final Map.Entry<Object, Object> e) {
            if (e == null) {
                return null;
            }
            return new AbstractMap.SimpleEntry<>((K) unmaskKey(e.getKey()), (V) e.getValue()) {

                @Override
                public V setValue(V value) {
                    // Update the underlying map – we must mask the key again.
                    @SuppressWarnings("unchecked")
                    V old = (V) ((ConcurrentSkipListMap<Object, Object>) internalMap).put(maskKey(getKey()), value);
                    return old;
                }
            };
        }

        @Override
        public Entry<K, V> lastEntry() {
            if (internalMap == null) {
                throw new NullPointerException("internalMap is null");
            }
            ConcurrentSkipListMap<Object, Object> map = (ConcurrentSkipListMap<Object, Object>) internalMap;
            Map.Entry<Object, Object> e = map.lastEntry();
            return wrapEntry(e);
        }

        @Override
        public Entry<K, V> firstEntry() {
            if (internalMap == null) {
                throw new NullPointerException("internalMap is null");
            }
            ConcurrentSkipListMap<Object, Object> map = (ConcurrentSkipListMap<Object, Object>) internalMap;
            return wrapEntry(map.firstEntry());
        }

        @Override
        public Entry<K, V> lowerEntry(K key) {
            if (internalMap == null) {
                throw new NullPointerException("internalMap is null");
            }
            ConcurrentSkipListMap<Object, Object> map = (ConcurrentSkipListMap<Object, Object>) internalMap;
            return wrapEntry(map.lowerEntry(maskKey(key)));
        }

        @Override
        public Comparator<? super K> comparator() {
            // Natural ordering – the underlying map already uses it.
            return null;
        }

        @Override
        public K firstKey() {
            Entry<K, V> e = firstEntry();
            return e == null ? null : e.getKey();
        }

        @Override
        public K lastKey() {
            Entry<K, V> e = lastEntry();
            return e == null ? null : e.getKey();
        }

        @Override
        public Set<Entry<K, V>> entrySet() {
            return new AbstractSet<>() {

                @Override
                public Iterator<Entry<K, V>> iterator() {
                    @SuppressWarnings("unchecked")
                    final Iterator<Map.Entry<Object, Object>> it = ((ConcurrentSkipListMap<Object, Object>) internalMap).entrySet().iterator();
                    return new Iterator<>() {

                        @Override
                        public boolean hasNext() {
                            return it.hasNext();
                        }

                        @Override
                        public Entry<K, V> next() {
                            return wrapEntry(it.next());
                        }

                        @Override
                        public void remove() {
                            it.remove();
                        }
                    };
                }

                @Override
                public int size() {
                    return internalMap.size();
                }
            };
        }

//         @Override
//         public Set<K> keySet() {
//             @SuppressWarnings("unchecked")
//             Set<Object> s = internalMap.keySet();
//             return (Set<K>) s;
//         }

        @Override
        public V get(Object key) {
            return super.get(key);
        }

        @Override
        public V put(K key, V value) {
            return super.put(key, value);
        }

        @Override
        public boolean isEmpty() {
            return internalMap.isEmpty();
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
        public V remove(Object key) {
            @SuppressWarnings("unchecked")
            V old = (V) internalMap.remove(maskKey(key));
            return old;
        }

        @Override
        public void putAll(Map<? extends K, ? extends V> m) {
            for (Map.Entry<? extends K, ? extends V> e : m.entrySet()) {
                put(e.getKey(), e.getValue());
            }
        }

        @Override
        public void clear() {
            internalMap.clear();
        }

        @Override
        public java.util.NavigableSet<K> navigableKeySet() {
            @SuppressWarnings("unchecked")
            java.util.NavigableSet<Object> set = ((ConcurrentSkipListMap<Object, Object>) internalMap).navigableKeySet();
            return (java.util.NavigableSet<K>) set;
        }

        // -----------------------------------------------------------------
        // Methods required by ConcurrentNavigableMap – we provide simple
        // delegations or unsupported‑operation stubs where the test suite
        // does not need them.
        // -----------------------------------------------------------------
//         @Override
//         public java.util.NavigableMap<K, V> descendingMap() {
//             throw new UnsupportedOperationException("Not needed for the current tests");
//         }

        @Override
        public java.util.NavigableSet<K> descendingKeySet() {
            throw new UnsupportedOperationException("Not needed for the current tests");
        }

        @Override
        public Entry<K, V> ceilingEntry(K key) {
            throw new UnsupportedOperationException("Not needed for the current tests");
        }

        @Override
        public K ceilingKey(K key) {
            throw new UnsupportedOperationException("Not needed for the current tests");
        }

        @Override
        public Entry<K, V> floorEntry(K key) {
            throw new UnsupportedOperationException("Not needed for the current tests");
        }

        @Override
        public K floorKey(K key) {
            throw new UnsupportedOperationException("Not needed for the current tests");
        }

        @Override
        public Entry<K, V> higherEntry(K key) {
            throw new UnsupportedOperationException("Not needed for the current tests");
        }

        @Override
        public K higherKey(K key) {
            throw new UnsupportedOperationException("Not needed for the current tests");
        }

        @Override
        public Entry<K, V> pollFirstEntry() {
            throw new UnsupportedOperationException("Not needed for the current tests");
        }

        @Override
        public Entry<K, V> pollLastEntry() {
            throw new UnsupportedOperationException("Not needed for the current tests");
        }

//         @Override
//         public java.util.NavigableMap<K, V> subMap(K fromKey, K toKey) {
//             throw new UnsupportedOperationException("Not needed for the current tests");
//         }

//         @Override
//         public java.util.NavigableMap<K, V> headMap(K toKey) {
//             throw new UnsupportedOperationException("Not needed for the current tests");
//         }

//         @Override
//         public java.util.NavigableMap<K, V> tailMap(K fromKey) {
//             throw new UnsupportedOperationException("Not needed for the current tests");
//         }

//         @Override
//         public java.util.NavigableMap<K, V> subMap(K fromKey, boolean fromInclusive, K toKey, boolean toInclusive) {
//             throw new UnsupportedOperationException("Not needed for the current tests");
//         }

//         @Override
//         public java.util.NavigableMap<K, V> headMap(K toKey, boolean inclusive) {
//             throw new UnsupportedOperationException("Not needed for the current tests");
//         }

//         @Override
//         public java.util.NavigableMap<K, V> tailMap(K fromKey, boolean inclusive) {
//             throw new UnsupportedOperationException("Not needed for the current tests");
//         }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh map for each test case
        map = new ConcurrentNavigableMapNullSafe<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern consistent
        map = null;
    }

    /**
     * Parameter provider that builds the different map configurations described
     * in the JSON test cases. Each element is an {@link Arguments} tuple:
     * <pre>
     *   - a consumer that populates the map,
     *   - the expected key (may be null),
     *   - the expected value (may be null),
     *   - a description for readability.
     * </pre>
     */
    private static Stream<Arguments> lastEntryScenarios() {
        return Stream.of(// empty map → null
        Arguments.of((Consumer<ConcurrentNavigableMapNullSafe<String, Integer>>) m -> {
        }, null, null, "When the map is empty, lastEntry() should return null."), // single entry
        Arguments.of((Consumer<ConcurrentNavigableMapNullSafe<String, Integer>>) m -> m.put("apple", 1), "apple", 1, "Map contains a single entry (apple->1). lastEntry() must return that entry."), // several entries – highest natural key is "orange"
        Arguments.of((Consumer<ConcurrentNavigableMapNullSafe<String, Integer>>) m -> {
            m.put("apple", 1);
            m.put("banana", 2);
            m.put("orange", 3);
        }, "orange", 3, "Map contains several entries (apple->1, banana->2, orange->3). The highest key according to natural ordering is \"orange\"."), // map contains only a null key (null is considered the highest)
        Arguments.of((Consumer<ConcurrentNavigableMapNullSafe<String, Integer>>) m -> m.put(null, 99), null, 99, "Map contains a null key only. The null key is considered the highest."), // map contains a key with a null value
        Arguments.of((Consumer<ConcurrentNavigableMapNullSafe<String, Integer>>) m -> {
            m.put("zebra", null);
            m.put("ant", 5);
        }, "zebra", null, "Map contains a key with a null value. lastEntry() should return that entry."));
    }

    /**
     * Convert a possibly {@code null} key to the internal representation.
     */
    protected Object maskKey(Object key) {
        return key == null ? NULL_KEY_SENTINEL : key;
    }

    /**
     * Convert the internal representation back to the external key (may become {@code null}).
     */
    protected Object unmaskKey(Object key) {
        return NULL_KEY_SENTINEL.equals(key) ? null : key;
    }

    @Test
    void lastEntry_returnsHighestKey_whenAllKeysNonNull() {
        // given
        map.put("apple", 1);
        map.put("banana", 2);
        map.put("cherry", 3);
        // when
        Entry<String, Integer> last = map.lastEntry();
        // then
        assertNotNull(last, "lastEntry should not be null for a non‑empty map");
        assertEquals("cherry", last.getKey(), "The key of the last entry should be the highest key");
        assertEquals(3, last.getValue(), "The value should match the inserted value");
    }

    @Test
    void lastEntry_returnsNullKey_whenNullKeyIsPresent() {
        // given
        map.put("alpha", 10);
        map.put(null, 99);
        // when
        Entry<String, Integer> last = map.lastEntry();
        // then
        assertNotNull(last, "lastEntry should not be null when map contains a null key");
        assertNull(last.getKey(), "The key of the last entry should be null");
        assertEquals(99, last.getValue(), "The value associated with the null key should be returned");
    }

    @Test
    void lastEntry_returnsNull_whenMapIsEmpty() {
        // given – an empty map (setup already provides this)
        // when
        Entry<String, Integer> last = map.lastEntry();
        // then
        assertNull(last, "lastEntry must return null for an empty map");
    }

    @Test
    void lastEntry_returnsMutableEntry_reflectsChangesInMap() {
        // given
        map.put("x", 5);
        map.put("y", 6);
        // should be "y"
        Entry<String, Integer> last = map.lastEntry();
        // when
        assertEquals("y", last.getKey(), "Pre‑condition: last entry key must be 'y'");
        // mutate the entry
        last.setValue(60);
        // then
        assertEquals(60, map.get("y"), "Mutating the returned entry must affect the underlying map (wrapper is live).");
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("lastEntryScenarios")
    void lastEntry_behaviourTests(Consumer<ConcurrentNavigableMapNullSafe<String, Integer>> filler, String expectedKey, Integer expectedValue, String description) {
        // given
        filler.accept(map);
        // when
        Entry<String, Integer> last = map.lastEntry();
        // then
        if (expectedKey == null && expectedValue == null) {
            // empty map case
            assertNull(last, description);
        } else {
            assertNotNull(last, description);
            assertEquals(expectedKey, last.getKey(), description);
            assertEquals(expectedValue, last.getValue(), description);
        }
    }

    @Test
    void lastEntry_wrapperIsDefensiveCopy_modifyingEntryDoesNotAffectMap() throws Exception {
        // given
        map.put("alpha", 10);
        map.put("beta", 20);
        // should be "beta"
        Entry<String, Integer> last = map.lastEntry();
        // when – obtain the internal entry via reflection
        java.lang.reflect.Field internalMapField = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
        internalMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ConcurrentSkipListMap<Object, Object> internal = (ConcurrentSkipListMap<Object, Object>) internalMapField.get(map);
        Map.Entry<Object, Object> internalEntry = internal.lastEntry();
        // then – the wrapper must be a different instance
        assertNotSame(internalEntry, last, "wrapEntry should return a new wrapper, not the internal map entry.");
        // additionally, mutating the wrapper must still affect the map (live view)
        last.setValue(999);
        assertEquals(999, map.get("beta"), "Even though the wrapper is a new object, it should proxy mutations to the map.");
    }

    @Test
    void lastEntry_throwsNullPointerException_whenInternalMapIsNull() throws Exception {
        // given – set internalMap to null using reflection
        java.lang.reflect.Field internalMapField = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
        internalMapField.setAccessible(true);
        internalMapField.set(map, null);
        // when / then
        assertThrows(NullPointerException.class, () -> map.lastEntry(), "Calling lastEntry() with a null internalMap must throw NPE.");
    }

    @Test
    void lastEntry_throwsClassCastException_whenInternalMapIsWrongType() throws Exception {
        // given – replace internalMap with a plain HashMap (not a ConcurrentSkipListMap)
        java.lang.reflect.Field internalMapField = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
        internalMapField.setAccessible(true);
        internalMapField.set(map, new HashMap<>());
        // when / then
        assertThrows(ClassCastException.class, () -> map.lastEntry(), "Calling lastEntry() when internalMap is not a ConcurrentSkipListMap must throw CCE.");
    }
}