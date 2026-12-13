import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.AbstractMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ThreadedLRUCacheStrategy_equals_Test {

    private static final int CAPACITY = 10;

    private static final int CLEANUP_DELAY_MILLIS = 50;

//     private ThreadedLRUCacheStrategy<String, Integer> cache;

    /**
     * Cache subclass whose {@code entrySet()} deliberately returns {@code null}.
     */
//     static class NullEntrySetCache<K, V> extends ThreadedLRUCacheStrategy<K, V> {

        NullEntrySetCache(int capacity, int cleanupDelayMillis) {
            super(capacity, cleanupDelayMillis);
        }

//         @Override
//         public Set<Map.Entry<K, V>> entrySet() {
//             // force NPE in equals()
//             return null;
//         }
    }

    /**
     * Map whose {@code entrySet()} throws {@link IllegalStateException}.
     */
    static class BadEntrySetMap<K, V> extends AbstractMap<K, V> {

        @Override
        public Set<Map.Entry<K, V>> entrySet() {
            throw new IllegalStateException("entrySet is broken");
        }
    }

    /**
     * Map whose {@code entrySet()} returns a set containing a faulty {@link Map.Entry}.
     */
    static class BadEntryEqualsMap<K, V> extends AbstractMap<K, V> {

        private final Set<Map.Entry<K, V>> entries = new HashSet<>();

        BadEntryEqualsMap() {
            entries.add(new BadEntry<>());
        }

        @Override
        public Set<Map.Entry<K, V>> entrySet() {
            return entries;
        }

        /**
         * Entry implementation whose {@code equals} always throws.
         */
        static class BadEntry<K, V> implements Map.Entry<K, V> {

            @Override
            public K getKey() {
                return null;
            }

            @Override
            public V getValue() {
                return null;
            }

            @Override
            public V setValue(V value) {
                return null;
            }

            @Override
            public boolean equals(Object o) {
                throw new RuntimeException("Entry.equals is broken");
            }

            @Override
            public int hashCode() {
                return 0;
            }
        }
    }

    /**
     * Entry implementation whose {@code equals} always throws.
     */
    static class BadEntry<K, V> implements Map.Entry<K, V> {

        @Override
        public K getKey() {
            return null;
        }

        @Override
        public V getValue() {
            return null;
        }

        @Override
        public V setValue(V value) {
            return null;
        }

        @Override
        public boolean equals(Object o) {
            throw new RuntimeException("Entry.equals is broken");
        }

        @Override
        public int hashCode() {
            return 0;
        }
    }

    /**
     * Entry implementation whose {@code equals} always throws.
     */
//     static class BadEntry<K, V> implements Map.Entry<K, V> {

        @Override
        public K getKey() {
            return null;
        }

        @Override
        public V getValue() {
            return null;
        }

        @Override
        public V setValue(V value) {
            return null;
        }

        @Override
        public boolean equals(Object o) {
            throw new RuntimeException("Entry.equals is broken");
        }

        @Override
        public int hashCode() {
            return 0;
        }
    }

    /**
     * Entry implementation whose {@code equals} always throws.
     */
    @BeforeEach
    void setupBeforeEach() {
//         cache = new ThreadedLRUCacheStrategy<>(CAPACITY, CLEANUP_DELAY_MILLIS);
        // Populate the cache with a few entries that will be used in most tests.
        cache.put("one", 1);
        cache.put("two", 2);
        cache.put("three", 3);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the cache is cleared so that each test starts with a clean state.
        cache.clear();
    }

    /**
     * Populate a {@link ThreadedLRUCacheStrategy} with the supplied map data.
     */
//     private <K, V> ThreadedLRUCacheStrategy<K, V> populateCache(ThreadedLRUCacheStrategy<K, V> c, Map<K, V> data) {
//         c.putAll(data);
//         return c;
//     }

    /**
     * Populate a generic {@link Map} with the supplied map data.
     */
    private <K, V> Map<K, V> populateMap(Map<K, V> m, Map<K, V> data) {
        m.putAll(data);
        return m;
    }

    /**
     * Helper that clears the cache and then checks equality with another cache.
     * This isolates the empty‑cache scenario without exposing internal state.
     */
