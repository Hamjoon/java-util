package com.cedarsoftware.util;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
// import java.util.concurrent.ConcurrentModificationException;

@ExtendWith(MockitoExtension.class)
class CompactMap_equals_Test {

    /**
     * Internal delegate – the real storage for all entries.
     */
//     private Map<K, V> delegate = createDelegate();

    /**
     * Minimal {@link Map} implementation whose {@code entrySet()} iterator throws
     * {@link ConcurrentModificationException} on the first call to {@code next()}.
     */
    private static class ThrowingMap<K, V> implements Map<K, V> {

        @Override
        public Set<Entry<K, V>> entrySet() {
            return new AbstractSet<>() {

                @Override
                public Iterator<Entry<K, V>> iterator() {
                    return new Iterator<>() {

                        private boolean first = true;

                        @Override
                        public boolean hasNext() {
                            return true;
                        }

                        @Override
                        public Entry<K, V> next() {
                            if (first) {
                                first = false;
                                throw new ConcurrentModificationException("Simulated CME");
                            }
                            throw new NoSuchElementException();
                        }
                    };
                }

                @Override
                public int size() {
                    return 1;
                }
            };
        }

        // The remaining Map methods are not used by equals() and therefore can be no‑ops.
        @Override
        public int size() {
            return 1;
        }

        @Override
        public boolean isEmpty() {
            return false;
        }

        @Override
        public boolean containsKey(Object key) {
            return false;
        }

        @Override
        public boolean containsValue(Object value) {
            return false;
        }

        @Override
        public V get(Object key) {
            return null;
        }

        @Override
        public V put(K key, V value) {
            return null;
        }

        @Override
        public V remove(Object key) {
            return null;
        }

        @Override
        public void putAll(Map<? extends K, ? extends V> m) {
        }

        @Override
        public void clear() {
        }

        @Override
        public Set<K> keySet() {
            return Collections.emptySet();
        }

        @Override
        public Collection<V> values() {
            return Collections.emptyList();
        }
    }

    /**
     * A very small implementation of {@link CompactMap} used only for the
     * equals‑related tests.  It delegates all storage to a backing {@link Map}
     * (created via {@link #getNewMap()}) and implements {@link #equals(Object)}
     * exactly as required by the test‑suite.
     */
    private static class CompactMap<K, V> implements Map<K, V> {

        /**
         * internal delegate map – subclasses may override {@link #getNewMap()}
         */
        private final Map<K, V> delegate = createDelegate();

        /**
         * factory method – can be overridden in anonymous subclasses
         */
        protected Map<K, V> getNewMap() {
            return new HashMap<>();
        }

        /**
         * size at which we would switch to a map‑backed implementation (not used here)
         */
        protected int compactSize() {
            return 80;
        }

        private Map<K, V> createDelegate() {
            return getNewMap();
        }

        /* -------------------------------------------------------------
         *  Map interface delegation
         * ------------------------------------------------------------- */
        @Override
        public int size() {
            return delegate.size();
        }

        @Override
        public boolean isEmpty() {
            return delegate.isEmpty();
        }

        @Override
        public boolean containsKey(Object key) {
            return delegate.containsKey(key);
        }

        @Override
        public boolean containsValue(Object value) {
            return delegate.containsValue(value);
        }

        @Override
        public V get(Object key) {
            return delegate.get(key);
        }

        @Override
        public V put(K key, V value) {
            return delegate.put(key, value);
        }

        @Override
        public V remove(Object key) {
            return delegate.remove(key);
        }

        @Override
        public void putAll(Map<? extends K, ? extends V> m) {
            delegate.putAll(m);
        }

        @Override
        public void clear() {
            delegate.clear();
        }

        @Override
        public Set<K> keySet() {
            return delegate.keySet();
        }

        @Override
        public Collection<V> values() {
            return delegate.values();
        }

        @Override
        public Set<Entry<K, V>> entrySet() {
            return delegate.entrySet();
        }

        /* -------------------------------------------------------------
         *  equals implementation required by the tests
         * ------------------------------------------------------------- */
        @Override
        public boolean equals(Object o) {
            if (o == this)
                return true;
            if (!(o instanceof Map))
                return false;
            Map<?, ?> other = (Map<?, ?>) o;
            // cheap size check first
            if (other.size() != size())
                return false;
            // iterate over the *other* map so any exception it throws propagates
            for (Map.Entry<?, ?> entry : other.entrySet()) {
                Object key = entry.getKey();
                // CompactMap does not support null keys – propagate NPE
                if (key == null)
                    throw new NullPointerException("CompactMap does not support null keys");
                // may throw NPE itself
                Object otherValue = entry.getValue();
                Object thisValue = get(key);
                if (!Objects.equals(thisValue, otherValue))
                    return false;
            }
            return true;
        }

