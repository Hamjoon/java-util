package com.cedarsoftware.util.cache;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import java.util.*;
import java.util.function.Consumer;
import java.util.stream.Stream;
import com.cedarsoftware.util.ConcurrentHashMapNullSafe;

@ExtendWith(MockitoExtension.class)
class LockingLRUCacheStrategy_size_Test {

    /**
     * Cache instance used by all test methods.
     */
    private LockingLRUCacheStrategy<Object, Object> cache;

    /**
     * Capacity used for the cache – the actual value is not important for size tests.
     */
    private static final int CAPACITY = 10;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh cache before each test to guarantee isolation.
        cache = new LockingLRUCacheStrategy<>(CAPACITY);
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the cache to help the GC, though not strictly required.
        if (cache != null) {
            cache.clear();
        }
    }

    /**
     * Supplies the different scenarios required by {@link #size_behaviour_matches_expectations}.
     *
     * Each {@link Arguments} entry contains:
     * <ul>
     *   <li>a textual description (used for the test name)</li>
     *   <li>a {@link Consumer} that mutates the cache to the desired state</li>
     *   <li>the expected size after the mutation</li>
     * </ul>
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> sizeScenarios() {
        return Stream.of(// 1. Newly created cache – size 0
        org.junit.jupiter.params.provider.Arguments.of("Newly created cache reports size 0", (Consumer<LockingLRUCacheStrategy<Object, Object>>) c -> {
        }, 0), // 2. After inserting a single entry – size 1
        org.junit.jupiter.params.provider.Arguments.of("After inserting a single key/value pair via put()", (Consumer<LockingLRUCacheStrategy<Object, Object>>) c -> c.put("k1", "v1"), 1), // 3. After inserting five distinct entries – size 5
        org.junit.jupiter.params.provider.Arguments.of("After inserting five distinct entries", (Consumer<LockingLRUCacheStrategy<Object, Object>>) c -> {
            for (int i = 1; i <= 5; i++) {
                c.put("k" + i, "v" + i);
            }
        }, 5), // 4. Insert four entries then remove one – size 3
        org.junit.jupiter.params.provider.Arguments.of("Insert four entries then remove one", (Consumer<LockingLRUCacheStrategy<Object, Object>>) c -> {
            for (int i = 1; i <= 4; i++) {
                c.put("k" + i, "v" + i);
            }
            c.remove("k2");
        }, 3), // 5. Populate then clear – size 0
        org.junit.jupiter.params.provider.Arguments.of("After populating the cache and then calling clear()", (Consumer<LockingLRUCacheStrategy<Object, Object>>) c -> {
            c.put("a", 1);
            c.put("b", 2);
            c.clear();
        }, 0), // 6. putAll() with four entries – size 4
        org.junit.jupiter.params.provider.Arguments.of("Calling putAll() with a map containing four entries", (Consumer<LockingLRUCacheStrategy<Object, Object>>) c -> {
            Map<String, Integer> src = new HashMap<>();
            src.put("x", 10);
            src.put("y", 20);
            src.put("z", 30);
            src.put("w", 40);
            c.putAll(src);
        }, 4), // 7. Two null puts – size 2
        org.junit.jupiter.params.provider.Arguments.of("When a null key and a null value are both put into the cache", (Consumer<LockingLRUCacheStrategy<Object, Object>>) c -> {
            c.put(null, null);
            c.put("nonNullKey", null);
        }, 2), // 8. Re‑inserting an existing key – size unchanged (1)
        org.junit.jupiter.params.provider.Arguments.of("Putting a value for an existing key replaces the value but does not change size", (Consumer<LockingLRUCacheStrategy<Object, Object>>) c -> {
            c.put("dup", "first");
            c.put("dup", "second");
        }, 1));
    }

    @Test
    void sizeOnNewCache_isZero() {
        assertEquals(0, cache.size(), "A newly created cache should have size 0");
        assertTrue(cache.isEmpty(), "A newly created cache should be empty");
    }

    @Test
    void sizeAfterAddingEntries_reflectsNumberOfElements() {
        cache.put("one", 1);
        assertEquals(1, cache.size(), "Size should be 1 after one put");
        cache.put("two", 2);
        cache.put("three", 3);
        assertEquals(3, cache.size(), "Size should be 3 after three puts");
    }

    @Test
    void sizeAfterReplacingExistingKey_doesNotChange() {
        cache.put("key", "value1");
        assertEquals(1, cache.size(), "Size should be 1 after first put");
        // Re‑insert the same key with a different value – size must stay the same.
        cache.put("key", "value2");
        assertEquals(1, cache.size(), "Size should remain 1 when an existing key is replaced");
    }

    @Test
    void sizeAfterRemovingEntries_updatesCorrectly() {
        cache.put("a", 10);
        cache.put("b", 20);
        cache.put("c", 30);
        assertEquals(3, cache.size(), "Pre‑condition: size should be 3");
        cache.remove("b");
        assertEquals(2, cache.size(), "Size should be 2 after removing one entry");
        cache.remove("non‑existent");
        assertEquals(2, cache.size(), "Removing a non‑existent key must not affect size");
    }

    @Test
    void sizeAfterClear_isZero() {
        cache.put("x", 100);
        cache.put("y", 200);
        assertEquals(2, cache.size(), "Pre‑condition: size should be 2 before clear");
        cache.clear();
        assertEquals(0, cache.size(), "Size must be 0 after clear");
        assertTrue(cache.isEmpty(), "Cache should be empty after clear");
    }

    @Test
    void sizeHandlesNullKeyAndValue() {
        cache.put(null, null);
        assertEquals(1, cache.size(), "Cache should count a null key/value entry");
        cache.put(null, "notNull");
        assertEquals(1, cache.size(), "Replacing the null key should not change size");
        cache.put("notNullKey", null);
        assertEquals(2, cache.size(), "Adding a non‑null key with null value should increase size");
    }

    @Test
    void sizeIsConsistentWithMapInterfaceMethods() {
        // cache implements Map
        Map<Object, Object> mapView = cache;
        mapView.put("k1", "v1");
        mapView.put("k2", "v2");
        assertEquals(2, mapView.size(), "Map view size must match cache size");
        assertEquals(cache.size(), mapView.size(), "Cache size and Map view size must be identical");
    }

    /**
     * Parameterised test that executes a series of actions on the cache and then
     * asserts that {@link LockingLRUCacheStrategy#size()} returns the expected value.
     *
     * <p>The data for this test is supplied by {@link #sizeScenarios()} and mirrors
     * the JSON test cases.</p>
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("sizeScenarios")
    void size_behaviour_matches_expectations(String description, Consumer<LockingLRUCacheStrategy<Object, Object>> setup, int expectedSize) {
        // Arrange – the cache is freshly created in @BeforeEach
        setup.accept(cache);
        // Act
        int actual = cache.size();
        // Assert
        assertEquals(expectedSize, actual, () -> String.format("Scenario \"%s\" expected size %d but got %d", description, expectedSize, actual));
    }

    /**
     * Forces the internal {@code cache} field to {@code null} via reflection and
     * verifies that {@code size()} throws a {@link NullPointerException}.
     */
    @Test
    void size_whenInternalCacheIsNull_throwsNullPointerException() throws Exception {
        // Arrange – set the private field to null
        Field cacheField = LockingLRUCacheStrategy.class.getDeclaredField("cache");
        cacheField.setAccessible(true);
        cacheField.set(cache, null);
        // Act & Assert
        assertThrows(NullPointerException.class, cache::size, "Calling size() when the internal cache field is null should throw NullPointerException");
    }

    /**
     * Replaces the internal {@code cache} with a mock that throws an
     * {@link IllegalStateException} from its {@code size()} method and checks that
     * the exception propagates out of {@code LockingLRUCacheStrategy.size()}.
     */
    @Test
    @SuppressWarnings("unchecked")
    void size_whenInternalCacheThrowsException_propagatesException() throws Exception {
        // Arrange – create a mock that throws IllegalStateException on size()
        ConcurrentHashMapNullSafe<Object, ?> mockCache = (ConcurrentHashMapNullSafe<Object, ?>) Mockito.mock(ConcurrentHashMapNullSafe.class);
        Mockito.when(mockCache.size()).thenThrow(new IllegalStateException("forced failure"));
        // Inject the mock into the cache instance
        Field cacheField = LockingLRUCacheStrategy.class.getDeclaredField("cache");
        cacheField.setAccessible(true);
        cacheField.set(cache, mockCache);
        // Act & Assert
        IllegalStateException ex = assertThrows(IllegalStateException.class, cache::size, "size() should propagate IllegalStateException thrown by the internal map");
        assertEquals("forced failure", ex.getMessage());
    }
}
