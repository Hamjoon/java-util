package com.cedarsoftware.util.cache;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;

class LockingLRUCacheStrategy_values_Test {

    private static final int CAPACITY = 5;

    private LockingLRUCacheStrategy<Integer, String> cache;

    private static final int DEFAULT_CAPACITY = 5;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh cache for each test.
        cache = new LockingLRUCacheStrategy<>(CAPACITY);
        // Populate with a known set of entries.
        cache.put(1, "one");
        cache.put(2, "two");
        cache.put(3, "three");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the cache to avoid cross‑test contamination.
        if (cache != null) {
            cache.clear();
        }
        cache = null;
    }

    /**
     * Sets a private field on the given target object.
     *
     * @param target    the object whose field should be modified
     * @param fieldName the name of the private field
     * @param value     the new value to assign
     * @throws Exception if reflection fails
     */
    private static void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    /**
     * Retrieves the value of a private field from the given target object.
     *
     * @param target    the object whose field should be read
     * @param fieldName the name of the private field
     * @return the field's current value
     * @throws Exception if reflection fails
     */
    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }

    @Test
    void valuesReturnsAllValuesInInsertionOrder() {
        Collection<String> values = cache.values();
        // The collection should contain exactly the three values we inserted.
        assertEquals(3, values.size(), "Expected three values in the collection");
        // Verify the iteration order matches the insertion order (head → tail order).
        Iterator<String> it = values.iterator();
        assertEquals("one", it.next(), "First value should be 'one'");
        assertEquals("two", it.next(), "Second value should be 'two'");
        assertEquals("three", it.next(), "Third value should be 'three'");
    }

    @Test
    void valuesReflectsCacheAfterRemoval() {
        // Remove the middle entry.
        cache.remove(2);
        Collection<String> values = cache.values();
        assertEquals(2, values.size(), "Expected two values after removal");
        Iterator<String> it = values.iterator();
        assertEquals("one", it.next(), "First remaining value should be 'one'");
        assertEquals("three", it.next(), "Second remaining value should be 'three'");
    }

    @Test
    void valuesOnEmptyCacheReturnsEmptyCollection() {
        cache.clear();
        Collection<String> values = cache.values();
        assertTrue(values.isEmpty(), "Values collection should be empty after clearing the cache");
    }

    @Test
    void valuesDoesNotExposeInternalMapModifications() {
        Collection<String> values = cache.values();
        // Attempt to modify the returned collection should affect the underlying map
        // because the implementation returns the view from a LinkedHashMap.
        // This test ensures that such modifications are reflected (as per current contract).
        assertThrows(UnsupportedOperationException.class, () -> values.add("newValue"), "Modifying the values collection should throw UnsupportedOperationException");
    }

    @Test
    void emptyCacheReturnsEmptyCollection() {
        LockingLRUCacheStrategy<String, String> emptyCache = new LockingLRUCacheStrategy<>(3);
        Collection<String> values = emptyCache.values();
        assertTrue(values.isEmpty(), "Newly created cache should return an empty collection");
    }

    @Test
    void singleElementCacheReturnsOnlyValue() {
        LockingLRUCacheStrategy<String, String> singleCache = new LockingLRUCacheStrategy<>(3);
        singleCache.put("key1", "value1");
        Collection<String> values = singleCache.values();
        assertEquals(1, values.size(), "Cache with one entry should contain exactly one value");
        assertEquals("value1", values.iterator().next(), "The sole value should be 'value1'");
    }

    @Test
    void multipleElementsPreserveInsertionOrder() {
        LockingLRUCacheStrategy<String, String> lru = new LockingLRUCacheStrategy<>(5);
        lru.put("A", "valueA");
        lru.put("B", "valueB");
        lru.put("C", "valueC");
        List<String> expected = List.of("valueA", "valueB", "valueC");
        assertIterableEquals(expected, lru.values(), "Values should follow insertion order");
    }

    @Test
    void valuesReflectAccessReordering() {
        LockingLRUCacheStrategy<String, String> lru = new LockingLRUCacheStrategy<>(5);
        lru.put("A", "valueA");
        lru.put("B", "valueB");
        lru.put("C", "valueC");
        // Access "A" to move it to most‑recent position.
        lru.get("A");
        List<String> expected = List.of("valueB", "valueC", "valueA");
        assertIterableEquals(expected, lru.values(), "After accessing 'A', LRU order should be B, C, A");
    }

    @Test
    void evictionOnCapacityOverflow() {
        LockingLRUCacheStrategy<String, String> lru = new LockingLRUCacheStrategy<>(3);
        lru.put("A", "valueA");
        lru.put("B", "valueB");
        lru.put("C", "valueC");
        // should evict "A"
        lru.put("D", "valueD");
        List<String> expected = List.of("valueB", "valueC", "valueD");
        assertIterableEquals(expected, lru.values(), "After exceeding capacity, the oldest entry should be evicted");
    }

    @Test
    void valuesAfterRemovalOfEntry() {
        LockingLRUCacheStrategy<String, String> lru = new LockingLRUCacheStrategy<>(5);
        lru.put("B", "valueB");
        lru.put("C", "valueC");
        lru.put("D", "valueD");
        // Remove "C"
        lru.remove("C");
        List<String> afterFirstRemoval = List.of("valueB", "valueD");
        assertIterableEquals(afterFirstRemoval, lru.values(), "After removing 'C', remaining values should be B and D");
        // Remove most‑recent key "D"
        lru.remove("D");
        List<String> afterSecondRemoval = List.of("valueB");
        assertIterableEquals(afterSecondRemoval, lru.values(), "After removing most recent 'D', only the oldest entry 'B' should remain");
    }

    @Test
    void valuesAfterClearOperation() {
        LockingLRUCacheStrategy<String, String> lru = new LockingLRUCacheStrategy<>(5);
        lru.put("X", "x");
        lru.put("Y", "y");
        lru.put("Z", "z");
        lru.clear();
        assertTrue(lru.values().isEmpty(), "Values collection must be empty after clear()");
    }

    @Test
    void valuesAfterPutAllMergingAndEviction() {
        LockingLRUCacheStrategy<String, String> lru = new LockingLRUCacheStrategy<>(3);
        lru.put("B", "valueB");
        lru.put("D", "valueD");
        Map<String, String> toMerge = new LinkedHashMap<>();
        toMerge.put("E", "valueE");
        // updates existing key
        toMerge.put("B", "newValueB");
        // should evict oldest ("D")
        lru.putAll(toMerge);
        List<String> expected = List.of("newValueB", "valueE");
        assertIterableEquals(expected, lru.values(), "After putAll, key 'B' should be most recent, 'E' next, and 'D' evicted");
    }

    @Test
    void valuesWithNullValuesIncluded() {
        LockingLRUCacheStrategy<String, String> lru = new LockingLRUCacheStrategy<>(5);
        lru.put("K1", "valueX");
        lru.put("K2", null);
        lru.put("K3", "valueY");
        List<String> expected = List.of("valueX", null, "valueY");
        assertIterableEquals(expected, lru.values(), "Null values must be present in the correct order");
    }

    @Test
    void complexLruReorderingAfterMultipleGets() {
        LockingLRUCacheStrategy<String, String> lru = new LockingLRUCacheStrategy<>(5);
        lru.put("A", "valueA");
        lru.put("B", "valueB");
        lru.put("C", "valueC");
        // Access B then A
        lru.get("B");
        lru.get("A");
        List<String> expected = List.of("valueC", "valueB", "valueA");
        assertIterableEquals(expected, lru.values(), "After accessing B then A, order should be C (oldest), B, A (most recent)");
    }

    @Test
    void valuesThrowsWhenHeadIsNull() throws Exception {
        // Use reflection to set the private 'head' field to null.
        setPrivateField(cache, "head", null);
        Executable callValues = cache::values;
        assertThrows(NullPointerException.class, callValues, "Calling values() with a null head should throw NullPointerException");
    }

    @Test
    void valuesThrowsWhenTailIsNull() throws Exception {
        // Set the private 'tail' field to null.
        setPrivateField(cache, "tail", null);
        Executable callValues = cache::values;
        assertThrows(NullPointerException.class, callValues, "Calling values() with a null tail should throw NullPointerException");
    }

    @Test
    void valuesThrowsWhenLinkedListIsBrokenPrematurely() throws Exception {
        // Ensure at least one node exists.
        cache.put(4, "four");
        // Obtain the first real node (head.next) via reflection.
        Object head = getPrivateField(cache, "head");
        Field nextField = head.getClass().getDeclaredField("next");
        nextField.setAccessible(true);
        // this is the node that holds key=1
        Object firstNode = nextField.get(head);
        // Break the chain: set firstNode.next = null (still before reaching tail).
        Field nodeNext = firstNode.getClass().getDeclaredField("next");
        nodeNext.setAccessible(true);
        nodeNext.set(firstNode, null);
        Executable callValues = cache::values;
        assertThrows(NullPointerException.class, callValues, "Corrupting the linked list should cause values() to throw NullPointerException");
    }
}
