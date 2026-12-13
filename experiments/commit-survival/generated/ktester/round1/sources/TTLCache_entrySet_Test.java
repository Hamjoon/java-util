package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.concurrent.TimeUnit;
import static org.junit.jupiter.api.Assertions.*;
import java.util.concurrent.atomic.AtomicInteger;

@ExtendWith(MockitoExtension.class)
class TTLCache_entrySet_Test {

    private TTLCache<Integer, String> ttlCache;

    /**
     * Creates a fresh cache before each test. The default TTL of 10 seconds is sufficient
     * for most tests; a shorter TTL is used in the expiration‑specific test.
     */
    @BeforeEach
    void setupBeforeEach() {
        // default TTL = 10 seconds, no size limit
        ttlCache = new TTLCache<>(10_000, -1);
    }

    /**
     * Clears the cache after each test to avoid side‑effects between tests.
     */
    @AfterEach
    void teardownAfterEach() {
        ttlCache.clear();
    }

    /**
     * Shuts down the background purge thread used by all TTLCache instances.
     */
    @AfterAll
    static void teardownAfterAll() {
        TTLCache.shutdown();
    }

    /**
     * Verify that {@code entrySet()} returns a view that reflects the current map contents.
     */
    @Test
    void testEntrySetReflectsPut() {
        ttlCache.put(1, "A");
        ttlCache.put(2, "B");
        ttlCache.put(3, "C");
        Set<Map.Entry<Integer, String>> entrySet = ttlCache.entrySet();
        assertEquals(3, entrySet.size(), "Entry set size should match number of inserted entries");
        // Convert to a map for easy lookup
        Map<Integer, String> asMap = new HashMap<>();
        for (Map.Entry<Integer, String> e : entrySet) {
            asMap.put(e.getKey(), e.getValue());
        }
        assertEquals("A", asMap.get(1));
        assertEquals("B", asMap.get(2));
        assertEquals("C", asMap.get(3));
    }

    /**
     * The iterator returned by the entry set must allow traversal of all entries.
     */
    @Test
    void testEntrySetIteratorTraversal() {
        ttlCache.put(10, "X");
        ttlCache.put(20, "Y");
        Set<Map.Entry<Integer, String>> entrySet = ttlCache.entrySet();
        Iterator<Map.Entry<Integer, String>> it = entrySet.iterator();
        Set<Integer> seenKeys = new HashSet<>();
        Set<String> seenValues = new HashSet<>();
        while (it.hasNext()) {
            Map.Entry<Integer, String> e = it.next();
            seenKeys.add(e.getKey());
            seenValues.add(e.getValue());
        }
        assertTrue(seenKeys.containsAll(Arrays.asList(10, 20)));
        assertTrue(seenValues.containsAll(Arrays.asList("X", "Y")));
    }

    /**
     * Removing an entry via the iterator must delete the entry from the underlying cache.
     */
    @Test
    void testEntrySetIteratorRemove() {
        ttlCache.put(5, "Five");
        ttlCache.put(6, "Six");
        ttlCache.put(7, "Seven");
        Set<Map.Entry<Integer, String>> entrySet = ttlCache.entrySet();
        Iterator<Map.Entry<Integer, String>> it = entrySet.iterator();
        while (it.hasNext()) {
            Map.Entry<Integer, String> e = it.next();
            if (e.getKey().equals(6)) {
                // remove key 6
                it.remove();
            }
        }
        assertEquals(2, ttlCache.size(), "Cache size should be reduced after iterator removal");
        assertNull(ttlCache.get(6), "Key 6 should have been removed");
        assertEquals("Five", ttlCache.get(5));
        assertEquals("Seven", ttlCache.get(7));
    }

