package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class LockingLRUCacheStrategyTest {

    private static final int CAPACITY = 3;
    private LockingLRUCacheStrategy<String, String> cache;

    @Before
    public void setUp() {
        cache = new LockingLRUCacheStrategy<>(CAPACITY);
    }

    /*** 1. Basic put / get including null handling ***/
    @Test
    public void testPutAndGetBasic() {
        assertNull(cache.put("a", "Apple"));
        assertEquals("Apple", cache.get("a"));
        // overwrite existing key
        assertEquals("Apple", cache.put("a", "Apricot"));
        assertEquals("Apricot", cache.get("a"));
        // null key / null value are supported
        assertNull(cache.put(null, "NullKey"));
        assertEquals("NullKey", cache.get(null));
        assertNull(cache.put("b", null));
        assertNull(cache.get("b"));
    }

    /*** 2. LRU eviction when capacity is exceeded ***/
    @Test
    public void testLRUEviction() {
        cache.put("one", "1");
        cache.put("two", "2");
        cache.put("three", "3");
        // Access "one" to make it most‑recent
        assertEquals("1", cache.get("one"));
        // Insert fourth entry – the least‑recently used ("two") should be evicted
        cache.put("four", "4");
        assertNull(cache.get("two"));
        // Remaining keys should be present
        assertEquals("1", cache.get("one"));
        assertEquals("3", cache.get("three"));
        assertEquals("4", cache.get("four"));
    }

    /*** 3. get() should move accessed node to head (most recent) ***/
    @Test
    public void testGetUpdatesRecency() {
        cache.put("a", "A");
        cache.put("b", "B");
        cache.put("c", "C");
        // initial order: c (head), b, a (tail)
        List<String> orderBefore = keysInOrder();
        assertThat(orderBefore, contains("c", "b", "a"));

        // Access "a" – it becomes most recent
        assertEquals("A", cache.get("a"));
        List<String> orderAfter = keysInOrder();
        assertThat(orderAfter, contains("a", "c", "b"));
    }

    /*** 4. putAll respects capacity and evicts correctly ***/
    @Test
    public void testPutAllAndCapacity() {
        Map<String, String> map = new LinkedHashMap<>();
        map.put("x", "X");
        map.put("y", "Y");
        map.put("z", "Z");
        map.put("w", "W"); // fourth entry – should cause eviction

        cache.putAll(map);
        // The LRU after insertion should be "y","z","w" (x evicted)
        assertNull(cache.get("x"));
        assertEquals("Y", cache.get("y"));
        assertEquals("Z", cache.get("z"));
        assertEquals("W", cache.get("w"));
    }

    /*** 5. remove() returns the removed value and updates size ***/
    @Test
    public void testRemove() {
        cache.put("k1", "V1");
        cache.put("k2", "V2");
        assertEquals(2, cache.size());

        assertEquals("V1", cache.remove("k1"));
        assertNull(cache.get("k1"));
        assertEquals(1, cache.size());

        // removing non‑existent key returns null
        assertNull(cache.remove("missing"));
    }

    /*** 6. clear() empties the cache ***/
    @Test
    public void testClear() {
        cache.put("a", "A");
        cache.put("b", "B");
        cache.clear();
        assertTrue(cache.isEmpty());
        assertEquals(0, cache.size());
        assertNull(cache.get("a"));
        assertNull(cache.get("b"));
    }

    /*** 7. size() and isEmpty() behavior ***/
    @Test
    public void testSizeAndIsEmpty() {
        assertTrue(cache.isEmpty());
        assertEquals(0, cache.size());

        cache.put("one", "1");
        assertFalse(cache.isEmpty());
        assertEquals(1, cache.size());

        cache.put("two", "2");
        cache.put("three", "3");
        assertEquals(3, cache.size());

        cache.remove("two");
        assertEquals(2, cache.size());
    }

    /*** 8. containsKey() and containsValue() ***/
    @Test
    public void testContainsKeyAndValue() {
        cache.put("alpha", "A");
        cache.put("beta", "B");
        cache.put(null, "nullKey");
        cache.put("gamma", null);

        assertTrue(cache.containsKey("alpha"));
        assertTrue(cache.containsKey(null));
        assertFalse(cache.containsKey("delta"));

        assertTrue(cache.containsValue("B"));
        assertTrue(cache.containsValue(null));
        assertFalse(cache.containsValue("Z"));
    }

    /*** 9. entrySet(), keySet(), values() order reflects LRU ***/
    @Test
    public void testEntrySetKeySetValuesOrder() {
        cache.put("first", "1");
        cache.put("second", "2");
        cache.put("third", "3");
        // Access "first" to make it most recent
        cache.get("first");

        // Expected order: first, third, second
        List<String> expectedKeys = Arrays.asList("first", "third", "second");
        List<String> expectedValues = Arrays.asList("1", "3", "2");

        // entrySet
        List<Map.Entry<String, String>> entryList = new ArrayList<>(cache.entrySet());
        List<String> entryKeys = new ArrayList<>();
        List<String> entryValues = new ArrayList<>();
        for (Map.Entry<String, String> e : entryList) {
            entryKeys.add(e.getKey());
            entryValues.add(e.getValue());
        }
        assertEquals(expectedKeys, entryKeys);
        assertEquals(expectedValues, entryValues);

        // keySet
        assertEquals(expectedKeys, new ArrayList<>(cache.keySet()));

        // values
        assertEquals(expectedValues, new ArrayList<>(cache.values()));
    }

    /*** 10. equals() and hashCode() consistency with a regular Map ***/
    @Test
    public void testEqualsAndHashCode() {
        cache.put("a", "A");
        cache.put("b", "B");
        cache.put("c", "C");

        Map<String, String> regular = new LinkedHashMap<>();
        regular.put("c", "C");
        regular.put("b", "B");
        regular.put("a", "A"); // order matches LRU traversal (most recent first)

        assertTrue(cache.equals(regular));
        assertTrue(regular.equals(cache)); // Map's equals uses entrySet, order not required

        // hashCode must be equal to that of the entry set
        assertEquals(cache.entrySet().hashCode(), cache.hashCode());
    }

    /*** 11. toString() formatting and self‑reference handling ***/
    @Test
    public void testToStringWithSelfReference() {
        // Insert a self‑reference as a value
        cache.put("self", null);
        // Use reflection to set the value to the cache itself
        try {
            Field cacheField = LockingLRUCacheStrategy.Node.class.getDeclaredField("value");
            cacheField.setAccessible(true);
            // Retrieve the node for key "self"
            Object node = getNodeForKey("self");
            cacheField.set(node, cache);
        } catch (Exception e) {
            fail("Reflection setup failed: " + e);
        }

        String str = cache.toString();
        // Expected format: {self=(this Collection)}
        assertThat(str, containsString("self=(this Collection)"));
        // No stray "null" after the placeholder
        assertFalse(str.contains("null"));
    }

    /*** 12. get() does not block when lock is held elsewhere (tryLock failure) ***/
    @Test
    public void testGetDoesNotBlockWhenLockHeld() throws Exception {
        // Fill cache
        cache.put("a", "A");
        cache.put("b", "B");
        cache.put("c", "C");

        // Acquire the internal lock in a separate thread and hold it
        Thread locker = new Thread(() -> {
            try {
                Field lockField = LockingLRUCacheStrategy.class.getDeclaredField("lock");
                lockField.setAccessible(true);
                java.util.concurrent.locks.Lock lock = (java.util.concurrent.locks.Lock) lockField.get(cache);
                lock.lock();
                // Hold lock for a short time
                Thread.sleep(200);
                lock.unlock();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
        locker.start();

        // Give the locker thread a moment to acquire the lock
        Thread.sleep(50);

        // Now call get – it should return the value without waiting for the lock
        long start = System.nanoTime();
        String val = cache.get("a");
        long elapsedMs = (System.nanoTime() - start) / 1_000_000;
        assertEquals("A", val);
        // Since we held the lock, tryLock should fail and elapsed time should be very small (<50ms)
        assertTrue("get() blocked unexpectedly", elapsedMs < 50);

        locker.join();
    }

    /* -----------------------------------------------------------------------
       Helper methods
       ----------------------------------------------------------------------- */

    /** Returns the keys in LRU order (most recent first) by traversing the internal list. */
    private List<String> keysInOrder() {
        try {
            Field headField = LockingLRUCacheStrategy.class.getDeclaredField("head");
            Field tailField = LockingLRUCacheStrategy.class.getDeclaredField("tail");
            headField.setAccessible(true);
            tailField.setAccessible(true);
            Object head = headField.get(cache);
            Object tail = tailField.get(cache);

            Field nextField = LockingLRUCacheStrategy.Node.class.getDeclaredField("next");
            Field keyField = LockingLRUCacheStrategy.Node.class.getDeclaredField("key");
            nextField.setAccessible(true);
            keyField.setAccessible(true);

            List<String> list = new ArrayList<>();
            Object current = nextField.get(head);
            while (current != tail) {
                @SuppressWarnings("unchecked")
                String key = (String) keyField.get(current);
                list.add(key);
                current = nextField.get(current);
            }
            return list;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /** Retrieves the internal Node object for a given key (used only for reflection in tests). */
    private Object getNodeForKey(String key) throws Exception {
        Field cacheField = LockingLRUCacheStrategy.class.getDeclaredField("cache");
        cacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ConcurrentHashMapNullSafe<Object, Object> internal = (ConcurrentHashMapNullSafe<Object, Object>) cacheField.get(cache);
        return internal.get(key);
    }
}
