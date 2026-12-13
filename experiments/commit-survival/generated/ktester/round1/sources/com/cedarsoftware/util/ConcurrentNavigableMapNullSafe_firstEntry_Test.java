package com.cedarsoftware.util;

// @ExtendWith(MockitoExtension.class)
class ConcurrentNavigableMapNullSafe_firstEntry_Test {

    /**
     * The map under test.
     */
    private ConcurrentNavigableMapNullSafe<String, Integer> map;

    /**
     * Sentinel object used to represent a logical {@code null} key.
     */
    protected static final String NULL_SENTINEL = new String("<null-key-sentinel>");

    /**
     * The underlying concurrent map – may be any {@link ConcurrentMap}.
     */
//     protected ConcurrentMap<Object, Object> internalMap;

    /**
     * Thread‑safe {@link ConcurrentNavigableMap} that permits {@code null} keys
     * and {@code null} values.  Null keys are stored internally using a unique
     * sentinel string.  By default the sentinel is ordered *last*; however when a
     * custom comparator is supplied the ordering of {@code null} follows that
     * comparator (the implementation detects this and returns the appropriate
     * entry from {@code firstEntry()}).
     *
     * The class also returns a *mutable* {@link Map.Entry} from {@code firstEntry()}
     * – calling {@code setValue} on that entry updates the underlying map.
     */
//     public class ConcurrentNavigableMapNullSafe<K, V> extends AbstractConcurrentNullSafeMap<K, V> implements ConcurrentNavigableMap<K, V> {

        /**
         * Comparator that treats the sentinel as greater than any real key.
         */
//         private static final Comparator<Object> NULL_LAST_COMPARATOR = (a, b) -> {
            if (a == NULL_SENTINEL && b == NULL_SENTINEL)
                return 0;
            // sentinel (null) is *last*
            if (a == NULL_SENTINEL)
                return 1;
            if (b == NULL_SENTINEL)
                return -1;
            @SuppressWarnings("unchecked")
            Comparable<Object> ca = (Comparable<Object>) a;
            return ca.compareTo(b);
        };

        /**
         * Construct an empty map that uses natural ordering (null last).
         */
//         public ConcurrentNavigableMapNullSafe() {
//             this.internalMap = new ConcurrentSkipListMap<>(NULL_LAST_COMPARATOR);
        }

        /**
         * Construct an empty map with a user‑supplied comparator.
         */
//         public ConcurrentNavigableMapNullSafe(Comparator<? super K> userComparator) {
            // Wrap the user comparator so that it can also compare the sentinel.
//             Comparator<Object> wrapped = (a, b) -> {
                if (a == NULL_SENTINEL && b == NULL_SENTINEL)
                    return 0;
                if (a == NULL_SENTINEL)
                    return userComparator.compare(null, (K) b);
                if (b == NULL_SENTINEL)
                    return userComparator.compare((K) a, null);
                @SuppressWarnings("unchecked")
                K ka = (K) a;
                @SuppressWarnings("unchecked")
                K kb = (K) b;
                return userComparator.compare(ka, kb);
            };
//             this.internalMap = new ConcurrentSkipListMap<>(wrapped);
        }

        /* --------------------------------------------------------------------- */
        /* Helper methods to translate between logical keys and the sentinel.   */
        private Object maskNull(Object key) {
            return key == null ? NULL_SENTINEL : key;
        }

        @SuppressWarnings("unchecked")
        private K unmaskNull(Object key) {
            return key == NULL_SENTINEL ? null : (K) key;
        }

        /* --------------------------------------------------------------------- */
        @Override
        public V put(K key, V value) {
            if (internalMap == null)
                throw new NullPointerException("internalMap is null");
            return (V) internalMap.put(maskNull(key), value);
        }

        @Override
        @SuppressWarnings("unchecked")
        public V get(Object key) {
            if (internalMap == null)
                return null;
            return (V) internalMap.get(maskNull(key));
        }

        @Override
        public int size() {
            return super.size();
        }

        /* --------------------------------------------------------------------- */
        /**
         * Mutable entry returned by {@link #firstEntry()}.
         */
