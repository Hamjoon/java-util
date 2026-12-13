package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.LockingLRUCacheStrategy;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class LockingLRUCacheStrategy_hashCode_15_SBUTest {

    @Test
    public void testHashCode() throws Exception {
        // create a cache with a capacity larger than the number of entries we will add
        LockingLRUCacheStrategy<String, Integer> cache = new LockingLRUCacheStrategy<>(10);

        // populate the cache – include a null value to verify null‑handling
        cache.put("one",   1);
        cache.put("two",   2);
        cache.put("three", null);
        cache.put("four",  4);

        // compute the expected hash code by reproducing the algorithm used in
        // LockingLRUCacheStrategy#hashCode() via reflection
        int expected = computeHashViaReflection(cache);

        // the public hashCode() must return the same value
        int actual = cache.hashCode();
        assertEquals("hashCode() should match the reflective calculation", expected, actual);

        // change the cache contents and verify that the hash code changes
        cache.put("five", 5);
        int changed = cache.hashCode();
        assertNotEquals("hash code should change after mutating the cache", expected, changed);
    }

    /**
     * Replicates the algorithm inside {@code LockingLRUCacheStrategy#hashCode()}
     * using reflection to walk the internal doubly‑linked list.
     */
    private static int computeHashViaReflection(LockingLRUCacheStrategy<?, ?> cache) throws Exception {
        // obtain the private fields 'head' and 'tail'
        Field headField = LockingLRUCacheStrategy.class.getDeclaredField("head");
        Field tailField = LockingLRUCacheStrategy.class.getDeclaredField("tail");
        headField.setAccessible(true);
        tailField.setAccessible(true);
        Object head = headField.get(cache);
        Object tail = tailField.get(cache);

        // the Node class is a private inner class; we will access its fields reflectively
        Class<?> nodeClass = head.getClass(); // both head and tail are of the same Node type

        Field nextField  = nodeClass.getDeclaredField("next");
        Field keyField   = nodeClass.getDeclaredField("key");
        Field valueField = nodeClass.getDeclaredField("value");
        nextField.setAccessible(true);
        keyField.setAccessible(true);
        valueField.setAccessible(true);

        // start with the first real node (head.next)
        Object node = nextField.get(head);
        int hash = 1;

        while (node != tail) {
            Object key   = keyField.get(node);
            Object value = valueField.get(node);

            hash = 31 * hash + (key   == null ? 0 : key.hashCode());
            hash = 31 * hash + (value == null ? 0 : value.hashCode());

            node = nextField.get(node);
        }
        return hash;
    }
}
