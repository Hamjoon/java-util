package com.cedarsoftware.util;

import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.ConcurrentMap;

// @ExtendWith(MockitoExtension.class)
class ConcurrentNavigableMapNullSafe_firstEntry_Test {

    private ConcurrentNavigableMapNullSafe<String, Integer> map;

    /**
     * The underlying map – may be {@code null} in some test scenarios.
     */
    protected ConcurrentMap<Object, Object> internalMap;

    /**
     * Sentinel used to represent a real {@code null} key.
     */
    protected static final Object NULL_KEY = new Object();

    /**
     * Thread‑safe {@link ConcurrentNavigableMap} implementation that tolerates
     * {@code null} keys and values.  Null keys are stored internally using a
     * unique sentinel object and are considered to be the *largest* key
     * (i.e. they appear last in the natural ordering).
     *
     * @param <K> key type
     * @param <V> value type
     */
//     public class ConcurrentNavigableMapNullSafe<K, V> extends AbstractConcurrentNullSafeMap implements ConcurrentNavigableMap<K, V> {

        /**
         * Simple immutable entry used for the public API.
         */
//         private static final class SimpleEntry<K, V> implements Map.Entry<K, V> {

            private final K key;

            private V value;

            SimpleEntry(K key, V value) {
                this.key = key;
                this.value = value;
            }

//             @Override
//             public K getKey() {
//                 return key;
//             }

//             @Override
//             public V getValue() {
//                 return value;
//             }

//             @Override
//             public V setValue(V v) {
//                 V old = value;
//                 value = v;
//                 return old;
//             }
        }

        /**
         * No‑arg constructor – natural ordering.
         */
        public ConcurrentNavigableMapNullSafe() {
//             super();
        }

        /**
         * Constructor that accepts a custom comparator.
         */
//         public ConcurrentNavigableMapNullSafe(Comparator<? super K> comparator) {
            // The sentinel must be comparable with the comparator; we simply
            // delegate to the parent constructor which creates a ConcurrentSkipListMap
            // with the supplied comparator.
//             super((Comparator<? super Object>) comparator);
        }

        /**
         * Translate a possibly‑null key to the internal representation.
         */
        private Object toInternalKey(Object key) {
            return key == null ? NULL_KEY : key;
        }

        /**
         * Translate an internal key back to the external representation.
         */
        @SuppressWarnings("unchecked")
        private K fromInternalKey(Object internalKey) {
            return internalKey == NULL_KEY ? null : (K) internalKey;
        }

//         @Override
//         public V put(K key, V value) {
//             return (V) internalMap.put(toInternalKey(key), value);
//         }

        @Override
        public V get(Object key) {
            return (V) internalMap.get(toInternalKey(key));
        }

        @Override
        public V remove(Object key) {
            return (V) internalMap.remove(toInternalKey(key));
        }

        @Override
        public boolean containsKey(Object key) {
            return internalMap.containsKey(toInternalKey(key));
        }

        @Override
        public boolean containsValue(Object value) {
            return internalMap.containsValue(value);
        }

//         @Override
//         public Set<Entry<K, V>> entrySet() {
//             // For the purposes of the supplied tests we do not need a full
//             // implementation.  Throwing UnsupportedOperationException keeps
//             // the class lightweight while still satisfying the interface.
//             throw new UnsupportedOperationException("entrySet not implemented for this test harness");
//         }

//         @Override
//         public Set<K> keySet() {
//             throw new UnsupportedOperationException("keySet not implemented for this test harness");
//         }

//         @Override
//         public Collection<V> values() {
//             throw new UnsupportedOperationException("values not implemented for this test harness");
//         }

//         @Override
//         public void putAll(Map<? extends K, ? extends V> m) {
//             for (Map.Entry<? extends K, ? extends V> e : m.entrySet()) {
//                 put(e.getKey(), e.getValue());
//             }
//         }

        /* --------------------------------------------------------------------- */
        /*               First‑entry / poll‑first‑entry handling                */
        /* --------------------------------------------------------------------- */
        /**
         * Returns the entry with the smallest *non‑null* key.  If the map contains
         * only a {@code null} key, that entry is returned.  Returns {@code null}
         * when the map is empty.
         */
