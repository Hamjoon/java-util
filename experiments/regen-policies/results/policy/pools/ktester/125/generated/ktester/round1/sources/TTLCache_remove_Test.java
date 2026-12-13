package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class TTLCache_remove_Test {

    private TTLCache<Integer, String> ttlCache;

    /**
     * Create a fresh cache instance before each test. A long TTL is used so that
     * entries do not expire during the test execution.
     */
    @BeforeEach
    void setupBeforeEach() {
        // TTL = 10 seconds, maxSize = -1 (no LRU limit)
        ttlCache = new TTLCache<>(10_000L, -1);
    }

    /**
     * Clear the cache after each test to avoid cross‑test contamination.
     */
    @AfterEach
    void teardownAfterEach() {
        if (ttlCache != null) {
            ttlCache.clear();
        }
    }

    /**
     * Shut down the background purge thread after all tests have run.
     */
    @AfterAll
    static void teardownAfterAll() {
        TTLCache.shutdown();
    }

    private static Stream<Arguments> existingKeyProvider() {
        // JSON case: key "alpha" -> value "A", expected "A"
        return Stream.of(Arguments.of("alpha", "A", "A"));
    }

    private static Stream<Arguments> nonExistingKeyProvider() {
        // JSON case: missing key "beta", existing entry "gamma" -> "G"
        return Stream.of(Arguments.of("beta", "gamma", "G"));
    }

//     @Test
//     void removeExistingKey_returnsValueAndRemovesEntry() {
//         // given
//         ttlCache.put("one", "One");
//         ttlCache.put("two", "Two");
//         assertEquals(2, ttlCache.size(), "Precondition: cache should contain two entries");
//         // when
//         String removed = ttlCache.remove("one");
//         // then
//         assertEquals("One", removed, "remove should return the value associated with the key");
//         assertEquals(1, ttlCache.size(), "Cache size should decrease after removal");
//         assertFalse(ttlCache.containsKey("one"), "Removed key should no longer be present");
//         assertTrue(ttlCache.containsKey("two"), "Other entries must remain untouched");
//         assertNull(ttlCache.get("one"), "get after removal should return null");
//     }

//     @Test
//     void removeNonExistingKey_returnsNullAndLeavesCacheUnchanged() {
//         // given
//         ttlCache.put("ten", "Ten");
//         ttlCache.put("twenty", "Twenty");
//         assertEquals(2, ttlCache.size(), "Precondition: cache should contain two entries");
//         // when
//         // key never added
//         String removed = ttlCache.remove("ninety‑nine");
//         // then
//         assertNull(removed, "remove should return null for a missing key");
//         assertEquals(2, ttlCache.size(), "Cache size must stay the same");
//         assertTrue(ttlCache.containsKey("ten"));
//         assertTrue(ttlCache.containsKey("twenty"));
//     }

    @Test
    void removeNullKey_behavesAccordingToMapContract() {
        // given
        ttlCache.put(null, "nullKey");
        assertTrue(ttlCache.containsKey(null));
        // when
        String removed = ttlCache.remove(null);
        // then
        assertEquals("nullKey", removed, "remove should return the value for a null key");
        assertFalse(ttlCache.containsKey(null), "Null key should be removed");
        assertEquals(0, ttlCache.size(), "Cache should be empty after removing the only entry");
    }

    /**
     * Parameterized test for the "remove existing key" group.
     *
     * <p>Each argument set contains:
     * <ul>
     *   <li>key to insert and later remove</li>
     *   <li>value associated with the key</li>
     *   <li>expected value returned by {@code remove}</li>
     * </ul>
     */
//     @ParameterizedTest(name = "[{index}] remove existing key \"{0}\"")
//     @MethodSource("existingKeyProvider")
//     void removeExistingKey_dataDriven(String key, String value, String expected) {
//         // given
//         ttlCache.put(key, value);
//         assertEquals(1, ttlCache.size(), "Precondition: cache should contain exactly one entry");
//         // when
//         String removed = ttlCache.remove(key);
//         // then
//         assertEquals(expected, removed, "remove should return the stored value");
//         assertEquals(0, ttlCache.size(), "Cache should be empty after removal");
//         assertFalse(ttlCache.containsKey(key), "Key must no longer be present");
//     }

    /**
     * Parameterized test for the "remove non‑existing key" group.
     *
     * <p>The cache is populated with a distinct entry to verify that the
     * removal of a missing key does not affect existing data.
     */
//     @ParameterizedTest(name = "[{index}] remove non‑existing key \"{0}\"")
//     @MethodSource("nonExistingKeyProvider")
//     void removeNonExistingKey_dataDriven(String missingKey, String existingKey, String existingValue) {
//         // given
//         ttlCache.put(existingKey, existingValue);
//         assertEquals(1, ttlCache.size(), "Precondition: cache should contain exactly one entry");
//         // when
//         String removed = ttlCache.remove(missingKey);
//         // then
//         assertNull(removed, "remove should return null for a missing key");
//         assertEquals(1, ttlCache.size(), "Cache size must stay unchanged");
//         assertTrue(ttlCache.containsKey(existingKey), "Existing entry must remain untouched");
//         assertEquals(existingValue, ttlCache.get(existingKey), "Existing value must be unchanged");
//     }
}