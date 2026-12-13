package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@ExtendWith(MockitoExtension.class)
class TTLCache_putAll_Test {

    private TTLCache<Integer, String> ttlCache;

    @BeforeEach
    void setupBeforeEach() {
        // Use a long TTL so entries do not expire during most tests
        ttlCache = new TTLCache<>(10_000L, -1);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the cache is cleared between tests
        if (ttlCache != null) {
            ttlCache.clear();
        }
    }

    @AfterAll
    static void teardownAfterAll() {
        // Shut down the shared background purge thread
        TTLCache.shutdown();
    }

    @Test
    void testPutAllAddsAllEntries() {
        Map<Integer, String> source = new LinkedHashMap<>();
        source.put(1, "A");
        source.put(2, "B");
        source.put(3, "C");
        ttlCache.putAll(source);
        assertEquals(3, ttlCache.size(), "All entries should be added");
        assertEquals("A", ttlCache.get(1));
        assertEquals("B", ttlCache.get(2));
        assertEquals("C", ttlCache.get(3));
    }

//     @Test
//     void testPutAllOverridesExistingEntries() {
//         ttlCache.put("1", "Old");
//         ttlCache.put("2", "Old2");
//         Map<String, String> source = Map.of("1", "New", "3", "C");
//         ttlCache.putAll(source);
//         // key 1 should be overwritten, key 2 stays unchanged, key 3 is added
//         assertEquals(3, ttlCache.size());
//         assertEquals("New", ttlCache.get("1"), "Existing key should be overwritten");
//         assertEquals("Old2", ttlCache.get("2"), "Unmentioned key should remain unchanged");
//         assertEquals("C", ttlCache.get("3"), "New key should be added");
//     }

//     @Test
//     void testPutAllWithEmptyMapDoesNotChangeCache() {
//         ttlCache.put("1", "A");
//         ttlCache.putAll(Collections.emptyMap());
//         assertEquals(1, ttlCache.size());
//         assertEquals("A", ttlCache.get("1"));
//     }

    @Test
    void testPutAllEntriesExpireAccordingToTTL() throws InterruptedException {
        // Create a cache with a short TTL and a fast cleanup interval
        TTLCache<Integer, String> shortLivedCache = new TTLCache<>(200L, -1, 50L);
        try {
            Map<Integer, String> source = Map.of(1, "A", 2, "B");
            shortLivedCache.putAll(source);
            assertEquals(2, shortLivedCache.size(), "Entries should be present immediately after putAll");
            // Wait longer than the TTL so the background task can purge them
            Thread.sleep(300L);
            assertEquals(0, shortLivedCache.size(), "All entries should have expired");
            assertFalse(shortLivedCache.containsKey(1));
            assertFalse(shortLivedCache.containsKey(2));
        } finally {
            // Ensure the cache is cleared; the static shutdown will stop the background thread later
            shortLivedCache.clear();
        }
    }

//     @Test
//     @DisplayName("putAll - normal operation")
//     void putAllNormalOperation() {
//         Map<String, Integer> source = Map.of("a", 1, "b", 2);
//         ttlCache.putAll(source);
//         assertEquals(2, ttlCache.size(), "Cache should contain two entries");
//         assertEquals(1, ttlCache.get("a"));
//         assertEquals(2, ttlCache.get("b"));
//     }