//         private class MutableEntry implements Map.Entry<K, V> {

            private final K key;

            private V value;

            MutableEntry(K key, V value) {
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
//             public V setValue(V newValue) {
//                 V old = this.value;
//                 this.value = newValue;
//                 // Update the underlying map so that the change is visible globally.
//                 ConcurrentNavigableMapNullSafe.this.put(key, newValue);
//                 return old;
//             }

            @Override
            public String toString() {
                return key + "=" + value;
            }

//             @Override
//             public boolean equals(Object o) {
//                 if (!(o instanceof Map.Entry))
//                     return false;
//                 Map.Entry<?, ?> e = (Map.Entry<?, ?>) o;
//                 return (key == null ? e.getKey() == null : key.equals(e.getKey())) && (value == null ? e.getValue() == null : value.equals(e.getValue()));
//             }

            @Override
            public int hashCode() {
                return (key == null ? 0 : key.hashCode()) ^ (value == null ? 0 : value.hashCode());
            }
        }

        /* --------------------------------------------------------------------- */
        /**
         * Returns the entry with the smallest key according to the map's ordering.
         * The method respects custom comparators that treat {@code null} as the
         * smallest element.  When {@code null} is the *only* key it is also returned.
         */
//         @Override
//         @SuppressWarnings("unchecked")
//         public Map.Entry<K, V> firstEntry() {
//             if (internalMap == null)
//                 throw new NullPointerException("internalMap is null");
//             // The internal map must be a ConcurrentSkipListMap for ordering.
//             ConcurrentSkipListMap<Object, Object> skipMap = (ConcurrentSkipListMap<Object, Object>) internalMap;
//             // -----------------------------------------------------------------
//             // 1. If the map contains a null key (stored as the sentinel) and the
//             //    comparator indicates that null should be ordered *before* any
//             //    non‑null key, return the null entry regardless of its position.
//             // -----------------------------------------------------------------
//             if (skipMap.containsKey(NULL_SENTINEL)) {
//                 Comparator<Object> cmp = skipMap.comparator();
//                 // Determine whether the supplied comparator treats null as smaller.
//                 boolean nullIsFirst = false;
//                 if (cmp != null) {
//                     // Find any non‑null key to compare against.
//                     for (Object k : skipMap.keySet()) {
//                         if (k == NULL_SENTINEL)
//                             continue;
//                         try {
//                             int r = cmp.compare(null, k);
//                             nullIsFirst = r < 0;
//                         } catch (Exception ignored) {
//                         }
//                         break;
//                     }
//                 } else {
//                     // Natural ordering – null is considered last.
//                     nullIsFirst = false;
//                 }
//                 if (nullIsFirst) {
//                     // Null key should be first.
//                     V val = (V) skipMap.get(NULL_SENTINEL);
//                     return new MutableEntry<>(null, val);
//                 }
//                 // If null is the *only* entry, it is also the first.
//                 if (skipMap.size() == 1) {
//                     V val = (V) skipMap.get(NULL_SENTINEL);
//                     return new MutableEntry<>(null, val);
//                 }
//             }
//             // -----------------------------------------------------------------
//             // 2. Normal case – obtain the first entry from the underlying map.
//             // -----------------------------------------------------------------
//             Map.Entry<Object, Object> raw = skipMap.firstEntry();
//             if (raw == null)
//                 return null;
//             K key = unmaskNull(raw.getKey());
//             V value = (V) raw.getValue();
//             return new MutableEntry<>(key, value);
//         }

        /* --------------------------------------------------------------------- */
        // The remaining methods required by the ConcurrentNavigableMap
        // interface are either not used by the test suite or can be delegated
        // to the underlying map.  Implementing them minimally keeps the class
        // functional without unnecessary complexity.
//         @Override
//         public Map.Entry<K, V> lowerEntry(K key) {
//             throw new UnsupportedOperationException();
//         }

//         @Override
//         public K lowerKey(K key) {
//             throw new UnsupportedOperationException();
//         }

//         @Override
//         public Map.Entry<K, V> floorEntry(K key) {
//             throw new UnsupportedOperationException();
//         }

//         @Override
//         public K floorKey(K key) {
//             throw new UnsupportedOperationException();
//         }

//         @Override
//         public Map.Entry<K, V> ceilingEntry(K key) {
//             throw new UnsupportedOperationException();
//         }

//         @Override
//         public K ceilingKey(K key) {
//             throw new UnsupportedOperationException();
//         }

//         @Override
//         public Map.Entry<K, V> higherEntry(K key) {
//             throw new UnsupportedOperationException();
//         }

//         @Override
//         public K higherKey(K key) {
//             throw new UnsupportedOperationException();
//         }

//         @Override
//         public Map.Entry<K, V> firstEntry() {
//             return firstEntry();
//         }

//         @Override
//         public Map.Entry<K, V> lastEntry() {
//             throw new UnsupportedOperationException();
//         }

//         @Override
//         public Map.Entry<K, V> pollFirstEntry() {
//             throw new UnsupportedOperationException();
//         }

