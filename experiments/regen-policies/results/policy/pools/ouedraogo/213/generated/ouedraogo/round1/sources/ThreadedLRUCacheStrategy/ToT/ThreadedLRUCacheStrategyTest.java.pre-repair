package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import com.cedarsoftware.util.ConcurrentSet;
import com.cedarsoftware.util.MapUtilities;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.AbstractMap;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.Collection;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ThreadedLRUCacheStrategyTest {

    private ThreadedLRUCacheStrategy<String, String> cache;
    private static final int CAPACITY = 2;
    private static final int CLEANUP_DELAY = 20; // ms – small enough for fast tests

    @Before
    public void setUp() {
        // a fresh cache for each test
        cache = new ThreadedLRUCacheStrategy<>(CAPACITY, CLEANUP_DELAY);
    }

    @After
    public void tearDown() {
        // make sure the scheduler does not keep references that could interfere with other tests
        cache.clear();
    }

    /* -------------------------------------------------
     * Constructor validation
     * ------------------------------------------------- */
    @Test(expected = IllegalArgumentException.class)
    public void ctorRejectsZeroCapacity() {
        new ThreadedLRUCacheStrategy<>(0, 100);
    }

    @Test(expected = IllegalArgumentException.class)
    public void ctorRejectsNegativeCapacity() {
        new ThreadedLRUCacheStrategy<>(-5, 100);
    }

    @Test(expected = IllegalArgumentException.class)
    public void ctorRejectsTooSmallCleanupDelay() {
        new ThreadedLRUCacheStrategy<>(5, 5);
    }

    /* -------------------------------------------------
     * Basic Map contract (size, isEmpty, clear)
     * ------------------------------------------------- */
    @Test
    public void sizeAndIsEmptyBehaveCorrectly() {
        assertTrue(cache.isEmpty());
        assertEquals(0, cache.size());

        cache.put("k1", "v1");
        assertFalse(cache.isEmpty());
        assertEquals(1, cache.size());

        cache.clear();
        assertTrue(cache.isEmpty());
        assertEquals(0, cache.size());
    }

    /* -------------------------------------------------
     * getCapacity
     * ------------------------------------------------- */
    @Test
    public void getCapacityReturnsConfiguredValue() {
        assertEquals(CAPACITY, cache.getCapacity());
    }

    /* -------------------------------------------------
     * put and get (including null handling)
     * ------------------------------------------------- */
    @Test
    public void putAndGetWorkForNormalAndNullKeysAndValues() {
        assertNull(cache.put("a", "A"));               // first insertion returns null
        assertEquals("A", cache.get("a"));            // retrieve normal value

        assertNull(cache.put(null, "nullKey"));        // null key accepted
        assertEquals("nullKey", cache.get(null));

        assertNull(cache.put("nullVal", null));        // null value accepted
        assertNull(cache.get("nullVal"));

        // overwrite existing key – old value returned, timestamp refreshed
        assertEquals("A", cache.put("a", "A2"));
        assertEquals("A2", cache.get("a"));
    }

    /* -------------------------------------------------
     * LRU eviction behaviour
     * ------------------------------------------------- */
    @Test
    public void leastRecentlyUsedEntryIsEvictedWhenCapacityExceeded() throws InterruptedException {
        // capacity = 2, delay = 20ms
        cache.put("first", "1");               // put entry 1
        cache.put("second", "2");              // put entry 2
        // make "first" most recently used
        assertEquals("1", cache.get("first"));

        // now add a third entry – size becomes 3 > capacity, cleanup scheduled
        cache.put("third", "3");

        // wait long enough for the scheduled cleanup to run
        Thread.sleep(CLEANUP_DELAY * 3);

        // "second" should have been evicted (it was the LRU)
        assertNull(cache.get("second"));
        assertEquals("1", cache.get("first"));
        assertEquals("3", cache.get("third"));
        assertEquals(2, cache.size());
    }

    /* -------------------------------------------------
     * containsKey / containsValue
     * ------------------------------------------------- */
    @Test
    public void containsKeyAndContainsValueWorkIncludingNulls() {
        cache.put("k1", "v1");
        cache.put(null, "nullKey");
        cache.put("nullVal", null);

        assertTrue(cache.containsKey("k1"));
        assertTrue(cache.containsKey(null));
        assertFalse(cache.containsKey("missing"));

        assertTrue(cache.containsValue("v1"));
        assertTrue(cache.containsValue(null));
        assertFalse(cache.containsValue("missing"));
    }

    /* -------------------------------------------------
     * remove
     * ------------------------------------------------- */
    @Test
    public void removeReturnsPreviousValueAndDeletesEntry() {
        cache.put("x", "X");
        cache.put("y", "Y");

        assertEquals("X", cache.remove("x"));
        assertNull(cache.get("x"));
        assertEquals(1, cache.size());

        // removing non‑existent key returns null
        assertNull(cache.remove("z"));
    }

    /* -------------------------------------------------
     * putAll
     * ------------------------------------------------- */
    @Test
    public void putAllCopiesAllEntries() {
        Map<String, String> source = new HashMap<>();
        source.put("a", "A");
        source.put("b", "B");
        source.put("c", "C");

        cache.putAll(source);
        assertEquals(3, cache.size());
        assertEquals("A", cache.get("a"));
        assertEquals("B", cache.get("b"));
        assertEquals("C", cache.get("c"));
    }

    /* -------------------------------------------------
     * entrySet, keySet, values – unmodifiable views
     * ------------------------------------------------- */
    @Test
    public void entrySetKeySetAndValuesAreUnmodifiableAndReflectCurrentState() {
        cache.put("one", "1");
        cache.put("two", "2");

        Set<Map.Entry<String, String>> entries = cache.entrySet();
        Set<String> keys = cache.keySet();
        Collection<String> values = cache.values();

        // content matches
        assertThat(entries, containsInAnyOrder(
                new AbstractMap.SimpleEntry<>("one", "1"),
                new AbstractMap.SimpleEntry<>("two", "2")
        ));
        assertThat(keys, containsInAnyOrder("one", "two"));
        assertThat(values, containsInAnyOrder("1", "2"));

        // attempts to modify throw UnsupportedOperationException
        try {
            entries.clear();
            fail("Expected UnsupportedOperationException on entrySet.clear()");
        } catch (UnsupportedOperationException ignored) {}

        try {
            keys.remove("one");
            fail("Expected UnsupportedOperationException on keySet.remove()");
        } catch (UnsupportedOperationException ignored) {}

        try {
            values.add("3");
            fail("Expected UnsupportedOperationException on values.add()");
        } catch (UnsupportedOperationException ignored) {}

        // after modifying the cache directly, the views reflect the change
        cache.put("three", "3");
        assertThat(keys, hasItem("three"));
        assertThat(values, hasItem("3"));
        assertThat(entries, hasItem(new AbstractMap.SimpleEntry<>("three", "3")));
    }

    /* -------------------------------------------------
     * equals and hashCode – should be consistent with a standard Map
     * ------------------------------------------------- */
    @Test
    public void equalsAndHashCodeMatchStandardMapSemantics() {
        Map<String, String> reference = new HashMap<>();
        reference.put("alpha", "A");
        reference.put("beta", "B");

        cache.putAll(reference);

        // equals with a regular map
        assertTrue(cache.equals(reference));
        assertTrue(reference.equals(cache));

        // hashCode must be the same as the reference map's hash code
        assertEquals(reference.hashCode(), cache.hashCode());

        // inequality when a different entry is present
        cache.put("gamma", "G");
        assertFalse(cache.equals(reference));
    }

    /* -------------------------------------------------
     * toString – delegates to MapUtilities.mapToString
     * ------------------------------------------------- */
    @Test
    public void toStringContainsAllEntries() {
        cache.put("k1", "v1");
        cache.put("k2", "v2");
        String s = cache.toString();

        // The exact format is defined by MapUtilities.mapToString, but we can verify that it
        // contains the keys and values and looks like a map representation.
        assertNotNull(s);
        assertThat(s, allOf(containsString("k1"), containsString("v1"),
                           containsString("k2"), containsString("v2")));
        assertThat(s, startsWith("{"));
        assertThat(s, endsWith("}"));
    }

    /* -------------------------------------------------
     * Stress test of rapid puts exceeding capacity repeatedly
     * ------------------------------------------------- */
    @Test
    public void rapidPutsTriggerMultipleCleanupsAndStayWithinCapacity() throws InterruptedException {
        // Insert many entries quickly; the cleanup task should keep the size at CAPACITY
        for (int i = 0; i < 10; i++) {
            cache.put("key" + i, "val" + i);
        }

        // Give the scheduler a moment to perform cleanups
        Thread.sleep(CLEANUP_DELAY * 5);

        assertEquals(CAPACITY, cache.size());

        // The remaining entries should be the most recently used ones
        for (int i = 8; i < 10; i++) {
            assertEquals("val" + i, cache.get("key" + i));
        }
    }
}
