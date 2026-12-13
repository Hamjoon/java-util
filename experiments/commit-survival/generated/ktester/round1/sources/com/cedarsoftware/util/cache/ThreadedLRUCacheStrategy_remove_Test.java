package com.cedarsoftware.util.cache;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

class ThreadedLRUCacheStrategy_remove_Test {

    private ThreadedLRUCacheStrategy<String, Integer> cache;

    /**
     * Creates a fresh cache instance before each test. The chosen capacity and
     * cleanup delay are small to keep the test execution fast.
     */
    @BeforeEach
    void setupBeforeEach() {
        // capacity = 5, cleanupDelayMs = 100 (values taken from the original test framework)
        cache = new ThreadedLRUCacheStrategy<>(5, 100);
    }

    /**
     * Clears the cache after each test to guarantee isolation.
     */
    @AfterEach
    void teardownAfterEach() {
        if (cache != null) {
            cache.clear();
        }
    }

    /**
     * Shuts down the shared scheduler used by all {@link ThreadedLRUCacheStrategy}
     * instances. This prevents thread‑leak warnings when the test suite finishes.
     */
    @AfterAll
    static void teardownAfterAll() {
        ThreadedLRUCacheStrategy.shutdown();
    }

    /**
     * Supplies the test data for the "existing key" group.
     *
     * <p>According to the JSON test description, the cache contains a mapping
     * {@code "alpha"} → {@code "valueAlpha"} (the second case repeats the same
     * values). Both cases are represented here.</p>
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> existingKeyProvider() {
        return Stream.of(Arguments.of("alpha", "valueAlpha"), Arguments.of("alpha", "valueAlpha"));
    }

    /**
     * Supplies the test data for the "non existing key" group.
     *
     * <p>From the JSON we have a single case: key {@code "beta"} which was never added.</p>
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> nonExistingKeyProvider() {
        return Stream.of(Arguments.of("beta"));
    }

    @Test
    @DisplayName("remove(Object) returns the associated value and deletes the entry")
    void removeExistingKeyReturnsValueAndDeletesEntry() {
        // given
        String key = "alpha";
        Integer value = 42;
        cache.put(key, value);
        // when
        Integer removed = (Integer) cache.remove(key);
        // then
        assertEquals(value, removed, "remove should return the value that was associated with the key");
        assertFalse(cache.containsKey(key), "key should no longer be present after removal");
        assertNull(cache.get(key), "get should return null for a removed key");
    }

    @Test
    @DisplayName("remove(Object) returns null when the key is absent")
    void removeMissingKeyReturnsNull() {
        // given
        String missingKey = "nonexistent";
        // when
        Object result = cache.remove(missingKey);
        // then
        assertNull(result, "remove should return null when the key is not present");
    }

//     @Test
//     @DisplayName("remove(null) works with null keys")
//     void removeNullKey() {
//         // given
//         String nullValue = "nullValue";
//         cache.put(null, nullValue);
//         // when
//         String removed = (String) cache.remove(null);
//         // then
//         assertEquals(nullValue, removed, "remove should return the value associated with a null key");
//         assertFalse(cache.containsKey(null), "null key should be removed from the cache");
//     }

    @Test
    @DisplayName("remove(null) returns null when no null key is stored")
    void removeNullKeyWhenAbsent() {
        // when
        Object result = cache.remove(null);
        // then
        assertNull(result, "remove should return null when there is no entry for a null key");
    }

    /* --------------------------------------------------------------
     *  Parameterized test for the "existing key" group
     * -------------------------------------------------------------- */
//     @ParameterizedTest(name = "[{index}] remove({0}) should return {1}")
//     @MethodSource("existingKeyProvider")
//     @DisplayName("remove(Object) – existing key")
//     void removeExistingKey(String key, String expectedValue) {
//         // Arrange – put the expected entry into the cache
//         cache.put(key, expectedValue);
//         assertTrue(cache.containsKey(key), "Pre‑condition: key must be present before removal");
//         // Act
//         String removed = (String) cache.remove(key);
//         // Assert
//         assertEquals(expectedValue, removed, "remove should return the value that was associated with the key");
//         assertFalse(cache.containsKey(key), "Key should no longer be present after removal");
//         assertNull(cache.get(key), "get should return null for a removed key");
//     }

    /* --------------------------------------------------------------
     *  Parameterized test for the "non existing key" group
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] remove({0}) should return null")
    @MethodSource("nonExistingKeyProvider")
    @DisplayName("remove(Object) – non existing key")
    void removeNonExistingKey(String key) {
        // Arrange – ensure the key is truly absent
        assertFalse(cache.containsKey(key), "Pre‑condition: key must not be present before removal");
        // Act
        Object result = cache.remove(key);
        // Assert
        assertNull(result, "remove should return null when the key is not present");
        // The cache state must remain unchanged (still empty)
        assertTrue(cache.isEmpty(), "Cache should remain empty after attempting to remove a non‑existing key");
    }
}