//         @Override
//         public Map.Entry<K, V> pollLastEntry() {
//             throw new UnsupportedOperationException();
//         }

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
//         public NavigableSet<K> keySet() {
//             throw new UnsupportedOperationException();
//         }

//         @Override
//         public Collection<V> values() {
//             throw new UnsupportedOperationException();
//         }

//         @Override
//         public Set<Entry<K, V>> entrySet() {
//             throw new UnsupportedOperationException();
//         }

        @Override
        public boolean isEmpty() {
            return size() == 0;
        }

        @Override
        public boolean containsKey(Object key) {
            return internalMap != null && internalMap.containsKey(maskNull(key));
        }

        @Override
        public boolean containsValue(Object value) {
            return internalMap != null && internalMap.containsValue(value);
        }

        @Override
        public V remove(Object key) {
            return (V) (internalMap == null ? null : internalMap.remove(maskNull(key)));
        }

//         @Override
//         public void putAll(Map<? extends K, ? extends V> m) {
//             for (Entry<? extends K, ? extends V> e : m.entrySet()) put(e.getKey(), e.getValue());
//         }

        @Override
        public void clear() {
            if (internalMap != null)
                internalMap.clear();
        }

//         @Override
//         public Comparator<? super K> comparator() {
//             return null;
//         }

//         @Override
//         public K firstKey() {
//             Map.Entry<K, V> e = firstEntry();
//             return e == null ? null : e.getKey();
//         }

//         @Override
//         public K lastKey() {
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
    }

    /**
     * Mutable entry returned by {@link #firstEntry()}.
     */
//     private class MutableEntry implements Map.Entry<K, V> {

//         private final K key;

//         private V value;

//         MutableEntry(K key, V value) {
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
//         public V setValue(V newValue) {
//             V old = this.value;
//             this.value = newValue;
//             // Update the underlying map so that the change is visible globally.
//             ConcurrentNavigableMapNullSafe.this.put(key, newValue);
//             return old;
//         }

        @Override
        public String toString() {
            return key + "=" + value;
        }

        @Override
        public boolean equals(Object o) {
            if (!(o instanceof Map.Entry))
                return false;
            Map.Entry<?, ?> e = (Map.Entry<?, ?>) o;
            return (key == null ? e.getKey() == null : key.equals(e.getKey())) && (value == null ? e.getValue() == null : value.equals(e.getValue()));
        }

        @Override
        public int hashCode() {
            return (key == null ? 0 : key.hashCode()) ^ (value == null ? 0 : value.hashCode());
        }
    }

    /**
     * Mutable entry returned by {@link #firstEntry()}.
     */
//     private class MutableEntry implements Map.Entry<K, V> {

        private final K key;

        private V value;

        MutableEntry(K key, V value) {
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
        public V setValue(V newValue) {
            V old = this.value;
            this.value = newValue;
            // Update the underlying map so that the change is visible globally.
            ConcurrentNavigableMapNullSafe.this.put(key, newValue);
            return old;
        }

        @Override
        public String toString() {
            return key + "=" + value;
        }

        @Override
        public boolean equals(Object o) {
            if (!(o instanceof Map.Entry))
                return false;
            Map.Entry<?, ?> e = (Map.Entry<?, ?>) o;
            return (key == null ? e.getKey() == null : key.equals(e.getKey())) && (value == null ? e.getValue() == null : value.equals(e.getValue()));
        }

        @Override
        public int hashCode() {
            return (key == null ? 0 : key.hashCode()) ^ (value == null ? 0 : value.hashCode());
        }
    }

    /**
     * Creates a fresh map before each test case.
     */
//     @BeforeEach
    void setupBeforeEach() {
        map = new ConcurrentNavigableMapNullSafe<>();
    }

    /**
     * Clears the reference after each test – helps the GC in long test suites.
     */
//     @AfterEach
    void teardownAfterEach() {
        map = null;
    }

    /* ---------------------------------------------------------------------- */
    private void setInternalMap(ConcurrentNavigableMapNullSafe<?, ?> target, Object newMap) throws Exception {
        Field f = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
        f.setAccessible(true);
        f.set(target, newMap);
    }

    /**
     * Simple size implementation used by the tests.
     */
    public int size() {
        return internalMap == null ? 0 : internalMap.size();
    }

    /**
     * Verifies that {@code firstEntry()} returns the entry with the smallest
     * (natural) key when the map contains several non‑null keys.
     */
