package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class TTLCache_equals_Test {

    private TTLCache<Integer, String> cacheUnderTest;

    private TTLCache<Integer, String> anotherCache;

    /**
     * A {@link Map} implementation whose {@code entrySet()} method throws a
     * {@link RuntimeException}. This allows us to verify that {@code equals}
     * propagates the exception and that the internal lock is released.
     */
    private static class BadMap implements Map<Object, Object> {

        @Override
        public Set<Entry<Object, Object>> entrySet() {
            throw new RuntimeException("boom");
        }

        // The remaining Map methods are irrelevant for this test; they can throw
        // UnsupportedOperationException to keep the implementation minimal.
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
        public Object get(Object key) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Object put(Object key, Object value) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Object remove(Object key) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void putAll(Map<? extends Object, ? extends Object> m) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void clear() {
            throw new UnsupportedOperationException();
        }

        @Override
        public Set<Object> keySet() {
            throw new UnsupportedOperationException();
        }

        @Override
        public Collection<Object> values() {
            throw new UnsupportedOperationException();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use a reasonable TTL so that entries do not expire during the test execution.
        cacheUnderTest = new TTLCache<>(10_000, -1);
        anotherCache = new TTLCache<>(10_000, -1);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear caches to avoid cross‑test contamination.
        if (cacheUnderTest != null) {
            cacheUnderTest.clear();
        }
        if (anotherCache != null) {
            anotherCache.clear();
        }
    }

    @AfterAll
    static void teardownAfterAll() {
        // Shut down the shared background purge thread.
        TTLCache.shutdown();
    }

    /**
     * Provides maps that contain the same entries as the cache for the
     *  “Equal EntrySets” group.
     */
    private static Stream<Map<String, Integer>> equalEntrySetMaps() {
        Map<String, Integer> hashMap = new HashMap<>();
        hashMap.put("a", 1);
        hashMap.put("b", 2);
        Map<String, Integer> linkedHashMap = new LinkedHashMap<>();
        linkedHashMap.put("b", 2);
        // reversed order
        linkedHashMap.put("a", 1);
        return Stream.of(hashMap, linkedHashMap);
    }

    /**
     * Provides maps that differ from the cache for the “Unequal EntrySets” group.
     */
    private static Stream<Map<String, Integer>> unequalEntrySetMaps() {
        Map<String, Integer> diffKey = new HashMap<>();
        diffKey.put("a", 1);
        // key “c” instead of “b”
        diffKey.put("c", 3);
        Map<String, Integer> diffValue = new HashMap<>();
        // different value for key “a”
        diffValue.put("a", 99);
        diffValue.put("b", 2);
        Map<String, Integer> emptyMap = new HashMap<>();
        return Stream.of(diffKey, diffValue, emptyMap);
    }

    /**
     * Empty‑cache vs empty‑map equality.
     */
    private static Stream<Map<Object, Object>> emptyMaps() {
        return Stream.of(new HashMap<>(), new ConcurrentHashMap<>());
    }

    @Test
    void equalsSameInstanceReturnsTrue() {
        assertTrue(cacheUnderTest.equals(cacheUnderTest), "A cache should be equal to itself");
    }

    @Test
    void equalsNullReturnsFalse() {
        assertFalse(cacheUnderTest.equals(null), "A cache should not be equal to null");
    }

    @Test
    void equalsNonMapReturnsFalse() {
        String notAMap = "I am not a map";
        assertFalse(cacheUnderTest.equals(notAMap), "A cache should not be equal to an object that is not a Map");
    }

    @Test
    void equalsDifferentMapWithSameEntriesReturnsTrue() {
        cacheUnderTest.put(1, "A");
        cacheUnderTest.put(2, "B");
        Map<Integer, String> plainMap = new HashMap<>();
        plainMap.put(1, "A");
        plainMap.put(2, "B");
        assertTrue(cacheUnderTest.equals(plainMap), "TTLCache should be equal to any Map with the same entry set");
    }

    @Test
    void equalsDifferentMapWithDifferentEntriesReturnsFalse() {
        cacheUnderTest.put(1, "A");
        cacheUnderTest.put(2, "B");
        Map<Integer, String> plainMap = new HashMap<>();
        plainMap.put(1, "A");
        // different value
        plainMap.put(2, "C");
        assertFalse(cacheUnderTest.equals(plainMap), "TTLCache should not be equal to a Map with a different entry set");
    }

    @Test
    void equalsAnotherTTLCacheWithSameEntriesReturnsTrue() {
        cacheUnderTest.put(10, "X");
        cacheUnderTest.put(20, "Y");
        anotherCache.put(10, "X");
        anotherCache.put(20, "Y");
        assertTrue(cacheUnderTest.equals(anotherCache), "Two TTLCache instances with identical entries should be equal");
    }

    @Test
    void equalsAnotherTTLCacheWithDifferentEntriesReturnsFalse() {
        cacheUnderTest.put(1, "A");
        cacheUnderTest.put(2, "B");
        anotherCache.put(1, "A");
        // different value
        anotherCache.put(2, "C");
        assertFalse(cacheUnderTest.equals(anotherCache), "Two TTLCache instances with different entries should not be equal");
    }

    @Test
    void equalsEmptyCachesBothWays() {
        // Both caches are empty at construction time.
        assertTrue(cacheUnderTest.equals(anotherCache), "Two empty TTLCache instances should be equal");
        assertTrue(anotherCache.equals(cacheUnderTest), "Equality should be symmetric for empty caches");
    }

//     @ParameterizedTest(name = "[{index}] equals map with identical entries should be true")
//     @MethodSource("equalEntrySetMaps")
//     void equalsMapWithIdenticalEntrySetReturnsTrue(Map<String, Integer> other) {
//         // Populate the cache with the same entries.
//         cacheUnderTest.putAll(other);
//         assertTrue(cacheUnderTest.equals(other), "TTLCache should be equal to any Map with the same entry set, regardless of implementation or order");
//     }

//     @ParameterizedTest(name = "[{index}] equals map with different entry set should be false")
//     @MethodSource("unequalEntrySetMaps")
//     void equalsMapWithDifferentEntrySetReturnsFalse(Map<String, Integer> other) {
//         // Cache contains {"a"=1, "b"=2}
//         cacheUnderTest.put("a", 1);
//         cacheUnderTest.put("b", 2);
//         assertFalse(cacheUnderTest.equals(other), "TTLCache should not be equal to a Map with a different entry set");
//     }

    @ParameterizedTest(name = "[{index}] empty cache equals empty {0}")
    @MethodSource("emptyMaps")
    void emptyCacheEqualsEmptyMap(Map<Object, Object> emptyMap) {
        // both are empty
        assertTrue(cacheUnderTest.equals(emptyMap), "An empty TTLCache should be equal to an empty Map implementation");
    }

    /**
     * Null‑key/value scenarios.
     */
    @Test
    void equalsCacheWithNullKeyAndNullValueMatchesMap() {
        cacheUnderTest.put(null, null);
        Map<Object, Object> map = new HashMap<>();
        map.put(null, null);
        assertTrue(cacheUnderTest.equals(map), "TTLCache containing a null key/value should be equal to a Map with the same null entry");
    }

    @Test
    void equalsCacheWithNullKeyAndNullValueDoesNotMatchMapWithNonNullValue() {
        cacheUnderTest.put(null, null);
        Map<Object, Object> map = new HashMap<>();
        map.put(null, 5);
        assertFalse(cacheUnderTest.equals(map), "TTLCache (null→null) should not equal a Map where the same null key maps to a non‑null value");
    }

    /**
     * Different Map implementations (LinkedHashMap, ConcurrentHashMap) with identical entries.
     */
//     @Test
//     void equalsLinkedHashMapWithSameEntries() {
//         cacheUnderTest.put("a", 1);
//         cacheUnderTest.put("b", 2);
//         Map<String, Integer> linked = new LinkedHashMap<>();
//         linked.put("a", 1);
//         linked.put("b", 2);
//         assertTrue(cacheUnderTest.equals(linked), "TTLCache should be equal to a LinkedHashMap with the same entries");
//     }

//     @Test
//     void equalsConcurrentHashMapWithSameEntries() {
//         cacheUnderTest.put("a", 1);
//         cacheUnderTest.put("b", 2);
//         Map<String, Integer> concurrent = new ConcurrentHashMap<>();
//         concurrent.put("a", 1);
//         concurrent.put("b", 2);
//         assertTrue(cacheUnderTest.equals(concurrent), "TTLCache should be equal to a ConcurrentHashMap with the same entries");
//     }

    @Test
    void equalsPropagatesExceptionAndReleasesLock() {
        // Populate the cache so that entrySet() would normally be called.
        cacheUnderTest.put(1, "one");
        cacheUnderTest.put(2, "two");
        Map<Object, Object> badMap = new BadMap();
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> cacheUnderTest.equals(badMap), "equals should propagate the RuntimeException from the other map");
        assertEquals("boom", thrown.getMessage());
        // After the exception the lock must be released; a subsequent call should succeed.
        // If the lock were still held, this call would deadlock and the test would timeout.
        assertDoesNotThrow(() -> cacheUnderTest.size(), "Lock should be released even after an exception, allowing other operations");
    }
}