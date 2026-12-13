package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategyTest {

    /* -------------------------------------------------
     *  Public API extracted from LockingLRUCacheStrategy
     * -------------------------------------------------
     *
     * public LockingLRUCacheStrategy(int capacity)
     *
     * public V get(Object key)
     * public V put(K key, V value)
     * public void putAll(Map<? extends K, ? extends V> m)
     * public V remove(Object key)
     * public void clear()
     * public int size()
     * public boolean isEmpty()
     * public boolean containsKey(Object key)
     * public boolean containsValue(Object value)
     * public Set<Map.Entry<K, V>> entrySet()
     * public Set<K> keySet()
     * public Collection<V> values()
     * public boolean equals(Object o)
     * public String toString()
     * public int hashCode()
     */

    /* -------------------------------------------------
     *  Basic functionality tests
     * ------------------------------------------------- */

    @Test
    public void testPutAndGetSimple() {
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(5);
        assertNull(cache.put("a", "alpha"));
        assertEquals("alpha", cache.get("a"));
        assertEquals(1, cache.size());
    }

    @Test
    public void testOverwriteUpdatesValueAndOrder() {
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(3);
        cache.put("x", "1");
        cache.put("y", "2");
        cache.put("z", "3"); // cache is now full: order x,y,z (x most recent? actually head is most recent)
        // Access "x" to make it most recent
        assertEquals("1", cache.get("x"));
        // Overwrite "y"
        cache.put("y", "22");
        // Verify new value
        assertEquals("22", cache.get("y"));
        // Verify size unchanged
        assertEquals(3, cache.size());
    }

    @Test
    public void testEvictionWhenCapacityExceeded() {
        LockingLRUCacheStrategy<Integer, String> cache = new LockingLRUCacheStrategy<>(2);
        cache.put(1, "one");
        cache.put(2, "two");
        // At this point cache is full, order: 2 (most recent),1
        cache.put(3, "three"); // should evict least recently used (1)
        assertNull(cache.get(1));
        assertEquals("two", cache.get(2));
        assertEquals("three", cache.get(3));
        assertEquals(2, cache.size());
    }

    @Test
    public void testNullKeyAndNullValueSupported() {
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(3);
        cache.put(null, "nullKey");
        cache.put("nullValue", null);
        assertEquals("nullKey", cache.get(null));
        assertNull(cache.get("nullValue"));
        assertTrue(cache.containsKey(null));
        assertTrue(cache.containsValue(null));
    }

    @Test
    public void testClearEmptiesCache() {
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(3);
        cache.put("a", 1);
        cache.put("b", 2);
        cache.clear();
        assertTrue(cache.isEmpty());
        assertEquals(0, cache.size());
        assertFalse(cache.containsKey("a"));
    }

    @Test
    public void testContainsKeyAndContainsValue() {
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(2);
        cache.put("k1", "v1");
        cache.put("k2", "v2");
        assertTrue(cache.containsKey("k1"));
        assertTrue(cache.containsValue("v2"));
        assertFalse(cache.containsKey("missing"));
        assertFalse(cache.containsValue("missing"));
    }

    @Test
    public void testEntrySetKeySetAndValuesOrder() {
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(3);
        cache.put("first", "1");
        cache.put("second", "2");
        cache.put("third", "3");
        // Access "first" to move it to head (most recent)
        cache.get("first");

        List<String> expectedKeys = Arrays.asList("first", "third", "second");
        List<String> actualKeys = new ArrayList<>(cache.keySet());
        assertEquals(expectedKeys, actualKeys);

        List<String> expectedValues = Arrays.asList("1", "3", "2");
        List<String> actualValues = new ArrayList<>(cache.values());
        assertEquals(expectedValues, actualValues);

        Set<Map.Entry<String, String>> entrySet = cache.entrySet();
        Iterator<Map.Entry<String, String>> it = entrySet.iterator();
        for (int i = 0; i < expectedKeys.size(); i++) {
            Map.Entry<String, String> e = it.next();
            assertEquals(expectedKeys.get(i), e.getKey());
            assertEquals(expectedValues.get(i), e.getValue());
        }
    }

    @Test
    public void testEqualsAndHashCodeAgainstStandardMap() {
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(5);
        cache.put("a", 1);
        cache.put("b", 2);
        cache.put("c", 3);

        Map<String, Integer> stdMap = new LinkedHashMap<>();
        stdMap.put("a", 1);
        stdMap.put("b", 2);
        stdMap.put("c", 3);

        assertTrue(cache.equals(stdMap));
        assertEquals(stdMap.hashCode(), cache.hashCode());

        // Change order in stdMap (LinkedHashMap preserves insertion order)
        stdMap.remove("a");
        stdMap.put("a", 1);
        // Now order differs; equals should be false because entrySet order matters
        assertFalse(cache.equals(stdMap));
    }

    @Test
    public void testToStringFormattingIncludingSelfReference() {
        LockingLRUCacheStrategy<Object, Object> cache = new LockingLRUCacheStrategy<>(2);
        cache.put("key", "value");
        cache.put(cache, cache); // self‑reference as both key and value
        String s = cache.toString();

        // Expected format: {key=value, (this Collection)=(this Collection)}
        assertTrue(s.startsWith("{"));
        assertTrue(s.endsWith("}"));
        assertTrue(s.contains("key=value"));
        assertTrue(s.contains("(this Collection)=(this Collection)"));
    }

    @Test
    public void testPutAllAddsAllEntriesAndRespectsCapacity() {
        LockingLRUCacheStrategy<Integer, String> cache = new LockingLRUCacheStrategy<>(3);
        Map<Integer, String> source = new HashMap<>();
        source.put(1, "one");
        source.put(2, "two");
        source.put(3, "three");
        source.put(4, "four"); // 4 entries, capacity 3

        cache.putAll(source);

        // After putAll, only the most recent three (according to insertion order) should remain.
        // Since putAll uses put() sequentially, the last three inserted are 2,3,4.
        assertNull(cache.get(1));
        assertEquals("two", cache.get(2));
        assertEquals("three", cache.get(3));
        assertEquals("four", cache.get(4));
        assertEquals(3, cache.size());
    }

    /* -------------------------------------------------
     *  Edge case tests
     * ------------------------------------------------- */

    @Test
    public void testZeroCapacityCacheAlwaysEvictsImmediately() {
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(0);
        cache.put("a", "alpha");
        assertNull(cache.get("a"));
        assertEquals(0, cache.size());

        cache.put(null, "nullKey");
        assertNull(cache.get(null));
        assertEquals(0, cache.size());
    }

    @Test
    public void testNegativeCapacityBehavesLikeZero() {
        // The class does not guard against negative capacity; the internal map will be created with that size.
        // The eviction logic uses `cache.size() > capacity`. With a negative capacity the condition is always true.
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(-1);
        cache.put("a", "alpha");
        // Because size (1) > -1, the newly added entry is immediately evicted.
        assertNull(cache.get("a"));
        assertEquals(0, cache.size());
    }

    @Test
    public void testRemoveDeletesEntryAndUpdatesOrder() {
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(3);
        cache.put("x", 1);
        cache.put("y", 2);
        cache.put("z", 3);
        // Remove middle entry
        Integer removed = cache.remove("y");
        assertEquals(Integer.valueOf(2), removed);
        assertFalse(cache.containsKey("y"));
        assertEquals(2, cache.size());

        // Ensure remaining order is as expected (most recent is "z")
        List<String> expected = Arrays.asList("z", "x");
        assertEquals(expected, new ArrayList<>(cache.keySet()));
    }

    @Test
    public void testGetDoesNotBlockWhenLockHeldByAnotherThread() throws Exception {
        final LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(2);
        cache.put("k1", "v1");
        cache.put("k2", "v2");

        // Acquire the internal lock in a separate thread and hold it
        Thread locker = new Thread(() -> {
            // Use reflection to acquire the private lock
            try {
                java.lang.reflect.Field lockField = LockingLRUCacheStrategy.class.getDeclaredField("lock");
                lockField.setAccessible(true);
                java.util.concurrent.locks.Lock lock = (java.util.concurrent.locks.Lock) lockField.get(cache);
                lock.lock();
                // Hold lock for a short period
                Thread.sleep(200);
                lock.unlock();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
        locker.start();
        // Ensure the other thread has time to acquire the lock
        Thread.sleep(50);

        // Now call get while the lock is held elsewhere.
        // The implementation uses tryLock, so it should return the value without waiting.
        long start = System.currentTimeMillis();
        String val = cache.get("k1");
        long duration = System.currentTimeMillis() - start;

        assertEquals("v1", val);
        // The call should return quickly (well under the 200 ms lock hold)
        assertTrue("get() should not block", duration < 100);
        locker.join();
    }

    /* -------------------------------------------------
     *  Additional sanity checks
     * ------------------------------------------------- */

    @Test
    public void testIsEmptyAndSizeConsistency() {
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(2);
        assertTrue(cache.isEmpty());
        assertEquals(0, cache.size());

        cache.put("a", "1");
        assertFalse(cache.isEmpty());
        assertEquals(1, cache.size());

        cache.remove("a");
        assertTrue(cache.isEmpty());
        assertEquals(0, cache.size());
    }

    @Test
    public void testHashCodeConsistencyAfterMutations() {
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(3);
        cache.put("a", 1);
        cache.put("b", 2);
        int hash1 = cache.hashCode();

        cache.put("c", 3);
        int hash2 = cache.hashCode();
        assertNotEquals(hash1, hash2);

        cache.remove("b");
        int hash3 = cache.hashCode();
        assertNotEquals(hash2, hash3);
    }
}
