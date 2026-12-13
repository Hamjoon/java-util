package com.cedarsoftware.util.cache;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

class LockingLRUCacheStrategy_remove_Test {

    private static final int CAPACITY = 5;

    private LockingLRUCacheStrategy<String, Integer> cache;

    @BeforeEach
    void setupBeforeEach() {
        cache = new LockingLRUCacheStrategy<>(CAPACITY);
        // Populate the cache with a few entries for the generic remove tests.
        cache.put("one", 1);
        cache.put("two", 2);
        cache.put("three", 3);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the cache is cleared after each test to avoid cross‑test contamination.
        cache.clear();
    }

    /**
     * Supplies the arguments for {@link #removeExistingKey_returnsValueAndRemovesEntry}.
     *
     * <p>Two cases are covered:
     * <ul>
     *   <li>String key "alpha" → value "value1"</li>
     *   <li>Integer key 42 → value 100</li>
     * </ul>
     * The cache implementation is generic, therefore we use a raw cache for the
     * integer‑key case and cast appropriately.</p>
     */
    private static Stream<Arguments> existingKeyProvider() {
        return Stream.of(Arguments.of("alpha", "value1"), Arguments.of(42, 100));
    }

    private static Stream<Arguments> nonExistingKeyProvider() {
        return Stream.of(Arguments.of("beta"), Arguments.of(99));
    }

    @Test
    void removeNonExistingKey_returnsNullAndLeavesCacheUnchanged() {
        // given
        assertEquals(3, cache.size(), "Pre‑condition: cache should contain three entries");
        assertFalse(cache.containsKey("missing"), "Pre‑condition: key \"missing\" must not be present");
        // when
        Integer removed = cache.remove("missing");
        // then
        assertNull(removed, "remove should return null for a missing key");
        assertEquals(3, cache.size(), "Cache size should remain unchanged when removing a non‑existent key");
        // Verify that existing entries are still accessible
        assertEquals(1, cache.get("one"));
        assertEquals(3, cache.get("three"));
    }

    @Test
    void removeNullKey_throwsNullPointerException() {
        // Arrange
        // ensure no prior state interferes
        cache.clear();
        // Act & Assert
        assertThrows(NullPointerException.class, () -> cache.remove(null), "remove(null) should throw NullPointerException");
    }

    @Test
    void removeAfterClear_returnsNullBecauseCacheIsEmpty() {
        // Arrange: populate then clear the cache
        cache.put("alpha", 10);
        cache.clear();
        // Act
        Integer removed = cache.remove("alpha");
        // Assert
        assertNull(removed, "After clear, remove should return null");
        assertEquals(0, cache.size(), "Cache must be empty after clear");
    }

    @Test
    void removeFromNeverPopulatedCache_returnsNull() {
        // Arrange: start with a fresh cache that has not been populated
        cache.clear();
        // Act
        Integer removed = cache.remove(42);
        // Assert
        assertNull(removed, "Removing from an empty cache should return null");
        assertEquals(0, cache.size(), "Cache size must remain zero");
    }

    @Test
    void removeWithIncompatibleKeyType_returnsNullAndLeavesCacheIntact() {
        // Arrange: use a raw cache to store an Integer key
        LockingLRUCacheStrategy<Integer, String> intKeyCache = new LockingLRUCacheStrategy<>(CAPACITY);
        intKeyCache.put(123, "intValue");
        // Act: try to remove using a String key that looks similar
        String result = intKeyCache.remove("123");
        // Assert
        assertNull(result, "Removing with a key of incompatible type should return null");
        assertEquals(1, intKeyCache.size(), "Cache size must stay unchanged");
        assertTrue(intKeyCache.containsKey(123), "Original Integer key must still be present");
        assertEquals("intValue", intKeyCache.get(123));
    }

    @Test
    void removeExistingKey_returnsValueAndRemovesEntry_original() {
        // given
        assertEquals(3, cache.size(), "Pre‑condition: cache should contain three entries");
        assertTrue(cache.containsKey("two"), "Pre‑condition: key \"two\" must be present");
        // when
        Integer removed = cache.remove("two");
        // then
        assertEquals(2, removed, "remove should return the associated value");
        assertFalse(cache.containsKey("two"), "Key \"two\" should no longer be present after removal");
        assertEquals(2, cache.size(), "Cache size should decrease by one");
        assertNull(cache.get("two"), "Getting the removed key should return null");
    }

    @Test
    void removeNonExistingKey_returnsNullAndLeavesCacheUnchanged_original() {
        // given
        assertEquals(3, cache.size(), "Pre‑condition: cache should contain three entries");
        assertFalse(cache.containsKey("missing"), "Pre‑condition: key \"missing\" must not be present");
        // when
        Integer removed = cache.remove("missing");
        // then
        assertNull(removed, "remove should return null for a missing key");
        assertEquals(3, cache.size(), "Cache size should remain unchanged when removing a non‑existent key");
        // Verify that existing entries are still accessible
        assertEquals(1, cache.get("one"));
        assertEquals(3, cache.get("three"));
    }

    @Test
    void removeNullKey_returnsNullWhenKeyNotPresent() {
        // Arrange
        // ensure no prior state interferes
        cache.clear();
        // Act & Assert
        assertNull(cache.remove(null), "remove(null) should return null when the null key is not present");
    }
}
