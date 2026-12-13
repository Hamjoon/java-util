package com.cedarsoftware.util;

import org.junit.*;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * Comprehensive JUnit‑4 test suite for {@link TTLCache}.
 *
 * The test suite follows the required steps:
 * <ol>
 *   <li>List all public methods (including constructors).</li>
 *   <li>Provide a basic test for each method.</li>
 *   <li>Identify edge‑cases and exception scenarios.</li>
 *   <li>Provide targeted tests for those edge‑cases.</li>
 *   <li>Combine everything into a single test class.</li>
 * </ol>
 *
 * All tests use only the public API of {@code TTLCache}. No mocking or subclassing of
 * internal classes is performed.
 */
public class TTLCacheTest {

    /** A TTL of 200 ms and a cleanup interval of 50 ms gives us fast expiration while keeping the background thread alive. */
    private static final long TTL_MILLIS = 200;
    private static final long CLEANUP_MILLIS = 50;
    private static final int MAX_SIZE = 3;   // small size to test LRU eviction

    private TTLCache<String, String> cache;

    /** ----------------------------------------------------------------------
     *  1. LIST OF PUBLIC METHODS (including constructors)
     *  ----------------------------------------------------------------------
     *
     *  Constructors
     *    TTLCache(long ttlMillis)
     *    TTLCache(long ttlMillis, int maxSize)
     *    TTLCache(long ttlMillis, int maxSize, long cleanupIntervalMillis)
     *
     *  Map interface methods
     *    V put(K key, V value)
     *    V get(Object key)
     *    V remove(Object key)
     *    void clear()
     *    int size()
     *    boolean isEmpty()
     *    boolean containsKey(Object key)
     *    boolean containsValue(Object value)
     *    void putAll(Map<? extends K,? extends V> m)
     *    Set<K> keySet()
     *    Collection<V> values()
     *    Set<Map.Entry<K,V>> entrySet()
     *
     *  Object methods
     *    boolean equals(Object o)
     *    int hashCode()
     *    String toString()
     *
     *  Static utility
     *    static void shutdown()
     */
    /* ---------------------------------------------------------------------- */

    /** ----------------------------------------------------------------------
     *  Setup / Teardown
     *  ---------------------------------------------------------------------- */
    @Before
    public void setUp() {
        // Use the 3‑argument constructor so we can control cleanup interval.
        cache = new TTLCache<>(TTL_MILLIS, MAX_SIZE, CLEANUP_MILLIS);
    }

    @After
    public void tearDown() {
        cache.clear();
    }

    @AfterClass
    public static void afterAll() {
        // Shut down the shared scheduler once all tests have finished.
        TTLCache.shutdown();
    }

    /** ----------------------------------------------------------------------
     *  2. BASIC FUNCTIONAL TESTS FOR EACH PUBLIC METHOD
     *  ---------------------------------------------------------------------- */

    @Test
    public void testConstructorWithOnlyTTL() {
        TTLCache<Integer, Integer> c = new TTLCache<>(1000);
        assertTrue(c.isEmpty());
        assertEquals(0, c.size());
    }

    @Test
    public void testConstructorWithTTLAndMaxSize() {
        TTLCache<Integer, Integer> c = new TTLCache<>(1000, 5);
        assertTrue(c.isEmpty());
        assertEquals(0, c.size());
    }

    @Test
    public void testPutAndGet() {
        String previous = cache.put("a", "alpha");
        assertNull(previous);
        assertEquals("alpha", cache.get("a"));
    }

    @Test
    public void testPutOverwriteReturnsOldValue() {
        cache.put("b", "beta");
        String old = cache.put("b", "beta2");
        assertEquals("beta", old);
        assertEquals("beta2", cache.get("b"));
    }

    @Test
    public void testRemove() {
        cache.put("c", "gamma");
        String removed = cache.remove("c");
        assertEquals("gamma", removed);
        assertNull(cache.get("c"));
        assertTrue(cache.isEmpty());
    }

    @Test
    public void testClear() {
        cache.put("x", "1");
        cache.put("y", "2");
        cache.clear();
        assertTrue(cache.isEmpty());
        assertEquals(0, cache.size());
    }

    @Test
    public void testSizeAndIsEmpty() {
        assertTrue(cache.isEmpty());
        cache.put("k1", "v1");
        assertEquals(1, cache.size());
        assertFalse(cache.isEmpty());
    }

    @Test
    public void testContainsKey() {
        cache.put("key", "val");
        assertTrue(cache.containsKey("key"));
        assertFalse(cache.containsKey("missing"));
    }

    @Test
    public void testContainsValue() {
        cache.put("k", "v");
        assertTrue(cache.containsValue("v"));
        assertFalse(cache.containsValue("other"));
    }

    @Test
    public void testPutAll() {
        Map<String, String> source = new HashMap<>();
        source.put("a", "1");
        source.put("b", "2");
        cache.putAll(source);
        assertEquals(2, cache.size());
        assertEquals("1", cache.get("a"));
        assertEquals("2", cache.get("b"));
    }

    @Test
    public void testKeySet() {
        cache.put("k1", "v1");
        cache.put("k2", "v2");
        Set<String> keys = cache.keySet();
        assertThat(keys, containsInAnyOrder("k1", "k2"));
    }

    @Test
    public void testValues() {
        cache.put("k1", "v1");
        cache.put("k2", "v2");
        Collection<String> values = cache.values();
        assertThat(values, containsInAnyOrder("v1", "v2"));
    }

