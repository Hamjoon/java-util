package com.cedarsoftware.util.cache;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class LockingLRUCacheStrategy_put_Test {

    private static final int CAPACITY = 3;

    private LockingLRUCacheStrategy<Integer, String> cache;

    private static final int DEFAULT_CAPACITY = 3;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh cache with default capacity before each test
        cache = new LockingLRUCacheStrategy<>(DEFAULT_CAPACITY);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the cache to ensure no residual state
        cache.clear();
    }

    @Test
    void putNewKeyReturnsNullAndStoresEntry() {
        // given
        Integer key = 1;
        String value = "one";
        // when
        Object returned = cache.put(key, value);
        // then
        assertNull(returned, "put should return null when inserting a new key");
        assertEquals(value, cache.get(key), "Cache should contain the inserted value");
        assertEquals(1, cache.size(), "Cache size should be 1 after one insertion");
    }

    @Test
    void putExistingKeyUpdatesValueAndReturnsNewValue() {
        // given
        Integer key = 2;
        String firstValue = "first";
        String secondValue = "second";
        // initial insertion
        cache.put(key, firstValue);
        // when
        Object returned = cache.put(key, secondValue);
        // then
        assertEquals(secondValue, returned, "put should return the new value when key already exists");
        assertEquals(secondValue, cache.get(key), "Cache should contain the updated value");
        assertEquals(1, cache.size(), "Cache size should remain unchanged after updating an existing key");
    }

    @Test
    void putBeyondCapacityEvictsLeastRecentlyUsedEntry() {
        // given: fill cache to capacity
        cache.put(1, "one");
        cache.put(2, "two");
        cache.put(3, "three");
        // Access key 2 to make it most recently used (LRU order: 1,3,2)
        assertEquals("two", cache.get(2));
        // when: add one more entry, causing eviction
        cache.put(4, "four");
        // then: size should stay at capacity
        assertEquals(CAPACITY, cache.size(), "Cache size should stay at defined capacity after eviction");
        // key 1 should have been evicted (it was the least recently used)
        assertNull(cache.get(1), "Least recently used entry should be evicted");
        // other keys should still be present
        assertEquals("two", cache.get(2), "Recently accessed entry should remain");
        assertEquals("three", cache.get(3), "Middle entry should remain");
        assertEquals("four", cache.get(4), "Newly added entry should be present");
    }

//     @Test
//     void updateExistingKeyValueReplacementAndHeadMovement() {
//         // First insertion – should return null
//         Object ret1 = cache.put("alpha", "10");
//         assertNull(ret1, "First insertion of key \"alpha\" should return null");
//         // Second insertion with same key – should replace value and return new value
//         Object ret2 = cache.put("alpha", "20");
//         assertEquals("20", ret2, "Updating existing key should return the new value");
//         assertEquals("20", cache.get("alpha"), "Value should be updated in the cache");
//     }

//     @Test
//     void insertNewKeyWhenCacheSizeBelowCapacity() {
//         // Insert first key (size becomes 1)
//         Object ret1 = cache.put("beta", "B-value");
//         assertNull(ret1, "Insertion when below capacity should return null");
//         // Retrieve to verify storage
//         assertEquals("B-value", cache.get("beta"), "Stored value should be retrievable");
//     }

    @Test
    void evictionWhenCapacityIsExceeded() {
        // Use a cache with capacity 2 for this scenario
        LockingLRUCacheStrategy<String, Integer> smallCache = new LockingLRUCacheStrategy<>(2);
        // Insert k1
        assertNull(smallCache.put("k1", 1), "First insertion should return null");
        // Insert k2
        assertNull(smallCache.put("k2", 2), "Second insertion should return null");
        // Insert k3 – should cause eviction of k1 (least recently used)
        assertNull(smallCache.put("k3", 3), "Third insertion should return null and trigger eviction");
        // Verify eviction order
        assertNull(smallCache.get("k1"), "k1 should have been evicted");
        assertEquals(2, smallCache.get("k2"));
        assertEquals(3, smallCache.get("k3"));
    }

    @Test
    void nullKeyHandlingThrowsException() {
        // According to the spec, null keys are not allowed and should throw NPE
        assertThrows(NullPointerException.class, () -> cache.put(null, "someValue"), "Putting a null key should throw NullPointerException");
    }