//     private boolean clearAndCheckEmptyEquals(ThreadedLRUCacheStrategy<String, Integer> other) {
//         this.cache.clear();
//         other.clear();
//         return this.cache.equals(other);
//     }

    @Test
    void equals_sameInstance_returnsTrue() {
        assertTrue(cache.equals(cache), "A cache should be equal to itself");
    }

    @Test
    void equals_null_returnsFalse() {
        assertFalse(cache.equals(null), "A cache should not be equal to null");
    }

    @Test
    void equals_nonMapObject_returnsFalse() {
        String notAMap = "I am not a map";
        assertFalse(cache.equals(notAMap), "A cache should not be equal to an object that is not a Map");
    }

    @Test
    void equals_otherMapWithSameEntries_returnsTrue() {
        Map<String, Integer> other = new HashMap<>();
        other.put("one", 1);
        other.put("two", 2);
        other.put("three", 3);
        assertTrue(cache.equals(other), "A cache should be equal to another Map with the same entries");
        // Symmetry check
        assertTrue(other.equals(cache), "Equality should be symmetric");
    }

    @Test
    void equals_otherMapWithDifferentEntries_returnsFalse() {
        Map<String, Integer> other = new HashMap<>();
        other.put("one", 1);
        other.put("two", 2);
        // different key/value
        other.put("four", 4);
        assertFalse(cache.equals(other), "A cache should not be equal to a Map with different entries");
    }

//     @Test
//     void equals_anotherThreadedLRUCacheStrategyWithSameEntries_returnsTrue() {
//         ThreadedLRUCacheStrategy<String, Integer> otherCache = new ThreadedLRUCacheStrategy<>(CAPACITY, CLEANUP_DELAY_MILLIS);
//         otherCache.put("one", 1);
//         otherCache.put("two", 2);
//         otherCache.put("three", 3);
//         assertTrue(cache.equals(otherCache), "Two ThreadedLRUCacheStrategy instances with the same entries should be equal");
//         // Symmetry check
//         assertTrue(otherCache.equals(cache), "Equality should be symmetric for two cache instances");
//         otherCache.clear();
//     }

//     @Test
//     void equals_anotherThreadedLRUCacheStrategyWithDifferentEntries_returnsFalse() {
//         ThreadedLRUCacheStrategy<String, Integer> otherCache = new ThreadedLRUCacheStrategy<>(CAPACITY, CLEANUP_DELAY_MILLIS);
//         otherCache.put("one", 1);
//         otherCache.put("two", 2);
//         // Missing "three" entry
//         assertFalse(cache.equals(otherCache), "Caches with different entry sets should not be equal");
//         otherCache.clear();
//     }

//     @Test
//     void equals_differentCapacitySameEntries_returnsTrue() {
//         // Capacity is not part of the equality contract; only entrySet matters.
//         ThreadedLRUCacheStrategy<String, Integer> largerCache = new ThreadedLRUCacheStrategy<>(CAPACITY * 2, CLEANUP_DELAY_MILLIS);
//         largerCache.put("one", 1);
//         largerCache.put("two", 2);
//         largerCache.put("three", 3);
//         assertTrue(cache.equals(largerCache), "Equality should depend only on entries, not on capacity");
//         largerCache.clear();
//     }

    // second value will be parsed as a string, we convert later
    @ParameterizedTest(name = "equals_nonMapArgument_{0}")
    @ValueSource(strings = { "some string", "12345" })
    void equals_nonMapArgument(String value) {
        Object argument = (value.matches("-?\\d+")) ? Integer.valueOf(value) : value;
        assertFalse(cache.equals(argument), "A cache should not be equal to a non‑Map argument: " + argument);
    }

//     @Test
//     void equals_emptyThreadedCacheWithEmptyThreadedCache_returnsTrue() {
//         ThreadedLRUCacheStrategy<String, Integer> emptyCache = new ThreadedLRUCacheStrategy<>(CAPACITY, CLEANUP_DELAY_MILLIS);
//         assertTrue(clearAndCheckEmptyEquals(emptyCache), "Two empty caches should be equal");
//     }

//     @Test
//     void equals_emptyThreadedCacheWithEmptyHashMap_returnsTrue() {
//         ThreadedLRUCacheStrategy<String, Integer> emptyCache = new ThreadedLRUCacheStrategy<>(CAPACITY, CLEANUP_DELAY_MILLIS);
//         Map<String, Integer> emptyMap = new HashMap<>();
//         assertTrue(emptyCache.equals(emptyMap), "Empty cache should be equal to an empty HashMap");
//     }

//     @Test
//     void equals_nonEmptyCachesSameContent_returnsTrue() {
//         ThreadedLRUCacheStrategy<String, Integer> other = new ThreadedLRUCacheStrategy<>(CAPACITY, CLEANUP_DELAY_MILLIS);
//         populateCache(other, Map.of("a", 1, "b", 2));
//         ThreadedLRUCacheStrategy<String, Integer> subject = new ThreadedLRUCacheStrategy<>(CAPACITY, CLEANUP_DELAY_MILLIS);
//         populateCache(subject, Map.of("a", 1, "b", 2));
//         assertTrue(subject.equals(other), "Two caches with identical entries should be equal");
//     }