    /**
     * After entries have expired, the entry set must appear empty.
     */
    @Test
    void testEntrySetAfterExpiration() throws InterruptedException {
        // Use a short TTL (200 ms) and a cleanup interval (50 ms) so the test runs quickly.
        ttlCache = new TTLCache<>(200, -1, 50);
        ttlCache.put(1, "A");
        ttlCache.put(2, "B");
        // Ensure entries are present initially.
        assertEquals(2, ttlCache.entrySet().size());
        // Wait longer than the TTL.
        TimeUnit.MILLISECONDS.sleep(300);
        // The purge task should have removed the entries.
        assertEquals(0, ttlCache.entrySet().size(), "Entry set should be empty after TTL expiry");
        assertTrue(ttlCache.isEmpty(), "Cache should report empty after TTL expiry");
    }

    /**
     * The entry set should be consistent with {@code Map#equals} semantics.
     */
    @Test
    void testEntrySetEqualsSemantics() {
        ttlCache.put(1, "One");
        ttlCache.put(2, "Two");
        Map<Integer, String> other = new HashMap<>();
        other.put(1, "One");
        other.put(2, "Two");
        // The entry sets should be equal.
        assertEquals(ttlCache.entrySet(), other.entrySet());
        // Changing the other map must break equality.
        other.put(3, "Three");
        assertNotEquals(ttlCache.entrySet(), other.entrySet());
    }

    // -----------------------------------------------------------------
    @Test
    void testEntrySetIsNonNullOnEmptyCache() {
        Set<Map.Entry<Integer, String>> set = ttlCache.entrySet();
        assertNotNull(set, "entrySet() must never return null");
        assertTrue(set instanceof Set, "Returned object must implement java.util.Set");
    }

    @Test
    void testEntrySetEmptyWhenCacheEmpty() {
        assertTrue(ttlCache.isEmpty(), "Cache should start empty");
        Set<Map.Entry<Integer, String>> set = ttlCache.entrySet();
        assertEquals(0, set.size(), "Empty cache must yield empty entry set");
        assertFalse(set.iterator().hasNext(), "Iterator of empty set must have no elements");
    }

    @Test
    void testEntrySetContainsAllInsertedEntries() {
        ttlCache.put(11, "Eleven");
        ttlCache.put(22, "TwentyTwo");
        ttlCache.put(33, "ThirtyThree");
        Set<Map.Entry<Integer, String>> set = ttlCache.entrySet();
        assertEquals(3, set.size());
        // Build expected entries
        Set<Map.Entry<Integer, String>> expected = new HashSet<>();
        expected.add(new AbstractMap.SimpleEntry<>(11, "Eleven"));
        expected.add(new AbstractMap.SimpleEntry<>(22, "TwentyTwo"));
        expected.add(new AbstractMap.SimpleEntry<>(33, "ThirtyThree"));
        assertTrue(set.containsAll(expected), "Entry set must contain all inserted entries");
    }

    // -----------------------------------------------------------------
    @Test
    void testEntrySetReflectsCacheRemoval() {
        ttlCache.put(1, "A");
        ttlCache.put(2, "B");
        ttlCache.put(3, "C");
        Set<Map.Entry<Integer, String>> set = ttlCache.entrySet();
        assertEquals(3, set.size());
        // direct removal from cache
        ttlCache.remove(2);
        assertEquals(2, set.size(), "Entry set must shrink after cache.remove()");
        assertFalse(set.contains(new AbstractMap.SimpleEntry<>(2, "B")), "Removed entry must no longer be present in the set");
    }

    @Test
    void testIteratorRemoveReflectsInCache() {
        ttlCache.put(100, "Hundred");
        ttlCache.put(200, "TwoHundred");
        ttlCache.put(300, "ThreeHundred");
        Set<Map.Entry<Integer, String>> set = ttlCache.entrySet();
        Iterator<Map.Entry<Integer, String>> it = set.iterator();
        while (it.hasNext()) {
            Map.Entry<Integer, String> e = it.next();
            if (e.getKey().equals(200)) {
                it.remove();
            }
        }
        assertEquals(2, ttlCache.size(), "Cache size must reflect iterator removal");
        assertNull(ttlCache.get(200), "Key 200 must be removed from cache");
    }

