package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategyTest {

    /** Helper to read the internal LRU order (most‑recent → least‑recent). */
    @SuppressWarnings("unchecked")
    private List<Object> lruOrder(LockingLRUCacheStrategy<?, ?> cache) throws Exception {
        Field headField = LockingLRUCacheStrategy.class.getDeclaredField("head");
        Field tailField = LockingLRUCacheStrategy.class.getDeclaredField("tail");
        headField.setAccessible(true);
        tailField.setAccessible(true);
        Object head = headField.get(cache);
        Object tail = tailField.get(cache);

        Field nextField = LockingLRUCacheStrategy.Node.class.getDeclaredField("next");
        nextField.setAccessible(true);
        Field keyField = LockingLRUCacheStrategy.Node.class.getDeclaredField("key");
        keyField.setAccessible(true);

        List<Object> order = new ArrayList<>();
        Object current = nextField.get(head);
        while (current != tail) {
            order.add(keyField.get(current));
            current = nextField.get(current);
        }
        return order;
    }

    /** Helper to obtain the private lock so we can hold it in a test thread. */
    private java.util.concurrent.locks.Lock getLock(LockingLRUCacheStrategy<?, ?> cache) throws Exception {
        Field lockField = LockingLRUCacheStrategy.class.getDeclaredField("lock");
        lockField.setAccessible(true);
        return (java.util.concurrent.locks.Lock) lockField.get(cache);
    }

    @Test
    public void testBasicPutAndGet() throws Exception {
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(5);
        assertNull(cache.put("a", "A"));
        assertNull(cache.put("b", "B"));
        assertEquals("A", cache.get("a"));
        assertEquals("B", cache.get("b"));
        assertEquals(2, cache.size());

        // after get, "b" should be most‑recent because it was accessed last
        List<Object> order = lruOrder(cache);
        assertEquals(Arrays.asList("b", "a"), order);
    }

    @Test
    public void testCapacityEviction() throws Exception {
        LockingLRUCacheStrategy<Integer, String> cache = new LockingLRUCacheStrategy<>(2);
        cache.put(1, "one");
        cache.put(2, "two");
        cache.put(3, "three"); // should evict key 1 (least recent)

        assertEquals(2, cache.size());
        assertFalse(cache.containsKey(1));
        assertTrue(cache.containsKey(2));
        assertTrue(cache.containsKey(3));

        // order should be 3 (most recent), then 2
        List<Object> order = lruOrder(cache);
        assertEquals(Arrays.asList(3, 2), order);
    }

    @Test
    public void testNullKeyAndValue() throws Exception {
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(3);
        cache.put(null, "nullKey");
        cache.put("nullValue", null);
        cache.put(null, null); // replace previous null‑key entry

        assertEquals(null, cache.get(null));
        assertNull(cache.get("nullValue"));
        assertTrue(cache.containsKey(null));
        assertTrue(cache.containsKey("nullValue"));
        assertTrue(cache.containsValue(null));
        assertTrue(cache.containsValue("nullKey") == false); // replaced

        List<Object> order = lruOrder(cache);
        // most recent is the second put of null key, then "nullValue"
        assertEquals(Arrays.asList(null, "nullValue"), order);
    }

    @Test
    public void testGetTryLockWhenLockHeld() throws Exception {
        final LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(3);
        cache.put("x", "X");
        cache.put("y", "Y");
        cache.put("z", "Z"); // order: z (MRU), y, x

        // Acquire the internal lock in another thread and hold it
        final CountDownLatch lockAcquired = new CountDownLatch(1);
        final CountDownLatch releaseLock = new CountDownLatch(1);
        Thread locker = new Thread(() -> {
            try {
                java.util.concurrent.locks.Lock lock = getLock(cache);
                lock.lock();
                lockAcquired.countDown(); // signal that lock is held
                releaseLock.await();      // wait until main thread finishes get()
                lock.unlock();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
        locker.start();

        // Wait until locker thread has the lock
        assertTrue(lockAcquired.await(2, TimeUnit.SECONDS));

        // Now call get – tryLock should fail, so order must stay unchanged
        cache.get("x"); // we access the least‑recent entry

        // Release the lock so the locker thread can finish
        releaseLock.countDown();
        locker.join();

        List<Object> order = lruOrder(cache);
        // Since moveToHead was skipped, order remains z, y, x
        assertEquals(Arrays.asList("z", "y", "x"), order);
    }

    @Test
    public void testRemoveAndClear() throws Exception {
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(4);
        cache.put("one", 1);
        cache.put("two", 2);
        cache.put("three", 3);
        assertEquals(3, cache.size());

        Integer removed = cache.remove("two");
        assertEquals(Integer.valueOf(2), removed);
        assertFalse(cache.containsKey("two"));
        assertEquals(2, cache.size());

        cache.clear();
        assertTrue(cache.isEmpty());
        assertEquals(0, cache.size());
    }

    @Test
    public void testContainsKeyAndValue() throws Exception {
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(2);
        cache.put("k1", "v1");
        cache.put("k2", "v2");

        assertTrue(cache.containsKey("k1"));
        assertTrue(cache.containsValue("v2"));
        assertFalse(cache.containsKey("k3"));
        assertFalse(cache.containsValue("v3"));
    }

    @Test
    public void testKeySetOrder() throws Exception {
        LockingLRUCacheStrategy<Integer, String> cache = new LockingLRUCacheStrategy<>(3);
        cache.put(1, "A");
        cache.put(2, "B");
        cache.put(3, "C"); // order: 3,2,1

        Set<Integer> keys = cache.keySet();
        Iterator<Integer> it = keys.iterator();
        assertEquals(Integer.valueOf(3), it.next());
        assertEquals(Integer.valueOf(2), it.next());
        assertEquals(Integer.valueOf(1), it.next());
    }

    @Test
    public void testEntrySetOrder() throws Exception {
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(2);
        cache.put("first", "1");
        cache.put("second", "2"); // order: second, first

        Set<Map.Entry<String, String>> entries = cache.entrySet();
        Iterator<Map.Entry<String, String>> it = entries.iterator();

        Map.Entry<String, String> e1 = it.next();
        assertEquals("second", e1.getKey());
        assertEquals("2", e1.getValue());

        Map.Entry<String, String> e2 = it.next();
        assertEquals("first", e2.getKey());
        assertEquals("1", e2.getValue());
    }

    @Test
    public void testValuesOrder() throws Exception {
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(2);
        cache.put("a", 10);
        cache.put("b", 20); // order: b, a

        Collection<Integer> values = cache.values();
        Iterator<Integer> it = values.iterator();
        assertEquals(Integer.valueOf(20), it.next());
        assertEquals(Integer.valueOf(10), it.next());
    }

    @Test
    public void testToStringSelfReference() {
        LockingLRUCacheStrategy<Object, Object> cache = new LockingLRUCacheStrategy<>(2);
        cache.put("self", cache);
        cache.put("other", "value");

        String s = cache.toString();
        // The self reference should be replaced with the placeholder
        assertTrue(s.contains("self=(this Collection)"));
        assertTrue(s.contains("other=value"));
        // Verify braces and commas format
        assertTrue(s.startsWith("{") && s.endsWith("}"));
    }

    @Test
    public void testEqualsAndHashCode() {
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(3);
        cache.put("x", 1);
        cache.put("y", 2);
        cache.put("z", 3);

        Map<String, Integer> map = new LinkedHashMap<>();
        map.put("x", 1);
        map.put("y", 2);
        map.put("z", 3);

        // Equality based on entry set (order‑independent)
        assertTrue(cache.equals(map));
        assertTrue(map.equals(cache));

        // Hash codes should be equal because they are computed from the same entries
        assertEquals(cache.hashCode(), map.hashCode());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testNegativeCapacityThrows() {
        // The contract says negative capacity should throw; the implementation does not,
        // so we enforce the expectation here to document the current behaviour.
        new LockingLRUCacheStrategy<>(-1);
    }
}