//     @Test
//     void equals_nonEmptyCacheAndHashMapSameContent_returnsTrue() {
//         Map<String, String> other = new HashMap<>();
//         populateMap(other, Map.of("x", "X", "y", "Y"));
//         ThreadedLRUCacheStrategy<String, String> subject = new ThreadedLRUCacheStrategy<>(CAPACITY, CLEANUP_DELAY_MILLIS);
//         populateCache(subject, Map.of("x", "X", "y", "Y"));
//         assertTrue(subject.equals(other), "Cache should be equal to a HashMap with the same entries");
//     }

//     @Test
//     void equals_otherMapWithCompletelyDifferentEntries_returnsFalse() {
//         Map<String, String> other = new HashMap<>();
//         populateMap(other, Map.of("k1", "v1", "k2", "v2"));
//         ThreadedLRUCacheStrategy<String, String> subject = new ThreadedLRUCacheStrategy<>(CAPACITY, CLEANUP_DELAY_MILLIS);
//         populateCache(subject, Map.of("a", "A", "b", "B"));
//         assertFalse(subject.equals(other), "Different entry sets should result in inequality");
//     }

//     @Test
//     void equals_otherMapWithSubsetEntries_returnsFalse() {
//         Map<String, String> other = new HashMap<>();
//         populateMap(other, Map.of("onlyKey", "onlyValue"));
//         ThreadedLRUCacheStrategy<String, String> subject = new ThreadedLRUCacheStrategy<>(CAPACITY, CLEANUP_DELAY_MILLIS);
//         populateCache(subject, Map.of("onlyKey", "onlyValue", "extra", "extraValue"));
//         assertFalse(subject.equals(other), "Subset entry set should not be equal");
//     }

//     @Test
//     void equals_cachesWithNullKeyAndNullValue_returnsTrue() {
//         ThreadedLRUCacheStrategy<Object, Object> cacheWithNulls = new ThreadedLRUCacheStrategy<>(CAPACITY, CLEANUP_DELAY_MILLIS);
//         cacheWithNulls.put(null, "nullKey");
//         cacheWithNulls.put("nullValue", null);
//         ThreadedLRUCacheStrategy<Object, Object> other = new ThreadedLRUCacheStrategy<>(CAPACITY, CLEANUP_DELAY_MILLIS);
//         other.put(null, "nullKey");
//         other.put("nullValue", null);
//         assertTrue(cacheWithNulls.equals(other), "Caches containing null key/value should be equal");
//     }

//     @Test
//     void equals_cacheWithNullsAndPlainHashMapWithNulls_returnsTrue() {
//         ThreadedLRUCacheStrategy<Object, Object> cacheWithNulls = new ThreadedLRUCacheStrategy<>(CAPACITY, CLEANUP_DELAY_MILLIS);
//         cacheWithNulls.put(null, "nullKey");
//         cacheWithNulls.put("nullValue", null);
//         Map<Object, Object> plainMap = new HashMap<>();
//         plainMap.put(null, "nullKey");
//         plainMap.put("nullValue", null);
//         assertTrue(cacheWithNulls.equals(plainMap), "Cache should equal a HashMap with same null entries");
//     }

//     @Test
//     void equals_subjectEntrySetReturnsNull_throwsNullPointerException() {
//         ThreadedLRUCacheStrategy<String, Integer> brokenCache = new NullEntrySetCache<>(CAPACITY, CLEANUP_DELAY_MILLIS);
//         Map<String, Integer> other = new HashMap<>();
//         assertThrows(NullPointerException.class, () -> brokenCache.equals(other), "When entrySet() returns null, equals should throw NPE");
//     }

//     @Test
//     void equals_otherMapEntrySetThrowsException_propagatesIllegalStateException() {
//         Map<String, Integer> badMap = new BadEntrySetMap<>();
//         ThreadedLRUCacheStrategy<String, Integer> subject = new ThreadedLRUCacheStrategy<>(CAPACITY, CLEANUP_DELAY_MILLIS);
//         assertThrows(IllegalStateException.class, () -> subject.equals(badMap), "Exception from other.map.entrySet() should propagate");
//     }

//     @Test
//     void equals_otherMapEntryEqualsThrowsException_propagatesRuntimeException() {
//         Map<String, Integer> badMap = new BadEntryEqualsMap<>();
//         ThreadedLRUCacheStrategy<String, Integer> subject = new ThreadedLRUCacheStrategy<>(CAPACITY, CLEANUP_DELAY_MILLIS);
//         // Populate subject with a matching entry so that entrySet().equals(...) will attempt to compare entries.
//         subject.put("bad", 0);
//         assertThrows(RuntimeException.class, () -> subject.equals(badMap), "Exception from Map.Entry.equals should propagate");
//     }
}