    // -----------------------------------------------------------------
    @Test
    void testEntrySetExcludesExpiredEntriesOnly() throws InterruptedException {
        // TTL 100 ms for first two entries, 1000 ms for third entry (via separate cache)
        ttlCache = new TTLCache<>(100, -1, 20);
        ttlCache.put(1, "short1");
        ttlCache.put(2, "short2");
        // Create a second cache with longer TTL for the third entry
        TTLCache<Integer, String> longTTLCache = new TTLCache<>(1000, -1, 20);
        longTTLCache.put(3, "long");
        // Merge the two caches into a single map view for the test
        ttlCache.putAll(longTTLCache);
        // Wait enough for short‑TTL entries to expire
        TimeUnit.MILLISECONDS.sleep(150);
        Set<Map.Entry<Integer, String>> set = ttlCache.entrySet();
        assertEquals(1, set.size(), "Only non‑expired entry should remain");
        assertTrue(set.iterator().next().getKey().equals(3));
    }

    // -----------------------------------------------------------------
    @Test
    void testEntrySetAddUnsupported() {
        ttlCache.put(1, "One");
        Set<Map.Entry<Integer, String>> set = ttlCache.entrySet();
        AbstractMap.SimpleEntry<Integer, String> newEntry = new AbstractMap.SimpleEntry<>(2, "Two");
        assertThrows(UnsupportedOperationException.class, () -> set.add(newEntry), "add() on entrySet must throw UnsupportedOperationException");
    }

    @Test
    void testEntrySetAddAllUnsupported() {
        ttlCache.put(1, "One");
        Set<Map.Entry<Integer, String>> set = ttlCache.entrySet();
        Collection<Map.Entry<Integer, String>> coll = Collections.singleton(new AbstractMap.SimpleEntry<>(2, "Two"));
        assertThrows(UnsupportedOperationException.class, () -> set.addAll(coll), "addAll() on entrySet must throw UnsupportedOperationException");
    }

    @Test
    void testEntrySetClearEmptiesCache() {
        ttlCache.put(10, "Ten");
        ttlCache.put(20, "Twenty");
        ttlCache.put(30, "Thirty");
        Set<Map.Entry<Integer, String>> set = ttlCache.entrySet();
        assertFalse(set.isEmpty());
        set.clear();
        assertTrue(set.isEmpty(), "After clear(), entrySet must be empty");
        assertEquals(0, ttlCache.size(), "Cache must be empty after entrySet.clear()");
        assertTrue(ttlCache.isEmpty(), "Cache reports empty after clear");
    }

    // -----------------------------------------------------------------
    @Test
    void testIteratorEntriesMatchCacheContents() {
        ttlCache.put(5, "Five");
        ttlCache.put(6, "Six");
        ttlCache.put(7, "Seven");
        Set<Map.Entry<Integer, String>> set = ttlCache.entrySet();
        Iterator<Map.Entry<Integer, String>> it = set.iterator();
        while (it.hasNext()) {
            Map.Entry<Integer, String> e = it.next();
            assertEquals(ttlCache.get(e.getKey()), e.getValue(), "Iterator entry must reflect the current cache mapping");
        }
    }

    @Test
    void testIteratorHasNextAndNextAfterExhaustion() {
        ttlCache.put(1, "One");
        ttlCache.put(2, "Two");
        Iterator<Map.Entry<Integer, String>> it = ttlCache.entrySet().iterator();
        // Exhaust the iterator
        while (it.hasNext()) {
            it.next();
        }
        assertFalse(it.hasNext(), "hasNext() must be false after full traversal");
        assertFalse(it.hasNext(), "Subsequent hasNext() calls must remain false");
        assertThrows(NoSuchElementException.class, it::next, "next() after exhaustion must throw NoSuchElementException");
    }

    // -----------------------------------------------------------------
    @Test
    void testContainsEquivalentEntry() {
        ttlCache.put(42, "Answer");
        Set<Map.Entry<Integer, String>> set = ttlCache.entrySet();
        Map.Entry<Integer, String> equivalent = new AbstractMap.SimpleEntry<>(42, "Answer");
        assertTrue(set.contains(equivalent), "entrySet().contains() must be true for an equivalent but distinct entry object");
    }

