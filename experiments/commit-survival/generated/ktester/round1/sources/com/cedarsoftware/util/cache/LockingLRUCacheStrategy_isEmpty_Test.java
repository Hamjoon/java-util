package com.cedarsoftware.util.cache;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.mockito.Mockito.*;

class LockingLRUCacheStrategy_isEmpty_Test {

    /**
     * The cache instance used in each test.
     */
    private LockingLRUCacheStrategy<String, Integer> cache;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh cache before each test to avoid cross‑test interference.
        cache = new LockingLRUCacheStrategy<>(10);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and make sure no lingering state is kept.
        cache = null;
    }

    /**
     * Supplies the arguments for {@link #isEmpty_BehaviourScenarios(String, java.util.function.Consumer, boolean)}.
     */
    private static Stream<Arguments> provideBehaviourScenarios() {
        return Stream.of(// 1. New cache – must be empty
        arguments("Newly created cache should be empty", (java.util.function.Consumer<LockingLRUCacheStrategy<String, Integer>>) c -> {
        }, // no mutation
        true), // 2. After a single put – not empty
        arguments("Cache with a single entry must not be empty", (java.util.function.Consumer<LockingLRUCacheStrategy<String, Integer>>) c -> c.put("k1", 1), false), // 3. Insert then remove – back to empty
        arguments("Insert then remove should return to empty", (java.util.function.Consumer<LockingLRUCacheStrategy<String, Integer>>) c -> {
            c.put("k1", 1);
            c.remove("k1");
        }, true), // 4. After clear – empty again
        arguments("Clear after several inserts must empty the cache", (java.util.function.Consumer<LockingLRUCacheStrategy<String, Integer>>) c -> {
            c.put("a", 10);
            c.put("b", 20);
            c.put("c", 30);
            c.clear();
        }, true), // 5. Multiple distinct entries – not empty
        arguments("Cache with multiple distinct entries must not be empty", (java.util.function.Consumer<LockingLRUCacheStrategy<String, Integer>>) c -> {
            c.put("x", 1);
            c.put("y", 2);
            c.put("z", 3);
        }, false));
    }

    @Test
    void isEmpty_OnNewCache_ReturnsTrue() {
        // Given: a newly created cache (handled in @BeforeEach)
        // When: checking emptiness
        boolean empty = cache.isEmpty();
        // Then: it should be empty
        assertTrue(empty, "A newly created cache must be empty");
        // Also verify size is zero for extra confidence
        assertEquals(0, cache.size(), "Size of a new cache should be 0");
    }

    @Test
    void isEmpty_AfterPut_ReturnsFalse() {
        // Given: a cache with one entry
        cache.put("key1", 100);
        // When: checking emptiness
        boolean empty = cache.isEmpty();
        // Then: it should not be empty
        assertFalse(empty, "Cache should not be empty after a put operation");
        assertEquals(1, cache.size(), "Size should reflect the number of inserted entries");
    }

    @Test
    void isEmpty_AfterClear_ReturnsTrue() {
        // Given: a cache with several entries
        cache.put("k1", 1);
        cache.put("k2", 2);
        cache.put("k3", 3);
        assertFalse(cache.isEmpty(), "Pre‑condition: cache must be non‑empty before clear");
        // When: clearing the cache
        cache.clear();
        // Then: it should be empty again
        assertTrue(cache.isEmpty(), "Cache should be empty after clear");
        assertEquals(0, cache.size(), "Size must be 0 after clear");
    }

    /**
     * Parameterised test that covers the basic behavioural expectations of {@code isEmpty()}.
     *
     * Each {@link Arguments} entry describes:
     * <ul>
     *   <li>a description (used only for readability in the test name)</li>
     *   <li>a {@code Consumer<LockingLRUCacheStrategy<String,Integer>>} that prepares the cache state</li>
     *   <li>the expected boolean result of {@code isEmpty()}</li>
     * </ul>
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideBehaviourScenarios")
    void isEmpty_BehaviourScenarios(String description, java.util.function.Consumer<LockingLRUCacheStrategy<String, Integer>> setup, boolean expected) {
        // Arrange – apply the scenario‑specific setup
        setup.accept(cache);
        // Act
        boolean actual = cache.isEmpty();
        // Assert
        assertEquals(expected, actual, () -> "Scenario '" + description + "' expected isEmpty() to be " + expected);
    }

    @Test
    void isEmpty_ClearOnNewCache_ReturnsTrue() {
        // Given: a freshly created (empty) cache
        assertTrue(cache.isEmpty(), "Pre‑condition: cache must start empty");
        // When: clear() is invoked on an already empty cache
        cache.clear();
        // Then: still empty
        assertTrue(cache.isEmpty(), "Calling clear() on an empty cache must leave it empty");
        assertEquals(0, cache.size(), "Size must remain 0 after clear on empty cache");
    }

    @Test
    void isEmpty_PutAllEmptyMap_ReturnsTrue() {
        // Given: an empty map
        Map<String, Integer> emptyMap = Collections.emptyMap();
        // When: putAll with an empty map
        cache.putAll(emptyMap);
        // Then: cache stays empty
        assertTrue(cache.isEmpty(), "putAll(empty) must not change emptiness");
        assertEquals(0, cache.size(), "Size must stay 0 after putAll with empty map");
    }

    @Test
    void isEmpty_PutAllNonEmptyMap_ReturnsFalse() {
        // Given: a map with several entries
        Map<String, Integer> source = new HashMap<>();
        source.put("a", 1);
        source.put("b", 2);
        source.put("c", 3);
        // When: putAll
        cache.putAll(source);
        // Then: cache is not empty
        assertFalse(cache.isEmpty(), "putAll(non‑empty) must make cache non‑empty");
        assertEquals(source.size(), cache.size(), "Size after putAll should equal number of inserted entries");
    }

    @Test
    void isEmpty_PutNullValue_ReturnsFalse() {
        // When: inserting a key with a null value
        cache.put("nullValueKey", null);
        // Then: entry counts toward size, so cache is not empty
        assertFalse(cache.isEmpty(), "Entry with null value must still count toward size");
        assertEquals(1, cache.size(), "Size should be 1 after inserting a null value");
    }

    @Test
    void isEmpty_PutDuplicateKey_ReplacesValue_StillNotEmpty() {
        // Given: an initial entry
        cache.put("dupKey", 10);
        assertFalse(cache.isEmpty(), "Pre‑condition: cache must be non‑empty after first put");
        // When: putting the same key again with a different value
        cache.put("dupKey", 20);
        // Then: size remains unchanged, cache stays non‑empty
        assertFalse(cache.isEmpty(), "Replacing an existing key must not make cache empty");
        assertEquals(1, cache.size(), "Size must stay 1 after replacing an existing key");
    }

    @Test
    void isEmpty_RemoveAbsentKey_DoesNotAffectEmptiness() {
        // Given: cache with some entries
        cache.put("present1", 1);
        cache.put("present2", 2);
        assertFalse(cache.isEmpty(), "Pre‑condition: cache must be non‑empty before removal");
        // When: attempting to remove a key that does not exist
        cache.remove("absentKey");
        // Then: cache remains non‑empty and size unchanged
        assertFalse(cache.isEmpty(), "Removing a non‑existent key must not change emptiness");
        assertEquals(2, cache.size(), "Size must stay unchanged after removing absent key");
    }

    /**
     * Simulates a corrupted internal state where the backing map is {@code null}.
     * The {@code size()} implementation dereferences this field and therefore throws
     * a {@link NullPointerException}. The test verifies that {@code isEmpty()}
     * does not swallow the exception.
     */
    @Test
    void isEmpty_WhenInternalMapIsNull_ThrowsNullPointerException() throws Exception {
        // Use reflection to locate the first field of type Map (the internal storage)
        Field mapField = null;
        for (Field f : LockingLRUCacheStrategy.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
                mapField = f;
                break;
            }
        }
        assertNotNull(mapField, "Unable to locate internal Map field via reflection");
        // Make it accessible and set to null
        mapField.setAccessible(true);
        mapField.set(cache, null);
        // Expect NPE when invoking isEmpty()
        assertThrows(NullPointerException.class, cache::isEmpty, "isEmpty() should propagate NullPointerException when internal map is null");
    }

    /**
     * Uses a Mockito spy to force {@code size()} to throw {@link IllegalStateException}.
     * Verifies that the exception propagates unchanged.
     */
    @Test
    void isEmpty_WhenSizeThrowsIllegalStateException_Propagates() {
        // Spy the real cache instance
        LockingLRUCacheStrategy<String, Integer> spyCache = spy(cache);
        // Stub size() to throw the exception
        doThrow(new IllegalStateException("Cache is closed")).when(spyCache).size();
        // Verify propagation
        IllegalStateException ex = assertThrows(IllegalStateException.class, spyCache::isEmpty, "isEmpty() must propagate IllegalStateException from size()");
        assertEquals("Cache is closed", ex.getMessage());
    }

    /**
     * Uses a Mockito spy to force {@code size()} to throw {@link UnsupportedOperationException}.
     * Verifies that the exception propagates unchanged.
     */
    @Test
    void isEmpty_WhenSizeThrowsUnsupportedOperationException_Propagates() {
        // Spy the real cache instance
        LockingLRUCacheStrategy<String, Integer> spyCache = spy(cache);
        // Stub size() to throw the exception
        doThrow(new UnsupportedOperationException("size() not supported")).when(spyCache).size();
        // Verify propagation
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, spyCache::isEmpty, "isEmpty() must propagate UnsupportedOperationException from size()");
        assertEquals("size() not supported", ex.getMessage());
    }
}