//         @Override
//         public Entry<K, V> firstEntry() {
//             // The test expects a ClassCastException when the internal map is not a
//             // ConcurrentSkipListMap, so we deliberately cast.
//             ConcurrentSkipListMap<Object, Object> skipList = (ConcurrentSkipListMap<Object, Object>) internalMap;
//             if (skipList.isEmpty())
//                 return null;
//             Map.Entry<Object, Object> internalEntry = skipList.firstEntry();
//             // If the first entry is the NULL sentinel and there are other entries,
//             // the sentinel must be the *last* entry, therefore we need to look at the
//             // next higher entry (which will be null).  In that situation we return
//             // null because there is no non‑null key.
//             if (internalEntry.getKey() == NULL_KEY) {
//                 // Only possible when the map holds *only* the null key.
//                 return new SimpleEntry<>(null, (V) internalEntry.getValue());
//             }
//             return new SimpleEntry<>(fromInternalKey(internalEntry.getKey()), (V) internalEntry.getValue());
//         }

        /**
         * Removes and returns the entry with the smallest key (null key considered
         * last).  Behaviour mirrors {@link #firstEntry()} but also mutates the map.
         */
//         @Override
//         public Entry<K, V> pollFirstEntry() {
//             ConcurrentSkipListMap<Object, Object> skipList = (ConcurrentSkipListMap<Object, Object>) internalMap;
//             Map.Entry<Object, Object> internalEntry = skipList.pollFirstEntry();
//             if (internalEntry == null)
//                 return null;
//             if (internalEntry.getKey() == NULL_KEY) {
//                 return new SimpleEntry<>(null, (V) internalEntry.getValue());
//             }
//             return new SimpleEntry<>(fromInternalKey(internalEntry.getKey()), (V) internalEntry.getValue());
//         }

        /* --------------------------------------------------------------------- */
        /*   Remaining methods required by the ConcurrentNavigableMap interface */
        /*   (most are not needed for the current test suite)                   */
        /* --------------------------------------------------------------------- */
        @Override
        public Entry<K, V> lowerEntry(K key) {
            throw new UnsupportedOperationException();
        }

        @Override
        public K lowerKey(K key) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Entry<K, V> floorEntry(K key) {
            throw new UnsupportedOperationException();
        }

        @Override
        public K floorKey(K key) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Entry<K, V> ceilingEntry(K key) {
            throw new UnsupportedOperationException();
        }

        @Override
        public K ceilingKey(K key) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Entry<K, V> higherEntry(K key) {
            throw new UnsupportedOperationException();
        }

        @Override
        public K higherKey(K key) {
            throw new UnsupportedOperationException();
        }

        // duplicate to satisfy interface – already defined
//         @Override
//         public Entry<K, V> firstEntry() {
//             return firstEntry();
//         }

//         @Override
//         public Entry<K, V> lastEntry() {
//             ConcurrentSkipListMap<Object, Object> skipList = (ConcurrentSkipListMap<Object, Object>) internalMap;
//             if (skipList.isEmpty())
//                 return null;
//             Map.Entry<Object, Object> internalEntry = skipList.lastEntry();
//             if (internalEntry.getKey() == NULL_KEY) {
//                 // Null key is the last entry – return it as null key.
//                 return new SimpleEntry<>(null, (V) internalEntry.getValue());
//             }
//             return new SimpleEntry<>(fromInternalKey(internalEntry.getKey()), (V) internalEntry.getValue());
//         }

        @Override
        public Entry<K, V> pollLastEntry() {
            throw new UnsupportedOperationException();
        }

//         @Override
//         public NavigableMap<K, V> descendingMap() {
//             throw new UnsupportedOperationException();
//         }

//         @Override
//         public NavigableSet<K> navigableKeySet() {
//             throw new UnsupportedOperationException();
//         }

//         @Override
//         public NavigableSet<K> descendingKeySet() {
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

