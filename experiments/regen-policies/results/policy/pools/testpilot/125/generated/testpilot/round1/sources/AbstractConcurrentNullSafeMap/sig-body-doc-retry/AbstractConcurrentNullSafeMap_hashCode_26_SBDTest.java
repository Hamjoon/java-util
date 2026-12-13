package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractConcurrentNullSafeMap_hashCode_26_SBDTest {

    /**
     * Helper method that creates a minimal concrete instance of {@link AbstractConcurrentNullSafeMap}.
     * The abstract class does not declare any abstract methods, so an anonymous subclass can be used.
     */
    private static <K, V> AbstractConcurrentNullSafeMap<K, V> newMap() {
        return new AbstractConcurrentNullSafeMap<K, V>() {
            // No additional implementation required.
        };
    }

    @Test
    public void testHashCode() {
        // First map – insert entries in one order
        AbstractConcurrentNullSafeMap<String, Integer> map1 = newMap();
        map1.put("a", 1);          // normal key/value
        map1.put(null, 2);         // null key
        map1.put("b", null);       // null value
        map1.put("c", null);       // another null value

        // Compute the expected hash code according to the contract:
        // sum of (keyHash ^ valueHash) for each entry, where null contributes 0.
        int expected = 0;
        expected += ("a".hashCode() ^ Integer.valueOf(1).hashCode());
        expected += (0 ^ Integer.valueOf(2).hashCode());          // null key
        expected += ("b".hashCode() ^ 0);                         // null value
        expected += ("c".hashCode() ^ 0);                         // null value

        assertEquals("Hash code does not match the expected calculation",
                     expected, map1.hashCode());

        // Second map – same entries, different insertion order, should yield the same hash code
        AbstractConcurrentNullSafeMap<String, Integer> map2 = newMap();
        map2.put("c", null);
        map2.put(null, 2);
        map2.put("b", null);
        map2.put("a", 1);

        assertEquals("Hash codes of maps with identical content must be equal",
                     map1.hashCode(), map2.hashCode());
    }
}
