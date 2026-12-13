package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import java.util.ConcurrentModificationException;

class MapUtilities_mapToString_Test {

    /**
     * Map whose {@code entrySet()} method deliberately returns {@code null}.
     */
    private static class MapWithNullEntrySet<K, V> extends HashMap<K, V> {

        @Override
        public Set<Entry<K, V>> entrySet() {
            // force NPE inside mapToString
            return null;
        }
    }

    /**
     * Map whose {@code entrySet()} returns a Set whose {@code iterator()}
     * method returns {@code null}.
     */
    private static class MapWithNullIterator<K, V> extends HashMap<K, V> {

        @Override
        public Set<Entry<K, V>> entrySet() {
            return new AbstractSet<Entry<K, V>>() {

                @Override
                public Iterator<Entry<K, V>> iterator() {
                    // force NPE when mapToString calls iterator()
                    return null;
                }

                @Override
                public int size() {
                    return 0;
                }
            };
        }
    }

    /**
     * Map that mutates itself while its iterator is being used.
     * The iterator adds a new entry after returning the first entry,
     * causing a {@link ConcurrentModificationException} on the next
     * {@code hasNext()} call.
     */
    private static class MapThatModifiesDuringIteration<K, V> extends HashMap<K, V> {

        @Override
        public Set<Entry<K, V>> entrySet() {
            // Return a custom Set that provides a special iterator
            return new AbstractSet<Entry<K, V>>() {

                @Override
                public Iterator<Entry<K, V>> iterator() {
                    final Iterator<Entry<K, V>> delegate = MapThatModifiesDuringIteration.super.entrySet().iterator();
                    return new Iterator<Entry<K, V>>() {

                        private boolean firstReturned = false;

                        @Override
                        public boolean hasNext() {
                            return delegate.hasNext();
                        }

                        @Override
                        public Entry<K, V> next() {
                            Entry<K, V> e = delegate.next();
                            if (!firstReturned) {
                                // Mutate the underlying map after the first element is fetched
                                firstReturned = true;
                                // The modification will be detected by the iterator on the subsequent call
                                MapThatModifiesDuringIteration.this.put((K) "added", (V) "new");
                            }
                            return e;
                        }
                    };
                }

                @Override
                public int size() {
                    return MapThatModifiesDuringIteration.this.size();
                }
            };
        }
    }

    /**
     * Map containing a single entry whose {@code getKey()} throws
     * {@link IllegalStateException}.
     */
    private static class MapWithFaultyKeyEntry<K, V> extends AbstractMap<K, V> {

        @Override
        public Set<Entry<K, V>> entrySet() {
            return Collections.singleton(new Entry<K, V>() {

                @Override
                public K getKey() {
                    throw new IllegalStateException("Key retrieval failed");
                }

                @Override
                public V getValue() {
                    return null;
                }

                @Override
                public V setValue(V value) {
                    return null;
                }
            });
        }
    }

    /**
     * Map containing a single entry whose {@code getValue()} throws
     * {@link IllegalArgumentException}.
     */
    private static class MapWithFaultyValueEntry<K, V> extends AbstractMap<K, V> {

        @Override
        public Set<Entry<K, V>> entrySet() {
            return Collections.singleton(new Entry<K, V>() {

                @Override
                public K getKey() {
                    return null;
                }

                @Override
                public V getValue() {
                    throw new IllegalArgumentException("Value retrieval failed");
                }

                @Override
                public V setValue(V value) {
                    return null;
                }
            });
        }
    }

    @Test
    void testEmptyMap() {
        Map<String, String> empty = new HashMap<>();
        assertEquals("{}", MapUtilities.mapToString(empty));
    }

    @Test
    void testSingleEntry() {
        Map<String, Integer> map = new LinkedHashMap<>();
        map.put("a", 1);
        assertEquals("{a=1}", MapUtilities.mapToString(map));
    }

    @Test
    void testMultipleEntriesPreservesInsertionOrder() {
        Map<String, String> map = new LinkedHashMap<>();
        map.put("first", "alpha");
        map.put("second", "beta");
        map.put("third", "gamma");
        assertEquals("{first=alpha, second=beta, third=gamma}", MapUtilities.mapToString(map));
    }

    @Test
    void testSelfReferenceAsKey() {
        Map<Object, Object> map = new HashMap<>();
        map.put(map, "value");
        assertEquals("{(this Map)=value}", MapUtilities.mapToString(map));
    }

    @Test
    void testSelfReferenceAsValue() {
        Map<String, Object> map = new HashMap<>();
        map.put("key", map);
        assertEquals("{key=(this Map)}", MapUtilities.mapToString(map));
    }

    @Test
    void testNullKeyAndNullValue() {
        Map<String, String> map = new HashMap<>();
        map.put(null, null);
        assertEquals("{null=null}", MapUtilities.mapToString(map));
    }

    @Test
    @DisplayName("null map should throw NullPointerException")
    void testNullMap() {
        assertThrows(NullPointerException.class, () -> MapUtilities.mapToString(null));
    }

    @Test
    @DisplayName("map with entrySet() returning null should throw NullPointerException")
    void testMapWithNullEntrySet() {
        Map<Object, Object> map = new MapWithNullEntrySet<>();
        assertThrows(NullPointerException.class, () -> MapUtilities.mapToString(map));
    }

    @Test
    @DisplayName("map with iterator() returning null should throw NullPointerException")
    void testMapWithNullIterator() {
        Map<Object, Object> map = new MapWithNullIterator<>();
        assertThrows(NullPointerException.class, () -> MapUtilities.mapToString(map));
    }

    @Test
    @DisplayName("map that modifies itself during iteration should throw ConcurrentModificationException")
    void testConcurrentModificationDuringIteration() {
        Map<Object, Object> map = new MapThatModifiesDuringIteration<>();
        // Populate with a single entry; the iterator will add a second entry on the first call to next()
        map.put("initial", "value");
        assertThrows(ConcurrentModificationException.class, () -> MapUtilities.mapToString(map));
    }

    @Test
    @DisplayName("entry whose getKey() throws IllegalStateException should propagate")
    void testEntryKeyThrowsException() {
        Map<Object, Object> map = new MapWithFaultyKeyEntry<>();
        assertThrows(IllegalStateException.class, () -> MapUtilities.mapToString(map));
    }

    @Test
    @DisplayName("entry whose getValue() throws IllegalArgumentException should propagate")
    void testEntryValueThrowsException() {
        Map<Object, Object> map = new MapWithFaultyValueEntry<>();
        assertThrows(IllegalArgumentException.class, () -> MapUtilities.mapToString(map));
    }
}