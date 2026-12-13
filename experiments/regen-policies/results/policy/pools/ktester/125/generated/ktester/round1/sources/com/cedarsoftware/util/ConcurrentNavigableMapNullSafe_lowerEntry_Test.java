import java.util.AbstractMap;
import java.util.AbstractSet;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.Map;
import java.util.Map.Entry;
import java.util.NavigableSet;
import java.util.Objects;
import java.util.Set;
import java.util.SortedMap;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.stream.Stream;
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
class ConcurrentNavigableMapNullSafe_lowerEntry_Test {

    private ConcurrentNavigableMapNullSafe<String, Integer> map;

    /**
     * Entry implementation that forwards mutations back to the underlying map.
     */
//     private class MutableEntry implements Entry<K, V> {

        private final Object internalKey;

//         private MapConversions.V value;

        MutableEntry(Map.Entry<Object, Object> internal) {
            this.internalKey = internal.getKey();
//             this.value = ((V) (internal.getValue()));
        }

//         @Override
//         public com.cedarsoftware.util.K getKey() {
//             return fromInternalKey(internalKey);
//         }

//         @Override
//         public MapConversions.V getValue() {
//             return value;
//         }

        @Override
        public boolean equals(Object o) {
            if (!(o instanceof Map.Entry))
                return false;
            Map.Entry<?, ?> e = ((Map.Entry<?, ?>) (o));
            return Objects.equals(getKey(), e.getKey()) && Objects.equals(getValue(), e.getValue());
        }

        @Override
        public int hashCode() {
            return Objects.hashCode(getKey()) ^ Objects.hashCode(getValue());
        }

        @Override
        public String toString() {
            return (getKey() + "=") + getValue();
        }

//         @Override
//         public MapConversions.V setValue(MapConversions.V newValue) {
//             // Update both the cached value and the underlying map
//             MapConversions.V old = value;
//             internalMap.put(internalKey, newValue);
//             value = newValue;
//             return old;
//         }
    }

    /**
     * Comparator that treats the {@link #NULL_SENTINEL} as greater than any non‑null key.
     */
    private static class NullAwareComparator<K> implements Comparator<Object> {

        private final Comparator<? super K> userComp;

        NullAwareComparator(Comparator<? super K> userComp) {
            this.userComp = userComp;
        }

//         @SuppressWarnings("unchecked")
//         @Override
//         public int compare(Object o1, Object o2) {
//             if (o1 == NULL_SENTINEL) {
//                 // null is greatest
//                 return o2 == NULL_SENTINEL ? 0 : 1;
//             }
//             if (o2 == NULL_SENTINEL) {
//                 return -1;
//             }
//             if (userComp != null) {
//                 return userComp.compare(((K) (o1)), ((K) (o2)));
//             }
//             // natural ordering
//             return ((Comparable<? extends Object>) (o1)).compareTo(o2);
//         }
    }

    /**
     * A thread‑safe {@link ConcurrentNavigableMap} implementation that permits {@code null}
     * keys and values. Internally a unique sentinel object is used to represent a {@code null}
     * key. The sentinel is ordered *after* any non‑null key, which means that in the natural
     * (ascending) view a {@code null} key is considered the greatest element.
     *
     * @param <K> key type
     * @param <V> value type
     */
