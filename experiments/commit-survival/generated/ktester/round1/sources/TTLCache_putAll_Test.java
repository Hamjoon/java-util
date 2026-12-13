package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import java.util.ConcurrentModificationException;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class TTLCache_putAll_Test {

    private TTLCache<Integer, String> ttlCache;

    /**
     * A map whose iterator throws a RuntimeException after the first element.
     */
    private static class FaultyMap<K, V> extends AbstractMap<K, V> {

        private final Map<K, V> delegate;

        FaultyMap(Map<K, V> delegate) {
            this.delegate = delegate;
        }

        @Override
        public Set<Entry<K, V>> entrySet() {
            return new AbstractSet<>() {

                @Override
                public Iterator<Entry<K, V>> iterator() {
                    Iterator<Entry<K, V>> it = delegate.entrySet().iterator();
                    return new Iterator<>() {

                        private boolean first = true;

                        @Override
                        public boolean hasNext() {
                            return it.hasNext();
                        }

                        @Override
                        public Entry<K, V> next() {
                            if (first) {
                                first = false;
                                return it.next();
                            }
                            throw new RuntimeException("iteration failure");
                        }
                    };
                }

                @Override
                public int size() {
                    return delegate.size();
                }
            };
        }
    }

    /**
     * A map whose entrySet() method returns null.
     */
    private static class NullEntrySetMap<K, V> extends AbstractMap<K, V> {

        @Override
        public Set<Entry<K, V>> entrySet() {
            // deliberately broken
            return null;
        }
    }

    /**
     * A map whose iterator yields a null Entry object.
     */
    private static class NullEntryMap<K, V> extends AbstractMap<K, V> {

        @Override
        public Set<Entry<K, V>> entrySet() {
            return new AbstractSet<>() {

                @Override
                public Iterator<Entry<K, V>> iterator() {
                    return Collections.singletonList((Entry<K, V>) null).iterator();
                }

                @Override
                public int size() {
                    return 1;
                }
            };
        }
    }

    /**
     * A map whose entry's getKey() throws IllegalArgumentException.
     */
    private static class FaultyKeyMap<K, V> extends AbstractMap<K, V> {

        @Override
        public Set<Entry<K, V>> entrySet() {
            return Set.of(new Entry<>() {

                @Override
                public K getKey() {
                    throw new IllegalArgumentException("key failure");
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
     * A map whose entry's getValue() throws IllegalStateException.
     */
    private static class FaultyValueMap<K, V> extends AbstractMap<K, V> {

        @Override
        public Set<Entry<K, V>> entrySet() {
            return Set.of(new Entry<>() {

                @Override
                public K getKey() {
                    return null;
                }

                @Override
                public V getValue() {
                    throw new IllegalStateException("value failure");
                }

                @Override
                public V setValue(V value) {
                    return null;
                }
            });
        }
    }

    /**
     * A map that throws ConcurrentModificationException after a few entries.
     */
    private static class ConcurrentModificationMap<K, V> extends AbstractMap<K, V> {

        private final Map<K, V> delegate;

        private int counter = 0;

        ConcurrentModificationMap(Map<K, V> delegate) {
            this.delegate = delegate;
        }

        @Override
        public Set<Entry<K, V>> entrySet() {
            return new AbstractSet<>() {

                @Override
                public Iterator<Entry<K, V>> iterator() {
                    Iterator<Entry<K, V>> it = delegate.entrySet().iterator();
                    return new Iterator<>() {

                        @Override
                        public boolean hasNext() {
                            return it.hasNext();
                        }

                        @Override
                        public Entry<K, V> next() {
                            if (counter++ > 1) {
                                // after two successful calls
                                throw new ConcurrentModificationException("concurrent modification");
                            }
                            return it.next();
                        }
                    };
                }

                @Override
                public int size() {
                    return delegate.size();
                }
            };
        }
    }

    /**
     * Create a fresh cache for each test. The TTL is deliberately short so that we can
     * verify expiration behaviour without long waits. The cleanup interval is also short
     * to make the background purge run quickly.
     */
    @BeforeEach
    void setupBeforeEach() {
        // ttl = 500 ms, no LRU size limit, cleanup interval = 100 ms
        ttlCache = new TTLCache<>(500, -1, 100);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the cache is cleared between tests; not strictly required because a new instance is created,
        // but it makes the intent explicit.
        ttlCache.clear();
    }

    /**
     * The TTLCache implementation uses a single background thread for purging expired entries.
     * After all tests have run we shut it down to avoid thread‑leaks.
     */
    @AfterAll
    static void teardownAfterAll() {
        TTLCache.shutdown();
    }

    private static Stream<Arguments> normalPutAllProvider() {
        return Stream.of(// Normal operation – multiple entries
        Arguments.of(new TTLCache<>(500, -1, 100), Map.of("a", 1, "b", 2, "c", 3), 3, Map.of("a", 1, "b", 2, "c", 3)), // Empty source map
        Arguments.of(new TTLCache<>(500, -1, 100), Collections.emptyMap(), 0, Collections.emptyMap()), // Map containing null key
        Arguments.of(new TTLCache<>(500, -1, 100), Collections.singletonMap(null, 42), 1, Collections.singletonMap(null, 42)), // Map containing null value
        Arguments.of(new TTLCache<>(500, -1, 100), Collections.singletonMap("key", null), 1, Collections.singletonMap("key", null)), // Map with duplicate keys (last value wins)
        Arguments.of(new TTLCache<>(500, -1, 100), new LinkedHashMap<String, Integer>() {

            {
                put("x", 1);
                put("x", 2);
            }
        }, 1, Collections.singletonMap("x", 2)), // Overwrite existing keys
        Arguments.of(new TTLCache<>(500, -1, 100) {

            {
                put("x", 10);
                put("y", 20);
            }
        }, Map.of("x", 100, "z", 30), 3, Map.of("x", 100, "y", 20, "z", 30)), // Unmodifiable source map
        Arguments.of(new TTLCache<>(500, -1, 100), Collections.unmodifiableMap(Map.of(1, "one", 2, "two")), 2, Map.of(1, "one", 2, "two")), // Map with null key followed by non‑null key
        Arguments.of(new TTLCache<>(500, -1, 100), new LinkedHashMap<String, String>() {

            {
                put(null, "nullVal");
                put("k", "v");
            }
        }, 2, Map.of(null, "nullVal", "k", "v")), // Large map (stress test)
        Arguments.of(new TTLCache<>(500, -1, 100), IntStream.rangeClosed(1, 1000).boxed().collect(Collectors.toMap(i -> i, i -> i * 10)), 1000, Map.of(500, 5000, 1000, 10000)));
    }

    @Test
    void testPutAllAddsAllEntries() {
        // GIVEN
        Map<Integer, String> source = new HashMap<>();
        source.put(1, "A");
        source.put(2, "B");
        source.put(3, "C");
        // WHEN
        ttlCache.putAll(source);
        // THEN
        assertEquals(3, ttlCache.size(), "Cache should contain three entries after putAll");
        assertEquals("A", ttlCache.get(1));
        assertEquals("B", ttlCache.get(2));
        assertEquals("C", ttlCache.get(3));
    }

    @Test
    void testPutAllOverridesExistingEntries() {
        // GIVEN
        ttlCache.put(1, "Old");
        ttlCache.put(2, "Old2");
        Map<Integer, String> source = new HashMap<>();
        source.put(1, "New");
        source.put(3, "Third");
        // WHEN
        ttlCache.putAll(source);
        // THEN
        assertEquals(3, ttlCache.size(), "Cache should contain three entries after overriding");
        assertEquals("New", ttlCache.get(1), "Existing key should be overridden");
        assertEquals("Old2", ttlCache.get(2), "Unchanged key should retain its value");
        assertEquals("Third", ttlCache.get(3), "New key should be added");
    }

    @Test
    void testPutAllWithEmptyMapDoesNotChangeCache() {
        // GIVEN
        ttlCache.put(1, "A");
        ttlCache.put(2, "B");
        Map<Integer, String> empty = new HashMap<>();
        // WHEN
        ttlCache.putAll(empty);
        // THEN
        assertEquals(2, ttlCache.size(), "Cache size should remain unchanged after putAll with empty map");
        assertEquals("A", ttlCache.get(1));
        assertEquals("B", ttlCache.get(2));
    }

    @Test
    void testPutAllEntriesExpireAccordingToTTL() throws InterruptedException {
        // GIVEN
        Map<Integer, String> source = new HashMap<>();
        source.put(10, "X");
        source.put(20, "Y");
        ttlCache.putAll(source);
        assertEquals(2, ttlCache.size(), "Cache should contain two entries immediately after putAll");
        assertTrue(ttlCache.containsKey(10));
        assertTrue(ttlCache.containsKey(20));
        // WHEN – wait longer than the TTL (500 ms) plus a small buffer for the purge task
        Thread.sleep(800);
        // THEN – entries should have been removed by the background purge
        assertEquals(0, ttlCache.size(), "Cache should be empty after TTL expiration");
        assertFalse(ttlCache.containsKey(10));
        assertFalse(ttlCache.containsKey(20));
    }

    @ParameterizedTest(name = "{index}: putAll on cache {0} with map size {2}")
    @MethodSource("normalPutAllProvider")
    void testPutAllNormalBehaviour(TTLCache<?, ?> cache, Map<?, ?> source, int expectedSize, Map<?, ?> expectedContent) {
        // Use raw types to bypass generic capture issues – the test data guarantees type compatibility.
        ((TTLCache) cache).putAll((Map) source);
        assertEquals(expectedSize, cache.size(), "Cache size mismatch");
        expectedContent.forEach((k, v) -> assertEquals(v, cache.get(k), "Value mismatch for key: " + k));
    }

    @Test
    void testPutAllNullMapArgument() {
        TTLCache<String, String> cache = new TTLCache<>(500, -1, 100);
        assertThrows(NullPointerException.class, () -> cache.putAll(null), "putAll should throw NPE when the supplied map is null");
    }

    @Test
    void testPutAllIncompatibleKeyType() {
        TTLCache<String, Integer> cache = new TTLCache<>(500, -1, 100);
        @SuppressWarnings("unchecked")
        Map rawMap = new HashMap() {

            {
                // Integer key, Integer value
                put(123, 456);
            }
        };
        assertThrows(ClassCastException.class, () -> cache.putAll(rawMap), "putAll should propagate ClassCastException for incompatible key types");
    }

    @Test
    void testPutAllIncompatibleValueType() {
        TTLCache<String, String> cache = new TTLCache<>(500, -1, 100);
        @SuppressWarnings("unchecked")
        Map rawMap = new HashMap() {

            {
                // String key, Integer value
                put("key", 99);
            }
        };
        assertThrows(ClassCastException.class, () -> cache.putAll(rawMap), "putAll should propagate ClassCastException for incompatible value types");
    }

    @Test
    void testPutAllSourceMapThrowsDuringIteration() {
        TTLCache<String, Integer> cache = new TTLCache<>(500, -1, 100);
        Map<String, Integer> faulty = new FaultyMap<>(Map.of("a", 1, "b", 2));
        RuntimeException ex = assertThrows(RuntimeException.class, () -> cache.putAll(faulty));
        assertEquals("iteration failure", ex.getMessage());
        // The first entry should have been inserted before the exception.
        assertTrue(cache.containsKey("a"));
        assertEquals(1, cache.get("a"));
        // The second entry may be missing.
        assertFalse(cache.containsKey("b"));
    }

    @Test
    void testPutAllSourceMapEntrySetReturnsNull() {
        TTLCache<String, Integer> cache = new TTLCache<>(500, -1, 100);
        Map<String, Integer> nullEntrySetMap = new NullEntrySetMap<>();
        assertThrows(NullPointerException.class, () -> cache.putAll(nullEntrySetMap));
    }

    @Test
    void testPutAllIteratorReturnsNullEntry() {
        TTLCache<String, Integer> cache = new TTLCache<>(500, -1, 100);
        Map<String, Integer> nullEntryMap = new NullEntryMap<>();
        assertThrows(NullPointerException.class, () -> cache.putAll(nullEntryMap));
    }

    @Test
    void testPutAllEntryGetKeyThrowsException() {
        TTLCache<String, Integer> cache = new TTLCache<>(500, -1, 100);
        Map<String, Integer> faultyKeyMap = new FaultyKeyMap<>();
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> cache.putAll(faultyKeyMap));
        assertEquals("key failure", ex.getMessage());
    }

    @Test
    void testPutAllEntryGetValueThrowsException() {
        TTLCache<String, Integer> cache = new TTLCache<>(500, -1, 100);
        Map<String, Integer> faultyValueMap = new FaultyValueMap<>();
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> cache.putAll(faultyValueMap));
        assertEquals("value failure", ex.getMessage());
    }

    @Test
    void testPutAllConcurrentModificationDuringIteration() {
        TTLCache<String, Integer> cache = new TTLCache<>(500, -1, 100);
        Map<String, Integer> cmMap = new ConcurrentModificationMap<>(Map.of("a", 1, "b", 2, "c", 3));
        assertThrows(ConcurrentModificationException.class, () -> cache.putAll(cmMap));
        // At least the first entry should be present.
        assertTrue(cache.containsKey("a"));
    }

    @Test
    void testPutAllAfterCacheShutdown() {
        TTLCache<String, Integer> cache = new TTLCache<>(500, -1, 100);
        // put the global executor into a shut‑down state
        TTLCache.shutdown();
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> cache.putAll(Map.of("a", 1, "b", 2)));
        assertTrue(ex.getMessage().toLowerCase().contains("shutdown"));
    }
}