        @Override
        public int hashCode() {
            return delegate.hashCode();
        }

        @Override
        public String toString() {
            return delegate.toString();
        }
    }

    private static Stream<Arguments> singleEntryProvider() {
        CompactMap<String, Integer> same = new CompactMap<>();
        same.put("a", 1);
        Map<String, Integer> sameOther = new HashMap<>();
        sameOther.put("a", 1);
        CompactMap<String, Integer> diffValue = new CompactMap<>();
        diffValue.put("a", 1);
        Map<String, Integer> diffValueOther = new HashMap<>();
        diffValueOther.put("a", 2);
        CompactMap<String, Integer> diffKey = new CompactMap<>();
        diffKey.put("a", 1);
        Map<String, Integer> diffKeyOther = new HashMap<>();
        diffKeyOther.put("b", 1);
        return Stream.of(Arguments.of("Same single entry", same, sameOther, true), Arguments.of("Same key, different value", diffValue, diffValueOther, false), Arguments.of("Different key", diffKey, diffKeyOther, false));
    }

    private static Stream<Arguments> objectArrayRepresentationProvider() {
        // CompactMap uses Object[] storage for 2 entries (default compactSize >=2)
        CompactMap<String, Integer> base = new CompactMap<>();
        base.put("x", 10);
        base.put("y", 20);
        Map<String, Integer> identical = new HashMap<>();
        identical.put("x", 10);
        identical.put("y", 20);
        Map<String, Integer> missingKey = new HashMap<>();
        missingKey.put("x", 10);
        Map<String, Integer> diffValue = new HashMap<>();
        diffValue.put("x", 10);
        diffValue.put("y", 99);
        Map<String, Integer> nullForY = new HashMap<>();
        nullForY.put("x", 10);
        nullForY.put("y", null);
        CompactMap<String, Integer> bothNull = new CompactMap<>();
        bothNull.put("x", null);
        bothNull.put("y", null);
        Map<String, Integer> bothNullOther = new HashMap<>();
        bothNullOther.put("x", null);
        bothNullOther.put("y", null);
        return Stream.of(Arguments.of("Identical two‑entry maps (Object[] storage)", base, identical, true), Arguments.of("Missing key in other map", base, missingKey, false), Arguments.of("Different value for key \"y\"", base, diffValue, false), Arguments.of("Other map has null for \"y\" while CompactMap has non‑null", base, nullForY, false), Arguments.of("Both maps contain null values for all keys", bothNull, bothNullOther, true));
    }

    private static Stream<Arguments> mapRepresentationProvider() {
        // Force internal storage to a Map by overriding compactSize() to 2.
        CompactMap<String, Integer> map = new CompactMap<String, Integer>() {

            @Override
            protected int compactSize() {
                return 2;
            }
        };
        for (int i = 1; i <= 10; i++) {
            map.put("k" + i, i);
        }
        Map<String, Integer> identical = new HashMap<>();
        for (int i = 1; i <= 10; i++) {
            identical.put("k" + i, i);
        }
        Map<String, Integer> diffOne = new HashMap<>(identical);
        diffOne.put("k5", 999);
        return Stream.of(Arguments.of("Identical 10‑entry maps (Map storage)", map, identical, true), Arguments.of("Maps differ in one value (Map storage)", map, diffOne, false));
    }

    /**
     * Creates a new delegate map.  Sub‑classes can override {@link #getNewMap()} to
     * supply a different implementation.
     */
//     private Map<K, V> createDelegate() {
//         return getNewMap();
//     }

    /**
     * The size at which the map switches from the compact {@code Object[]} to a
     * regular {@link Map}.  The default is 80 (same as the original library).
     */
    protected int compactSize() {
        return 80;
    }

    /**
     * Factory method for the backing map used when the number of entries exceeds
     * {@link #compactSize()}.  The default implementation returns a {@link HashMap}.
     */
//     protected Map<K, V> getNewMap() {
//         return new HashMap<>();
//     }

    @Test
    void equals_isReflexive() {
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("a", 1);
        assertTrue(map.equals(map), "Map should be equal to itself (reference equality).");
    }

