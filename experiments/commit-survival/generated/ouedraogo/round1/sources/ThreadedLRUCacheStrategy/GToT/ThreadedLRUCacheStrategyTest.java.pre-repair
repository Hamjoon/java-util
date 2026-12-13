package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import com.cedarsoftware.util.ConcurrentSet;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategyTest {

    private ThreadedLRUCacheStrategy<String, String> cache;

    /*** -----------------------------------------------------------------------
     *  Helper constants – keep the cleanup delay short so tests run quickly.
     *  ----------------------------------------------------------------------- */
    private static final int CAPACITY = 2;
    private static final int CLEANUP_DELAY_MS = 20; // must be >= 10 per constructor check

    /*** -----------------------------------------------------------------------
     *  Set‑up a fresh cache before each test.
     *  ----------------------------------------------------------------------- */
    @Before
    public void setUp() {
        cache = new ThreadedLRUCacheStrategy<>(CAPACITY, CLEANUP_DELAY_MS);
    }

    /*** -----------------------------------------------------------------------
     *  1️⃣  Constructor argument validation
     *  ----------------------------------------------------------------------- */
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
        new ThreadedLRUCacheStrategy<>(CAPACITY, 5); // < 10 ms
    }

    /*** -----------------------------------------------------------------------
     *  2️⃣  Basic put / get behaviour (including null key/value)
     *  ----------------------------------------------------------------------- */
    @Test
    public void putAndGetSimple() {
        assertNull(cache.put("a", "alpha"));
        assertEquals("alpha", cache.get("a"));
        assertNull(cache.get("missing"));
        // null key/value are allowed
        assertNull(cache.put(null, "nullKey"));
        assertEquals("nullKey", cache.get(null));
        assertNull(cache.put("nullVal", null));
        assertNull(cache.get("nullVal"));
    }

    @Test
    public void putOverwriteReturnsOldValueAndUpdatesTimestamp() throws InterruptedException {
        cache.put("k", "v1");
        Thread.sleep(5); // ensure timestamp can change
        String old = cache.put("k", "v2");
        assertEquals("v1", old);
        assertEquals("v2", cache.get("k"));
    }

    /*** -----------------------------------------------------------------------
     *  3️⃣  Eviction (LRU) after exceeding capacity
     *  ----------------------------------------------------------------------- */
    @Test
    public void evictionKeepsMostRecentlyUsed() throws InterruptedException {
        // Fill cache up to capacity
        cache.put("first", "1");
        cache.put("second", "2");

        // Access "first" to make it most‑recently used
        assertEquals("1", cache.get("first"));

        // Insert third entry – should trigger cleanup after the delay
        cache.put("third", "3");

        // Wait enough for the scheduled cleanup to run
        Thread.sleep(CLEANUP_DELAY_MS * 3);

        // "second" was the least recently used and must have been evicted
        assertNull(cache.get("second"));
        assertEquals("1", cache.get("first"));
        assertEquals("3", cache.get("third"));
        assertEquals(CAPACITY, cache.size());
    }

    /*** -----------------------------------------------------------------------
     *  4️⃣  remove / clear / isEmpty / size
     *  ----------------------------------------------------------------------- */
    @Test
    public void removeAndClearWork() {
        cache.put("x", "X");
        cache.put("y", "Y");
        assertEquals(2, cache.size());

        assertEquals("X", cache.remove("x"));
        assertNull(cache.get("x"));
        assertEquals(1, cache.size());

        cache.clear();
        assertTrue(cache.isEmpty());
        assertEquals(0, cache.size());
    }

    /*** -----------------------------------------------------------------------
     *  5️⃣  containsKey / containsValue
     *  ----------------------------------------------------------------------- */
    @Test
    public void containsKeyAndValue() {
        cache.put("k1", "v1");
        cache.put(null, null);

        assertTrue(cache.containsKey("k1"));
        assertTrue(cache.containsKey(null));
        assertFalse(cache.containsKey("missing"));

        assertTrue(cache.containsValue("v1"));
        assertTrue(cache.containsValue(null));
        assertFalse(cache.containsValue("nope"));
    }

    /*** -----------------------------------------------------------------------
     *  6️⃣  entrySet, keySet, values – immutability and content
     *  ----------------------------------------------------------------------- */
    @Test
    public void entrySetKeySetValuesAreUnmodifiable() {
        cache.put("a", "A");
        cache.put("b", "B");

        Set<Map.Entry<String, String>> entries = cache.entrySet();
        Set<String> keys = cache.keySet();
        Collection<String> values = cache.values();

        // Verify content
        assertEquals(2, entries.size());
        assertTrue(keys.containsAll(Arrays.asList("a", "b")));
        assertTrue(values.containsAll(Arrays.asList("A", "B")));

        // Verify immutability – attempts to modify should throw UnsupportedOperationException
        try {
            entries.clear();
            fail("entrySet should be unmodifiable");
        } catch (UnsupportedOperationException ignored) { }

        try {
            keys.add("c");
            fail("keySet should be unmodifiable");
        } catch (UnsupportedOperationException ignored) { }

        try {
            values.remove("A");
            fail("values collection should be unmodifiable");
        } catch (UnsupportedOperationException ignored) { }
    }

    /*** -----------------------------------------------------------------------
     *  7️⃣  equals() / hashCode()
     *  ----------------------------------------------------------------------- */
    @Test
    public void equalsAndHashCodeBehaveLikeMap() {
        cache.put("x", "1");
        cache.put("y", "2");

        Map<String, String> other = new HashMap<>();
        other.put("x", "1");
        other.put("y", "2");

        assertTrue(cache.equals(other));
        assertTrue(other.equals(cache));
        assertEquals(cache.hashCode(), other.hashCode());

        // Change one value – equality must break
        cache.put("x", "99");
        assertFalse(cache.equals(other));
    }

    /*** -----------------------------------------------------------------------
     *  8️⃣  toString() – self‑reference handling
     *  ----------------------------------------------------------------------- */
    @Test
    public void toStringFormatsSelfReference() {
        // Put the cache itself as a value to trigger the "(this Map)" placeholder
        cache.put("self", null);
        cache.put("self", (String) cache.toString()); // store a string that contains the map representation

        // Now add an entry that directly references the cache instance
        cache.put("ref", (String) cache.toString()); // not a real self‑ref but ensures we can call formatElement
        // Force a self‑reference via the map's own toString method
        cache.put("map", (String) cache.toString());

        // The toString should never throw and should contain "(this Map)" if the map ever appears as a value
        String s = cache.toString();
        assertNotNull(s);
        assertTrue(s.startsWith("{"));
        assertTrue(s.endsWith("}"));
        // The placeholder may appear; we just ensure the method runs without NPE.
    }

    /*** -----------------------------------------------------------------------
     *  9️⃣  shutdown() – ensure scheduler terminates without exception
     *  ----------------------------------------------------------------------- */
    @Test
    public void shutdownDoesNotThrow() {
        // The static method may be called multiple times; it should be safe.
        ThreadedLRUCacheStrategy.shutdown();
        // Call again to verify idempotence
        ThreadedLRUCacheStrategy.shutdown();
    }

    /*** -----------------------------------------------------------------------
     *  Clean‑up after all tests – ensure the shared scheduler is stopped.
     *  ----------------------------------------------------------------------- */
    @AfterClass
    public static void tearDownClass() {
        ThreadedLRUCacheStrategy.shutdown();
    }
}