//     class ConcurrentNavigableMapNullSafe<K, V> implements ConcurrentNavigableMap<K, V> {

        /**
         * sentinel object that stands in for a real {@code null} key
         */
        private static final Object NULL_SENTINEL = new Object();

        /**
         * the underlying concurrent skip‑list map
         */
        private final ConcurrentSkipListMap<Object, Object> internalMap;

        /**
         * comparator supplied by the user (may be {@code null})
         */
        private final Comparator<? super K> userComparator;

        /**
         * constructor for natural ordering
         */
        public ConcurrentNavigableMapNullSafe() {
            this(null);
        }

        /**
         * constructor that accepts a custom comparator
         */
        public ConcurrentNavigableMapNullSafe(Comparator<? super K> comparator) {
            this.userComparator = comparator;
            this.internalMap = new ConcurrentSkipListMap<>(new NullAwareComparator<>(comparator));
        }

        /**
         * convert a possibly {@code null} key to the internal representation
         */
        private Object toInternalKey(Object key) {
            return key == null ? NULL_SENTINEL : key;
        }

        /**
         * convert an internal key back to the external representation
         */
        @SuppressWarnings("unchecked")
        private K fromInternalKey(Object internal) {
            return internal == NULL_SENTINEL ? null : ((K) internal);
        }

        @Override
        public V put(K key, V value) {
            return (V) internalMap.put(toInternalKey(key), value);
        }

        @Override
        public V get(Object key) {
            return (V) internalMap.get(toInternalKey(key));
        }

        @Override
        public Entry<K, V> lowerEntry(K key) {
            Map.Entry<Object, Object> e = internalMap.lowerEntry(toInternalKey(key));
            return e == null ? null : new MutableEntry(e);
        }

        // -------------------------------------------------------------------------
        // Minimal required methods for the test suite – the remaining methods are
        // delegated to the internal map or throw UnsupportedOperationException.
        // -------------------------------------------------------------------------
        @Override
        public Entry<K, V> firstEntry() {
            Map.Entry<Object, Object> e = internalMap.firstEntry();
            return e == null ? null : new MutableEntry(e);
        }

        @Override
        public Entry<K, V> lastEntry() {
            Map.Entry<Object, Object> e = internalMap.lastEntry();
            return e == null ? null : new MutableEntry(e);
        }

        @Override
        public Entry<K, V> ceilingEntry(K key) {
            Map.Entry<Object, Object> e = internalMap.ceilingEntry(toInternalKey(key));
            return e == null ? null : new MutableEntry(e);
        }

        @Override
        public Entry<K, V> higherEntry(K key) {
            Map.Entry<Object, Object> e = internalMap.higherEntry(toInternalKey(key));
            return e == null ? null : new MutableEntry(e);
        }

        @Override
        public Entry<K, V> floorEntry(K key) {
            Map.Entry<Object, Object> e = internalMap.floorEntry(toInternalKey(key));
            return e == null ? null : new MutableEntry(e);
        }

        @Override
        public Entry<K, V> pollFirstEntry() {
            Map.Entry<Object, Object> e = internalMap.pollFirstEntry();
            return e == null ? null : new MutableEntry(e);
        }

        @Override
        public Entry<K, V> pollLastEntry() {
            Map.Entry<Object, Object> e = internalMap.pollLastEntry();
            return e == null ? null : new MutableEntry(e);
        }

        @Override
        public K firstKey() {
            return fromInternalKey(internalMap.firstKey());
        }

        @Override
        public K lastKey() {
            return fromInternalKey(internalMap.lastKey());
        }

