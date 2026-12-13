package com.cedarsoftware.util.cache;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ThreadedLRUCacheStrategy_isEmpty_Test {

    /**
     * The cache instance used in the tests.
     */
    private ThreadedLRUCacheStrategy<String, String> cacheStrategy;

    /**
     * Runs before each test method. Creates a fresh cache with a reasonable
     * capacity and cleanup delay. The constructor validates its arguments,
     * so we use values that satisfy the constraints.
     */
    @BeforeEach
    void setupBeforeEach() {
        // capacity >= 1, cleanupDelayMillis >= 10
        cacheStrategy = new ThreadedLRUCacheStrategy<>(10, 50);
    }

    /**
     * Runs after each test method. Clears the cache to ensure no state leaks
     * between tests.
     */
    @AfterEach
    void teardownAfterEach() {
        if (cacheStrategy != null) {
            cacheStrategy.clear();
        }
    }

    /**
     * Runs once after all tests. Shuts down the shared scheduler used by the
     * ThreadedLRUCacheStrategy implementation.
     */
    @AfterAll
    static void teardownAfterAll() {
        ThreadedLRUCacheStrategy.shutdown();
    }

    /**
     * Supplies arguments for {@link #testIsEmptyBasicBehavior}.
     */
//     private static Stream<Arguments> basicBehaviorProvider() {
//         return Stream.of(Arguments.of(BasicScenario.NEW_CACHE, true, "A newly created ThreadedLRUCacheStrategy should report empty when no entries have been added."), Arguments.of(BasicScenario.AFTER_PUT, false, "After inserting a single key‑value pair via put(...), isEmpty() must return false because the underlying cache now contains an element."), Arguments.of(BasicScenario.AFTER_REMOVE, true, "When the only entry is removed via remove(...), the cache becomes empty again and isEmpty() should return true."));
//     }

    /**
     * Verify that a newly created cache reports being empty.
     */
    @Test
    void testIsEmptyOnNewCache() {
        assertTrue(cacheStrategy.isEmpty(), "A new cache should be empty");
    }

    /**
     * Verify that after inserting an entry the cache is no longer empty.
     */
    @Test
    void testIsEmptyAfterPut() {
        cacheStrategy.put("key1", "value1");
        assertFalse(cacheStrategy.isEmpty(), "Cache should not be empty after a put");
    }

    /**
     * Verify that clearing the cache restores the empty state.
     */
    @Test
    void testIsEmptyAfterClear() {
        cacheStrategy.put("key2", "value2");
        cacheStrategy.clear();
        assertTrue(cacheStrategy.isEmpty(), "Cache should be empty after clear()");
    }

    /**
     * Parameterized test covering the three basic scenarios:
     * <ul>
     *   <li>Newly created cache (should be empty)</li>
     *   <li>Cache after a single {@code put}</li>
     *   <li>Cache after removing the only entry</li>
     * </ul>
     *
     * @param scenario    the scenario to execute
     * @param expected    the expected result of {@code isEmpty()}
     * @param description textual description used in the assertion message
     */
//     @ParameterizedTest(name = "{2}")
//     @MethodSource("basicBehaviorProvider")
//     void testIsEmptyBasicBehavior(BasicScenario scenario, boolean expected, String description) {
//         // Arrange – perform actions required for the specific scenario
//         switch(scenario) {
//             case NEW_CACHE:
//                 // nothing to do; cache is freshly created
//                 break;
//             case AFTER_PUT:
//                 cacheStrategy.put("key1", "value1");
//                 break;
//             case AFTER_REMOVE:
//                 cacheStrategy.put("keyX", "valueX");
//                 cacheStrategy.remove("keyX");
//                 break;
//         }
//         // Act
//         boolean actual = cacheStrategy.isEmpty();
//         // Assert
//         assertEquals(expected, actual, description);
//     }

    /**
     * Verify that putAll with several entries makes the cache non‑empty.
     */
    @Test
    void testIsEmptyAfterPutAllMultipleEntries() {
        Map<String, String> source = new HashMap<>();
        source.put("a", "1");
        source.put("b", "2");
        source.put("c", "3");
        cacheStrategy.putAll(source);
        assertFalse(cacheStrategy.isEmpty(), "Create a new cache, invoke putAll() with a map containing three distinct key‑value pairs, then call isEmpty(). The underlying cache now holds entries, so isEmpty() must return false.");
    }

    /**
     * Verify that clearing a populated cache restores the empty state.
     */
    @Test
    void testIsEmptyAfterClearOnNonEmptyCache() {
        cacheStrategy.put("key", "value");
        cacheStrategy.clear();
        assertTrue(cacheStrategy.isEmpty(), "Populate the cache with at least one entry using put(...), call clear() to remove all entries, then verify that isEmpty() returns true.");
    }

    /**
     * Verify that calling clear() on an already empty cache leaves it empty.
     */
    @Test
    void testIsEmptyAfterClearOnAlreadyEmptyCache() {
        // cache is fresh and empty
        cacheStrategy.clear();
        assertTrue(cacheStrategy.isEmpty(), "Create a fresh cache (which is empty), invoke clear() (a no‑op on an empty map), and confirm that isEmpty() still returns true.");
    }

    /**
     * Verify that replacing the value for an existing key does not affect emptiness.
     */
    @Test
    void testIsEmptyAfterReplacingExistingKey() {
        cacheStrategy.put("dupKey", "first");
        // replacement, not a new entry
        cacheStrategy.put("dupKey", "second");
        assertFalse(cacheStrategy.isEmpty(), "Insert a key‑value pair, then put() another value with the same key (which replaces the previous value). The cache still contains one entry, so isEmpty() must return false.");
    }

    /**
     * Verify that removing a key that does not exist leaves the cache non‑empty.
     */
    @Test
    void testIsEmptyAfterRemovingNonExistentKey() {
        cacheStrategy.put("present", "value");
        // no such key
        cacheStrategy.remove("absent");
        assertFalse(cacheStrategy.isEmpty(), "Add a single entry, call remove() with a key that was never added, and verify that the cache still holds the original entry; isEmpty() should therefore return false.");
    }

    /**
     * Verify that removing only one of several entries leaves the cache non‑empty.
     */
    @Test
    void testIsEmptyAfterSequentialPutAndRemoveDifferentKeys() {
        cacheStrategy.put("k1", "v1");
        cacheStrategy.put("k2", "v2");
        // remove one, keep the other
        cacheStrategy.remove("k1");
        assertFalse(cacheStrategy.isEmpty(), "Put two distinct entries, remove only one of them, leaving the other in the cache. isEmpty() must report false because the cache is not empty.");
    }
}