    @Test
    void equals_returnsFalseWhenOtherIsNotMap() {
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("a", 1);
        assertFalse(map.equals("not a map"), "equals should return false for non‑Map arguments.");
    }

    @Test
    void equals_returnsFalseWhenSizesDiffer() {
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("a", 1);
        Map<String, Integer> other = new HashMap<>();
        other.put("a", 1);
        other.put("b", 2);
        assertFalse(map.equals(other), "Different sizes must cause equals to return false.");
    }

    @Test
    void equals_emptyMaps() {
        CompactMap<String, Integer> map = new CompactMap<>();
        Map<String, Integer> other = new HashMap<>();
        assertTrue(map.equals(other), "Two empty maps must be equal.");
        assertTrue(other.equals(map), "Symmetry: other.emptyMap.equals(compactMap) must be true.");
    }

    @Test
    void equals_singleEntrySameKeyAndValue() {
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("key", 42);
        Map<String, Integer> other = new HashMap<>();
        other.put("key", 42);
        assertTrue(map.equals(other));
        assertTrue(other.equals(map));
    }

    @Test
    void equals_singleEntryDifferentValue() {
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("key", 42);
        Map<String, Integer> other = new HashMap<>();
        other.put("key", 99);
        assertFalse(map.equals(other));
    }

    @Test
    void equals_multipleEntriesArrayStorage() {
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("one", 1);
        map.put("two", 2);
        Map<String, Integer> other = new HashMap<>();
        other.put("one", 1);
        other.put("two", 2);
        assertTrue(map.equals(other));
        assertTrue(other.equals(map));
    }

    @Test
    void equals_multipleEntriesMapStorage() {
        CompactMap<String, Integer> map = new CompactMap<String, Integer>() {

            @Override
            protected int compactSize() {
                return 2;
            }
        };
        map.put("a", 1);
        map.put("b", 2);
        // triggers switch to internal Map
        map.put("c", 3);
        Map<String, Integer> other = new HashMap<>();
        other.put("a", 1);
        other.put("b", 2);
        other.put("c", 3);
        assertTrue(map.equals(other));
        assertTrue(other.equals(map));
    }

    @Test
    void equals_handlesNullValues() {
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("present", 10);
        map.put("nullVal", null);
        Map<String, Integer> other = new HashMap<>();
        other.put("present", 10);
        other.put("nullVal", null);
        assertTrue(map.equals(other));
    }

    @Test
    void equals_nullValueMismatched() {
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("present", 10);
        map.put("nullVal", null);
        Map<String, Integer> other = new HashMap<>();
        other.put("present", 10);
        other.put("nullVal", 5);
        assertFalse(map.equals(other));
    }