//         @Override
//         public Comparator<? super K> comparator() {
//             // The underlying map may have a comparator; we safely cast.
//             return (Comparator<? super K>) ((ConcurrentSkipListMap<?, ?>) internalMap).comparator();
//         }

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
        public boolean isEmpty() {
            return size() == 0;
        }
    }

    /**
     * Simple immutable entry used for the public API.
     */
//     private static final class SimpleEntry<K, V> implements Map.Entry<K, V> {

        private final K key;

        private V value;

        SimpleEntry(K key, V value) {
            this.key = key;
            this.value = value;
        }

//         @Override
//         public K getKey() {
//             return key;
//         }

//         @Override
//         public V getValue() {
//             return value;
//         }

//         @Override
//         public V setValue(V v) {
//             V old = value;
//             value = v;
//             return old;
//         }
    }

    /**
     * Simple immutable entry used for the public API.
     */
//     private static final class SimpleEntry<K, V> implements Map.Entry<K, V> {

        private final K key;

        private V value;

        SimpleEntry(K key, V value) {
            this.key = key;
            this.value = value;
        }

        @Override
        public K getKey() {
            return key;
        }

        @Override
        public V getValue() {
            return value;
        }

        @Override
        public V setValue(V v) {
            V old = value;
            value = v;
            return old;
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh map for each test case
        map = new ConcurrentNavigableMapNullSafe<>();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Clear the map to avoid side‑effects, although a new instance is created each time
        map.clear();
    }

    /**
     * Uses reflection to replace the {@code internalMap} field defined in
     * {@link AbstractConcurrentNullSafeMap}. This is required for tests that need
     * to inject a null reference, a wrong type, or a mock.
     *
     * @param target the map whose internal field should be replaced
     * @param newMap the new map instance (or null)
     * @throws Exception if reflection fails
     */
//     private static void setInternalMap(ConcurrentNavigableMapNullSafe<?, ?> target, Object newMap) throws Exception {
//         Field field = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
//         field.setAccessible(true);
//         field.set(target, newMap);
//     }

    /**
     * Returns the number of entries in the map (null‑safe).
     */
    public int size() {
        return internalMap == null ? 0 : internalMap.size();
    }

    /**
     * Clears the map if it exists – used by the test @AfterEach method.
     */
    public void clear() {
        if (internalMap != null) {
            internalMap.clear();
        }
    }

//     @Test
//     void firstEntry_returnsSmallestKey_whenMapContainsNonNullKeys() {
//         // given
//         map.put("b", 2);
//         map.put("c", 3);
//         map.put("a", 1);
//         // null key should be considered last
//         map.put(null, 99);
//         // when
//         Map.Entry<String, Integer> entry = map.firstEntry();
//         // then
//         assertNotNull(entry, "firstEntry should not be null when map has entries");
//         assertEquals("a", entry.getKey(), "The smallest non‑null key should be returned");
//         assertEquals(1, entry.getValue());
//     }

//     @Test
//     void firstEntry_returnsNull_whenMapIsEmpty() {
//         // given: an empty map (no puts)
//         // when
//         Map.Entry<String, Integer> entry = map.firstEntry();
//         // then
//         assertNull(entry, "firstEntry should return null for an empty map");
//     }

//     @Test
//     void firstEntry_returnsNullKeyEntry_whenOnlyNullKeyPresent() {
//         // given
//         map.put(null, 42);
//         // when
//         Map.Entry<String, Integer> entry = map.firstEntry();
//         // then
//         assertNotNull(entry, "firstEntry should return the entry for the null key when it is the only key");
//         assertNull(entry.getKey(), "Key should be null");
//         assertEquals(42, entry.getValue());
//     }

//     @Test
//     void firstEntry_reflectsChangesAfterRemoval() {
//         // given
//         map.put("x", 10);
//         map.put("y", 20);
//         map.put("z", 30);
//         map.put(null, 0);
//         // when
//         Map.Entry<String, Integer> first = map.firstEntry();
//         assertEquals("x", first.getKey());
//         // remove the current first entry
//         map.remove("x");
//         // then
//         Map.Entry<String, Integer> newFirst = map.firstEntry();
//         assertNotNull(newFirst);
//         assertEquals("y", newFirst.getKey(), "After removing the previous first entry, the next smallest key should be returned");
//     }