    @Test
    @DisplayName("putAll - empty map")
    void putAllEmptyMap() {
        ttlCache.putAll(Collections.emptyMap());
        assertEquals(0, ttlCache.size(), "Cache remains empty after putAll with empty map");
    }

//     @Test
//     @DisplayName("putAll - null key")
//     void putAllNullKey() {
//         Map<String, Integer> mapWithNullKey = new HashMap<>() {
// 
//             {
//                 put(null, 1);
//             }
//         };
//         assertThrows(NullPointerException.class, () -> ttlCache.putAll(mapWithNullKey), "Putting a map with a null key must throw NullPointerException");
//     }

//     @Test
//     @DisplayName("putAll - null value")
//     void putAllNullValue() {
//         Map<String, Integer> mapWithNullValue = new HashMap<>() {
// 
//             {
//                 put("x", null);
//             }
//         };
//         assertThrows(NullPointerException.class, () -> ttlCache.putAll(mapWithNullValue), "Putting a map with a null value must throw NullPointerException");
//     }

//     @Test
//     @DisplayName("putAll - overwrite existing keys")
//     void putAllOverwriteExistingKeys() {
//         ttlCache.put("a", 2);
//         ttlCache.put("b", 2);
//         Map<String, Integer> source = Map.of("a", 10, "c", 3);
//         ttlCache.putAll(source);
//         assertEquals(3, ttlCache.size(), "Cache should have three entries after overwrite");
//         assertEquals(10, ttlCache.get("a"));
//         assertEquals(2, ttlCache.get("b"));
//         assertEquals(3, ttlCache.get("c"));
//     }

//     @Test
//     @DisplayName("putAll - self map (no-op)")
//     void putAllSelfMap() {
//         ttlCache.put("x", 1);
//         ttlCache.put("y", 2);
//         int originalSize = ttlCache.size();
//         // putAll with the cache itself – should be a no‑op
//         ttlCache.putAll(ttlCache);
//         assertEquals(originalSize, ttlCache.size(), "Size must remain unchanged after self putAll");
//         assertEquals(1, ttlCache.get("x"));
//         assertEquals(2, ttlCache.get("y"));
//     }

//     @Test
//     @DisplayName("putAll - large map (boundary)")
//     void putAllLargeMap() {
//         Map<String, Integer> largeMap = IntStream.range(0, 1000).boxed().collect(Collectors.toMap(i -> "k" + i, i -> i));
//         ttlCache.putAll(largeMap);
//         assertEquals(1000, ttlCache.size(), "Cache should contain 1000 entries after large putAll");
//         // Spot‑check a few entries
//         assertEquals(0, ttlCache.get("k0"));
//         assertEquals(500, ttlCache.get("k500"));
//         assertEquals(999, ttlCache.get("k999"));
//     }

    @Test
    @DisplayName("putAll - null map")
    void putAllNullMap() {
        assertThrows(NullPointerException.class, () -> ttlCache.putAll(null), "Calling putAll with a null argument must throw NullPointerException");
    }

//     @Test
//     @DisplayName("putAll - map iteration exception")
//     void putAllMapIterationException() {
//         Map<String, Integer> badMap = new AbstractMap<>() {
// 
//             @Override
//             public Set<Entry<String, Integer>> entrySet() {
//                 throw new RuntimeException("iteration failure");
//             }
//         };
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> ttlCache.putAll(badMap));
//         assertEquals("iteration failure", ex.getMessage());
//     }

//     @Test
//     @DisplayName("putAll - map with null entry")
//     void putAllMapWithNullEntry() {
//         Map<String, Integer> mapWithNullEntry = new AbstractMap<>() {
// 
//             @Override
//             public Set<Entry<String, Integer>> entrySet() {
//                 Set<Entry<String, Integer>> set = new HashSet<>();
//                 // deliberately add a null entry
//                 set.add(null);
//                 return set;
//             }
//         };
//         assertThrows(NullPointerException.class, () -> ttlCache.putAll(mapWithNullEntry), "Null entry in map's entrySet should cause NullPointerException");
//     }

//     @Test
//     @DisplayName("putAll - after cache shutdown")
//     void putAllAfterShutdown() {
//         // Shut down the static background thread which also disables modifications
//         TTLCache.shutdown();
//         Map<String, Integer> source = Map.of("x", 1, "y", 2);
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> ttlCache.putAll(source), "After shutdown, putAll must throw IllegalStateException");
//         // The exact message is not defined; we only verify the exception type.
//     }
}