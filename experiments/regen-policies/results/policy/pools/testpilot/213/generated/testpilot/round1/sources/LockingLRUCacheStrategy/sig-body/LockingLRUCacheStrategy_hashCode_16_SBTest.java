package com.cedarsoftware.util.cache;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests the {@code hashCode()} implementation of {@link LockingLRUCacheStrategy}.
 * The test builds a cache with a known set of entries (including {@code null}
 * keys and values), computes the expected hash code by walking the internal
 * doubly‑linked list via reflection, and then verifies that the public
 * {@code hashCode()} method returns the same value. It also checks that the
 * hash code changes after the cache is mutated.
 */
public class LockingLRUCacheStrategy_hashCode_16_SBTest {

    @Test
    public void testHashCode() throws Exception {
        // Create a cache with a capacity larger than the number of test entries.
        LockingLRUCacheStrategy<String, String> cache = new LockingLRUCacheStrategy<>(10);

        // Populate the cache – include null key and null value to exercise all branches.
        cache.put("a", "1");
        cache.put("b", null);
        cache.put(null, "3");

        // --------------------------------------------------------------------
        // Compute the expected hash code by reproducing the algorithm used in
        // LockingLRUCacheStrategy#hashCode(), but walking the internal list
        // directly via reflection.
        // --------------------------------------------------------------------
        Class<?> clazz = cache.getClass();

        Field headField = clazz.getDeclaredField("head");
        Field tailField = clazz.getDeclaredField("tail");
        headField.setAccessible(true);
        tailField.setAccessible(true);
        Object head = headField.get(cache);
        Object tail = tailField.get(cache);

        // The Node class is a private inner class; obtain its fields.
        Class<?> nodeClass = head.getClass(); // both head and tail are Nodes
        Field nextField = nodeClass.getDeclaredField("next");
        Field keyField = nodeClass.getDeclaredField("key");
        Field valueField = nodeClass.getDeclaredField("value");
        nextField.setAccessible(true);
        keyField.setAccessible(true);
        valueField.setAccessible(true);

        int expected = 1;
        Object node = nextField.get(head);
        while (node != tail) {
            Object key = keyField.get(node);
            Object value = valueField.get(node);
            expected = 31 * expected + (key == null ? 0 : key.hashCode());
            expected = 31 * expected + (value == null ? 0 : value.hashCode());
            node = nextField.get(node);
        }

        // --------------------------------------------------------------------
        // Verify that the public hashCode() method yields the same result.
        // --------------------------------------------------------------------
        int actual = cache.hashCode();
        assertEquals("Hash code should match the manually computed value", expected, actual);

        // --------------------------------------------------------------------
        // Mutate the cache and ensure the hash code changes accordingly.
        // --------------------------------------------------------------------
        cache.remove("a");
        int afterRemoval = cache.hashCode();
        assertNotEquals("Hash code should change after an entry is removed", expected, afterRemoval);
    }
}
