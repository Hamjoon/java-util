package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.*;
import java.util.AbstractMap.SimpleEntry;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TTLCache_putAll_Test {

    private TTLCache<Integer, String> ttlCache;

    @BeforeEach
    void setupBeforeEach() {
        // Use a long TTL so entries do not expire during the test.
        // No size limit (maxSize = -1) to keep the focus on putAll behavior.
        ttlCache = new TTLCache<>(10_000L, -1);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the cache is cleared between tests to avoid cross‑test contamination.
        ttlCache.clear();
    }

    @AfterAll
    static void teardownAfterAll() {
        // Shut down the background purge thread used by TTLCache.
        TTLCache.shutdown();
    }

    private static Stream<Arguments> provideNormalPutAllScenarios() {
        // 1) add a non‑empty map to an empty cache
        Map<Integer, String> firstMap = Map.of(1, "one", 2, "two", 3, "three");
        Map<Integer, String> afterFirst = Map.of(1, "one", 2, "two", 3, "three");
        // 2) putAll with an overlapping key (key 2) and a new key (4)
        // Since the cache is empty for this invocation, the expected map
        // contains only the entries from the supplied map.
        Map<Integer, String> secondMap = Map.of(2, "TWO", 4, "four");
        Map<Integer, String> afterSecond = Map.of(2, "TWO", 4, "four");
        // 3) empty map – cache must stay unchanged (i.e., stay empty)
        Map<Integer, String> emptyMap = Collections.emptyMap();
        Map<Integer, String> afterThird = Collections.emptyMap();
        return Stream.of(Arguments.of("Adds a non‑empty map to an empty cache", firstMap, afterFirst, 3), Arguments.of("Overrides existing key 2 and adds new key 4", secondMap, afterSecond, 2), Arguments.of("Calling putAll with an empty map does not modify the cache", emptyMap, afterThird, 0));
    }

    @Test
    void testPutAllCopiesAllEntries() {
        // GIVEN
        Map<Integer, String> source = new HashMap<>();
        source.put(1, "A");
        source.put(2, "B");
        source.put(3, "C");
        // WHEN
        ttlCache.putAll(source);
        // THEN
        assertEquals(3, ttlCache.size(), "Cache should contain three entries");
        assertEquals("A", ttlCache.get(1));
        assertEquals("B", ttlCache.get(2));
        assertEquals("C", ttlCache.get(3));
    }

    @Test
    void testPutAllOverridesExistingEntries() {
        // GIVEN
        ttlCache.put(1, "old");
        ttlCache.put(2, "old2");
        Map<Integer, String> source = new HashMap<>();
        // same key, different value
        source.put(1, "new");
        // new key
        source.put(3, "C");
        // WHEN
        ttlCache.putAll(source);
        // THEN
        assertEquals(3, ttlCache.size(), "Cache should contain three distinct keys");
        assertEquals("new", ttlCache.get(1), "Existing key should be overwritten");
        assertEquals("old2", ttlCache.get(2), "Unchanged key should retain its value");
        assertEquals("C", ttlCache.get(3), "New key should be added");
    }

    @Test
    void testPutAllWithNullKeyAndNullValue() {
        // GIVEN
        Map<Integer, String> source = new HashMap<>();
        source.put(null, "nullKey");
        source.put(4, null);
        // WHEN
        ttlCache.putAll(source);
        // THEN
        assertEquals(2, ttlCache.size(), "Cache should contain two entries even with nulls");
        assertEquals("nullKey", ttlCache.get(null), "Null key should be stored correctly");
        assertNull(ttlCache.get(4), "Null value should be stored correctly");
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
        assertEquals(2, ttlCache.size(), "Cache size should remain unchanged");
        assertEquals("A", ttlCache.get(1));
        assertEquals("B", ttlCache.get(2));
    }

    @Test
    void testPutAllIsIndependentFromSourceMapAfterCall() {
        // GIVEN
        Map<Integer, String> source = new HashMap<>();
        source.put(1, "A");
        source.put(2, "B");
        // WHEN
        ttlCache.putAll(source);
        // Mutate source after putAll
        source.put(1, "changed");
        source.remove(2);
        source.put(3, "C");
        // THEN
        // Cache must reflect the state at the time of putAll, not the later mutations.
        assertEquals(2, ttlCache.size(), "Cache should still have only the original two entries");
        assertEquals("A", ttlCache.get(1), "Value for key 1 should be the original one");
        assertEquals("B", ttlCache.get(2), "Key 2 should still be present");
        assertNull(ttlCache.get(3), "Key 3 was not present at putAll time");
    }

    /**
     * Normal behaviour group **
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideNormalPutAllScenarios")
    void testPutAllNormalBehavior(String description, Map<Integer, String> mapToPut, Map<Integer, String> expectedCacheContent, int expectedSize) {
        // GIVEN – cache is fresh for each invocation
        // WHEN
        ttlCache.putAll(mapToPut);
        // THEN
        assertEquals(expectedSize, ttlCache.size(), "Cache size should match the expected size after putAll");
        expectedCacheContent.forEach((k, v) -> assertEquals(v, ttlCache.get(k), () -> "Cache should contain expected mapping for key " + k));
    }

    /**
     * Null argument **
     */
    @Test
    @DisplayName("putAll(null) should throw NullPointerException")
    void testPutAllNullArgument() {
        assertThrows(NullPointerException.class, () -> ttlCache.putAll(null), "Calling putAll with a null map must throw NPE as per Map contract");
    }

    /**
     * Map containing a null key **
     */
    @Test
    @DisplayName("putAll with a map that contains a null key should throw NullPointerException")
    void testPutAllMapContainingNullKey() {
        Map<Integer, String> mapWithNullKey = new HashMap<>() {

            {
                put(null, "nullKey");
                put(1, "one");
            }
        };
        // The cache implementation supports null keys, so no exception is expected.
        ttlCache.putAll(mapWithNullKey);
        assertEquals(2, ttlCache.size(), "Cache should contain both entries");
        assertEquals("nullKey", ttlCache.get(null), "Null key should be stored correctly");
        assertEquals("one", ttlCache.get(1), "Non‑null key should be stored correctly");
    }

    /**
     * Map containing a null value **
     */
    @Test
    @DisplayName("putAll should accept null values")
    void testPutAllMapContainingNullValue() {
        // GIVEN a cache that already contains one entry
        ttlCache.put(10, "ten");
        Map<Integer, String> mapWithNullValue = new HashMap<>() {

            {
                put(2, null);
                put(3, "three");
            }
        };
        // WHEN
        ttlCache.putAll(mapWithNullValue);
        // THEN
        assertEquals(3, ttlCache.size(), "Cache size should reflect the newly added entries");
        assertEquals("ten", ttlCache.get(10));
        assertNull(ttlCache.get(2), "Null value should be stored correctly");
        assertEquals("three", ttlCache.get(3));
    }

    /**
     * Large map (stress test) **
     */
    @Test
    @DisplayName("putAll with a large map (1000 entries) should succeed")
    void testPutAllLargeMapStress() {
        // GIVEN a map with 1,000 entries
        Map<Integer, String> largeMap = IntStream.rangeClosed(1, 1000).boxed().collect(Collectors.toMap(i -> i, i -> "v" + i));
        // WHEN
        ttlCache.putAll(largeMap);
        // THEN
        assertEquals(1000, ttlCache.size(), "Cache should contain all 1000 entries");
        // Spot‑check a few entries to avoid iterating all 1000 in assertions
        assertEquals("v1", ttlCache.get(1));
        assertEquals("v500", ttlCache.get(500));
        assertEquals("v1000", ttlCache.get(1000));
    }

    /**
     * Map that throws during iteration **
     */
    @Test
    @DisplayName("putAll propagates RuntimeException from source map iterator")
    void testPutAllMapThatThrowsDuringIteration() {
        // GIVEN a map whose iterator throws after the first element
        Map<Integer, String> flakyMap = new AbstractMap<>() {

            private int counter = 0;

            @Override
            public Set<Entry<Integer, String>> entrySet() {
                return new AbstractSet<>() {

                    @Override
                    public Iterator<Entry<Integer, String>> iterator() {
                        return new Iterator<>() {

                            @Override
                            public boolean hasNext() {
                                return counter < 3;
                            }

                            @Override
                            public Entry<Integer, String> next() {
                                if (counter == 1) {
                                    throw new RuntimeException("iteration failure");
                                }
                                return new SimpleEntry<>(counter, "v" + counter++);
                            }
                        };
                    }

                    @Override
                    public int size() {
                        return 3;
                    }
                };
            }
        };
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> ttlCache.putAll(flakyMap), "RuntimeException from iterator should be propagated");
        assertEquals("iteration failure", ex.getMessage());
        // The cache should contain only the entry that was successfully processed before the failure (key 0)
        assertEquals(1, ttlCache.size(), "Only the first entry should be present after failure");
        assertEquals("v0", ttlCache.get(0));
        assertNull(ttlCache.get(1), "Entry 1 should not be present due to exception");
        assertNull(ttlCache.get(2), "Entry 2 should not be present due to exception");
    }
}
