package com.cedarsoftware.util;

import com.cedarsoftware.util.LRUCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class LRUCache_equals_15_SUTest {

    @Test
    public void testEquals() {
        // Create two caches with the same max size and identical contents
        LRUCache<Integer, String> cache1 = new LRUCache<>(3);
        LRUCache<Integer, String> cache2 = new LRUCache<>(3);

        cache1.put(1, "one");
        cache1.put(2, "two");

        cache2.put(1, "one");
        cache2.put(2, "two");

        // They should be equal (reflexive, symmetric, transitive)
        assertTrue("Caches with identical entries should be equal", cache1.equals(cache2));
        assertTrue("Symmetry check", cache2.equals(cache1));
        assertTrue("Reflexivity check", cache1.equals(cache1));

        // Changing one cache makes them unequal
        cache2.put(3, "three");
        assertFalse("Caches with different entries should not be equal", cache1.equals(cache2));
        assertFalse("Symmetry after mutation", cache2.equals(cache1));

        // Equality must return false for null
        assertFalse("Cache should not be equal to null", cache1.equals(null));

        // Equality must return false for objects of other types
        assertFalse("Cache should not be equal to an unrelated object", cache1.equals("not a cache"));
    }
}