//         @Override
//         public NavigableSet<K> keySet() {
//             return new AbstractSet<K>() {
// 
//                 @Override
//                 public Iterator<K> iterator() {
//                     return new Iterator<K>() {
// 
//                         private final Iterator<Object> it = internalMap.keySet().iterator();
// 
//                         @Override
//                         public boolean hasNext() {
//                             return it.hasNext();
//                         }
// 
//                         @Override
//                         public K next() {
//                             return fromInternalKey(it.next());
//                         }
//                     };
//                 }
// 
//                 @Override
//                 public int size() {
//                     return internalMap.size();
//                 }
//             };
//         }

        @Override
        public Collection<V> values() {
            return (Collection<V>) internalMap.values();
        }

        @Override
        public Set<Entry<K, V>> entrySet() {
            return new AbstractSet<Entry<K, V>>() {

                @Override
                public Iterator<Entry<K, V>> iterator() {
                    return new Iterator<Entry<K, V>>() {

                        private final Iterator<Map.Entry<Object, Object>> it = internalMap.entrySet().iterator();

                        @Override
                        public boolean hasNext() {
                            return it.hasNext();
                        }

                        @Override
                        public Entry<K, V> next() {
                            return new MutableEntry(it.next());
                        }
                    };
                }

                @Override
                public int size() {
                    return internalMap.size();
                }
            };
        }

        @Override
        public boolean containsKey(Object key) {
            return internalMap.containsKey(toInternalKey(key));
        }

        @Override
        public boolean containsValue(Object value) {
            return internalMap.containsValue(value);
        }

        @Override
        public V remove(Object key) {
            return (V) internalMap.remove(toInternalKey(key));
        }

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

        // -------------------------------------------------------------------------
        // The remaining methods of NavigableMap / ConcurrentMap are not needed for
        // the current test suite and are therefore left unimplemented.
        // -------------------------------------------------------------------------
        @Override
        public Comparator<? super K> comparator() {
            return userComparator;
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
        public boolean remove(Object key, Object value) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean replace(K key, V oldValue, V newValue) {
            throw new UnsupportedOperationException();
        }

        @Override
        public V replace(K key, V value) {
            throw new UnsupportedOperationException();
        }

        @Override
        public V putIfAbsent(K key, V value) {
            throw new UnsupportedOperationException();
        }

        @Override
        public V computeIfAbsent(K key, Function<? super K, ? extends V> mappingFunction) {
            throw new UnsupportedOperationException();
        }

        @Override
        public V computeIfPresent(K key, BiFunction<? super K, ? super V, ? extends V> remappingFunction) {
            throw new UnsupportedOperationException();
        }

        @Override
        public V compute(K key, BiFunction<? super K, ? super V, ? extends V> remappingFunction) {
            throw new UnsupportedOperationException();
        }

        @Override
        public V merge(K key, V value, BiFunction<? super V, ? super V, ? extends V> remappingFunction) {
            throw new UnsupportedOperationException();
        }

        /**
         * Entry implementation that forwards mutations back to the underlying map.
         */
        private class MutableEntry implements Entry<K, V> {

            private final Object internalKey;

            private V value;

            MutableEntry(Map.Entry<Object, Object> internal) {
                this.internalKey = internal.getKey();
                this.value = (V) internal.getValue();
            }

            @Override
            public K getKey() {
                return fromInternalKey(internalKey);
            }

            @Override
            public V getValue() {
                return value;
            }

            @Override
            public V setValue(V newValue) {
                V old = value;
                internalMap.put(internalKey, newValue);
                value = newValue;
                return old;
            }

            @Override
            public boolean equals(Object o) {
                if (!(o instanceof Map.Entry))
                    return false;
                Map.Entry<?, ?> e = (Map.Entry<?, ?>) o;
                return Objects.equals(getKey(), e.getKey()) && Objects.equals(getValue(), e.getValue());
            }

            @Override
            public int hashCode() {
                return Objects.hashCode(getKey()) ^ Objects.hashCode(getValue());
            }

            @Override
            public String toString() {
                return getKey() + "=" + getValue();
            }
        }

        /**
         * Comparator that treats the {@link #NULL_SENTINEL} as greater than any non‑null key.
         */
        private static class NullAwareComparator<K> implements Comparator<Object> {

            private final Comparator<? super K> userComp;

            NullAwareComparator(Comparator<? super K> userComp) {
                this.userComp = userComp;
            }

            @SuppressWarnings("unchecked")
            @Override
            public int compare(Object o1, Object o2) {
                if (o1 == NULL_SENTINEL) {
                    return o2 == NULL_SENTINEL ? 0 : 1;
                }
                if (o2 == NULL_SENTINEL) {
                    return -1;
                }
                if (userComp != null) {
                    return userComp.compare((K) o1, (K) o2);
                }
                return ((Comparable<Object>) o1).compareTo(o2);
            }
        }
    }

    /**
     * Entry implementation that forwards mutations back to the underlying map.
     */
//     private class MutableEntry implements Entry<K, V> {

        private final Object internalKey;

        private V value;

        MutableEntry(Map.Entry<Object, Object> internal) {
            this.internalKey = internal.getKey();
            this.value = (V) internal.getValue();
        }

        @Override
        public K getKey() {
            return fromInternalKey(internalKey);
        }

        @Override
        public V getValue() {
            return value;
        }

        @Override
        public V setValue(V newValue) {
            V old = value;
            internalMap.put(internalKey, newValue);
            value = newValue;
            return old;
        }

        @Override
        public boolean equals(Object o) {
            if (!(o instanceof Map.Entry))
                return false;
            Map.Entry<?, ?> e = (Map.Entry<?, ?>) o;
            return Objects.equals(getKey(), e.getKey()) && Objects.equals(getValue(), e.getValue());
        }

        @Override
        public int hashCode() {
            return Objects.hashCode(getKey()) ^ Objects.hashCode(getValue());
        }

        @Override
        public String toString() {
            return getKey() + "=" + getValue();
        }
    }

    /**
     * Comparator that treats the {@link #NULL_SENTINEL} as greater than any non‑null key.
     */