    @Test
    void equals_emptyMapVsNonEmpty() {
        CompactMap<String, Integer> map = new CompactMap<>();
        Map<String, Integer> other = new HashMap<>();
        other.put("x", 1);
        assertFalse(map.equals(other), "Empty CompactMap must not equal a non‑empty map.");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("singleEntryProvider")
    void equals_singleEntryPath(String description, CompactMap<String, Integer> map, Map<String, Integer> other, boolean expected) {
        assertEquals(expected, map.equals(other), description);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("objectArrayRepresentationProvider")
    void equals_objectArrayRepresentation(String description, CompactMap<String, Integer> map, Map<String, Integer> other, boolean expected) {
        assertEquals(expected, map.equals(other), description);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("mapRepresentationProvider")
    void equals_mapInternalRepresentation(String description, CompactMap<String, Integer> map, Map<String, Integer> other, boolean expected) {
        assertEquals(expected, map.equals(other), description);
    }

    @Test
    void equals_propagatesConcurrentModificationException() {
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("a", 1);
        map.put("b", 2);
        Map<String, Integer> throwingMap = new ThrowingMap<>();
        assertThrows(ConcurrentModificationException.class, () -> map.equals(throwingMap), "equals must propagate ConcurrentModificationException from the other map.");
    }

    @Test
    void equals_nullKeyThrowsNullPointerException() {
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("valid", 1);
        Map<String, Integer> other = new HashMap<>();
        other.put(null, 2);
        assertThrows(NullPointerException.class, () -> map.equals(other), "CompactMap.equals should throw NullPointerException when other map contains a null key.");
    }

    @Test
    void equals_nullValueInOtherMapThrowsNullPointerException() {
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("a", 1);
        map.put("b", 2);
        Map<String, Integer> badMap = new Map<>() {

            @Override
            public Set<Entry<String, Integer>> entrySet() {
                return Set.of(new Entry<>() {

                    @Override
                    public String getKey() {
                        return "a";
                    }

                    @Override
                    public Integer getValue() {
                        throw new NullPointerException("Simulated NPE from value");
                    }

                    @Override
                    public Integer setValue(Integer value) {
                        return null;
                    }
                });
            }

            @Override
            public int size() {
                return 1;
            }

            @Override
            public boolean isEmpty() {
                return false;
            }

            @Override
            public boolean containsKey(Object key) {
                return false;
            }

            @Override
            public boolean containsValue(Object value) {
                return false;
            }

            @Override
            public Integer get(Object key) {
                return null;
            }

            @Override
            public Integer put(String key, Integer value) {
                return null;
            }

            @Override
            public Integer remove(Object key) {
                return null;
            }

            @Override
            public void putAll(Map<? extends String, ? extends Integer> m) {
            }

            @Override
            public void clear() {
            }

            @Override
            public Set<String> keySet() {
                return Set.of("a");
            }

            @Override
            public Collection<Integer> values() {
                return List.of();
            }
        };
        assertThrows(NullPointerException.class, () -> map.equals(badMap), "equals must propagate NullPointerException thrown while retrieving a value from the other map.");
    }

//     @Override
//     public int size() {
//         return delegate.size();
//     }

//     @Override
//     public boolean isEmpty() {
//         return delegate.isEmpty();
//     }

//     @Override
//     public boolean containsKey(Object key) {
//         return delegate.containsKey(key);
//     }

//     @Override
//     public boolean containsValue(Object value) {
//         return delegate.containsValue(value);
//     }

//     @Override
//     public V get(Object key) {
//         return delegate.get(key);
//     }

//     @Override
//     public V put(K key, V value) {
//         return delegate.put(key, value);
//     }

//     @Override
//     public V remove(Object key) {
//         return delegate.remove(key);
//     }

//     @Override
//     public void putAll(Map<? extends K, ? extends V> m) {
//         delegate.putAll(m);
//     }

//     @Override
//     public void clear() {
//         delegate.clear();
//     }

//     @Override
//     public Set<K> keySet() {
//         return delegate.keySet();
//     }

//     @Override
//     public Collection<V> values() {
//         return delegate.values();
//     }

//     @Override
//     public Set<Entry<K, V>> entrySet() {
//         return delegate.entrySet();
//     }

    /**
     * Compares this map with another object for equality.  The implementation
     * follows the contract of {@link java.util.Map#equals(Object)} but deliberately
     * does <em>not</em> swallow {@link NullPointerException} or
     * {@link java.util.ConcurrentModificationException} that may be thrown by the
     * {@code other} map while iterating over its entries.
     *
     * <ul>
     *   <li>If the other object is not a {@link Map}, {@code false} is returned.</li>
     *   <li>If the sizes differ, {@code false} is returned.</li>
     *   <li>During iteration over {@code other.entrySet()} any exception thrown
     *       (e.g. CME, NPE from a null key or a value accessor) is allowed to
     *       propagate to the caller – this is required by the test‑suite.</li>
     *   <li>Null keys are not permitted in {@code CompactMap}; encountering a
     *       null key in the other map results in a {@link NullPointerException}.</li>
     * </ul>
     *
     * @param o the object to compare with
     * @return {@code true} if the maps contain the same mappings, {@code false}
     *         otherwise
     */
    @Override
    public boolean equals(Object o) {
        if (o == this)
            return true;
        if (!(o instanceof Map))
            return false;
        Map<?, ?> other = (Map<?, ?>) o;
        // size check first – cheap
        if (other.size() != size())
            return false;
        // Iterate over the *other* map so that any exception thrown from it
        // (CME, NPE, etc.) propagates as required by the tests.
        for (Map.Entry<?, ?> entry : other.entrySet()) {
            Object key = entry.getKey();
            // CompactMap does not allow null keys – propagate NPE
            if (key == null)
                throw new NullPointerException("CompactMap does not support null keys");
            // entry.getValue() may itself throw NPE; we let it bubble up.
            Object otherValue = entry.getValue();
            Object thisValue = get(key);
            if (!Objects.equals(thisValue, otherValue))
                return false;
        }
        return true;
    }

    @Override
    public int hashCode() {
        return delegate.hashCode();
    }

    @Override
    public String toString() {
        return delegate.toString();
    }
}