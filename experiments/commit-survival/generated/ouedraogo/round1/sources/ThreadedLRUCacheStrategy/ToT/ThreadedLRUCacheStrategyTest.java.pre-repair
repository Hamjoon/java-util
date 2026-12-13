package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import com.cedarsoftware.util.ConcurrentSet;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategyTest {

    private static final int CAPACITY = 2;
    private static final int CLEANUP_DELAY = 50; // milliseconds (>=10)

    private ThreadedLRUCacheStrategy<String, String> cache;

    @Before
    public void setUp() {
        cache = new ThreadedLRUCacheStrategy<>(CAPACITY, CLEANUP_DELAY);
    }

    @AfterClass
    public static void tearDownClass() {
        // Shut down the shared scheduler to avoid thread‑leak warnings in the test runner
        ThreadedLRUCacheStrategy.shutdown();
    }

    /* --------------------------------------------------------------------- */
    /* Constructor validation                                                */
    /* --------------------------------------------------------------------- */
    @Test(expected = IllegalArgumentException.class)
    public void testConstructorRejectsZeroCapacity() {
        new ThreadedLRUCacheStrategy<>(0, CLEANUP_DELAY);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorRejectsNegativeCapacity() {
        new ThreadedLRUCacheStrategy<>(-5, CLEANUP_DELAY);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorRejectsTooSmallDelay() {
        new ThreadedLRUCacheStrategy<>(CAPACITY, 5);
    }

    /* --------------------------------------------------------------------- */
    /* Basic put / get / remove semantics                                    */
    /* --------------------------------------------------------------------- */
    @Test
    public void testPutAndGetSimple() {
        assertNull(cache.put("A", "Alpha"));
        assertEquals("Alpha", cache.get("A"));
        assertEquals(1, cache.size());

        // replace existing key – should return old value
        assertEquals("Alpha", cache.put("A", "Beta"));
        assertEquals("Beta", cache.get("A"));
        assertEquals(1, cache.size());
    }

    @Test
    public void testRemoveReturnsValue() {
        cache.put("X", "x-ray");
        assertEquals("x-ray", cache.remove("X"));
        assertNull(cache.get("X"));
        assertEquals(0, cache.size());
    }

    @Test
    public void testPutAllAndIsEmpty() {
        assertTrue(cache.isEmpty());
        Map<String, String> map = new HashMap<>();
        map.put("K1", "V1");
        map.put("K2", "V2");
        cache.putAll(map);
        assertEquals(2, cache.size());
        assertFalse(cache.isEmpty());
        assertEquals("V1", cache.get("K1"));
        assertEquals("V2", cache.get("K2"));
    }

    /* --------------------------------------------------------------------- */
    /* Null handling                                                         */
    /* --------------------------------------------------------------------- */
    @Test
    public void testNullKeyAndValueAllowed() {
        cache.put(null, "nullKey");
        cache.put("nullValue", null);
        assertEquals("nullKey", cache.get(null));
        assertNull(cache.get("nullValue"));
        assertTrue(cache.containsKey(null));
        assertTrue(cache.containsValue(null));
    }

    /* --------------------------------------------------------------------- */
    /* LRU eviction behavior                                                 */
    /* --------------------------------------------------------------------- */
    @Test
    public void testLeastRecentlyUsedIsEvicted() throws Exception {
        // Insert three entries; capacity is 2, so one must be evicted after cleanup
        cache.put("first", "1");
        Thread.sleep(10); // ensure timestamp difference
        cache.put("second", "2");
        Thread.sleep(10);
        cache.put("third", "3"); // triggers immediate cleanup schedule

        // Wait for the scheduled cleanup to run (twice the delay to be safe)
        Thread.sleep(CLEANUP_DELAY * 3);

        // The "first" entry should be gone, "second" and "third" should remain
        assertNull(cache.get("first"));
        assertEquals("2", cache.get("second"));
        assertEquals("3", cache.get("third"));
        assertEquals(CAPACITY, cache.size());
    }

    @Test
    public void testAccessUpdatesTimestampPreventsEviction() throws Exception {
        cache.put("old", "oldValue");
        cache.put("young", "youngValue");

        // Access "old" to update its timestamp
        assertEquals("oldValue", cache.get("old"));
        Thread.sleep(10);
        cache.put("new", "newValue"); // exceeds capacity, schedule cleanup

        // Wait for cleanup
        Thread.sleep(CLEANUP_DELAY * 3);

        // "young" should be evicted because "old" was accessed
        assertNull(cache.get("young"));
        assertEquals("oldValue", cache.get("old"));
        assertEquals("newValue", cache.get("new"));
    }

    /* --------------------------------------------------------------------- */
    /* Collection view immutability                                          */
    /* --------------------------------------------------------------------- */
    @Test
    public void testEntrySetIsUnmodifiable() {
        cache.put("a", "1");
        Set<Map.Entry<String, String>> entrySet = cache.entrySet();
        assertEquals(1, entrySet.size());

        // Attempt to modify should throw UnsupportedOperationException
        try {
            entrySet.iterator().next().setValue("2");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {
        }

        try {
            entrySet.add(new AbstractMap.SimpleEntry<>("b", "2"));
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {
        }
    }

    @Test
    public void testKeySetAndValuesAreUnmodifiable() {
        cache.put("k1", "v1");
        Set<String> keys = cache.keySet();
        Collection<String> values = cache.values();

        assertEquals(Collections.singleton("k1"), keys);
        assertEquals(Collections.singleton("v1"), values);

        try {
            keys.add("k2");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {
        }

        try {
            values.add("v2");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {
        }
    }

    /* --------------------------------------------------------------------- */
    /* containsKey / containsValue                                           */
    /* --------------------------------------------------------------------- */
    @Test
    public void testContainsKeyAndValue() {
        cache.put("key", "value");
        assertTrue(cache.containsKey("key"));
        assertTrue(cache.containsValue("value"));
        assertFalse(cache.containsKey("missing"));
        assertFalse(cache.containsValue("missing"));
    }

    /* --------------------------------------------------------------------- */
    /* equals and hashCode                                                   */
    /* --------------------------------------------------------------------- */
    @Test
    public void testEqualsAndHashCodeAgainstStandardMap() {
        Map<String, String> stdMap = new HashMap<>();
        stdMap.put("x", "1");
        stdMap.put("y", "2");

        cache.putAll(stdMap);

        // Equality with a normal map should hold
        assertTrue(cache.equals(stdMap));
        assertTrue(stdMap.equals(cache));

        // Hash codes should be equal
        assertEquals(stdMap.hashCode(), cache.hashCode());
    }

    @Test
    public void testEqualsHandlesSelfReferencePlaceholder() {
        cache.put("self", null);
        cache.put("map", null);
        // Insert the cache itself as a value
        cache.put("ref", (String) null); // placeholder to keep type safety
        // Use raw type to store the map itself
        @SuppressWarnings("unchecked")
        ThreadedLRUCacheStrategy<String, Object> rawCache = (ThreadedLRUCacheStrategy) cache;
        rawCache.put("selfRef", rawCache);

        String s = rawCache.toString();
        assertTrue("toString should contain placeholder for self reference",
                s.contains("(this Map)"));
        assertTrue(s.contains("selfRef"));
    }

    /* --------------------------------------------------------------------- */
    /* toString formatting                                                    */
    /* --------------------------------------------------------------------- */
    @Test
    public void testToStringFormatting() {
        cache.put("a", "1");
        cache.put("b", null);
        String result = cache.toString();

        // Order is not guaranteed – just check that both entries appear correctly
        assertTrue(result.startsWith("{"));
        assertTrue(result.endsWith("}"));
        assertTrue(result.contains("a=1"));
        assertTrue(result.contains("b=null"));
    }

    /* --------------------------------------------------------------------- */
    /* clear operation                                                       */
    /* --------------------------------------------------------------------- */
    @Test
    public void testClearEmptiesCache() {
        cache.put("one", "1");
        cache.put("two", "2");
        assertEquals(2, cache.size());

        cache.clear();
        assertEquals(0, cache.size());
        assertTrue(cache.isEmpty());
        assertFalse(cache.containsKey("one"));
    }

    /* --------------------------------------------------------------------- */
    /* size and isEmpty after various operations                             */
    /* --------------------------------------------------------------------- */
    @Test
    public void testSizeAndIsEmptyTransitions() {
        assertTrue(cache.isEmpty());
        assertEquals(0, cache.size());

        cache.put("k", "v");
        assertFalse(cache.isEmpty());
        assertEquals(1, cache.size());

        cache.remove("k");
        assertTrue(cache.isEmpty());
        assertEquals(0, cache.size());
    }
}
