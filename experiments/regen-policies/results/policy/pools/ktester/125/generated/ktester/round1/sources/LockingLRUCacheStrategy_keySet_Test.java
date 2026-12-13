package com.cedarsoftware.util.cache;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import java.lang.reflect.Field;

class LockingLRUCacheStrategy_keySet_Test {

    private LockingLRUCacheStrategy<Integer, String> cache;

    @BeforeEach
    void setupBeforeEach() {
        // capacity is arbitrary for these tests – we only need a functional cache.
        cache = new LockingLRUCacheStrategy<>(10);
        // Populate the cache with a known set of entries.
        cache.put(1, "one");
        cache.put(2, "two");
        cache.put(3, "three");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the cache to avoid cross‑test contamination.
        cache.clear();
        cache = null;
    }

    /**
     * Returns the private {@code lock} field of the cache.
     */
    private ReentrantLock getLock() throws Exception {
        Field f = LockingLRUCacheStrategy.class.getDeclaredField("lock");
        f.setAccessible(true);
        return (ReentrantLock) f.get(cache);
    }

    /**
     * Returns the private {@code head} field of the cache.
     */
    private Object getHead() throws Exception {
        Field f = LockingLRUCacheStrategy.class.getDeclaredField("head");
        f.setAccessible(true);
        return f.get(cache);
    }

    /**
     * Returns the private {@code tail} field of the cache.
     */
    private Object getTail() throws Exception {
        Field f = LockingLRUCacheStrategy.class.getDeclaredField("tail");
        f.setAccessible(true);
        return f.get(cache);
    }

    /**
     * Returns the {@code next} field of a Node instance.
     */
    private void setNodeNext(Object node, Object next) throws Exception {
        Field f = node.getClass().getDeclaredField("next");
        f.setAccessible(true);
        f.set(node, next);
    }

    /**
     * Returns the {@code next} field value of a Node instance.
     */
    private Object getNodeNext(Object node) throws Exception {
        Field f = node.getClass().getDeclaredField("next");
        f.setAccessible(true);
        return f.get(node);
    }

