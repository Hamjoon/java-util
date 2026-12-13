package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import com.cedarsoftware.util.ConcurrentSet;
import com.cedarsoftware.util.MapUtilities;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.Test;

import java.util.AbstractMap;
import java.util.Collection;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategyTest {

    /** 
     * Small cleanup delay (the minimum allowed) so that background cleanup runs quickly.
     * The capacity is also tiny to make eviction tests deterministic.
     */
    private static final int CAPACITY = 2;
    private static final int CLEANUP_DELAY_MS = 10;

    private ThreadedLRUCacheStrategy<String, String> cache;

    @Before
    public void setUp() {
        cache = new ThreadedLRUCacheStrategy<>(CAPACITY, CLEANUP_DELAY_MS);
    }

    @AfterClass
    public static void tearDownClass() {
        // Shut down the shared scheduler once all tests have finished.
        ThreadedLRUCacheStrategy.shutdown();
    }

    // ----------------------------------------------------------------------
    //  Constructor validation (edge cases)
    // ----------------------------------------------------------------------
    @Test(expected = IllegalArgumentException.class)
    public void constructorRejectsZeroCapacity() {
        new ThreadedLRUCacheStrategy<>(0, CLEANUP_DELAY_MS);
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructorRejectsNegativeCapacity() {
        new ThreadedLRUCacheStrategy<>(-5, CLEANUP_DELAY_MS);
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructorRejectsTooSmallDelay() {
        new ThreadedLRUCacheStrategy<>(CAPACITY, 5);
    }

    // ----------------------------------------------------------------------
    //  Basic Map operations – happy path
    // ----------------------------------------------------------------------
    @Test
    public void putAndGetSimpleEntry() {
        assertNull(cache.put("k1", "v1"));               // first insert returns null
        assertEquals("v1", cache.get("k1"));            // retrieve the value
        assertEquals(1, cache.size());
    }

    @Test
    public void putReplacesExistingValueAndReturnsOld() {
        cache.put("k1", "v1");
        String old = cache.put("k1", "v2");
        assertEquals("v1", old);
        assertEquals("v2", cache.get("k1"));
        assertEquals(1, cache.size());
    }

    @Test
    public void putAllAddsAllEntries() {
        Map<String, String> map = MapUtilities.mapOf("a", "1", "b", "2");
        cache.putAll(map);
        assertEquals(2, cache.size());
        assertEquals("1", cache.get("a"));
        assertEquals("2", cache.get("b"));
    }

    @Test
    public void removeDeletesEntryAndReturnsValue() {
        cache.put("k1", "v1");
        String removed = cache.remove("k1");
        assertEquals("v1", removed);
        assertNull(cache.get("k1"));
        assertTrue(cache.isEmpty());
    }

    @Test
    public void clearEmptiesCache() {
        cache.put("k1", "v1");
        cache.put("k2", "v2");
        cache.clear();
        assertTrue(cache.isEmpty());
        assertEquals(0, cache.size());
    }

    @Test
    public void containsKeyAndContainsValueWork() {
        cache.put(null, null);
        assertTrue(cache.containsKey(null));
        assertTrue(cache.containsValue(null));
        assertFalse(cache.containsKey("missing"));
        assertFalse(cache.containsValue("missing"));
    }

    @Test
    public void keySetAndValuesAreUnmodifiable() {
        cache.put("k1", "v1");
        Set<String> keys = cache.keySet();
        Collection<String> values = cache.values();

        try {
            keys.add("newKey");
            fail("keySet should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {}

        try {
            values.add("newValue");
            fail("values collection should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {}
    }

    @Test
    public void entrySetIsUnmodifiableAndReflectsCurrentContent() {
        cache.put("k1", "v1");
        cache.put("k2", "v2");
        Set<Map.Entry<String, String>> entrySet = cache.entrySet();
        assertEquals(2, entrySet.size());

        // Verify content
        assertTrue(entrySet.contains(new AbstractMap.SimpleEntry<>("k1", "v1")));
        assertTrue(entrySet.contains(new AbstractMap.SimpleEntry<>("k2", "v2")));

        try {
            entrySet.remove(new AbstractMap.SimpleEntry<>("k1", "v1"));
            fail("entrySet should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {}
    }

    @Test
    public void equalsAndHashCodeContract() {
        cache.put("a", "1");
        cache.put("b", "2");

        Map<String, String> other = MapUtilities.mapOf("a", "1", "b", "2");
        assertTrue(cache.equals(other));
        assertEquals(other.hashCode(), cache.hashCode());

        // Different content -> not equal
        other = MapUtilities.mapOf("a", "1");
        assertFalse(cache.equals(other));
    }

    @Test
    public void toStringContainsAllEntries() {
        cache.put("x", "10");
        cache.put("y", "20");
        String s = cache.toString();
        assertTrue(s.contains("x"));
        assertTrue(s.contains("10"));
        assertTrue(s.contains("y"));
        assertTrue(s.contains("20"));
    }

    // ----------------------------------------------------------------------
    //  LRU eviction behavior (edge cases)
    // ----------------------------------------------------------------------
    @Test
    public void evictionRemovesLeastRecentlyUsedWhenCapacityExceeded() throws Exception {
        // Insert three entries; capacity is 2, so after cleanup the oldest should be evicted.
        cache.put("oldest", "v0");          // timestamp #1
        Thread.sleep(5);                    // ensure a different timestamp
        cache.put("middle", "v1");          // timestamp #2
        Thread.sleep(5);
        cache.put("newest", "v2");          // timestamp #3, triggers immediate cleanup schedule

        // Wait long enough for the scheduled cleanup to run (cleanupDelayMillis = 10ms)
        TimeUnit.MILLISECONDS.sleep(CLEANUP_DELAY_MS * 3);

        // Verify that only the two most recent entries remain
        assertEquals(2, cache.size());
        assertNull("The oldest entry should have been evicted", cache.get("oldest"));
        assertEquals("v1", cache.get("middle"));
        assertEquals("v2", cache.get("newest"));
    }

    @Test
    public void getUpdatesTimestampSoEntryIsNotEvicted() throws Exception {
        cache.put("a", "1");   // t1
        Thread.sleep(5);
        cache.put("b", "2");   // t2
        Thread.sleep(5);
        cache.put("c", "3");   // t3 -> triggers cleanup (size 3 > capacity 2)

        // Access 'a' to make it most-recently used
        assertEquals("1", cache.get("a"));

        // Wait for cleanup to happen
        TimeUnit.MILLISECONDS.sleep(CLEANUP_DELAY_MS * 3);

        // 'b' should be evicted because it is now the LRU
        assertNull(cache.get("b"));
        assertEquals("1", cache.get("a"));
        assertEquals("3", cache.get("c"));
    }

    // ----------------------------------------------------------------------
    //  Threaded behavior – ensure scheduler does not prevent GC (basic sanity)
    // ----------------------------------------------------------------------
    @Test
    public void schedulerRunsPeriodicallyWithoutThrowingExceptions() throws Exception {
        // The constructor already scheduled a periodic purge task.
        // We simply wait a couple of intervals and verify the cache is still functional.
        cache.put("k1", "v1");
        TimeUnit.MILLISECONDS.sleep(CLEANUP_DELAY_MS * 2);
        assertEquals("v1", cache.get("k1"));
    }

    // ----------------------------------------------------------------------
    //  Additional edge cases
    // ----------------------------------------------------------------------
    @Test
    public void putNullKeyAndValueWorks() {
        assertNull(cache.put(null, null));
        assertTrue(cache.containsKey(null));
        assertTrue(cache.containsValue(null));
        assertNull(cache.get(null));
    }

    @Test
    public void sizeReflectsCurrentNumberOfEntries() {
        assertEquals(0, cache.size());
        cache.put("k1", "v1");
        assertEquals(1, cache.size());
        cache.put("k2", "v2");
        assertEquals(2, cache.size());
        cache.remove("k1");
        assertEquals(1, cache.size());
    }

    @Test
    public void isEmptyReflectsCacheState() {
        assertTrue(cache.isEmpty());
        cache.put("k1", "v1");
        assertFalse(cache.isEmpty());
        cache.clear();
        assertTrue(cache.isEmpty());
    }
}
