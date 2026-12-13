package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.locks.Lock;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class LockingLRUCacheStrategyTest {

    @Test
    public void testPutAndGetBasicFunctionality() {
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(5);
        assertNull(cache.put("a", 1));
        assertNull(cache.put("b", 2));
        assertEquals(Integer.valueOf(1), cache.get("a"));
        assertEquals(Integer.valueOf(2), cache.get("b"));
        assertEquals(2, cache.size());
    }

    @Test
    public void testUpdateExistingKeyMovesToHead() {
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(3);
        cache.put("one", "1");
        cache.put("two", "2");
        cache.put("three", "3");

        // Access "one" to make it most recent
        cache.get("one");

        // The entrySet iteration order should now be one, three, two (most recent first)
        List<String> keys = new ArrayList<>();
        for (Map.Entry<String, String> e : cache.entrySet()) {
            keys.add(e.getKey());
        }
        assertEquals(Arrays.asList("one", "three", "two"), keys);
    }

    @Test
    public void testGetDoesNotBlockWhenLockHeld() throws Exception {
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(2);
        cache.put("x", "X");
        cache.put("y", "Y");

        // Acquire the internal lock via reflection
        Field lockField = LockingLRUCacheStrategy.class.getDeclaredField("lock");
        lockField.setAccessible(true);
        Lock internalLock = (Lock) lockField.get(cache);
        internalLock.lock(); // hold the lock so tryLock() will fail inside get()

        try {
            // Order before get: most recent is "y"
            List<String> before = new ArrayList<>();
            for (Map.Entry<String, String> e : cache.entrySet()) {
                before.add(e.getKey());
            }
            assertEquals(Arrays.asList("y", "x"), before);

            // get should return the value even though lock is held, but order must stay unchanged
            assertEquals("X", cache.get("x"));

            List<String> after = new ArrayList<>();
            for (Map.Entry<String, String> e : cache.entrySet()) {
                after.add(e.getKey());
            }
            assertEquals(before, after);
        } finally {
            internalLock.unlock();
        }
    }

    @Test
    public void testEvictionWhenCapacityExceeded() {
        LockingLRUCacheStrategy<Integer, String> cache = new LockingLRUCacheStrategy<>(2);
        cache.put(1, "one");
        cache.put(2, "two");
        // At this point cache is full; inserting 3 should evict the least recently used (key 1)
        cache.put(3, "three");

        assertNull(cache.get(1)); // evicted
        assertEquals("two", cache.get(2));
        assertEquals("three", cache.get(3));
        assertEquals(2, cache.size());
    }

    @Test
    public void testRemove() {
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(3);
        cache.put("a", "A");
        cache.put("b", "B");
        cache.put("c", "C");

        assertEquals("B", cache.remove("b"));
        assertFalse(cache.containsKey("b"));
        assertEquals(2, cache.size());

        List<String> keys = new ArrayList<>();
        for (Map.Entry<String, String> e : cache.entrySet()) {
            keys.add(e.getKey());
        }
        // Remaining order should be c (most recent), a
        assertEquals(Arrays.asList("c", "a"), keys);
    }

    @Test
    public void testClear() {
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(2);
        cache.put("k1", 10);
        cache.put("k2", 20);
        assertFalse(cache.isEmpty());

        cache.clear();
        assertTrue(cache.isEmpty());
        assertEquals(0, cache.size());
        assertTrue(cache.keySet().isEmpty());
        assertTrue(cache.values().isEmpty());
    }

    @Test
    public void testContainsValueIncludingNulls() {
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(2);
        cache.put("nullKey", null);
        cache.put("valKey", "value");

        assertTrue(cache.containsValue(null));
        assertTrue(cache.containsValue("value"));
        assertFalse(cache.containsValue("missing"));
    }

    @Test
    public void testKeySetAndValuesReflectCurrentState() {
        LockingLRUCacheStrategy<Integer, String> cache = new LockingLRUCacheStrategy<>(3);
        cache.put(1, "one");
        cache.put(2, "two");
        cache.put(3, "three");

        Set<Integer> expectedKeys = new LinkedHashSet<>(Arrays.asList(3, 2, 1));
        Collection<String> expectedValues = Arrays.asList("three", "two", "one");

        assertEquals(expectedKeys, cache.keySet());
        assertEquals(expectedValues, new ArrayList<>(cache.values()));
    }

    @Test
    public void testPutAllAddsAllEntriesAndMaintainsLRUOrder() {
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(5);
        Map<String, String> toAdd = new LinkedHashMap<>();
        toAdd.put("a", "A");
        toAdd.put("b", "B");
        toAdd.put("c", "C");

        cache.putAll(toAdd);
        assertEquals(3, cache.size());

        // The most recent should be the last inserted ("c")
        List<String> keys = new ArrayList<>();
        for (Map.Entry<String, String> e : cache.entrySet()) {
            keys.add(e.getKey());
        }
        assertEquals(Arrays.asList("c", "b", "a"), keys);
    }

    @Test
    public void testEqualsAndHashCodeAgainstStandardMap() {
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(4);
        cache.put("x", 1);
        cache.put("y", 2);
        cache.put("z", 3);

        Map<String, Integer> stdMap = new LinkedHashMap<>();
        stdMap.put("x", 1);
        stdMap.put("y", 2);
        stdMap.put("z", 3);

        assertTrue(cache.equals(stdMap));
        assertTrue(stdMap.equals(cache));
        assertEquals(stdMap.hashCode(), cache.hashCode());
    }

    @Test
    public void testEqualsWithDifferentImplementations() {
        LockingLRUCacheStrategy<String, String> cache1 = new LockingLRUCacheStrategy<>(2);
        cache1.put("a", "A");
        cache1.put("b", "B");

        LockingLRUCacheStrategy<String, String> cache2 = new LockingLRUCacheStrategy<>(2);
        cache2.put("b", "B");
        cache2.put("a", "A");

        // Order does not affect Map equality
        assertTrue(cache1.equals(cache2));
        assertEquals(cache1.hashCode(), cache2.hashCode());
    }

    @Test
    public void testToStringFormattingAndSelfReferencePlaceholder() {
        LockingLRUCacheStrategy<Object, Object> cache = new LockingLRUCacheStrategy<>(2);
        cache.put("self", cache); // value is the cache itself (self-reference)
        cache.put("num", 42);

        String s = cache.toString();
        // Expect something like {num=42, self=(this Collection)} or reverse order depending on LRU
        assertThat(s, startsWith("{"));
        assertThat(s, endsWith("}"));
        assertThat(s, containsString("self=(this Collection)"));
        assertThat(s, containsString("num=42"));
    }

    @Test
    public void testNullKeyAndNullValueSupported() {
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(3);
        cache.put(null, "nullKey");
        cache.put("nullValue", null);
        cache.put(null, null); // overwrite previous null key entry

        assertTrue(cache.containsKey(null));
        assertTrue(cache.containsValue(null));
        assertEquals(null, cache.get(null));
        assertEquals(null, cache.get("nullValue"));
    }

    @Test
    public void testSizeAndIsEmptyBehaviour() {
        LockingLRUCacheStrategy<Integer, Integer> cache = new LockingLRUCacheStrategy<>(2);
        assertTrue(cache.isEmpty());
        assertEquals(0, cache.size());

        cache.put(1, 1);
        assertFalse(cache.isEmpty());
        assertEquals(1, cache.size());

        cache.put(2, 2);
        cache.put(3, 3); // causes eviction, size stays at capacity
        assertEquals(2, cache.size());
        assertFalse(cache.isEmpty());
    }
}