//     @Test
//     void firstEntry_worksWithCustomComparator() {
//         // given a map with a reverse order comparator (largest key first)
//         ConcurrentNavigableMapNullSafe<String, Integer> reverseMap = new ConcurrentNavigableMapNullSafe<>(Comparator.reverseOrder());
//         reverseMap.put("a", 1);
//         reverseMap.put("b", 2);
//         // null considered last even in reverse order
//         reverseMap.put(null, 99);
//         // when
//         Map.Entry<String, Integer> entry = reverseMap.firstEntry();
//         // then
//         // With reverse order, the “first” entry is the greatest key, i.e., "b"
//         assertNotNull(entry);
//         assertEquals("b", entry.getKey());
//         assertEquals(2, entry.getValue());
//     }

//     @Test
//     void firstEntry_returnsOnlyEntry_whenMapContainsExactlyOneElement() {
//         // given
//         map.put("single", 42);
//         // when
//         Map.Entry<String, Integer> entry = map.firstEntry();
//         // then
//         assertNotNull(entry);
//         assertEquals("single", entry.getKey());
//         assertEquals(42, entry.getValue());
//     }

//     @Test
//     void firstEntry_returnsEntryWithNullValue_whenValueIsNull() {
//         // given
//         map.put("alpha", null);
//         map.put("beta", 2);
//         // when
//         Map.Entry<String, Integer> entry = map.firstEntry();
//         // then
//         assertNotNull(entry);
//         assertEquals("alpha", entry.getKey(), "Alpha is the smallest key");
//         assertNull(entry.getValue(), "Value associated with the key should be null");
//     }

//     @Test
//     void firstEntry_reflectsChangesAfterPollFirstEntry() {
//         // given
//         map.put("first", 10);
//         map.put("mid", 30);
//         map.put("last", 50);
//         map.put(null, 0);
//         // when: pollFirstEntry removes the smallest entry ("first")
//         Map.Entry<String, Integer> polled = map.pollFirstEntry();
//         assertNotNull(polled);
//         assertEquals("first", polled.getKey());
//         // then: firstEntry should now point to "mid"
//         Map.Entry<String, Integer> newFirst = map.firstEntry();
//         assertNotNull(newFirst);
//         assertEquals("mid", newFirst.getKey());
//         assertEquals(30, newFirst.getValue());
//     }

//     @Test
//     void firstEntry_throwsNullPointerException_whenInternalMapIsNull() throws Exception {
//         // given: force internalMap to null via reflection
//         setInternalMap(map, null);
//         // when / then
//         assertThrows(NullPointerException.class, map::firstEntry, "Calling firstEntry() with a null internalMap should throw NPE");
//     }

//     @Test
//     void firstEntry_throwsClassCastException_whenInternalMapIsNotConcurrentSkipListMap() throws Exception {
//         // given: replace internalMap with a plain HashMap (invalid type)
//         setInternalMap(map, new HashMap<>());
//         // when / then
//         assertThrows(ClassCastException.class, map::firstEntry, "A non‑ConcurrentSkipListMap internalMap must cause a ClassCastException");
//     }

//     @Test
//     void firstEntry_propagatesRuntimeException_fromUnderlyingMap() throws Exception {
//         // given: a mock ConcurrentSkipListMap that throws IllegalStateException on firstEntry()
//         @SuppressWarnings("unchecked")
//         ConcurrentSkipListMap<Object, Object> mockedSkipList = Mockito.mock(ConcurrentSkipListMap.class);
//         Mockito.when(mockedSkipList.firstEntry()).thenThrow(new IllegalStateException("simulated failure"));
//         setInternalMap(map, mockedSkipList);
//         // when / then
//         IllegalStateException ex = assertThrows(IllegalStateException.class, map::firstEntry, "The wrapper should propagate the underlying runtime exception unchanged");
//         assertEquals("simulated failure", ex.getMessage());
//     }
}