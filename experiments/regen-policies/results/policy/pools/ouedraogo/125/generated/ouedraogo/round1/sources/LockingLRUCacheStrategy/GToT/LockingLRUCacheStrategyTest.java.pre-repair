package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategyTest {

    /* ----------------------------------------------------------------------
     *  Public method signatures extracted from LockingLRUCacheStrategy
     * ---------------------------------------------------------------------- */
    // Constructors
    // public LockingLRUCacheStrategy(int capacity)

    // Map interface methods
    // public V get(Object key)
    // public V put(K key, V value)
    // public void putAll(Map<? extends K, ? extends V> m)
    // public V remove(Object key)
    // public void clear()
    // public int size()
    // public boolean isEmpty()
    // public boolean containsKey(Object key)
    // public boolean containsValue(Object value)
    // public Set<Map.Entry<K, V>> entrySet()
    // public Set<K> keySet()
    // public Collection<V> values()
    // public boolean equals(Object o)
    // public int hashCode()
    // public String toString()

    /* ----------------------------------------------------------------------
     *  Basic functionality tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testConstructorAndBasicPutGet() {
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(5);
        assertTrue(cache.isEmpty());
        assertEquals(0, cache.size());

        // put a new entry, expect null previous value
        assertNull(cache.put("one", 1));
        assertEquals(Integer.valueOf(1), cache.get("one"));
        assertFalse(cache.isEmpty());
        assertEquals(1, cache.size());

        // update existing entry, expect previous value returned
        assertEquals(Integer.valueOf(1), cache.put("one", 10));
        assertEquals(Integer.valueOf(10), cache.get("one"));
    }

    @Test
    public void testNullKeyAndNullValue() {
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(3);
        // null key
        cache.put(null, "nullKey");
        assertEquals("nullKey", cache.get(null));
        assertTrue(cache.containsKey(null));

        // null value
        cache.put("nullValue", null);
        assertTrue(cache.containsKey("nullValue"));
        assertNull(cache.get("nullValue"));
        assertTrue(cache.containsValue(null));
    }

    @Test
    public void testCapacityEviction() {
        LockingLRUCacheStrategy<Integer, String> cache = new LockingLRUCacheStrategy<>(3);
        cache.put(1, "A");
        cache.put(2, "B");
        cache.put(3, "C");
        // Access 1 to make it most-recently used
        cache.get(1);
        // Adding fourth entry should evict least-recently used (which is 2)
        cache.put(4, "D");

        assertNull(cache.get(2));
        assertEquals("A", cache.get(1));
        assertEquals("C", cache.get(3));
        assertEquals("D", cache.get(4));
        assertEquals(3, cache.size());
    }

    @Test
    public void testRemoveAndClear() {
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(2);
        cache.put("a", "A");
        cache.put("b", "B");
        assertEquals("A", cache.remove("a"));
        assertNull(cache.remove("nonexistent"));
        assertEquals(1, cache.size());

        cache.clear();
        assertTrue(cache.isEmpty());
        assertEquals(0, cache.size());
    }

    @Test
    public void testContainsMethods() {
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(2);
        cache.put("x", 100);
        cache.put("y", null);
        assertTrue(cache.containsKey("x"));
        assertTrue(cache.containsKey("y"));
        assertFalse(cache.containsKey("z"));

        assertTrue(cache.containsValue(100));
        assertTrue(cache.containsValue(null));
        assertFalse(cache.containsValue(999));
    }

    @Test
    public void testEntrySetKeySetValuesOrder() {
        LockingLRUCacheStrategy<Integer, String> cache = new LockingLRUCacheStrategy<>(5);
        cache.put(1, "one");
        cache.put(2, "two");
        cache.put(3, "three");

        // Access 2 to move it to head
        cache.get(2);

        // Expected LRU order: 2,3,1 (most recent first)
        List<Integer> expectedKeys = Arrays.asList(2, 3, 1);
        List<String> expectedValues = Arrays.asList("two", "three", "one");

        // entrySet
        List<Integer> entryKeys = new ArrayList<>();
        List<String> entryValues = new ArrayList<>();
        for (Map.Entry<Integer, String> e : cache.entrySet()) {
            entryKeys.add(e.getKey());
            entryValues.add(e.getValue());
        }
        assertEquals(expectedKeys, entryKeys);
        assertEquals(expectedValues, entryValues);

        // keySet
        assertEquals(new LinkedHashSet<>(expectedKeys), cache.keySet());

        // values
        assertEquals(new ArrayList<>(expectedValues), new ArrayList<>(cache.values()));
    }

    @Test
    public void testEqualsAndHashCode() {
        LockingLRUCacheStrategy<String, Integer> cache1 = new LockingLRUCacheStrategy<>(3);
        LockingLRUCacheStrategy<String, Integer> cache2 = new LockingLRUCacheStrategy<>(3);

        cache1.put("a", 1);
        cache1.put("b", 2);
        cache2.put("a", 1);
        cache2.put("b", 2);

        assertTrue(cache1.equals(cache2));
        assertEquals(cache1.hashCode(), cache2.hashCode());

        // Different order should still be equal because Map equality is order‑independent
        cache2.get("a"); // move "a" to head in cache2
        assertTrue(cache1.equals(cache2));
    }

    @Test
    public void testToStringAndSelfReferenceFormatting() {
        LockingLRUCacheStrategy<Object, Object> cache = new LockingLRUCacheStrategy<>(2);
        cache.put("key", "value");
        cache.put(cache, cache); // self‑reference as both key and value

        String s = cache.toString();
        // Should contain the normal entry and the placeholder for self reference
        assertTrue(s.contains("key=value"));
        assertTrue(s.contains("(this Collection)"));
        // Ensure braces are correctly placed
        assertTrue(s.startsWith("{") && s.endsWith("}"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testNegativeCapacityThrows() {
        new LockingLRUCacheStrategy<>(-1);
    }

    @Test(expected = NullPointerException.class)
    public void testPutAllNullMapThrows() {
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(2);
        cache.putAll(null);
    }

    @Test
    public void testPutAllFunctionality() {
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(5);
        Map<String, Integer> source = new HashMap<>();
        source.put("a", 1);
        source.put("b", 2);
        source.put("c", 3);
        cache.putAll(source);

        assertEquals(3, cache.size());
        assertEquals(Integer.valueOf(1), cache.get("a"));
        assertEquals(Integer.valueOf(2), cache.get("b"));
        assertEquals(Integer.valueOf(3), cache.get("c"));
    }

    /* ----------------------------------------------------------------------
     *  Edge‑case tests for internal lock‑behaviour (non‑blocking tryLock)
     * ---------------------------------------------------------------------- */
    @Test
    public void testGetDoesNotBlockWhenLockUnavailable() throws InterruptedException {
        final LockingLRUCacheStrategy<Integer, String> cache = new LockingLRUCacheStrategy<>(2);
        cache.put(1, "one");
        cache.put(2, "two");

        // Acquire the lock in another thread and hold it
        Thread locker = new Thread(() -> {
            cache.lock.lock(); // direct lock access (package‑private) works because test is in same package
            try {
                // Hold lock for a short period
                try { Thread.sleep(200); } catch (InterruptedException ignored) {}
            } finally {
                cache.lock.unlock();
            }
        });
        locker.start();
        // Ensure locker has acquired the lock
        Thread.sleep(50);

        // During lock hold, get() should still return the value (but may not move node)
        long start = System.nanoTime();
        String val = cache.get(1);
        long duration = System.nanoTime() - start;
        assertEquals("one", val);
        // Ensure get returned quickly (i.e., did not block waiting for the lock)
        assertTrue("get() blocked unexpectedly", duration < 50_000_000L); // <50 ms

        locker.join();
    }
}
