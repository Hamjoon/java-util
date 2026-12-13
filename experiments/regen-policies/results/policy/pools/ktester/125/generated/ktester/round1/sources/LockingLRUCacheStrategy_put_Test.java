package com.cedarsoftware.util.cache;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class LockingLRUCacheStrategy_put_Test {

    private static final int CAPACITY = 2;

    private LockingLRUCacheStrategy<String, String> cache;

    /**
     * Simple holder for parameterized test arguments.
     */
    private static class ArgumentsHolder {

        final String key;

        final Integer value;

        final Integer expectedReturn;

        final String description;

        ArgumentsHolder(String key, Integer value, Integer expectedReturn, String description) {
            this.key = key;
            this.value = value;
            this.expectedReturn = expectedReturn;
            this.description = description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh cache instance for each test to guarantee isolation
        cache = new LockingLRUCacheStrategy<>(CAPACITY);
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the cache – not strictly required but makes intent clear
        cache.clear();
    }

    private static Stream<ArgumentsHolder> newEntryProvider() {
        return Stream.of(new ArgumentsHolder("A", 1, null, "Insert a new key‑value pair into an empty cache"));
    }

    private static Stream<ArgumentsHolder> updateEntryProvider() {
        return Stream.of(new ArgumentsHolder("A", 2, 2, "Update the value for an existing key"));
    }

    private static Stream<ArgumentsHolder> evictionProvider() {
        return Stream.of(new ArgumentsHolder("C", 3, null, "Add a third entry causing LRU eviction"));
    }

    @Test
    @DisplayName("put() returns null for a brand‑new entry and stores the value")
    void putNewEntryReturnsNullAndStoresValue() {
        // given
        String key = "key1";
        String value = "value1";
        // when
        Object returned = cache.put(key, value);
        // then
        assertNull(returned, "put should return null when the key was not present");
        assertEquals(1, cache.size(), "Cache size should be 1 after first insertion");
        assertTrue(cache.containsKey(key), "Cache must contain the newly added key");
        assertEquals(value, cache.get(key), "Stored value must be retrievable via get()");
    }

    @Test
    @DisplayName("put() updates existing key, returns the new value and moves it to the head")
    void putUpdatesExistingKey() {
        // given
        String key = "keyA";
        cache.put(key, "oldValue");
        // when
        Object returned = cache.put(key, "newValue");
        // then
        assertEquals("newValue", returned, "put should return the new value for an existing key");
        assertEquals(1, cache.size(), "Cache size must stay unchanged when updating an existing key");
        assertEquals("newValue", cache.get(key), "Value associated with the key must be updated");
    }

    @Test
    @DisplayName("put() evicts the least‑recently‑used entry when capacity is exceeded")
    void putEvictsLeastRecentlyUsedWhenFull() {
        // given a cache with capacity 2
        // MRU
        cache.put("A", "valueA");
        // B MRU, A LRU
        cache.put("B", "valueB");
        // when we add a third entry, the LRU (A) should be evicted
        cache.put("C", "valueC");
        // then
        assertEquals(2, cache.size(), "Cache size must stay at the configured capacity");
        assertFalse(cache.containsKey("A"), "Least‑recently‑used key 'A' should have been evicted");
        assertTrue(cache.containsKey("B"), "Key 'B' should still be present");
        assertTrue(cache.containsKey("C"), "Key 'C' should be present after insertion");
        assertNull(cache.get("A"), "Evicted key should return null on get()");
        assertEquals("valueB", cache.get("B"));
        assertEquals("valueC", cache.get("C"));
    }

    @Test
    @DisplayName("put() accepts null keys and null values")
    void putAcceptsNullKeyAndValue() {
        // when inserting a null key/value pair
        Object returned = cache.put(null, null);
        // then
        assertNull(returned, "Return value should be null for a new null key");
        assertTrue(cache.containsKey(null), "Cache must contain the null key");
        assertNull(cache.get(null), "Value associated with null key should be null");
        assertEquals(1, cache.size(), "Cache size should reflect the insertion");
    }

//     @Test
//     @DisplayName("put(null, value) throws NullPointerException and leaves cache unchanged")
//     void putNullKeyThrowsNPE() {
//         // given a fresh cache
//         assertEquals(0, cache.size());
//         // when & then
//         assertThrows(NullPointerException.class, () -> cache.put(null, 1), "Putting a null key should throw NullPointerException");
//         // cache must remain unchanged
//         assertEquals(0, cache.size(), "Cache size must stay 0 after exception");
//     }

    @Test
    @DisplayName("put on cache with negative capacity triggers NullPointerException during eviction")
    void putWithNegativeCapacityThrowsNPE() {
        // create a cache with an invalid (negative) capacity
        LockingLRUCacheStrategy<String, Integer> negativeCache = new LockingLRUCacheStrategy<>(-1);
        // first insertion succeeds (size becomes 1)
        Integer first = negativeCache.put("X", 5);
        assertNull(first, "First insertion should return null even with negative capacity");
        assertEquals(1, negativeCache.size());
        // second insertion triggers eviction logic where removeTail() returns null,
        // leading to a NullPointerException when accessing tail.key
        assertThrows(NullPointerException.class, () -> negativeCache.put("Y", 6), "Putting a second entry into a negative‑capacity cache should throw NPE");
        // after the exception the cache should still contain only the first entry
        assertEquals(1, negativeCache.size(), "Cache size should remain 1 after failed eviction");
        assertTrue(negativeCache.containsKey("X"));
        assertFalse(negativeCache.containsKey("Y"));
    }

//     @ParameterizedTest(name = "[{index}] {3}")
//     @MethodSource("newEntryProvider")
//     @DisplayName("Parameterized: new entry when cache not full")
//     void paramNewEntry(ArgumentsHolder args) {
//         Object returned = cache.put(args.key, args.value);
//         assertEquals(args.expectedReturn, returned, "Expected return value for new entry");
//         assertEquals(1, cache.size(), "Cache size should be 1 after insertion");
//         assertEquals(args.value, cache.get(args.key), "Value must be stored correctly");
//     }

//     @ParameterizedTest(name = "[{index}] {3}")
//     @MethodSource("updateEntryProvider")
//     @DisplayName("Parameterized: update existing entry")
//     void paramUpdateEntry(ArgumentsHolder args) {
//         // prime the cache with the original key/value (different from expected)
//         cache.put(args.key, 1);
//         Object returned = cache.put(args.key, args.value);
//         assertEquals(args.expectedReturn, returned, "Expected return value for update");
//         assertEquals(1, cache.size(), "Cache size must stay unchanged after update");
//         assertEquals(args.value, cache.get(args.key), "Value must be updated");
//     }

//     @ParameterizedTest(name = "[{index}] {3}")
//     @MethodSource("evictionProvider")
//     @DisplayName("Parameterized: eviction when capacity exceeded")
//     void paramEviction(ArgumentsHolder args) {
//         // fill cache to capacity
//         cache.put("A", 1);
//         cache.put("B", 2);
//         // now add the new entry that should cause eviction
//         Object returned = cache.put(args.key, args.value);
//         assertEquals(args.expectedReturn, returned, "Expected return value for eviction case");
//         assertEquals(CAPACITY, cache.size(), "Cache size must stay at capacity after eviction");
//         assertFalse(cache.containsKey("A"), "Key 'A' should have been evicted as LRU");
//         assertTrue(cache.containsKey("B"), "Key 'B' should still be present");
//         assertTrue(cache.containsKey(args.key), "New key should be present");
//     }
}