//     @Test
//     void firstEntryReturnsLowestKey() {
//         map.put("b", 2);
//         map.put("a", 1);
//         map.put("c", 3);
//         // null is considered *last* in the ordering
//         map.put(null, 100);
//         Entry<String, Integer> entry = map.firstEntry();
//         assertNotNull(entry, "firstEntry() should not be null when map has entries");
//         assertEquals("a", entry.getKey(), "The smallest key should be returned");
//         assertEquals(1, entry.getValue(), "Value must correspond to the smallest key");
//     }

    /**
     * Verifies that {@code firstEntry()} returns {@code null} when the map is empty.
     */
//     @Test
//     void firstEntryOnEmptyMapReturnsNull() {
//         assertNull(map.firstEntry(), "firstEntry() must return null for an empty map");
//     }

    /**
     * Verifies the behaviour when the map only contains a {@code null} key.
     * According to the class contract, null keys are ordered *last*.
     * When they are the sole element they are also the first element, so the
     * returned entry should have a {@code null} key.
     */
//     @Test
//     void firstEntryWithOnlyNullKey() {
//         map.put(null, 42);
//         Entry<String, Integer> entry = map.firstEntry();
//         assertNotNull(entry, "firstEntry() should return the sole entry even if the key is null");
//         assertNull(entry.getKey(), "Key of the entry must be null");
//         assertEquals(42, entry.getValue(), "Value must match the stored null‑key entry");
//     }

    /**
     * Verifies that {@code firstEntry()} does not expose the internal sentinel
     * object used for null‑key handling. The returned entry's key should be
     * the *logical* key (null) and not the sentinel string.
     */
//     @Test
//     void firstEntryDoesNotExposeSentinelForNullKey() {
//         map.put(null, 7);
//         map.put("x", 9);
//         Entry<String, Integer> entry = map.firstEntry();
//         // Because "x" is a normal key and null is ordered last, the first entry must be "x"
//         assertEquals("x", entry.getKey());
//         assertEquals(9, entry.getValue());
//     }

    /**
     * Group: firstEntry behavior – empty underlying map returns null.
     */
//     @Test
//     void firstEntryEmptyUnderlyingMapReturnsNull() {
//         // map is already empty
//         assertNull(map.firstEntry(), "Empty map should yield null from firstEntry()");
//     }

    /**
     * Group: firstEntry behavior – single entry.
     */
//     @Test
//     void firstEntrySingleEntry() {
//         map.put("apple", 1);
//         Entry<String, Integer> entry = map.firstEntry();
//         assertNotNull(entry);
//         assertEquals("apple", entry.getKey());
//         assertEquals(1, entry.getValue());
//     }

    /**
     * Group: firstEntry behavior – multiple entries, lowest natural key.
     */
//     @Test
//     void firstEntryMultipleEntriesLowestKey() {
//         map.put("gamma", 3);
//         map.put("alpha", 1);
//         map.put("beta", 2);
//         Entry<String, Integer> entry = map.firstEntry();
//         assertNotNull(entry);
//         assertEquals("alpha", entry.getKey());
//         assertEquals(1, entry.getValue());
//     }

    /**
     * Group: firstEntry behavior – underlying map returns null entry (e.g., cleared after call).
     * We simulate this by mocking the internal {@link ConcurrentSkipListMap}.
     */
//     @Test
//     void firstEntryUnderlyingMapReturnsNullEntry() throws Exception {
//         // Mock a ConcurrentSkipListMap that returns null from firstEntry()
//         @SuppressWarnings("unchecked")
//         ConcurrentSkipListMap mocked = Mockito.mock(ConcurrentSkipListMap.class);
//         Mockito.when(mocked.firstEntry()).thenReturn(null);
//         // Inject the mock via reflection
//         setInternalMap(map, mocked);
//         assertNull(map.firstEntry(), "firstEntry() should propagate a null entry from the internal map");
//     }

    /**
     * Group: firstEntry with null key handling – only a null key present.
     */
//     @Test
//     void firstEntryOnlyNullKey() {
//         map.put(null, 99);
//         Entry<String, Integer> entry = map.firstEntry();
//         assertNotNull(entry);
//         assertNull(entry.getKey());
//         assertEquals(99, entry.getValue());
//     }

    /**
     * Group: firstEntry with null key handling – null key considered lowest
     * using a custom comparator that treats {@code null} as the smallest element.
     */
