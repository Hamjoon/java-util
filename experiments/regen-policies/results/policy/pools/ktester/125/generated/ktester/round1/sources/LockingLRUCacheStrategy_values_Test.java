package com.cedarsoftware.util.cache;

import org.junit.jupiter.api.*;
import java.util.Collection;
import java.util.List;
import java.util.ArrayList;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;

// No mocks are required but kept for consistency with the template
@ExtendWith(MockitoExtension.class)
class LockingLRUCacheStrategy_values_Test {

    private static final int DEFAULT_CAPACITY = 10;

    private LockingLRUCacheStrategy<String, String> cache;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh cache for each test so that tests are independent.
        cache = new LockingLRUCacheStrategy<>(DEFAULT_CAPACITY);
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the cache – this also releases any internal references.
        if (cache != null) {
            cache.clear();
        }
        cache = null;
    }

    @Test
    @DisplayName("values() on an empty cache returns an empty collection")
    void testValuesEmptyCache() {
        Collection<String> values = cache.values();
        assertNotNull(values, "The collection returned by values() must never be null");
        assertTrue(values.isEmpty(), "An empty cache should produce an empty collection of values");
        assertEquals(0, cache.size(), "Cache size must remain unchanged after calling values()");
    }

    @Test
    @DisplayName("values() returns values in insertion order for a non‑evicted cache")
    void testValuesPreservesInsertionOrder() {
        // Arrange – insert three distinct entries
        cache.put("A", "alpha");
        cache.put("B", "bravo");
        cache.put("C", "charlie");
        // Act
        Collection<String> values = cache.values();
        // Assert – collection size and order
        assertEquals(3, values.size(), "Cache should contain three values");
        List<String> actualOrder = new ArrayList<>(values);
        List<String> expectedOrder = List.of("alpha", "bravo", "charlie");
        assertEquals(expectedOrder, actualOrder, "values() must preserve the LRU order, which for a freshly filled cache equals insertion order");
        // Ensure that calling values() does not modify the cache
        assertEquals(3, cache.size(), "Cache size must remain unchanged after calling values()");
    }

    @Test
    @DisplayName("values() reflects eviction when capacity is exceeded")
    void testValuesAfterEviction() {
        // Use a small capacity to force eviction
        int smallCapacity = 2;
        LockingLRUCacheStrategy<String, String> smallCache = new LockingLRUCacheStrategy<>(smallCapacity);
        try {
            // Insert three entries – the first one should be evicted
            smallCache.put("X", "x-ray");
            smallCache.put("Y", "yankee");
            // triggers eviction of "X"
            smallCache.put("Z", "zulu");
            Collection<String> values = smallCache.values();
            // The cache should now contain only the two most recent entries
            assertEquals(smallCapacity, values.size(), "Cache size must equal its configured capacity after eviction");
            List<String> actual = new ArrayList<>(values);
            // "X" should have been removed
            List<String> expected = List.of("yankee", "zulu");
            assertEquals(expected, actual, "values() must reflect the current content of the cache after eviction");
        } finally {
            // Clean up the locally created cache
            smallCache.clear();
        }
    }

    @Test
    @DisplayName("values() throws NullPointerException when internal head is null")
    void testValuesWithNullHead() throws Exception {
        // Force the private 'head' field to null via reflection
        Field headField = LockingLRUCacheStrategy.class.getDeclaredField("head");
        headField.setAccessible(true);
        headField.set(cache, null);
        // Expect NPE because values() tries to evaluate head.next
        assertThrows(NullPointerException.class, () -> cache.values(), "Calling values() with a null head should throw NullPointerException");
    }

    @Test
    @DisplayName("values() throws NullPointerException when internal tail is null")
    void testValuesWithNullTail() throws Exception {
        // Force the private 'tail' field to null via reflection
        Field tailField = LockingLRUCacheStrategy.class.getDeclaredField("tail");
        tailField.setAccessible(true);
        tailField.set(cache, null);
        // Populate cache so that iteration actually starts
        cache.put("K1", "v1");
        cache.put("K2", "v2");
        // Expect NPE during loop condition evaluation (node != tail)
        assertThrows(NullPointerException.class, () -> cache.values(), "Calling values() with a null tail should throw NullPointerException");
    }

    @Test
    @DisplayName("values() throws NullPointerException when linked list is corrupted (node.next null before tail)")
    void testValuesWithCorruptedLinkedList() throws Exception {
        // Insert a single entry to have a non‑empty list
        cache.put("first", "one");
        // Access the internal Node class and break the list
        Field headField = LockingLRUCacheStrategy.class.getDeclaredField("head");
        headField.setAccessible(true);
        // head is a Node
        Object headNode = headField.get(cache);
        // head.next is the first real node; we set its 'next' to null
        Field nextField = headNode.getClass().getDeclaredField("next");
        nextField.setAccessible(true);
        Object firstNode = nextField.get(headNode);
        // break the chain
        nextField.set(firstNode, null);
        // Now values() will encounter a null node.next during iteration
        assertThrows(NullPointerException.class, () -> cache.values(), "Corrupted linked list should cause NullPointerException in values()");
    }

    @Test
    @DisplayName("values() propagates exception thrown by key.hashCode()")
    void testValuesPropagatesExceptionFromKeyHashCode() {
        // Create a key whose hashCode() throws IllegalStateException
        Object badKey = new Object() {

            @Override
            public int hashCode() {
                throw new IllegalStateException("bad hashCode");
            }

            @Override
            public String toString() {
                return "BadKey";
            }
        };
        // The cache accepts Object as key type, but we need to cast to String for the generic type.
        // We'll store the bad key via raw type to bypass compile‑time checks.
        @SuppressWarnings("unchecked")
        LockingLRUCacheStrategy rawCache = new LockingLRUCacheStrategy(DEFAULT_CAPACITY);
        rawCache.put(badKey, "value");
        // When values() iterates, map.put(node.key, node.value) will invoke badKey.hashCode()
        assertThrows(IllegalStateException.class, rawCache::values, "Exception from key.hashCode() must propagate out of values()");
    }
}