    // -----------------------------------------------------------------
    @Test
    void testIteratorRemoveBeforeNextIllegalState() {
        ttlCache.put(1, "One");
        Iterator<Map.Entry<Integer, String>> it = ttlCache.entrySet().iterator();
        assertThrows(IllegalStateException.class, it::remove, "Calling remove() before next() must throw IllegalStateException");
    }

    @Test
    void testIteratorRemoveCalledTwiceIllegalState() {
        ttlCache.put(1, "One");
        ttlCache.put(2, "Two");
        Iterator<Map.Entry<Integer, String>> it = ttlCache.entrySet().iterator();
        // first element
        it.next();
        // valid removal
        it.remove();
        assertThrows(IllegalStateException.class, it::remove, "Second consecutive remove() without an intervening next() must throw IllegalStateException");
    }

    // -----------------------------------------------------------------
    @Test
    void testEntrySetAddNullThrowsNPE() {
        Set<Map.Entry<Integer, String>> set = ttlCache.entrySet();
        assertThrows(NullPointerException.class, () -> set.add(null), "add(null) must throw NullPointerException");
    }

    @Test
    void testEntrySetAddAllNullThrowsNPE() {
        Set<Map.Entry<Integer, String>> set = ttlCache.entrySet();
        assertThrows(NullPointerException.class, () -> set.addAll(null), "addAll(null) must throw NullPointerException");
    }

    @Test
    void testEntrySetContainsNullThrowsNPE() {
        Set<Map.Entry<Integer, String>> set = ttlCache.entrySet();
        assertThrows(NullPointerException.class, () -> set.contains(null), "contains(null) must throw NullPointerException");
    }

    @Test
    void testEntrySetRemoveNullThrowsNPE() {
        Set<Map.Entry<Integer, String>> set = ttlCache.entrySet();
        assertThrows(NullPointerException.class, () -> set.remove(null), "remove(null) must throw NullPointerException");
    }

    @Test
    void testEntrySetToArrayNullThrowsNPE() {
        Set<Map.Entry<Integer, String>> set = ttlCache.entrySet();
        assertThrows(NullPointerException.class, () -> set.toArray((Object[]) null), "toArray(null) must throw NullPointerException");
    }

    // -----------------------------------------------------------------
    @Test
    void testContainsWithIncompatibleKeyThrowsClassCastException() {
        ttlCache.put(1, "One");
        Set<Map.Entry<Integer, String>> set = ttlCache.entrySet();
        // key type is String while cache expects Integer
        Map.Entry<String, String> wrongKeyEntry = new AbstractMap.SimpleEntry<>("badKey", "One");
        assertThrows(ClassCastException.class, () -> set.contains(wrongKeyEntry), "contains() with incompatible key type must throw ClassCastException");
    }

    @Test
    void testRemoveWithIncompatibleValueThrowsClassCastException() {
        ttlCache.put(1, "One");
        Set<Map.Entry<Integer, String>> set = ttlCache.entrySet();
        // value type is Integer while cache expects String
        Map.Entry<Integer, Integer> wrongValueEntry = new AbstractMap.SimpleEntry<>(1, 999);
        assertThrows(ClassCastException.class, () -> set.remove(wrongValueEntry), "remove() with incompatible value type must throw ClassCastException");
    }

    // -----------------------------------------------------------------
    @Test
    void testBulkAddUnsupportedOperation() {
        ttlCache.put(1, "One");
        Set<Map.Entry<Integer, String>> set = ttlCache.entrySet();
        Collection<Map.Entry<Integer, String>> coll = Collections.singleton(new AbstractMap.SimpleEntry<>(2, "Two"));
        assertThrows(UnsupportedOperationException.class, () -> set.addAll(coll), "Bulk add (addAll) must throw UnsupportedOperationException");
    }
}