    /**
     * Asserts that the internal lock is not held.
     */
    private void assertLockReleased() throws Exception {
        assertFalse(getLock().isLocked(), "Lock must be released after keySet()");
    }

//     @Test
//     void keySetReturnsAllKeysInInsertionOrder() {
//         // GIVEN – the cache has been populated in setupBeforeEach()
//         // WHEN
//         Set<Object> keys = cache.keySet();
//         // THEN – the set contains exactly the keys we inserted.
//         Set<Object> expected = new HashSet<>();
//         expected.add(1);
//         expected.add(2);
//         expected.add(3);
//         assertEquals(expected, keys, "keySet should contain all inserted keys");
//         // The returned set should reflect the insertion order of a LinkedHashMap.
//         // LinkedHashMap's keySet iterator respects insertion order, so we verify it.
//         Integer[] expectedOrder = { 1, 2, 3 };
//         int idx = 0;
//         for (Object k : keys) {
//             assertEquals(expectedOrder[idx++], k, "keySet order should follow insertion order");
//         }
//     }

//     @Test
//     void keySetIsIndependentCopyOfCacheKeys() {
//         // GIVEN
//         Set<Object> keys = cache.keySet();
//         // WHEN – we modify the returned set
//         keys.add(99);
//         keys.remove(1);
//         // THEN – the cache itself must remain unchanged.
//         assertEquals(3, cache.size(), "Cache size must stay unchanged after modifying the returned keySet");
//         assertTrue(cache.containsKey(1), "Original key 1 must still be present in the cache");
//         assertFalse(cache.containsKey(99), "Key 99 was never added to the cache");
//     }

//     @Test
//     void keySetReflectsLatestStateWhenCalledAgain() {
//         // GIVEN
//         // add a new entry
//         cache.put(4, "four");
//         // remove an existing entry
//         cache.remove(2);
//         // WHEN
//         Set<Object> keys = cache.keySet();
//         // THEN
//         Set<Object> expected = new HashSet<>();
//         expected.add(1);
//         expected.add(3);
//         expected.add(4);
//         assertEquals(expected, keys, "keySet should reflect the current state of the cache");
//     }

//     @Test
//     void emptyCacheReturnsEmptySetAndReleasesLock() throws Exception {
//         // GIVEN – a newly created cache (setupBeforeEach already did this)
//         // ensure the cache is empty for this test
//         cache.clear();
//         // WHEN
//         Set<Object> keys = cache.keySet();
//         // THEN
//         assertTrue(keys.isEmpty(), "keySet on an empty cache should be empty");
//         assertLockReleased();
//     }

//     @Test
//     void singleEntryKeySetContainsOnlyThatKey() throws Exception {
//         cache.clear();
//         cache.put("A", 1);
//         Set<Object> keys = cache.keySet();
//         assertEquals(Set.of("A"), keys, "keySet should contain the single inserted key");
//         assertLockReleased();
//     }

//     @Test
//     void multipleEntriesPreserveInsertionOrder() throws Exception {
//         cache.clear();
//         cache.put("X", 10);
//         cache.put("Y", 20);
//         cache.put("Z", 30);
//         Set<Object> keys = cache.keySet();
//         // LinkedHashMap.keySet() preserves insertion order – verify via iterator
//         List<Object> expectedOrder = List.of("X", "Y", "Z");
//         assertIterableEquals(expectedOrder, keys, "keySet order must follow insertion order");
//         assertLockReleased();
//     }

//     @Test
//     void nullKeyIsPresentInKeySet() throws Exception {
//         cache.clear();
//         cache.put(null, "nullValue");
//         Set<Object> keys = cache.keySet();
//         assertEquals(1, keys.size());
//         assertTrue(keys.contains(null), "keySet must contain the null key");
//         assertLockReleased();
//     }

//     @Test
//     void clearEmptiesCacheAndKeySetIsEmpty() throws Exception {
//         cache.put("A", 1);
//         cache.put("B", 2);
//         cache.clear();
//         Set<Object> keys = cache.keySet();
//         assertTrue(keys.isEmpty(), "After clear() the keySet must be empty");
//         assertLockReleased();
//     }

//     @Test
//     void keySetReflectsRemovalOfMiddleEntry() throws Exception {
//         cache.clear();
//         cache.put("A", 1);
//         cache.put("B", 2);
//         cache.put("C", 3);
//         cache.remove("B");
//         Set<Object> keys = cache.keySet();
//         List<Object> expected = List.of("A", "C");
//         assertIterableEquals(expected, keys, "keySet should contain A and C in order after removal");
//         assertLockReleased();
//     }

//     @Test
//     void duplicateKeyResultsInSingleKeyInKeySet() throws Exception {
//         cache.clear();
//         cache.put("A", 1);
//         // replace value, same key
//         cache.put("A", 99);
//         Set<Object> keys = cache.keySet();
//         assertEquals(Set.of("A"), keys, "Duplicate key should appear only once in keySet");
//         assertLockReleased();
//     }

//     @Test
//     void nullValueDoesNotPreventKeyFromAppearing() throws Exception {
//         cache.clear();
//         cache.put("N", null);
//         Set<Object> keys = cache.keySet();
//         assertEquals(Set.of("N"), keys, "Key with null value must still be present");
//         assertLockReleased();
//     }

//     @Test
//     void putAllCreatesCorrectKeySetOrder() throws Exception {
//         cache.clear();
//         Map<String, Integer> map = new LinkedHashMap<>();
//         map.put("D", 4);
//         map.put("E", 5);
//         map.put("F", 6);
//         cache.putAll(map);
//         Set<Object> keys = cache.keySet();
//         List<Object> expected = List.of("D", "E", "F");
//         assertIterableEquals(expected, keys, "keySet must reflect the order of putAll source map");
//         assertLockReleased();
//     }

//     @Test
//     void modifyingReturnedKeySetDoesNotAffectCache() throws Exception {
//         cache.clear();
//         cache.put("A", 1);
//         cache.put("B", 2);
//         Set<Object> ks = cache.keySet();
//         // mutate the returned set
//         ks.remove("A");
//         // cache should still contain both keys
//         Set<Object> keysAfter = cache.keySet();
//         assertEquals(Set.of("A", "B"), keysAfter, "Cache must remain unchanged after mutating the returned Set");
//         assertLockReleased();
//     }

//     @Test
//     void eachKeySetCallReturnsNewInstance() throws Exception {
//         cache.clear();
//         cache.put("X", 1);
//         Set<Object> set1 = cache.keySet();
//         Set<Object> set2 = cache.keySet();
//         assertNotSame(set1, set2, "Each invocation must return a distinct Set instance");
//         assertLockReleased();
//     }

//     @Test
//     void keySetOrderReflectsLRUAfterGet() throws Exception {
//         cache.clear();
//         cache.put("X", 1);
//         cache.put("Y", 2);
//         cache.put("Z", 3);
//         // Access Y to make it most‑recent
//         cache.get("Y");
//         Set<Object> keys = cache.keySet();
//         List<Object> expected = List.of("Y", "X", "Z");
//         assertIterableEquals(expected, keys, "After accessing Y, keySet order should be Y, X, Z");
//         assertLockReleased();
//     }

    @Test
    void keySetThrowsWhenHeadNextIsNullAndReleasesLock() throws Exception {
        // Break the list: set head.next = null
        Object head = getHead();
        setNodeNext(head, null);
        // Expect NPE from iteration
        Exception ex = assertThrows(NullPointerException.class, () -> cache.keySet(), "Iterating with a null head.next should throw NPE");
        assertNotNull(ex);
        // lock must be released even though exception occurred
        assertLockReleased();
    }

//     @Test
//     void keySetThrowsWhenIntermediateNodeNextIsNullAndReleasesLock() throws Exception {
//         cache.clear();
//         cache.put("A", 1);
//         cache.put("B", 2);
//         // Retrieve first real node (head.next)
//         Object head = getHead();
//         // node for "A"
//         Object firstNode = getNodeNext(head);
//         // Break the chain: firstNode.next = null (so iteration hits null before tail)
//         setNodeNext(firstNode, null);
//         Exception ex = assertThrows(NullPointerException.class, () -> cache.keySet(), "Iterating with a null intermediate node.next should throw NPE");
//         assertNotNull(ex);
//         assertLockReleased();
//     }
}