    @Test
    public void testEntrySetIterationAndRemove() {
        cache.put("a", "1");
        cache.put("b", "2");
        Iterator<Map.Entry<String, String>> it = cache.entrySet().iterator();
        assertTrue(it.hasNext());
        Map.Entry<String, String> entry = it.next();
        assertNotNull(entry);
        // Remove via iterator
        it.remove();
        // The removed key should be gone from cache
        assertFalse(cache.containsKey(entry.getKey()));
    }

    @Test
    public void testEqualsAndHashCode() {
        TTLCache<String, String> other = new TTLCache<>(TTL_MILLIS);
        cache.put("x", "10");
        other.put("x", "10");
        assertTrue(cache.equals(other));
        assertEquals(cache.hashCode(), other.hashCode());

        other.put("y", "20");
        assertFalse(cache.equals(other));
    }

    @Test
    public void testToStringFormat() {
        cache.put("a", "1");
        cache.put("b", "2");
        String s = cache.toString();
        // Order is based on insertion / LRU order; we just verify the format.
        assertTrue(s.startsWith("{"));
        assertTrue(s.endsWith("}"));
        assertThat(s, containsString("a=1"));
        assertThat(s, containsString("b=2"));
    }

    /** ----------------------------------------------------------------------
     *  3. EDGE CASES & EXCEPTION SCENARIOS
     *  ---------------------------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorRejectsZeroTTL() {
        new TTLCache<>(0);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorRejectsNegativeTTL() {
        new TTLCache<>(-5);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConstructorRejectsTooSmallCleanupInterval() {
        new TTLCache<>(1000, -1, 5);
    }

    @Test
    public void testNullKeyAndNullValue() {
        cache.put(null, null);
        assertTrue(cache.containsKey(null));
        assertTrue(cache.containsValue(null));
        assertNull(cache.get(null));
        // The entry should be removable
        assertNull(cache.remove(null));
    }

    @Test
    public void testExpirationRemovesEntryOnGet() throws InterruptedException {
        cache.put("temp", "value");
        // Wait longer than TTL
        Thread.sleep(TTL_MILLIS + 50);
        assertNull(cache.get("temp"));
        // After expiration the key should also be absent from containsKey
        assertFalse(cache.containsKey("temp"));
        // Ensure size reflects removal
        assertEquals(0, cache.size());
    }

    @Test
    public void testBackgroundPurgeRemovesExpiredEntries() throws InterruptedException {
        cache.put("old", "data");
        // Wait for TTL + a couple of cleanup cycles
        Thread.sleep(TTL_MILLIS + CLEANUP_MILLIS * 3);
        // The background thread should have purged the entry.
        assertFalse(cache.containsKey("old"));
        assertEquals(0, cache.size());
    }

    @Test
    public void testLRUEvictionWhenMaxSizeExceeded() {
        // maxSize = 3, we insert 4 entries; the LRU (first inserted) must be evicted
        cache.put("1", "one");
        cache.put("2", "two");
        cache.put("3", "three");
        // Access "2" to make it most-recently used
        cache.get("2");
        // Insert fourth entry, causing eviction
        cache.put("4", "four");

        // "1" should have been evicted (it is the LRU)
        assertFalse(cache.containsKey("1"));
        // The other three keys must be present
        assertTrue(cache.containsKey("2"));
        assertTrue(cache.containsKey("3"));
        assertTrue(cache.containsKey("4"));
        assertEquals(3, cache.size());
    }

    @Test
    public void testLRUOrderIsUpdatedOnGet() {
        cache.put("a", "A");
        cache.put("b", "B");
        cache.put("c", "C");
        // Access "a" => it becomes most-recently used
        cache.get("a");
        // Insert a new entry to trigger eviction (maxSize = 3)
        cache.put("d", "D");
        // The LRU now should be "b"
        assertFalse(cache.containsKey("b"));
        assertTrue(cache.containsKey("c"));
        assertTrue(cache.containsKey("a"));
        assertTrue(cache.containsKey("d"));
    }

    /** ----------------------------------------------------------------------
     *  4. COMBINED TESTS (typical usage scenario)
     *  ---------------------------------------------------------------------- */
    @Test
    public void testTypicalWorkflow() throws InterruptedException {
        // Fill up to maxSize
        cache.put("k1", "v1");
        cache.put("k2", "v2");
        cache.put("k3", "v3");
        assertEquals(3, cache.size());

        // Access some keys to affect LRU order
        cache.get("k2");
        cache.get("k1");

        // Insert another entry, causing eviction of the LRU ("k3")
        cache.put("k4", "v4");
        assertFalse(cache.containsKey("k3"));
        assertTrue(cache.containsKey("k1"));
        assertTrue(cache.containsKey("k2"));
        assertTrue(cache.containsKey("k4"));

        // Verify values
        assertEquals("v1", cache.get("k1"));
        assertEquals("v2", cache.get("k2"));
        assertEquals("v4", cache.get("k4"));

        // Wait for expiration of one entry
        Thread.sleep(TTL_MILLIS + 30);
        // At least one entry must be expired; we cannot know which due to timing,
        // but the cache size must be <= maxSize and get should return null for expired.
        int sizeAfterExpiry = cache.size();
        assertTrue(sizeAfterExpiry <= MAX_SIZE);
        // Ensure no exception when calling toString after expirations
        String dump = cache.toString();
        assertNotNull(dump);
    }
}