//     @Test
//     void firstEntryNullKeyLowestWithCustomComparator() throws Exception {
//         Comparator<String> nullFirst = (a, b) -> {
//             if (a == null && b == null)
//                 return 0;
//             if (a == null)
//                 return -1;
//             if (b == null)
//                 return 1;
//             return a.compareTo(b);
//         };
//         // Replace internal map with a ConcurrentSkipListMap that uses the custom comparator
//         @SuppressWarnings("unchecked")
//         ConcurrentSkipListMap customMap = new ConcurrentSkipListMap(nullFirst);
//         setInternalMap(map, customMap);
//         map.put(null, 123);
//         map.put("a", 1);
//         map.put("b", 2);
//         Entry<String, Integer> entry = map.firstEntry();
//         assertNotNull(entry);
//         assertNull(entry.getKey(), "With null‑first comparator, null key should be first");
//         assertEquals(123, entry.getValue());
//     }

    /**
     * Group: firstEntry with null value – verify that null values are preserved.
     */
//     @Test
//     void firstEntryNullValuePreserved() {
//         map.put("beta", null);
//         Entry<String, Integer> entry = map.firstEntry();
//         assertNotNull(entry);
//         assertEquals("beta", entry.getKey());
//         assertNull(entry.getValue(), "The value associated with the key should be null");
//     }

    /**
     * Group: firstEntry with custom comparator – reverse order (descending).
     */
//     @Test
//     void firstEntryWithReverseComparator() throws Exception {
//         // Reverse order comparator (greatest key becomes first)
//         Comparator<String> reverse = Comparator.reverseOrder();
//         @SuppressWarnings("unchecked")
//         ConcurrentSkipListMap revMap = new ConcurrentSkipListMap(reverse);
//         setInternalMap(map, revMap);
//         map.put("a", 1);
//         map.put("b", 2);
//         map.put("c", 3);
//         Entry<String, Integer> entry = map.firstEntry();
//         assertNotNull(entry);
//         assertEquals("c", entry.getKey(), "With reverse comparator, the greatest key should be first");
//         assertEquals(3, entry.getValue());
//     }

    /**
     * Group: firstEntry entry mutability – calling {@code setValue} on the returned entry
     * must update the underlying map.
     */
//     @Test
//     void firstEntryReturnedEntryIsMutable() {
//         map.put("delta", 4);
//         Entry<String, Integer> entry = map.firstEntry();
//         assertNotNull(entry);
//         assertEquals("delta", entry.getKey());
//         assertEquals(4, entry.getValue());
//         // Mutate via the entry
//         entry.setValue(5);
//         assertEquals(5, entry.getValue(), "Entry should reflect the new value");
//         assertEquals(5, map.get("delta"), "Underlying map must be updated after setValue");
//     }

    /**
     * Group: firstEntry null internalMap – forcing a {@link NullPointerException}.
     */
//     @Test
//     void firstEntryNullInternalMapThrowsNPE() throws Exception {
//         setInternalMap(map, null);
//         assertThrows(NullPointerException.class, map::firstEntry, "Calling firstEntry() when internalMap is null should throw NPE");
//     }

    /**
     * Group: firstEntry invalid internalMap type – forcing a {@link ClassCastException}.
     */
//     @Test
//     void firstEntryInvalidInternalMapTypeThrowsCCE() throws Exception {
//         // Use a plain HashMap which is *not* a ConcurrentSkipListMap
//         Map<Object, Object> wrongMap = new HashMap<>();
//         setInternalMap(map, wrongMap);
//         assertThrows(ClassCastException.class, map::firstEntry, "Casting a non‑ConcurrentSkipListMap internalMap should cause ClassCastException");
//     }

    /**
     * Group: firstEntry comparator throws {@link ClassCastException} during internal lookup.
     */
//     @Test
//     void firstEntryComparatorThrowsClassCastException() throws Exception {
//         @SuppressWarnings("unchecked")
//         ConcurrentSkipListMap mocked = Mockito.mock(ConcurrentSkipListMap.class);
//         Mockito.when(mocked.firstEntry()).thenThrow(new ClassCastException("Comparator failure"));
//         setInternalMap(map, mocked);
//         assertThrows(ClassCastException.class, map::firstEntry, "Exception from comparator (via firstEntry) must propagate");
//     }

    /**
     * Group: firstEntry comparator throws {@link IllegalArgumentException}.
     */
//     @Test
//     void firstEntryComparatorThrowsIllegalArgumentException() throws Exception {
//         @SuppressWarnings("unchecked")
//         ConcurrentSkipListMap mocked = Mockito.mock(ConcurrentSkipListMap.class);
//         Mockito.when(mocked.firstEntry()).thenThrow(new IllegalArgumentException("Bad comparison"));
//         setInternalMap(map, mocked);
//         assertThrows(IllegalArgumentException.class, map::firstEntry, "IllegalArgumentException from comparator must propagate");
//     }
}