//     @Test
//     void nullValueHandlingIsPermitted() {
//         // Insert with null value
//         assertNull(cache.put("nullValKey", null), "Inserting null value should return null");
//         // Retrieval should yield null (but key must exist)
//         assertTrue(cache.containsKey("nullValKey"), "Key with null value should be present");
//         assertNull(cache.get("nullValKey"), "Getting the key should return null value");
//     }

    @Test
    void capacityZeroBehaviorImmediatelyEvictsEntries() {
        LockingLRUCacheStrategy<String, Integer> zeroCache = new LockingLRUCacheStrategy<>(0);
        // First insertion – should be evicted right away
        assertNull(zeroCache.put("a", 1), "Insertion returns null even though entry is evicted");
        assertNull(zeroCache.get("a"), "Entry should not be present after insertion with capacity 0");
        // Second insertion – same expectation
        assertNull(zeroCache.put("b", 2), "Second insertion also returns null");
        assertNull(zeroCache.get("b"), "Second entry should also be evicted");
        assertEquals(0, zeroCache.size(), "Cache size should remain zero");
    }

//     @Test
//     void updateExistingKeyWithNullValueReplacesStoredValue() {
//         // Initial insertion with non‑null value
//         assertNull(cache.put("x", "val"), "First insertion should return null");
//         // Update same key with null value
//         assertNull(cache.put("x", null), "Updating with null should return null (the new value)");
//         // Verify that the stored value is now null
//         assertTrue(cache.containsKey("x"), "Key should still exist after updating to null");
//         assertNull(cache.get("x"), "Value should be null after update");
//     }

//     @Test
//     void updateExistingKeyWithSameValueMovesNodeToHead() {
//         // Insert y and z to establish order (y is older)
//         assertNull(cache.put("y", "5"), "Insert y");
//         assertNull(cache.put("z", "6"), "Insert z");
//         // Re‑put y with same value – should return the value and move y to head
//         Object ret = cache.put("y", "5");
//         assertEquals("5", ret, "Re‑putting same value should return that value");
//         // Verify that both keys are still present
//         assertEquals("5", cache.get("y"));
//         assertEquals("6", cache.get("z"));
//         // Insert a new key to cause eviction (capacity 3, currently 2 entries)
//         cache.put("new", "7");
//         // At this point, the LRU order should be: y (head), new, z (tail)
//         // Insert another key to exceed capacity and evict tail (z)
//         cache.put("another", "8");
//         assertNull(cache.get("z"), "Key z should have been evicted as the least recently used");
//         assertEquals("5", cache.get("y"));
//         assertEquals("7", cache.get("new"));
//         assertEquals("8", cache.get("another"));
//     }

//     @Test
//     void evictionAfterAccessReordering() {
//         // Fill cache to capacity 3
//         cache.put("a", "1");
//         cache.put("b", "2");
//         cache.put("c", "3");
//         // Access 'a' to move it to head (LRU order becomes b, c, a)
//         assertEquals("1", cache.get("a"));
//         // Insert new entry 'd' – should evict 'b' (now the tail)
//         cache.put("d", "4");
//         assertNull(cache.get("b"), "Key b should have been evicted after reordering");
//         assertEquals("1", cache.get("a"));
//         assertEquals("3", cache.get("c"));
//         assertEquals("4", cache.get("d"));
//     }

    @Test
    void capacityOneEvictionOrder() {
        LockingLRUCacheStrategy<String, Integer> oneCache = new LockingLRUCacheStrategy<>(1);
        // Insert first entry
        assertNull(oneCache.put("first", 1), "First insert returns null");
        // Insert second entry – first should be evicted
        assertNull(oneCache.put("second", 2), "Second insert evicts first");
        assertNull(oneCache.get("first"), "First should be evicted");
        assertEquals(2, oneCache.get("second"));
        // Insert third entry – second should be evicted
        assertNull(oneCache.put("third", 3), "Third insert evicts second");
        assertNull(oneCache.get("second"), "Second should be evicted");
        assertEquals(3, oneCache.get("third"));
    }

    @Test
    void putAfterClearResetsState() {
        // Create a cache with capacity 2 for this scenario
        LockingLRUCacheStrategy<String, Integer> smallCache = new LockingLRUCacheStrategy<>(2);
        // Insert initial entry
        assertNull(smallCache.put("k1", 100), "Insert k1");
        // Clear the cache
        smallCache.clear();
        // After clear, cache should be empty
        assertEquals(0, smallCache.size(), "Cache size should be zero after clear");
        assertNull(smallCache.get("k1"), "Previously inserted key should be gone after clear");
        // Insert new entry after clear
        assertNull(smallCache.put("k2", 200), "Insert k2 after clear");
        assertEquals(200, smallCache.get("k2"));
    }
}