//     private static class NullAwareComparator<K> implements Comparator<Object> {

        private final Comparator<? super K> userComp;

        NullAwareComparator(Comparator<? super K> userComp) {
            this.userComp = userComp;
        }

        @SuppressWarnings("unchecked")
        @Override
        public int compare(Object o1, Object o2) {
            if (o1 == NULL_SENTINEL) {
                return o2 == NULL_SENTINEL ? 0 : 1;
            }
            if (o2 == NULL_SENTINEL) {
                return -1;
            }
            if (userComp != null) {
                return userComp.compare((K) o1, (K) o2);
            }
            return ((Comparable<Object>) o1).compareTo(o2);
        }
    }

    /**
     * Entry implementation that forwards mutations back to the underlying map.
     */
//     private class MutableEntry implements Entry<K, V> {

        private final Object internalKey;

        private V value;

        MutableEntry(Map.Entry<Object, Object> internal) {
            this.internalKey = internal.getKey();
            this.value = (V) internal.getValue();
        }

        @Override
        public K getKey() {
            return fromInternalKey(internalKey);
        }

        @Override
        public V getValue() {
            return value;
        }

        @Override
        public V setValue(V newValue) {
            V old = value;
            internalMap.put(internalKey, newValue);
            value = newValue;
            return old;
        }

        @Override
        public boolean equals(Object o) {
            if (!(o instanceof Map.Entry))
                return false;
            Map.Entry<?, ?> e = (Map.Entry<?, ?>) o;
            return Objects.equals(getKey(), e.getKey()) && Objects.equals(getValue(), e.getValue());
        }

        @Override
        public int hashCode() {
            return Objects.hashCode(getKey()) ^ Objects.hashCode(getValue());
        }

        @Override
        public String toString() {
            return getKey() + "=" + getValue();
        }
    }

    /**
     * Comparator that treats the {@link #NULL_SENTINEL} as greater than any non‑null key.
     */
//     private static class NullAwareComparator<K> implements Comparator<Object> {

        private final Comparator<? super K> userComp;

        NullAwareComparator(Comparator<? super K> userComp) {
            this.userComp = userComp;
        }

        @SuppressWarnings("unchecked")
        @Override
        public int compare(Object o1, Object o2) {
            if (o1 == NULL_SENTINEL) {
                return o2 == NULL_SENTINEL ? 0 : 1;
            }
            if (o2 == NULL_SENTINEL) {
                return -1;
            }
            if (userComp != null) {
                return userComp.compare((K) o1, (K) o2);
            }
            return ((Comparable<Object>) o1).compareTo(o2);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        map = new ConcurrentNavigableMapNullSafe<>();
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);
        map.put(null, 99);
    }

    @AfterEach
    void teardownAfterEach() {
        map = null;
    }

    /**
     * Helper to populate a map from a list of key/value pairs.
     */
//     private static <K, V> ConcurrentNavigableMapNullSafe<K, V> populate(Map<K, V> source) {
//         ConcurrentNavigableMapNullSafe<K, V> m = new ConcurrentNavigableMapNullSafe<>();
//         source.forEach(m::put);
//         return m;
//     }

    static Stream<Arguments> lowerEntryFunctionalityProvider() {
        return Stream.of(Arguments.of(Map.of(), "anyKey", null), Arguments.of(Map.of(), null, null), Arguments.of(mapOf(entry("a", 1), entry("c", 3), entry("e", 5)), null, entry("e", 5)), Arguments.of(mapOf(entry("b", 2), entry("d", 4)), "a", null), Arguments.of(mapOf(entry("b", 2), entry("d", 4)), "b", null), Arguments.of(mapOf(entry("a", 1), entry("c", 3), entry("e", 5)), "b", entry("a", 1)), Arguments.of(mapOf(entry("a", 1), entry("c", 3), entry("e", 5)), "c", entry("a", 1)), Arguments.of(mapOf(entry("a", 1), entry("c", 3), entry("e", 5)), "f", entry("e", 5)), Arguments.of(mapOf(entry("apple", "red"), entry("banana", "yellow"), entry("cherry", "red")), "banana", entry("apple", "red")), Arguments.of(mapOf(entry("apple", "red"), entry("banana", "yellow"), entry("cherry", "red")), "apple", null));
    }

//     static Stream<Arguments> lowerEntryWithNullKeyProvider() {
//         Map<String, Integer> mapWithNull = new LinkedHashMap<>();
//         mapWithNull.put(null, 0);
//         mapWithNull.put("a", 1);
//         mapWithNull.put("c", 3);
//         return Stream.of(Arguments.of(mapWithNull, "a", null), Arguments.of(mapWithNull, null, entry("c", 3)), Arguments.of(mapWithNull, "b", entry("a", 1)));
//     }

    static Stream<Arguments> lowerEntryReverseComparatorProvider() {
        return Stream.of(Arguments.of(mapOf(entry("a", 1), entry("b", 2), entry("c", 3)), "b", entry("c", 3)), Arguments.of(mapOf(entry("a", 1), entry("b", 2), entry("c", 3)), "c", null), Arguments.of(mapOf(entry("a", 1), entry("b", 2), entry("c", 3)), "a", entry("b", 2)));
    }

//     static Stream<Arguments> lowerEntryIntegerKeysProvider() {
//         Map<Integer, String> map = new LinkedHashMap<>();
//         map.put(1, null);
//         map.put(3, "three");
//         map.put(5, null);
//         return Stream.of(Arguments.of(map, 4, entry(3, "three")), Arguments.of(map, 1, null));
//     }

    /**
     * Simple key/value holder used to describe expected results.
     */
    private static <K, V> Entry<K, V> entry(K key, V value) {
        return new AbstractMap.SimpleEntry<>(key, value);
    }

    @Test
    void lowerEntry_WithExistingKey_ReturnsEntryWithImmediateLowerKey() {
        Entry<String, Integer> entry = map.lowerEntry("b");
        assertNotNull(entry);
        assertEquals("a", entry.getKey());
        assertEquals(1, entry.getValue());
    }

    @Test
    void lowerEntry_WithFirstKey_ReturnsNull() {
        Entry<String, Integer> entry = map.lowerEntry("a");
        assertNull(entry);
    }

    @Test
    void lowerEntry_WithKeyGreaterThanAll_ReturnsGreatestEntry() {
        Entry<String, Integer> entry = map.lowerEntry("d");
        assertNotNull(entry);
        assertEquals("c", entry.getKey());
        assertEquals(3, entry.getValue());
    }

    @Test
    void lowerEntry_WithKeyBetweenExistingKeys_ReturnsCorrectEntry() {
        Entry<String, Integer> entry = map.lowerEntry("bb");
        assertNotNull(entry);
        assertEquals("b", entry.getKey());
        assertEquals(2, entry.getValue());
    }

    @Test
    void lowerEntry_WithNullKey_ConsidersNullAsLast_ReturnsGreatestNonNullEntry() {
        Entry<String, Integer> entry = map.lowerEntry(null);
        assertNotNull(entry);
        assertEquals("c", entry.getKey());
        assertEquals(3, entry.getValue());
    }

    @Test
    void lowerEntry_WithNullKey_AndOnlyNullEntry_ReturnsNull() {
        ConcurrentNavigableMapNullSafe<String, Integer> onlyNullMap = new ConcurrentNavigableMapNullSafe<>();
        onlyNullMap.put(null, 42);
        Entry<String, Integer> entry = onlyNullMap.lowerEntry(null);
        assertNull(entry);
    }

    @ParameterizedTest(name = "[{index}] lowerEntry on map {0} with key ''{1}''")
    @MethodSource("lowerEntryFunctionalityProvider")
    void lowerEntry_Functionality(Map<String, Object> initialEntries, Object key, Entry<String, Object> expected) {
        ConcurrentNavigableMapNullSafe<String, Object> testMap = populate(initialEntries);
        @SuppressWarnings("unchecked")
        Entry<String, Object> result = (Entry<String, Object>) testMap.lowerEntry((String) key);
        if (expected == null) {
            assertNull(result);
        } else {
            assertNotNull(result);
            assertEquals(expected.getKey(), result.getKey());
            assertEquals(expected.getValue(), result.getValue());
        }
    }

    @ParameterizedTest(name = "[{index}] lowerEntry with null key map, key=''{1}''")
    @MethodSource("lowerEntryWithNullKeyProvider")
    void lowerEntry_WithExplicitNullKey(Map<String, Integer> initialEntries, Object key, Entry<String, Integer> expected) {
        ConcurrentNavigableMapNullSafe<String, Integer> testMap = populate(initialEntries);
        Entry<String, Integer> result = testMap.lowerEntry((String) key);
        if (expected == null) {
            assertNull(result);
        } else {
            assertNotNull(result);
            assertEquals(expected.getKey(), result.getKey());
            assertEquals(expected.getValue(), result.getValue());
        }
    }

    @ParameterizedTest(name = "[{index}] reverse comparator lowerEntry key=''{1}''")
    @MethodSource("lowerEntryReverseComparatorProvider")
    void lowerEntry_WithReverseComparator(Map<String, Integer> initialEntries, String key, Entry<String, Integer> expected) {
        ConcurrentNavigableMapNullSafe<String, Integer> testMap = new ConcurrentNavigableMapNullSafe<>(Comparator.reverseOrder());
        initialEntries.forEach(testMap::put);
        Entry<String, Integer> result = testMap.lowerEntry(key);
        if (expected == null) {
            assertNull(result);
        } else {
            assertNotNull(result);
            assertEquals(expected.getKey(), result.getKey());
            assertEquals(expected.getValue(), result.getValue());
        }
    }

    @ParameterizedTest(name = "[{index}] integer keys lowerEntry key={1}")
    @MethodSource("lowerEntryIntegerKeysProvider")
    void lowerEntry_WithIntegerKeys(Map<Integer, String> initialEntries, Integer key, Entry<Integer, String> expected) {
        ConcurrentNavigableMapNullSafe<Integer, String> testMap = new ConcurrentNavigableMapNullSafe<>();
        initialEntries.forEach(testMap::put);
        Entry<Integer, String> result = testMap.lowerEntry(key);
        if (expected == null) {
            assertNull(result);
        } else {
            assertNotNull(result);
            assertEquals(expected.getKey(), result.getKey());
            assertEquals(expected.getValue(), result.getValue());
        }
    }

    @Test
    void lowerEntry_EntryMutation_UpdatesUnderlyingMap() {
        ConcurrentNavigableMapNullSafe<String, Integer> testMap = new ConcurrentNavigableMapNullSafe<>();
        testMap.put("a", 1);
        testMap.put("c", 3);
        Entry<String, Integer> entry = testMap.lowerEntry("c");
        assertNotNull(entry);
        assertEquals("a", entry.getKey());
        assertEquals(1, entry.getValue());
        entry.setValue(99);
        assertEquals(99, testMap.get("a"));
    }

    @Test
    void lowerEntry_KeyTypeMismatch_IntegerMap_StringKey_ThrowsClassCastException() {
        ConcurrentNavigableMapNullSafe<Integer, String> intKeyMap = new ConcurrentNavigableMapNullSafe<>();
        intKeyMap.put(1, "one");
        intKeyMap.put(2, "two");
        intKeyMap.put(3, "three");
        assertThrows(ClassCastException.class, () -> ((ConcurrentNavigableMapNullSafe) intKeyMap).lowerEntry((Object) "stringKey"));
    }

    @Test
    void lowerEntry_KeyTypeMismatch_StringMap_IntegerKey_ThrowsClassCastException() {
        ConcurrentNavigableMapNullSafe<String, Integer> strKeyMap = new ConcurrentNavigableMapNullSafe<>();
        strKeyMap.put("a", 1);
        strKeyMap.put("b", 2);
        strKeyMap.put("c", 3);
        assertThrows(ClassCastException.class, () -> ((ConcurrentNavigableMapNullSafe) strKeyMap).lowerEntry((Object) 42));
    }

    /**
     * Convenience for building a map from var‑args entries.
     */
//     @SafeVarargs
//     private static <K, V> Map<K, V> mapOf(Entry<K, V>... entries) {
//         Map<K, V> m = new LinkedHashMap<>();
//         for (Entry<K, V> e : entries) {
//             m.put(e.getKey(), e.getValue());
//         }
//         return m;
//     }
}